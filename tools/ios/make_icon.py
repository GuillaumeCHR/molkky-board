#!/usr/bin/env python3
"""Icône iOS (1024 × 1024, sans transparence) tirée de l'icône adaptative Android : mêmes tracés, mêmes couleurs,
même cadrage que l'icône 512 du Play Store (toile de 108 dp entière).

iOS arrondit lui-même les coins : l'image est carrée et pleine. Dessin avec Pillow, suréchantillonné ×4 puis réduit.
Usage : python3 tools/ios/make_icon.py
"""
import math
import pathlib

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/icon-1024.png"
SIZE = 1024
SS = 4
K = SIZE * SS / 108  # 1 dp de la toile Android en pixels suréchantillonnés

FOREST, SAFFRON, BIRCH, SHADE = "#1F4D3A", "#F2A93B", "#F4EBDD", "#E2C99E"


def p(x, y):
    return (x * K, y * K)


def quad(a, c, b, steps=24):
    """Points d'une courbe de Bézier quadratique de a à b (point de contrôle c)."""
    return [
        (
            (1 - t) ** 2 * a[0] + 2 * (1 - t) * t * c[0] + t**2 * b[0],
            (1 - t) ** 2 * a[1] + 2 * (1 - t) * t * c[1] + t**2 * b[1],
        )
        for t in (i / steps for i in range(steps + 1))
    ]


image = Image.new("RGB", (SIZE * SS, SIZE * SS), FOREST)
draw = ImageDraw.Draw(image)

# Jauge : arc de rayon 27 centré en (54, 54), de (67.5, 30.62) à (40.5, 30.62) par le bas, trait 6 à bouts ronds.
cx, cy, r, w = 54, 54, 27, 6
start = math.degrees(math.atan2(30.62 - cy, 67.5 - cx))
end = math.degrees(math.atan2(30.62 - cy, 40.5 - cx)) + 360
draw.arc([p(cx - r - w / 2, cy - r - w / 2), p(cx + r + w / 2, cy + r + w / 2)], start, end, fill=SAFFRON,
         width=round(w * K))
for x, y in ((67.5, 30.62), (40.5, 30.62)):
    draw.ellipse([p(x - w / 2, y - w / 2), p(x + w / 2, y + w / 2)], fill=SAFFRON)

# Corps de la quille : M44,37 L64,31 L64,69 Q64,74 59,74 L49,74 Q44,74 44,69 Z
body = [(44, 37), (64, 31), (64, 69)] + quad((64, 69), (64, 74), (59, 74)) + [(49, 74)] + quad((49, 74), (44, 74), (44, 69))
draw.polygon([p(*q) for q in body], fill=BIRCH)
# Flanc ombré : M60,32.2 L64,31 L64,69 Q64,74 59,74 L60,74 Z
flank = [(60, 32.2), (64, 31), (64, 69)] + quad((64, 69), (64, 74), (59, 74)) + [(60, 74)]
draw.polygon([p(*q) for q in flank], fill=SHADE)
# Biseau : M44,37 L64,31 L64,35.5 L44,41.5 Z
draw.polygon([p(44, 37), p(64, 31), p(64, 35.5), p(44, 41.5)], fill=SHADE)

image.resize((SIZE, SIZE), Image.LANCZOS).save(OUT, "PNG", optimize=True)
print(OUT)
