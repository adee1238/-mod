#!/usr/bin/env python3
"""Re-draw all cakecut native textures (items, blocks, GUI) in a richer porcelain art style.

Only cakecut-original art is regenerated; copied vanilla / Farmer's Delight food textures
under textures/item/plate_food and textures/item/cup_drink are left untouched.
"""
from __future__ import annotations

import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw

from porcelain_sprites import ART

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/cakecut"
TEX = ASSETS / "textures"
MASKS = json.loads((Path(__file__).resolve().parent / "texture_masks.json").read_text())

SHAPES = ["plate", "bowl", "cup", "vase", "dish", "teapot", "jar", "box", "pillow", "zun",
          "censer", "lamp", "vat", "flower_pot", "spoon", "brush_pot", "water_dropper",
          "garden_stool", "chopstick_rest", "inkstone"]
TYPES = ["celadon", "ru", "ge", "jun", "jian", "blue_white", "underglaze_red", "famille",
         "sancai", "jilan", "yellow_glaze", "jihong"]
WHITE_ITEM = ["ceramic_plate", "porcelain_bowl", "porcelain_cup", "porcelain_vase", "porcelain_dish",
              "porcelain_teapot", "porcelain_jar", "porcelain_box", "porcelain_pillow", "porcelain_zun",
              "porcelain_censer", "porcelain_lamp", "porcelain_vat", "porcelain_flower_pot",
              "porcelain_spoon", "porcelain_brush_pot", "porcelain_water_dropper",
              "porcelain_garden_stool", "porcelain_chopstick_rest", "porcelain_inkstone"]
SHAPE_WHITE = dict(zip(SHAPES, WHITE_ITEM))


def rgba(c):
    return tuple(c) + (255,) if len(c) == 3 else tuple(c)


def mix(a, b, t):
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3)) + (255,)


def pal(outline, deep, shadow, mid, base, light, hi, gloss=None, bias=0.25):
    return dict(outline=rgba(outline), deep=rgba(deep), shadow=rgba(shadow), mid=rgba(mid),
                base=rgba(base), light=rgba(light), hi=rgba(hi), gloss=rgba(gloss or hi), bias=bias)


P = {
    "white": pal((52, 76, 102), (112, 142, 168), (150, 178, 202), (188, 212, 230),
                 (224, 238, 248), (245, 251, 255), (255, 255, 255), (252, 254, 255), 0.48),
    "celadon": pal((43, 73, 64), (96, 142, 122), (126, 176, 151), (158, 204, 177),
                   (188, 225, 198), (220, 243, 220), (249, 255, 241), (230, 248, 226), 0.35),
    "ru": pal((38, 74, 84), (78, 130, 141), (113, 169, 178), (148, 201, 207),
              (185, 228, 232), (222, 246, 247), (250, 255, 255), (232, 250, 250), 0.35),
    "ge": pal((70, 56, 42), (126, 107, 82), (164, 143, 111), (201, 182, 148),
              (236, 222, 191), (250, 240, 215), (255, 252, 236), (252, 245, 224), 0.36),
    "jun": pal((54, 45, 95), (95, 82, 153), (123, 107, 190), (151, 133, 215),
               (179, 162, 235), (211, 199, 250), (245, 242, 255), (224, 215, 252), 0.30),
    "jian": pal((16, 12, 11), (42, 32, 28), (58, 45, 38), (76, 59, 48),
                (97, 75, 57), (130, 100, 74), (235, 202, 141), (205, 168, 110), 0.02),
    "blue_white": pal((28, 46, 82), (86, 112, 151), (124, 150, 185), (173, 194, 219),
                      (222, 234, 244), (247, 251, 255), (255, 255, 255), (250, 253, 255), 0.28),
    "underglaze_red": pal((64, 32, 35), (126, 78, 78), (162, 114, 110), (205, 166, 160),
                          (240, 224, 218), (252, 244, 239), (255, 255, 255), (252, 247, 242), 0.28),
    "famille": pal((66, 50, 62), (128, 108, 120), (166, 144, 154), (208, 190, 196),
                   (244, 236, 232), (255, 250, 246), (255, 255, 255), (255, 252, 248), 0.34),
    "sancai": pal((58, 42, 26), (128, 91, 38), (176, 128, 50), (214, 169, 80),
                  (241, 216, 160), (255, 248, 227), (255, 255, 245), (255, 250, 228), 0.35),
    "jilan": pal((13, 29, 63), (21, 52, 109), (30, 73, 147), (43, 94, 178),
                 (62, 121, 207), (107, 161, 235), (207, 230, 255), (160, 203, 249), 0.02),
    "yellow_glaze": pal((68, 42, 10), (134, 86, 17), (184, 125, 24), (224, 165, 37),
                        (248, 206, 74), (255, 233, 145), (255, 252, 221), (255, 242, 179), 0.22),
    "jihong": pal((46, 8, 16), (92, 17, 29), (132, 25, 40), (175, 40, 53),
                  (213, 73, 82), (239, 137, 137), (255, 224, 218), (248, 184, 178), 0.12),
    "mold": pal((52, 32, 18), (88, 54, 29), (120, 78, 42), (152, 102, 58),
                (188, 134, 82), (218, 168, 108), (246, 208, 150), (228, 182, 120), 0.39),
    "wet": pal((58, 52, 46), (104, 96, 88), (136, 128, 116), (168, 160, 146),
               (198, 190, 176), (224, 218, 206), (246, 242, 234), (234, 228, 216), 0.36),
}

MOLD = P["mold"]
WET = P["wet"]
CLAY_PALETTES = {
    "kaolin": pal((90, 82, 70), (154, 144, 127), (180, 168, 149), (209, 198, 180),
                  (235, 226, 210), (250, 244, 233), (255, 253, 247), (250, 246, 238), 0.38),
    "red": pal((72, 38, 26), (128, 68, 45), (154, 85, 56), (184, 108, 74),
               (215, 139, 100), (238, 178, 137), (255, 224, 196), (244, 196, 162), 0.34),
    "zijin": pal((43, 27, 39), (77, 50, 70), (96, 65, 88), (121, 86, 109),
                 (147, 109, 132), (174, 137, 158), (216, 190, 205), (197, 166, 181), 0.32),
    "qinghui": pal((45, 59, 69), (83, 103, 115), (102, 124, 137), (128, 150, 163),
                   (158, 178, 189), (185, 204, 213), (229, 241, 246), (211, 227, 234), 0.34),
    "huangsha": pal((82, 58, 27), (142, 104, 52), (169, 127, 66), (202, 160, 93),
                    (230, 193, 119), (247, 218, 151), (255, 241, 195), (250, 227, 173), 0.35),
}


def parse_mask(rows):
    return [[rows[y * 16 + x] == "#" for x in range(16)] for y in range(16)]


def depth_map(m):
    depth = [[0] * 16 for _ in range(16)]
    cur = [row[:] for row in m]
    dd = 0
    while True:
        dd += 1
        nxt = [[False] * 16 for _ in range(16)]
        anyn = False
        for y in range(16):
            for x in range(16):
                if cur[y][x] and 0 < x < 15 and 0 < y < 15 and cur[y - 1][x] and cur[y + 1][x] and cur[y][x - 1] and cur[y][x + 1]:
                    nxt[y][x] = True
                    depth[y][x] = dd
                    anyn = True
        if not anyn:
            break
        cur = nxt
    return depth


def render_base(mask, palette, bias=None):
    m = mask
    depth = depth_map(m)
    bias = palette.get("bias", 0.25) if bias is None else bias

    def deg(x, y):
        return not (0 <= x < 16 and 0 <= y < 16 and m[y][x])

    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if not m[y][x]:
                continue
            if deg(x - 1, y) or deg(x + 1, y) or deg(x, y - 1) or deg(x, y + 1):
                c = palette["outline"]
            else:
                le = deg(x - 1, y) or deg(x - 2, y)
                te = deg(x, y - 1) or deg(x, y - 2)
                re = deg(x + 1, y) or deg(x + 2, y)
                be = deg(x, y + 1) or deg(x, y + 2)
                l = (7.5 - x) / 7.5 * 0.5 + (7.5 - y) / 7.5 * 0.9 + bias
                if be and re:
                    c = palette["deep"] if depth[y][x] <= 1 else palette["shadow"]
                elif be:
                    c = palette["shadow"] if depth[y][x] <= 1 else palette["mid"]
                elif re:
                    c = palette["shadow"] if depth[y][x] <= 1 else palette["mid"]
                elif te:
                    c = palette["light"] if depth[y][x] >= 1 else palette["base"]
                elif le:
                    c = palette["hi"] if depth[y][x] >= 2 else palette["light"]
                else:
                    if l > 0.95:
                        c = palette["light"]
                    elif l > 0.45:
                        c = palette["base"]
                    elif l > 0.05:
                        c = palette["mid"]
                    elif l > -0.45:
                        c = palette["shadow"]
                    else:
                        c = palette["deep"]
            img.putpixel((x, y), c)
    return img, depth


def gloss(img, mask, depth, palette, count=2):
    cands = []
    for y in range(16):
        for x in range(16):
            if mask[y][x] and depth[y][x] >= 2:
                cands.append((depth[y][x] * 2 - x * 0.5 - y * 0.8, x, y))
    cands.sort(reverse=True)
    used = 0
    keys = (palette["base"], palette["light"], palette["mid"], palette["shadow"], palette["deep"])
    for _, x, y in cands:
        if used >= count:
            break
        if img.getpixel((x, y)) in keys:
            img.putpixel((x, y), palette["hi"] if used == 0 else palette["gloss"])
            used += 1


def paint(img, mask, depth, x, y, color, blend=0.7, min_depth=1):
    if 0 <= x < 16 and 0 <= y < 16 and mask[y][x] and depth[y][x] >= min_depth:
        img.putpixel((x, y), mix(img.getpixel((x, y)), color, blend))


def hline(img, mask, depth, y, x0, x1, color, blend=0.7):
    for x in range(x0, x1 + 1):
        paint(img, mask, depth, x, y, color, blend)


def apply_overlay(img, mask, depth, ov, strength=0.78):
    for y in range(16):
        for x in range(16):
            c = ov[y][x]
            if c is not None and mask[y][x] and depth[y][x] >= 1:
                img.putpixel((x, y), mix(img.getpixel((x, y)), c, strength))


# ---------------- motifs ----------------

def overlay_map():
    return [[None] * 16 for _ in range(16)]


def setpx(ov, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        ov[y][x] = c


def rosette(ov, cx, cy, cols, big=False):
    dark, mid, light, leaf = cols
    setpx(ov, cx, cy, dark)
    for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
        setpx(ov, cx + dx, cy + dy, mid)
    for dx, dy in [(-1, -1), (1, -1), (-1, 1), (1, 1)]:
        setpx(ov, cx + dx, cy + dy, light)
    if big:
        for dx, dy in [(0, -2), (0, 2), (-2, 0), (2, 0)]:
            setpx(ov, cx + dx, cy + dy, dark)
        for dx, dy in [(-2, -1), (2, -1), (-2, 1), (2, 1), (-1, -2), (1, -2), (-1, 2), (1, 2)]:
            setpx(ov, cx + dx, cy + dy, leaf)


def art_motif(shape, mask, depth, typ):
    ov = overlay_map()
    pix = [(x, y) for y in range(16) for x in range(16) if mask[y][x] and depth[y][x] >= 1]
    if not pix:
        return ov, 0.78
    xs = [p[0] for p in pix]
    ys = [p[1] for p in pix]
    minx, maxx, miny, maxy = min(xs), max(xs), min(ys), max(ys)
    cx = (minx + maxx) // 2
    cy = (miny + maxy) // 2
    st = 0.76
    if typ == "blue_white":
        cols = ((32, 60, 142, 255), (56, 90, 174, 255), (126, 156, 216, 255), (46, 78, 162, 255))
    elif typ == "underglaze_red":
        cols = ((142, 30, 38, 255), (178, 42, 48, 255), (222, 126, 118, 255), (158, 52, 54, 255))
    elif typ == "famille":
        cols = ((216, 92, 132, 255), (244, 160, 186, 255), (255, 232, 130, 255), (118, 176, 128, 255))
        st = 0.84
    else:
        return ov, st
    wide = (maxx - minx) >= 11 and (maxy - miny) <= 6
    tall = (maxy - miny) >= 10
    if typ == "famille":
        rosette(ov, cx, cy, cols, big=False)
        setpx(ov, cx, cy, cols[2])
        for dx, dy in [(-2, -1), (2, -1), (-2, 1), (2, 1), (-1, 2), (1, 2)]:
            setpx(ov, cx + dx, cy + dy, cols[3])
        if wide:
            for dx in (-4, 4):
                setpx(ov, cx + dx, cy - 1, cols[1])
                setpx(ov, cx + dx, cy, cols[2])
                setpx(ov, cx + dx, cy + 1, cols[3])
        elif tall:
            for dx, dy, k in [(-2, -3, 0), (2, -3, 2), (-2, 3, 1), (2, 3, 2)]:
                setpx(ov, cx + dx, cy + dy, cols[k])
            for dx, dy in [(-3, 0), (3, 0)]:
                setpx(ov, cx + dx, cy + dy, cols[3])
    else:
        rosette(ov, cx, cy, cols, big=(shape in ("vase", "jar", "zun", "vat", "garden_stool")))
        if tall:
            for dy in (-4, 4):
                yy = cy + dy
                if 0 <= yy < 16 and mask[yy][cx] and depth[yy][cx] >= 1:
                    setpx(ov, cx, yy, cols[0])
                    setpx(ov, cx - 1, yy, cols[1])
                    setpx(ov, cx + 1, yy, cols[1])
        elif wide:
            for dx in (-4, 4):
                setpx(ov, cx + dx, cy - 1, cols[1])
                setpx(ov, cx + dx, cy + 1, cols[1])
    if wide:
        for x in range(minx + 1, maxx, 2):
            if mask[miny][x] and depth[miny][x] >= 1:
                setpx(ov, x, miny, cols[2])
    return ov, st


def tile_motif(typ, x, y, d, orig):
    if typ == "ge":
        if ((x + 2 * y) % 7 == 0 and (x * 3 + y) % 5 != 0) or ((2 * x - y) % 9 == 0 and (x + y) % 4 != 0):
            return (112, 92, 68, 255)
        if (x + 2 * y - 1) % 7 == 0 and (x * 3 + y) % 5 != 0 and (x + y) % 2 == 0:
            return (252, 240, 210, 255)
    elif typ == "ru":
        if ((x + 2 * y) % 7 == 0 and y % 2 == 0) or ((x * 2 + y) % 11 == 0 and x % 2 == 1):
            return (96, 152, 160, 255)
    elif typ == "celadon":
        if ((x + 2 * y) % 6 == 0 and (x * 2 + y) % 5 in (1, 2)) or ((x + y) % 9 == 0 and (x - y) % 3 == 0):
            return (96, 154, 128, 255)
        if (x - 2 * y) % 8 == 0 and x % 2 == 0:
            return (214, 240, 215, 255)
    elif typ == "jun":
        blues = {(3, 5), (4, 5), (4, 6), (5, 6), (11, 9), (10, 9), (11, 10), (12, 10), (7, 11), (7, 12)}
        roses = {(9, 5), (10, 5), (9, 6), (10, 6), (4, 10), (5, 10), (8, 9), (8, 10), (12, 7)}
        if (x, y) in blues:
            return (76, 145, 210, 255) if (x + y) % 2 else (132, 191, 234, 255)
        if (x, y) in roses:
            return (173, 84, 130, 255) if (x + y) % 2 else (205, 122, 160, 255)
        if (x, y) in {(2, 7), (6, 7), (12, 12), (5, 4)}:
            return (224, 214, 245, 255)
    elif typ == "jian":
        if (x * 2 + y * 3) % 7 == 0:
            return (170, 114, 64, 255) if (x + y) % 3 else (215, 165, 97, 255)
        if (x * 3 + y * 2) % 11 == 0:
            return (128, 86, 52, 255)
        if (x, y) in {(5, 6), (8, 8), (11, 6), (7, 11), (12, 11), (4, 10)}:
            return (228, 185, 112, 255)
    elif typ == "sancai":
        w = (y + ((x // 2) % 3)) % 6
        if w in (0, 1):
            return (228, 174, 54, 255)
        if w == 2:
            return (94, 157, 98, 255)
        if w == 3:
            return (246, 235, 207, 255)
        if w == 4:
            return (203, 146, 45, 255)
    elif typ == "jilan":
        if (x + 2 * y) % 7 == 0 and (x * 2 + y) % 4 == 0:
            return (88, 144, 228, 255)
        if (x - y) % 9 == 0 and (x + y) % 3 == 0:
            return (146, 190, 247, 255)
        if (x * 3 + y) % 13 == 0:
            return (32, 72, 145, 255)
    elif typ == "yellow_glaze":
        if (y + (x // 3)) % 5 == 0 and x % 2 == 0:
            return (255, 228, 132, 255)
        if (x + y * 2) % 9 == 0:
            return (210, 145, 28, 255)
        if (x, y) in {(4, 6), (10, 8), (6, 11)}:
            return (255, 248, 200, 255)
    elif typ == "jihong":
        if (x * 2 + y) % 7 == 0 and x % 2 == 0:
            return (232, 112, 114, 255)
        if (x + 2 * y) % 11 == 0:
            return (105, 19, 32, 255)
        if (x, y) in {(5, 6), (9, 7), (11, 10)}:
            return (249, 174, 166, 255)
    return None


TILE_STRENGTH = {"ge": 0.88, "ru": 0.78, "celadon": 0.68, "jun": 0.84, "jian": 0.84,
                 "sancai": 0.78, "jilan": 0.68, "yellow_glaze": 0.62, "jihong": 0.62}


def apply_motif(img, mask, depth, typ, shape=None):
    if typ in ("blue_white", "underglaze_red", "famille"):
        ov, st = art_motif(shape or SHAPE_FOR_MASK.get(id(mask), "vase"), mask, depth, typ)
        apply_overlay(img, mask, depth, ov, st)
        return
    st = TILE_STRENGTH.get(typ, 0)
    if st <= 0:
        return
    for y in range(16):
        for x in range(16):
            if mask[y][x] and depth[y][x] >= 1:
                c = tile_motif(typ, x, y, depth[y][x], img.getpixel((x, y)))
                if c is not None:
                    img.putpixel((x, y), mix(img.getpixel((x, y)), c, st))


SHAPE_FOR_MASK = {}


def mask_for(shape, broken=False):
    m = parse_mask(MASKS["broken" if broken else "white"][shape])
    SHAPE_FOR_MASK[id(m)] = shape
    return m


def shape_details(img, mask, depth, palette, shape):
    """Hand-placed seam, rim and foot highlights to make every shape read clearly."""
    hi, light, mid, shadow, deep, outline = (palette[k] for k in ("hi", "light", "mid", "shadow", "deep", "outline"))
    if shape == "plate":
        hline(img, mask, depth, 5, 5, 10, hi, 0.55)
        hline(img, mask, depth, 9, 5, 10, mid, 0.55)
        hline(img, mask, depth, 7, 6, 8, hi, 0.35)
    elif shape == "dish":
        hline(img, mask, depth, 6, 4, 11, hi, 0.55)
        hline(img, mask, depth, 9, 5, 10, mid, 0.5)
    elif shape == "bowl":
        hline(img, mask, depth, 5, 3, 12, hi, 0.6)
        hline(img, mask, depth, 6, 4, 11, light, 0.4)
        hline(img, mask, depth, 12, 5, 9, shadow, 0.5)
    elif shape == "cup":
        hline(img, mask, depth, 4, 3, 10, hi, 0.6)
        hline(img, mask, depth, 12, 5, 8, shadow, 0.5)
    elif shape == "vase":
        hline(img, mask, depth, 1, 6, 9, hi, 0.55)
        hline(img, mask, depth, 4, 6, 9, light, 0.4)
        hline(img, mask, depth, 12, 6, 9, shadow, 0.45)
    elif shape == "teapot":
        hline(img, mask, depth, 5, 6, 9, shadow, 0.45)
        hline(img, mask, depth, 7, 5, 8, hi, 0.4)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.45)
    elif shape == "jar":
        hline(img, mask, depth, 4, 6, 9, shadow, 0.45)
        hline(img, mask, depth, 6, 6, 9, light, 0.45)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.45)
    elif shape == "box":
        hline(img, mask, depth, 5, 4, 11, hi, 0.55)
        hline(img, mask, depth, 7, 4, 10, light, 0.45)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.45)
    elif shape == "pillow":
        hline(img, mask, depth, 7, 6, 9, shadow, 0.45)
        for xx in (2, 13):
            paint(img, mask, depth, xx, 5, hi, 0.55)
        hline(img, mask, depth, 12, 5, 10, shadow, 0.45)
    elif shape == "zun":
        hline(img, mask, depth, 2, 5, 10, hi, 0.5)
        hline(img, mask, depth, 5, 6, 9, light, 0.4)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.5)
    elif shape == "censer":
        hline(img, mask, depth, 6, 2, 13, hi, 0.5)
        hline(img, mask, depth, 7, 3, 12, shadow, 0.5)
        hline(img, mask, depth, 10, 5, 10, light, 0.4)
        for yy in (12, 13):
            for xx in (4, 11):
                paint(img, mask, depth, xx, yy, shadow, 0.5)
    elif shape == "lamp":
        hline(img, mask, depth, 8, 5, 10, hi, 0.55)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.5)
    elif shape == "vat":
        hline(img, mask, depth, 4, 3, 12, hi, 0.55)
        hline(img, mask, depth, 9, 5, 10, light, 0.45)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.5)
    elif shape == "flower_pot":
        hline(img, mask, depth, 3, 4, 11, hi, 0.55)
        hline(img, mask, depth, 6, 4, 11, shadow, 0.45)
        hline(img, mask, depth, 13, 6, 9, shadow, 0.5)
    elif shape == "spoon":
        hline(img, mask, depth, 7, 3, 5, hi, 0.55)
        hline(img, mask, depth, 9, 9, 13, light, 0.45)
    elif shape == "brush_pot":
        hline(img, mask, depth, 2, 4, 11, hi, 0.55)
        hline(img, mask, depth, 4, 4, 11, shadow, 0.45)
        hline(img, mask, depth, 12, 5, 10, shadow, 0.45)
    elif shape == "water_dropper":
        hline(img, mask, depth, 5, 7, 9, shadow, 0.45)
        hline(img, mask, depth, 8, 5, 9, hi, 0.4)
    elif shape == "garden_stool":
        hline(img, mask, depth, 4, 4, 11, hi, 0.55)
        hline(img, mask, depth, 10, 5, 10, light, 0.4)
        hline(img, mask, depth, 13, 5, 10, shadow, 0.5)
    elif shape == "chopstick_rest":
        for xx in (3, 12):
            paint(img, mask, depth, xx, 8, hi, 0.55)
        hline(img, mask, depth, 12, 4, 11, shadow, 0.5)
    elif shape == "inkstone":
        # 墨池：深墨蓝椭圆 + 墨光
        ink = (38, 54, 70, 255)
        ink_hi = (118, 150, 176, 255)
        for y in range(7, 12):
            for x in range(4, 12):
                if ((x - 7.5) / 3.6) ** 2 + ((y - 9) / 2.2) ** 2 <= 1.0 and mask[y][x] and depth[y][x] >= 1:
                    img.putpixel((x, y), mix(img.getpixel((x, y)), ink, 0.82))
        for (x, y) in ((5, 8), (6, 8), (9, 10)):
            if mask[y][x]:
                img.putpixel((x, y), mix(img.getpixel((x, y)), ink_hi, 0.55))
        hline(img, mask, depth, 5, 4, 11, hi, 0.45)


def colorize(rows, palette, fixed=True):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    if fixed:
        flame = {"f": (255, 236, 130, 255), "F": (250, 170, 52, 255), "R": (150, 66, 24, 255)}
        ink = {"k": (28, 42, 58, 255), "K": (18, 28, 42, 255), "w": (124, 156, 182, 255),
               "x": (78, 102, 122, 255)}
    else:
        flame = {"f": palette["light"], "F": palette["mid"], "R": palette["outline"]}
        ink = {"k": palette["deep"], "K": palette["outline"], "w": palette["light"], "x": palette["shadow"]}
    tone_map = {
        "o": palette["outline"], "d": palette["deep"], "s": palette["shadow"],
        "m": palette["mid"], "b": palette["base"], "l": palette["light"],
        "h": palette["hi"], "g": palette["gloss"],
        **flame, **ink,
    }
    for y in range(16):
        for x in range(16):
            ch = rows[y][x]
            if ch in tone_map:
                img.putpixel((x, y), tone_map[ch])
    return img


def rows_to_mask(rows):
    return [[rows[y][x] != "." for x in range(16)] for y in range(16)]


def broken_rows(shape):
    rows = [list(r) for r in ART[shape]]
    wm = parse_mask(MASKS["white"][shape])
    bm = parse_mask(MASKS["broken"][shape])
    for y in range(16):
        for x in range(16):
            if wm[y][x] and not bm[y][x] and rows[y][x] != ".":
                rows[y][x] = "."
    for (cx, cy) in MASKS["crack"].get(shape, []):
        if rows[cy][cx] not in ".okKw x":
            rows[cy][cx] = "o"
    return ["".join(r) for r in rows]


def render_porcelain(shape, typ="white", broken=False):
    rows = broken_rows(shape) if broken else ART[shape]
    palette = P[typ]
    img = colorize(rows, palette)
    mask = rows_to_mask(rows)
    depth = depth_map(mask)
    if typ != "white":
        apply_motif(img, mask, depth, typ, shape)
    return img


def render_mold(shape):
    rows = ART[shape]
    palette = MOLD
    img = colorize(rows, palette, fixed=False)
    mask = rows_to_mask(rows)
    depth = depth_map(mask)
    # 内凹的压坯槽：内部压暗、保留外圈木框高光
    for y in range(16):
        for x in range(16):
            ch = rows[y][x]
            if ch in "blhg" and depth[y][x] >= 2:
                img.putpixel((x, y), mix(img.getpixel((x, y)), MOLD["deep"], 0.62))
    for y in range(16):
        for x in range(16):
            if rows[y][x] in "lhg" and depth[y][x] >= 2 and (x * 3 + y * 5) % 7 == 0:
                img.putpixel((x, y), mix(img.getpixel((x, y)), MOLD["deep"], 0.4))
    return img


def render_wet(shape):
    rows = ART[shape]
    img = colorize(rows, WET, fixed=False)
    for y in range(16):
        for x in range(16):
            ch = rows[y][x]
            if ch in "bmlhg":
                if (x * 2 + y * 3) % 11 == 0:
                    img.putpixel((x, y), mix(img.getpixel((x, y)), WET["hi"], 0.55))
                elif (x + y * 2) % 13 == 0:
                    img.putpixel((x, y), mix(img.getpixel((x, y)), WET["deep"], 0.42))
    return img


def save_item(img, name):
    p = TEX / "item" / f"{name}.png"
    p.parent.mkdir(parents=True, exist_ok=True)
    img.save(p)


def generate_items():
    # white porcelain
    for shape, item in SHAPE_WHITE.items():
        save_item(render_porcelain(shape, "white"), item)
    # colored porcelain + broken colored
    for shape in SHAPES:
        for typ in TYPES:
            save_item(render_porcelain(shape, typ), f"{typ}_{shape}")
            save_item(render_porcelain(shape, typ, broken=True), f"broken_{typ}_{shape}")
    # broken white (non starter shapes)
    for shape in SHAPES:
        if shape not in ("plate", "bowl", "cup", "vase"):
            save_item(render_porcelain(shape, "white", broken=True), f"broken_porcelain_{shape}")
    # defective plate = cracked white plate
    save_item(render_porcelain("plate", "white", broken=True), "defective_plate")
    # molds / wet blanks
    for shape in SHAPES:
        save_item(render_mold(shape), f"{shape}_mold")
        save_item(render_wet(shape), f"wet_{shape}_blank")
    print("items: basic porcelain/molds/blanks done")

    generate_glazes_shards()
    generate_clay_balls()
    generate_misc_items()
    print("items: all done")


# ---------------- glazes, shards, clay balls, misc ----------------

def generate_glazes_shards():
    # tiny white dish carrying a glossy mound of colored glaze powder
    dish_mask = [[False] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx = (x - 7.5) / 6.8
            dy = (y - 11.0) / 3.3
            if dx * dx + dy * dy <= 1.0:
                dish_mask[y][x] = True
    mound_mask = [[False] * 16 for _ in range(16)]
    for y in range(4, 11):
        for x in range(3, 13):
            dx = (x - 7.5) / 4.6
            dy = (y - 8.4) / 3.4
            if dx * dx + dy * dy <= 1.0 and y <= 10 - (abs(x - 7.5) > 4.2):
                mound_mask[y][x] = True
    dish_depth = depth_map(dish_mask)
    mound_depth = depth_map(mound_mask)
    for typ in TYPES:
        palette = P[typ]
        dish, _ = render_base(dish_mask, P["white"])
        # dish inner shadow
        for y in range(16):
            for x in range(16):
                if dish_mask[y][x] and dish_depth[y][x] >= 1 and y >= 10:
                    dish.putpixel((x, y), mix(dish.getpixel((x, y)), P["white"]["shadow"], 0.5))
        gloss(dish, dish_mask, dish_depth, P["white"], 2)
        mound, _ = render_base(mound_mask, palette, bias=0.12)
        # glaze powder sparkle & darker pooled rim
        for y in range(16):
            for x in range(16):
                if mound_mask[y][x]:
                    if (x * 3 + y * 5) % 11 == 0 and mound_depth[y][x] >= 1:
                        mound.putpixel((x, y), mix(mound.getpixel((x, y)), palette["hi"], 0.65))
                    elif (x + y * 2) % 13 == 0 and mound_depth[y][x] >= 1:
                        mound.putpixel((x, y), mix(mound.getpixel((x, y)), palette["deep"], 0.45))
        gloss(mound, mound_mask, mound_depth, palette, 2)
        out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        out.alpha_composite(dish)
        out.alpha_composite(mound)
        save_item(out, f"{typ}_glaze")

        # shard: curved porcelain fragment, glaze front + white fractured edge
        shard_mask = [[False] * 16 for _ in range(16)]
        pts = [(3, 11), (4, 8), (6, 5), (9, 3), (13, 2), (12, 5), (12, 8), (10, 11), (7, 13), (4, 13)]
        mimg = Image.new("L", (16, 16), 0)
        ImageDraw.Draw(mimg).polygon(pts, fill=255)
        for y in range(16):
            for x in range(16):
                shard_mask[y][x] = mimg.getpixel((x, y)) > 0
        sdepth = depth_map(shard_mask)
        shard, _ = render_base(shard_mask, palette, bias=0.15)
        if typ in ("blue_white", "underglaze_red", "famille"):
            ov, st = art_motif("plate", shard_mask, sdepth, typ)
            apply_overlay(shard, shard_mask, sdepth, ov, st)
        else:
            for y in range(16):
                for x in range(16):
                    if shard_mask[y][x] and sdepth[y][x] >= 1:
                        c = tile_motif(typ, x, y, sdepth[y][x], shard.getpixel((x, y)))
                        if c:
                            shard.putpixel((x, y), mix(shard.getpixel((x, y)), c, TILE_STRENGTH.get(typ, 0.6)))
        # white broken edge along lower-left
        for i, (dx, dy) in enumerate([(1, 1), (2, 1), (3, 0), (4, -1), (5, -2)]):
            xx, yy = 4 + dx, 12 - dy
            if 0 <= xx < 16 and 0 <= yy < 16 and shard_mask[yy][xx]:
                shard.putpixel((xx, yy), P["white"]["hi"] if i % 2 == 0 else P["white"]["mid"])
        gloss(shard, shard_mask, sdepth, palette, 1)
        save_item(shard, f"{typ}_shard")


def generate_clay_balls():
    # lumpy clay ball silhouette, same for all five clays with unique palettes & flecks
    mimg = Image.new("L", (16, 16), 0)
    d = ImageDraw.Draw(mimg)
    d.ellipse([2, 3, 13, 13], fill=255)
    d.ellipse([3, 5, 7, 9], fill=255)
    d.ellipse([7, 8, 13, 13], fill=255)
    d.ellipse([4, 10, 10, 14], fill=255)
    for x, y in [(1, 8), (2, 7), (14, 7), (13, 10), (5, 2), (9, 2), (11, 4)]:
        if 0 <= x < 16 and 0 <= y < 16:
            mimg.putpixel((x, y), 255)
    mask = [[mimg.getpixel((x, y)) > 0 for x in range(16)] for y in range(16)]
    depth = depth_map(mask)
    names = {"kaolin": "kaolin_clay_ball", "red": "red_clay_ball", "zijin": "zijin_clay_ball",
             "qinghui": "qinghui_clay_ball", "huangsha": "huangsha_clay_ball"}
    for key, item in names.items():
        palette = CLAY_PALETTES[key]
        img, _ = render_base(mask, palette, bias=0.12)
        for y in range(16):
            for x in range(16):
                if mask[y][x] and depth[y][x] >= 1:
                    h = (x * 7 + y * 13 + len(key) * 3) % 17
                    if h in (0, 5):
                        img.putpixel((x, y), mix(img.getpixel((x, y)), palette["hi"], 0.55))
                    elif h in (2, 9):
                        img.putpixel((x, y), mix(img.getpixel((x, y)), palette["deep"], 0.45))
        gloss(img, mask, depth, palette, 2)
        save_item(img, item)


def generate_misc_items():
    # cake slice: sponge + cream + strawberry
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    OUT = (66, 38, 26, 255)
    # cake body trapezoid layers
    d.polygon([(3, 13), (12, 13), (13, 8), (2, 8)], fill=(224, 158, 88, 255), outline=OUT)
    d.rectangle([2, 10, 13, 11], fill=(252, 236, 205, 255))
    d.line([(2, 12), (13, 12)], fill=(168, 98, 52, 255))
    d.line([(3, 9), (13, 9)], fill=(190, 122, 64, 255))
    d.rectangle([2, 7, 13, 9], fill=(255, 248, 238, 255))
    # cream drips
    for x, y in [(3, 10), (6, 10), (9, 10), (12, 9)]:
        d.point((x, y), fill=(255, 246, 232, 255))
    # strawberry on top
    d.ellipse([6, 4, 10, 8], fill=(214, 56, 62, 255), outline=(120, 28, 34, 255))
    d.point((7, 5), fill=(255, 170, 165, 255))
    d.point((8, 3), fill=(90, 156, 82, 255))
    d.line([(7, 4), (6, 3)], fill=(90, 156, 82, 255))
    d.line([(9, 4), (10, 3)], fill=(90, 156, 82, 255))
    # plate rim under cake
    d.arc([1, 12, 14, 15], 0, 180, fill=(70, 92, 110, 255))
    d.line([(2, 14), (13, 14)], fill=(230, 240, 247, 255))
    save_item(img, "cake_slice")

    # cake knife
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # handle bottom-left
    d.line([(2, 13), (5, 10)], fill=(92, 54, 30, 255), width=2)
    d.line([(2, 13), (4, 11)], fill=(174, 114, 66, 255), width=1)
    # blade diagonal with serrated edge
    d.polygon([(5, 9), (14, 1), (15, 2), (6, 11), (4, 11)], fill=(214, 226, 234, 255), outline=(62, 78, 92, 255))
    d.line([(7, 8), (13, 2)], fill=(255, 255, 255, 255))
    d.line([(6, 10), (13, 3)], fill=(156, 178, 194, 255))
    for x, y in [(7, 10), (9, 8), (11, 6), (13, 4)]:
        d.point((x, y), fill=(88, 108, 124, 255))
    save_item(img, "cake_knife")

    # plate food fallback: white plate with steak & greens
    plate = render_porcelain("plate", "white")
    img = plate.copy()
    # food mound center
    ov = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.ellipse([4, 6, 11, 10], fill=(144, 78, 44, 255), outline=(84, 44, 26, 255))
    od.ellipse([5, 6, 10, 8], fill=(190, 110, 62, 255))
    od.point((6, 6), fill=(242, 190, 130, 255))
    od.ellipse([3, 8, 6, 10], fill=(88, 150, 82, 255), outline=(46, 92, 52, 255))
    od.ellipse([9, 8, 12, 10], fill=(104, 168, 86, 255), outline=(46, 92, 52, 255))
    od.point((4, 9), fill=(190, 228, 150, 255))
    od.point((11, 9), fill=(190, 228, 150, 255))
    # only place on plate area
    pm = parse_mask(MASKS["white"]["plate"])
    for y in range(16):
        for x in range(16):
            if pm[y][x] and ov.getpixel((x, y))[3] > 0:
                img.putpixel((x, y), ov.getpixel((x, y)))
    save_item(img, "porcelain_plate_food")
    # plate with cake slice
    img = plate.copy()
    cake = Image.open(TEX / "item" / "cake_slice.png").convert("RGBA")
    # crop cake into plate center (shift up 3 px)
    for y in range(3, 12):
        for x in range(3, 13):
            p = cake.getpixel((x, y - 3))
            if p[3] > 0 and pm[y][x]:
                img.putpixel((x, y), p)
    save_item(img, "plate_cake_slice")

    # bowl with food fallback
    bowl = render_porcelain("bowl", "white")
    bm = parse_mask(MASKS["white"]["bowl"])
    food = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    fd = ImageDraw.Draw(food)
    # rice/stew mound peeking above rim
    fd.ellipse([3, 4, 12, 9], fill=(236, 224, 194, 255), outline=(120, 96, 66, 255))
    fd.ellipse([4, 5, 11, 8], fill=(246, 234, 204, 255))
    for x, y, c in [(5, 6, (92, 148, 82)), (8, 5, (198, 86, 58)), (10, 7, (92, 148, 82)), (7, 7, (236, 190, 92))]:
        fd.point((x, y), fill=c + (255,))
    img = bowl.copy()
    # food overwrites white top part; keep bowl rim at front
    for y in range(4, 9):
        for x in range(3, 13):
            p = food.getpixel((x, y))
            if p[3] > 0:
                img.putpixel((x, y), p)
    # redraw front rim highlight over food bottom edge
    for x in range(4, 12):
        if bm[9][x]:
            img.putpixel((x, 9), mix(img.getpixel((x, 9)), P["white"]["light"], 0.55))
    save_item(img, "porcelain_bowl_food")

    # cup water / milk
    cup = render_porcelain("cup", "white")
    save_item(with_cup_liquid(cup, "water"), "porcelain_cup_water")
    save_item(with_cup_liquid(cup, "milk"), "porcelain_cup_milk")

    # teapot water: white teapot with water droplet emblem on body
    teapot = render_porcelain("teapot", "white")
    tm = parse_mask(MASKS["white"]["teapot"])
    for y in range(8, 13):
        for x in range(6, 11):
            dx = abs(x - 8)
            top = 8 + max(0, dx - 1) // 1
            if y >= 11 - dx and y <= 12 and tm[y][x]:
                c = (82, 156, 218, 255) if y <= 10 else (50, 112, 178, 255)
                teapot.putpixel((x, y), c)
    for x, y in [(8, 9), (7, 11)]:
        if tm[y][x]:
            teapot.putpixel((x, y), (190, 228, 255, 255))
    save_item(teapot, "porcelain_teapot_water")

    # porcelain codex book icon
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    OUT = (32, 46, 68, 255); DEEP = (36, 66, 102, 255); BASE = (58, 102, 148, 255)
    LIGHT = (92, 140, 188, 255)
    GOLD = (236, 192, 96, 255); GOLD_H = (255, 238, 176, 255); GOLD_D = (148, 102, 42, 255)
    PAGE = (244, 234, 208, 255); PAGE_D = (198, 178, 142, 255); PAGE_O = (112, 88, 62, 255)
    for y in range(2, 15):
        d.line([(11, y), (13, y)], fill=PAGE_O)
    for y in range(3, 14):
        d.point((12, y), fill=PAGE if y % 2 else PAGE_D)
    d.rounded_rectangle([2, 1, 11, 14], radius=1, fill=BASE, outline=OUT)
    d.rectangle([3, 2, 4, 13], fill=DEEP)
    d.line([(3, 2), (3, 13)], fill=LIGHT)
    d.line([(10, 2), (10, 13)], fill=DEEP)
    d.line([(2, 13), (9, 13)], fill=DEEP)
    for (x, y) in [(5, 2), (9, 2), (5, 12), (9, 12)]:
        d.point((x, y), fill=GOLD)
    d.point((9, 2), fill=GOLD_H); d.point((5, 2), fill=GOLD_H)
    d.rectangle([10, 7, 12, 9], fill=GOLD, outline=GOLD_D)
    d.point((11, 7), fill=GOLD_H)
    d.rectangle([5, 3, 9, 4], fill=PAGE, outline=GOLD_D)
    d.point((6, 3), fill=(180, 60, 60, 255)); d.point((7, 3), fill=GOLD_D); d.point((8, 3), fill=GOLD_D)
    V_O = (60, 84, 108, 255); V_B = (232, 242, 250, 255); V_L = (255, 255, 255, 255)
    V_S = (170, 194, 214, 255); V_BLUE = (56, 90, 170, 255)
    for (x, y, c) in [(7, 6, V_O), (8, 6, V_O), (6, 7, V_O), (7, 7, V_L), (8, 7, V_O),
                      (5, 8, V_O), (6, 8, V_L), (7, 8, V_BLUE), (8, 8, V_B), (9, 8, V_O),
                      (5, 9, V_O), (6, 9, V_B), (7, 9, V_BLUE), (8, 9, V_B), (9, 9, V_O),
                      (6, 10, V_O), (7, 10, V_BLUE), (8, 10, V_O), (6, 11, V_O), (7, 11, V_S), (8, 11, V_O)]:
        d.point((x, y), fill=c)
    save_item(img, "porcelain_codex")


def with_cup_liquid(cup_img, kind):
    img = cup_img.copy()
    rows = ART["cup"]
    m = rows_to_mask(rows)
    if kind == "water":
        rim = (108, 182, 236, 255)
        deep = (48, 114, 188, 255)
        glint = (212, 240, 255, 255)
    else:
        rim = (252, 249, 238, 255)
        deep = (214, 214, 200, 255)
        glint = (255, 255, 255, 255)
    for y in range(16):
        for x in range(16):
            if not m[y][x] or rows[y][x] == "o":
                continue
            dx = (x - 7.5) / 3.9
            dy = (y - 5.3) / 1.7
            if dx * dx + dy * dy <= 1.0:
                img.putpixel((x, y), rim if dy >= 0 else deep)
    for x, y in [(6, 4), (7, 4), (9, 6)]:
        if m[y][x] and rows[y][x] != "o":
            img.putpixel((x, y), glint)
    return img


def generate_blocks_items_duplicate():
    pass


# ======================= BLOCK TEXTURES =======================

BLOCK = TEX / "block"
BLOCK.mkdir(parents=True, exist_ok=True)


def new_img():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save_block(img, name):
    img.save(BLOCK / f"{name}.png")


def hash2(x, y, seed=0):
    n = x * 374761393 + y * 668265263 + seed * 144665
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def mix2(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a[i] * (1 - t) + b[i] * t)) for i in range(3)) + (255,)


def wood_color(pal, x, y, seed=0, grain=True):
    base = pal["base"]
    n = hash2(x // 2, y, seed)
    c = mix2(pal["mid"], pal["base"], n)
    if grain and (y % 4 == 0):
        c = mix2(c, pal["deep"], 0.35)
    return c


WOOD = dict(outline=(48, 30, 18, 255), deep=(74, 46, 26, 255), shadow=(104, 66, 38, 255),
            mid=(134, 88, 50, 255), base=(166, 114, 68, 255), light=(198, 144, 92, 255),
            hi=(228, 184, 130, 255), gloss=(214, 166, 112, 255))
IRON = dict(outline=(36, 42, 50, 255), deep=(64, 74, 84, 255), shadow=(92, 104, 116, 255),
            mid=(126, 140, 152, 255), base=(164, 178, 188, 255), light=(204, 216, 222, 255),
            hi=(246, 250, 252, 255), gloss=(224, 232, 236, 255))
BRASS = dict(outline=(88, 56, 14, 255), deep=(142, 96, 24, 255), shadow=(194, 140, 42, 255),
             mid=(230, 182, 70, 255), base=(250, 212, 108, 255), light=(255, 236, 162, 255),
             hi=(255, 250, 220, 255), gloss=(252, 238, 190, 255))


def generate_clay_blocks():
    names = {"kaolin": "kaolin_clay", "red": "red_clay", "zijin": "zijin_clay",
             "qinghui": "qinghui_clay", "huangsha": "huangsha_clay"}
    for key, name in names.items():
        pal = CLAY_PALETTES[key]
        img = new_img()
        for y in range(16):
            for x in range(16):
                n = hash2(x, y, 11)
                m = hash2(x // 2, y // 2, 23)
                c = mix2(pal["mid"], pal["base"], n * 0.7 + m * 0.3)
                if hash2(x, y, 37) > 0.86:
                    c = mix2(c, pal["light"], 0.75)
                elif hash2(x, y, 53) > 0.88:
                    c = mix2(c, pal["deep"], 0.55)
                # bevel lighting
                if x == 0 or y == 0:
                    c = mix2(c, pal["light"], 0.45)
                if x == 15 or y == 15:
                    c = mix2(c, pal["deep"], 0.5)
                if x == 15 and y == 15:
                    c = mix2(c, pal["outline"], 0.4)
                img.putpixel((x, y), c)
        save_block(img, name)


def brick_pattern(pal, brick_h=4, brick_w=8):
    img = new_img()
    for y in range(16):
        row = y // brick_h
        off = (brick_w // 2) if row % 2 else 0
        for x in range(16):
            xx = (x + off) % 16
            bx = xx // brick_w
            in_x = xx % brick_w
            in_y = y % brick_h
            seed = row * 17 + bx * 5
            base = mix2(pal["mid"], pal["base"], hash2(bx, row, 31 + seed % 7))
            if in_x == 0 or in_y == 0:
                c = pal["outline"]
            elif in_y == 1:
                c = mix2(base, pal["light"], 0.55)
            elif in_y == brick_h - 1:
                c = mix2(base, pal["deep"], 0.5)
            elif in_x == brick_w - 1:
                c = mix2(base, pal["deep"], 0.35)
            else:
                c = base
                if hash2(x, y, 71) > 0.83:
                    c = mix2(c, pal["deep"], 0.35)
                elif hash2(x, y, 83) > 0.88:
                    c = mix2(c, pal["light"], 0.4)
            img.putpixel((x, y), c)
    return img


def generate_kiln_bricks():
    kiln = dict(outline=(48, 28, 22, 255), deep=(84, 48, 34, 255), shadow=(116, 68, 46, 255),
                mid=(148, 88, 58, 255), base=(178, 112, 76, 255), light=(208, 144, 102, 255),
                hi=(236, 186, 140, 255), gloss=(222, 166, 120, 255))
    save_block(brick_pattern(kiln), "kiln_brick")
    ancient = dict(outline=(38, 44, 50, 255), deep=(68, 78, 86, 255), shadow=(92, 104, 112, 255),
                   mid=(122, 134, 140, 255), base=(152, 164, 168, 255), light=(188, 198, 198, 255),
                   hi=(224, 232, 228, 255), gloss=(206, 216, 212, 255))
    img = brick_pattern(ancient)
    # 青苔斑
    for y in range(16):
        for x in range(16):
            h = hash2(x // 2, y // 2, 97)
            if h > 0.80 and (x * 3 + y) % 5 != 0:
                c = img.getpixel((x, y))
                if c != ancient["outline"]:
                    moss = (82, 140, 96, 255) if hash2(x, y, 5) > 0.5 else (118, 174, 108, 255)
                    img.putpixel((x, y), mix2(c, moss, 0.6))
    save_block(img, "ancient_kiln_brick")


def kiln_core_image(lit=False, ancient=False):
    img = new_img()
    if ancient:
        frame = dict(outline=(34, 40, 46, 255), deep=(62, 72, 80, 255), shadow=(88, 100, 108, 255),
                     mid=(118, 130, 138, 255), base=(150, 162, 166, 255), light=(190, 200, 200, 255),
                     hi=(226, 234, 230, 255))
    else:
        frame = dict(outline=(48, 28, 22, 255), deep=(84, 48, 34, 255), shadow=(116, 68, 46, 255),
                     mid=(148, 88, 58, 255), base=(178, 112, 76, 255), light=(208, 144, 102, 255),
                     hi=(236, 186, 140, 255))
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge < 2:
                # outer stone/brick frame
                if x in (0, 15) or y in (0, 15):
                    c = frame["outline"]
                elif edge == 1:
                    c = frame["hi"] if (x <= 1 or y <= 1) else frame["deep"]
                else:
                    c = frame["mid"]
                img.putpixel((x, y), c)
            else:
                # inner opening
                dx, dy = x - 7.5, y - 7.5
                r = (dx * dx + dy * dy) ** 0.5
                if edge == 2:
                    c = frame["deep"]
                elif r > 5.2:
                    c = frame["outline"] if not ancient else (22, 32, 40, 255)
                else:
                    if ancient:
                        if lit:
                            if r < 1.8:
                                c = (255, 244, 206, 255)
                            elif r < 3.0:
                                c = (130, 232, 236, 255)
                            elif r < 4.2:
                                c = (58, 176, 190, 255)
                            else:
                                c = (30, 104, 122, 255)
                        else:
                            if r < 1.4:
                                c = (186, 246, 248, 255)
                            elif r < 2.4:
                                c = (92, 196, 210, 255)
                            elif r < 3.6:
                                c = (48, 138, 156, 255)
                            else:
                                c = (24, 76, 92, 255)
                    else:
                        if lit:
                            if r < 1.5:
                                c = (255, 248, 188, 255)
                            elif r < 2.8:
                                c = (255, 196, 68, 255)
                            elif r < 4.0:
                                c = (236, 112, 36, 255)
                            else:
                                c = (142, 52, 26, 255)
                        else:
                            if r < 1.5:
                                c = (98, 56, 58, 255)
                            elif r < 2.8:
                                c = (72, 42, 46, 255)
                            elif r < 4.0:
                                c = (52, 34, 38, 255)
                            else:
                                c = (38, 28, 30, 255)
                # small ember / rune sparks
                if r <= 4.6 and hash2(x, y, 131) > 0.86:
                    c = (255, 238, 170, 255) if lit else mix2(c, (120, 100, 100, 255), 0.3)
                img.putpixel((x, y), c)
    # flame tongues for lit kiln
    if lit and not ancient:
        for (x, y, c) in [(6, 10, (255, 214, 92)), (9, 10, (255, 214, 92)), (7, 8, (255, 236, 140)),
                          (8, 9, (255, 236, 140)), (5, 12, (248, 150, 48)), (10, 12, (248, 150, 48)),
                          (8, 12, (255, 214, 92)), (7, 13, (232, 108, 38))]:
            img.putpixel((x, y), c + (255,))
    if lit and ancient:
        for (x, y, c) in [(7, 7, (255, 255, 255)), (8, 8, (255, 250, 214)), (6, 9, (206, 250, 255)),
                          (9, 6, (206, 250, 255))]:
            img.putpixel((x, y), c + (255,))
    return img


def generate_kiln_cores():
    save_block(kiln_core_image(False, False), "kiln_core")
    save_block(kiln_core_image(True, False), "kiln_core_lit")
    save_block(kiln_core_image(False, True), "ancient_kiln_core")
    save_block(kiln_core_image(True, True), "ancient_kiln_core_lit")


# ---------- bellows ----------

def wood_panel(seed=0, horizontal=False, border=True):
    img = new_img()
    for y in range(16):
        for x in range(16):
            c = wood_color(WOOD, x, y, seed)
            if horizontal:
                if y % 4 == 0:
                    c = WOOD["deep"]
                if (x + y * 3) % 19 == 0:
                    c = mix2(c, WOOD["light"], 0.4)
            else:
                if x % 4 == 0:
                    c = WOOD["deep"]
                if (x * 3 + y) % 23 == 0:
                    c = mix2(c, WOOD["light"], 0.35)
            if border:
                if x in (0, 15) or y in (0, 15):
                    c = WOOD["outline"]
                elif x == 1 or y == 1:
                    c = mix2(c, WOOD["light"], 0.55)
                elif x == 14 or y == 14:
                    c = mix2(c, WOOD["deep"], 0.5)
            img.putpixel((x, y), c)
    return img


def generate_bellows():
    # generic wooden casing
    save_block(wood_panel(1, horizontal=True), "bellows")
    # side: planks + iron straps top/bottom
    img = new_img()
    for y in range(16):
        for x in range(16):
            c = wood_color(WOOD, x, y, 5)
            if x % 5 == 2:
                c = mix2(c, WOOD["deep"], 0.4)
            if y in (2, 13):
                c = IRON["mid"] if x % 3 else IRON["light"]
            elif y in (1, 12, 14):
                c = IRON["deep"]
            elif y in (3, 15):
                c = IRON["outline"]
            if x in (0, 15):
                c = WOOD["outline"]
            img.putpixel((x, y), c)
    for x in (3, 7, 11):
        img.putpixel((x, 2), IRON["hi"])
        img.putpixel((x, 13), IRON["hi"])
    save_block(img, "bellows_side")
    # front: framed panel with arched wooden bellows board & rivets
    img = wood_panel(9, horizontal=False)
    for y in range(16):
        for x in range(16):
            if 3 <= x <= 12 and 3 <= y <= 12:
                c = wood_color(WOOD, x, y, 17)
                if x in (3, 12) or y in (3, 12):
                    c = WOOD["outline"]
                elif y == 4 or x == 4:
                    c = mix2(c, WOOD["light"], 0.45)
                elif y >= 11 or x >= 11:
                    c = mix2(c, WOOD["deep"], 0.35)
                img.putpixel((x, y), c)
    for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        img.putpixel((x, y), IRON["light"])
        img.putpixel((x - 1 if x > 8 else x + 1, y), IRON["deep"])
    save_block(img, "bellows_front")
    # top: planks + iron handle U shape
    img = wood_panel(21, horizontal=True)
    for y in range(4, 12):
        for x in range(3, 13):
            if x in (3, 12) or y in (4, 11):
                img.putpixel((x, y), IRON["outline"])
            elif x in (4, 11) or y in (5, 10):
                img.putpixel((x, y), IRON["light"] if x < 8 else IRON["mid"])
    for x in range(4, 12):
        img.putpixel((x, 6), IRON["hi"] if x < 9 else IRON["base"])
        img.putpixel((x, 9), IRON["shadow"])
    save_block(img, "bellows_top")
    # nozzle: brass ring + dark throat with highlight
    img = new_img()
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r > 7.4:
                img.putpixel((x, y), (0, 0, 0, 0))
            elif r > 6.4:
                img.putpixel((x, y), BRASS["outline"])
            elif r > 5.0:
                a = math.atan2(y - 7.5, x - 7.5)
                c = BRASS["light"] if (-2.4 < a < -0.4) else (BRASS["mid"] if a > -0.4 and a < 1.3 else BRASS["deep"])
                img.putpixel((x, y), c)
            elif r > 3.0:
                img.putpixel((x, y), BRASS["shadow"])
            else:
                c = (42, 28, 14, 255) if r < 1.2 else (70, 48, 24, 255)
                if x < 7 and y < 8:
                    c = (110, 82, 44, 255)
                img.putpixel((x, y), c)
    for (x, y) in [(7, 6), (8, 6), (8, 7)]:
        img.putpixel((x, y), (196, 164, 104, 255))
    save_block(img, "bellows_nozzle")


# ---------- cake block ----------

def generate_cake_block():
    # top: cream glaze with piped border and strawberry slices
    top = new_img()
    cream_b = (244, 232, 208, 255)
    cream_l = (255, 250, 236, 255)
    cream_s = (212, 192, 162, 255)
    cream_d = (168, 142, 110, 255)
    for y in range(16):
        for x in range(16):
            c = cream_b
            if y <= 1 or x <= 1:
                c = cream_l
            elif y >= 14 or x >= 14:
                c = cream_s
            if (x + y) % 7 == 0:
                c = mix2(c, cream_l, 0.4)
            top.putpixel((x, y), c)
    # piped border ring
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if 5.4 < d < 6.4:
                top.putpixel((x, y), (255, 255, 250, 255) if (x + y) % 2 else (226, 212, 188, 255))
    # strawberry slices around center & center rosette
    berries = [(4, 4), (11, 4), (4, 11), (11, 11), (8, 3), (8, 12), (3, 8), (12, 8)]
    for bx, by in berries:
        for dx, dy, col in [(0, 0, (220, 58, 66)), (1, 0, (244, 104, 100)), (0, 1, (180, 38, 48)),
                            (1, 1, (255, 170, 160)), (2, 0, (160, 30, 42)), (0, 2, (160, 30, 42))]:
            x, y = bx + dx - 1, by + dy - 1
            if 0 <= x < 16 and 0 <= y < 16 and 2 <= x <= 13 and 2 <= y <= 13:
                top.putpixel((x, y), col + (255,))
        if 0 <= bx < 16 and 0 <= by < 16:
            top.putpixel((bx, by), (104, 168, 92, 255))
    # center cream swirl & cherry
    for (dx, dy) in [(-1, 0), (0, -1), (1, 0), (0, 1)]:
        top.putpixel((8 + dx, 8 + dy), (255, 248, 232, 255))
    top.putpixel((7, 7), (255, 255, 252, 255))
    top.putpixel((8, 7), (255, 255, 252, 255))
    top.putpixel((8, 8), (216, 56, 68, 255))
    top.putpixel((7, 8), (244, 126, 122, 255))
    top.putpixel((8, 9), (150, 28, 42, 255))
    save_block(top, "cake_top")

    # side: frosting drip over sponge layers
    side = new_img()
    sponge_d = (120, 72, 40, 255)
    sponge = (170, 108, 62, 255)
    sponge_l = (208, 148, 92, 255)
    cream = (255, 248, 234, 255)
    cream_s = (226, 210, 184, 255)
    for y in range(16):
        for x in range(16):
            if y <= 3:
                c = cream if y < 3 else cream_s
                # frosting drips
                drip = (int(hash2(x, 0, 7) * 4) + 3) if x % 3 != 1 else 2
                if y == drip or (y == drip - 1 and x % 3 != 1):
                    c = cream
                elif y > drip:
                    c = sponge_d if y == 4 else sponge
            else:
                if y in (5, 6):
                    c = mix2(sponge, sponge_l, (x + y) % 3 / 3)
                    if y == 5 and (x * 2 + y) % 7 == 0:
                        c = sponge_l
                elif y in (7, 8):
                    c = (250, 236, 212, 255) if y == 7 else (222, 200, 166, 255)
                elif y in (9, 10):
                    c = mix2(sponge, sponge_d, (x + 2 * y) % 4 / 5)
                elif y in (11, 12):
                    c = (242, 226, 198, 255) if y == 11 else (214, 190, 154, 255)
                else:
                    c = mix2(sponge, sponge_d, 0.35 + (x + y) % 3 * 0.08)
                if x in (0, 15):
                    c = sponge_d if x == 15 else sponge_l
            side.putpixel((x, y), c)
    # crumbs
    for (x, y) in [(2, 6), (6, 10), (11, 9), (13, 12), (4, 13), (9, 5)]:
        side.putpixel((x, y), sponge_d)
    save_block(side, "cake_side")


# ---------- research table ----------

def generate_research_table():
    # side: wood planks with drawer + brass pull
    side = new_img()
    for y in range(16):
        for x in range(16):
            c = wood_color(WOOD, x, y, 33, grain=False)
            if y % 4 == 0:
                c = WOOD["deep"]
            elif y % 4 == 1:
                c = mix2(c, WOOD["light"], 0.25)
            if x in (0, 15):
                c = WOOD["outline"]
            if 4 <= y <= 11 and 3 <= x <= 12:
                # drawer face
                if y in (4, 11) or x in (3, 12):
                    c = WOOD["outline"]
                elif y == 5 or x == 4:
                    c = mix2(c, WOOD["light"], 0.4)
                else:
                    c = wood_color(WOOD, x, y, 41, grain=False)
            if y == 7 and 6 <= x <= 9:
                c = BRASS["light"] if y == 7 else BRASS["mid"]
            if y == 8 and x in (6, 9):
                c = BRASS["deep"]
            side.putpixel((x, y), c)
    for x in range(6, 10):
        side.putpixel((x, 7), BRASS["light"] if x < 9 else BRASS["base"])
        side.putpixel((x, 8), BRASS["deep"])
    save_block(side, "research_table_side")

    # bottom: cross planks
    bot = wood_panel(47, horizontal=False, border=False)
    for y in range(16):
        for x in range(16):
            c = bot.getpixel((x, y))
            if x in (0, 15) or y in (0, 15):
                c = WOOD["outline"]
            elif 5 <= x <= 10 and 3 <= y <= 12:
                c = WOOD["shadow"] if x in (5, 10) else mix2(WOOD["mid"], WOOD["base"], hash2(x, y, 3))
                if x in (5, 10) or y in (3, 12):
                    c = WOOD["outline"]
            bot.putpixel((x, y), c)
    save_block(bot, "research_table_bottom")

    # top: planks + parchment blueprint with vase sketch + brush & ink dish
    top = new_img()
    for y in range(16):
        for x in range(16):
            c = wood_color(WOOD, x, y, 59, grain=True)
            if x in (0, 15) or y in (0, 15):
                c = WOOD["outline"]
            elif x == 1 or y == 1:
                c = mix2(c, WOOD["light"], 0.4)
            elif x == 14 or y == 14:
                c = mix2(c, WOOD["deep"], 0.4)
            top.putpixel((x, y), c)
    # parchment sheet 3..12 x 2..12 with curled corner
    paper = (242, 230, 204, 255)
    paper_s = (194, 172, 138, 255)
    paper_d = (128, 102, 74, 255)
    for y in range(2, 13):
        for x in range(3, 12):
            c = paper
            if x == 3 or y == 2:
                c = (255, 248, 230, 255)
            elif x == 11 or y == 12:
                c = paper_s
            if (x == 11 and y == 12) or (x == 3 and y == 12) or (x == 11 and y == 2):
                c = paper_d
            top.putpixel((x, y), c)
    # cut corner bottom-right
    for (x, y) in [(11, 12), (10, 12), (11, 11), (10, 11)]:
        top.putpixel((x, y), WOOD["mid"])
    # sketch: blue porcelain vase outline & flower
    ink = (62, 92, 134, 255)
    ink_l = (126, 152, 188, 255)
    for (x, y) in [(7, 4), (8, 4), (6, 5), (9, 5), (6, 6), (9, 6), (5, 7), (10, 7), (5, 8), (10, 8),
                   (5, 9), (10, 9), (6, 10), (9, 10), (7, 11), (8, 11)]:
        top.putpixel((x, y), ink)
    for (x, y) in [(7, 6), (8, 6), (7, 7), (8, 7), (7, 8), (8, 8)]:
        top.putpixel((x, y), ink_l)
    top.putpixel((7, 7), ink)
    top.putpixel((8, 8), ink)
    # red seal stamp
    for (x, y) in [(8, 10), (9, 10), (8, 11), (9, 11)]:
        top.putpixel((x, y), (188, 54, 56, 255))
    # brush at left-bottom diagonal
    for i in range(5):
        xx, yy = 2 + i, 12 - i
        top.putpixel((xx, yy), WOOD["light"] if i < 3 else (52, 38, 30, 255))
    top.putpixel((2, 12), (236, 196, 128, 255))
    # small ink dish top-left
    for (x, y) in [(2, 2), (3, 2), (4, 2), (2, 3), (4, 3), (3, 4)]:
        top.putpixel((x, y), (92, 112, 130, 255))
    top.putpixel((3, 3), (40, 54, 70, 255))
    save_block(top, "research_table_top")


# ---------- porcelain glaze tiles ----------

def make_porcelain_tile(typ):
    pal = P[typ]
    img = new_img()
    for y in range(16):
        for x in range(16):
            # soft glaze gradient: top-left light, bottom-right deeper
            t = ((15 - x) / 15) * 0.30 + ((15 - y) / 15) * 0.55 - 0.05
            if t > 0.62:
                c = pal["light"]
            elif t > 0.42:
                c = pal["base"]
            elif t > 0.24:
                c = pal["mid"]
            elif t > 0.10:
                c = pal["shadow"]
            else:
                c = pal["deep"]
            # diagonal glaze sheen band
            band = (x + y * 2)
            if band in (9, 10):
                c = mix2(c, pal["hi"], 0.35)
            elif band in (11,):
                c = mix2(c, pal["hi"], 0.18)
            elif band in (27, 28):
                c = mix2(c, pal["hi"], 0.22)
            # edge light / shadow to give slab volume
            if x == 0 or y == 0:
                c = mix2(c, pal["light"], 0.40)
            if x == 15 or y == 15:
                c = mix2(c, pal["deep"], 0.40)
            img.putpixel((x, y), c)
    if typ == "white":
        # subtle cool glaze mottling
        for y in range(16):
            for x in range(16):
                if hash2(x, y, 229) > 0.88:
                    img.putpixel((x, y), mix2(img.getpixel((x, y)), pal["shadow"], 0.35))
    elif typ in ("blue_white", "underglaze_red", "famille"):
        cols = {"blue_white": ((32, 60, 142, 255), (56, 90, 174, 255), (126, 156, 216, 255), (46, 78, 162, 255)),
                "underglaze_red": ((142, 30, 38, 255), (178, 42, 48, 255), (222, 126, 118, 255), (158, 52, 54, 255)),
                "famille": ((216, 92, 132, 255), (244, 160, 186, 255), (255, 232, 130, 255), (118, 176, 128, 255))}[typ]
        ov = overlay_map()
        rosette(ov, 7, 7, cols, big=True)
        st = 0.80 if typ != "famille" else 0.86
        for y in range(16):
            for x in range(16):
                c = ov[y][x]
                if c is not None:
                    img.putpixel((x, y), mix2(img.getpixel((x, y)), c, st))
        # corner blossoms
        for (cx, cy) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
            img.putpixel((cx, cy), cols[1])
            img.putpixel((cx - 1 if cx > 7 else cx + 1, cy), cols[2])
    else:
        st = TILE_STRENGTH.get(typ, 0.0) * 0.85
        if st > 0:
            for y in range(16):
                for x in range(16):
                    c = tile_motif(typ, x, y, 2, img.getpixel((x, y)))
                    if c:
                        img.putpixel((x, y), mix2(img.getpixel((x, y)), c, st))
    return img


def generate_porcelain_tiles():
    for typ in ["white"] + TYPES:
        save_block(make_porcelain_tile(typ), f"porcelain_{typ}")


# ---------- plate top / side ----------

def make_plate_top(typ):
    pal = P[typ]
    img = new_img()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            light = (8 - x) * 0.05 + (8 - y) * 0.10
            # base glaze
            c = pal["base"] if light > -0.25 else pal["mid"]
            if light > 0.35:
                c = pal["light"]
            # concentric plate structure
            if r < 2.0:
                c = mix2(pal["light"], pal["hi"], 0.35)   # center well
            elif r < 2.9:
                c = mix2(c, pal["mid"], 0.55)             # inner ring shadow
            elif r < 3.6:
                c = mix2(c, pal["light"], 0.35)           # inner rim
            elif r < 5.8:
                c = mix2(c, pal["base"], 0.45 + light * 0.3)
            elif r < 6.6:
                c = mix2(pal["shadow"], pal["mid"], 0.5)  # rim line
            elif r < 7.4:
                c = mix2(pal["base"], pal["light"], 0.5 + light * 0.3)
            else:
                c = mix2(pal["shadow"], pal["deep"], 0.35)  # outer edge
            # top-left rim highlight arc
            if 5.6 <= r <= 6.5 and x < 8 and y < 7:
                c = mix2(c, pal["hi"], 0.5)
            if 5.6 <= r <= 6.6 and x > 8 and y > 8:
                c = mix2(c, pal["deep"], 0.35)
            img.putpixel((x, y), c)
    # decorations per type
    if typ == "white":
        for i in range(0, 16):
            x, y = i, i
            img.putpixel((x, y), mix2(img.getpixel((x, y)), pal["shadow"], 0.25))
    elif typ in ("blue_white", "underglaze_red", "famille"):
        cols = {"blue_white": ((32, 60, 142, 255), (56, 90, 174, 255), (126, 156, 216, 255), (46, 78, 162, 255)),
                "underglaze_red": ((142, 30, 38, 255), (178, 42, 48, 255), (222, 126, 118, 255), (158, 52, 54, 255)),
                "famille": ((216, 92, 132, 255), (244, 160, 186, 255), (255, 232, 130, 255), (118, 176, 128, 255))}[typ]
        ov = overlay_map()
        rosette(ov, 7, 7, cols, big=True)
        # ring of blossoms around radius ~4.8
        for ang in range(0, 360, 45):
            bx = int(round(7.5 + math.cos(math.radians(ang)) * 4.7))
            by = int(round(7.5 + math.sin(math.radians(ang)) * 4.7))
            setpx(ov, bx, by, cols[1] if ang % 90 == 0 else cols[2])
            if ang % 90 == 0:
                setpx(ov, bx, by, cols[0])
                setpx(ov, bx, by + (1 if by < 8 else -1), cols[2])
        st = 0.82 if typ != "famille" else 0.88
        for y in range(16):
            for x in range(16):
                c = ov[y][x]
                if c is not None:
                    img.putpixel((x, y), mix2(img.getpixel((x, y)), c, st))
        # rim dots
        for ang in range(20, 380, 30):
            bx = int(round(7.5 + math.cos(math.radians(ang)) * 6.3))
            by = int(round(7.5 + math.sin(math.radians(ang)) * 6.3))
            if 0 <= bx < 16 and 0 <= by < 16:
                img.putpixel((bx, by), mix2(img.getpixel((bx, by)), cols[1], 0.75))
    else:
        st = TILE_STRENGTH.get(typ, 0.0) * 0.9
        for y in range(16):
            for x in range(16):
                c = tile_motif(typ, x, y, 2, img.getpixel((x, y)))
                if c:
                    img.putpixel((x, y), mix2(img.getpixel((x, y)), c, st))
    return img


def make_plate_side(typ):
    pal = P[typ]
    img = new_img()
    for y in range(16):
        for x in range(16):
            # horizontal rim gradient: rim top light, lower edge shadow
            if y == 0:
                c = pal["hi"]
            elif y == 1:
                c = pal["light"]
            elif y == 2:
                c = pal["base"]
            elif y == 3:
                c = pal["mid"]
            elif y <= 5:
                c = pal["shadow"]
            elif y == 6:
                c = pal["mid"]
            elif y <= 12:
                c = mix2(pal["base"], pal["light"], 0.35)
            elif y == 13:
                c = pal["mid"]
            elif y == 14:
                c = pal["shadow"]
            else:
                c = pal["deep"]
            # vertical glaze streak
            if x in (2, 3):
                c = mix2(c, pal["hi"], 0.28)
            elif x == 13:
                c = mix2(c, pal["deep"], 0.18)
            img.putpixel((x, y), c)
    # decorative band on the rim/side
    if typ == "white":
        band = pal["shadow"]
        for x in range(16):
            img.putpixel((x, 8), mix2(img.getpixel((x, 8)), band, 0.55))
    elif typ in ("blue_white", "underglaze_red", "famille"):
        band = {"blue_white": (46, 78, 162, 255), "underglaze_red": (158, 42, 48, 255),
                "famille": (224, 118, 152, 255)}[typ]
        for x in range(16):
            if x % 4 in (1, 2):
                img.putpixel((x, 8), mix2(img.getpixel((x, 8)), band, 0.8))
            elif x % 4 == 3:
                img.putpixel((x, 8), mix2(img.getpixel((x, 8)), band, 0.4))
    else:
        st = TILE_STRENGTH.get(typ, 0.0) * 0.85
        for y in range(7, 11):
            for x in range(16):
                c = tile_motif(typ, x, y * 2, 2, img.getpixel((x, y)))
                if c:
                    img.putpixel((x, y), mix2(img.getpixel((x, y)), c, st))
    return img


def generate_plate_tiles():
    # white plate uses unsuffixed names
    save_block(make_plate_top("white"), "plate_top")
    save_block(make_plate_side("white"), "plate_side")
    for typ in TYPES:
        save_block(make_plate_top(typ), f"plate_top_{typ}")
        save_block(make_plate_side(typ), f"plate_side_{typ}")
    # plate_inner (unused legacy helper): clean white porcelain center
    pal = P["white"]
    img = new_img()
    for y in range(16):
        for x in range(16):
            c = pal["light"] if (x + y) < 16 else pal["base"]
            if x in (0, 15) or y in (0, 15):
                c = pal["shadow"]
            img.putpixel((x, y), c)
    save_block(img, "plate_inner")


# ---------- lamp flame & liquids ----------

def generate_lamp_flame():
    img = new_img()
    for y in range(16):
        for x in range(16):
            # flame tongue gradients
            wave = math.sin((x + y * 0.6) * 0.9) * 0.5 + 0.5
            t = y / 15.0 * 0.55 + wave * 0.25 + (0.5 - abs(x - 7.5) / 15.0) * 0.5
            if t > 0.72:
                c = (255, 248, 190, 255)
            elif t > 0.58:
                c = (255, 224, 92, 255)
            elif t > 0.44:
                c = (255, 168, 46, 255)
            elif t > 0.30:
                c = (232, 96, 30, 255)
            else:
                c = (156, 42, 20, 255)
            img.putpixel((x, y), c)
    for (x, y) in [(7, 2), (8, 2), (7, 3)]:
        img.putpixel((x, y), (255, 252, 226, 255))
    save_block(img, "porcelain_lamp_flame")


def generate_liquids():
    specs = {
        "porcelain_water": ((54, 112, 204), (118, 188, 240), (206, 236, 255)),
        "porcelain_milk": ((228, 222, 206), (252, 248, 236), (255, 255, 252)),
        "porcelain_milk_bottle": ((196, 220, 232), (234, 246, 250), (255, 255, 255)),
        "porcelain_apple_cider": ((186, 112, 34), (236, 170, 66), (255, 226, 148)),
        "porcelain_hot_cocoa": ((86, 48, 30), (130, 80, 48), (192, 136, 92)),
        "porcelain_melon_juice": ((78, 168, 86), (146, 214, 104), (226, 248, 170)),
        "porcelain_glow_berry_custard": ((104, 66, 164), (162, 114, 224), (232, 196, 255)),
    }
    for name, (base, light, hi) in specs.items():
        img = new_img()
        for y in range(16):
            for x in range(16):
                # wavy horizontal liquid bands
                w = math.sin((x + y * 1.5) * 0.55) * 0.5 + 0.5
                t = ((15 - y) / 15.0) * 0.65 + w * 0.35
                c = mix2(base, light, t)
                if t > 0.86:
                    c = mix2(light, hi, 0.65)
                img.putpixel((x, y), c + (255,) if len(c) == 3 else c)
        # glossy wave highlight
        for x in range(16):
            yy = int(3 + math.sin(x * 0.7) * 1.5)
            if 0 <= yy < 16:
                img.putpixel((x, yy), mix2(img.getpixel((x, yy)), hi, 0.6))
            yy2 = int(10 + math.sin(x * 0.5 + 1.0) * 1.2)
            if 0 <= yy2 < 16:
                img.putpixel((x, yy2), mix2(img.getpixel((x, yy2)), base, 0.35))
        # bubbles for fruit drinks & water
        if name in ("porcelain_water", "porcelain_apple_cider", "porcelain_melon_juice", "porcelain_glow_berry_custard"):
            for (x, y) in [(3, 5), (10, 8), (12, 12), (5, 12)]:
                img.putpixel((x, y), mix2(img.getpixel((x, y)), hi, 0.7))
        save_block(img, name)


def generate_blocks():
    generate_clay_blocks()
    generate_kiln_bricks()
    generate_kiln_cores()
    generate_bellows()
    generate_cake_block()
    generate_research_table()
    generate_porcelain_tiles()
    generate_plate_tiles()
    generate_lamp_flame()
    generate_liquids()
    print("blocks: all done")


# ======================= GUI TEXTURES =======================

GUI = TEX / "gui"
GUI.mkdir(parents=True, exist_ok=True)


def remap_standard_gui(name):
    src = Image.open(GUI / f"{name}.png").convert("RGBA")
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    # old grayscale -> warm ivory panel + blue-gray porcelain slots
    mp = {
        (198, 198, 198): (232, 223, 205),
        (139, 139, 139): (124, 144, 162),
        (55, 55, 55): (48, 38, 30),
        (255, 255, 255): (252, 248, 238),
        (85, 85, 85): (84, 72, 60),
        (140, 140, 140): (130, 150, 166),
        (92, 92, 92): (92, 80, 66),
        (95, 95, 95): (96, 84, 70),
        (165, 165, 165): (190, 178, 158),
        (160, 160, 160): (176, 166, 150),
        (205, 205, 205): (214, 204, 186),
        (167, 167, 167): (176, 164, 144),
        (235, 235, 235): (246, 240, 228),
        (116, 152, 184): (52, 108, 146),
        (205, 223, 239): (150, 202, 228),
        (255, 166, 52): (255, 172, 58),
        (168, 92, 20): (162, 86, 22),
        (190, 70, 10): (196, 72, 14),
        (255, 130, 20): (255, 138, 28),
        (255, 220, 140): (255, 226, 150),
    }
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = src.getpixel((x, y))
            if a == 0:
                continue
            c = mp.get((r, g, b))
            if c is None:
                c = (r, g, b)
            # subtle woven linen texture on the panel and a soft inner gradient on slot wells
            if (r, g, b) == (198, 198, 198):
                dv = (hash2(x // 2, y // 2, 5) - 0.5) * 9
                c = tuple(max(0, min(255, int(v + dv))) for v in c)
            elif (r, g, b) == (139, 139, 139):
                # detect top/bottom inside slot via simple vertical shading per row groups
                pass
            if a < 255:
                out.putpixel((x, y), c + (a,) if len(c) == 3 else c)
            else:
                out.putpixel((x, y), c + (255,) if len(c) == 3 else c)
    # horizontal warm highlight streak in blue accent bands stays; add a subtle glaze sheen
    out.save(GUI / f"{name}.png")


def generate_gui():
    for name in ["kiln", "porcelain_box", "porcelain_jar", "porcelain_vat", "research_table"]:
        remap_standard_gui(name)
    # codex: subtle parchment fibre + warmer borders, geometry untouched
    src = Image.open(GUI / "porcelain_codex.png").convert("RGBA")
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = src.getpixel((x, y))
            if a == 0:
                continue
            dv = (hash2(x, y, 17) - 0.5) * 6
            c = (max(0, min(255, int(r + dv))), max(0, min(255, int(g + dv * 0.85))),
                 max(0, min(255, int(b + dv * 0.65))), a)
            out.putpixel((x, y), c)
    out.save(GUI / "porcelain_codex.png")
    print("gui: all done")


def copy_legacy_block_item_icons():
    for name in ("kiln_brick", "kiln_core"):
        src = BLOCK / f"{name}.png"
        if src.exists():
            Image.open(src).convert("RGBA").save(TEX / "item" / f"{name}.png")


def generate_all():
    generate_items()
    generate_blocks()
    generate_gui()
    copy_legacy_block_item_icons()
    print("all textures redrawn")


if __name__ == "__main__":
    generate_all()
