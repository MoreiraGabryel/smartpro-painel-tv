#!/usr/bin/env python3
# Gera o banner do Android TV (320x180) do Painel Time: fundo preto, texto branco simples.
# Uso: python3 -I make_banner.py <saida.png>
import sys
from PIL import Image, ImageDraw, ImageFont

out = sys.argv[1]
img = Image.new("RGB", (320, 180), (0, 0, 0))
draw = ImageDraw.Draw(img)
font = ImageFont.load_default(size=34)
text = "Painel Time"
box = draw.textbbox((0, 0), text, font=font)
w, h = box[2] - box[0], box[3] - box[1]
draw.text(((320 - w) / 2 - box[0], (180 - h) / 2 - box[1]), text, fill=(255, 255, 255), font=font)
img.save(out, "PNG")
print("banner:", out, img.size)
