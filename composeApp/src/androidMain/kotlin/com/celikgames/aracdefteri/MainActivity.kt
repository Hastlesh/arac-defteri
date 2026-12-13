package com.celikgames.aracdefteri

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import java.lang.ref.WeakReference

class MainActivity : ComponentActivity() {
    private lateinit var durum: UygulamaDurum
    private var izinSonuc: ((Boolean) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AndroidBaglam.ctx = applicationContext
        AndroidBaglam.etkinlik = WeakReference(this)
        AdMob.baslat(this)
        Alarmlar.kanalKur(this)
        // Yedek dosyası seçimi: sistem seçicisi, depolama izni gerekmez
        val sec = registerForActivityResult(ActivityResultContracts.OpenDocument()) { Cihaz.dosyaBitti(it) }
        Cihaz.dosyaIste = { sec.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*")) }
        // Android 13+ bildirim izni (ilk hatırlatma kurulurken istenir)
        val izin = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> izinSonuc?.invoke(ok); izinSonuc = null }
        Bildirim.izinIsteyici = { s -> izinSonuc = s; izin.launch(Manifest.permission.POST_NOTIFICATIONS) }
        durum = UygulamaDurum(lifecycleScope)
        durum.bildirimleriKur()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!durum.geri()) { isEnabled = false; onBackPressedDispatcher.onBackPressed(); isEnabled = true }
            }
        })
        setContent { App(durum) }
    }

    override fun onResume() { super.onResume(); AndroidBaglam.etkinlik = WeakReference(this) }
    override fun onPause() { super.onPause(); durum.hemenKaydet() }
}
