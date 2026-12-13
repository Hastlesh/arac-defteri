package com.celikgames.aracdefteri

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

actual object Cihaz {
    private val ctx get() = AndroidBaglam.ctx
    private val yetki get() = ctx.packageName + ".dosya"

    /** MainActivity açılırken bağlanır (sistem dosya seçicisi: izin gerekmez) */
    internal var dosyaIste: (() -> Unit)? = null
    private var dosyaSonuc: ((ByteArray?) -> Unit)? = null

    private fun dosya(ad: String) = File(ctx.filesDir, ad)

    actual fun dosyaYaz(ad: String, veri: ByteArray): Boolean = runCatching { dosya(ad).apply { parentFile?.mkdirs() }.writeBytes(veri) }.isSuccess

    actual fun pdfYaz(belge: PdfBelge, ad: String): Boolean {
        val doc = PdfDocument()
        try {
            belge.sayfalar.forEachIndexed { n, ops ->
                val sayfa = doc.startPage(PdfDocument.PageInfo.Builder(belge.gen.toInt(), belge.yuk.toInt(), n + 1).create())
                val c = sayfa.canvas
                for (o in ops) {
                    val renk = o.renk.toInt()
                    when (o.t) {
                        "k" -> c.drawRoundRect(RectF(o.x, o.y, o.x + o.g, o.y + o.h), o.yaricap, o.yaricap, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = renk })
                        "c" -> c.drawLine(o.x, o.y, o.g, o.h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = renk; strokeWidth = o.boyut })
                        "y" -> {
                            val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = renk; textSize = o.boyut; typeface = if (o.kalin) Typeface.DEFAULT_BOLD else Typeface.DEFAULT }
                            val m = if (o.g > 0) TextUtils.ellipsize(o.s, p, o.g, TextUtils.TruncateAt.END).toString() else o.s
                            val w = p.measureText(m)
                            val x = when (o.hiza) { 1 -> o.x - w / 2; 2 -> o.x - w; else -> o.x }
                            c.drawText(m, x, o.y - p.ascent(), p)
                        }
                    }
                }
                doc.finishPage(sayfa)
            }
            val klasor = dosya("pdf").apply { mkdirs() }
            klasor.listFiles()?.filter { it.name.endsWith(".pdf") }?.forEach { it.delete() }
            FileOutputStream(File(klasor, ad)).use { doc.writeTo(it) }
            return true
        } catch (_: Exception) {
            return false
        } finally { doc.close() }
    }

    actual fun dosyaGonder(ad: String, mime: String) {
        val a = AndroidBaglam.etkinlik.get() ?: return
        val uri = runCatching { FileProvider.getUriForFile(ctx, yetki, dosya(ad)) }.getOrNull() ?: return
        val i = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).apply { clipData = ClipData.newRawUri("", uri) }
        try { a.startActivity(Intent.createChooser(i, "Gönder").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } catch (_: ActivityNotFoundException) {}
    }

    actual fun dosyaSec(sonuc: (ByteArray?) -> Unit) {
        dosyaSonuc = sonuc
        try { dosyaIste!!() } catch (_: Exception) { dosyaBitti(null) }
    }

    internal fun dosyaBitti(uri: Uri?) {
        val s = dosyaSonuc; dosyaSonuc = null
        // Yedek dosyası küçüktür; 20 MB üstü okunmaz
        val veri = uri?.let { u -> runCatching { ctx.contentResolver.openInputStream(u)?.use { it.readBytes().takeIf { b -> b.size < 20_000_000 } } }.getOrNull() }
        s?.invoke(veri)
    }
}
