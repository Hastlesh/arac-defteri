package com.celikgames.aracdefteri

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Resmî kurumların kendi siteleri (yalnız bağlantı; veri çekilmez) */
object Baglanti {
    const val TUVTURK = "https://www.tuvturk.com.tr"
    const val EDEVLET = "https://www.turkiye.gov.tr"
    const val GIB = "https://dijital.gib.gov.tr"
}

/* ---------------------------------------------------------------- liste */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HatirlatmalarEkrani(d: UygulamaDurum) {
    val a = d.arac ?: return
    val bugun = Tarih.bugun(); val km = d.km
    val liste = d.v.hatirlatmalar.filter { it.aracId == a.id }.sortedBy { it.siraDegeri(bugun, km) }
    val eksik = listOf(HatirlatmaTuru.MUAYENE, HatirlatmaTuru.SIGORTA, HatirlatmaTuru.KASKO, HatirlatmaTuru.MTV, HatirlatmaTuru.YAG, HatirlatmaTuru.LASTIK, HatirlatmaTuru.EHLIYET)
        .filter { t -> liste.none { it.tur == t } }
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Hatırlatmalar · ${a.plaka.ifBlank { a.ad }}", null) {
            TextButton({ d.git(Ekran.HatirlatmaDuzen(null)) }) { Text("+ Ekle", fontWeight = FontWeight.Bold) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (liste.isEmpty()) BosDurum("🔔", "Hatırlatma yok", "Aşağıdan muayene, sigorta, MTV gibi tarihlerini ekle. Zamanı yaklaşınca telefonuna bildirim gelir.")
            else Kart(ic = 6.dp) { liste.forEach { h -> HatirlatmaSatiri(d, h, bugun, km) } }

            if (eksik.isNotEmpty()) {
                BolumBaslik("Ekleyebileceklerin")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    eksik.forEach { t -> SecimHap("${t.emoji} ${t.ad}", false) { d.git(Ekran.HatirlatmaDuzen(null, t)) } }
                    SecimHap("🔔 Başka bir şey", false) { d.git(Ekran.HatirlatmaDuzen(null, HatirlatmaTuru.OZEL)) }
                }
            }

            BolumBaslik("Bildirim ayarı")
            Kart {
                Text("Kaç gün önce haber vereyim?", fontWeight = FontWeight.Bold)
                Soluk("Seçtiğin günlerde ve son gün sabahı bir bildirim. Fazlası yok.", boyut = 12.5.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 15, 7, 3, 1).forEach { g ->
                        val secili = g in d.v.ayar.onceGun
                        SecimHap("$g gün", secili) { d.ayar { it.copy(onceGun = if (secili) it.onceGun - g else (it.onceGun + g).sortedDescending()) } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Saat", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(9, 10, 12, 18, 20).forEach { s -> SecimHap("${s.toString().padStart(2, '0')}:00", d.v.ayar.saat == s * 60) { d.ayar { it.copy(saat = s * 60) } } }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/* ---------------------------------------------------------------- ekle / düzenle */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HatirlatmaDuzenEkrani(d: UygulamaDurum, e: Ekran.HatirlatmaDuzen) {
    val a = d.arac ?: return
    val h0 = e.h
    val b = e.bellek
    var tur by b.hatirla("tur") { h0?.tur ?: e.tur }
    var ad by b.hatirla("ad") { h0?.ad ?: "" }
    var gun by b.hatirla("gun") { h0?.gun ?: if (e.tur == HatirlatmaTuru.MTV) Tarih.sonrakiMtv() else 0 }
    var km by b.hatirla("km") { h0?.km?.takeIf { it > 0 }?.toString() ?: "" }
    var kmAralik by b.hatirla("kmAralik") { h0?.kmAralik?.takeIf { it > 0 }?.toString() ?: if (e.tur == HatirlatmaTuru.YAG) "10000" else "" }
    var tekrar by b.hatirla("tekrar") { h0?.tekrarAy ?: (e.tur?.tekrarAy ?: 0) }
    var silSor by remember { mutableStateOf(false) }
    var yaptimSor by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        UstCubuk(if (h0 == null) (tur?.let { "${it.emoji} ${it.ad}" } ?: "Neyi hatırlatayım?") else h0.baslik, { d.geri() }) {
            if (h0 != null) IconButton({ silSor = true }) { Icon(Icons.Rounded.DeleteOutline, "Sil", tint = Renk.Gider) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (tur == null || h0 != null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HatirlatmaTuru.entries.forEach { t ->
                        SecimHap("${t.emoji} ${t.ad}", tur == t) {
                            tur = t
                            if (h0 == null) {
                                tekrar = t.tekrarAy
                                if (t == HatirlatmaTuru.MTV && gun == 0) gun = Tarih.sonrakiMtv()
                                if (t == HatirlatmaTuru.YAG && kmAralik.isEmpty()) kmAralik = "10000"
                            }
                        }
                    }
                }
            }
            val t = tur ?: return@Column

            if (t == HatirlatmaTuru.OZEL || h0 != null) Kutu(ad, { ad = it.take(40) }, if (t == HatirlatmaTuru.OZEL) "Ne hatırlatılsın?" else "Ad (isteğe bağlı)", sayi = false, ipucu = "Örn. Triger değişimi")

            TarihSatiri(when (t) {
                HatirlatmaTuru.MUAYENE -> "Muayenenin son günü"
                HatirlatmaTuru.SIGORTA, HatirlatmaTuru.KASKO -> "Poliçe bitiş tarihi"
                HatirlatmaTuru.MTV -> "Son ödeme günü"
                HatirlatmaTuru.EHLIYET -> "Ehliyetin geçerlilik bitişi"
                else -> "Tarih"
            }, gun, { gun = it }, temizle = if (t == HatirlatmaTuru.YAG || t == HatirlatmaTuru.OZEL) ({ gun = 0 }) else null)

            Soluk(when (t) {
                HatirlatmaTuru.MUAYENE -> "Tarihi ruhsatta ya da son muayene raporunda görürsün. Hususi otomobilde ilk muayene 3 yıl, sonra 2 yılda bir."
                HatirlatmaTuru.SIGORTA -> "Zorunlu trafik sigortası 1 yıllık. Bitmeden yenilemezsen trafikte ceza yazılabilir."
                HatirlatmaTuru.MTV -> "Motorlu Taşıtlar Vergisi yılda 2 taksit: Ocak ve Temmuz sonuna kadar."
                HatirlatmaTuru.YAG -> "Tarih ya da kilometre, hangisi önce gelirse. Km'yi Özet ekranından güncelleyebilirsin."
                HatirlatmaTuru.LASTIK -> "Kış lastiği genelde Kasım–Nisan arası takılır."
                else -> ""
            }, boyut = 12.5.sp)

            if (t == HatirlatmaTuru.YAG || t == HatirlatmaTuru.OZEL || t == HatirlatmaTuru.LASTIK) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Kutu(km, { km = it.filter { c -> c.isDigit() }.take(7) }, "Hangi km'de?", Modifier.weight(1f), sonEk = "km", tamSayi = true,
                        ipucu = d.km.takeIf { it > 0 }?.let { "${it + (kmOku(kmAralik) ?: 10000)}" })
                    Kutu(kmAralik, { kmAralik = it.filter { c -> c.isDigit() }.take(6) }, "Her kaç km?", Modifier.weight(1f), sonEk = "km", tamSayi = true)
                }
                if (d.km > 0) Soluk("Aracın şu an ${binlik(d.km)} km.", boyut = 12.5.sp)
            }

            Text("Tekrar", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Tekrarlama", 6 to "6 ayda bir", 12 to "Yılda bir", 24 to "2 yılda bir", 120 to "10 yılda bir").forEach { (ay, metin) ->
                    SecimHap(metin, tekrar == ay) { tekrar = ay }
                }
            }

            when (t) {
                HatirlatmaTuru.MUAYENE -> IkinciDugme("TÜVTÜRK'ten randevu al (resmî site)") { baglantiAc(Baglanti.TUVTURK) }
                HatirlatmaTuru.MTV -> IkinciDugme("MTV öde / sorgula (GİB, resmî site)") { baglantiAc(Baglanti.GIB) }
                HatirlatmaTuru.EHLIYET -> IkinciDugme("e-Devlet (resmî site)") { baglantiAc(Baglanti.EDEVLET) }
                else -> {}
            }
            if (h0 != null) IkinciDugme("✅ Yaptım, sonrakine kur", renk = Renk.Tamam) { yaptimSor = true }
            Spacer(Modifier.height(8.dp))
        }
        val t = tur
        if (t != null) {
            val kmH = kmOku(km) ?: 0
            val gecerli = gun > 0 || kmH > 0
            Column(Modifier.padding(16.dp)) {
                BuyukDugme(if (h0 == null) "Hatırlatmayı kur" else "Kaydet", etkin = gecerli) {
                    d.hatirlatmaKaydet(Hatirlatma(h0?.id ?: 0, a.id, t, ad.trim(), gun, kmH, tekrar, kmOku(kmAralik) ?: 0))
                    titret(true); d.geri()
                }
            }
        }
    }

    if (yaptimSor && h0 != null) {
        AlertDialog({ yaptimSor = false }, title = { Text("${h0.tur.emoji} ${h0.baslik} yapıldı mı?") },
            text = { Text(if (h0.tekrarAy > 0 || h0.kmAralik > 0) "Bir sonraki döneme kurarım. Masrafını da eklemek istersen Masraflar'dan ekleyebilirsin." else "Tekrar seçili değil; hatırlatma kaldırılacak.") },
            confirmButton = {
                TextButton({
                    yaptimSor = false; d.yapildi(h0); d.geri()
                    h0.tur.kayit?.let { kt -> d.git(Ekran.KayitDuzen(null, kt)) }
                }) { Text("Evet, masrafını da ekle") }
            },
            dismissButton = { TextButton({ yaptimSor = false; d.yapildi(h0); d.geri() }) { Text("Evet") } })
    }
    if (silSor && h0 != null) {
        AlertDialog({ silSor = false }, title = { Text("Hatırlatma silinsin mi?") }, text = { Text(h0.baslik) },
            confirmButton = { TextButton({ silSor = false; d.hatirlatmaSil(h0); d.geri() }) { Text("Sil", color = Renk.Gider) } },
            dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } })
    }
}
