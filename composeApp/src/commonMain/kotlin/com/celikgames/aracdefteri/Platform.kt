package com.celikgames.aracdefteri

import androidx.compose.runtime.Composable

/** Küçük anahtar-değer deposu (yalnız bu telefonda). Android: SharedPreferences · iOS: NSUserDefaults */
expect object Depo {
    fun oku(anahtar: String): String?
    fun yaz(anahtar: String, deger: String?)
}

expect fun simdiMs(): Long

/** Yerel saatle [yıl, ay, gün, saat, dakika, haftanın günü (1=Pzt..7=Paz)] */
expect fun yerelTarih(ms: Long): IntArray

/** Kısa titreşim */
expect fun titret(dogru: Boolean)

/**
 * Alt şerit reklam — uygulamadaki TEK reklam. Kayıt girerken ve formlarda hiç yok;
 * tam ekran / videolu reklam hiç yok (rakiplerin şikâyet edilen yanı).
 */
@Composable
expect fun ReklamSeridi()

/** Mağazada puan verme penceresi */
expect fun magazaSayfasiAc()

/** Metni paylaş */
expect fun paylas(metin: String)

/** Tarayıcıda bağlantı aç (resmî kurumların kendi siteleri) */
expect fun baglantiAc(url: String)

/** Yerel bildirimler (sunucu yok): Android AlarmManager · iPhone UNUserNotificationCenter */
expect object Bildirim {
    /** İzin iste (Android 13+ / iPhone); sonuç ana iş parçacığında */
    fun izinIste(sonuc: (Boolean) -> Unit)
    /** Eski planı silip yenisini kurar */
    fun kur(liste: List<Planli>)
}

/** Dosya işleri. Paylaşılacak dosyalar "pdf/" klasöründe. */
expect object Cihaz {
    /** PDF çizip "pdf/<ad>" olarak kaydeder */
    fun pdfYaz(belge: PdfBelge, ad: String): Boolean
    /** Baytları dosyaya yazar ("pdf/a.csv"; klasör yoksa açılır) */
    fun dosyaYaz(ad: String, veri: ByteArray): Boolean
    /** Dosyayı paylaşım menüsüyle gönderir */
    fun dosyaGonder(ad: String, mime: String)
    /** Telefondan bir dosya seçtirir (yedek geri yükleme); vazgeçilirse null */
    fun dosyaSec(sonuc: (ByteArray?) -> Unit)
}
