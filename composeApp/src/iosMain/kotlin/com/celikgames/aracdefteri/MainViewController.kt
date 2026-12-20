package com.celikgames.aracdefteri

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIApplicationDidEnterBackgroundNotification

/** iOS uygulamasının giriş noktası (iosApp/Sources/AracDefteriApp.swift). kopru: Swift'teki iPhone kütüphaneleri köprüsü. */
fun MainViewController(kopru: IosKopru?) = ComposeUIViewController {
    IosAyar.kopru = kopru
    val kapsam = rememberCoroutineScope()
    val durum = remember {
        gosterimHazirla()
        UygulamaDurum(kapsam).also { d ->
            when (ortam("ARAC_EKRAN")) {
                "yakit" -> d.git(Ekran.KayitDuzen(null, KayitTuru.YAKIT))
                "muayene" -> d.git(Ekran.HatirlatmaDuzen(null, HatirlatmaTuru.MUAYENE))
                "masraflar" -> d.sekme = Sekme.Kayitlar
                "hatirlatma" -> d.sekme = Sekme.Hatirlatmalar
                "ceza" -> d.git(Ekran.Ceza)
                "diger" -> d.sekme = Sekme.Diger
                "yol" -> d.git(Ekran.YolHesap)
            }
            if (ortam("ARAC_ORNEK") == null) d.bildirimleriKur()
            NSNotificationCenter.defaultCenter.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, NSOperationQueue.mainQueue) { _ -> d.hemenKaydet() }
        }
    }
    App(durum)
}

/**
 * Gösterim modu — YALNIZ simülatör testinde (CI: SIMCTL_CHILD_* ortam değişkenleri). Normal açılışta bu değişkenler yoktur.
 *  ARAC_ORNEK=1 → örnek veri · ARAC_TEMA=koyu · ARAC_EKRAN=yakit|muayene|masraflar|hatirlatma|ceza|diger|yol
 */
private fun ortam(ad: String): String? = NSProcessInfo.processInfo.environment[ad] as? String

private fun gosterimHazirla() {
    ortam("ARAC_ORNEK") ?: return
    Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), Ornek.veri(ortam("ARAC_TEMA") ?: "")))
}
