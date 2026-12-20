package com.celikgames.aracdefteri

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Sekme(val ad: String) { Ozet("Özet"), Kayitlar("Masraflar"), Hatirlatmalar("Hatırlatma"), Diger("Diğer") }

sealed class Ekran {
    data object Ana : Ekran()
    /** yeni kayıt (tur) ya da düzenleme (kayit) */
    data class KayitDuzen(val kayit: Kayit?, val tur: KayitTuru? = null) : Ekran() { val bellek = mutableMapOf<String, Any>() }
    data class HatirlatmaDuzen(val h: Hatirlatma?, val tur: HatirlatmaTuru? = null) : Ekran() { val bellek = mutableMapOf<String, Any>() }
    /** aracId null = yeni araç; ilk = karşılama (ilk araç) */
    data class AracDuzen(val aracId: Int?, val ilk: Boolean = false) : Ekran() { val bellek = mutableMapOf<String, Any>() }
    data object Araclar : Ekran()
    data object Ceza : Ekran()
    data object YolHesap : Ekran()
}

class UygulamaDurum(private val kapsam: CoroutineScope) {
    var v by mutableStateOf(Veri())
        private set
    var sekme by mutableStateOf(Sekme.Ozet)
    val yigin = mutableStateListOf<Ekran>()
    val ekran: Ekran get() = yigin.lastOrNull() ?: Ekran.Ana
    var mesaj by mutableStateOf<String?>(null)
    /** Masraflar sekmesinde tür süzgeci (null = hepsi) */
    var suzgec by mutableStateOf<KayitTuru?>(null)

    init {
        Depo.oku("veri")?.let { s -> runCatching { v = JSON.decodeFromString(Veri.serializer(), s) } }
        if (v.araclar.isEmpty()) yigin += Ekran.AracDuzen(null, ilk = true)
    }

    val arac: Arac? get() = v.araclar.firstOrNull { it.id == v.seciliArac } ?: v.araclar.firstOrNull()
    val aracId: Int get() = arac?.id ?: 0
    val km: Int get() = v.guncelKm(aracId)

    /* ---------------- gezinme ---------------- */

    fun git(e: Ekran) { yigin += e }
    fun geri(): Boolean {
        if (yigin.isEmpty()) {
            if (sekme != Sekme.Ozet) { sekme = Sekme.Ozet; return true }
            return false
        }
        val son = yigin.last()
        if (son is Ekran.AracDuzen && son.ilk) return false
        yigin.removeAt(yigin.lastIndex); return true
    }

    /* ---------------- kayıt ---------------- */

    private var kaydetIsi: Job? = null
    private fun degistir(bildirimDegisir: Boolean = false, f: (Veri) -> Veri) {
        v = f(v)
        kaydetIsi?.cancel()
        kaydetIsi = kapsam.launch { delay(400); hemenKaydet() }
        if (bildirimDegisir) bildirimleriKur()
    }
    fun hemenKaydet() { runCatching { Depo.yaz("veri", JSON.encodeToString(Veri.serializer(), v)) } }

    private fun yeniId(): Int { val n = v.sonId + 1; v = v.copy(sonId = n); return n }

    fun bildirimleriKur() { runCatching { Bildirim.kur(v.planlar()) } }

    fun kayitKaydet(k: Kayit): Kayit {
        val y = if (k.id == 0) k.copy(id = yeniId()) else k
        degistir(bildirimDegisir = y.tur == KayitTuru.CEZA) { it.copy(kayitlar = (it.kayitlar.filter { x -> x.id != y.id } + y).sortedWith(compareBy({ x -> x.gun }, { x -> x.id }))) }
        mesaj = if (k.id == 0) "${y.tur.emoji} Kaydedildi" else "Değişiklik kaydedildi"
        return y
    }

    private var silinen: Kayit? = null
    fun kayitSil(k: Kayit) {
        silinen = k
        degistir(bildirimDegisir = k.tur == KayitTuru.CEZA) { it.copy(kayitlar = it.kayitlar.filter { x -> x.id != k.id }) }
        mesaj = "Silindi"
    }
    fun geriAl() {
        silinen?.let { s -> degistir(true) { it.copy(kayitlar = (it.kayitlar + s).sortedWith(compareBy({ x -> x.gun }, { x -> x.id }))) } }
        silinen = null; mesaj = "Geri alındı"
    }
    val geriAlinabilir: Boolean get() = silinen != null && mesaj == "Silindi"

    fun cezaOdendi(k: Kayit) { kayitKaydet(k.copy(odendi = true)); mesaj = "Ödendi olarak işaretlendi" }

    /* ---------------- hatırlatma ---------------- */

    private var izinIstendi = false

    fun hatirlatmaKaydet(h: Hatirlatma) {
        val y = if (h.id == 0) h.copy(id = yeniId()) else h
        degistir(true) { it.copy(hatirlatmalar = it.hatirlatmalar.filter { x -> x.id != y.id } + y) }
        mesaj = if (h.id == 0) "${y.tur.emoji} Hatırlatma kuruldu" else "Hatırlatma güncellendi"
        if (!izinIstendi) { izinIstendi = true; Bildirim.izinIste { ok -> if (ok) bildirimleriKur() else mesaj = "Bildirim izni kapalı; hatırlatmalar yalnız uygulamada görünür" } }
    }

    fun hatirlatmaSil(h: Hatirlatma) {
        degistir(true) { it.copy(hatirlatmalar = it.hatirlatmalar.filter { x -> x.id != h.id }) }
        mesaj = "Hatırlatma silindi"
    }

    /** "Yaptım": sonraki döneme kur (tekrar yoksa kaldır) */
    fun yapildi(h: Hatirlatma) {
        val s = h.sonraki(Tarih.bugun(), v.guncelKm(h.aracId))
        degistir(true) { it.copy(hatirlatmalar = it.hatirlatmalar.filter { x -> x.id != h.id } + listOfNotNull(s)) }
        mesaj = if (s == null) "✅ Tamamlandı" else "✅ Sonraki: " + listOfNotNull(s.gun.takeIf { it > 0 }?.let { Tarih.orta(it) }, s.km.takeIf { it > 0 }?.let { "${binlik(it)} km" }).joinToString(" · ")
    }

    /* ---------------- araç ---------------- */

    fun aracKaydet(a: Arac, ilk: Boolean = false): Arac {
        val y = if (a.id == 0) a.copy(id = yeniId()) else a
        degistir(true) {
            it.copy(
                araclar = if (it.araclar.any { x -> x.id == y.id }) it.araclar.map { x -> if (x.id == y.id) y else x } else it.araclar + y,
                seciliArac = if (a.id == 0) y.id else it.seciliArac,
            )
        }
        if (ilk) {
            ayar { it.copy(karsilamaGoruldu = true) }
            yigin.clear(); sekme = Sekme.Ozet
            mesaj = "Hazır! Şimdi hatırlatmalarını kurabilirsin"
        } else mesaj = if (a.id == 0) "🚗 Araç eklendi" else "Araç güncellendi"
        return y
    }

    fun aracSec(id: Int) { degistir { it.copy(seciliArac = id) }; mesaj = "${arac?.ad} seçildi" }

    fun aracSil(id: Int) {
        if (v.araclar.size <= 1) return
        degistir(true) {
            val l = it.araclar.filter { x -> x.id != id }
            it.copy(araclar = l, seciliArac = if (it.seciliArac == id) l.first().id else it.seciliArac,
                kayitlar = it.kayitlar.filter { x -> x.aracId != id }, hatirlatmalar = it.hatirlatmalar.filter { x -> x.aracId != id })
        }
        mesaj = "Araç ve kayıtları silindi"
    }

    fun kmGuncelle(km: Int) {
        val a = arac ?: return
        degistir { it.copy(araclar = it.araclar.map { x -> if (x.id == a.id) x.copy(km = km, kmGun = Tarih.bugun()) else x }) }
        mesaj = "Kilometre güncellendi"
    }

    /* ---------------- ayarlar ---------------- */

    fun ayar(f: (Ayarlar) -> Ayarlar) { degistir(true) { it.copy(ayar = f(it.ayar)) } }

    /* ---------------- yedek ---------------- */

    fun yedekPaylas() {
        hemenKaydet()
        val t = Tarih.ymd(Tarih.bugun())
        val ad = "pdf/AracDefteri_yedek_${t[0]}-${t[1].toString().padStart(2, '0')}-${t[2].toString().padStart(2, '0')}.json"
        if (Cihaz.dosyaYaz(ad, JSON.encodeToString(Veri.serializer(), v).encodeToByteArray())) Cihaz.dosyaGonder(ad, "application/json") else mesaj = "Yedek dosyası yazılamadı"
    }

    fun yedektenYukle(metin: String): Boolean {
        val y = runCatching { JSON.decodeFromString(Veri.serializer(), metin.trim()) }.getOrNull() ?: return false
        if (y.araclar.isEmpty()) return false
        degistir(true) { y.copy(ayar = y.ayar.copy(karsilamaGoruldu = true)) }
        hemenKaydet(); yigin.clear(); sekme = Sekme.Ozet
        mesaj = "Yedek yüklendi: ${y.araclar.size} araç, ${y.kayitlar.size} kayıt"
        return true
    }

    fun yedekDosyasiSec() {
        Cihaz.dosyaSec { veri ->
            if (veri == null) return@dosyaSec
            if (!yedektenYukle(veri.decodeToString())) mesaj = "Bu dosya Araç Defteri yedeği değil"
        }
    }

    fun hepsiniSil() {
        degistir(true) { Veri(ayar = it.ayar.copy(karsilamaGoruldu = false)) }
        hemenKaydet(); yigin.clear(); yigin += Ekran.AracDuzen(null, ilk = true)
    }

    /** Excel'de açılan CSV (seçili araç) */
    fun excelPaylas() {
        val a = arac ?: return
        val sb = StringBuilder("﻿")
        fun h(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
        sb.append("Tarih;Tür;Tutar (TL);Km;Litre;Yakıt;Not\n")
        v.aracKayitlari(a.id).sortedBy { it.gun }.forEach { k ->
            sb.append(listOf(Tarih.noktali(k.gun), k.tur.ad, Para.duzenle(k.tutar).ifEmpty { "0" }, if (k.km > 0) "${k.km}" else "",
                if (k.litreYuz > 0) yuzlukYaz(k.litreYuz) else "", if (k.tur == KayitTuru.YAKIT) k.cins.ad else "", k.not).joinToString(";") { h(it) }).append('\n')
        }
        val ad = "pdf/AracDefteri_${dosyaAdi(a.plaka.ifBlank { a.ad })}.csv"
        if (Cihaz.dosyaYaz(ad, sb.toString().encodeToByteArray())) Cihaz.dosyaGonder(ad, "text/csv") else mesaj = "Dosya yazılamadı"
    }
}

/** Dosya adında Türkçe harf ve boşluk olmasın */
fun dosyaAdi(s: String): String {
    val tr = mapOf('ç' to 'c', 'Ç' to 'C', 'ğ' to 'g', 'Ğ' to 'G', 'ı' to 'i', 'İ' to 'I', 'ö' to 'o', 'Ö' to 'O', 'ş' to 's', 'Ş' to 'S', 'ü' to 'u', 'Ü' to 'U')
    return s.map { tr[it] ?: it }.joinToString("").map { if (it.isLetterOrDigit() && it.code < 128) it else '_' }.joinToString("")
        .replace(Regex("_+"), "_").trim('_').take(30).ifEmpty { "Arac" }
}
