package com.celikgames.aracdefteri

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Başsız ekran görüntüsü üretici: her senaryo için uygulamayı kurar, bir ekrana götürür, PNG kaydeder.
 * Telefon boyutu 412x915 dp, yoğunluk 2.5 → 1030x2288 px. Çıktı: ekran/<ad>.png ("_uzun" = 5200 px).
 */
fun main(args: Array<String>) {
    val klasor = File("ekran").apply { mkdirs() }
    val senaryolar = linkedMapOf<String, Pair<Veri?, (UygulamaDurum) -> Unit>>(
        "01_karsilama" to (null to { _ -> }),
        "02_ozet_uzun" to (Ornek.veri() to { _ -> }),
        "03_ozet" to (Ornek.veri() to { _ -> }),
        "04_masraflar" to (Ornek.veri() to { d -> d.sekme = Sekme.Kayitlar }),
        "05_yakit_ekle" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, KayitTuru.YAKIT)) }),
        "06_yakit_dolu" to (Ornek.veri() to { d ->
            val e = Ekran.KayitDuzen(null, KayitTuru.YAKIT)
            e.bellek["tutar"] = mutableStateOf("850"); e.bellek["litre"] = mutableStateOf("42,5"); e.bellek["km"] = mutableStateOf("125810")
            d.git(e)
        }),
        "07_hatirlatmalar_uzun" to (Ornek.veri() to { d -> d.sekme = Sekme.Hatirlatmalar }),
        "08_muayene_kur" to (Ornek.veri() to { d -> d.git(Ekran.HatirlatmaDuzen(null, HatirlatmaTuru.MUAYENE)) }),
        "09_yag_kur" to (Ornek.veri() to { d -> d.git(Ekran.HatirlatmaDuzen(d.v.hatirlatmalar.first { it.tur == HatirlatmaTuru.YAG })) }),
        "10_ceza_uzun" to (Ornek.veri() to { d -> d.git(Ekran.Ceza) }),
        "11_ceza_ekle" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, KayitTuru.CEZA)) }),
        "12_diger_uzun" to (Ornek.veri() to { d -> d.sekme = Sekme.Diger }),
        "13_araclar" to (Ornek.veri() to { d -> d.git(Ekran.Araclar) }),
        "14_koyu" to (Ornek.veri("koyu") to { _ -> }),
        "15_bos_ozet" to (Veri(araclar = listOf(Arac(1, "Toyota Corolla", "35 KL 909", YakitTuru.HIBRIT)), seciliArac = 1, ayar = Ayarlar(karsilamaGoruldu = true), sonId = 5) to { _ -> }),
        "16_diger_ekle" to (Ornek.veri() to { d -> d.git(Ekran.KayitDuzen(null, null)) }),
        "17_yol" to (Ornek.veri() to { d -> d.git(Ekran.YolHesap) }),
    )
    val sec = args.firstOrNull() ?: "hepsi"
    senaryolar.filterKeys { sec == "hepsi" || it.contains(sec) }.forEach { (ad, s) ->
        Depo.harita.clear()
        s.first?.let { Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), it)) }
        val d = UygulamaDurum(CoroutineScope(Dispatchers.Unconfined))
        s.second(d)
        d.mesaj = null
        val sahne = ImageComposeScene(1030, if (ad.endsWith("_uzun")) 5200 else 2288, Density(2.5f)) { App(d) }
        var t = 0L
        repeat(30) { sahne.render(t); t += 100_000_000L }
        val resim = sahne.render(t)
        File(klasor, "$ad.png").writeBytes(resim.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        sahne.close()
        println("ekran/$ad.png")
    }
    // Bildirim planı (örnek veride) — kontrol için
    val d = UygulamaDurum(CoroutineScope(Dispatchers.Unconfined)).also { Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), Ornek.veri())) }
    UygulamaDurum(CoroutineScope(Dispatchers.Unconfined)).v.planlar().take(8).forEach { println("plan: ${it.gun}.${it.ay}.${it.yil} ${it.baslik} — ${it.metin}") }
    if (d.v.araclar.isEmpty()) println("(boş başlangıç)")
    kotlin.system.exitProcess(0)
}
