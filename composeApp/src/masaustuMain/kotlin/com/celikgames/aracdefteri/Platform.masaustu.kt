package com.celikgames.aracdefteri

import androidx.compose.runtime.Composable
import java.util.Calendar

/** Masaüstü (yalnız test/ekran görüntüsü): bellekte depo, reklam yok */
actual object Depo {
    val harita = mutableMapOf<String, String>()
    actual fun oku(anahtar: String): String? = harita[anahtar]
    actual fun yaz(anahtar: String, deger: String?) { if (deger == null) harita.remove(anahtar) else harita[anahtar] = deger }
}

/** Test için sabit "bugün" verilebilir (ms); 0 = gerçek saat */
var sabitSimdi = 0L
actual fun simdiMs(): Long = if (sabitSimdi > 0) sabitSimdi else System.currentTimeMillis()

actual fun yerelTarih(ms: Long): IntArray {
    val c = Calendar.getInstance().apply { timeInMillis = ms }
    val hg = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
    return intArrayOf(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), hg)
}

actual fun titret(dogru: Boolean) {}

@Composable
actual fun ReklamSeridi() {}

actual fun magazaSayfasiAc() {}

actual fun paylas(metin: String) {}

actual fun baglantiAc(url: String) {}

/** Masaüstü (test): son kurulan plan bellekte */
actual object Bildirim {
    var son: List<Planli> = emptyList()
    actual fun izinIste(sonuc: (Boolean) -> Unit) = sonuc(true)
    actual fun kur(liste: List<Planli>) { son = liste }
}

/** Masaüstü (test): dosyalar ekran/test_dosyalar altında; PDF sayfaları PNG olarak çizilir (yerleşim kontrolü) */
actual object Cihaz {
    val kok = java.io.File("ekran/test_dosyalar").apply { mkdirs() }
    var secilecek: ByteArray? = null
    actual fun dosyaYaz(ad: String, veri: ByteArray): Boolean = runCatching { java.io.File(kok, ad).apply { parentFile?.mkdirs() }.writeBytes(veri) }.isSuccess
    actual fun dosyaGonder(ad: String, mime: String) {}
    actual fun dosyaSec(sonuc: (ByteArray?) -> Unit) = sonuc(secilecek)
    actual fun pdfYaz(belge: PdfBelge, ad: String): Boolean {
        val olcek = 2f
        belge.sayfalar.forEachIndexed { n, ops ->
            val img = java.awt.image.BufferedImage((belge.gen * olcek).toInt(), (belge.yuk * olcek).toInt(), java.awt.image.BufferedImage.TYPE_INT_RGB)
            val g = img.createGraphics()
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON)
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            g.color = java.awt.Color.WHITE; g.fillRect(0, 0, img.width, img.height)
            g.scale(olcek.toDouble(), olcek.toDouble())
            for (o in ops) {
                g.color = java.awt.Color(o.renk.toInt(), true)
                when (o.t) {
                    "k" -> g.fill(java.awt.geom.RoundRectangle2D.Float(o.x, o.y, o.g, o.h, o.yaricap * 2, o.yaricap * 2))
                    "c" -> { g.stroke = java.awt.BasicStroke(o.boyut); g.draw(java.awt.geom.Line2D.Float(o.x, o.y, o.g, o.h)) }
                    "y" -> {
                        g.font = java.awt.Font("SansSerif", if (o.kalin) java.awt.Font.BOLD else java.awt.Font.PLAIN, 1).deriveFont(o.boyut)
                        val fm = g.fontMetrics
                        var m = o.s
                        if (o.g > 0) while (m.length > 1 && fm.stringWidth(m) > o.g) m = m.dropLast(2) + "…"
                        val w = fm.stringWidth(m)
                        val x = when (o.hiza) { 1 -> o.x - w / 2f; 2 -> o.x - w; else -> o.x }
                        g.drawString(m, x, o.y + fm.ascent)
                    }
                }
            }
            g.dispose()
            javax.imageio.ImageIO.write(img, "png", java.io.File("ekran/pdf_${ad.removeSuffix(".pdf")}_${n + 1}.png"))
        }
        return true
    }
}
