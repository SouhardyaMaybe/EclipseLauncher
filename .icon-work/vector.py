#!/usr/bin/env python3
"""Generate Android VectorDrawable XML from the same geometry as icons.json.

The shapes come from the identical `icons.json` the SVG package is built from,
so the two outputs can never drift apart.

Tinting: every shape is painted white and carries the tone as an alpha
(detail = 1.0, body = 0.38). Compose's `Icon(painter, tint = ...)` replaces
the RGB channels and keeps the alpha, so one tint colour gives the whole
icon the app's colour while the two-tone structure survives.
"""
import json
import os
import sys

sys.path.insert(0, "/root/.config/opencode/skills/generate-icons/scripts")
from iconlib import flat_icons, fmt, load_source  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
TONE_ALPHA = {"detail": 1.0, "body": 0.38}
DEFAULT_ALPHA = 1.0


def n(v):
    """Format a number for path data (no trailing zeros)."""
    if isinstance(v, str):
        return v
    s = ("%.3f" % float(v)).rstrip("0").rstrip(".")
    return s if s not in ("-0", "") else "0"


def rect_path(x, y, w, h, rx=None, ry=None):
    if not rx:
        return "M%s,%sH%sV%sH%sZ" % (n(x), n(y), n(x + w), n(y + h), n(x))
    ry = ry if ry is not None else rx
    rx = min(rx, w / 2.0)
    ry = min(ry, h / 2.0)
    return ("M%s,%sH%sA%s,%s 0 0,1 %s,%sV%sA%s,%s 0 0,1 %s,%sH%sA%s,%s 0 0,1 %s,%sV%sA%s,%s 0 0,1 %s,%sZ" % (
        n(x + rx), n(y), n(x + w - rx), n(rx), n(ry), n(x + w), n(y + ry),
        n(y + h - ry), n(rx), n(ry), n(x + w - rx), n(y + h), n(x + rx),
        n(rx), n(ry), n(x), n(y + h - ry), n(y + ry), n(rx), n(ry), n(x + rx), n(y)))


def ellipse_path(cx, cy, rx, ry):
    return "M%s,%sA%s,%s 0 1,0 %s,%sA%s,%s 0 1,0 %s,%sZ" % (
        n(cx - rx), n(cy), n(rx), n(ry), n(cx + rx), n(cy),
        n(rx), n(ry), n(cx - rx), n(cy))


def shape_to_path(shape):
    """Return (pathData, isStroke) for one shape."""
    kind = shape.get("type", "path")
    if kind == "path":
        return shape["d"], "bar" in shape
    if kind == "rect":
        return rect_path(shape["x"], shape["y"], shape["width"], shape["height"],
                         shape.get("rx"), shape.get("ry")), False
    if kind == "circle":
        return ellipse_path(shape["cx"], shape["cy"], shape["r"], shape["r"]), False
    if kind == "ellipse":
        return ellipse_path(shape["cx"], shape["cy"], shape["rx"], shape["ry"]), False
    raise SystemExit("unsupported shape type: %s" % kind)


def attr(name, value):
    return '        android:%s="%s"' % (name, value)


def build_icon(icon, style):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- %s (%s) - eclipse-chamfer icon set -->' % (icon["label"], icon["name"]),
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="24dp"',
           '    android:height="24dp"',
           '    android:viewportWidth="24"',
           '    android:viewportHeight="24">']
    for shape in icon.get("shapes", []):
        data, is_stroke = shape_to_path(shape)
        tone = shape.get("tone") or next(iter(style["tones"]))
        alpha = TONE_ALPHA.get(tone, DEFAULT_ALPHA)
        out.append('    <path')
        out.append(attr("pathData", data))
        if is_stroke:
            width = float(shape["bar"])
            out.append(attr("strokeColor", "#FFFFFFFF"))
            out.append(attr("strokeWidth", fmt(width)))
            if alpha < 1:
                out.append(attr("strokeAlpha", fmt(alpha)))
            out.append(attr("strokeLineCap", "round"))
            out.append(attr("strokeLineJoin", "round"))
        else:
            out.append(attr("fillColor", "#FFFFFFFF"))
            if alpha < 1:
                out.append(attr("fillAlpha", fmt(alpha)))
            if shape.get("fillRule"):
                out.append(attr("fillType", shape["fillRule"]))
        out.append('        />')
    out.append('</vector>')
    return "\n".join(out) + "\n"


def resource_name(name):
    return "ic_ecl_" + name.replace("-", "_")


def main():
    src_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "icons.json")
    out_dir = sys.argv[2] if len(sys.argv) > 2 else os.path.join(HERE, "android")
    src, style = load_source(src_path)
    icons = flat_icons(src)
    drawable_dir = os.path.join(out_dir, "drawable")
    os.makedirs(drawable_dir, exist_ok=True)
    index = []
    for icon in icons:
        fname = resource_name(icon["name"]) + ".xml"
        with open(os.path.join(drawable_dir, fname), "w", encoding="utf-8") as fh:
            fh.write(build_icon(icon, style))
        index.append({"resource": resource_name(icon["name"]), "name": icon["name"],
                      "label": icon["label"], "group": icon["group"], "file": "drawable/" + fname})
    with open(os.path.join(out_dir, "manifest.json"), "w", encoding="utf-8") as fh:
        json.dump({"prefix": "ic_ecl_", "grid": style["grid"], "tint": "white on transparent; alpha carries the tone",
                   "icons": index}, fh, indent=2, ensure_ascii=False)
        fh.write("\n")
    print("wrote %d vector drawable(s) into %s" % (len(icons), drawable_dir))


if __name__ == "__main__":
    main()
