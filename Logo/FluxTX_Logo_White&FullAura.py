import math, os
import numpy as np
import weasyprint
import pypdfium2 as pdfium

# Exact Minimal Modular F icon geometry (1024x1024 reference)
ORIG_X0, ORIG_Y0 = 145.5, 171.0
ORIG_W, ORIG_H = 732.0, 681.5

def fmt(v):
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s == "-0" else s

def build_mark_svg(tx, ty, scale, fill_attr=None):
    def sx(x): return fmt((x - ORIG_X0) * scale + tx)
    def sy(y): return fmt((y - ORIG_Y0) * scale + ty)
    def sr(r): return fmt(r * scale)

    cx, cy, r = sx(241.5), sy(756.5), sr(96.0)
    r_out, r_in, r_cap = sr(211.5), sr(83.5), sr(64.0)
    d_stem = (
        f"M {sx(384)} {sy(788)} "
        f"L {sx(384)} {sy(382.5)} "
        f"A {r_out} {r_out} 0 0 1 {sx(595.5)} {sy(171)} "
        f"L {sx(813.5)} {sy(171)} "
        f"A {r_cap} {r_cap} 0 0 1 {sx(813.5)} {sy(299)} "
        f"L {sx(595.5)} {sy(299)} "
        f"A {r_in} {r_in} 0 0 0 {sx(512)} {sy(382.5)} "
        f"L {sx(512)} {sy(788)} "
        f"A {r_cap} {r_cap} 0 0 1 {sx(384)} {sy(788)} Z"
    )
    px, py, pw, ph, pr = sx(562), sy(448), sr(228), sr(128), sr(64)

    fill_str = f' fill="{fill_attr}"' if fill_attr else ""
    return f"""    <g id="fluxtv-mark"{fill_str}>
      <circle id="note-head" cx="{cx}" cy="{cy}" r="{r}"/>
      <path id="f-stem" d="{d_stem}"/>
      <rect id="f-beat" x="{px}" y="{py}" width="{pw}" height="{ph}" rx="{pr}" ry="{pr}"/>
    </g>"""

ICON_H = 220.0
ICON_SCALE = ICON_H / ORIG_H
ICON_W = ORIG_W * ICON_SCALE

CAP_H = 220.0
X_H = 158.0
X_TOP = CAP_H - X_H  # 62.0
SW = 37.5
R = SW / 2.0         # 18.75

def build_l(ox, oy):
    w = SW
    x = lambda v: fmt(ox + v)
    y = lambda v: fmt(oy + v)
    rf = fmt(R)
    d = (
        f"M {x(0)} {y(R)} "
        f"A {rf} {rf} 0 0 1 {x(SW)} {y(R)} "
        f"L {x(SW)} {y(CAP_H - R)} "
        f"A {rf} {rf} 0 0 1 {x(0)} {y(CAP_H - R)} Z"
    )
    return d, w

def build_u(ox, oy):
    w = 144.0
    inner_rx = (w - 2 * SW) / 2.0
    inner_ry = 37.0
    y_bot = CAP_H + 3.0
    y_inner_bot = y_bot - 37.0
    y_bowl_top = y_inner_bot - inner_ry
    x_rs = w - SW
    y_join = 198.0
    x_apex = 62.5
    x = lambda v: fmt(ox + v)
    y = lambda v: fmt(oy + v)
    rf = fmt(R)
    d = (
        f"M {x(0)} {y(X_TOP + R)} "
        f"A {rf} {rf} 0 0 1 {x(SW)} {y(X_TOP + R)} "
        f"L {x(SW)} {y(y_bowl_top)} "
        f"A {fmt(inner_rx)} {fmt(inner_ry)} 0 0 0 {x(x_rs)} {y(y_bowl_top)} "
        f"L {x(x_rs)} {y(X_TOP + R)} "
        f"A {rf} {rf} 0 0 1 {x(w)} {y(X_TOP + R)} "
        f"L {x(w)} {y(CAP_H - R)} "
        f"A {rf} {rf} 0 0 1 {x(x_rs)} {y(CAP_H - R)} "
        f"L {x(x_rs)} {y(y_join)} "
        f"C {x(x_rs - 10.5)} {y(y_join + 14.5)} {x(x_apex + 20.5)} {y(y_bot)} {x(x_apex)} {y(y_bot)} "
        f"C {x(x_apex * 0.448)} {y(y_bot)} {x(0)} {y(y_bowl_top + (y_bot - y_bowl_top) * 0.552)} {x(0)} {y(y_bowl_top)} Z"
    )
    return d, w

def build_x(ox, oy):
    w = 142.0
    sw_x = 36.0
    r = sw_x / 2.0
    cx1, cy1 = r, X_TOP + r
    cx2, cy2 = w - r, CAP_H - r
    dx, dy = cx2 - cx1, cy2 - cy1
    L = math.hypot(dx, dy)
    ux, uy = dx / L, dy / L
    nx, ny = uy, -ux
    mx, my = w / 2.0, (X_TOP + CAP_H) / 2.0
    y_top_notch = my - r / ux
    y_bot_notch = my + r / ux
    x_right_notch = mx + r / uy
    x_left_notch = mx - r / uy
    x = lambda v: fmt(ox + v)
    y = lambda v: fmt(oy + v)
    rf = fmt(r)
    d = (
        f"M {x(cx1 - r*nx)} {y(cy1 - r*ny)} "
        f"A {rf} {rf} 0 0 1 {x(cx1 + r*nx)} {y(cy1 + r*ny)} "
        f"L {x(mx)} {y(y_top_notch)} "
        f"L {x(cx2 - r*uy)} {y(cy1 - r*ux)} "
        f"A {rf} {rf} 0 0 1 {x(cx2 + r*uy)} {y(cy1 + r*ux)} "
        f"L {x(x_right_notch)} {y(my)} "
        f"L {x(cx2 + r*nx)} {y(cy2 + r*ny)} "
        f"A {rf} {rf} 0 0 1 {x(cx2 - r*nx)} {y(cy2 - r*ny)} "
        f"L {x(mx)} {y(y_bot_notch)} "
        f"L {x(cx1 + r*uy)} {y(cy2 + r*ux)} "
        f"A {rf} {rf} 0 0 1 {x(cx1 - r*uy)} {y(cy2 - r*ux)} "
        f"L {x(x_left_notch)} {y(my)} Z"
    )
    return d, w

def build_T(ox, oy):
    w = 158.0
    s0 = (w - SW) / 2.0
    s1 = s0 + SW
    x = lambda v: fmt(ox + v)
    y = lambda v: fmt(oy + v)
    rf = fmt(R)
    d = (
        f"M {x(R)} {y(0)} "
        f"L {x(w - R)} {y(0)} "
        f"A {rf} {rf} 0 0 1 {x(w - R)} {y(SW)} "
        f"L {x(s1)} {y(SW)} "
        f"L {x(s1)} {y(CAP_H - R)} "
        f"A {rf} {rf} 0 0 1 {x(s0)} {y(CAP_H - R)} "
        f"L {x(s0)} {y(SW)} "
        f"L {x(R)} {y(SW)} "
        f"A {rf} {rf} 0 0 1 {x(R)} {y(0)} Z"
    )
    return d, w

def build_V(ox, oy):
    w = 178.0
    sw_v = 36.5
    r = sw_v / 2.0
    mx = w / 2.0
    y_apex_c = CAP_H + 3.0 - r
    cx_l, cy_top = r, r
    cx_r = w - r
    dx = mx - cx_l
    dy = y_apex_c - cy_top
    L = math.hypot(dx, dy)
    ux, uy = dx / L, dy / L
    y_crotch = y_apex_c - r / ux
    r_in = 5.0
    d_fil = r_in * uy / ux
    fil_lx, fil_ly = mx - d_fil * ux, y_crotch - d_fil * uy
    fil_rx, fil_ry = mx + d_fil * ux, y_crotch - d_fil * uy
    x = lambda v: fmt(ox + v)
    y = lambda v: fmt(oy + v)
    rf = fmt(r)
    d = (
        f"M {x(cx_l - r*uy)} {y(cy_top + r*ux)} "
        f"A {rf} {rf} 0 0 1 {x(cx_l + r*uy)} {y(cy_top - r*ux)} "
        f"L {x(fil_lx)} {y(fil_ly)} "
        f"A {fmt(r_in)} {fmt(r_in)} 0 0 0 {x(fil_rx)} {y(fil_ry)} "
        f"L {x(cx_r - r*uy)} {y(cy_top - r*ux)} "
        f"A {rf} {rf} 0 0 1 {x(cx_r + r*uy)} {y(cy_top + r*ux)} "
        f"L {x(mx + r*uy)} {y(y_apex_c + r*ux)} "
        f"A {rf} {rf} 0 0 1 {x(mx - r*uy)} {y(y_apex_c + r*ux)} Z"
    )
    return d, w

BUILDERS = [("l", build_l), ("u", build_u), ("x", build_x), ("T", build_T), ("V", build_V)]
ICON_TO_L_GAP = 18.0
GAPS = {"lu": 26.0, "ux": 22.0, "xT": -4.0, "TV": 10.0}

def layout_luxtv(start_x, top_y):
    cx = start_x
    lux_paths, tv_paths = [], []
    prev = None
    for idx, (ch, fn) in enumerate(BUILDERS):
        if prev is not None:
            cx += GAPS[prev + ch]
        d, w = fn(cx, top_y)
        if idx < 3:
            lux_paths.append((ch, d))
        else:
            tv_paths.append((ch, d))
        cx += w
        prev = ch
    return lux_paths, tv_paths, (start_x, cx)

CANVAS_W, CANVAS_H = 1120, 320
_, _, (wx0, wx1) = layout_luxtv(0, 0)
word_w = wx1 - wx0
total_w = ICON_W + ICON_TO_L_GAP + word_w
icon_x = (CANVAS_W - total_w) / 2.0
icon_y = (CANVAS_H - ICON_H) / 2.0
word_x = icon_x + ICON_W + ICON_TO_L_GAP

lux_paths, tv_paths, (_, word_end_x) = layout_luxtv(word_x, icon_y)
mark_xml = build_mark_svg(icon_x, icon_y, ICON_SCALE)

lux_lines = "\n".join([f'        <path id="glyph-{ch}" d="{d}"/>' for ch, d in lux_paths])
tv_lines = "\n".join([f'        <path id="glyph-{ch}" d="{d}"/>' for ch, d in tv_paths])

# 1. All-White Version (#FFFFFF on transparent background)
svg_white = f"""<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {CANVAS_W} {CANVAS_H}" width="{CANVAS_W}" height="{CANVAS_H}" role="img" aria-label="FluxTV Logo — All White">
  <title>FluxTV Logo — All White</title>
  <g id="fluxtv-logo" fill="#FFFFFF">
{mark_xml}
    <g id="fluxtv-wordmark" aria-label="luxTV">
      <g id="word-lux">
{lux_lines}
      </g>
      <g id="word-tv">
{tv_lines}
      </g>
    </g>
  </g>
</svg>
"""

# 2. Full Aura Gradient Version (Seamless Aura gradient across all glyphs)
gx1, gy1 = round(icon_x + 24, 1), round(icon_y + ICON_H + 10, 1)
gx2, gy2 = round(word_end_x - 20, 1), round(icon_y - 10, 1)

svg_full_aura = f"""<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {CANVAS_W} {CANVAS_H}" width="{CANVAS_W}" height="{CANVAS_H}" role="img" aria-label="FluxTV Logo — Full Aura">
  <title>FluxTV Logo — Full Aura</title>
  <defs>
    <linearGradient id="fluxtv-full-aura-gradient" gradientUnits="userSpaceOnUse" x1="{gx1}" y1="{gy1}" x2="{gx2}" y2="{gy2}">
      <stop offset="0%" stop-color="#0863F2"/>
      <stop offset="48.6%" stop-color="#1FA0EF"/>
      <stop offset="100%" stop-color="#7D0FF0"/>
    </linearGradient>
  </defs>
  <g id="fluxtv-logo" fill="url(#fluxtv-full-aura-gradient)">
{mark_xml}
    <g id="fluxtv-wordmark" aria-label="luxTV">
      <g id="word-lux">
{lux_lines}
      </g>
      <g id="word-tv">
{tv_lines}
      </g>
    </g>
  </g>
</svg>
"""

files = [
    ("fluxtv-logo-all-white.svg", svg_white),
    ("fluxtv-logo-full-aura.svg", svg_full_aura),
]

for fname, content in files:
    with open(fname, "w", encoding="utf-8") as f:
        f.write(content)
    # Render verification in-memory (no extra files written)
    html = f'<html><body style="margin:0;padding:0;width:{CANVAS_W}px;height:{CANVAS_H}px;background:#08090C;">{content}</body></html>'
    pdf_bytes = weasyprint.HTML(string=html).write_pdf(
        stylesheets=[weasyprint.CSS(string=f"@page {{ size: {CANVAS_W}px {CANVAS_H}px; margin: 0; }}")]
    )
    img = pdfium.PdfDocument(pdf_bytes)[0].render(scale=96/72).to_pil().convert("RGB")
    arr = np.array(img)
    mask = np.linalg.norm(arr.astype(float) - np.array([8, 9, 12], dtype=float), axis=2) > 15
    ys, xs = np.where(mask)
    print(f"OK: {fname} ({os.path.getsize(fname)} bytes) | bbox x=[{xs.min()},{xs.max()}] y=[{ys.min()},{ys.max()}]")