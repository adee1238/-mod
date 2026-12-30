#!/usr/bin/env python3
"""Redraw the 13 glaze surface tiles used by placed porcelain block models, plus white plate tiles.

Placed porcelain models map the full 16x16 tile onto every cuboid face, so these tiles are
designed as clean glazed surfaces (vertical glaze gradient, soft sheen, subtle kiln effects)
instead of item-icon shading palettes.
"""
from __future__ import annotations
import math, random
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
BLOCK = ROOT / "src/main/resources/assets/cakecut/textures/block"

def rgba(c):
    return (c[0], c[1], c[2], 255) if len(c) == 3 else tuple(c)

def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3))

def hash2(x, y, s=0):
    n = math.sin(x * 127.1 + y * 311.7 + s * 74.7) * 43758.5453
    return n - math.floor(n)

# ramps: hi, light, base, mid, shade, deep
RAMPS = {
    "white": [(255, 255, 255), (249, 251, 252), (240, 244, 247), (226, 233, 239), (205, 216, 226), (180, 194, 208)],
    "celadon": [(240, 252, 242), (214, 241, 222), (185, 225, 199), (153, 201, 174), (122, 172, 146), (96, 146, 122)],
    "ru": [(247, 254, 255), (220, 243, 246), (188, 224, 231), (154, 197, 207), (122, 166, 178), (98, 142, 156)],
    "ge": [(255, 251, 233), (246, 235, 212), (228, 212, 183), (201, 182, 149), (168, 147, 114), (134, 113, 84)],
    "jun": [(238, 246, 253), (203, 227, 244), (163, 199, 228), (125, 167, 208), (94, 135, 183), (70, 106, 156)],
    "jian": [(222, 226, 232), (100, 104, 112), (64, 68, 76), (46, 49, 57), (31, 33, 39), (16, 17, 21)],
    "blue_white": [(255, 255, 255), (247, 250, 253), (236, 242, 248), (218, 229, 240), (194, 210, 226), (166, 188, 210)],
    "underglaze_red": [(255, 253, 251), (252, 245, 240), (244, 233, 226), (231, 213, 205), (212, 188, 180), (188, 160, 154)],
    "famille": [(255, 254, 250), (253, 248, 242), (246, 238, 229), (233, 221, 211), (214, 199, 191), (190, 172, 168)],
    "sancai": [(255, 250, 226), (250, 230, 174), (238, 201, 116), (214, 164, 72), (170, 113, 44), (122, 78, 30)],
    "jilan": [(180, 212, 252), (100, 146, 224), (58, 103, 190), (37, 77, 160), (24, 54, 123), (15, 35, 86)],
    "yellow_glaze": [(255, 251, 216), (255, 234, 152), (248, 205, 86), (226, 169, 44), (184, 120, 20), (136, 82, 12)],
    "jihong": [(255, 210, 200), (228, 108, 108), (184, 50, 60), (146, 28, 42), (104, 15, 27), (66, 8, 16)],
}

def ramp_at(ramp, t):
    """Pick a stepped shade from the 6-colour ramp (pixel-art glaze bands)."""
    t = max(0.0, min(1.0, t)) * 5.0
    i = min(4, int(t))
    f = t - i
    # mostly stepped, slight blend at boundaries keeps bands soft
    if f < 0.30:
        return ramp[i]
    if f > 0.70:
        return ramp[i + 1]
    return mix(ramp[i], ramp[i + 1], 0.5)

def base_tile(typ):
    ramp = RAMPS[typ]
    img = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            t = 0.06 + 0.72 * (y / 15.0) + 0.14 * (x / 15.0)
            c = ramp_at(ramp, t)
            # glaze mottling
            n = hash2(x, y, 7)
            if n > 0.90:
                c = mix(c, ramp[1], 0.22)
            elif n < 0.08:
                c = mix(c, ramp[4], 0.14)
            # soft vertical specular streak top-left
            s = math.exp(-((x - 2.3) ** 2) / 1.7) * max(0.0, 1.0 - y / 8.5)
            if s > 0.04:
                c = mix(c, ramp[0], min(0.55, s * 0.60))
            # edge polish / shade
            if y == 0:
                c = mix(c, ramp[0], 0.28)
            elif y == 15:
                c = mix(c, ramp[5], 0.20)
            if x == 0:
                c = mix(c, ramp[1], 0.18)
            elif x == 15:
                c = mix(c, ramp[5], 0.16)
            img[y][x] = c
    return img

def make_crackle(seed, lines=3):
    rnd = random.Random(seed)
    pts = set()
    for i in range(lines):
        x = rnd.randint(2, 13)
        y = rnd.randint(0, 3)
        dx = rnd.choice((-1, 1))
        length = rnd.randint(8, 14)
        for _ in range(length):
            if not (0 <= x < 16 and 0 <= y < 16):
                break
            pts.add((x, y))
            y += 1
            if rnd.random() < 0.42:
                x += dx
            if rnd.random() < 0.16:
                dx = -dx
            x = min(15, max(0, x))
    return pts

def blob(img, cx, cy, rx, ry, col, strength, soft=0.85):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
            if d < 1.0 + soft:
                f = max(0.0, min(1.0, (1.0 + soft - d) / soft))
                if f > 0.02:
                    img[y][x] = mix(img[y][x], col, strength * f)

def apply_crackle(img, pts, col, strength, hl=None):
    for (x, y) in pts:
        img[y][x] = mix(img[y][x], col, strength)
        if hl and x + 1 < 16:
            img[y][x + 1] = mix(img[y][x + 1], hl, strength * 0.35)

def flower_dots(img, typ):
    """Soft ink-wash clouds and tiny blossoms for painted wares; low contrast so tiled cuboid faces stay clean."""
    if typ == "blue_white":
        dark, mid, pale, wash = (48, 86, 160), (98, 136, 202), (176, 198, 234), (216, 228, 246)
    elif typ == "underglaze_red":
        dark, mid, pale, wash = (150, 46, 50), (188, 92, 88), (230, 178, 168), (248, 226, 218)
    else:
        dark, mid, pale, wash = (216, 98, 136), (244, 154, 184), (255, 232, 134), (250, 230, 236)
    # soft rim-to-well ink wash
    blob(img, 4.6, 10.2, 4.4, 3.4, wash, 0.38, 1.2)
    blob(img, 11.8, 4.6, 3.4, 2.8, wash, 0.28, 1.2)
    if typ == "famille":
        blob(img, 10.5, 8.6, 3.0, 2.6, (232, 242, 222), 0.26, 1.2)
    # small 5-pixel blossoms
    spots = [(9, 9), (12, 4), (4, 12)]
    for cx, cy in spots:
        pts = [(0, 0, dark, 0.58), (1, 0, mid, 0.46), (-1, 0, mid, 0.42),
               (0, 1, mid, 0.40), (0, -1, pale, 0.44)]
        if typ == "famille":
            pts = [(0, 0, pale, 0.72), (1, 0, mid, 0.58), (-1, 0, mid, 0.54),
                   (0, 1, dark, 0.46), (0, -1, dark, 0.46), (1, 1, (126, 180, 134), 0.44),
                   (-1, -1, (126, 180, 134), 0.36)]
        for dx, dy, c, s_val in pts:
            xx, yy = cx + dx, cy + dy
            if 0 <= xx < 16 and 0 <= yy < 16:
                img[yy][xx] = mix(img[yy][xx], c, s_val)
    # little connecting sprigs
    for (x, y) in [(7, 11), (8, 10), (10, 7), (11, 6), (5, 9), (5, 7), (13, 7), (14, 8), (3, 4), (2, 3)]:
        img[y][x] = mix(img[y][x], mid, 0.30 if typ != "famille" else 0.36)
    # a few pale dots
    for (x, y) in [(1, 7), (14, 3), (7, 14), (13, 13)]:
        img[y][x] = mix(img[y][x], pale, 0.38)

def make_tile(typ):
    img = base_tile(typ)
    ramp = RAMPS[typ]
    if typ in ("celadon", "ru"):
        pts = make_crackle(41 if typ == "celadon" else 57, 2)
        apply_crackle(img, pts, ramp[4], 0.34, ramp[1])
    elif typ == "ge":
        pts = make_crackle(31, 2)
        apply_crackle(img, pts, (118, 96, 68), 0.40, (252, 240, 210))
        pts2 = make_crackle(97, 1)
        apply_crackle(img, pts2, (244, 222, 172), 0.34)
    elif typ == "jun":
        # soft sky-blue with purple/crimson cloud splashes
        blob(img, 4.4, 5.2, 3.6, 3.0, (156, 98, 188), 0.55, 1.0)
        blob(img, 9.8, 10.4, 3.8, 3.2, (188, 96, 122), 0.45, 1.0)
        blob(img, 11.6, 3.6, 2.4, 2.0, (168, 116, 198), 0.40, 0.9)
        blob(img, 3.0, 5.6, 1.5, 1.4, (224, 208, 244), 0.35, 0.8)
        # keep gloss streak bright
        for y in range(7):
            for x in (2, 3):
                s = max(0.0, 1.0 - y / 8.0)
                img[y][x] = mix(img[y][x], ramp[0], 0.30 * s)
    elif typ == "jian":
        # tenmoku: cool glossy iron-black glaze with sparse golden oil-spot flecks
        for y in range(16):
            for x in range(16):
                t = 0.16 + 0.56 * (y / 15.0) + 0.08 * (x / 15.0)
                img[y][x] = ramp_at(ramp, t)
        rnd = random.Random(113)
        for i in range(26):
            x = rnd.randint(1, 14); y = rnd.randint(1, 14)
            strength = 0.30 + 0.30 * rnd.random()
            img[y][x] = mix(img[y][x], (196, 152, 88), strength)
            if rnd.random() < 0.30:
                img[y + 1 if y < 14 else y - 1][x] = mix(img[y + 1 if y < 14 else y - 1][x], (160, 120, 72), strength * 0.55)
            if rnd.random() < 0.25:
                img[y][x + 1] = mix(img[y][x + 1], (168, 128, 78), strength * 0.50)
        # crisp cool glaze reflection top-left
        for y in range(0, 8):
            fade = 1.0 - y / 9.0
            img[y][2] = mix(img[y][2], (236, 238, 242), 0.36 * fade)
            img[y][3] = mix(img[y][3], (156, 160, 169), 0.24 * fade)
        img[1][2] = mix(img[1][2], (255, 255, 255), 0.45)
        for x in range(16):
            img[15][x] = mix(img[15][x], ramp[5], 0.30)
    elif typ == "sancai":
        return make_sancai_tile()
    elif typ in ("blue_white", "underglaze_red", "famille"):
        flower_dots(img, typ)
    elif typ in ("jilan", "yellow_glaze", "jihong"):
        # glossy caramel glaze: crisp top-left highlight and deep bottom edge
        for x in (2, 3):
            for y in range(0, 8):
                s = max(0.0, 1.0 - y / 8.5)
                img[y][x] = mix(img[y][x], ramp[0], 0.42 * s)
        img[1][2] = mix(img[1][2], (255, 255, 255), 0.35)
    return img

def save(img_grid, name):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), rgba(img_grid[y][x]))
    im.save(BLOCK / f"{name}.png")

# ---------- Tang sancai (muted, limited-palette edition) ----------
# Only three glaze families: muted sage green, warm cream seam, honey/amber body.
SANCAI = {
    "deep": (108, 78, 46), "amber_d": (154, 112, 62), "amber": (192, 150, 88),
    "honey": (214, 180, 120), "cream": (232, 210, 164), "cream_hi": (244, 232, 200),
    "green_d": (92, 114, 78), "green": (122, 146, 96), "green_l": (158, 176, 128),
    "green_hi": (188, 202, 158),
}

def sancai_base_amber(x, y):
    t = 0.06 + 0.78 * (y / 15.0) + 0.14 * (x / 15.0)
    stops = [SANCAI["cream_hi"], SANCAI["cream"], SANCAI["honey"], SANCAI["amber"],
             SANCAI["amber_d"], SANCAI["deep"]]
    t = max(0.0, min(0.999, t)) * 5.0
    i = int(t)
    f = t - i
    if f < 0.32:
        return stops[i]
    if f > 0.68:
        return stops[i + 1]
    return mix(stops[i], stops[i + 1], 0.5)

def make_sancai_tile():
    """Calm Tang sancai surface: sage-green glaze dipping from the rim, a cream seam,
    and a honey/amber body. 12 flat colours instead of multi-blob blending, so small
    cuboid faces stay clean when the tile is repeated across a placed model."""
    C = SANCAI
    g = [[sancai_base_amber(x, y) for x in range(16)] for y in range(16)]
    bound = [5.5, 6.5, 7.5, 8.2, 8.5, 8.2, 7.2, 6.0, 4.8, 4.2, 4.4, 5.2, 6.4, 7.6, 8.2, 7.8]
    for x in range(16):
        b = bound[x]
        for y in range(16):
            if y < b:
                if y == 0:
                    c = C["green_l"]
                elif y == 1:
                    c = C["green_hi"] if x < 8 else C["green_l"]
                elif y > b - 1.5:
                    c = C["green_d"]
                else:
                    c = C["green"]
                g[y][x] = c
    # cream seam where the green glaze meets the amber body
    for x in range(16):
        yb = int(math.ceil(bound[x] - 0.01))
        if yb < 15:
            g[yb][x] = C["cream"] if x < 9 else C["honey"]
        if yb + 1 < 15 and x < 12:
            g[yb + 1][x] = C["honey"] if (x + yb) % 3 else C["cream"]
    g[0][1] = C["green_hi"]
    g[0][2] = C["green_hi"]
    for x in range(16):
        g[15][x] = C["deep"]
    return g

def make_sancai_plate_top():
    """Quiet concentric plate: honey/amber body with a sage-green glaze pool in the well."""
    C = SANCAI
    g = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            light = (8 - x) * 0.045 + (8 - y) * 0.075
            if r < 2.35:
                c = C["green_l"] if (light > -0.25 and r < 1.6) else C["green"]
                if r < 0.9 and light > 0:
                    c = C["green_hi"]
            elif r < 2.95:
                c = C["amber_d"]
            elif r < 3.7:
                c = C["honey"] if light > 0.0 else mix(C["honey"], C["amber"], 0.55)
            elif r < 5.9:
                c = C["honey"] if light > 0.06 else C["amber"]
            elif r < 6.55:
                c = C["amber_d"]
            elif r < 7.35:
                c = C["honey"] if light > -0.12 else C["amber"]
            else:
                c = C["deep"] if (x > 8 and y > 8) else C["amber_d"]
            g[y][x] = c
    return g

def make_sancai_plate_side():
    C = SANCAI
    g = [[None] * 16 for _ in range(16)]
    rows = [C["cream_hi"], C["cream"], C["honey"], C["amber"], C["amber_d"], C["amber_d"],
            C["amber"], C["honey"], C["green_l"], C["green"], C["green"], C["green_l"],
            C["honey"], C["amber"], C["amber_d"], C["deep"]]
    for y in range(16):
        for x in range(16):
            c = rows[y]
            if x == 0 and y < 6:
                c = C["cream_hi"] if y < 2 else c
            if x >= 14 and y > 8:
                c = mix(c, C["deep"], 0.35)
            g[y][x] = c
    return g

def make_white_plate_top():
    """Warm white porcelain plate seen from above: clean ivory glaze with soft concentric rim."""
    hi, light, base, mid, shade, deep = RAMPS["white"]
    img = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            light_side = (8 - x) * 0.035 + (8 - y) * 0.06
            t = 0.36 + (r / 8.0) * 0.34 - light_side * 1.8
            # center well bright, middle slope base, rim band with soft blue-grey accent
            if r < 2.1:
                c = mix(light, hi, 0.45 + light_side * 0.5)
            elif r < 2.9:
                c = mix(base, mid, 0.45)          # inner shoulder shadow
            elif r < 3.7:
                c = mix(light, base, 0.45 + light_side)
            elif r < 5.9:
                c = mix(base, light, 0.30 + light_side * 1.6)
            elif r < 6.55:
                c = mix(mid, shade, 0.35)         # rim groove
            elif r < 7.35:
                c = mix(base, light, 0.55 + light_side * 1.4)
            else:
                c = mix(shade, deep, 0.25 + (0.25 if x > 8 and y > 8 else 0.0))
            # gentle brush-like blue-grey decoration ring (very subtle)
            if 3.9 <= r < 4.8 and (x + y) % 3 != 0:
                c = mix(c, (146, 176, 208), 0.22)
            if 4.8 <= r < 5.1 and (x + 2 * y) % 4 == 0:
                c = mix(c, (146, 176, 208), 0.16)
            # top-left highlight arc
            if 5.6 <= r <= 6.5 and x < 8 and y < 8:
                c = mix(c, hi, 0.50)
            if r > 7.0 and x > 7 and y > 7:
                c = mix(c, shade, 0.25)
            img[y][x] = c
    return img

def make_white_plate_side():
    hi, light, base, mid, shade, deep = RAMPS["white"]
    img = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if y == 0: c = hi
            elif y == 1: c = mix(hi, light, 0.45)
            elif y == 2: c = light
            elif y == 3: c = mix(light, base, 0.55)
            elif y == 4: c = base
            elif y == 5: c = mix(base, mid, 0.55)
            elif y == 6: c = mid
            elif y <= 12: c = mix(base, light, 0.38)
            elif y == 13: c = mid
            elif y == 14: c = shade
            else: c = deep
            if x in (2, 3):
                c = mix(c, hi, 0.28)
            elif x == 13:
                c = mix(c, deep, 0.18)
            img[y][x] = c
    # delicate blue-grey rim line
    for x in range(16):
        if x % 2 == 0:
            img[8][x] = mix(img[8][x], (142, 172, 204), 0.30)
    return img

def generate_all():
    for typ in RAMPS:
        save(make_tile(typ), f"porcelain_{typ}")
    save(make_white_plate_top(), "plate_top")
    save(make_white_plate_side(), "plate_side")
    save(make_sancai_plate_top(), "plate_top_sancai")
    save(make_sancai_plate_side(), "plate_side_sancai")

if __name__ == "__main__":
    generate_all()
    print("placed glaze tiles: done")
