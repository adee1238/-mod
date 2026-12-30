#!/usr/bin/env python3
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
NEW = ROOT / "src/main/resources/assets/cakecut/textures"
OLD = Path("/tmp/cakecut_tex_orig")
OUT = ROOT / "build/tex_preview"
OUT.mkdir(parents=True, exist_ok=True)

FONT_R = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
FONT_B = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
BG = (36, 41, 50, 255)
CARD = (52, 59, 72, 255)
CARD2 = (46, 53, 65, 255)
TITLE = (244, 214, 150, 255)
TEXT = (232, 238, 246, 255)
SUB = (160, 174, 192, 255)
GOLD = (232, 190, 104, 255)

def font(sz, bold=False):
    return ImageFont.truetype(FONT_B if bold else FONT_R, sz, index=2)  # SC face

CN = {"plate": "瓷盘", "bowl": "瓷碗", "cup": "瓷杯", "vase": "瓷瓶", "dish": "瓷碟", "teapot": "瓷壶",
      "jar": "瓷罐", "box": "瓷盒", "pillow": "瓷枕", "zun": "瓷尊", "censer": "瓷香炉", "lamp": "瓷灯",
      "vat": "瓷缸", "flower_pot": "花盆", "spoon": "瓷勺", "brush_pot": "笔筒", "water_dropper": "水滴",
      "garden_stool": "绣墩", "chopstick_rest": "筷架", "inkstone": "砚台"}
SHAPES = list(CN.keys())
WHITE_ITEM = ["ceramic_plate", "porcelain_bowl", "porcelain_cup", "porcelain_vase", "porcelain_dish",
              "porcelain_teapot", "porcelain_jar", "porcelain_box", "porcelain_pillow", "porcelain_zun",
              "porcelain_censer", "porcelain_lamp", "porcelain_vat", "porcelain_flower_pot",
              "porcelain_spoon", "porcelain_brush_pot", "porcelain_water_dropper",
              "porcelain_garden_stool", "porcelain_chopstick_rest", "porcelain_inkstone"]
TYPES = ["celadon", "ru", "ge", "jun", "jian", "blue_white", "underglaze_red", "famille",
         "sancai", "jilan", "yellow_glaze", "jihong"]
TYPE_CN = {"celadon": "青瓷", "ru": "汝窑天青", "ge": "哥窑开片", "jun": "钧窑窑变", "jian": "黑釉建盏",
           "blue_white": "青花瓷", "underglaze_red": "釉里红", "famille": "粉彩", "sancai": "唐三彩",
           "jilan": "霁蓝釉", "yellow_glaze": "黄釉", "jihong": "祭红釉"}

def load(path, scale, size=16):
    im = Image.open(path).convert("RGBA")
    return im.resize((size * scale, size * scale), Image.NEAREST)

def rounded(d, box, r, fill, outline=None, width=1):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)

def header(im, title, sub=None):
    d = ImageDraw.Draw(im)
    d.text((36, 22), title, font=font(30, True), fill=TITLE)
    if sub:
        d.text((38, 64), sub, font=font(16), fill=SUB)
    d.line([(36, 92), (im.width - 36, 92)], fill=(88, 98, 116, 255), width=2)
    return d

def sheet_white():
    W, H = 1150, 810
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "白瓷 20 器型 · 旧版 → 新版", "左侧小图为 1.29.0 旧贴图，右侧大图为优化后的手绘像素瓷器（16×16，游戏内放大显示）")
    cols, rows = 4, 5
    cw, ch = 270, 132
    x0, y0 = 24, 108
    for i, (shape, item) in enumerate(zip(SHAPES, WHITE_ITEM)):
        cx = x0 + (i % cols) * (cw + 6)
        cy = y0 + (i // cols) * (ch + 6)
        rounded(d, [cx, cy, cx + cw, cy + ch], 12, CARD)
        d.text((cx + 14, cy + 8), f"{CN[shape]}", font=font(18, True), fill=TEXT)
        d.text((cx + 90, cy + 12), shape, font=font(13), fill=SUB)
        old = load(OLD / "item" / f"{item}.png", 3)
        new = load(NEW / "item" / f"{item}.png", 6)
        im.alpha_composite(old, (cx + 16, cy + 46))
        d.text((cx + 86, cy + 66), "→", font=font(26, True), fill=GOLD)
        im.alpha_composite(new, (cx + 124, cy + 30))
    im.convert("RGB").save(OUT / "01_white_old_new.png")

def sheet_colors():
    W, H = 1150, 650
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "12 种釉色 · 瓷瓶 / 瓷壶 / 瓷碗 / 瓷盘", "每一套釉色都有独立的 7 阶明暗、釉面高光和纹样：开片、兔毫、泼彩、流釉、青花/釉里红/粉彩团花")
    cols = 6
    cw, ch = 180, 250
    x0, y0 = 26, 108
    for i, t in enumerate(TYPES):
        cx = x0 + (i % cols) * (cw + 6)
        cy = y0 + (i // cols) * (ch + 8)
        rounded(d, [cx, cy, cx + cw, cy + ch], 12, CARD)
        d.text((cx + 14, cy + 8), TYPE_CN[t], font=font(20, True), fill=TEXT)
        d.text((cx + 14, cy + 36), t, font=font(13), fill=SUB)
        for j, s in enumerate(["vase", "teapot", "bowl", "plate"]):
            ic = load(NEW / "item" / f"{t}_{s}.png", 4)
            gx = cx + 17 + (j % 2) * 76
            gy = cy + 68 + (j // 2) * 82
            im.alpha_composite(ic, (gx, gy))
    im.convert("RGB").save(OUT / "02_twelve_colors.png")

def sheet_motifs():
    W, H = 1150, 1020
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "重点纹样 · 青花 / 釉里红 / 粉彩 全 20 器型", "青花：蓝白团花与盘沿点饰；釉里红：红白团花；粉彩：多色花叶与黄蕊")
    y = 108
    for t in ["blue_white", "underglaze_red", "famille"]:
        rounded(d, [24, y, W - 24, y + 288], 12, CARD)
        d.text((40, y + 12), TYPE_CN[t], font=font(22, True), fill=TITLE)
        d.text((180, y + 18), t, font=font(14), fill=SUB)
        for i, s in enumerate(SHAPES):
            ic = load(NEW / "item" / f"{t}_{s}.png", 4)
            gx = 52 + (i % 10) * 108
            gy = y + 56 + (i // 10) * 112
            im.alpha_composite(ic, (gx, gy))
            d.text((gx + 6, gy + 68), CN[s], font=font(14), fill=TEXT)
        y += 300
    im.convert("RGB").save(OUT / "03_pattern_all_shapes.png")

def sheet_broken_molds():
    W, H = 1150, 730
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "破损瓷器 · 模具 · 湿坯", "破损款按器型做出缺口与裂纹；模具为阴刻木模；湿坯为未烧制的灰泥坯（瓷灯/砚台不再出现陶瓷釉色）")
    rounded(d, [24, 106, W - 24, 290], 12, CARD)
    d.text((40, 116), "破损彩瓷（示例 10 款）", font=font(20, True), fill=TEXT)
    samples = [("blue_white", "vase"), ("blue_white", "teapot"), ("blue_white", "plate"), ("famille", "jar"),
               ("celadon", "bowl"), ("ge", "vase"), ("jun", "zun"), ("jian", "cup"), ("jihong", "teapot"), ("yellow_glaze", "plate")]
    for i, (t, s) in enumerate(samples):
        ic = load(NEW / "item" / f"broken_{t}_{s}.png", 4)
        gx = 46 + i * 108
        im.alpha_composite(ic, (gx, 152))
        d.text((gx + 2, 222), TYPE_CN[t][:2] + "·" + CN[s], font=font(13), fill=SUB)
    rounded(d, [24, 302, W - 24, 600], 12, CARD)
    d.text((40, 312), "模具（左 10 种器型）", font=font(20, True), fill=TEXT)
    d.text((592, 312), "湿坯（右 10 种器型）", font=font(20, True), fill=TEXT)
    for i in range(10):
        s = SHAPES[i]
        ic = load(NEW / "item" / f"{s}_mold.png", 3)
        im.alpha_composite(ic, (44 + i * 54, 352))
        d.text((44 + i * 54, 405), CN[s], font=font(11), fill=SUB)
        ic2 = load(NEW / "item" / f"wet_{s}_blank.png", 3)
        im.alpha_composite(ic2, (596 + i * 54, 352))
        d.text((596 + i * 54, 405), CN[s], font=font(11), fill=SUB)
    d.text((40, 448), "其余器型（后 10 种）", font=font(14), fill=SUB)
    for i in range(10, 20):
        s = SHAPES[i]
        ic = load(NEW / "item" / f"{s}_mold.png", 2)
        im.alpha_composite(ic, (44 + (i - 10) * 54, 480))
        d.text((44 + (i - 10) * 54, 520), CN[s], font=font(10), fill=SUB)
        ic2 = load(NEW / "item" / f"wet_{s}_blank.png", 2)
        im.alpha_composite(ic2, (596 + (i - 10) * 54, 480))
        d.text((596 + (i - 10) * 54, 520), CN[s], font=font(10), fill=SUB)
    rounded(d, [24, 612, W - 24, 706], 12, CARD)
    d.text((40, 622), "破损白瓷 + 瑕疵盘（示例）", font=font(18, True), fill=TEXT)
    ws = ["broken_porcelain_dish", "broken_porcelain_teapot", "broken_porcelain_jar", "broken_porcelain_censer",
          "broken_porcelain_lamp", "defective_plate", "broken_porcelain_garden_stool", "broken_porcelain_inkstone"]
    for i, n in enumerate(ws):
        ic = load(NEW / "item" / f"{n}.png", 2)
        im.alpha_composite(ic, (50 + i * 46, 650))
    im.convert("RGB").save(OUT / "04_broken_molds_wet.png")

def sheet_small_items():
    W, H = 1150, 690
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "釉料 · 残片 · 粘土球 · 杂项图标", "釉料改成“白瓷小碟 + 彩色釉粉”，残片带白瓷断口，粘土球与蛋糕/餐具/图鉴图标统一像素风格")
    rounded(d, [24, 108, W - 24, 238], 12, CARD)
    d.text((40, 118), "12 种釉料（白瓷小碟 + 釉粉）", font=font(18, True), fill=TEXT)
    for i, t in enumerate(TYPES):
        ic = load(NEW / "item" / f"{t}_glaze.png", 3)
        gx = 44 + i * 82
        im.alpha_composite(ic, (gx, 152))
        d.text((gx, 206), TYPE_CN[t][:2], font=font(12), fill=SUB)
    rounded(d, [24, 248, W - 24, 378], 12, CARD)
    d.text((40, 258), "12 种残片（釉面 + 白瓷断口）", font=font(18, True), fill=TEXT)
    for i, t in enumerate(TYPES):
        ic = load(NEW / "item" / f"{t}_shard.png", 3)
        gx = 44 + i * 82
        im.alpha_composite(ic, (gx, 292))
        d.text((gx, 346), TYPE_CN[t][:2], font=font(12), fill=SUB)
    rounded(d, [24, 388, W - 24, 672], 12, CARD)
    d.text((40, 398), "粘土球 5 种 + 杂项图标", font=font(18, True), fill=TEXT)
    names = [("kaolin_clay_ball", "高岭土"), ("red_clay_ball", "红黏土"), ("zijin_clay_ball", "紫金土"),
             ("qinghui_clay_ball", "青灰土"), ("huangsha_clay_ball", "黄砂土"), ("porcelain_codex", "瓷器图鉴"),
             ("cake_slice", "蛋糕切片"), ("plate_cake_slice", "盘装蛋糕"), ("porcelain_bowl_food", "瓷碗食物"),
             ("porcelain_plate_food", "瓷盘食物"), ("porcelain_cup_water", "瓷杯水"), ("porcelain_cup_milk", "瓷杯奶"),
             ("porcelain_teapot_water", "瓷壶水"), ("cake_knife", "蛋糕刀"), ("defective_plate", "瑕疵瓷盘")]
    for i, (n, cn) in enumerate(names):
        ic = load(NEW / "item" / f"{n}.png", 3)
        gx = 44 + (i % 8) * 138
        gy = 432 + (i // 8) * 118
        im.alpha_composite(ic, (gx, gy))
        d.text((gx + 50, gy + 20), cn, font=font(14), fill=TEXT)
    im.convert("RGB").save(OUT / "05_glazes_shards_misc.png")

def sheet_blocks():
    groups = [
        ["kaolin_clay", "red_clay", "zijin_clay", "qinghui_clay", "huangsha_clay",
         "kiln_brick", "kiln_core", "kiln_core_lit", "ancient_kiln_brick", "ancient_kiln_core", "ancient_kiln_core_lit",
         "bellows", "bellows_front", "bellows_side", "bellows_top", "bellows_nozzle",
         "cake_top", "cake_side", "research_table_top", "research_table_side", "research_table_bottom",
         "plate_top", "plate_side", "plate_inner"],
        [f"plate_top_{t}" for t in TYPES] + [f"plate_side_{t}" for t in TYPES],
        ["porcelain_white"] + [f"porcelain_{t}" for t in TYPES],
        ["porcelain_lamp_flame", "porcelain_water", "porcelain_milk", "porcelain_milk_bottle",
         "porcelain_apple_cider", "porcelain_hot_cocoa", "porcelain_melon_juice", "porcelain_glow_berry_custard"],
    ]
    short = {"kaolin_clay": "高岭土块", "red_clay": "红黏土块", "zijin_clay": "紫金土块", "qinghui_clay": "青灰土块",
             "huangsha_clay": "黄砂土块", "kiln_brick": "窑砖", "kiln_core": "窑芯", "kiln_core_lit": "窑芯·燃",
             "ancient_kiln_brick": "古窑砖", "ancient_kiln_core": "古窑芯", "ancient_kiln_core_lit": "古窑芯·燃",
             "bellows": "风箱壳", "bellows_front": "风箱·前", "bellows_side": "风箱·侧", "bellows_top": "风箱·顶",
             "bellows_nozzle": "风箱喷嘴", "cake_top": "蛋糕顶", "cake_side": "蛋糕侧",
             "research_table_top": "研究台·面", "research_table_side": "研究台·侧", "research_table_bottom": "研究台·底",
             "plate_top": "白瓷盘面", "plate_side": "白瓷盘侧", "plate_inner": "盘内底",
             "porcelain_lamp_flame": "瓷灯火焰", "porcelain_water": "水", "porcelain_milk": "牛奶",
             "porcelain_milk_bottle": "瓶装奶", "porcelain_apple_cider": "苹果酒", "porcelain_hot_cocoa": "热可可",
             "porcelain_melon_juice": "瓜汁", "porcelain_glow_berry_custard": "荧光奶冻"}
    for t in TYPES:
        short[f"plate_top_{t}"] = TYPE_CN[t][:4] + "盘面"
        short[f"plate_side_{t}"] = TYPE_CN[t][:4] + "盘侧"
        short[f"porcelain_{t}"] = TYPE_CN[t][:4] + "釉面"
    short["porcelain_white"] = "白瓷釉面"
    cols = 11
    cw, ch = 98, 98
    W = 24 * 2 + cols * cw
    H = 104 + ((sum(len(g) for g in groups) + cols - 1) // cols) * ch + 24
    im = Image.new("RGBA", (W, max(H, 800)), BG)
    d = header(im, "方块贴图 69 张 · 全部重绘", "粘土 / 窑炉与古代窑芯 / 风箱 / 蛋糕 / 研究台 / 瓷盘面与侧面 / 13 种釉面 / 瓷灯火焰 / 7 种液体")
    idx = 0
    for gi, g in enumerate(groups):
        for n in g:
            gx = 28 + (idx % cols) * cw
            gy = 106 + (idx // cols) * ch
            rounded(d, [gx - 3, gy - 1, gx + 67, gy + 84], 8, CARD2)
            ic = load(NEW / "block" / f"{n}.png", 4)
            im.alpha_composite(ic, (gx, gy))
            d.text((gx - 2, gy + 64), short.get(n, n)[:6], font=font(11), fill=SUB)
            idx += 1
    im.convert("RGB").save(OUT / "06_blocks.png")

def sheet_gui():
    W, H = 1200, 760
    im = Image.new("RGBA", (W, H), BG)
    d = header(im, "GUI 界面贴图 6 张", "5 张功能界面统一为“暖象牙瓷底 + 青灰瓷格”配色，所有槽位坐标 1:1 未改动；图鉴保留羊皮纸风并加入纸纹")
    names = [("kiln", "瓷窑"), ("porcelain_box", "瓷盒"), ("porcelain_jar", "瓷罐"), ("porcelain_vat", "瓷缸"),
             ("research_table", "研究台"), ("porcelain_codex", "瓷器图鉴")]
    for i, (n, cn) in enumerate(names):
        src = Image.open(NEW / "gui" / f"{n}.png").convert("RGBA")
        bbox = src.getbbox()
        crop = src.crop((0, 0, bbox[2], bbox[3]))
        gx = 34 + (i % 3) * 386
        gy = 128 + (i // 3) * 312
        rounded(d, [gx - 10, gy - 38, gx + 372, gy + 266], 12, CARD)
        d.text((gx, gy - 30), f"{cn}  {n}", font=font(18, True), fill=TEXT)
        scale = min(250 / crop.height, 340 / crop.width)
        cw, chh = int(crop.width * scale), int(crop.height * scale)
        c2 = crop.resize((cw, chh), Image.NEAREST)
        im.alpha_composite(c2, (gx + (350 - cw) // 2, gy + 4))
    im.convert("RGB").save(OUT / "07_gui.png")

if __name__ == "__main__":
    sheet_white(); sheet_colors(); sheet_motifs(); sheet_broken_molds(); sheet_small_items(); sheet_blocks(); sheet_gui()
    print("previews saved")
