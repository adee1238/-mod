#!/usr/bin/env python3
"""1.34.0: fix placed porcelain plate models.

Old plate model: 3 overlapping horizontal slabs, each mapping the whole 16x16
plate_top texture -> coplanar top faces z-fight and the circular pattern repeats
three times as a scrambled patchwork.

New plate model: the same octagonal silhouette tiled by 5 non-overlapping boxes.
Top/bottom faces map one continuous plate_top image across the whole footprint;
side faces map plate_side continuously along x / z. No coplanar overlapping faces.
"""
from __future__ import annotations
import json, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "src/main/resources/assets/cakecut/models/block"
BACKUP = Path("/tmp/cakecut_plate_before")

X0, X1 = 1.5, 14.5
Z0, Z1 = 3.5, 12.5
# non-overlapping tiling of the original 3-box octagonal footprint
TILES = [
    (1.5, 5.25, 3.25, 10.75),
    (3.25, 4.0, 5.0, 12.0),
    (5.0, 3.5, 11.0, 12.5),
    (11.0, 4.0, 12.75, 12.0),
    (12.75, 5.25, 14.5, 10.75),
]
FACES = ("down", "up", "north", "south", "west", "east")

def ux(x): return round((x - X0) / (X1 - X0) * 16.0, 3)
def vz(z): return round((z - Z0) / (Z1 - Z0) * 16.0, 3)

def plate_element(x0, z0, x1, z1):
    u0, u1 = ux(x0), ux(x1)
    v0, v1 = vz(z0), vz(z1)
    return {
        "from": [x0, 0, z0],
        "to": [x1, 1, z1],
        "faces": {
            "down":  {"uv": [u0, v0, u1, v1], "texture": "#plate_top"},
            "up":    {"uv": [u0, v0, u1, v1], "texture": "#plate_top"},
            "north": {"uv": [u0, 0, u1, 16], "texture": "#plate_side"},
            "south": {"uv": [u0, 0, u1, 16], "texture": "#plate_side"},
            "west":  {"uv": [v0, 0, v1, 16], "texture": "#plate_side"},
            "east":  {"uv": [v0, 0, v1, 16], "texture": "#plate_side"},
        },
    }

def rewrite(name):
    p = MODELS / f"{name}.json"
    d = json.loads(p.read_text(encoding="utf-8"))
    BACKUP.mkdir(parents=True, exist_ok=True)
    if not (BACKUP / p.name).exists():
        shutil.copy2(p, BACKUP / p.name)
    els = d["elements"]
    extra = els[3:] if len(els) > 3 else []
    if name == "placed_plate_cake_slice":
        assert len(els) == 4
        extra = [els[3]]
    else:
        assert len(els) == 3, (name, len(els))
    d["elements"] = [plate_element(*t) for t in TILES] + extra
    p.write_text(json.dumps(d, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

def main():
    types = ["celadon", "ru", "ge", "jun", "jian", "blue_white", "underglaze_red",
             "famille", "sancai", "jilan", "yellow_glaze", "jihong"]
    names = ["placed_porcelain_plate"] + [f"colored_placed_plate_{t}" for t in types] + ["placed_plate_cake_slice"]
    for n in names:
        rewrite(n)
    print(f"updated {len(names)} plate models")

if __name__ == "__main__":
    main()
