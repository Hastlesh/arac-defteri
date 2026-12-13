package com.celikgames.aracdefteri

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val JSON = Json { ignoreUnknownKeys = true; explicitNulls = false; encodeDefaults = true; coerceInputValues = true }

/** Aracın yakıt sistemi */
enum class YakitTuru(val ad: String) {
    BENZIN("Benzin"), DIZEL("Dizel"), LPG("Benzin + LPG"), HIBRIT("Hibrit"), ELEKTRIK("Elektrik");

    /** Bu araca alınabilecek yakıt cinsleri (ilk = varsayılan) */
    val cinsler: List<YakitCinsi> get() = when (this) {
        BENZIN, HIBRIT -> listOf(YakitCinsi.BENZIN)
        DIZEL -> listOf(YakitCinsi.MOTORIN)
        LPG -> listOf(YakitCinsi.LPG, YakitCinsi.BENZIN)
        ELEKTRIK -> listOf(YakitCinsi.ELEKTRIK)
    }
}

/** Bir yakıt alımının cinsi (benzin + LPG araçta ayrı ayrı izlenir) */
enum class YakitCinsi(val ad: String, val birim: String) {
    BENZIN("Benzin", "L"), MOTORIN("Motorin", "L"), LPG("LPG", "L"), ELEKTRIK("Elektrik", "kWh")
}

enum class KayitTuru(val ad: String, val emoji: String) {
    YAKIT("Yakıt", "⛽"),
    BAKIM("Bakım / servis", "🔧"),
    MUAYENE("Muayene", "📋"),
    SIGORTA("Trafik sigortası", "🛡️"),
    KASKO("Kasko", "🚘"),
    MTV("MTV", "🏛️"),
    CEZA("Trafik cezası", "🚨"),
    LASTIK("Lastik", "⚙️"),
    YOL("Köprü / otoyol / otopark", "🛣️"),
    YIKAMA("Yıkama", "🧽"),
    DIGER("Diğer", "🧾"),
}

/**
 * Bir masraf kaydı. Tutar kuruş. km = o günkü kilometre (0 = yazılmadı).
 * YAKIT: litreYuz = litre × 100 (13,8 L → 1380), cins, tamDepo (depo tamamen dolduruldu mu).
 * CEZA: gun = tebliğ tarihi, cezaPuan, odendi.
 */
@Serializable
data class Kayit(
    val id: Int,
    val aracId: Int,
    val gun: Int,
    val tur: KayitTuru,
    val tutar: Long = 0,
    val km: Int = 0,
    val litreYuz: Int = 0,
    val cins: YakitCinsi = YakitCinsi.BENZIN,
    val tamDepo: Boolean = true,
    val cezaPuan: Int = 0,
    val odendi: Boolean = true,
    val not: String = "",
)

/** Hatırlatma türü: varsayılan tekrar (ay) */
enum class HatirlatmaTuru(val ad: String, val emoji: String, val tekrarAy: Int, val kayit: KayitTuru?) {
    MUAYENE("Araç muayenesi", "📋", 24, KayitTuru.MUAYENE),
    SIGORTA("Trafik sigortası", "🛡️", 12, KayitTuru.SIGORTA),
    KASKO("Kasko", "🚘", 12, KayitTuru.KASKO),
    MTV("MTV ödemesi", "🏛️", 6, KayitTuru.MTV),
    YAG("Yağ bakımı", "🛢️", 12, KayitTuru.BAKIM),
    LASTIK("Kış / yaz lastiği", "⚙️", 6, KayitTuru.LASTIK),
    EHLIYET("Ehliyet yenileme", "📇", 0, null),
    OZEL("Diğer", "🔔", 0, null),
}

/**
 * Tarih ve/veya kilometreye bağlı hatırlatma. gun = son tarih (0 = tarih yok), km = hedef kilometre (0 = yok).
 * "Yaptım" denince tarih tekrarAy kadar, km kmAralik kadar ileri alınır.
 */
@Serializable
data class Hatirlatma(
    val id: Int,
    val aracId: Int,
    val tur: HatirlatmaTuru,
    val ad: String = "",
    val gun: Int = 0,
    val km: Int = 0,
    val tekrarAy: Int = 0,
    val kmAralik: Int = 0,
    val acik: Boolean = true,
) {
    val baslik: String get() = ad.ifBlank { tur.ad }
}

@Serializable
data class Arac(
    val id: Int,
    val ad: String = "Aracım",
    val plaka: String = "",
    val yakit: YakitTuru = YakitTuru.BENZIN,
    /** Elle yazılan güncel kilometre ve yazıldığı gün */
    val km: Int = 0,
    val kmGun: Int = 0,
)

@Serializable
data class Ayarlar(
    val tema: String = "",
    val karsilamaGoruldu: Boolean = false,
    /** Kaç gün önceden hatırlatılsın */
    val onceGun: List<Int> = listOf(30, 7, 1),
    /** Bildirim saati (gün içi dakika) */
    val saat: Int = 10 * 60,
)

@Serializable
data class Veri(
    val surum: Int = 1,
    val araclar: List<Arac> = emptyList(),
    val seciliArac: Int = 0,
    val kayitlar: List<Kayit> = emptyList(),
    val hatirlatmalar: List<Hatirlatma> = emptyList(),
    val ayar: Ayarlar = Ayarlar(),
    val sonId: Int = 1,
)

/* ------------------------------------------------------------ tarih (gün numarası) */

object Tarih {
    /** yıl/ay/gün → 1970-01-01'den beri gün */
    fun gunNo(y: Int, m: Int, d: Int): Int {
        val yy = if (m <= 2) y - 1 else y
        val era = (if (yy >= 0) yy else yy - 399) / 400
        val yoe = yy - era * 400
        val mp = (m + 9) % 12
        val doy = (153 * mp + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    /** gün → [yıl, ay, gün] */
    fun ymd(g: Int): IntArray {
        val z = g + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        return intArrayOf(yoe + era * 400 + (if (m <= 2) 1 else 0), m, d)
    }

    fun bugun(): Int { val t = yerelTarih(simdiMs()); return gunNo(t[0], t[1], t[2]) }

    /** 1=Pzt .. 7=Paz */
    fun haftaGunu(g: Int): Int = ((g + 3) % 7 + 7) % 7 + 1

    /** ay anahtarı: yıl*12 + (ay-1) */
    fun ayNo(g: Int): Int { val t = ymd(g); return t[0] * 12 + t[1] - 1 }
    fun ayBasi(ayNo: Int): Int = gunNo(ayNo / 12, ayNo % 12 + 1, 1)
    fun aySonu(ayNo: Int): Int = ayBasi(ayNo + 1) - 1

    /** n ay sonrası (ayın günü taşarsa ay sonuna çekilir: 31 Ocak + 1 ay = 28/29 Şubat) */
    fun ayEkle(g: Int, n: Int): Int {
        val t = ymd(g)
        val a = t[0] * 12 + t[1] - 1 + n
        return minOf(gunNo(a / 12, a % 12 + 1, 1) + t[2] - 1, aySonu(a))
    }

    val AYLAR = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
    val GUNLER = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")

    fun ayAdi(ayNo: Int) = "${AYLAR[ayNo % 12]} ${ayNo / 12}"
    fun kisa(g: Int): String { val t = ymd(g); return "${t[2]} ${AYLAR[t[1] - 1]}" }
    fun orta(g: Int): String { val t = ymd(g); return "${t[2]} ${AYLAR[t[1] - 1]} ${t[0]}" }
    fun uzun(g: Int): String { val t = ymd(g); return "${t[2]} ${AYLAR[t[1] - 1]} ${t[0]}, ${GUNLER[haftaGunu(g) - 1]}" }
    fun noktali(g: Int): String { val t = ymd(g); return "${t[2].toString().padStart(2, '0')}.${t[1].toString().padStart(2, '0')}.${t[0]}" }

    /** "Bugün" / "Yarın" / "3 gün sonra" / "2 gün geçti" */
    fun kalanMetni(g: Int): String = when (val k = g - bugun()) {
        0 -> "Bugün"
        1 -> "Yarın"
        -1 -> "Dün geçti"
        in 2..59 -> "$k gün kaldı"
        in 60..Int.MAX_VALUE -> "${k / 30} ay kaldı"
        else -> "${-k} gün geçti"
    }

    /** Sonraki MTV son ödeme günü: 31 Ocak ya da 31 Temmuz */
    fun sonrakiMtv(bugun: Int = bugun()): Int {
        val y = ymd(bugun)[0]
        return listOf(gunNo(y, 1, 31), gunNo(y, 7, 31), gunNo(y + 1, 1, 31)).first { it >= bugun }
    }
}

/* ------------------------------------------------------------ sayı okuma / yazma */

/** "13,8" / "13.8" / "1.234,5" → 1380 (×100); okunamazsa null */
fun yuzlukOku(metin: String): Int? = Para.oku(metin)?.takeIf { it < Int.MAX_VALUE }?.toInt()

/** 1380 → "13,8" */
fun yuzlukYaz(n: Int): String {
    val t = n / 100; val k = n % 100
    return if (k == 0) "$t" else "$t,${k.toString().padStart(2, '0').trimEnd('0')}"
}

/** "125.400" / "125400" → 125400 */
fun kmOku(metin: String): Int? = metin.filter { it.isDigit() }.take(8).toIntOrNull()

/** 125400 → "125.400" */
fun binlik(n: Int): String = (if (n < 0) "-" else "") + kotlin.math.abs(n).toString().reversed().chunked(3).joinToString(".").reversed()

/* ------------------------------------------------------------ para */

object Para {
    /** 123456 kuruş → "1.234,56 ₺" (kuruş 0 ise gösterilmez) */
    fun yaz(kurus: Long, kurusGoster: Boolean = false): String {
        val n = if (kurus < 0) -kurus else kurus
        val tl = n / 100; val kr = (n % 100).toInt()
        val tlMetin = tl.toString().reversed().chunked(3).joinToString(".").reversed()
        val govde = if (kr != 0 || kurusGoster) "$tlMetin,${kr.toString().padStart(2, '0')}" else tlMetin
        return (if (kurus < 0) "-" else "") + "$govde ₺"
    }

    /** Kuruşsuz yuvarlak gösterim */
    fun tam(kurus: Long): String = yaz(kotlin.math.round(kurus / 100.0).toLong() * 100)

    /** "1.234,5" / "1234.50" / "12" → kuruş; okunamazsa null */
    fun oku(metin: String): Long? {
        var s = metin.trim().replace(" ", "").replace("₺", "")
        if (s.isEmpty()) return null
        s = if (s.contains(',')) s.replace(".", "").replace(',', '.')
        else if (s.count { it == '.' } == 1 && s.substringAfter('.').length in 1..2) s
        else s.replace(".", "")
        val d = s.toDoubleOrNull() ?: return null
        if (d < 0 || d > 1e11) return null
        return kotlin.math.round(d * 100).toLong()
    }

    /** kuruş → düzenleme kutusu metni: "1234,5" */
    fun duzenle(kurus: Long): String {
        if (kurus == 0L) return ""
        val tl = kurus / 100; val kr = kurus % 100
        return if (kr == 0L) "$tl" else "$tl,${kr.toString().padStart(2, '0').trimEnd('0')}"
    }
}

/** Türkçe küçük harf (arama için) */
fun trKucuk(s: String): String = s.replace('I', 'ı').replace('İ', 'i').lowercase()

/** Plaka biçimi: "34abc123" → "34 ABC 123" */
fun plakaDuzenle(s: String): String {
    val t = s.uppercase().replace('İ', 'I').filter { it.isLetterOrDigit() }.take(9)
    val m = Regex("^(\\d{2})([A-Z]{1,3})(\\d{2,4})$").find(t) ?: return s.uppercase().take(12)
    return "${m.groupValues[1]} ${m.groupValues[2]} ${m.groupValues[3]}"
}
