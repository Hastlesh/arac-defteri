package com.celikgames.aracdefteri

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Beyaz/yüzey kart, yuvarlak köşe */
@Composable
fun Kart(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, renk: Color = MaterialTheme.colorScheme.surface, ic: Dp = 16.dp, icerik: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).let { if (onClick != null) it.clickable(onClick = onClick) else it },
        // yarı saydam zeminde gölge kutusu içeriden görünmesin
        color = renk, shape = RoundedCornerShape(20.dp), tonalElevation = 0.dp, shadowElevation = if (renk.alpha < 1f) 0.dp else 1.dp,
    ) { Column(Modifier.padding(ic), content = icerik) }
}

/** Renk geçişli büyük kart */
@Composable
fun GecisKart(firca: Brush, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, icerik: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(firca)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
    ) { Column(Modifier.padding(18.dp), content = icerik) }
}

@Composable
fun Soluk(metin: String, modifier: Modifier = Modifier, boyut: TextUnit = 14.sp, renk: Color = MaterialTheme.colorScheme.onSurfaceVariant, hiza: TextAlign? = null, satir: Int = Int.MAX_VALUE) =
    Text(metin, modifier, color = renk, fontSize = boyut, textAlign = hiza, lineHeight = boyut * 1.35f, maxLines = satir, overflow = TextOverflow.Ellipsis)

@Composable
fun Baslik(metin: String, modifier: Modifier = Modifier, boyut: TextUnit = 20.sp) =
    Text(metin, modifier, fontWeight = FontWeight.ExtraBold, fontSize = boyut)

/** Bölüm başlığı + sağda bağlantı */
@Composable
fun BolumBaslik(metin: String, sag: String? = null, tik: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(metin, Modifier.weight(1f), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        if (sag != null && tik != null) Text(sag, Modifier.clip(CircleShape).clickable(onClick = tik).padding(horizontal = 8.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/** Üst çubuk: geri + başlık + sağ öğeler */
@Composable
fun UstCubuk(baslik: String, geri: (() -> Unit)?, sag: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (geri != null) IconButton(onClick = geri) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Geri") }
        else Spacer(Modifier.width(12.dp))
        Text(baslik, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        sag()
    }
}

/** Yatay oran çubuğu */
@Composable
fun Cubuk(oran: Float, renk: Color, modifier: Modifier = Modifier, yukseklik: Dp = 10.dp, zemin: Color = renk.copy(alpha = 0.16f)) {
    val a by animateFloatAsState(oran.coerceIn(0f, 1f), tween(700))
    Box(modifier.fillMaxWidth().height(yukseklik).clip(CircleShape).background(zemin)) {
        Box(Modifier.fillMaxWidth(a).height(yukseklik).clip(CircleShape).background(renk))
    }
}

/** Emoji kutusu */
@Composable
fun EmojiKutu(emoji: String, zemin: Color, boyut: Dp = 44.dp) {
    Box(Modifier.size(boyut).clip(RoundedCornerShape(14.dp)).background(zemin), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = (boyut.value * 0.48f).sp)
    }
}

/** Baş harf yuvarlağı (kişiler) */
@Composable
fun HarfYuvarlak(ad: String, renk: Color, boyut: Dp = 44.dp) {
    val harf = ad.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1) }.uppercase().ifEmpty { "?" }
    Box(Modifier.size(boyut).clip(CircleShape).background(renk.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Text(harf, color = renk, fontWeight = FontWeight.ExtraBold, fontSize = (boyut.value * 0.36f).sp)
    }
}

/** Hap/etiket */
@Composable
fun Etiket(metin: String, renk: Color, yazi: Color = Color.White) {
    Text(metin, Modifier.clip(CircleShape).background(renk).padding(horizontal = 10.dp, vertical = 4.dp), color = yazi, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

/** Seçilebilir hap (filtre / tür seçimi) */
@Composable
fun SecimHap(metin: String, secili: Boolean, renk: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier, tik: () -> Unit) {
    Box(
        modifier.clip(CircleShape)
            .background(if (secili) renk else MaterialTheme.colorScheme.surface)
            .border(1.dp, if (secili) renk else MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = tik).padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) { Text(metin, color = if (secili) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = if (secili) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp, maxLines = 1) }
}

/** Büyük renk geçişli düğme */
@Composable
fun BuyukDugme(metin: String, firca: Brush = Renk.anaGecis, modifier: Modifier = Modifier, etkin: Boolean = true, tik: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp))
            .background(if (etkin) firca else Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f))))
            .clickable(enabled = etkin, onClick = tik),
        contentAlignment = Alignment.Center,
    ) { Text(metin, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
}

/** Çerçeveli ikincil düğme */
@Composable
fun IkinciDugme(metin: String, modifier: Modifier = Modifier, renk: Color = MaterialTheme.colorScheme.primary, tik: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(18.dp)).border(2.dp, renk.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .clickable(onClick = tik),
        contentAlignment = Alignment.Center,
    ) { Text(metin, color = renk, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}

/** Sayı / metin kutusu */
@Composable
fun Kutu(deger: String, degis: (String) -> Unit, etiket: String, modifier: Modifier = Modifier, sayi: Boolean = true, sonEk: String? = null, ipucu: String? = null, tamSayi: Boolean = false) {
    androidx.compose.material3.OutlinedTextField(
        deger, degis, modifier.fillMaxWidth(), label = { Text(etiket) }, singleLine = true,
        placeholder = ipucu?.let { { Text(it) } },
        suffix = sonEk?.let { { Text(it, fontWeight = FontWeight.Bold) } },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = when { !sayi -> androidx.compose.ui.text.input.KeyboardType.Text; tamSayi -> androidx.compose.ui.text.input.KeyboardType.Number; else -> androidx.compose.ui.text.input.KeyboardType.Decimal },
        ),
        shape = RoundedCornerShape(16.dp),
    )
}

/** Ekrana özel durum: başka ekrana gidip dönünce yazılan kaybolmasın */
@Suppress("UNCHECKED_CAST")
@Composable
fun <T> MutableMap<String, Any>.hatirla(ad: String, ilk: () -> T): androidx.compose.runtime.MutableState<T> =
    getOrPut(ad) { androidx.compose.runtime.mutableStateOf(ilk()) } as androidx.compose.runtime.MutableState<T>

/** Tarih seçme satırı (dokununca takvim açılır) */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TarihSatiri(etiket: String, gun: Int, degis: (Int) -> Unit, temizle: (() -> Unit)? = null) {
    var acik by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Kart(onClick = { acik = true }, ic = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Soluk(etiket, boyut = 13.sp)
                Text(if (gun > 0) Tarih.uzun(gun) else "Seçmek için dokun", fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    color = if (gun > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary)
            }
            if (gun > 0 && temizle != null) Text("Kaldır", Modifier.clip(CircleShape).clickable(onClick = temizle).padding(8.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            else Text("📅", fontSize = 22.sp)
        }
    }
    if (acik) {
        val s = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = (if (gun > 0) gun else Tarih.bugun()) * 86_400_000L)
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { acik = false },
            confirmButton = { androidx.compose.material3.TextButton({ s.selectedDateMillis?.let { degis((it / 86_400_000L).toInt()) }; acik = false }) { Text("Tamam") } },
            dismissButton = { androidx.compose.material3.TextButton({ acik = false }) { Text("Vazgeç") } },
        ) { androidx.compose.material3.DatePicker(s) }
    }
}

/** Boş liste görünümü */
@Composable
fun BosDurum(emoji: String, baslik: String, aciklama: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(emoji, fontSize = 46.sp)
        Text(baslik, fontWeight = FontWeight.Bold, fontSize = 17.sp, textAlign = TextAlign.Center)
        Soluk(aciklama, hiza = TextAlign.Center)
    }
}
