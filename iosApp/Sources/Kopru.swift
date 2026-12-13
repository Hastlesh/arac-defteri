import UIKit
import StoreKit
import AppTrackingTransparency
import GoogleMobileAds
import UniformTypeIdentifiers
import ComposeApp

/// Kotlin'in IosKopru arayüzünün iPhone karşılığı: Google Mobile Ads (yalnız şerit) + mağaza puanı + PDF + dosya seçici.
final class Kopru: NSObject, IosKopru {
    static let paylasilan = Kopru()

    // Yalnız alt şerit reklam; tam ekran / video reklam YOK. AdMob "Araç Defteri iOS" ~8302786871; Debug'da test birimi.
    #if DEBUG
    private let seritBirimi = "ca-app-pub-3940256099942544/2435281174"
    #else
    private let seritBirimi = "ca-app-pub-3940256099942544/2435281174" // TEST — gerçek birim yazılacak
    #endif
    private var reklamBasladi = false
    private var izinSoruluyor = false
    private var bekleyenSeritler: [GADBannerView] = []

    /// Gösterim modu (yalnız simülatör testi, CI ortam değişkeni): reklam ve takip izni penceresi yok — mağaza ekran görüntüleri için
    static let gosterim = ProcessInfo.processInfo.environment["MESAI_GOSTERIM"] == "1"

    /// Apple'ın takip izni (iOS 14.5+ zorunlu) uygulama etkinken ve 1 sn sonra BİR KEZ sorulur; cevap gelmeden hiçbir reklam yüklenmez.
    /// İzin verilmese de uygulamanın tamamı çalışır (reklam kişiselleştirilmez). Rakiplerdeki gibi tekrar tekrar sorulmaz.
    func reklamlariBaslat() {
        guard !reklamBasladi, !izinSoruluyor, !Kopru.gosterim else { return }
        izinSoruluyor = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            guard UIApplication.shared.applicationState == .active else { self.izinSoruluyor = false; return }
            ATTrackingManager.requestTrackingAuthorization { durum in
                DispatchQueue.main.async {
                    self.izinSoruluyor = false
                    if durum == .notDetermined { return }
                    guard !self.reklamBasladi else { return }
                    self.reklamBasladi = true
                    GADMobileAds.sharedInstance().start { _ in
                        self.bekleyenSeritler.forEach { $0.load(GADRequest()) }
                        self.bekleyenSeritler.removeAll()
                    }
                }
            }
        }
    }
    func seritGorunum() -> UIView {
        if Kopru.gosterim { return UIView() }
        let b = GADBannerView(adSize: GADCurrentOrientationAnchoredAdaptiveBannerAdSizeWithWidth(UIScreen.main.bounds.width))
        b.adUnitID = seritBirimi
        b.rootViewController = Kopru.ustDenetleyici()
        if reklamBasladi { b.load(GADRequest()) } else { bekleyenSeritler.append(b) }
        return b
    }
    /// Apple'ın kendi puan penceresi (Apple yılda en fazla 3 kez gösterir)
    func puanIste() {
        if let sahne = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first {
            SKStoreReviewController.requestReview(in: sahne)
        }
    }
    static func ustDenetleyici() -> UIViewController? {
        let sahne = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
        var v = sahne?.windows.first(where: { $0.isKeyWindow })?.rootViewController
        while let p = v?.presentedViewController { v = p }
        return v
    }

    // MARK: - Dosya seçici (yedekten geri yükleme; izin gerekmez)

    private var dosyaSonuc: ((Data?) -> Void)?

    func dosyaSec(sonuc: @escaping (Data?) -> Void) {
        guard let ust = Kopru.ustDenetleyici() else { sonuc(nil); return }
        dosyaSonuc = sonuc
        let p = UIDocumentPickerViewController(forOpeningContentTypes: [.json, .plainText, .data], asCopy: true)
        p.delegate = self
        p.allowsMultipleSelection = false
        ust.present(p, animated: true)
    }

    fileprivate func dosyaBitir(_ d: Data?) {
        let s = dosyaSonuc
        dosyaSonuc = nil
        DispatchQueue.main.async { s?(d) }
    }

    // MARK: - PDF (Kotlin'deki PdfBelge JSON'u: sayfalar → çizim listesi)

    func pdfCiz(json: String, hedef: String) -> Bool {
        guard let veri = json.data(using: .utf8),
              let belge = (try? JSONSerialization.jsonObject(with: veri)) as? [String: Any],
              let sayfalar = belge["sayfalar"] as? [[[String: Any]]] else { return false }
        let gen = (belge["gen"] as? NSNumber)?.doubleValue ?? 595
        let yuk = (belge["yuk"] as? NSNumber)?.doubleValue ?? 842
        let r = UIGraphicsPDFRenderer(bounds: CGRect(x: 0, y: 0, width: gen, height: yuk))
        do {
            try r.writePDF(to: URL(fileURLWithPath: hedef)) { ctx in
                for ops in sayfalar {
                    ctx.beginPage()
                    for o in ops { Kopru.ciz(o) }
                }
            }
            return true
        } catch { return false }
    }

    private static func ciz(_ o: [String: Any]) {
        func s(_ k: String, _ v: Double = 0) -> CGFloat { CGFloat((o[k] as? NSNumber)?.doubleValue ?? v) }
        let argb = (o["renk"] as? NSNumber)?.int64Value ?? 0xFF1F2937
        let renk = UIColor(red: CGFloat((argb >> 16) & 0xFF) / 255, green: CGFloat((argb >> 8) & 0xFF) / 255,
                           blue: CGFloat(argb & 0xFF) / 255, alpha: CGFloat((argb >> 24) & 0xFF) / 255)
        let x = s("x"), y = s("y"), g = s("g"), h = s("h")
        switch o["t"] as? String ?? "" {
        case "k":
            renk.setFill()
            UIBezierPath(roundedRect: CGRect(x: x, y: y, width: g, height: h), cornerRadius: s("yaricap")).fill()
        case "c":
            renk.setStroke()
            let p = UIBezierPath()
            p.move(to: CGPoint(x: x, y: y))
            p.addLine(to: CGPoint(x: g, y: h))
            p.lineWidth = s("boyut", 1)
            p.stroke()
        case "y":
            let boyut = s("boyut", 10)
            let kalin = (o["kalin"] as? NSNumber)?.boolValue ?? false
            let stil = NSMutableParagraphStyle()
            stil.lineBreakMode = .byTruncatingTail
            let yazi = NSAttributedString(string: o["s"] as? String ?? "", attributes: [
                .font: kalin ? UIFont.boldSystemFont(ofSize: boyut) : UIFont.systemFont(ofSize: boyut),
                .foregroundColor: renk, .paragraphStyle: stil,
            ])
            let olcu = yazi.size()
            let w = g > 0 ? min(ceil(olcu.width) + 1, g) : ceil(olcu.width) + 1
            let hiza = (o["hiza"] as? NSNumber)?.intValue ?? 0
            let sx = hiza == 1 ? x - w / 2 : (hiza == 2 ? x - w : x)
            yazi.draw(with: CGRect(x: sx, y: y, width: w, height: ceil(olcu.height) + 2),
                      options: [.usesLineFragmentOrigin, .truncatesLastVisibleLine], context: nil)
        default:
            break
        }
    }
}

extension Kopru: UIDocumentPickerDelegate {
    func documentPicker(_ controller: UIDocumentPickerViewController, didPickDocumentsAt urls: [URL]) {
        guard let u = urls.first else { dosyaBitir(nil); return }
        dosyaBitir(try? Data(contentsOf: u))
    }
    func documentPickerWasCancelled(_ controller: UIDocumentPickerViewController) {
        dosyaBitir(nil)
    }
}
