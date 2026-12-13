package com.celikgames.aracdefteri

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------------------------------------- liste */

@Composable
fun KayitlarEkrani(d: UygulamaDurum) {
    val a = d.arac ?: return
    val hepsi = d.v.aracKayitlari(a.id)
    val turler = KayitTuru.entries.filter { t -> hepsi.any { it.tur == t } }
    val liste = hepsi.filter { d.suzgec == null || it.tur == d.suzgec }.sortedWith(compareByDescending<Kayit> { it.gun }.thenByDescending { it.id })
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Masraflar · ${a.plaka.ifBlank { a.ad }}", null) {
            TextButton({ d.git(Ekran.KayitDuzen(null, d.suzgec)) }) { Text("+ Ekle", fontWeight = FontWeight.Bold) }
        }
        if (turler.size > 1) Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecimHap("Hepsi", d.suzgec == null) { d.suzgec = null }
            turler.forEach { t -> SecimHap("${t.emoji} ${t.ad.substringBefore(" /")}", d.suzgec == t, Renk.tur(t)) { d.suzgec = t } }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (liste.isEmpty()) BosDurum("🧾", "Henüz masraf yok", "Yakıt, bakım, sigorta… ne harcadıysan ekle; ayda ve yılda ne kadar tuttuğunu gör.")
            liste.groupBy { Tarih.ayNo(it.gun) }.forEach { (ay, l) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Tarih.ayAdi(ay), Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Para.tam(l.sumOf { it.tutar }), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Kart(ic = 6.dp) { l.forEach { k -> KayitSatiri(k) { d.git(Ekran.KayitDuzen(k)) } } }
            }
            if (hepsi.isNotEmpty()) IkinciDugme("Excel'e aktar (ücretsiz)") { d.excelPaylas() }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun KayitSatiri(k: Kayit, tik: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = tik).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiKutu(k.tur.emoji, Renk.tur(k.tur).copy(alpha = 0.15f), 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(if (k.tur == KayitTuru.YAKIT) k.cins.ad else k.not.ifBlank { k.tur.ad }, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
            val alt = listOfNotNull(
                Tarih.kisa(k.gun),
                k.litreYuz.takeIf { it > 0 }?.let { "${yuzlukYaz(it)} ${k.cins.birim}" + if (!k.tamDepo) " (kısmi)" else "" },
                k.km.takeIf { it > 0 }?.let { "${binlik(it)} km" },
                k.cezaPuan.takeIf { k.tur == KayitTuru.CEZA && it > 0 }?.let { "$it puan" },
            ).joinToString(" · ")
            Soluk(alt, boyut = 12.5.sp, satir = 1)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(Para.yaz(k.tutar), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            if (k.tur == KayitTuru.CEZA && !k.odendi) Etiket("Ödenmedi", Renk.Gider)
        }
    }
}

/* ---------------------------------------------------------------- ekle / düzenle */

private val HAZIR_NOT = mapOf(
    KayitTuru.BAKIM to listOf("Yağ değişimi", "Periyodik bakım", "Filtreler", "Fren balatası", "Akü", "Triger seti", "Antifriz", "Silecek"),
    KayitTuru.LASTIK to listOf("Kış lastiği", "Yaz lastiği", "Lastik değişimi", "Rot balans", "Lastik oteli"),
    KayitTuru.YOL to listOf("Köprü", "Otoyol", "Otopark", "HGS yükleme"),
    KayitTuru.DIGER to listOf("Yedek parça", "Aksesuar", "Çekici", "Noter", "Değer kaybı"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KayitDuzenEkrani(d: UygulamaDurum, e: Ekran.KayitDuzen) {
    val a = d.arac ?: return
    val k0 = e.kayit
    val b = e.bellek
    var tur by b.hatirla("tur") { k0?.tur ?: e.tur }
    var gun by b.hatirla("gun") { k0?.gun ?: Tarih.bugun() }
    var tutar by b.hatirla("tutar") { k0?.tutar?.let { Para.duzenle(it) } ?: "" }
    var litre by b.hatirla("litre") { k0?.litreYuz?.takeIf { it > 0 }?.let { yuzlukYaz(it) } ?: "" }
    var cins by b.hatirla("cins") { k0?.cins ?: a.yakit.cinsler.first() }
    var tam by b.hatirla("tam") { k0?.tamDepo ?: true }
    var km by b.hatirla("km") { k0?.km?.takeIf { it > 0 }?.toString() ?: "" }
    var puan by b.hatirla("puan") { k0?.cezaPuan?.takeIf { it > 0 }?.toString() ?: "" }
    var odendi by b.hatirla("odendi") { k0?.odendi ?: false }
    var not by b.hatirla("not") { k0?.not ?: "" }
    var silSor by remember { mutableStateOf(false) }
    var eslesen by remember { mutableStateOf<Hatirlatma?>(null) }

    val tutarK = Para.oku(tutar) ?: 0
    val litreY = yuzlukOku(litre) ?: 0

    Column(Modifier.fillMaxSize()) {
        UstCubuk(if (k0 == null) (tur?.let { "${it.emoji} ${it.ad}" } ?: "Ne ekliyorsun?") else "Kaydı düzenle", { d.geri() }) {
            if (k0 != null) IconButton({ silSor = true }) { Icon(Icons.Rounded.DeleteOutline, "Sil", tint = Renk.Gider) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (tur == null || k0 != null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KayitTuru.entries.forEach { t -> SecimHap("${t.emoji} ${t.ad}", tur == t, Renk.tur(t)) { tur = t } }
                }
            }
            val t = tur ?: return@Column

            TarihSatiri(if (t == KayitTuru.CEZA) "Tebliğ tarihi (ceza eline geçtiği gün)" else "Tarih", gun, { gun = it })
            Kutu(tutar, { tutar = it.take(12) }, if (t == KayitTuru.CEZA) "Ceza tutarı (indirimsiz)" else "Tutar", sonEk = "₺", ipucu = "1.250,50")

            if (t == KayitTuru.YAKIT) {
                if (a.yakit.cinsler.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    a.yakit.cinsler.forEach { c -> SecimHap(c.ad, cins == c) { cins = c } }
                }
                Kutu(litre, { litre = it.take(8) }, if (cins == YakitCinsi.ELEKTRIK) "Kaç kWh?" else "Kaç litre?", sonEk = cins.birim, ipucu = "13,8")
                if (tutarK > 0 && litreY > 0) Soluk("${cins.birim} fiyatı: ${Para.yaz(tutarK * 100 / litreY, kurusGoster = true)}", boyut = 13.sp)
                Kart(ic = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Depoyu fulledim", fontWeight = FontWeight.Bold)
                            Soluk("Tüketimi en doğru böyle hesaplarım. Fullemediysen kapat; yine de sayılır.", boyut = 12.5.sp)
                        }
                        Switch(tam, { tam = it })
                    }
                }
            }

            if (t == KayitTuru.CEZA) {
                Text("Ceza puanı", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 10, 15, 20).forEach { p -> SecimHap(if (p == 0) "Puansız" else "$p puan", (puan.toIntOrNull() ?: 0) == p) { puan = if (p == 0) "" else "$p" } }
                }
                Kutu(puan, { puan = it.filter { c -> c.isDigit() }.take(3) }, "Puan (ceza tutanağında yazar)", sonEk = "puan", tamSayi = true)
                Kart(ic = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Ödendi", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Switch(odendi, { odendi = it })
                    }
                    if (!odendi && tutarK > 0) Soluk("Tebliğden itibaren 15 gün içinde ödersen dörtte bir indirim uygulanır: ${Para.yaz(tutarK * 3 / 4)} (son gün ${Tarih.orta(gun + 15)}). Bitmeden 2 gün önce hatırlatırım. Kesin tutar ve süre için e-Devlet'e bak.", boyut = 12.5.sp)
                }
            }

            Kutu(km, { km = it.filter { c -> c.isDigit() }.take(7) }, if (t == KayitTuru.YAKIT) "Kilometre (tüketim için)" else "Kilometre (isteğe bağlı)", sonEk = "km", tamSayi = true,
                ipucu = d.km.takeIf { it > 0 }?.toString())

            HAZIR_NOT[t]?.let { hazir ->
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hazir.forEach { h -> SecimHap(h, not == h) { not = h } }
                }
            }
            Kutu(not, { not = it.take(60) }, if (t == KayitTuru.BAKIM || t == KayitTuru.DIGER) "Ne yapıldı?" else "Not (isteğe bağlı)", sayi = false)
            Spacer(Modifier.height(8.dp))
        }
        val t = tur
        if (t != null) {
            val gecerli = tutarK > 0 || (t == KayitTuru.YAKIT && litreY > 0)
            Column(Modifier.padding(16.dp)) {
                BuyukDugme(if (k0 == null) "Kaydet" else "Değişikliği kaydet", etkin = gecerli) {
                    val y = d.kayitKaydet(Kayit(
                        k0?.id ?: 0, a.id, gun, t, tutar = tutarK, km = kmOku(km) ?: 0,
                        litreYuz = if (t == KayitTuru.YAKIT) litreY else 0, cins = cins, tamDepo = tam,
                        cezaPuan = if (t == KayitTuru.CEZA) puan.toIntOrNull() ?: 0 else 0,
                        odendi = if (t == KayitTuru.CEZA) odendi else true, not = not.trim(),
                    ))
                    titret(true)
                    // Yeni muayene/sigorta/bakım kaydı: ilgili hatırlatmayı ileri almayı öner
                    val h = if (k0 == null) d.v.hatirlatmalar.firstOrNull { it.aracId == a.id && it.acik && it.tur.kayit == y.tur && it.aciliyet(Tarih.bugun(), d.km) != Aciliyet.RAHAT } else null
                    if (h != null) eslesen = h else d.geri()
                }
            }
        }
    }

    eslesen?.let { h ->
        AlertDialog({ eslesen = null; d.geri() }, title = { Text("${h.tur.emoji} ${h.baslik}") },
            text = { Text("Bu kayıtla hatırlatma tamamlandı mı? Evet dersen bir sonraki tarihe kurarım.") },
            confirmButton = { TextButton({ d.yapildi(h); eslesen = null; d.geri() }) { Text("Evet, ileri al") } },
            dismissButton = { TextButton({ eslesen = null; d.geri() }) { Text("Hayır") } })
    }
    if (silSor && k0 != null) {
        AlertDialog({ silSor = false }, title = { Text("Kayıt silinsin mi?") }, text = { Text("${k0.tur.ad} · ${Para.yaz(k0.tutar)} · ${Tarih.kisa(k0.gun)}") },
            confirmButton = { TextButton({ silSor = false; d.kayitSil(k0); d.geri() }) { Text("Sil", color = Renk.Gider) } },
            dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
    }
}
