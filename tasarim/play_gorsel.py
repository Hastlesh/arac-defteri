"""Play Store görselleri: iOS ekran görüntülerini 1080x2160'a (2:1, Play sınırı) yerleştirir + 1024x500 öne çıkan görsel."""
import glob, os
from PIL import Image, ImageDraw, ImageFont

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CIKTI = os.path.join(KOK, "magaza", "play")
os.makedirs(CIKTI, exist_ok=True)

for f in sorted(glob.glob(os.path.join(KOK, "magaza", "ios_ham", "*.png"))):
    im = Image.open(f).convert("RGB")
    im = im.crop((0, 190, im.width, im.height))  # iPhone durum çubuğu (saat, ada) Play'de görünmesin
    h = 1920  # Play: 9:16 (1080x1920)
    w = round(im.width * h / im.height)
    im = im.resize((w, h), Image.LANCZOS)
    zemin = Image.new("RGB", (1080, 1920), im.getpixel((2, h // 2)))
    zemin.paste(im, ((1080 - w) // 2, 0))
    zemin.save(os.path.join(CIKTI, "ekran_" + os.path.basename(f)))

def yazi(boyut, kalin=False):
    for ad in (["segoeuib.ttf", "arialbd.ttf"] if kalin else ["segoeui.ttf", "arial.ttf"]):
        try:
            return ImageFont.truetype(os.path.join(r"C:\Windows\Fonts", ad), boyut)
        except OSError:
            pass
    return ImageFont.load_default()

g = Image.new("RGB", (1024, 500))
d = ImageDraw.Draw(g)
for y in range(500):
    t = y / 499
    d.line([(0, y), (1024, y)], fill=(int(67 + (49 - 67) * t), int(56 + (46 - 56) * t), int(202 + (129 - 202) * t)))
ikon = Image.open(os.path.join(KOK, "tasarim", "ikon-1024.png")).convert("RGBA").resize((300, 300), Image.LANCZOS)
maske = Image.new("L", (300, 300), 0)
ImageDraw.Draw(maske).rounded_rectangle([0, 0, 299, 299], 66, fill=255)
g.paste(ikon, (70, 100), maske)
d.text((410, 120), "Araç Defteri", font=yazi(92, True), fill="white")
d.text((414, 240), "Mesaini yaz, maaşını bil.", font=yazi(40), fill=(224, 231, 255))
d.text((414, 310), "Tam ekran reklam yok · Üyelik yok", font=yazi(30), fill=(199, 210, 254))
g.save(os.path.join(CIKTI, "one_cikan_1024x500.png"))
print("tamam", len(glob.glob(os.path.join(CIKTI, "*.png"))))
