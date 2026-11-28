from PIL import Image
import random
import sys

SRC = sys.argv[1] if len(sys.argv) > 1 else "/tmp/mcbrick/brick.png"
DST = sys.argv[2] if len(sys.argv) > 2 else (
    "src/main/resources/assets/reelsedition/textures/item/fent_brick.png"
)

img = Image.open(SRC).convert("RGBA")
px = img.load()
random.seed(7)

DARK = (0xB8, 0xB6, 0xAE)
LIGHT = (0xFD, 0xFC, 0xF8)

for y in range(img.height):
    for x in range(img.width):
        r, g, b, a = px[x, y]
        if a == 0:
            continue
        lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0

        t = max(0.0, min(1.0, (lum - 0.12) / 0.42))
        t = t ** 0.85
        col = [DARK[i] + (LIGHT[i] - DARK[i]) * t for i in range(3)]

        roll = random.random()
        if roll < 0.10:
            col = [c * 0.90 for c in col]
        elif roll > 0.90:
            col = [min(255.0, c * 1.04) for c in col]

        px[x, y] = (
            int(max(0, min(255, col[0]))),
            int(max(0, min(255, col[1]))),
            int(max(0, min(255, col[2]))),
            a,
        )

img.save(DST)
print("wrote", DST, img.size)
