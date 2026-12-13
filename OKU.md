# Araç Defteri

Muayene, sigorta, kasko, MTV, bakım hatırlatmaları + yakıt/masraf defteri + ceza puanı. Kotlin Compose Multiplatform (Mesai Ol iskeleti), paket `com.celikgames.aracdefteri`.

**Resmî uygulama DEĞİL.** TÜVTÜRK / EGM / GİB verisi çekilmez; yalnız kurumların kendi sitelerine bağlantı verilir. Logo, isim, renk taklidi yok.

## Rakip şikâyeti → çözüm (iTunes yorumları, 2026-12-13)
| Şikâyet | Çözüm |
|---|---|
| Hesap açılmıyor / veriler silindi (Drivvo) | Hesap yok, veri telefonda, ücretsiz yedek dosyası |
| Dışa aktarma için abonelik | Excel (CSV) ücretsiz |
| Reklam dolu | Yalnız alt şerit (ana sekmeler) |
| LPG/benzin ayrımı yok | Benzin+LPG araçta cinsler ayrı; km başı maliyet toplam |
| TL değil / virgüllü sayı girilmiyor | TL, "13,8" ve "13.8" okunur |
| Ortalama yalnız tam depoda | Kesin (tam→tam) + yaklaşık (her zaman) |
| Çok bildirim | Yalnız seçilen günler (30/7/1 varsayılan) + son gün |

## Hesaplar
- Tüketim: `Hesap.kt` `tuketim()`; km başı yakıt maliyeti `kmYakitMaliyeti()`.
- Ceza puanı: son 365 gün (tebliğ tarihi). İndirim: tebliğden 15 gün içinde %25 (`indirimSonGun`). Kesin bilgi için e-Devlet uyarısı var.
- MTV son günleri 31 Ocak / 31 Temmuz.
- Bildirimler: `planlar()` en fazla 60; Android AlarmManager (setAndAllowWhileIdle, kesin alarm izni YOK) + açılışta yeniden kur; iPhone UNCalendarNotificationTrigger.

## Komutlar
- `yap.ps1 -deneme [-kur]` Android deneme · `yap.ps1` imzalı (imza/ yok — henüz oluşturulmadı)
- Ekran görüntüleri: `gradle :composeApp:ekranlar [-Psenaryo=ad]` → `ekran/`
- Simge: `python tasarim\ikon_yap.py`

## Yapılacaklar
- AdMob uygulaması (Android + iOS) → gerçek kimlikler (`build.gradle.kts`, `iosApp/project.yml`, `Kopru.swift`; şu an Google TEST)
- GitHub deposu, Apple paket kimliği + App Store Connect kaydı, Play Console, imza anahtarı, gizlilik sayfası (docs/index.html Mesai Ol'dan kaldı — yeniden yazılmalı)
- Telefonda deneme (bildirimler gerçek cihazda)
