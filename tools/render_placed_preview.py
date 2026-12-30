#!/usr/bin/env python3
"""Simple orthographic isometric renderer for cakecut placed-block JSON models.

Renders cuboid elements with their referenced 16x16 textures using a per-pixel z-buffer,
so we can preview placed porcelain blocks without launching Minecraft.
"""
from __future__ import annotations
import json, math
from pathlib import Path
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/cakecut"
MODELS = ASSETS / "models/block"
TEX = ASSETS / "textures/block"

_TEX_CACHE = {}

def load_tex(ref: str, tex_dir: str | None = None) -> Image.Image:
    # ref like "cakecut:block/porcelain_white" or "#porcelain"
    name = ref.split(":")[-1].split("/")[-1]
    p = TEX / f"{name}.png"
    if tex_dir:
        alt = Path(tex_dir) / f"{name}.png"
        if alt.exists():
            p = alt
    key = str(p)
    if key not in _TEX_CACHE:
        _TEX_CACHE[key] = Image.open(p).convert("RGBA")
    return _TEX_CACHE[key]

def resolve_model(model_name: str, model_dir: str | None = None):
    base = Path(model_dir) if model_dir else MODELS
    d = json.loads((base / f"{model_name}.json").read_text())
    parent = d.get("parent")
    if parent and parent.startswith("minecraft:"):
        # minecraft:block/block provides no elements/textures; children usually define everything
        pass
    textures = dict(d.get("textures", {}))
    elements = d.get("elements", [])
    return d, textures, elements

SHADE = {"up": 1.0, "south": 0.86, "east": 0.76}
COS30 = math.cos(math.radians(30))

def render_model(model_name: str, size_out=320, ss=2, zoom=1.0, tex_dir: str | None = None,
                 model_dir: str | None = None) -> Image.Image:
    d, textures, elements = resolve_model(model_name, model_dir)
    if not elements:
        return Image.new("RGBA", (size_out, size_out), (0, 0, 0, 0))
    # model bounds
    xs, ys, zs = [], [], []
    for el in elements:
        f, t = el["from"], el["to"]
        xs += [f[0], t[0]]; ys += [f[1], t[1]]; zs += [f[2], t[2]]
    cx3 = (min(xs) + max(xs)) / 2
    cz3 = (min(zs) + max(zs)) / 2
    ybase = min(ys)
    # world center chosen on floor center; project center of footprint to image center
    S = size_out * ss / 26.0 * zoom  # screen px per model unit at supersample
    W = size_out * ss
    H = size_out * ss
    ox = W / 2
    oy = H * 0.56

    def project(x, y, z):
        sx = ox + ((x - cx3) - (z - cz3)) * COS30 * S
        sy = oy + (((x - cx3) + (z - cz3)) * 0.5 - (y - ybase - 4)) * S
        return sx, sy

    zbuf = np.full((H, W), -1e9, dtype=np.float32)
    color = np.zeros((H, W, 4), dtype=np.float32)

    # face definitions: normal axis, corner origin, U vector (world per unit), V vector
    # screen projection is affine; invert per-face 2x2 to map pixel -> (a,b) in [0,1]^2
    for el in elements:
        x0, y0, z0 = el["from"]
        x1, y1, z1 = el["to"]
        if x1 < x0: x0, x1 = x1, x0
        if y1 < y0: y0, y1 = y1, y0
        if z1 < z0: z0, z1 = z1, z0
        dx, dy, dz = x1 - x0, y1 - y0, z1 - z0
        faces = el.get("faces", {})
        for fname in ("up", "south", "east"):
            if fname not in faces:
                continue
            face = faces[fname]
            if face.get("texture") is None:
                continue
            ref = face["texture"]
            if ref.startswith("#"):
                ref = textures.get(ref[1:], "")
            if not ref:
                continue
            tex = load_tex(ref, tex_dir)
            ta = np.asarray(tex, dtype=np.float32) / 255.0
            uv = face.get("uv", [0, 0, 16, 16])
            u0, v0, u1, v1 = uv
            # face corners in world: origin O, U edge, V edge; V goes downward (top of texture -> top of face)
            if fname == "up":
                O = (x0, y1, z0); U = (x1 - x0, 0, 0); V = (0, 0, z1 - z0)
            elif fname == "south":
                O = (x0, y1, z1); U = (x1 - x0, 0, 0); V = (0, y0 - y1, 0)
            else:  # east
                O = (x1, y1, z1); U = (0, 0, z0 - z1); V = (0, y0 - y1, 0)
            U = np.array(U, dtype=np.float64); V = np.array(V, dtype=np.float64)
            O = np.array(O, dtype=np.float64)
            P00 = np.array(project(*O))
            P10 = np.array(project(*(O + U)))
            P01 = np.array(project(*(O + V)))
            # screen point = P00 + a*(P10-P00) + b*(P01-P00)
            A = np.array([[P10[0] - P00[0], P01[0] - P00[0]],
                          [P10[1] - P00[1], P01[1] - P00[1]]], dtype=np.float64)
            det = A[0, 0] * A[1, 1] - A[0, 1] * A[1, 0]
            if abs(det) < 1e-9:
                continue
            inv = np.linalg.inv(A)
            P11 = P10 + P01 - P00
            minx = int(max(0, math.floor(min(P00[0], P10[0], P01[0], P11[0]) - 1)))
            maxx = int(min(W - 1, math.ceil(max(P00[0], P10[0], P01[0], P11[0]) + 1)))
            miny = int(max(0, math.floor(min(P00[1], P10[1], P01[1], P11[1]) - 1)))
            maxy = int(min(H - 1, math.ceil(max(P00[1], P10[1], P01[1], P11[1]) + 1)))
            if minx > maxx or miny > maxy:
                continue
            yy, xx = np.mgrid[miny:maxy + 1, minx:maxx + 1].astype(np.float32)
            px = xx + 0.5 - P00[0]
            py = yy + 0.5 - P00[1]
            a = inv[0, 0] * px + inv[0, 1] * py
            b = inv[1, 0] * px + inv[1, 1] * py
            inside = (a >= -0.001) & (a <= 1.001) & (b >= -0.001) & (b <= 1.001)
            if not inside.any():
                continue
            # texture sampling (nearest)
            fu = (u0 + a * (u1 - u0)) / 16.0
            fv = (v0 + b * (v1 - v0)) / 16.0
            tx = np.clip((fu * 16).astype(np.int32), 0, 15)
            ty = np.clip((fv * 16).astype(np.int32), 0, 15)
            samp = ta[ty, tx]
            alpha = samp[..., 3]
            # world depth = x + y + z at this screen point
            world = O[None, None, :] + a[..., None] * U[None, None, :] + b[..., None] * V[None, None, :]
            depth = world[..., 0] + world[..., 1] + world[..., 2]
            shade = SHADE[fname]
            sub_zbuf = zbuf[miny:maxy + 1, minx:maxx + 1]
            sub_color = color[miny:maxy + 1, minx:maxx + 1]
            mask = inside & (alpha > 0.05) & (depth > sub_zbuf)
            if not mask.any():
                continue
            sub_zbuf[mask] = depth[mask]
            rgb = samp[..., :3] * shade
            sub_color[mask, :3] = rgb[mask]
            sub_color[mask, 3] = alpha[mask]

    arr = np.zeros((H, W, 4), dtype=np.uint8)
    arr[..., :3] = np.clip(color[..., :3] * 255.0, 0, 255).astype(np.uint8)
    arr[..., 3] = np.clip(color[..., 3] * 255.0, 0, 255).astype(np.uint8)
    im = Image.fromarray(arr, "RGBA")
    if ss > 1:
        im = im.resize((size_out, size_out), Image.LANCZOS)
    return im
