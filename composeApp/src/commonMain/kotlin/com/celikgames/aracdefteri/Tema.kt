package com.celikgames.aracdefteri

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Renk {
    val Ana = Color(0xFF0F766E)
    val Gider = Color(0xFFE5484D)
    val Uyari = Color(0xFFF59E0B)
    val Tamam = Color(0xFF12A150)
    val Bilgi = Color(0xFF2563EB)

    val anaGecis = Brush.linearGradient(listOf(Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF134E4A)))
    val kirmiziGecis = Brush.linearGradient(listOf(Color(0xFFF87171), Color(0xFFDC2626)))

    fun tur(t: KayitTuru): Color = when (t) {
        KayitTuru.YAKIT -> Color(0xFF0EA5E9)
        KayitTuru.BAKIM -> Color(0xFF8B5CF6)
        KayitTuru.MUAYENE -> Color(0xFF0F766E)
        KayitTuru.SIGORTA -> Color(0xFF2563EB)
        KayitTuru.KASKO -> Color(0xFF4F46E5)
        KayitTuru.MTV -> Color(0xFFB45309)
        KayitTuru.CEZA -> Color(0xFFDC2626)
        KayitTuru.LASTIK -> Color(0xFF475569)
        KayitTuru.YOL -> Color(0xFF059669)
        KayitTuru.YIKAMA -> Color(0xFF06B6D4)
        KayitTuru.DIGER -> Color(0xFF64748B)
    }

    fun aciliyet(a: Aciliyet): Color = when (a) {
        Aciliyet.GECTI -> Gider
        Aciliyet.YAKIN -> Color(0xFFEA580C)
        Aciliyet.YAKLASIYOR -> Uyari
        Aciliyet.RAHAT -> Tamam
    }
}

private val acik = lightColorScheme(
    primary = Renk.Ana, onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1), onPrimaryContainer = Color(0xFF042F2E),
    secondary = Color(0xFF0EA5E9), tertiary = Renk.Uyari,
    background = Color(0xFFF3F6F6), onBackground = Color(0xFF14201F),
    surface = Color.White, onSurface = Color(0xFF14201F),
    surfaceVariant = Color(0xFFE7EEED), onSurfaceVariant = Color(0xFF55615F),
    outline = Color(0xFFD3DDDB),
)

private val koyu = darkColorScheme(
    primary = Color(0xFF5EEAD4), onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A), onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF7DD3FC), tertiary = Color(0xFFFCD34D),
    background = Color(0xFF0C1211), onBackground = Color(0xFFE4EEEC),
    surface = Color(0xFF151D1C), onSurface = Color(0xFFE4EEEC),
    surfaceVariant = Color(0xFF1F2A29), onSurfaceVariant = Color(0xFFA3B3B0),
    outline = Color(0xFF2E3B39),
)

@Composable
fun AracTema(tema: String, icerik: @Composable () -> Unit) {
    val k = when (tema) { "koyu" -> true; "acik" -> false; else -> isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (k) koyu else acik, content = icerik)
}
