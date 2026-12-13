package com.celikgames.aracdefteri

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

/**
 * AdMob — YALNIZ alt şerit (ana sekmelerde). Tam ekran, video ya da ödüllü reklam YOK:
 * rakip mesai uygulamalarının en çok şikâyet edilen yanı buydu.
 * Deneme derlemesinde (REKLAM_TEST=true) Google'ın test birimi, yayında gerçek birim (build.gradle.kts).
 */
object AdMob {
    val SERIT = if (BuildConfig.REKLAM_TEST || BuildConfig.SERIT_BIRIMI.isBlank()) "ca-app-pub-3940256099942544/9214589741" else BuildConfig.SERIT_BIRIMI
    private var hazir = false

    fun baslat(a: Activity) {
        if (hazir) return
        runCatching { MobileAds.initialize(a) { hazir = true } }
    }
}

@Composable
actual fun ReklamSeridi() {
    val genislik = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { c ->
            AdView(c).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(c, genislik))
                adUnitId = AdMob.SERIT
                runCatching { loadAd(AdRequest.Builder().build()) }
            }
        },
        onRelease = { it.destroy() },
    )
}
