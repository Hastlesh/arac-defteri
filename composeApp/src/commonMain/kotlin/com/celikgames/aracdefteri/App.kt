package com.celikgames.aracdefteri

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun App(d: UygulamaDurum) {
    AracTema(d.v.ayar.tema) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Box(Modifier.weight(1f)) {
                    AnimatedContent(d.ekran to d.sekme, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "ekran") { (e, s) ->
                        when (e) {
                            is Ekran.Ana -> when (s) {
                                Sekme.Ozet -> OzetEkrani(d)
                                Sekme.Kayitlar -> KayitlarEkrani(d)
                                Sekme.Hatirlatmalar -> HatirlatmalarEkrani(d)
                                Sekme.Diger -> DigerEkrani(d)
                            }
                            is Ekran.KayitDuzen -> KayitDuzenEkrani(d, e)
                            is Ekran.HatirlatmaDuzen -> HatirlatmaDuzenEkrani(d, e)
                            is Ekran.AracDuzen -> AracDuzenEkrani(d, e)
                            is Ekran.Araclar -> AraclarEkrani(d)
                            is Ekran.Ceza -> CezaEkrani(d)
                        is Ekran.YolHesap -> YolHesapEkrani(d)
                        }
                    }
                    d.mesaj?.let { m ->
                        LaunchedEffect(m) { delay(3000); if (d.mesaj == m) d.mesaj = null }
                        Snackbar(
                            Modifier.align(Alignment.BottomCenter).padding(12.dp),
                            action = if (d.geriAlinabilir) ({ TextButton({ d.geriAl() }) { Text("Geri al", color = Color(0xFF99F6E4), fontWeight = FontWeight.Bold) } }) else null,
                        ) { Text(m) }
                    }
                }
                if (d.ekran is Ekran.Ana) {
                    Box(Modifier.fillMaxWidth()) { ReklamSeridi() }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        Sekme.entries.forEach { s ->
                            NavigationBarItem(
                                selected = d.sekme == s, onClick = { d.sekme = s },
                                label = { Text(s.ad, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                                icon = {
                                    Icon(when (s) {
                                        Sekme.Ozet -> Icons.Rounded.DirectionsCar
                                        Sekme.Kayitlar -> Icons.AutoMirrored.Rounded.ReceiptLong
                                        Sekme.Hatirlatmalar -> Icons.Rounded.NotificationsActive
                                        Sekme.Diger -> Icons.Rounded.MoreHoriz
                                    }, null)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
