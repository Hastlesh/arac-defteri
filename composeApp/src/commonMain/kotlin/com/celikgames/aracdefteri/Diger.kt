package com.celikgames.aracdefteri

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------------------------------------- diğer */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigerEkrani(d: UygulamaDurum) {
    var silSor by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Baslik("Diğer")
        Kart(ic = 6.dp) {
            Satir("🚗", "Araçlarım", "${d.v.araclar.size} araç · seçili: ${d.arac?.ad ?: "-"}") { d.git(Ekran.Araclar) }
            Satir("🚨", "Ceza puanı", "Son 1 yılda ${d.v.cezaPuani()} puan") { d.git(Ekran.Ceza) }
            Satir("🧮", "Yolculuk maliyeti", "Aracının tüketimiyle yol kaç TL tutar, kişi başı ne düşer") { d.git(Ekran.YolHesap) }
        }

        BolumBaslik("Resmî işlemler")
        Kart(ic = 6.dp) {
            Satir("📋", "Muayene randevusu", "TÜVTÜRK'ün kendi sitesi") { baglantiAc(Baglanti.TUVTURK) }
            Satir("🚨", "Trafik cezası / ceza puanı sorgula", "e-Devlet") { baglantiAc(Baglanti.EDEVLET) }
            Satir("🏛️", "MTV ödeme ve sorgulama", "Gelir İdaresi (GİB)") { baglantiAc(Baglanti.GIB) }
        }
        Soluk("Araç Defteri resmî bir uygulama değildir ve hiçbir kurumla bağlantısı yoktur. Bu düğmeler yalnız kurumların kendi sitelerini açar; senin bilgilerin oraya gönderilmez.", boyut = 12.sp)

        BolumBaslik("Yedek ve dışa aktarma")
        Kart(ic = 6.dp) {
            Satir("💾", "Yedeği kaydet / gönder", "Telefon değiştirirken bu dosyayı sakla") { d.yedekPaylas() }
            Satir("📂", "Yedekten geri yükle", "Daha önce kaydettiğin dosyayı seç") { d.yedekDosyasiSec() }
            Satir("📊", "Excel'e aktar", "Seçili aracın tüm masrafları (CSV)") { d.excelPaylas() }
        }

        BolumBaslik("Görünüm")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("" to "Telefona uy", "acik" to "Açık", "koyu" to "Koyu").forEach { (k, ad) -> SecimHap(ad, d.v.ayar.tema == k) { d.ayar { it.copy(tema = k) } } }
        }

        Kart(ic = 6.dp) {
            Satir("⭐", "Uygulamayı değerlendir", "Beğendiysen bir yıldız çok yardımcı olur") { magazaSayfasiAc() }
        }
        Kart {
            Text("Gizlilik", fontWeight = FontWeight.Bold)
            Soluk("Hesap açman gerekmez. Araç, masraf ve hatırlatma bilgilerin yalnız bu telefonda saklanır; sunucumuz yoktur. Uygulama ücretsizdir, yalnız alttaki küçük reklam şeridi vardır.", boyut = 13.sp)
        }
        TextButton({ silSor = true }, Modifier.fillMaxWidth()) { Text("Tüm verileri sil", color = Renk.Gider) }
        Spacer(Modifier.height(12.dp))
    }
    if (silSor) AlertDialog({ silSor = false }, title = { Text("Her şey silinsin mi?") },
        text = { Text("Tüm araçlar, masraflar ve hatırlatmalar silinir. Geri alınamaz. Önce yedek almak ister misin?") },
        confirmButton = { TextButton({ silSor = false; d.hepsiniSil() }) { Text("Hepsini sil", color = Renk.Gider) } },
        dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
}

@Composable
fun Satir(emoji: String, baslik: String, alt: String, tik: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = tik).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiKutu(emoji, MaterialTheme.colorScheme.primaryContainer, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(baslik, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Soluk(alt, boyut = 12.5.sp)
        }
        Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/* ---------------------------------------------------------------- araçlar */

@Composable
fun AraclarEkrani(d: UygulamaDurum) {
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Araçlarım", { d.geri() }) { TextButton({ d.git(Ekran.AracDuzen(null)) }) { Text("+ Ekle", fontWeight = FontWeight.Bold) } }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            d.v.araclar.forEach { a ->
                Kart(onClick = { d.aracSec(a.id); d.geri() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(a.id == d.aracId, { d.aracSec(a.id); d.geri() })
                        Column(Modifier.weight(1f)) {
                            Text(a.ad, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Soluk(listOf(a.plaka, a.yakit.ad, d.v.guncelKm(a.id).takeIf { it > 0 }?.let { "${binlik(it)} km" } ?: "").filter { it.isNotBlank() }.joinToString(" · "), boyut = 13.sp)
                        }
                        TextButton({ d.git(Ekran.AracDuzen(a.id)) }) { Text("Düzenle") }
                    }
                }
            }
            Soluk("Ailedeki diğer araçları ya da iş aracını da ekleyebilirsin; her aracın masrafı ve hatırlatmaları ayrı tutulur.", boyut = 12.5.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AracDuzenEkrani(d: UygulamaDurum, e: Ekran.AracDuzen) {
    val a0 = e.aracId?.let { id -> d.v.araclar.firstOrNull { it.id == id } }
    val b = e.bellek
    var ad by b.hatirla("ad") { a0?.ad ?: "" }
    var plaka by b.hatirla("plaka") { a0?.plaka ?: "" }
    var yakit by b.hatirla("yakit") { a0?.yakit ?: YakitTuru.BENZIN }
    var km by b.hatirla("km") { a0?.km?.takeIf { it > 0 }?.toString() ?: "" }
    var silSor by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        if (e.ilk) {
            GecisKart(Renk.anaGecis, Modifier.padding(14.dp)) {
                Text("🚗 Araç Defteri", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                Spacer(Modifier.height(6.dp))
                listOf("Muayene, sigorta, kasko ve MTV'yi zamanında hatırlatır", "Yakıt tüketimini ve km başına maliyeti hesaplar", "Hesap açmak yok; bilgiler yalnız telefonunda")
                    .forEach { Text("✓ $it", color = Color.White.copy(alpha = 0.92f), fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp)) }
            }
        } else UstCubuk(if (a0 == null) "Araç ekle" else "Aracı düzenle", { d.geri() }) {
            if (a0 != null && d.v.araclar.size > 1) IconButton({ silSor = true }) { Icon(Icons.Rounded.DeleteOutline, "Sil", tint = Renk.Gider) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (e.ilk) Text("Önce aracını tanıyalım", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Kutu(ad, { ad = it.take(30) }, "Marka / model", sayi = false, ipucu = "Örn. Fiat Egea")
            Kutu(plaka, { plaka = it.take(12) }, "Plaka (isteğe bağlı)", sayi = false, ipucu = "34 ABC 123")
            Text("Yakıt", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YakitTuru.entries.forEach { y -> SecimHap(y.ad, yakit == y) { yakit = y } }
            }
            if (yakit == YakitTuru.LPG) Soluk("LPG ve benzin alımlarını ayrı ayrı izlerim; ikisinin tüketimini ve toplam km maliyetini görürsün.", boyut = 12.5.sp)
            Kutu(km, { km = it.filter { c -> c.isDigit() }.take(7) }, "Şu anki kilometre (isteğe bağlı)", sonEk = "km", tamSayi = true)
            Spacer(Modifier.height(8.dp))
        }
        Column(Modifier.padding(16.dp)) {
            BuyukDugme(if (e.ilk) "Başla" else "Kaydet", etkin = ad.isNotBlank()) {
                val k = kmOku(km) ?: 0
                d.aracKaydet(Arac(a0?.id ?: 0, ad.trim(), plakaDuzenle(plaka.trim()).trim(), yakit, k, if (k > 0) Tarih.bugun() else 0), ilk = e.ilk)
                titret(true)
                if (!e.ilk) d.geri()
            }
            if (e.ilk) {
                Spacer(Modifier.height(6.dp))
                TextButton({ d.yedekDosyasiSec() }, Modifier.fillMaxWidth()) { Text("Yedeğim var, geri yükle") }
            }
        }
    }
    if (silSor && a0 != null) AlertDialog({ silSor = false }, title = { Text("${a0.ad} silinsin mi?") },
        text = { Text("Bu aracın tüm masrafları ve hatırlatmaları da silinir.") },
        confirmButton = { TextButton({ silSor = false; d.aracSil(a0.id); d.geri() }) { Text("Sil", color = Renk.Gider) } },
        dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
}

/* ---------------------------------------------------------------- ceza puanı */

@Composable
fun CezaEkrani(d: UygulamaDurum) {
    val bugun = Tarih.bugun()
    val puan = d.v.cezaPuani(bugun)
    val cezalar = d.v.kayitlar.filter { it.tur == KayitTuru.CEZA }.sortedByDescending { it.gun }
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Ceza puanı", { d.geri() }) { TextButton({ d.git(Ekran.KayitDuzen(null, KayitTuru.CEZA)) }) { Text("+ Ceza ekle", fontWeight = FontWeight.Bold) } }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$puan", fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, color = if (puan >= 70) Renk.Gider else MaterialTheme.colorScheme.onSurface)
                    Text(" / 100 puan", Modifier.padding(bottom = 8.dp), fontWeight = FontWeight.Bold)
                }
                Cubuk(puan / 100f, if (puan >= 70) Renk.Gider else Renk.Uyari, yukseklik = 12.dp)
                Spacer(Modifier.height(8.dp))
                Soluk(if (puan >= 100) "100 puanı doldurdun. Sürücü belgesine geçici olarak el konulabilir; e-Devlet'ten kontrol et."
                else "100 puana ${100 - puan} puan kaldı. Senin girdiğin cezalara göre, son 1 yıl (tebliğ tarihine göre) sayıldı.", boyut = 13.sp)
            }
            Soluk("Bir yıl içinde 100 ceza puanı dolarsa sürücü belgesi süreli olarak geri alınır. Resmî puanını e-Devlet'ten öğrenebilirsin; burada yalnız kendi yazdığın cezalar sayılır.", boyut = 12.5.sp)
            IkinciDugme("e-Devlet'te sorgula (resmî site)") { baglantiAc(Baglanti.EDEVLET) }

            if (cezalar.isEmpty()) BosDurum("🚨", "Ceza kaydı yok", "Ceza geldiğinde ekle: indirimli ödeme süresini hatırlatırım.")
            cezalar.forEach { k ->
                val arac = d.v.araclar.firstOrNull { it.id == k.aracId }
                Kart(onClick = { d.git(Ekran.KayitDuzen(k)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(k.not.ifBlank { "Trafik cezası" }, fontWeight = FontWeight.Bold)
                            Soluk(listOfNotNull(Tarih.orta(k.gun), arac?.let { it.plaka.ifBlank { it.ad } }, k.cezaPuan.takeIf { it > 0 }?.let { "$it puan" }).joinToString(" · "), boyut = 12.5.sp)
                        }
                        Text(Para.yaz(k.tutar), fontWeight = FontWeight.ExtraBold)
                    }
                    if (!k.odendi) {
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        val son = k.indirimSonGun()
                        Soluk(if (son >= bugun) "İndirimli öde: ${Para.yaz(k.indirimliTutar())} · son gün ${Tarih.orta(son)} (${Tarih.kalanMetni(son)})"
                        else "İndirim süresi ${Tarih.orta(son)} tarihinde bitti", boyut = 13.sp, renk = if (son >= bugun) Renk.Uyari else Renk.Gider)
                        Spacer(Modifier.height(6.dp))
                        IkinciDugme("Ödendi olarak işaretle", renk = Renk.Tamam) { d.cezaOdendi(k) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
