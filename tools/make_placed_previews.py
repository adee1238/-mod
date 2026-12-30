#!/usr/bin/env python3
"""Compose 1.31.0 placed-porcelain 3D preview sheets (offline isometric renders)."""
from __future__ import annotations
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
from render_placed_preview import render_model  # noqa: E402

OUT = ROOT / "build/tex_preview"
OUT.mkdir(parents=True, exist_ok=True)
OLD_TEX = "/tmp/cakecut_place_orig"
BLOCK = ROOT / "src/main/resources/assets/cakecut/textures/block"
FONT_R = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
FONT_B = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"

BG = (32, 35, 41, 255)
CARD = (44, 48, 56, 255)
CARD_B = (64, 70, 82, 255)
TEXT = (240, 243, 248)
MUTED = (158, 166, 180)
ACCENT = (122, 196, 202)
WARM = (236, 190, 126)

_fonts = {}
def font(size, bold=False):
    key = (size, bold)
    if key not in _fonts:
        _fonts[key] = ImageFont.truetype(FONT_B if bold else FONT_R, size, index=2)
    return _fonts[key]

_cache = {}
def model_img(model, size, tex_dir=None):
    key = (model, size, tex_dir)
    if key not in _cache:
        _cache[key] = render_model(model, size_out=size, ss=2, tex_dir=tex_dir)
    return _cache[key]

def paste_with_shadow(canvas, im, x, y, shadow_alpha=110):
    bbox = im.getbbox()
    if bbox:
        bx0, by0, bx1, by1 = bbox
        cx = x + (bx0 + bx1) / 2
        base = y + by1 - 2
        w = max(24, (bx1 - bx0) * 0.72)
        h = max(8, w * 0.17)
        layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        d = ImageDraw.Draw(layer)
        d.ellipse([cx - w / 2, base - h / 2, cx + w / 2, base + h / 2], fill=(0, 0, 0, shadow_alpha))
        layer = layer.filter(ImageFilter.GaussianBlur(max(4, int(w * 0.05))))
        canvas.alpha_composite(layer)
    canvas.alpha_composite(im, (x, y))

def gradient_bg(w, h):
    top = (36, 39, 46)
    bot = (24, 26, 31)
    img = Image.new("RGBA", (w, h), (0, 0, 0, 255))
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        c = tuple(int(top[i] * (1 - t) + bot[i] * t) for i in range(3)) + (255,)
        for x in range(w):
            px[x, y] = c
    return img

def card(draw, box, radius=16, fill=CARD, outline=CARD_B):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=1)

def center_text(draw, cx, y, text, f, fill=TEXT):
    bb = draw.textbbox((0, 0), text, font=f)
    draw.text((cx - (bb[2] - bb[0]) / 2 - bb[0], y), text, font=f, fill=fill)

def header(img, draw, title, subtitle):
    center_text(draw, img.width / 2, 26, title, font(40, True), TEXT)
    center_text(draw, img.width / 2, 82, subtitle, font(19), MUTED)

# ------------------------------------------------------------------ 08 before/after
def make_before_after():
    W, H = 1560, 1140
    img = gradient_bg(W, H)
    draw = ImageDraw.Draw(img)
    header(img, draw, "摆放后 3D 外观：1.30 改前 → 1.31 改后",
           "方块模型保持不变，只重画摆放模型使用的 16×16 釉面贴图 · 离线等距渲染预览")
    items = [
        ("白瓷花瓶", "白瓷 · 花瓶", "placed_porcelain_vase"),
        ("白瓷茶壶", "白瓷 · 茶壶", "placed_porcelain_teapot"),
        ("白瓷盘", "白瓷 · 瓷盘", "placed_porcelain_plate"),
        ("青花瓷花瓶", "青花 · 花瓶", "colored_placed_vase_blue_white"),
        ("粉彩瓷茶壶", "粉彩 · 茶壶", "colored_placed_teapot_famille"),
        ("青瓷香炉", "青瓷 · 香炉", "colored_placed_censer_celadon"),
        ("建盏茶杯", "建盏 · 瓷杯", "colored_placed_cup_jian"),
        ("唐三彩茶壶", "唐三彩 · 茶壶", "colored_placed_teapot_sancai"),
        ("钧窑香炉", "钧窑 · 香炉", "colored_placed_censer_jun"),
    ]
    cw, ch = 480, 306
    gx, gy = 24, 20
    x0, y0 = (W - (3 * cw + 2 * gx)) // 2, 126
    for i, (name, sub, model) in enumerate(items):
        cx0 = x0 + (i % 3) * (cw + gx)
        cy0 = y0 + (i // 3) * (ch + gy)
        card(draw, [cx0, cy0, cx0 + cw, cy0 + ch])
        draw.text((cx0 + 20, cy0 + 12), name, font=font(23, True), fill=TEXT)
        # column dividers / labels
        lcx, rcx = cx0 + 130, cx0 + 350
        center_text(draw, lcx, cy0 + 48, "改前 1.30", font(17), MUTED)
        center_text(draw, rcx, cy0 + 48, "改后 1.31", font(17), ACCENT)
        # arrow
        ay = cy0 + 150
        draw.line([cx0 + 226, ay, cx0 + 250, ay], fill=MUTED, width=2)
        draw.polygon([(cx0 + 256, ay), (cx0 + 246, ay - 6), (cx0 + 246, ay + 6)], fill=MUTED)
        old = model_img(model, 198, OLD_TEX)
        new = model_img(model, 198, None)
        paste_with_shadow(img, old, lcx - 99, cy0 + 68, 90)
        paste_with_shadow(img, new, rcx - 99, cy0 + 68, 100)
        center_text(draw, cx0 + cw / 2, cy0 + ch - 32, sub, font(17), MUTED)
    img.convert("RGB").save(OUT / "08_placed_before_after.png", quality=95)

# ------------------------------------------------------------------ 09 white 20 shapes
def make_white20():
    W, H = 1260, 1120
    img = gradient_bg(W, H)
    draw = ImageDraw.Draw(img)
    header(img, draw, "白瓷 20 种器型 · 摆放 3D 效果（1.31）",
           "甜白釉面：洁净的象牙白渐变 + 柔和釉光 · 仅为离线模型预览，摆放模型未改动")
    shapes = [
        ("bowl", "瓷碗"), ("box", "瓷盒"), ("brush_pot", "笔筒"), ("censer", "香炉"), ("chopstick_rest", "筷架"),
        ("cup", "瓷杯"), ("dish", "浅碟"), ("flower_pot", "花盆"), ("garden_stool", "绣墩"), ("inkstone", "砚台"),
        ("jar", "瓷罐"), ("lamp", "瓷灯"), ("pillow", "瓷枕"), ("plate", "瓷盘"), ("spoon", "瓷勺"),
        ("teapot", "瓷壶"), ("vase", "花瓶"), ("vat", "大缸"), ("water_dropper", "砚滴"), ("zun", "尊"),
    ]
    cw, ch = 228, 228
    gx, gy = 15, 14
    x0, y0 = (W - (5 * cw + 4 * gx)) // 2, 118
    for i, (shape, cn) in enumerate(shapes):
        cx0 = x0 + (i % 5) * (cw + gx)
        cy0 = y0 + (i // 5) * (ch + gy)
        card(draw, [cx0, cy0, cx0 + cw, cy0 + ch])
        im = model_img("placed_porcelain_" + shape, 188, None)
        paste_with_shadow(img, im, cx0 + (cw - 188) // 2, cy0 + 6, 95)
        center_text(draw, cx0 + cw / 2, cy0 + ch - 36, cn, font(20, True), TEXT)
    img.convert("RGB").save(OUT / "09_placed_white20.png", quality=95)

# ------------------------------------------------------------------ glazes sheets
GLAZES_A = [
    ("白瓷", "white", "甜白釉 · 洁净温润"),
    ("青瓷", "celadon", "粉青釉 · 细开片"),
    ("汝窑", "ru", "天青釉 · 鱼子纹"),
    ("哥窑", "ge", "米黄釉 · 金丝铁线"),
    ("钧窑", "jun", "窑变釉 · 紫蓝交融"),
    ("建盏", "jian", "黑釉 · 油滴金斑"),
]
GLAZES_B = [
    ("青花", "blue_white", "白地青花 · 淡描小枝"),
    ("釉里红", "underglaze_red", "白地红彩 · 淡描小枝"),
    ("粉彩", "famille", "白地粉彩 · 点点团花"),
    ("唐三彩", "sancai", "黄绿白流釉"),
    ("霁蓝", "jilan", "宝石蓝釉 · 亮泽"),
    ("祭红", "jihong", "深红釉 · 亮泽"),
    ("黄釉", "yellow_glaze", "娇黄釉 · 亮泽"),
]

def make_glaze_sheet(items, title, subtitle, filename):
    rows = (len(items) + 1) // 2
    W = 1510
    card_h = 266
    H = 118 + rows * (card_h + 18) + 18
    img = gradient_bg(W, H)
    draw = ImageDraw.Draw(img)
    header(img, draw, title, subtitle)
    cw = 710
    gx, gy = 30, 18
    x0, y0 = 30, 118
    small = {"white": "placed_porcelain_", "default": "colored_placed_"}
    for i, (name, typ, desc) in enumerate(items):
        cx0 = x0 + (i % 2) * (cw + gx)
        cy0 = y0 + (i // 2) * (card_h + gy)
        card(draw, [cx0, cy0, cx0 + cw, cy0 + card_h])
        # left label strip
        draw.rounded_rectangle([cx0 + 12, cy0 + 18, cx0 + 150, cy0 + card_h - 18], radius=12,
                               fill=(38, 42, 50, 255), outline=CARD_B, width=1)
        center_text(draw, cx0 + 81, cy0 + 72, name, font(27, True), TEXT)
        center_text(draw, cx0 + 81, cy0 + 126, desc.split(" · ")[0], font(16), ACCENT if typ else MUTED)
        if " · " in desc:
            center_text(draw, cx0 + 81, cy0 + 150, desc.split(" · ")[1], font(16), MUTED)
        # three shapes
        shapes = [("vase", "花瓶"), ("teapot", "茶壶"), ("censer", "香炉")]
        base_x = cx0 + 160
        for j, (shape, scn) in enumerate(shapes):
            if typ == "white":
                model = ("placed_porcelain_" + shape) if shape != "plate" else "placed_porcelain_plate"
            else:
                model = f"colored_placed_{shape}_{typ}"
            im = model_img(model, 176, None)
            sx = base_x + j * 180 + (180 - 176) // 2
            paste_with_shadow(img, im, sx, cy0 + 24, 95)
            center_text(draw, base_x + j * 180 + 90, cy0 + card_h - 34, scn, font(17), MUTED)
    img.convert("RGB").save(OUT / filename, quality=95)

# ------------------------------------------------------------------ 12 tiles
def make_tiles():
    W, H = 1180, 780
    img = gradient_bg(W, H)
    draw = ImageDraw.Draw(img)
    header(img, draw, "摆放方块用釉面贴图（16×16，放大 7 倍）",
           "1.31 新画的 13 张釉面 + 白瓷盘上/侧贴图 · 仅用于摆放模型，物品栏图标保持不变")
    tiles = [("白瓷", "porcelain_white"), ("青瓷", "porcelain_celadon"), ("汝窑", "porcelain_ru"),
             ("哥窑", "porcelain_ge"), ("钧窑", "porcelain_jun"), ("建盏", "porcelain_jian"),
             ("青花", "porcelain_blue_white"), ("釉里红", "porcelain_underglaze_red"),
             ("粉彩", "porcelain_famille"), ("唐三彩", "porcelain_sancai"),
             ("霁蓝", "porcelain_jilan"), ("祭红", "porcelain_jihong"), ("黄釉", "porcelain_yellow_glaze"),
             ("白瓷盘·上", "plate_top"), ("白瓷盘·侧", "plate_side")]
    cols, cw, ch = 5, 220, 204
    gx, gy = 8, 8
    x0, y0 = (W - (cols * cw + (cols - 1) * gx)) // 2, 124
    for i, (name, file) in enumerate(tiles):
        cx0 = x0 + (i % cols) * (cw + gx)
        cy0 = y0 + (i // cols) * (ch + gy)
        card(draw, [cx0, cy0, cx0 + cw, cy0 + ch])
        tex = Image.open(BLOCK / f"{file}.png").convert("RGBA").resize((112, 112), Image.NEAREST)
        # frame
        tx, ty = cx0 + (cw - 112) // 2, cy0 + 14
        draw.rectangle([tx - 3, ty - 3, tx + 114, ty + 114], fill=(24, 26, 31, 255), outline=CARD_B, width=1)
        img.alpha_composite(tex, (tx, ty))
        center_text(draw, cx0 + cw / 2, cy0 + ch - 34, name, font(19, True), TEXT)
    img.convert("RGB").save(OUT / "12_placed_tiles.png", quality=95)

if __name__ == "__main__":
    make_before_after()
    make_white20()
    make_glaze_sheet(GLAZES_A, "彩釉瓷器 · 摆放 3D 效果（一）",
                     "白瓷 / 青瓷 / 汝窑 / 哥窑 / 钧窑 / 建盏 · 每种展示花瓶、茶壶、香炉", "10_placed_glazes_1.png")
    make_glaze_sheet(GLAZES_B, "彩釉瓷器 · 摆放 3D 效果（二）",
                     "青花 / 釉里红 / 粉彩 / 唐三彩 / 霁蓝 / 祭红 / 黄釉 · 每种展示花瓶、茶壶、香炉", "11_placed_glazes_2.png")
    make_tiles()
    print("placed previews written")
