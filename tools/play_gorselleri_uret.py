#!/usr/bin/env python3
"""Google Play mağaza görsellerini hazırlar (docs/play/):
- simge-512.png      : 512x512, 32-bit PNG (alfa kanallı), depo sahibinin logosundan
- tanitim-1024x500.png: 1024x500, 24-bit PNG (alfasız), logo + uygulama adı + kısa tanıtım
- ekran-*.png        : 1080x2340 ekran görüntüleri, 24-bit PNG (alfasız)
  (önce: ./test.sh --tests '*PlayScreenshotsTest*' -> docs/ekran-goruntuleri/play-*.png)
Kullanım: python3 tools/play_gorselleri_uret.py
"""
import glob
import os

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUT = os.path.join(ROOT, "docs", "play")
LOGO = os.path.join(ROOT, "docs", "logo", "uygulama-logosu-kaynak.jpg")
FONT_B = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_R = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
NAVY = (16, 31, 57)
GOLD = (228, 184, 82)
CREAM = (246, 242, 230)

os.makedirs(OUT, exist_ok=True)
logo = Image.open(LOGO).convert("RGB")

# 1) Simge 512x512 (Play köşeleri kendisi yuvarlar; tam kare verilir)
icon = logo.resize((512, 512), Image.LANCZOS).convert("RGBA")
icon.save(os.path.join(OUT, "simge-512.png"), optimize=True)

# 2) Tanıtım görseli 1024x500
fg = Image.new("RGB", (1024, 500), NAVY)
d = ImageDraw.Draw(fg)
for y in range(500):  # hafif dikey renk geçişi
    t = y / 499.0
    c = tuple(int(NAVY[i] * (1 - t) + (8, 20, 38)[i] * t) for i in range(3))
    d.line([(0, y), (1024, y)], fill=c)
lg = logo.resize((380, 380), Image.LANCZOS)
mask = Image.new("L", (380, 380), 0)
ImageDraw.Draw(mask).rounded_rectangle((0, 0, 379, 379), radius=70, fill=255)
fg.paste(lg, (60, 60), mask)
title = ImageFont.truetype(FONT_B, 60)
sub = ImageFont.truetype(FONT_R, 30)
small = ImageFont.truetype(FONT_B, 26)
d.text((480, 120), "Kolay", font=title, fill=CREAM)
d.text((480, 190), "Namaz Vakti", font=title, fill=GOLD)
d.text((482, 285), "Büyük yazılı vakitler, ezan,", font=sub, fill=CREAM)
d.text((482, 325), "kıble, dualar ve zikirmatik", font=sub, fill=CREAM)
d.text((482, 385), "Reklamsız • İnternetsiz vakitler", font=small, fill=GOLD)
fg.save(os.path.join(OUT, "tanitim-1024x500.png"), optimize=True)

# 3) Ekran görüntüleri (alfasız)
for old in glob.glob(os.path.join(OUT, "ekran-*.png")):
    os.remove(old)
shots = sorted(glob.glob(os.path.join(ROOT, "docs", "ekran-goruntuleri", "play-*.png")))
for i, f in enumerate(shots, 1):
    im = Image.open(f).convert("RGB")
    name = os.path.basename(f).replace("play-", "ekran-")
    im.save(os.path.join(OUT, name), optimize=True)

for f in sorted(x for x in os.listdir(OUT) if x.endswith(".png")):
    im = Image.open(os.path.join(OUT, f))
    print(f, im.size, im.mode, os.path.getsize(os.path.join(OUT, f)) // 1024, "KB")
