#!/usr/bin/env python3
"""1.33.0: fix placed cup / teapot handles.

- Remove overlapping coplanar cuboids (z-fighting at handle corners).
- Rebuild handle cuboids as clean non-overlapping C shapes touching exactly at x planes.
- Re-map handle / spout UVs so the glaze colour follows the vessel body's vertical
  gradient instead of repeating a squashed full texture on every tiny face.
"""
from __future__ import annotations
import json, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "src/main/resources/assets/cakecut/models/block"
BACKUP = Path("/tmp/cakecut_handle_before")

FACES = ("down", "up", "north", "south", "west", "east")

def tex_of(d):
    return d.get("textures", {}).get("porcelain", "cakecut:block/porcelain_white")

def face(tex, uv):
    return {f: {"uv": uv, "texture": "#porcelain"} for f in FACES}

def band_uv(y0, y1, top_y, bottom_y):
    """Vertical texture band matching the vessel body's v=(top_y-y)/(top_y-bottom_y)*16."""
    def v(y):
        return (top_y - y) / (top_y - bottom_y) * 16.0
    vt, vb = sorted((v(y1), v(y0)))
    return round(vt, 3), round(vb, 3)

def el(x0, y0, z0, x1, y1, z1, tex, top_y, bottom_y, ux0, ux1):
    vt, vb = band_uv(y0, y1, top_y, bottom_y)
    def ux(x):
        return round((x - ux0) / (ux1 - ux0) * 16.0, 3)
    u0, u1 = ux(x0), ux(x1)
    # north/south faces: u follows the handle's x span so the glaze pattern is
    # continuous across arm -> outer bar joints; v follows the body's vertical gradient
    ns = face(tex, [u0, vt, u1, vb])
    # east/west faces: narrow middle slice of texture, same vertical gradient
    ew = face(tex, [6, vt, 10, vb])
    # up/down faces: narrow vertical slice at that height, u follows x span
    vm = (vt + vb) / 2.0
    fv0 = round(max(0.0, vm - 0.6), 3)
    fv1 = round(min(16.0, vm + 0.6), 3)
    flat = face(tex, [u0, fv0, u1, fv1])
    faces = {}
    for f in FACES:
        if f in ("up", "down"):
            faces[f] = flat[f]
        elif f in ("north", "south"):
            faces[f] = ns[f]
        else:
            faces[f] = ew[f]
    return {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": faces}

def rewrite(name, handler):
    p = MODELS / f"{name}.json"
    d = json.loads(p.read_text(encoding="utf-8"))
    BACKUP.mkdir(parents=True, exist_ok=True)
    if not (BACKUP / p.name).exists():
        shutil.copy2(p, BACKUP / p.name)
    handler(d)
    p.write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

def fix_cup(d):
    els = d["elements"]
    assert len(els) in (9, 10)
    tex = tex_of(d)
    # cup wall runs y 2..9; body face maps full texture to that height
    els[6] = el(10.9, 6.5, 7.4, 12.0, 7.5, 8.6, tex, 9.0, 2.0, 10.9, 13.2)  # upper arm
    els[7] = el(10.9, 3.0, 7.4, 12.0, 4.0, 8.6, tex, 9.0, 2.0, 10.9, 13.2)  # lower arm
    els[8] = el(12.0, 3.0, 7.4, 13.2, 7.5, 8.6, tex, 9.0, 2.0, 10.9, 13.2)  # outer vertical

def fix_teapot(d):
    els = d["elements"]
    assert len(els) == 9
    tex = tex_of(d)
    # body runs y 1..8; body wall maps full texture to that height
    els[4] = el(1.0, 2.8, 7.2, 2.2, 6.8, 8.8, tex, 8.0, 1.0, 1.0, 4.1)   # outer vertical
    els[5] = el(2.2, 5.2, 7.2, 4.1, 6.8, 8.8, tex, 8.0, 1.0, 1.0, 4.1)   # upper arm
    els[6] = el(2.2, 2.8, 7.2, 4.1, 4.2, 8.8, tex, 8.0, 1.0, 1.0, 4.1)   # lower arm
    # spout: remap vertical gradient, keep geometry
    els[7] = el(12.0, 5.2, 7.2, 13.5, 6.8, 8.8, tex, 8.0, 1.0, 12.0, 14.5)
    els[8] = el(13.5, 6.2, 7.2, 14.5, 7.6, 8.8, tex, 8.0, 1.0, 12.0, 14.5)

def main():
    cups = ["placed_porcelain_cup"] + [f"colored_placed_cup_{t}" for t in
            ["celadon", "ru", "ge", "jun", "jian", "blue_white", "underglaze_red",
             "famille", "sancai", "jilan", "yellow_glaze", "jihong"]]
    cups += ["placed_cup_water", "placed_cup_milk",
             "placed_cup_drink_apple_cider", "placed_cup_drink_glow_berry_custard",
             "placed_cup_drink_hot_cocoa", "placed_cup_drink_melon_juice",
             "placed_cup_drink_milk_bottle"]
    teapots = ["placed_porcelain_teapot"] + [f"colored_placed_teapot_{t}" for t in
            ["celadon", "ru", "ge", "jun", "jian", "blue_white", "underglaze_red",
             "famille", "sancai", "jilan", "yellow_glaze", "jihong"]]
    for n in cups: rewrite(n, fix_cup)
    for n in teapots: rewrite(n, fix_teapot)
    print(f"updated {len(cups)} cup models, {len(teapots)} teapot models")

if __name__ == "__main__":
    main()
