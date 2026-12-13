# -*- coding: utf-8 -*-
"""Araç Defteri simgesi: yeşil-turkuaz zemin + beyaz defter kartı üstünde araba + turuncu zil rozeti.
Çıktı: tasarim/ikon-1024.png, iOS AppIcon, Android mipmap'leri, Play 512 simgesi, uygulama içi logo."""
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = 4096  # 4 kat büyük çiz, sonra küçült


def renk_gecis(boy, renkler):
    kucuk = 256
    im = Image.new("RGB", (kucuk, kucuk))
    p = im.load()
    n = len(renkler) - 1
    for y in range(kucuk):
        for x in range(kucuk):
            t = (x + y) / (2 * (kucuk - 1))
            i = min(int(t * n), n - 1)
            f = t * n - i
            a, b = renkler[i], renkler[i + 1]
            p[x, y] = tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
    return im.resize((boy, boy), Image.BICUBIC)


def golge(im, kutu, yaricap, u, renk=(0, 40, 40, 110), kay=(16, 26), bulanik=24):
    g = Image.new("RGBA", im.size, (0, 0, 0, 0))
    x0, y0, x1, y1 = kutu
    ImageDraw.Draw(g).rounded_rectangle((x0 + kay[0] * u, y0 + kay[1] * u, x1 + kay[0] * u, y1 + kay[1] * u), yaricap, fill=renk)
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(bulanik * u)))


def ciz():
    im = renk_gecis(S, [(45, 212, 191), (15, 118, 110), (19, 78, 74)]).convert("RGBA")
    u = S / 1024
    # beyaz defter kartı (gölgeli)
    kart = (190 * u, 210 * u, 834 * u, 830 * u)
    golge(im, kart, 90 * u, u)
    d = ImageDraw.Draw(im)
    d.rounded_rectangle(kart, 90 * u, fill=(255, 255, 255, 255))
    # araba (yandan): gövde + kabin + tekerler
    koyu = (19, 78, 74, 255)
    d.rounded_rectangle((270 * u, 420 * u, 754 * u, 560 * u), 60 * u, fill=(15, 118, 110, 255))
    d.polygon([(360 * u, 425 * u), (430 * u, 320 * u), (610 * u, 320 * u), (690 * u, 425 * u)], fill=(15, 118, 110, 255))
    d.polygon([(400 * u, 420 * u), (450 * u, 350 * u), (515 * u, 350 * u), (515 * u, 420 * u)], fill=(204, 251, 241, 255))
    d.polygon([(535 * u, 420 * u), (535 * u, 350 * u), (595 * u, 350 * u), (645 * u, 420 * u)], fill=(204, 251, 241, 255))
    for x in (380, 644):
        d.ellipse(((x - 62) * u, 500 * u, (x + 62) * u, 624 * u), fill=koyu)
        d.ellipse(((x - 26) * u, 536 * u, (x + 26) * u, 588 * u), fill=(226, 232, 240, 255))
    # defter satırları
    for i, gen in enumerate((420, 320, 380)):
        y = 670 + i * 52
        d.rounded_rectangle((270 * u, y * u, (270 + gen) * u, (y + 22) * u), 11 * u, fill=(203, 213, 211, 255))
    # turuncu zil rozeti (sağ üst) = hatırlatma
    bx, by, BR = 790 * u, 250 * u, 130 * u
    g = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(g).ellipse((bx - BR + 8 * u, by - BR + 18 * u, bx + BR + 8 * u, by + BR + 18 * u), fill=(0, 40, 40, 120))
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(16 * u)))
    d = ImageDraw.Draw(im)
    d.ellipse((bx - BR, by - BR, bx + BR, by + BR), fill=(245, 158, 11, 255))
    # zil
    d.pieslice((bx - 62 * u, by - 70 * u, bx + 62 * u, by + 60 * u), 180, 360, fill=(255, 255, 255, 255))
    d.rectangle((bx - 62 * u, by - 6 * u, bx + 62 * u, by + 36 * u), fill=(255, 255, 255, 255))
    d.rounded_rectangle((bx - 82 * u, by + 30 * u, bx + 82 * u, by + 52 * u), 10 * u, fill=(255, 255, 255, 255))
    d.ellipse((bx - 20 * u, by + 50 * u, bx + 20 * u, by + 86 * u), fill=(255, 255, 255, 255))
    return im
def yaz(im, boy, yol):
    os.makedirs(os.path.dirname(yol), exist_ok=True)
    im.resize((boy, boy), Image.LANCZOS).convert("RGB").save(yol, optimize=True)
    print(yol)


if __name__ == "__main__":
    im = ciz()
    yaz(im, 1024, os.path.join(KOK, "tasarim", "ikon-1024.png"))
    yaz(im, 1024, os.path.join(KOK, "iosApp", "Sources", "Assets.xcassets", "AppIcon.appiconset", "ikon-1024.png"))
    yaz(im, 512, os.path.join(KOK, "magaza", "play", "simge_512.png"))
    yaz(im, 256, os.path.join(KOK, "composeApp", "src", "commonMain", "composeResources", "drawable", "logo.png"))
    res = os.path.join(KOK, "composeApp", "src", "androidMain", "res")
    for ad, boy in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        yaz(im, boy, os.path.join(res, "mipmap-" + ad, "ic_launcher.png"))
