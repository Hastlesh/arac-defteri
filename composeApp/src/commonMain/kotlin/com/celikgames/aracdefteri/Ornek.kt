package com.celikgames.aracdefteri

/** Ekran görüntüsü / test için örnek veri (gerçek kullanıcıda kullanılmaz) */
object Ornek {
    fun veri(tema: String = ""): Veri {
        val b = Tarih.bugun()
        var id = 10
        val k = mutableListOf<Kayit>()
        // ~8 ay boyunca LPG her 9 günde, benzin ayda bir
        var km = 112_000
        var g = b - 240
        var n = 0
        while (g <= b - 2) {
            km += 420 + (n % 3) * 35
            val lpg = 3800 + (n % 4) * 150
            k += Kayit(id++, 1, g, KayitTuru.YAKIT, tutar = lpg.toLong() * 1690 / 100, km = km, litreYuz = lpg, cins = YakitCinsi.LPG, tamDepo = n % 5 != 2)
            if (n % 3 == 0) k += Kayit(id++, 1, g + 1, KayitTuru.YAKIT, tutar = 1_000_00, km = km + 15, litreYuz = 1980, cins = YakitCinsi.BENZIN, tamDepo = false)
            if (n % 4 == 1) k += Kayit(id++, 1, g + 2, KayitTuru.YOL, tutar = 95_50, not = "Köprü")
            g += 9; n++
        }
        k += Kayit(id++, 1, b - 200, KayitTuru.SIGORTA, tutar = 9_850_00, not = "Trafik sigortası")
        k += Kayit(id++, 1, b - 150, KayitTuru.BAKIM, tutar = 4_200_00, km = 118_200, not = "Periyodik bakım")
        k += Kayit(id++, 1, b - 140, KayitTuru.MTV, tutar = 2_975_00)
        k += Kayit(id++, 1, b - 60, KayitTuru.LASTIK, tutar = 6_400_00, not = "Kış lastiği")
        k += Kayit(id++, 1, b - 30, KayitTuru.YIKAMA, tutar = 250_00)
        k += Kayit(id++, 1, b - 9, KayitTuru.CEZA, tutar = 2_167_00, cezaPuan = 20, odendi = false, not = "Hız sınırı")
        k += Kayit(id++, 1, b - 120, KayitTuru.CEZA, tutar = 993_00, cezaPuan = 10, odendi = true, not = "Park")
        val h = listOf(
            Hatirlatma(id++, 1, HatirlatmaTuru.MUAYENE, gun = b + 12, tekrarAy = 24),
            Hatirlatma(id++, 1, HatirlatmaTuru.SIGORTA, gun = b + 165, tekrarAy = 12),
            Hatirlatma(id++, 1, HatirlatmaTuru.MTV, gun = Tarih.sonrakiMtv(b), tekrarAy = 6),
            Hatirlatma(id++, 1, HatirlatmaTuru.YAG, km = 128_200, kmAralik = 10_000, gun = b + 90, tekrarAy = 12),
            Hatirlatma(id++, 1, HatirlatmaTuru.KASKO, gun = b - 3, tekrarAy = 12),
        )
        return Veri(
            araclar = listOf(Arac(1, "Fiat Egea", "34 ABC 123", YakitTuru.LPG, km + 40, b), Arac(2, "Renault Clio", "06 XY 4512", YakitTuru.BENZIN, 64_300, b - 20)),
            seciliArac = 1, kayitlar = k.sortedBy { it.gun }, hatirlatmalar = h,
            ayar = Ayarlar(tema = tema, karsilamaGoruldu = true), sonId = id,
        )
    }
}
