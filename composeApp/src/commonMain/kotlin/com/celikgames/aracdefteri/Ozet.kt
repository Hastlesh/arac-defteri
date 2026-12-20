package com.celikgames.aracdefteri

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OzetEkrani(d: UygulamaDurum) {
    val a = d.arac ?: return
    val bugun = Tarih.bugun()
    val km = d.km
    var kmAcik by remember { mutableStateOf(false) }
    val hl = d.v.hatirlatmalar.filter { it.aracId == a.id && it.acik }.sortedBy { it.siraDegeri(bugun, km) }
    val o = d.v.ozet(a.id, bugun)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Araç kartı
        GecisKart(Renk.anaGecis, onClick = { d.git(Ekran.Araclar) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(a.ad, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Text(listOf(a.plaka, a.yakit.ad).filter { it.isNotBlank() }.joinToString(" · "), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                }
                Text("🚗", fontSize = 40.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (km > 0) "${binlik(km)} km" else "Kilometre yazılmadı", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Text("Km güncelle", Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable { kmAcik = true }.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Yaklaşanlar
        BolumBaslik("Yaklaşanlar", if (hl.isNotEmpty()) "Hepsi" else null) { d.sekme = Sekme.Hatirlatmalar }
        if (hl.isEmpty()) {
            Kart {
                Text("Hiçbir tarihi kaçırma", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Soluk("Muayene, sigorta ve MTV tarihini bir kez yaz; zamanı gelmeden telefonuna hatırlatma gelsin.", boyut = 13.sp)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(HatirlatmaTuru.MUAYENE, HatirlatmaTuru.SIGORTA, HatirlatmaTuru.KASKO, HatirlatmaTuru.MTV, HatirlatmaTuru.YAG).forEach { t ->
                        SecimHap("${t.emoji} ${t.ad}", false) { d.git(Ekran.HatirlatmaDuzen(null, t)) }
                    }
                }
            }
        } else {
            Kart(ic = 6.dp) { hl.take(4).forEach { h -> HatirlatmaSatiri(d, h, bugun, km) } }
        }

        // Hızlı ekle
        BolumBaslik("Masraf ekle")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(KayitTuru.YAKIT, KayitTuru.BAKIM, KayitTuru.YOL, KayitTuru.CEZA).forEach { t ->
                SecimHap("${t.emoji} ${t.ad.substringBefore(" /")}", false, Renk.tur(t)) { d.git(Ekran.KayitDuzen(null, t)) }
            }
            SecimHap("➕ Diğer", false) { d.git(Ekran.KayitDuzen(null, null)) }
            SecimHap("🧮 Yol hesabı", false) { d.git(Ekran.YolHesap) }
        }

        // Masraf özeti
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OzetKutusu("Bu ay", Para.tam(o.buAy), Modifier.weight(1f))
            OzetKutusu("Geçen ay", Para.tam(o.gecenAy), Modifier.weight(1f))
            OzetKutusu("${Tarih.ymd(bugun)[0]}", Para.tam(o.buYil), Modifier.weight(1f))
        }

        // Yakıt
        val tuketimler = a.yakit.cinsler.map { d.v.tuketim(a.id, it) }.filter { it.dolum > 0 }
        val kmMaliyet = d.v.kmYakitMaliyeti(a.id)
        if (tuketimler.isNotEmpty()) {
            BolumBaslik("Yakıt")
            Kart {
                tuketimler.forEach { t ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        EmojiKutu(if (t.cins == YakitCinsi.ELEKTRIK) "🔌" else "⛽", Renk.tur(KayitTuru.YAKIT).copy(alpha = 0.15f), 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.cins.ad, fontWeight = FontWeight.Bold)
                            Soluk("${t.dolum} dolum · toplam ${yuzlukYaz((t.litreYuz).toInt())} ${t.cins.birim}", boyut = 12.5.sp)
                        }
                        // Benzin + LPG araçta benzin seyrek alınır: 100 km hesabı yanıltır, yalnız toplam gösterilir
                        if (a.yakit == YakitTuru.LPG && t.cins == YakitCinsi.BENZIN) Soluk("yedek yakıt", boyut = 12.sp)
                        else Column(horizontalAlignment = Alignment.End) {
                            val deger = t.kesin ?: t.yaklasik
                            Text(deger?.let { "${ondalik(it)} ${t.cins.birim}" } ?: "—", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Soluk(when { t.kesin != null -> "100 km'de"; t.yaklasik != null -> "100 km'de (yaklaşık)"; else -> "2 dolum + km gerekli" }, boyut = 12.sp)
                        }
                    }
                }
                if (kmMaliyet != null) {
                    Spacer(Modifier.height(6.dp))
                    Row { Soluk("Km başına yakıt", Modifier.weight(1f)); Text(Para.yaz(kotlin.math.round(kmMaliyet).toLong(), kurusGoster = true), fontWeight = FontWeight.Bold) }
                    Row { Soluk("100 km yakıt maliyeti", Modifier.weight(1f)); Text(Para.tam(kotlin.math.round(kmMaliyet * 100).toLong()), fontWeight = FontWeight.Bold) }
                }
                if (tuketimler.any { it.kesin == null }) Soluk("İpucu: depoyu fulletip km'yi yazınca tüketim kesinleşir. Kısmi dolumlar da sayılır.", boyut = 12.sp)
            }
        }

        // Son 12 ay
        if (o.aylik.any { it.second > 0 }) {
            BolumBaslik("Son 12 ay")
            Kart {
                val enCok = o.aylik.maxOf { it.second }.coerceAtLeast(1)
                Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                    o.aylik.forEach { (ay, t) ->
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.fillMaxWidth().height((100f * t / enCok).coerceAtLeast(if (t > 0) 3f else 1f).dp).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (ay == Tarih.ayNo(bugun)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    o.aylik.forEach { (ay, _) -> Text(Tarih.AYLAR[ay % 12].take(3), Modifier.weight(1f), fontSize = 9.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (o.turlere.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Soluk("${Tarih.ymd(bugun)[0]} dağılımı", boyut = 13.sp)
                    o.turlere.forEach { (t, tutar) ->
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Renk.tur(t)))
                            Spacer(Modifier.width(8.dp))
                            Text("${t.emoji} ${t.ad}", Modifier.weight(1f), fontSize = 14.sp)
                            Text(Para.tam(tutar), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Cubuk(tutar.toFloat() / o.buYil.coerceAtLeast(1), Renk.tur(t), yukseklik = 5.dp)
                    }
                }
            }
        }

        // Ceza puanı
        val puan = d.v.cezaPuani(bugun)
        if (d.v.kayitlar.any { it.tur == KayitTuru.CEZA && it.aracId == a.id }) {
            Kart(onClick = { d.git(Ekran.Ceza) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚨 Ceza puanı (son 1 yıl)", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("$puan / 100", fontWeight = FontWeight.ExtraBold, color = if (puan >= 70) Renk.Gider else MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(6.dp))
                Cubuk(puan / 100f, if (puan >= 70) Renk.Gider else Renk.Uyari)
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (kmAcik) KmPenceresi(km, { kmAcik = false }) { d.kmGuncelle(it); kmAcik = false }
}

@Composable
fun OzetKutusu(baslik: String, deger: String, modifier: Modifier = Modifier) {
    Kart(modifier, ic = 12.dp) {
        Soluk(baslik, boyut = 12.5.sp)
        Text(deger, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1)
    }
}

@Composable
fun KmPenceresi(km: Int, kapat: () -> Unit, kaydet: (Int) -> Unit) {
    var m by remember { mutableStateOf(if (km > 0) "$km" else "") }
    AlertDialog(kapat, title = { Text("Güncel kilometre") },
        text = { Kutu(m, { m = it.filter { c -> c.isDigit() }.take(7) }, "Göstergedeki km", sonEk = "km", tamSayi = true) },
        confirmButton = { TextButton({ kmOku(m)?.let(kaydet) }) { Text("Kaydet") } },
        dismissButton = { TextButton(kapat) { Text("Vazgeç") } })
}

/** Hatırlatma satırı: renkli işaret + başlık + kalan */
@Composable
fun HatirlatmaSatiri(d: UygulamaDurum, h: Hatirlatma, bugun: Int, km: Int) {
    val ac = h.aciliyet(bugun, km)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { d.git(Ekran.HatirlatmaDuzen(h)) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        EmojiKutu(h.tur.emoji, Renk.aciliyet(ac).copy(alpha = 0.15f), 42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(h.baslik, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Soluk(h.durumMetni(bugun, km), boyut = 12.5.sp, renk = if (ac == Aciliyet.GECTI || ac == Aciliyet.YAKIN) Renk.aciliyet(ac) else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (ac != Aciliyet.RAHAT) Etiket(when (ac) { Aciliyet.GECTI -> "Geçti"; Aciliyet.YAKIN -> "Yakın"; else -> "Yaklaşıyor" }, Renk.aciliyet(ac))
    }
}
