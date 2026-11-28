from PIL import Image
import colorsys
import sys

ROOT = "src/main/resources/assets/reelsedition/textures"
MC = "/tmp/mcitem"

def whiten_powder(path=ROOT + "/item/fent/fent_powder.png"):
    img = Image.open(path).convert("RGBA")
    out = img.copy()
    px, dst = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            s *= 0.38
            v = min(1.0, v * 1.05 + 0.02)
            nr, ng, nb = colorsys.hsv_to_rgb(h, s, v)
            dst[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), a)
    out.save(path)
    print("whitened", path)

def fent_palette():
    still = Image.open(ROOT + "/block/fluid/fent_still.png").convert("RGBA")
    frame = still.crop((0, 0, 16, 16))
    cols = [p[:3] for p in frame.getdata() if p[3] > 0]
    cols.sort(key=lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2])

    return [cols[int((len(cols) - 1) * i / 3)] for i in range(4)]

def build_bucket(src=MC + "/water_bucket.png", dst=ROOT + "/item/fent_bucket.png"):
    palette = fent_palette()
    img = Image.open(src).convert("RGBA")
    px, out = img.load(), img.copy()
    dstpx = out.load()

    fluid = [
        (x, y)
        for y in range(img.height)
        for x in range(img.width)
        if px[x, y][3] > 0 and px[x, y][2] - px[x, y][0] > 25
    ]
    lum = {p: 0.299 * px[p][0] + 0.587 * px[p][1] + 0.114 * px[p][2] for p in fluid}
    lo, hi = min(lum.values()), max(lum.values())
    for p in fluid:
        t = (lum[p] - lo) / (hi - lo) if hi > lo else 0.0
        c = palette[min(len(palette) - 1, int(round(t * (len(palette) - 1))))]
        dstpx[p[0], p[1]] = (c[0], c[1], c[2], px[p[0], p[1]][3])
    out.save(dst)
    print("wrote", dst, len(fluid), "fluid pixels", "palette", palette)

if __name__ == "__main__":
    whiten_powder()
    build_bucket()
