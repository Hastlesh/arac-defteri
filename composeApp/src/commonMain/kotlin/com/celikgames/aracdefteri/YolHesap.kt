package com.celikgames.aracdefteri

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** "13,8" / "13.8" → 13.8; okunamazsa null */
fun ondalikOku(metin: String): Double? = metin.trim().replace(" ", "").replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 && it < 1e7 }

/** Yolculuk maliyeti: aracın kendi tüketimi (100 km'de) × litre fiyatı × km; kişi başı pay; köprü/otoyol eklenebilir */
data class YolSonuc(val litre: Double, val yakitKurus: Long, val toplamKurus: Long, val kisiBasiKurus: Long)

fun yolHesapla(km: Double, gidisDonus: Boolean, tuketim100: Double, litreKurus: Long, ekKurus: Long, kisi: Int): YolSonuc {
    val mesafe = if (gidisDonus) km * 2 else km
    val litre = mesafe * tuketim100 / 100.0
    val yakit = kotlin.math.round(litre * litreKurus).toLong()
    val toplam = yakit + ekKurus
    return YolSonuc(litre, yakit, toplam, toplam / kisi.coerceAtLeast(1))
}

@Composable
fun YolHesapEkrani(d: UygulamaDurum) {
    val a = d.arac
    // Varsayılanlar: aracın ana yakıtının kesin/yaklaşık tüketimi ve son litre fiyatı
    val cins = a?.yakit?.cinsler?.firstOrNull { it != YakitCinsi.BENZIN || a.yakit != YakitTuru.LPG } ?: YakitCinsi.BENZIN
    val tk = a?.let { d.v.tuketim(it.id, cins) }
    val varsTuketim = tk?.kesin ?: tk?.yaklasik
    val varsFiyat = a?.let { d.v.sonLitreFiyati(it.id, cins) }
    var km by remember { mutableStateOf("") }
    var gidisDonus by remember { mutableStateOf(false) }
    var tuketim by remember { mutableStateOf(varsTuketim?.let { ondalik(it) } ?: "") }
    var fiyat by remember { mutableStateOf(varsFiyat?.let { Para.duzenle(it) } ?: "") }
    var ek by remember { mutableStateOf("") }
    var kisi by remember { mutableIntStateOf(1) }

    Column(Modifier.fillMaxSize()) {
        UstCubuk("Yolculuk maliyeti", { d.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Kutu(km, { km = it }, "Mesafe", sonEk = "km", ipucu = "Örn. İstanbul–Ankara ≈ 450")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecimHap("Tek yön", !gidisDonus) { gidisDonus = false }
                    SecimHap("Gidiş-dönüş", gidisDonus) { gidisDonus = true }
                }
            }
            Kart {
                Kutu(tuketim, { tuketim = it }, "Tüketim (100 km'de)", sonEk = cins.birim,
                    ipucu = if (varsTuketim != null) "${a?.ad ?: "Aracın"} kayıtlarından: ${ondalik(varsTuketim)} ${cins.birim}" else "Yakıt kayıtların arttıkça otomatik dolar")
                Spacer(Modifier.height(8.dp))
                Kutu(fiyat, { fiyat = it }, "${cins.ad} fiyatı", sonEk = "₺/${cins.birim}",
                    ipucu = if (varsFiyat != null) "Son dolumundan: ${Para.yaz(varsFiyat, kurusGoster = true)}" else null)
                Spacer(Modifier.height(8.dp))
                Kutu(ek, { ek = it }, "Köprü / otoyol / otopark (isteğe bağlı)", sonEk = "₺")
            }
            Kart {
                Text("Kaç kişi paylaşıyor?", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { n -> SecimHap("$n", kisi == n, modifier = Modifier.weight(1f)) { kisi = n } }
                }
            }
            val kmD = ondalikOku(km); val tD = ondalikOku(tuketim); val fK = Para.oku(fiyat)
            if (kmD != null && kmD > 0 && tD != null && tD > 0 && fK != null && fK > 0) {
                val s = yolHesapla(kmD, gidisDonus, tD, fK, Para.oku(ek) ?: 0, kisi)
                GecisKart(Renk.anaGecis) {
                    Text("Toplam", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
                    Text(Para.tam(s.toplamKurus), color = androidx.compose.ui.graphics.Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    if (kisi > 1) Text("Kişi başı ${Para.tam(s.kisiBasiKurus)}", color = androidx.compose.ui.graphics.Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("${ondalik(if (gidisDonus) kmD * 2 else kmD, 0)} km · ${ondalik(s.litre)} ${cins.birim} · yakıt ${Para.tam(s.yakitKurus)}",
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            } else {
                Soluk("Mesafe, tüketim ve fiyatı yazınca sonuç burada görünür.", boyut = 13.sp)
            }
            Soluk("Hesap yaklaşıktır: trafik, hız, klima ve yük tüketimi değiştirir. Bu hesap kaydedilmez; yolculuktan sonra yakıtı \"Masraf ekle\"den girebilirsin.", boyut = 12.sp)
            Spacer(Modifier.height(12.dp))
        }
    }
}
