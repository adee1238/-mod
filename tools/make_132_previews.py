#!/usr/bin/env python3
"""Compose 1.32.0 fix previews: muted Tang sancai glaze + hollow inkstone model."""
from __future__ import annotations
import sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
from render_placed_preview import render_model  # noqa: E402
from make_placed_previews import (OUT, gradient_bg, card, center_text, header, font,  # noqa: E402
                                  paste_with_shadow, TEXT, MUTED, ACCENT)

SANCAI_OLD = "/tmp/cakecut_sancai_orig"
INKSTONE_OLD = "/tmp/cakecut_inkstone_orig"
_cache = {}

def render_cached(model, size, tex_dir=None, model_dir=None):
    key = (model, size, tex_dir, model_dir)
    if key not in _cache:
        _cache[key] = render_model(model, size_out=size, ss=2, tex_dir=tex_dir, model_dir=model_dir)
    return _cache[key]

def make_compare_sheet(title, subtitle, items, filename, old_tex=None, old_model=None):
    W, H = 1560, 784
    img = gradient_bg(W, H)
    draw = ImageDraw.Draw(img)
    header(img, draw, title, subtitle)
    cw, ch = 480, 306
    gx, gy = 24, 20
    x0, y0 = (W - (3 * cw + 2 * gx)) // 2, 122
    for i, (name, sub, model) in enumerate(items):
        cx0 = x0 + (i % 3) * (cw + gx)
        cy0 = y0 + (i // 3) * (ch + gy)
        card(draw, [cx0, cy0, cx0 + cw, cy0 + ch])
        draw.text((cx0 + 20, cy0 + 12), name, font=font(23, True), fill=TEXT)
        lcx, rcx = cx0 + 130, cx0 + 350
        center_text(draw, lcx, cy0 + 48, "改前 1.31", font(17), MUTED)
        center_text(draw, rcx, cy0 + 48, "改后 1.32", font(17), ACCENT)
        ay = cy0 + 150
        draw.line([cx0 + 226, ay, cx0 + 250, ay], fill=MUTED, width=2)
        draw.polygon([(cx0 + 256, ay), (cx0 + 246, ay - 6), (cx0 + 246, ay + 6)], fill=MUTED)
        old = render_cached(model, 198, old_tex, old_model)
        new = render_cached(model, 198, None, None)
        paste_with_shadow(img, old, lcx - 99, cy0 + 68, 90)
        paste_with_shadow(img, new, rcx - 99, cy0 + 68, 100)
        center_text(draw, cx0 + cw / 2, cy0 + ch - 32, sub, font(17), MUTED)
    img.convert("RGB").save(OUT / filename, quality=95)

def main():
    sancai_items = [
        ("唐三彩茶壶", "茶壶 · 12 色平涂绿釉 + 蜜黄釉身", "colored_placed_teapot_sancai"),
        ("唐三彩花瓶", "花瓶 · 去掉多色块拼接与高饱和亮黄", "colored_placed_vase_sancai"),
        ("唐三彩香炉", "香炉 · 鼠尾草绿上釉 / 奶油分期线 / 琥珀底", "colored_placed_censer_sancai"),
        ("唐三彩瓷罐", "瓷罐 · 过渡色由 200+ 精简为 12 色", "colored_placed_jar_sancai"),
        ("唐三彩绣墩", "绣墩 · 绿釉帽 + 蜜黄主体", "colored_placed_garden_stool_sancai"),
        ("唐三彩瓷盘", "瓷盘 · 去掉棋盘格碎花，改绿釉池心 + 蜜黄盘面", "colored_placed_plate_sancai"),
    ]
    make_compare_sheet(
        "唐三彩摆放效果优化（1.32）",
        "颜色太多、太鲜艳 → 统一为低饱和的 12 色平涂：鼠尾草绿釉 + 奶油分期线 + 蜜黄 / 琥珀釉身 · 离线等距渲染预览",
        sancai_items, "13_sancai_132.png", old_tex=SANCAI_OLD)

    ink_items = [
        ("白瓷砚台", "砚台 · 底座 + 四周砚沿，中间下沉 1.2 像素研墨池", "placed_porcelain_inkstone"),
        ("唐三彩砚台", "唐三彩 · 砚台 · 13 种釉色模型同步更新", "colored_placed_inkstone_sancai"),
        ("青花瓷砚台", "青花 · 砚台 · 外轮廓尺寸与碰撞箱保持不变", "colored_placed_inkstone_blue_white"),
        ("霁蓝砚台", "霁蓝 · 砚台 · 池壁可接收游戏内环境光遮蔽", "colored_placed_inkstone_jilan"),
        ("建盏砚台", "建盏 · 砚台", "colored_placed_inkstone_jian"),
        ("粉彩砚台", "粉彩 · 砚台", "colored_placed_inkstone_famille"),
    ]
    make_compare_sheet(
        "砚台摆放模型：中间挖出研墨池（1.32）",
        "改前是实心薄板 → 改后为底座 + 四周凸起砚沿，中间留出下沉的研墨池，更像磨墨用的砚台 · 离线等距渲染预览",
        ink_items, "14_inkstone_132.png", old_model=INKSTONE_OLD)
    print("1.32 previews written")

if __name__ == "__main__":
    main()
