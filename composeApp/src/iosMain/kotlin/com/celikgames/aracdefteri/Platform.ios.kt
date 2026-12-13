package com.celikgames.aracdefteri

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitWeekday
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import platform.posix.memcpy
import platform.Foundation.NSDateComponents
import platform.Foundation.NSOperationQueue
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/**
 * iPhone'a özgü kütüphaneler (Google Mobile Ads, StoreKit, PDF, dosya seçici) Swift tarafında.
 * Swift (iosApp/Sources/Kopru.swift) bu arayüzü uygular ve açılışta IosAyar.kopru'ya verir.
 */
interface IosKopru {
    fun seritGorunum(): UIView
    fun puanIste()
    /** PdfBelge JSON'unu çizip "hedef" yoluna yazar */
    fun pdfCiz(json: String, hedef: String): Boolean
    /** Dosya seçici (UIDocumentPicker, izin gerekmez): seçilen dosyanın içeriği ya da null */
    fun dosyaSec(sonuc: (NSData?) -> Unit)
}

object IosAyar { var kopru: IosKopru? = null }

actual object Depo {
    private val d get() = NSUserDefaults.standardUserDefaults
    actual fun oku(anahtar: String): String? = d.stringForKey("aracdefteri.$anahtar")
    actual fun yaz(anahtar: String, deger: String?) { if (deger == null) d.removeObjectForKey("aracdefteri.$anahtar") else d.setObject(deger, "aracdefteri.$anahtar") }
}

actual fun simdiMs(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun yerelTarih(ms: Long): IntArray {
    val t = NSCalendar.currentCalendar.components(
        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or NSCalendarUnitHour or NSCalendarUnitMinute or NSCalendarUnitWeekday,
        NSDate.dateWithTimeIntervalSince1970(ms / 1000.0),
    )
    val hg = ((t.weekday.toInt() + 5) % 7) + 1   // Pazar=1 → 7, Pazartesi=2 → 1
    return intArrayOf(t.year.toInt(), t.month.toInt(), t.day.toInt(), t.hour.toInt(), t.minute.toInt(), hg)
}

actual fun titret(dogru: Boolean) {
    if (dogru) UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).impactOccurred()
    else UINotificationFeedbackGenerator().notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
}

/** Gösterim modu (yalnız simülatör testi, CI): reklam alanı hiç yer kaplamaz */
internal fun gosterimModu(): Boolean = NSProcessInfo.processInfo.environment["ARAC_ORNEK"] != null

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ReklamSeridi() {
    val k = IosAyar.kopru ?: return
    if (gosterimModu()) return
    UIKitView(factory = { k.seritGorunum() }, modifier = Modifier.fillMaxWidth().height(50.dp))
}

actual fun magazaSayfasiAc() { IosAyar.kopru?.puanIste() }

private fun ustDenetleyici(): UIViewController? {
    var ust = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (ust.presentedViewController != null) ust = ust.presentedViewController!!
    return ust
}

actual fun baglantiAc(url: String) {
    val u = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(u, emptyMap<Any?, Any>(), null)
}

/** Yerel bildirimler: UNCalendarNotificationTrigger (en fazla 64 bekleyen; planlar() 60 ile sınırlı) */
actual object Bildirim {
    actual fun izinIste(sonuc: (Boolean) -> Unit) {
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
        ) { ok, _ -> NSOperationQueue.mainQueue.addOperationWithBlock { sonuc(ok) } }
    }

    actual fun kur(liste: List<Planli>) {
        val m = UNUserNotificationCenter.currentNotificationCenter()
        m.removeAllPendingNotificationRequests()
        for (p in liste) {
            val icerik = UNMutableNotificationContent().apply {
                setTitle(p.baslik); setBody(p.metin); setSound(UNNotificationSound.defaultSound)
            }
            val t = NSDateComponents().apply {
                setYear(p.yil.toLong()); setMonth(p.ay.toLong()); setDay(p.gun.toLong())
                setHour((p.dakika / 60).toLong()); setMinute((p.dakika % 60).toLong())
            }
            val tetik = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(t, false)
            m.addNotificationRequest(UNNotificationRequest.requestWithIdentifier("h${p.no}", icerik, tetik), null)
        }
    }
}

actual fun paylas(metin: String) {
    ustDenetleyici()?.presentViewController(UIActivityViewController(listOf(metin), null), true, null)
}

@OptIn(ExperimentalForeignApi::class)
actual object Cihaz {
    private val fm get() = NSFileManager.defaultManager
    private fun kok(): String = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
    private fun yol(ad: String) = kok() + "/" + ad
    private fun klasorAc(ad: String) { fm.createDirectoryAtPath(yol(ad), true, null, null) }

    actual fun dosyaYaz(ad: String, veri: ByteArray): Boolean {
        if (ad.contains('/')) klasorAc(ad.substringBeforeLast('/'))
        val data = if (veri.isEmpty()) NSData() else veri.usePinned { NSData.create(bytes = it.addressOf(0), length = veri.size.toULong()) }
        return data.writeToFile(yol(ad), true)
    }

    actual fun pdfYaz(belge: PdfBelge, ad: String): Boolean {
        val k = IosAyar.kopru ?: return false
        klasorAc("pdf")
        return k.pdfCiz(JSON.encodeToString(PdfBelge.serializer(), belge), yol("pdf/$ad"))
    }

    actual fun dosyaGonder(ad: String, mime: String) {
        val url = NSURL.fileURLWithPath(yol(ad))
        ustDenetleyici()?.presentViewController(UIActivityViewController(listOf(url), null), true, null)
    }

    actual fun dosyaSec(sonuc: (ByteArray?) -> Unit) {
        val k = IosAyar.kopru ?: return sonuc(null)
        k.dosyaSec { d ->
            if (d == null) { sonuc(null); return@dosyaSec }
            val n = d.length.toInt()
            sonuc(if (n == 0) ByteArray(0) else ByteArray(n).apply { usePinned { memcpy(it.addressOf(0), d.bytes, d.length) } })
        }
    }
}
