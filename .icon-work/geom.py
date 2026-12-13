"""Geometry helpers for the eclipse-chamfer icon set.

Every helper returns either a plain path string (for `d`) or a shape dict ready
to drop into icons.json. Nothing here is copied from an icon package: the
chamfered-corner construction is ours.
"""
import math

# ---------------------------------------------------------------- primitives


def ch(x, y, w, h, c=3.0):
    """Chamfered (45-degree cut) rectangle as a path string."""
    return (
        f"M{x + c},{y}H{x + w - c}L{x + w},{y + c}V{y + h - c}"
        f"L{x + w - c},{y + h}H{x + c}L{x},{y + h - c}V{y + c}Z"
    )


def chp(x, y, w, h, c=3.0):
    """Chamfered rectangle as an evenodd frame path (outer + inner rectangle)."""
    inset = 2.2
    return ch(x, y, w, h, c) + f"M{x + inset},{y + inset}h{w - inset * 2}v{h - inset * 2}h{-(w - inset * 2)}Z"


def rect(x, y, w, h, rx=None, tone=None):
    s = {"type": "rect", "x": round(x, 2), "y": round(y, 2),
         "width": round(w, 2), "height": round(h, 2)}
    if rx is not None:
        s["rx"] = rx
    if tone:
        s["tone"] = tone
    return s


def circle(cx, cy, r, tone=None):
    s = {"type": "circle", "cx": round(cx, 2), "cy": round(cy, 2), "r": round(r, 2)}
    if tone:
        s["tone"] = tone
    return s


def ellipse(cx, cy, rx, ry, tone=None):
    s = {"type": "ellipse", "cx": round(cx, 2), "cy": round(cy, 2),
         "rx": round(rx, 2), "ry": round(ry, 2)}
    if tone:
        s["tone"] = tone
    return s


def path(d, tone=None, fillRule=None, note=None):
    s = {"type": "path", "d": d}
    if tone:
        s["tone"] = tone
    if fillRule:
        s["fillRule"] = fillRule
    if note:
        s["note"] = note
    return s


def bar(d, w=2.4, tone=None):
    s = {"type": "path", "d": d, "bar": w}
    if tone:
        s["tone"] = tone
    return s


# ---------------------------------------------------------------- composites


def ring(cx, cy, r, ri, tone=None):
    """Annulus (evenodd circle pair)."""
    d = (f"M{cx - r},{cy}a{r},{r} 0 1,0 {2 * r},0a{r},{r} 0 1,0 {-2 * r},0Z"
         f"M{cx - ri},{cy}a{ri},{ri} 0 1,0 {2 * ri},0a{ri},{ri} 0 1,0 {-2 * ri},0Z")
    return path(d, tone=tone, fillRule="evenodd")


def ellipse_ring(cx, cy, rx, ry, t, tone=None):
    """Elliptical annulus."""
    ix, iy = rx - t, ry - t
    d = (f"M{cx - rx},{cy}a{rx},{ry} 0 1,0 {2 * rx},0a{rx},{ry} 0 1,0 {-2 * rx},0Z"
         f"M{cx - ix},{cy}a{ix},{iy} 0 1,0 {2 * ix},0a{ix},{iy} 0 1,0 {-2 * ix},0Z")
    return path(d, tone=tone, fillRule="evenodd")


def poly(points, tone=None, close=True):
    d = "M" + "L".join(f"{round(x, 2)},{round(y, 2)}" for x, y in points)
    if close:
        d += "Z"
    return path(d, tone=tone)


def octagon(cx, cy, r_out, r_in=None, tone=None):
    """Regular octagon, flat top and bottom. r_in makes it a ring."""
    def pts(r):
        out = []
        for i in range(8):
            a = math.radians(22.5 + i * 45)
            out.append((cx + r * math.cos(a), cy + r * math.sin(a)))
        return out
    d = "M" + "L".join(f"{round(x, 2)},{round(y, 2)}" for x, y in pts(r_out)) + "Z"
    if r_in:
        d += "M" + "L".join(f"{round(x, 2)},{round(y, 2)}" for x, y in pts(r_in)) + "Z"
        return path(d, tone=tone, fillRule="evenodd")
    return path(d, tone=tone)


def gear(cx, cy, r_out, r_root, r_hole, teeth=8, tone=None):
    """Chamfered gear: flat-topped teeth on a round body, hole in the middle."""
    step = 360.0 / teeth
    tooth_half = step * 0.17
    root_half = step * 0.32
    pts = []
    for i in range(teeth):
        a = i * step
        pts.append((cx + r_root * math.cos(math.radians(a - root_half)),
                    cy + r_root * math.sin(math.radians(a - root_half))))
        pts.append((cx + r_out * math.cos(math.radians(a - tooth_half)),
                    cy + r_out * math.sin(math.radians(a - tooth_half))))
        pts.append((cx + r_out * math.cos(math.radians(a + tooth_half)),
                    cy + r_out * math.sin(math.radians(a + tooth_half))))
        pts.append((cx + r_root * math.cos(math.radians(a + root_half)),
                    cy + r_root * math.sin(math.radians(a + root_half))))
    d = "M" + "L".join(f"{round(x, 2)},{round(y, 2)}" for x, y in pts) + "Z"
    hole = (f"M{cx - r_hole},{cy}a{r_hole},{r_hole} 0 1,0 {2 * r_hole},0"
            f"a{r_hole},{r_hole} 0 1,0 {-2 * r_hole},0Z")
    return path(d + hole, tone=tone, fillRule="evenodd")


def arc(cx, cy, r, a1, a2, tone=None, w=2.4):
    """Circular arc between two angles (degrees, clockwise positive, y down)."""
    x1 = cx + r * math.cos(math.radians(a1))
    y1 = cy + r * math.sin(math.radians(a1))
    x2 = cx + r * math.cos(math.radians(a2))
    y2 = cy + r * math.sin(math.radians(a2))
    large = 1 if (a2 - a1) % 360 > 180 else 0
    sweep = 1 if a2 > a1 else 0
    return bar(f"M{round(x1, 2)},{round(y1, 2)}A{r},{r} 0 {large},{sweep} "
               f"{round(x2, 2)},{round(y2, 2)}", w=w, tone=tone)


def head(cx, cy, dx, dy, size=3.4, half=2.3, tone=None):
    """Arrowhead triangle pointing along (dx, dy)."""
    px, py = -dy * half, dx * half
    pts = [(cx + dx * size, cy + dy * size),
           (cx + px, cy + py),
           (cx - px, cy - py)]
    return poly(pts, tone=tone)


def sheet(x=4.5, y=2.5, w=15.0, h=19.0, c=3.0, fold=5.5, tone=None):
    """Document with a folded top-right corner (body silhouette)."""
    x0, y0, x1, y1 = x, y, x + w, y + h
    d = (f"M{x0 + c},{y0}H{x1 - fold}L{x1},{y0 + fold}V{y1 - c}"
         f"L{x1 - c},{y1}H{x0 + c}L{x0},{y1 - c}V{y0 + c}Z")
    return path(d, tone=tone)


def fold_tri(x=4.5, y=2.5, w=15.0, h=19.0, fold=5.5, tone=None):
    x0, y0, x1, y1 = x, y, x + w, y + h
    return poly([(x1 - fold, y0), (x1, y0 + fold), (x1 - fold, y0 + fold)], tone=tone)


def sine_bar(x0, x1, y, mid, w=2.4, tone=None):
    """A smooth wave drawn as three half-circle arcs."""
    seg = (x1 - x0) / 3.0
    d = f"M{x0},{y}"
    for i in range(3):
        d += f"A{seg / 2},{mid} 0 0 {1 if i % 2 == 0 else 0} {x0 + seg * (i + 1)},{y}"
    return bar(d, w=w, tone=tone)


# ---------------------------------------------------------------- more tools


def chp(x, y, w, h, c=3.0, t=2.4, tone=None):
    """Chamfered frame: outer chamfered rect with an inner chamfered rect cut out."""
    return path(ch(x, y, w, h, c) + ch(x + t, y + t, w - t * 2, h - t * 2, c),
                tone=tone, fillRule="evenodd")


def doc(x=4.6, y=2.6, w=14.8, h=18.8, c=2.6, fold=6.0, tone=None):
    """Sheet with a large 45-degree cut at the top-right (the fold)."""
    x0, y0, x1, y1 = x, y, x + w, y + h
    d = (f"M{x0 + c},{y0}H{x1 - fold}L{x1},{y0 + fold}V{y1 - c}"
         f"L{x1 - c},{y1}H{x0 + c}L{x0},{y1 - c}V{y0 + c}Z")
    return path(d, tone=tone)


def plus_poly(cx, cy, arm, half, tone=None):
    """A plus sign as one simple polygon (usable as an evenodd hole)."""
    pts = [
        (cx - half, cy - arm), (cx + half, cy - arm),
        (cx + half, cy - half), (cx + arm, cy - half),
        (cx + arm, cy + half), (cx + half, cy + half),
        (cx + half, cy + arm), (cx - half, cy + arm),
        (cx - half, cy + half), (cx - arm, cy + half),
        (cx - arm, cy - half), (cx - half, cy - half),
    ]
    return poly(pts, tone=tone)


def pencil(x1, y1, x2, y2, half=1.9, tone=None):
    """A pencil pointing from (x1, y1) toward (x2, y2): shaft plus sharpened tip."""
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy)
    ux, uy = dx / length, dy / length
    px, py = -uy * half, ux * half
    shaft = poly([(x1 + px, y1 + py), (x2 + px, y2 + py),
                  (x2 - px, y2 - py), (x1 - px, y1 - py)], tone=tone)
    tip_x, tip_y = x1 - ux * 3.4, y1 - uy * 3.4
    tip = poly([(x1 + px, y1 + py), (x1 - px, y1 - py), (tip_x, tip_y)], tone=tone)
    return [shaft, tip]


def rect_hole(x, y, w, h, rx=None):
    """A rounded rectangle expressed as a path subpath, for use as a hole."""
    d = f"M{x},{y}h{w}v{h}h{-w}Z"
    return path(d, fillRule="evenodd")


def arc_bar(cx, cy, r, a1, a2, large=1, sweep=1, w=2.4, tone=None):
    """Circular arc between two angles, with explicit arc flags."""
    x1 = cx + r * math.cos(math.radians(a1))
    y1 = cy + r * math.sin(math.radians(a1))
    x2 = cx + r * math.cos(math.radians(a2))
    y2 = cy + r * math.sin(math.radians(a2))
    return bar(f"M{round(x1, 2)},{round(y1, 2)}A{r},{r} 0 {large},{sweep} "
               f"{round(x2, 2)},{round(y2, 2)}", w=w, tone=tone)
