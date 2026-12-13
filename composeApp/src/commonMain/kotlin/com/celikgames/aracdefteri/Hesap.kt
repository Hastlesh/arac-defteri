package com.celikgames.aracdefteri

import kotlinx.serialization.Serializable

/** Aracın bilinen en büyük kilometresi: elle yazılan ya da kayıtlardaki */
fun Veri.guncelKm(aracId: Int): Int =
    maxOf(araclar.firstOrNull { it.id == aracId }?.km ?: 0, kayitlar.filter { it.aracId == aracId }.maxOfOrNull { it.km } ?: 0)

fun Veri.aracKayitlari(aracId: Int): List<Kayit> = kayitlar.filter { it.aracId == aracId }

/* ------------------------------------------------------------ yakıt tüketimi */

/**
 * kesin: tam depodan tam depoya (aradaki kısmi dolumlar dahil) — en doğru yöntem.
 * yaklasik: ilk ve son dolum arasındaki km'ye, son dolum hariç alınan yakıt (tam depo şartı yok; rakiplerde yoktu).
 * Değerler 100 km'de litre (elektrikte kWh).
 */
data class Tuketim(val cins: YakitCinsi, val kesin: Double?, val yaklasik: Double?, val dolum: Int, val litreYuz: Long)

fun Veri.tuketim(aracId: Int, cins: YakitCinsi): Tuketim {
    val hepsi = kayitlar.filter { it.aracId == aracId && it.tur == KayitTuru.YAKIT && it.cins == cins && it.litreYuz > 0 }
    val l = hepsi.filter { it.km > 0 }.sortedWith(compareBy({ it.km }, { it.gun }, { it.id }))
    var topL = 0L; var topKm = 0L; var sonTam = -1
    for ((i, k) in l.withIndex()) {
        if (!k.tamDepo) continue
        if (sonTam >= 0) {
            val km = k.km - l[sonTam].km
            if (km > 0) { topKm += km; topL += l.subList(sonTam + 1, i + 1).sumOf { it.litreYuz.toLong() } }
        }
        sonTam = i
    }
    val kesin = if (topKm >= 50) topL / 100.0 / topKm * 100 else null
    val mesafe = if (l.size >= 2) l.last().km - l.first().km else 0
    val yaklasik = if (mesafe >= 50) l.dropLast(1).sumOf { it.litreYuz.toLong() } / 100.0 / mesafe * 100 else null
    return Tuketim(cins, kesin, yaklasik, hepsi.size, hepsi.sumOf { it.litreYuz.toLong() })
}

/** Km başına yakıt maliyeti (kuruş): ilk ve son dolum arası, son dolum hariç (benzin + LPG birlikte) */
fun Veri.kmYakitMaliyeti(aracId: Int): Double? {
    val l = kayitlar.filter { it.aracId == aracId && it.tur == KayitTuru.YAKIT && it.km > 0 && it.tutar > 0 }.sortedWith(compareBy({ it.km }, { it.gun }))
    if (l.size < 2) return null
    val km = l.last().km - l.first().km
    if (km < 50) return null
    return l.dropLast(1).sumOf { it.tutar }.toDouble() / km
}

/** Ortalama yakıt litre fiyatı (kuruş), son 5 dolum */
fun Veri.sonLitreFiyati(aracId: Int, cins: YakitCinsi): Long? =
    kayitlar.filter { it.aracId == aracId && it.tur == KayitTuru.YAKIT && it.cins == cins && it.litreYuz > 0 && it.tutar > 0 }
        .sortedByDescending { it.gun }.firstOrNull()?.let { it.tutar * 100 / it.litreYuz }

/** 100 km'de litre → "6,4" */
fun ondalik(x: Double, basamak: Int = 1): String {
    val c = if (basamak == 1) 10.0 else 100.0
    val r = kotlin.math.round(x * c) / c
    val s = r.toString()
    val tam = s.substringBefore('.'); val kes = s.substringAfter('.', "").padEnd(basamak, '0').take(basamak)
    return if (kes.all { it == '0' }) tam else "$tam,${kes.trimEnd('0')}"
}

/* ------------------------------------------------------------ masraf özeti */

data class Ozet(val buAy: Long, val gecenAy: Long, val buYil: Long, val turlere: List<Pair<KayitTuru, Long>>, val aylik: List<Pair<Int, Long>>)

fun Veri.ozet(aracId: Int, bugun: Int = Tarih.bugun()): Ozet {
    val l = aracKayitlari(aracId)
    val ay = Tarih.ayNo(bugun)
    val yil = Tarih.ymd(bugun)[0]
    val buYil = l.filter { Tarih.ymd(it.gun)[0] == yil }
    return Ozet(
        buAy = l.filter { Tarih.ayNo(it.gun) == ay }.sumOf { it.tutar },
        gecenAy = l.filter { Tarih.ayNo(it.gun) == ay - 1 }.sumOf { it.tutar },
        buYil = buYil.sumOf { it.tutar },
        turlere = buYil.groupBy { it.tur }.map { (t, k) -> t to k.sumOf { it.tutar } }.filter { it.second > 0 }.sortedByDescending { it.second },
        aylik = (ay - 11..ay).map { a -> a to l.filter { Tarih.ayNo(it.gun) == a }.sumOf { it.tutar } },
    )
}

/* ------------------------------------------------------------ hatırlatmalar */

enum class Aciliyet { GECTI, YAKIN, YAKLASIYOR, RAHAT }

fun Hatirlatma.kalanGun(bugun: Int): Int? = if (gun > 0) gun - bugun else null
fun Hatirlatma.kalanKm(guncelKm: Int): Int? = if (km > 0) km - guncelKm else null

fun Hatirlatma.aciliyet(bugun: Int, guncelKm: Int): Aciliyet {
    val g = kalanGun(bugun); val k = kalanKm(guncelKm)
    return when {
        (g != null && g < 0) || (k != null && k <= 0) -> Aciliyet.GECTI
        (g != null && g <= 7) || (k != null && k <= 500) -> Aciliyet.YAKIN
        (g != null && g <= 30) || (k != null && k <= 2000) -> Aciliyet.YAKLASIYOR
        else -> Aciliyet.RAHAT
    }
}

/** Sıralama: en acil önce (km farkı kabaca günlük 40 km sayılır) */
fun Hatirlatma.siraDegeri(bugun: Int, guncelKm: Int): Int =
    minOf(kalanGun(bugun) ?: 1_000_000, kalanKm(guncelKm)?.let { it / 40 } ?: 1_000_000)

fun Hatirlatma.durumMetni(bugun: Int, guncelKm: Int): String {
    val parcalar = mutableListOf<String>()
    if (gun > 0) parcalar += "${Tarih.orta(gun)} · ${Tarih.kalanMetni(gun)}"
    kalanKm(guncelKm)?.let { k -> parcalar += if (k > 0) "${binlik(km)} km'de · ${binlik(k)} km kaldı" else "${binlik(km)} km'de · ${binlik(-k)} km geçti" }
    return parcalar.joinToString("\n").ifEmpty { "Tarih yok" }
}

/** "Yaptım": tarihi tekrar ayı kadar, km'yi aralık kadar ileri al. Tekrar yoksa null (hatırlatma biter). */
fun Hatirlatma.sonraki(yapilanGun: Int, guncelKm: Int): Hatirlatma? {
    val yeniGun = if (gun > 0 && tekrarAy > 0) Tarih.ayEkle(if (tur == HatirlatmaTuru.MTV) gun else yapilanGun, tekrarAy) else 0
    val yeniKm = if (km > 0 && kmAralik > 0) maxOf(guncelKm, km - kmAralik) + kmAralik else 0
    if (yeniGun == 0 && yeniKm == 0) return null
    return copy(gun = yeniGun, km = yeniKm)
}

/* ------------------------------------------------------------ ceza puanı */

/** Son 365 günde (tebliğ tarihine göre) toplanan ceza puanı */
fun Veri.cezaPuani(bugun: Int = Tarih.bugun()): Int =
    kayitlar.filter { it.tur == KayitTuru.CEZA && it.gun > bugun - 365 && it.gun <= bugun }.sumOf { it.cezaPuan }

/** Tebliğden itibaren 15 gün içinde ödenen ceza dörtte bir indirimli (son gün) */
fun Kayit.indirimSonGun(): Int = gun + 15

fun Kayit.indirimliTutar(): Long = tutar * 3 / 4

/* ------------------------------------------------------------ bildirim planı */

/** Telefona kurulacak tek bir bildirim (yerel saatle) */
@Serializable
data class Planli(val no: Int, val yil: Int, val ay: Int, val gun: Int, val dakika: Int, val baslik: String, val metin: String)

/** Önümüzdeki bildirimler: hatırlatmaların X gün öncesi + son gün, ödenmemiş cezada indirim bitmeden 2 gün önce. En fazla 60 (iPhone sınırı 64). */
fun Veri.planlar(bugun: Int = Tarih.bugun()): List<Planli> {
    val l = mutableListOf<Triple<Int, String, String>>()
    val cokArac = araclar.size > 1
    fun aracAdi(id: Int) = araclar.firstOrNull { it.id == id }?.let { a -> if (cokArac || a.plaka.isNotBlank()) " · " + (a.plaka.ifBlank { a.ad }) else "" } ?: ""
    for (h in hatirlatmalar) {
        if (!h.acik || h.gun <= 0 || araclar.none { it.id == h.aracId }) continue
        for (once in (ayar.onceGun + 0).distinct().sortedDescending()) {
            val t = h.gun - once
            if (t < bugun) continue
            val metin = when (once) {
                0 -> "Bugün son gün (${Tarih.orta(h.gun)})"
                1 -> "Yarın son gün (${Tarih.orta(h.gun)})"
                else -> "$once gün kaldı: ${Tarih.orta(h.gun)}"
            }
            l += Triple(t, "${h.tur.emoji} ${h.baslik}${aracAdi(h.aracId)}", metin)
        }
    }
    for (k in kayitlar) {
        if (k.tur != KayitTuru.CEZA || k.odendi || k.tutar <= 0) continue
        val t = k.indirimSonGun() - 2
        if (t >= bugun) l += Triple(t, "🚨 Trafik cezası${aracAdi(k.aracId)}", "İndirimli ödeme için son 2 gün: ${Para.yaz(k.indirimliTutar())}")
    }
    return l.sortedBy { it.first }.take(60).mapIndexed { n, (g, b, m) ->
        val t = Tarih.ymd(g)
        Planli(n, t[0], t[1], t[2], ayar.saat, b, m)
    }
}
