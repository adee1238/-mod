# -*- coding: utf-8 -*-
"""生成《陶瓷工艺》宣传片展示馆 datapack：瓷韵阁（主馆 260 件瓷器 + 烧窑工坊 + 古窑遗迹 + 前院）"""
import os, json, shutil, zipfile, random

ROOT = '/home/user/Doubao/chats/38462527712631298/cakecut'
BASE = os.path.join(ROOT, 'build', 'showcase_pack')
PACK = os.path.join(BASE, 'porcelain_showcase')

SHAPES = ["plate","bowl","cup","vase","dish","teapot","jar","box","pillow","zun",
          "censer","lamp","vat","flower_pot","spoon","brush_pot","water_dropper",
          "garden_stool","chopstick_rest","inkstone"]
TYPE_ID = {"celadon":0,"ru":1,"ge":2,"jun":3,"jian":4,"blue_white":5,"underglaze_red":6,
           "famille":7,"sancai":8,"jilan":9,"yellow_glaze":10,"jihong":11}
COLOR_ORDER = ["celadon","ru","ge","jun","jian","blue_white","underglaze_red",
               "famille","sancai","jilan","yellow_glaze","jihong"]

funcs = {k: [] for k in ["clear","hall","gallery","workshop","ruins","courtyard","showcase_build","verify"]}

def add(fn, c):
    assert '\n' not in c
    funcs[fn].append(c)

def fill(fn, x1,y1,z1,x2,y2,z2,b):
    ax,bx = sorted((x1,x2)); ay,by = sorted((y1,y2)); az,bz = sorted((z1,z2))
    add(fn, f"fill {ax} {ay} {az} {bx} {by} {bz} {b}")

def setb(fn, x,y,z,b):
    add(fn, f"setblock {x} {y} {z} {b}")

def sign_nbt(text, color="white", bold=True):
    msg = json.dumps({"text": text, "color": color, "bold": bold}, ensure_ascii=False, separators=(',',':'))
    empty = "'\"\"'"
    return ("{front_text:{messages:['" + msg + "'," + empty + "," + empty + "," + empty +
            "],color:\"black\",has_glowing_text:1b},back_text:{messages:[" + empty + "," + empty + "," + empty + "," + empty +
            "],color:\"black\",has_glowing_text:0b}}")

def wall_sign(fn, x,y,z, facing, text, color="black"):
    add(fn, f"setblock {x} {y} {z} minecraft:bamboo_wall_sign[facing={facing}]" + sign_nbt(text, color))

def item_frame(fn, x,y,z, facing, item_id):
    add(fn, f'summon minecraft:item_frame {x} {y} {z} {{Facing:{facing}b,Item:{{id:"{item_id}",count:1}},Fixed:1b,Invulnerable:1b}}')

def frame_south(fn, bx,by,bz, item_id):
    # 展示板在 z=bz，朝南（+z），板南面 z=bz+1，物品展示框贴在板南侧
    item_frame(fn, f"{bx+0.5:.5f}", f"{by+0.5:.5f}", f"{bz+1.03125:.5f}", 3, item_id)

def frame_north(fn, bx,by,bz, item_id):
    # 展示板在 z=bz，朝北（-z），板北面 z=bz，物品展示框贴在板北侧
    item_frame(fn, f"{bx+0.5:.5f}", f"{by+0.5:.5f}", f"{bz-0.03125:.5f}", 2, item_id)

def frame_east(fn, bx,by,bz, item_id):
    # 展示板在 x=bx，朝东（+x），板东面 x=bx+1
    item_frame(fn, f"{bx+1.03125:.5f}", f"{by+0.5:.5f}", f"{bz+0.5:.5f}", 5, item_id)

def frame_west(fn, bx,by,bz, item_id):
    # 展示板在 x=bx，朝西（-x），板西面 x=bx
    item_frame(fn, f"{bx-0.03125:.5f}", f"{by+0.5:.5f}", f"{bz+0.5:.5f}", 4, item_id)

def placed_block(glaze, shape):
    props = []
    if glaze is None:
        bid = f"cakecut:placed_porcelain_{shape}"
    else:
        bid = f"cakecut:colored_placed_{shape}"
        props.append(f"type={TYPE_ID[glaze]}")
    if shape == "censer":
        props.append("smoking=true")
    if shape == "lamp":
        props.append("lit=true")
    if props:
        bid += "[" + ",".join(props) + "]"
    return bid

# ---------------- clear ----------------
# /fill 单次上限 32768 方块，按 x/z 分块清理（每块 <= 41*32*21=27552）
for cx1,cx2 in [(315,355),(356,396),(397,437),(438,478)]:
    for cz1,cz2 in [(-35,-15),(-14,6),(7,27),(28,48),(49,68)]:
        fill("clear", cx1, -59, cz1, cx2, -28, cz2, "minecraft:air")
add("clear", "kill @e[type=minecraft:item_frame,x=315,y=-64,z=-40,dx=170,dy=70,dz=115]")
add("clear", "kill @e[type=minecraft:item,x=315,y=-64,z=-40,dx=170,dy=70,dz=115]")
add("clear", "kill @e[type=minecraft:bat,x=315,y=-65,z=-35,dx=164,dy=45,dz=104]")

# ---------------- hall shell + roof ----------------
# 台基 & 室内地面
fill("hall", 366, -60, -14, 434, -60, 20, "minecraft:polished_andesite")
fill("hall", 373, -60, -9, 427, -60, 15, "minecraft:smooth_quartz")
# 后墙与背板
fill("hall", 372, -59, -10, 428, -47, -10, "minecraft:quartz_bricks")
fill("hall", 372, -59, -9, 428, -47, -9, "minecraft:white_concrete")
# 两侧外墙
fill("hall", 372, -59, -9, 372, -47, 16, "minecraft:quartz_bricks")
fill("hall", 428, -59, -9, 428, -47, 16, "minecraft:quartz_bricks")
# 天花板与梁
fill("hall", 373, -48, -9, 427, -48, 15, "minecraft:dark_oak_planks")
for z in (-3, 3, 9, 15):
    fill("hall", 373, -49, z, 427, -49, z, "minecraft:stripped_dark_oak_wood")
# 天花板嵌灯（发光方块）
for x in (382, 400, 418):
    for z in (-6, 0, 6, 12):
        setb("hall", x, -48, z, "minecraft:sea_lantern")
# 前廊红柱（z=16）
front_cols = [374 + 6*k for k in range(10)]
for x in front_cols:
    setb("hall", x, -59, 16, "minecraft:chiseled_stone_bricks")
    setb("hall", x, -58, 16, "minecraft:gold_block")
    fill("hall", x, -57, 16, x, -50, 16, "minecraft:red_concrete")
# 前檐额枋
fill("hall", 372, -49, 16, 428, -49, 16, "minecraft:dark_oak_log")
# 入口牌匾底板
fill("hall", 394, -52, 16, 406, -50, 16, "minecraft:dark_oak_planks")
for (px,py) in [(394,-52),(406,-52),(394,-50),(406,-50),(400,-52),(400,-50)]:
    setb("hall", px, py, 16, "minecraft:gold_block")
# 牌匾字：悬浮文字实体，金色大字「瓷韵阁」居中挂在深色牌匾上
add("hall", 'summon minecraft:text_display 400.5 -51.3 17.06 {Rotation:[0f,0f],text:\'{"text":"瓷韵阁","color":"gold","bold":true}\',billboard:"fixed",alignment:"center",background:0,shadow:1b,see_through:0b,view_range:64.0f,transformation:{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],scale:[16f,16f,16f],right_rotation:[0f,0f,0f,1f]}}')
# 牌匾下沿补光（照亮木雕底板和两侧立柱）
for lx in (396, 400, 404):
    setb("hall", lx, -49, 18, "minecraft:light[level=15]")
# 前檐灯笼
for x in (376, 388, 412, 424):
    setb("hall", x, -48, 19, "minecraft:lantern[hanging=true]")
# 屋顶（层叠庑殿式）
roof_layers = [
    (-47, 367, 433, -15, 21),
    (-46, 369, 431, -13, 19),
    (-45, 371, 429, -11, 17),
    (-44, 373, 427, -9, 15),
    (-43, 376, 424, -7, 13),
    (-42, 379, 421, -5, 11),
    (-41, 382, 418, -3, 9),
    (-40, 385, 415, -1, 7),
    (-39, 389, 411, 1, 5),
    (-38, 393, 407, 2, 4),
]
for y,x1,x2,z1,z2 in roof_layers:
    fill("hall", x1, y, z1, x2, y, z2, "minecraft:deepslate_tiles")
# 屋檐包边（氧化铜绿）
fill("hall", 367, -47, -15, 433, -47, -15, "minecraft:waxed_oxidized_copper")
fill("hall", 367, -47, 21, 433, -47, 21, "minecraft:waxed_oxidized_copper")
fill("hall", 367, -47, -14, 367, -47, 20, "minecraft:waxed_oxidized_copper")
fill("hall", 433, -47, -14, 433, -47, 20, "minecraft:waxed_oxidized_copper")
# 屋脊 + 金饰
fill("hall", 388, -37, 3, 412, -37, 3, "minecraft:waxed_oxidized_copper")
setb("hall", 387, -37, 3, "minecraft:gold_block")
setb("hall", 413, -37, 3, "minecraft:gold_block")
setb("hall", 386, -36, 3, "minecraft:gold_block")
setb("hall", 414, -36, 3, "minecraft:gold_block")
setb("hall", 400, -36, 3, "minecraft:gold_block")
# 四角翘檐金饰 + 檐角灯
for (cx,cz) in [(367,-15),(433,-15),(367,21),(433,21)]:
    setb("hall", cx, -46, cz, "minecraft:waxed_oxidized_copper")
    setb("hall", cx, -48, cz, "minecraft:lantern[hanging=true]")
# 室内红毯与金边
fill("hall", 397, -59, -5, 403, -59, 15, "minecraft:red_carpet")
fill("hall", 396, -59, -5, 396, -59, 15, "minecraft:yellow_carpet")
fill("hall", 404, -59, -5, 404, -59, 15, "minecraft:yellow_carpet")
# 室内吊灯
for x in (388, 412):
    for z in (-2, 5, 12):
        setb("hall", x, -49, z, "minecraft:chain")
        setb("hall", x, -50, z, "minecraft:lantern[hanging=true]")

# 隐形摄影补光（minecraft:light 不可见、无碰撞，用于宣传片拍摄提亮）
for x in range(376, 427, 7):
    for z in range(-7, 16, 5):
        setb("hall", x, -54, z, "minecraft:light[level=15]")
        setb("hall", x, -50, z, "minecraft:light[level=15]")

# 入口与前廊补光
for x in range(376, 425, 8):
    setb("hall", x, -54, 19, "minecraft:light[level=15]")
for z in range(-7, 16, 5):
    for x in (374, 426):
        setb("hall", x, -54, z, "minecraft:light[level=15]")

# ---------------- gallery: 260 porcelain pieces ----------------
back_bays = [
    ("青瓷", "celadon", 0), ("汝窑天青", "ru", 1), ("哥窑开片", "ge", 2), ("钧窑窑变", "jun", 3),
    ("白瓷", None, None),
    ("青花瓷", "blue_white", 5), ("釉里红", "underglaze_red", 6), ("粉彩", "famille", 7), ("霁蓝釉", "jilan", 9),
]
west_bays = [("黑釉建盏", "jian", 4, 1), ("唐三彩", "sancai", 8, 7)]
east_bays = [("黄釉", "yellow_glaze", 10, 1), ("祭红釉", "jihong", 11, 7)]

# 后墙 9 龛，每龛 5 列 × 4 层 = 20 件
for k, (label, glaze, typ) in enumerate(back_bays):
    x0 = 375 + 6*k
    fill("gallery", x0, -59, -9, x0+4, -47, -9, "minecraft:blue_terracotta")
    for tier_row in range(4):
        y_ped = -59 + 2*tier_row
        y_obj = y_ped + 1
        for col in range(5):
            x = x0 + col
            shape = SHAPES[tier_row*5 + col]
            setb("gallery", x, y_ped, -8, "minecraft:smooth_quartz")
            setb("gallery", x, y_obj, -8, placed_block(glaze, shape))
    for y_obj in (-58, -56, -54, -52):
        setb("gallery", x0+2, y_obj, -7, "minecraft:light[level=15]")
# 后墙 10 根立柱
for k in range(10):
    x = 374 + 6*k
    setb("gallery", x, -59, -8, "minecraft:chiseled_quartz_block")
    fill("gallery", x, -58, -8, x, -49, -8, "minecraft:dark_oak_log")
    setb("gallery", x, -48, -8, "minecraft:gold_block")

# 两侧 2+2 龛（每龛 5 列沿 z 方向 × 4 层 = 20 件）
def build_side_bays(bays, side):
    for (label, glaze, typ, z0) in bays:
        if side == "west":
            bx, obj_x, back_x, facing = 373, 373, 372, "east"
            fill("gallery", back_x, -59, z0, back_x, -47, z0+4, "minecraft:blue_terracotta")
        else:
            bx, obj_x, back_x, facing = 472, 427, 428, "west"
            fill("gallery", back_x, -59, z0, back_x, -47, z0+4, "minecraft:blue_terracotta")
        for tier_row in range(4):
            y_ped = -59 + 2*tier_row
            y_obj = y_ped + 1
            for col in range(5):
                z = z0 + col
                shape = SHAPES[tier_row*5 + col]
                setb("gallery", obj_x, y_ped, z, "minecraft:smooth_quartz")
                setb("gallery", obj_x, y_obj, z, placed_block(glaze, shape))
        wall_sign("gallery", obj_x, -50, z0+2, facing, label)
        lx = 374 if side == "west" else 426
        for y_obj in (-58, -56, -54, -52):
            setb("gallery", lx, y_obj, z0+2, "minecraft:light[level=15]")

build_side_bays(west_bays, "west")
build_side_bays(east_bays, "east")
# 两侧立柱（z=0,6,12）
for z in (0, 6, 12):
    for x in (373, 427):
        setb("gallery", x, -59, z, "minecraft:chiseled_quartz_block")
        fill("gallery", x, -58, z, x, -49, z, "minecraft:dark_oak_log")
        setb("gallery", x, -48, z, "minecraft:gold_block")

# ---------------- workshop ----------------
# 地板 & 与主馆连接的连廊地面
fill("workshop", 436, -60, -8, 472, -60, 22, "minecraft:stone_bricks")
fill("workshop", 429, -60, 16, 435, -60, 20, "minecraft:polished_andesite")
fill("workshop", 436, -60, 8, 472, -60, 9, "minecraft:polished_andesite")

# 北侧展示墙（模具 / 湿坯 / 工具杂项 / 美食）
fill("workshop", 439, -59, -8, 469, -59, -8, "minecraft:chiseled_stone_bricks")
fill("workshop", 439, -58, -8, 469, -49, -8, "minecraft:dark_oak_planks")
fill("workshop", 439, -49, -8, 469, -49, -8, "minecraft:waxed_oxidized_copper")
# 模具 20
for i, shape in enumerate(SHAPES):
    frame_south("workshop", 440+i, -57, -8, f"cakecut:{shape}_mold")
# 湿坯 20
for i, shape in enumerate(SHAPES):
    frame_south("workshop", 440+i, -55, -8, f"cakecut:wet_{shape}_blank")
# 工具/杂项 20
misc_items = [
    "cakecut:cake_knife", "cakecut:cake_slice", "cakecut:ceramic_plate", "cakecut:plate_cake_slice",
    "cakecut:porcelain_codex", "cakecut:defective_plate", "cakecut:research_table", "cakecut:kiln_brick",
    "cakecut:kiln_core", "cakecut:ancient_kiln_brick", "cakecut:ancient_kiln_core", "cakecut:bellows",
    "cakecut:kaolin_clay_ball", "cakecut:red_clay_ball", "cakecut:zijin_clay_ball", "cakecut:qinghui_clay_ball",
    "cakecut:huangsha_clay_ball", "minecraft:clay_ball", "cakecut:porcelain_teapot_water", "cakecut:porcelain_cup_drink",
]
for i, it in enumerate(misc_items):
    frame_south("workshop", 440+i, -53, -8, it)
# 美食物品 6
food_items = [
    "cakecut:porcelain_cup_water", "cakecut:porcelain_cup_milk", "cakecut:porcelain_cup_drink",
    "cakecut:porcelain_bowl_food", "cakecut:porcelain_plate_food", "cakecut:porcelain_teapot_water",
]
for i, it in enumerate(food_items):
    frame_south("workshop", 440+i, -51, -8, it)
# 北墙告示牌
wall_sign("workshop", 465, -51, -7, "south", "烧窑工坊")
wall_sign("workshop", 464, -57, -7, "south", "器型模具")
wall_sign("workshop", 464, -55, -7, "south", "湿坯")
wall_sign("workshop", 464, -53, -7, "south", "工具·杂项")
wall_sign("workshop", 448, -51, -7, "south", "瓷器与美食")

# 东侧展示墙（釉料 / 瓷片 / 破损瓷器）
fill("workshop", 472, -59, -5, 472, -59, 7, "minecraft:chiseled_stone_bricks")
fill("workshop", 472, -58, -5, 472, -49, 7, "minecraft:dark_oak_planks")
fill("workshop", 472, -49, -5, 472, -49, 7, "minecraft:waxed_oxidized_copper")
glaze_items = [f"cakecut:{g}_glaze" for g in COLOR_ORDER] + ["cakecut:defective_plate"]
for i, it in enumerate(glaze_items):
    frame_west("workshop", 472, -56, -5+i, it)
shard_items = [f"cakecut:{g}_shard" for g in COLOR_ORDER] + ["cakecut:porcelain_codex"]
for i, it in enumerate(shard_items):
    frame_west("workshop", 472, -54, -5+i, it)
broken_items = ["cakecut:broken_porcelain_dish"] + [f"cakecut:broken_{g}_vase" for g in COLOR_ORDER]
for i, it in enumerate(broken_items):
    frame_west("workshop", 472, -52, -5+i, it)
wall_sign("workshop", 471, -50, 1, "west", "釉料·瓷片·残器")

# 南侧原料展示墙（5 色瓷土 + 原版粘土）
fill("workshop", 439, -59, 21, 464, -59, 21, "minecraft:chiseled_stone_bricks")
fill("workshop", 439, -58, 21, 464, -53, 21, "minecraft:dark_oak_planks")
fill("workshop", 439, -53, 21, 464, -53, 21, "minecraft:waxed_oxidized_copper")
clay_blocks = ["cakecut:kaolin_clay", "cakecut:red_clay", "cakecut:zijin_clay",
               "cakecut:qinghui_clay", "cakecut:huangsha_clay", "minecraft:clay"]
clay_balls = ["cakecut:kaolin_clay_ball", "cakecut:red_clay_ball", "cakecut:zijin_clay_ball",
              "cakecut:qinghui_clay_ball", "cakecut:huangsha_clay_ball", "minecraft:clay_ball"]
clay_xs = [441, 445, 449, 453, 457, 461]
for x, blk, ball in zip(clay_xs, clay_blocks, clay_balls):
    setb("workshop", x, -59, 19, "minecraft:chiseled_quartz_block")
    setb("workshop", x, -58, 19, blk)
    frame_north("workshop", x, -55, 21, ball)
wall_sign("workshop", 452, -53, 20, "north", "五色瓷土")

# 工坊木柱
for (px,pz) in [(436,-6),(436,8),(436,22),(472,-6),(472,8),(472,22)]:
    setb("workshop", px, -59, pz, "minecraft:chiseled_stone_bricks")
    fill("workshop", px, -58, pz, px, -50, pz, "minecraft:dark_oak_log")
# 工坊屋顶
work_roof = [
    (-49, 433, 475, -11, 25),
    (-48, 436, 472, -8, 22),
    (-47, 440, 468, -4, 18),
    (-46, 444, 464, 0, 14),
    (-45, 448, 460, 4, 10),
    (-44, 450, 458, 6, 8),
]
for y,x1,x2,z1,z2 in work_roof:
    fill("workshop", x1, y, z1, x2, y, z2, "minecraft:deepslate_tiles")
fill("workshop", 450, -43, 7, 458, -43, 7, "minecraft:waxed_oxidized_copper")
setb("workshop", 449, -43, 7, "minecraft:gold_block")
setb("workshop", 459, -43, 7, "minecraft:gold_block")
setb("workshop", 454, -42, 7, "minecraft:gold_block")
# 天花横梁 & 嵌灯
for z in (-6, 8, 22):
    fill("workshop", 436, -50, z, 472, -50, z, "minecraft:dark_oak_log")
for (lx,lz) in [(444,2),(464,2),(444,14),(464,14)]:
    setb("workshop", lx, -49, lz, "minecraft:sea_lantern")
# 吊灯
for (lx,lz) in [(446,11),(462,11),(454,0),(454,15)]:
    setb("workshop", lx, -50, lz, "minecraft:chain")
    setb("workshop", lx, -51, lz, "minecraft:lantern[hanging=true]")

# 隐形摄影补光（工坊整体 + 三面展墙前）
for x in range(440, 469, 4):
    for z in range(-5, 22, 4):
        setb("workshop", x, -55, z, "minecraft:light[level=15]")
        setb("workshop", x, -50, z, "minecraft:light[level=15]")
for x in range(440, 469, 4):
    for y in (-56, -54, -52):
        setb("workshop", x, y, -6, "minecraft:light[level=15]")
for z in range(-5, 8, 2):
    for y in (-56, -54, -52):
        setb("workshop", 470, y, z, "minecraft:light[level=15]")
for x in range(441, 462, 4):
    for y in (-56, -54):
        setb("workshop", x, y, 20, "minecraft:light[level=15]")

# 现代瓷窑（3×3×3，窑口朝南）
def build_kiln(cx, yc, cz, brick_id, core_id, embedded_ancient=False):
    for dy in range(3):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                x, y, z = cx+dx, yc+dy, cz+dz
                if dx == 0 and dz == 0 and dy == 0:
                    continue
                if dx == 0 and dz == 0 and dy == 1:
                    setb("workshop", x, y, z, "minecraft:air")
                    continue
                if dy == 0 and dx == 0 and dz == 1:
                    setb("workshop", x, y, z, "minecraft:air")
                    continue
                if embedded_ancient and dy == 1 and dx == -1 and dz == 0:
                    setb("workshop", x, y, z, "cakecut:bellows[facing=east]")
                    continue
                setb("workshop", x, y, z, brick_id)
    setb("workshop", cx, yc, cz, core_id)
    setb("workshop", cx, yc+1, cz+2, "minecraft:light[level=15]")

build_kiln(447, -59, 2, "cakecut:kiln_brick", "cakecut:kiln_core[lit=true]")
build_kiln(459, -59, 2, "cakecut:kiln_brick", "cakecut:kiln_core[lit=true]")
# 窑旁独立风箱
setb("workshop", 445, -59, 2, "cakecut:bellows[facing=east]")
setb("workshop", 457, -59, 2, "cakecut:bellows[facing=east]")
# 研究台
setb("workshop", 442, -59, 6, "cakecut:research_table")

# 一桌瓷盘/瓷杯/蛋糕切片实景
fill("workshop", 460, -59, 14, 466, -59, 17, "minecraft:smooth_quartz")
table_items = [
    (461, -58, 15, "cakecut:placed_plate_cake_slice"),
    (463, -58, 15, "cakecut:placed_plate_food"),
    (465, -58, 15, "cakecut:placed_bowl_food"),
    (461, -58, 16, "cakecut:placed_cup_water"),
    (463, -58, 16, "cakecut:placed_cup_milk"),
    (465, -58, 16, "cakecut:placed_cup_drink[flavor=0]"),
    (460, -58, 17, "cakecut:placed_cup_drink[flavor=1]"),
    (461, -58, 17, "cakecut:placed_cup_drink[flavor=2]"),
    (462, -58, 17, "cakecut:placed_cup_drink[flavor=3]"),
    (463, -58, 17, "cakecut:placed_cup_drink[flavor=4]"),
    (465, -58, 17, "cakecut:placed_porcelain_teapot"),
]
for x,y,z,b in table_items:
    setb("workshop", x, y, z, b)
# 美食桌上方小牌
wall_sign("workshop", 463, -55, 18, "north", "一席瓷宴", "black") # 需要背靠实块，稍后修正？先拆掉（无背块）——改为立牌见下

# ---------------- ancient ruins ----------------
fill("ruins", 324, -60, -8, 362, -60, 28, "minecraft:coarse_dirt")
fill("ruins", 327, -60, -7, 345, -60, 16, "minecraft:moss_block")
# 通往广场的遗迹小径
fill("ruins", 346, -60, 18, 362, -60, 21, "minecraft:stone_bricks")
fill("ruins", 346, -60, 18, 362, -60, 18, "minecraft:mossy_stone_bricks")
fill("ruins", 346, -60, 21, 362, -60, 21, "minecraft:mossy_stone_bricks")
fill("ruins", 363, -60, 18, 365, -60, 21, "minecraft:polished_andesite")
# 窑基平台 5×5
fill("ruins", 338, -60, 2, 342, -60, 6, "minecraft:stone_bricks")
fill("ruins", 338, -60, 2, 342, -60, 2, "minecraft:chiseled_stone_bricks")
# 地面随机苔石/碎石
rng = random.Random(20261230)
ground_pool = ["moss_block", "mossy_stone_bricks", "stone_bricks", "cracked_stone_bricks", "gravel"]
for x in range(327, 346):
    for z in range(-7, 17):
        if 338 <= x <= 342 and 2 <= z <= 6:
            continue
        r = rng.random()
        if r < 0.24:
            blk = rng.choice(ground_pool)
            setb("ruins", x, -60, z, f"minecraft:{blk}")
# 西侧背景展示墙（朝东）
fill("ruins", 325, -59, 7, 325, -59, 25, "minecraft:chiseled_stone_bricks")
fill("ruins", 325, -58, 7, 325, -49, 25, "minecraft:dark_oak_planks")
fill("ruins", 325, -49, 7, 325, -49, 25, "minecraft:waxed_oxidized_copper")
ruin_row1 = [
    "cakecut:ancient_kiln_core", "cakecut:ancient_kiln_brick", "cakecut:bellows",
    "cakecut:kiln_core", "cakecut:kiln_brick", "cakecut:research_table", "cakecut:porcelain_codex",
    "cakecut:ceramic_plate", "cakecut:cake_knife", "cakecut:cake_slice", "cakecut:plate_cake_slice",
    "cakecut:porcelain_teapot_water", "cakecut:porcelain_plate_food",
]
for i, it in enumerate(ruin_row1):
    frame_east("ruins", 325, -56, 9+i, it)
ruin_row2 = [f"cakecut:{g}_shard" for g in COLOR_ORDER] + ["cakecut:defective_plate"]
for i, it in enumerate(ruin_row2):
    frame_east("ruins", 325, -54, 9+i, it)
ruin_row3 = ["cakecut:broken_porcelain_dish"] + [f"cakecut:broken_{g}_vase" for g in COLOR_ORDER]
for i, it in enumerate(ruin_row3):
    frame_east("ruins", 325, -52, 9+i, it)
wall_sign("ruins", 326, -50, 15, "east", "古窑遗迹")

# 古代窑炉（3×3×3，中层西侧嵌风箱，窑口朝南）
def build_ancient_kiln(cx, yc, cz):
    brick_id = "cakecut:ancient_kiln_brick"
    for dy in range(3):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                x, y, z = cx+dx, yc+dy, cz+dz
                if dx == 0 and dz == 0 and dy == 0:
                    continue
                if dx == 0 and dz == 0 and dy == 1:
                    setb("ruins", x, y, z, "minecraft:air")
                    continue
                if dy == 0 and dx == 0 and dz == 1:
                    setb("ruins", x, y, z, "minecraft:air")
                    continue
                if dy == 1 and dx == -1 and dz == 0:
                    setb("ruins", x, y, z, "cakecut:bellows[facing=east]")
                    continue
                setb("ruins", x, y, z, brick_id)
    setb("ruins", cx, yc, cz, "cakecut:ancient_kiln_core[lit=true]")
    setb("ruins", cx, yc+1, cz+2, "minecraft:light[level=15]")

build_ancient_kiln(340, -59, 4)

# 残垣断壁：北墙 z=-4, x=330..344
north_h = [3,4,2,0,1,3,4,3,2,0,2,3,1,0,2]
mats = ["mossy_stone_bricks", "cracked_stone_bricks", "stone_bricks", "ancient_kiln_brick", "mossy_stone_bricks"]
for i, h in enumerate(north_h):
    x = 330 + i
    for j in range(h):
        setb("ruins", x, -59+j, -4, "minecraft:" + (mats[(i+j) % len(mats)] if mats[(i+j)%len(mats)] != "ancient_kiln_brick" else "mossy_stone_bricks"))
    if h > 0:
        setb("ruins", x, -59+h, -4, "minecraft:moss_carpet")
# 西墙 x=329, z=-3..10
west_h = [3,2,0,1,3,4,3,1,0,2,3,2,0,1]
for i, h in enumerate(west_h):
    z = -3 + i
    for j in range(h):
        m = mats[(i*2+j) % len(mats)]
        if m == "ancient_kiln_brick": m = "mossy_stone_bricks"
        setb("ruins", 329, -59+j, z, "minecraft:" + m)
    if h > 0:
        setb("ruins", 329, -59+h, z, "minecraft:moss_carpet")
# 断柱
for (px,pz,ph) in [(349,0,4),(353,10,3),(332,12,3)]:
    setb("ruins", px, -59, pz, "minecraft:chiseled_stone_bricks")
    for j in range(1, ph):
        setb("ruins", px, -59+j, pz, "minecraft:cracked_stone_bricks" if j == ph-1 else "minecraft:stone_bricks")
    setb("ruins", px, -59+ph, pz, "minecraft:moss_carpet")
# 散落古窑砖
for (px,py,pz) in [(333,-59,6),(334,-59,7),(335,-59,7),(335,-58,7),(344,-59,8),(345,-59,9),(330,-59,8),(350,-59,12)]:
    setb("ruins", px, py, pz, "cakecut:ancient_kiln_brick" if (px+py+pz)%2==0 else "minecraft:mossy_stone_bricks")
# 灌木（杜鹃叶丛，persistent 防凋零）
def bush(fn, x, z, h=2, flowering=True, ground_y=-59):
    for dx in (0,1):
        for dz in (0,1):
            for dy in range(h):
                if dx==1 and dz==1 and dy==h-1:
                    continue
                blk = "minecraft:flowering_azalea_leaves[persistent=true]" if (flowering and (dx+dz+dy)%2==0) else "minecraft:azalea_leaves[persistent=true]"
                setb(fn, x+dx, ground_y+dy, z+dz, blk)

bush("ruins", 327, -6, 2, True)
bush("ruins", 355, -5, 2, True)
bush("ruins", 356, 12, 2, True)
# 遗迹灯柱
for (lx,lz) in [(346,12),(334,17)]:
    setb("ruins", lx, -59, lz, "minecraft:stone_brick_wall")
    setb("ruins", lx, -58, lz, "minecraft:stone_brick_wall")
    setb("ruins", lx, -57, lz, "minecraft:lantern[hanging=false]")

# ---------------- courtyard / plaza ----------------
# 前院大广场（顶面与主馆台基齐平 y=-59）
fill("courtyard", 350, -60, 21, 450, -60, 56, "minecraft:stone_bricks")
# 广场外圈雕纹石砖边
fill("courtyard", 350, -60, 21, 450, -60, 21, "minecraft:chiseled_stone_bricks")
fill("courtyard", 350, -60, 56, 450, -60, 56, "minecraft:chiseled_stone_bricks")
fill("courtyard", 350, -60, 22, 350, -60, 55, "minecraft:chiseled_stone_bricks")
fill("courtyard", 450, -60, 22, 450, -60, 55, "minecraft:chiseled_stone_bricks")
# 中轴铺装
fill("courtyard", 390, -60, 22, 410, -60, 32, "minecraft:polished_andesite")
fill("courtyard", 389, -60, 22, 389, -60, 32, "minecraft:smooth_quartz")
fill("courtyard", 411, -60, 22, 411, -60, 32, "minecraft:smooth_quartz")
fill("courtyard", 390, -60, 47, 410, -60, 56, "minecraft:polished_andesite")
fill("courtyard", 389, -60, 47, 389, -60, 56, "minecraft:smooth_quartz")
fill("courtyard", 411, -60, 47, 411, -60, 56, "minecraft:smooth_quartz")
# 广场南入口主路（与广场顶面齐平）
fill("courtyard", 392, -60, 57, 408, -60, 64, "minecraft:polished_andesite")
fill("courtyard", 391, -60, 57, 391, -60, 64, "minecraft:smooth_quartz")
fill("courtyard", 409, -60, 57, 409, -60, 64, "minecraft:smooth_quartz")
# 水池外圈抛光安山岩
fill("courtyard", 383, -60, 31, 417, -60, 48, "minecraft:polished_andesite")
# 水池外沿（2 格宽雕纹石英）
fill("courtyard", 386, -60, 34, 414, -60, 46, "minecraft:polished_andesite")
fill("courtyard", 386, -60, 34, 414, -60, 35, "minecraft:chiseled_quartz_block")
fill("courtyard", 386, -60, 45, 414, -60, 46, "minecraft:chiseled_quartz_block")
fill("courtyard", 386, -60, 36, 387, -60, 44, "minecraft:chiseled_quartz_block")
fill("courtyard", 413, -60, 36, 414, -60, 44, "minecraft:chiseled_quartz_block")
# 池沿半砖压顶
fill("courtyard", 386, -59, 34, 414, -59, 34, "minecraft:smooth_quartz_slab[type=bottom]")
fill("courtyard", 386, -59, 46, 414, -59, 46, "minecraft:smooth_quartz_slab[type=bottom]")
fill("courtyard", 386, -59, 35, 386, -59, 45, "minecraft:smooth_quartz_slab[type=bottom]")
fill("courtyard", 414, -59, 35, 414, -59, 45, "minecraft:smooth_quartz_slab[type=bottom]")
# 池底与发光海晶灯
fill("courtyard", 388, -61, 36, 412, -61, 44, "minecraft:blue_terracotta")
for sx in (390, 396, 402, 408):
    for sz in (38, 42):
        setb("courtyard", sx, -61, sz, "minecraft:sea_lantern")
# 池水
fill("courtyard", 388, -60, 36, 412, -60, 44, "minecraft:water")
# 池中三座海底灯基座 + 大瓷瓶
for (px, gtype) in [(392, 9), (400, 5), (408, 11)]:
    setb("courtyard", px, -60, 40, "minecraft:sea_lantern")
    setb("courtyard", px, -59, 40, "minecraft:smooth_quartz")
    setb("courtyard", px, -58, 40, "minecraft:smooth_quartz")
    setb("courtyard", px, -57, 40, f"cakecut:colored_placed_vase[type={gtype}]")
# 睡莲
for (lx,lz) in [(390,37),(398,37),(405,37),(410,37),(394,43),(404,43),(410,43)]:
    setb("courtyard", lx, -59, lz, "minecraft:lily_pad")

# 广场入口两侧大瓷瓶立柱
for (px, gtype) in [(384, 5), (416, 11)]:
    setb("courtyard", px, -59, 24, "minecraft:smooth_quartz")
    setb("courtyard", px, -58, 24, "minecraft:smooth_quartz")
    setb("courtyard", px, -57, 24, f"cakecut:colored_placed_vase[type={gtype}]")
# 灯柱
lamp_posts = [(354,28),(354,36),(354,44),(354,52),(446,28),(446,36),(446,44),(446,52),
              (382,33),(418,33),(382,47),(418,47)]
for (lx,lz) in lamp_posts:
    setb("courtyard", lx, -59, lz, "minecraft:stone_brick_wall")
    setb("courtyard", lx, -58, lz, "minecraft:stone_brick_wall")
    setb("courtyard", lx, -57, lz, "minecraft:lantern[hanging=false]")

# 樱花树（广场南侧两棵）
def cherry_tree(fn, x, z):
    fill(fn, x, -60, z, x, -56, z, "minecraft:cherry_log")
    for y in (-55, -54):
        fill(fn, x-2, y, z-2, x+2, y, z+2, "minecraft:cherry_leaves[persistent=true]")
        for (cx,cz) in [(x-2,z-2),(x-2,z+2),(x+2,z-2),(x+2,z+2)]:
            setb(fn, cx, y, cz, "minecraft:air")
    fill(fn, x-1, -53, z-1, x+1, -53, z+1, "minecraft:cherry_leaves[persistent=true]")
    fill(fn, x-1, -52, z-1, x+1, -52, z+1, "minecraft:cherry_leaves[persistent=true]")
    # 地面少量落樱
    for (px,pz) in [(x-1,z+2),(x+1,z+2),(x,z+3)]:
        setb(fn, px, -60, pz, "minecraft:pink_petals")

# 树在广场外侧草地，地面 y=-59 起
cherry_tree("courtyard", 344, 51)
cherry_tree("courtyard", 456, 51)
# 主馆前台阶两侧灌木
bush("courtyard", 366, 18, 2, True, ground_y=-59)
bush("courtyard", 430, 18, 2, True, ground_y=-59)
# 广场四角花丛
bush("courtyard", 352, 23, 1, True, ground_y=-59)
bush("courtyard", 447, 23, 1, True, ground_y=-59)
bush("courtyard", 352, 53, 1, True, ground_y=-59)
bush("courtyard", 445, 53, 1, True, ground_y=-59)

# 前院与古窑遗迹隐形补光
for x in range(356, 445, 8):
    for z in range(23, 57, 7):
        if 384 <= x <= 416 and 32 <= z <= 48:
            continue
        setb("courtyard", x, -54, z, "minecraft:light[level=15]")
for x in range(328, 361, 8):
    for z in range(-4, 25, 7):
        setb("ruins", x, -54, z, "minecraft:light[level=15]")

# 修正：工坊“一席瓷宴”小牌需要背块，改为在美食桌上方做立牌（暗橡木柱 + 告示牌）
# 下面把原来无背块的 wall_sign 移除，换成带背柱的告示牌
funcs["workshop"] = [c for c in funcs["workshop"] if "一席瓷宴" not in c]
setb("workshop", 463, -59, 18, "minecraft:dark_oak_log")
setb("workshop", 463, -58, 18, "minecraft:dark_oak_log")
setb("workshop", 463, -57, 18, "minecraft:dark_oak_log")
# 告示牌挂在背柱南面 -> 面朝南在 z=18 的南侧 z=19？但桌在 z14-17，北面可见。放背柱北侧 z=17，朝北。
wall_sign("workshop", 463, -57, 19, "south", "一席瓷宴", "black")

# ---------------- verify（验收自检：统计 260 件摆放瓷器 + 窑炉点燃状态） ----------------
v = "verify"
add(v, "scoreboard objectives add cc_verify dummy")
add(v, "scoreboard players set #placed cc_verify 0")
def check_placed(x,y,z,b):
    add(v, f"execute if block {x} {y} {z} {b} run scoreboard players add #placed cc_verify 1")
for k, (label, glaze, typ) in enumerate(back_bays):
    x0 = 375 + 6*k
    for tier_row in range(4):
        y_obj = -59 + 2*tier_row + 1
        for col in range(5):
            shape = SHAPES[tier_row*5 + col]
            check_placed(x0+col, y_obj, -8, placed_block(glaze, shape))
for z0, glaze in [(1,"jian"),(7,"sancai")]:
    for tier_row in range(4):
        y_obj = -59 + 2*tier_row + 1
        for col in range(5):
            check_placed(373, y_obj, z0+col, placed_block(glaze, SHAPES[tier_row*5+col]))
for z0, glaze in [(1,"yellow_glaze"),(7,"jihong")]:
    for tier_row in range(4):
        y_obj = -59 + 2*tier_row + 1
        for col in range(5):
            check_placed(427, y_obj, z0+col, placed_block(glaze, SHAPES[tier_row*5+col]))
add(v, 'tellraw @s [{"text":"瓷器摆放校验：","color":"gold"},{"score":{"name":"#placed","objective":"cc_verify"},"color":"green"},{"text":" / 260","color":"white"}]')
add(v, "execute if block 447 -59 2 cakecut:kiln_core[lit=true] run tellraw @s {\"text\":\"现代瓷窑1 已点燃(成型)\",\"color\":\"green\"}")
add(v, "execute if block 459 -59 2 cakecut:kiln_core[lit=true] run tellraw @s {\"text\":\"现代瓷窑2 已点燃(成型)\",\"color\":\"green\"}")
add(v, "execute if block 340 -59 4 cakecut:ancient_kiln_core[lit=true] run tellraw @s {\"text\":\"古窑 已点燃(成型)\",\"color\":\"green\"}")
add(v, "execute if block 339 -58 4 cakecut:bellows[facing=east] run tellraw @s {\"text\":\"古窑风箱 就位\",\"color\":\"green\"}")

# ---------------- main entry ----------------
funcs["showcase_build"] = [
    "kill @e[type=minecraft:text_display,x=315,y=-65,z=-35,dx=164,dy=45,dz=104]",
    "kill @e[type=minecraft:item_frame,x=315,y=-65,z=-35,dx=164,dy=45,dz=104]",
    "function cakecut:clear",
    "function cakecut:hall",
    "function cakecut:gallery",
    "function cakecut:workshop",
    "function cakecut:ruins",
    "function cakecut:courtyard",
    "weather clear",
    "time set 1000",
    "gamerule doMobSpawning false",
    "gamerule doPatrolSpawning false",
    "gamerule doTraderSpawning false",
    "gamerule sendCommandFeedback false",
    "tp @s 400.5 -59 50.5 180 0",
    "tellraw @s {\"text\":\"瓷韵阁展示馆已建成：主馆 260 件瓷器 + 烧窑工坊 + 古窑遗迹 + 前院\",\"color\":\"gold\"}",
]

# 写包
if os.path.exists(BASE):
    shutil.rmtree(BASE)
os.makedirs(os.path.join(PACK, 'data', 'cakecut', 'function'), exist_ok=True)
with open(os.path.join(PACK, 'pack.mcmeta'), 'w', encoding='utf-8') as f:
    json.dump({"pack": {"pack_format": 48, "description": "陶瓷工艺 · 瓷韵阁展示馆"}}, f, ensure_ascii=False)
for name, lines in funcs.items():
    with open(os.path.join(PACK, 'data', 'cakecut', 'function', name + '.mcfunction'), 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines) + '\n')
zip_path = os.path.join(BASE, 'porcelain_showcase.zip')
with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as z:
    for root, dirs, files in os.walk(PACK):
        for fn in files:
            full = os.path.join(root, fn)
            z.write(full, os.path.relpath(full, PACK))
print('functions:', {k: len(v) for k, v in funcs.items()})
print('zip:', zip_path, os.path.getsize(zip_path))
