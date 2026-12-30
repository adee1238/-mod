#!/usr/bin/env python3
"""1.37.0: 瓷枕摆放模型去重叠修复（白瓷 + 12 种彩瓷，共 13 个模型）。

旧模型 5 个 cuboid 彼此穿插（主体与左右扶手、中间枕面重叠 0.5 像素），
且上下表面共面，游戏里会 z-fighting 闪烁/出现分层错乱。
这里把 5 块改写成 7 块互不重叠、正好拼出同一外轮廓的 cuboid：
底部台座 + 主体 + 左右侧翼 + 左右扶手 + 中间枕面。
所有面的贴图坐标沿用原来的整面 0..16 映射，造型与贴图观感不变。
"""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent
BLOCK = ROOT / "src/main/resources/assets/cakecut/models/block"
NAMES = ["placed_porcelain_pillow"] + [f"colored_placed_pillow_{g}" for g in [
    "blue_white", "celadon", "famille", "ge", "jian", "jihong", "jilan",
    "jun", "ru", "sancai", "underglaze_red", "yellow_glaze"]]

# 7 块无重叠几何，精确并集 = 旧 5 块并集（x 1.5..14.5, y 0..6.5, z 4.5..11.5，底座略宽）
BOXES = [
    ([2, 0, 4], [14, 1, 12]),          # 底座
    ([2.5, 1, 4.5], [13.5, 4.5, 11.5]),  # 主体
    ([1.5, 4, 4.5], [2.5, 4.5, 11.5]),   # 左侧翼（扶手向下包到主体侧面）
    ([13.5, 4, 4.5], [14.5, 4.5, 11.5]), # 右侧翼
    ([1.5, 4.5, 4.5], [4, 6, 11.5]),     # 左扶手
    ([12, 4.5, 4.5], [14.5, 6.5, 11.5]), # 右扶手
    ([4, 4.5, 5], [12, 5, 11]),          # 中间枕面
]

def overlaps(a, b):
    return all(max(a[0][i], b[0][i]) < min(a[1][i], b[1][i]) for i in range(3))

def main():
    for i, a in enumerate(BOXES):
        for b in BOXES[i+1:]:
            assert not overlaps(a, b), (a, b)
    for name in NAMES:
        p = BLOCK / f"{name}.json"
        d = json.loads(p.read_text())
        old = d["elements"]
        # 取旧模型中通用的六面定义（所有面 uv [0,0,16,16]、texture #porcelain）
        face_tpl = old[0]["faces"]
        assert set(old[0]["faces"]) == {"down", "up", "north", "south", "west", "east"}
        d["elements"] = [
            {"from": list(f), "to": list(t), "faces": json.loads(json.dumps(face_tpl))}
            for f, t in BOXES
        ]
        p.write_text(json.dumps(d, ensure_ascii=False))
        print("fixed", p.name, len(old), "->", len(d["elements"]), "cuboids")

if __name__ == "__main__":
    main()
