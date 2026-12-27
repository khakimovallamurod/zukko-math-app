#!/usr/bin/env python3
"""Loyiha SVG'larini Android/Compose vector drawable XML'ga aylantiradi.

Faqat loyihada ishlatiladigan elementlar qo'llab-quvvatlanadi: path, circle, ellipse, rect.
Qo'llab-quvvatlanmagan element yoki atribut uchramasa xato beradi (jim tashlab ketmaydi).

Ishlatish: python3 tools/svg2vector.py design/svg design-system/src/commonMain/composeResources/drawable
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

SVG_NS = "{http://www.w3.org/2000/svg}"
KNOWN_ATTRS = {"d", "cx", "cy", "r", "rx", "ry", "x", "y", "width", "height", "fill", "stroke",
               "stroke-width", "stroke-linecap", "stroke-linejoin", "opacity", "fill-opacity", "stroke-opacity"}


def fmt(v: float) -> str:
    s = f"{v:.3f}".rstrip("0").rstrip(".")
    return s if s != "-0" else "0"


def ellipse_path(cx, cy, rx, ry):
    return (f"M{fmt(cx - rx)},{fmt(cy)} a{fmt(rx)},{fmt(ry)} 0 1,0 {fmt(2 * rx)},0 "
            f"a{fmt(rx)},{fmt(ry)} 0 1,0 {fmt(-2 * rx)},0 Z")


def rect_path(x, y, w, h, rx):
    if rx <= 0:
        return f"M{fmt(x)},{fmt(y)} h{fmt(w)} v{fmt(h)} h{fmt(-w)} Z"
    rx = min(rx, w / 2, h / 2)
    return (f"M{fmt(x + rx)},{fmt(y)} h{fmt(w - 2 * rx)} a{fmt(rx)},{fmt(rx)} 0 0,1 {fmt(rx)},{fmt(rx)} "
            f"v{fmt(h - 2 * rx)} a{fmt(rx)},{fmt(rx)} 0 0,1 {fmt(-rx)},{fmt(rx)} h{fmt(-(w - 2 * rx))} "
            f"a{fmt(rx)},{fmt(rx)} 0 0,1 {fmt(-rx)},{fmt(-rx)} v{fmt(-(h - 2 * rx))} "
            f"a{fmt(rx)},{fmt(rx)} 0 0,1 {fmt(rx)},{fmt(-rx)} Z")


def color(value: str) -> str:
    value = value.strip()
    if not (value.startswith("#") and len(value) in (4, 7)):
        raise ValueError(f"Faqat #RGB/#RRGGBB ranglar: {value}")
    if len(value) == 4:
        value = "#" + "".join(c * 2 for c in value[1:])
    return value.upper()


def convert(svg_file: pathlib.Path) -> str:
    root = ET.parse(svg_file).getroot()
    vb = [float(v) for v in root.attrib["viewBox"].split()]
    if vb[0] != 0 or vb[1] != 0:
        raise ValueError(f"{svg_file}: viewBox 0 0 dan boshlanishi kerak")
    out = [
        '<?xml version="1.0" encoding="utf-8"?>',
        f"<!-- {svg_file.name} dan tools/svg2vector.py bilan yaratilgan. Qo'lda tahrirlamang. -->",
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    android:width="{fmt(vb[2])}dp"',
        f'    android:height="{fmt(vb[3])}dp"',
        f'    android:viewportWidth="{fmt(vb[2])}"',
        f'    android:viewportHeight="{fmt(vb[3])}">',
    ]
    for el in root:
        tag = el.tag.replace(SVG_NS, "")
        if not isinstance(el.tag, str):
            continue
        unknown = set(el.attrib) - KNOWN_ATTRS
        if unknown:
            raise ValueError(f"{svg_file}: <{tag}> qo'llab-quvvatlanmagan atributlar: {unknown}")
        a = {k: el.attrib[k] for k in el.attrib}
        f = lambda k, d=0.0: float(a.get(k, d))
        if tag == "path":
            data = " ".join(a["d"].split())
        elif tag == "circle":
            data = ellipse_path(f("cx"), f("cy"), f("r"), f("r"))
        elif tag == "ellipse":
            data = ellipse_path(f("cx"), f("cy"), f("rx"), f("ry"))
        elif tag == "rect":
            data = rect_path(f("x"), f("y"), f("width"), f("height"), f("rx"))
        else:
            raise ValueError(f"{svg_file}: qo'llab-quvvatlanmagan element <{tag}>")
        attrs = [f'android:pathData="{data}"']
        fill = a.get("fill", "#000000")
        opacity = f("opacity", 1.0)
        if fill != "none":
            attrs.append(f'android:fillColor="{color(fill)}"')
            alpha = opacity * f("fill-opacity", 1.0)
            if alpha < 1:
                attrs.append(f'android:fillAlpha="{fmt(alpha)}"')
        if a.get("stroke", "none") != "none":
            attrs.append(f'android:strokeColor="{color(a["stroke"])}"')
            attrs.append(f'android:strokeWidth="{fmt(f("stroke-width", 1))}"')
            alpha = opacity * f("stroke-opacity", 1.0)
            if alpha < 1:
                attrs.append(f'android:strokeAlpha="{fmt(alpha)}"')
            if "stroke-linecap" in a:
                attrs.append(f'android:strokeLineCap="{a["stroke-linecap"]}"')
            if "stroke-linejoin" in a:
                attrs.append(f'android:strokeLineJoin="{a["stroke-linejoin"]}"')
        out.append("    <path\n        " + "\n        ".join(attrs) + " />")
    out.append("</vector>")
    return "\n".join(out) + "\n"


def main():
    src, dst = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
    dst.mkdir(parents=True, exist_ok=True)
    for svg in sorted(src.glob("*.svg")):
        (dst / (svg.stem + ".xml")).write_text(convert(svg), encoding="utf-8")
        print(f"{svg.name} -> {svg.stem}.xml")


if __name__ == "__main__":
    main()
