package com.celikgames.aracdefteri

import kotlinx.serialization.Serializable

/**
 * Basit PDF çizim listesi: yerleşim ortak kodda, çizim telefonda (Android PdfDocument · iPhone UIGraphicsPDFRenderer).
 * Koordinatlar punto, sol üst köşe (0,0), A4 = 595 × 842. (Şimdilik kullanılmıyor; masraf raporu için hazır.)
 */
@Serializable
data class PdfOp(
    /** "y" yazı · "k" dolu kutu · "c" çizgi */
    val t: String,
    val x: Float, val y: Float,
    val g: Float = 0f,
    val h: Float = 0f,
    val s: String = "",
    val boyut: Float = 10f,
    val kalin: Boolean = false,
    val renk: Long = 0xFF1F2937,
    /** 0 sol · 1 orta · 2 sağ (x = sağ kenar) */
    val hiza: Int = 0,
    val yaricap: Float = 0f,
)

@Serializable
data class PdfBelge(val sayfalar: List<List<PdfOp>>, val gen: Float = 595f, val yuk: Float = 842f)
