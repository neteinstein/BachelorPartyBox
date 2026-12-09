#!/usr/bin/env python3
"""The app icon, "Pint & ring": a beer mug with an engagement ring bobbing in the foam.

One geometry, written out as every file that draws the icon:
  androidApp/src/main/res/drawable/ic_launcher_{background,foreground,monochrome}.xml
  core/designsystem/src/commonMain/composeResources/drawable/app_mark.xml   (AppMark, inside the app)
  webApp/src/wasmJsMain/resources/favicon.svg
  build/app_icon/{full,visible}.svg, which render_pngs.js turns into the iOS and PWA PNGs

    python3 scripts/app_icon/pint_and_ring.py && node scripts/app_icon/render_pngs.js

Coordinates are on the 108x108 adaptive-icon grid. Everything must sit inside the 66-unit safe
circle, or a round launcher mask clips it: the script stops if it doesn't. The Play template
(store-listing/scripts/store_assets/store.html, iconSvg) carries a copy of full.svg's drawing.
"""

import math
import pathlib
import sys

INK = "#1E1B2E"
NIGHT = "#14121C"
NIGHT_SUNKEN = "#2A2639"
CORAL = "#FF6B5A"
TANGERINE = "#FFA43A"
SUNSHINE = "#FFD166"
AMBER = "#F08A3A"
PAPER = "#FFF8F1"

# ---- the drawing, before it is fitted into the safe zone ----
X0, X1 = 35.0, 64.0  # mug body: the stroke's centre line, left and right
Y_FOAM = 47.0  # where the beer meets the foam
Y_BOTTOM = 80.0
CORNER = 5.0  # bottom corners of the mug
SW = 3.0  # glass stroke
FOAM_OVER = 2.2  # the head spills past the glass on both sides
FOAM_TOP = 41.0  # top of the head's flat part
BUMPS = [(40.0, 4.6), (49.5, 5.6), (58.5, 4.8)]  # (x, radius) of the head's bubbles, on FOAM_TOP
DRIP = (36.8, 2.8, 6.5)  # foam running down the outside: x, half width, length
H_Y0, H_Y1, H_OUT = 52.0, 72.0, 10.5  # handle: top, bottom, reach
RCX, RCY, RR, RSW = 53.0, 33.5, 8.0, 3.2  # the ring: centre, radius, band width
TILT = -14.0  # degrees: the ring bobs in the foam
MONO_GAP = 1.4  # themed icon: a gap between head and beer, so they don't merge

# ---- fit: scale K about C0, then move to C1 (the largest scale that stays in the safe zone) ----
K = 0.98
C0 = (54.0, 54.0)
C1 = (58.0, 57.8)


def T(p):
    return (C1[0] + K * (p[0] - C0[0]), C1[1] + K * (p[1] - C0[1]))


def R(p):
    """Tilts a point of the ring's stone about the ring's centre."""
    a = math.radians(TILT)
    dx, dy = p[0] - RCX, p[1] - RCY
    return (RCX + dx * math.cos(a) - dy * math.sin(a), RCY + dx * math.sin(a) + dy * math.cos(a))


def f(v):
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s == "-0" else s


def pt(p):
    q = T(p)
    return f"{f(q[0])},{f(q[1])}"


def arc(r, sweep, to):
    return f"A{f(r * K)},{f(r * K)} 0 0 {sweep} {pt(to)}"


def circle(cx, cy, r):
    c = T((cx, cy))
    r = r * K
    return f"M{f(c[0] - r)},{f(c[1])} A{f(r)},{f(r)} 0 1 1 {f(c[0] + r)},{f(c[1])} A{f(r)},{f(r)} 0 1 1 {f(c[0] - r)},{f(c[1])} Z"


def beer_path(top):
    i = SW / 2
    c = CORNER - i
    return (
        f"M{pt((X0 + i, top))} L{pt((X1 - i, top))} L{pt((X1 - i, Y_BOTTOM - CORNER))} "
        f"{arc(c, 1, (X1 - CORNER, Y_BOTTOM - i))} L{pt((X0 + CORNER, Y_BOTTOM - i))} "
        f"{arc(c, 1, (X0 + i, Y_BOTTOM - CORNER))} Z"
    )


def geometry():
    # Mug, open at the top (the head covers it), and its handle
    glass = (
        f"M{pt((X0, Y_FOAM - 3))} L{pt((X0, Y_BOTTOM - CORNER))} {arc(CORNER, 0, (X0 + CORNER, Y_BOTTOM))} "
        f"L{pt((X1 - CORNER, Y_BOTTOM))} {arc(CORNER, 0, (X1, Y_BOTTOM - CORNER))} L{pt((X1, Y_FOAM - 3))} "
        f"M{pt((X1, H_Y0))} L{pt((X1 + H_OUT - 5, H_Y0))} {arc(5, 1, (X1 + H_OUT, H_Y0 + 5))} "
        f"L{pt((X1 + H_OUT, H_Y1 - 5))} {arc(5, 1, (X1 + H_OUT - 5, H_Y1))} L{pt((X1, H_Y1))}"
    )
    # Head: a rounded band over the rim, bubbles on top, one drip down the outside
    fl, fr = X0 - FOAM_OVER, X1 + FOAM_OVER
    band = (
        f"M{pt((fl + 2.5, FOAM_TOP))} L{pt((fr - 2.5, FOAM_TOP))} {arc(2.5, 1, (fr, FOAM_TOP + 2.5))} "
        f"L{pt((fr, Y_FOAM - 1.5))} {arc(1.5, 1, (fr - 1.5, Y_FOAM))} L{pt((fl + 1.5, Y_FOAM))} "
        f"{arc(1.5, 1, (fl, Y_FOAM - 1.5))} L{pt((fl, FOAM_TOP + 2.5))} {arc(2.5, 1, (fl + 2.5, FOAM_TOP))} Z"
    )
    dx, dw, dl = DRIP
    drip = (
        f"M{pt((dx - dw, Y_FOAM - 1))} L{pt((dx + dw, Y_FOAM - 1))} L{pt((dx + dw, Y_FOAM + dl - dw))} "
        f"{arc(dw, 1, (dx - dw, Y_FOAM + dl - dw))} Z"
    )
    foam = " ".join([band] + [circle(x, FOAM_TOP + 1.5, r) for x, r in BUMPS] + [drip])
    bubbles = " ".join(circle(x, y, r) for x, y, r in [(44, 70, 1.3), (51, 61, 1.0), (57, 72, 1.5), (46, 55, 0.8)])
    # The ring (a circle, so the tilt only moves its stone) and a brilliant-cut stone
    gy = RCY - RR - RSW / 2 + 0.6
    top, girdle, culet = gy - 7.0, gy - 4.2, gy + 1.0
    gem = (
        f"M{pt(R((RCX - 2.9, top)))} L{pt(R((RCX + 2.9, top)))} L{pt(R((RCX + 5.6, girdle)))} "
        f"L{pt(R((RCX, culet)))} L{pt(R((RCX - 5.6, girdle)))} Z"
    )
    gem_shade = f"M{pt(R((RCX - 5.6, girdle)))} L{pt(R((RCX + 5.6, girdle)))} L{pt(R((RCX, culet)))} Z"
    c45 = CORNER * (1 - math.cos(math.radians(45)))
    ext = [  # furthest points, with the half stroke around them, for the safe-zone check
        (T(R((RCX - 2.9, top))), 0),
        (T(R((RCX + 2.9, top))), 0),
        (T(R((RCX + 5.6, girdle))), 0),
        (T(R((RCX - 5.6, girdle))), 0),
        (T((fl, FOAM_TOP + 2.5)), 0),
        (T((BUMPS[0][0] - BUMPS[0][1], FOAM_TOP + 1.5)), 0),
        (T((BUMPS[0][0] - 3.7, FOAM_TOP - 2.2)), 0),
        (T((BUMPS[1][0], FOAM_TOP + 1.5 - BUMPS[1][1])), 0),
        (T((X0 + c45, Y_BOTTOM - c45)), SW / 2 * K),
        (T((X1 - c45, Y_BOTTOM - c45)), SW / 2 * K),
        (T((X1 + H_OUT, H_Y0 + 5)), SW / 2 * K),
        (T((X1 + H_OUT, H_Y1 - 5)), SW / 2 * K),
        (T((X1 + H_OUT - 1.5, H_Y1 - 1.5)), SW / 2 * K),
    ]
    return dict(
        glass=glass,
        beer=beer_path(Y_FOAM),
        beer_mono=beer_path(Y_FOAM + MONO_GAP),
        foam=foam,
        bubbles=bubbles,
        ring=circle(RCX, RCY, RR),
        gem=gem,
        gem_shade=gem_shade,
        gold=(T((X0, Y_FOAM)), T((X0 + 6, Y_BOTTOM))),
        ext=ext,
    )


def check():
    return max(math.dist(p, (54, 54)) + r for p, r in geometry()["ext"])


# ---------------------------------------------------------------- SVG
def svg(frame="full", mono=False):
    """frame: 'full' = 0..108, 'visible' = 18..90 (what launchers show), 'favicon' = 14..94 with rounded corners."""
    g = geometry()
    vb = {"full": "0 0 108 108", "visible": "18 18 72 72", "favicon": "14 14 80 80"}[frame]
    (gx1, gy1), (gx2, gy2) = g["gold"]
    defs = (
        f'<linearGradient id="bg" x1="0" y1="0" x2="108" y2="108" gradientUnits="userSpaceOnUse">'
        f'<stop offset="0" stop-color="{NIGHT_SUNKEN}"/><stop offset="1" stop-color="{NIGHT}"/></linearGradient>'
        f'<radialGradient id="glow" cx="54" cy="46" r="44" gradientUnits="userSpaceOnUse">'
        f'<stop offset="0" stop-color="{CORAL}" stop-opacity="0.3"/><stop offset="1" stop-color="{CORAL}" stop-opacity="0"/></radialGradient>'
        f'<linearGradient id="beer" x1="{f(gx1)}" y1="{f(gy1)}" x2="{f(gx2)}" y2="{f(gy2)}" gradientUnits="userSpaceOnUse">'
        f'<stop offset="0" stop-color="{SUNSHINE}"/><stop offset="0.6" stop-color="{TANGERINE}"/><stop offset="1" stop-color="{AMBER}"/></linearGradient>'
    )
    sw, rsw = f(SW * K), f(RSW * K)
    if mono:
        body = '<rect width="108" height="108" fill="#fff"/>'
        body += f'<path fill="#000" d="{g["beer_mono"]}"/>'
        glass = foam = ring = gem = "#000"
    else:
        if frame == "favicon":
            r = '<rect x="14" y="14" width="80" height="80" rx="19" fill="url(#{})"/>'
        else:
            r = '<rect width="108" height="108" fill="url(#{})"/>'
        body = r.format("bg") + r.format("glow")
        body += f'<path fill="url(#beer)" d="{g["beer"]}"/>'
        body += f'<path fill="{PAPER}" fill-opacity="0.55" d="{g["bubbles"]}"/>'
        glass, foam, ring, gem = PAPER, PAPER, SUNSHINE, PAPER
    body += f'<path fill="none" stroke="{glass}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round" d="{g["glass"]}"/>'
    # The ring goes under the head: its lower part sits in the foam.
    body += f'<path fill="none" stroke="{ring}" stroke-width="{rsw}" d="{g["ring"]}"/>'
    body += f'<path fill="{gem}" d="{g["gem"]}"/>'
    if not mono:
        body += f'<path fill="{INK}" fill-opacity="0.18" d="{g["gem_shade"]}"/>'
    body += f'<path fill="{foam}" d="{g["foam"]}"/>'
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}"><defs>{defs}</defs>{body}</svg>'


# ---------------------------------------------------------------- Android vector drawables
HEAD = (
    '<?xml version="1.0" encoding="utf-8"?>\n'
    '<vector xmlns:android="http://schemas.android.com/apk/res/android"{aapt}\n'
    '    android:width="{size}dp"\n    android:height="{size}dp"\n'
    '    android:viewportWidth="{size}"\n    android:viewportHeight="{size}">\n'
)
AAPT = '\n    xmlns:aapt="http://schemas.android.com/aapt"'


def argb(hex_, alpha=1.0):
    return f"#{round(alpha * 255):02X}{hex_[1:].upper()}"


def beer_fill(indent):
    (gx1, gy1), (gx2, gy2) = geometry()["gold"]
    i = " " * indent
    return (
        f'{i}<aapt:attr name="android:fillColor">\n'
        f'{i}    <gradient android:type="linear" android:startX="{f(gx1)}" android:startY="{f(gy1)}" android:endX="{f(gx2)}" android:endY="{f(gy2)}">\n'
        f'{i}        <item android:offset="0" android:color="{argb(SUNSHINE)}" />\n'
        f'{i}        <item android:offset="0.6" android:color="{argb(TANGERINE)}" />\n'
        f'{i}        <item android:offset="1" android:color="{argb(AMBER)}" />\n'
        f"{i}    </gradient>\n{i}</aapt:attr>\n"
    )


def drawing(indent):
    """The foreground elements, in paint order, as vector <path>s."""
    g = geometry()
    i = " " * indent
    return (
        f"{i}<!-- Beer, and a few bubbles in it -->\n"
        f'{i}<path android:pathData="{g["beer"]}">\n'
        + beer_fill(indent + 4)
        + f"{i}</path>\n"
        f'{i}<path android:fillColor="{argb(PAPER, 0.55)}" android:pathData="{g["bubbles"]}" />\n'
        f"{i}<!-- Mug and handle -->\n"
        f'{i}<path android:strokeColor="{argb(PAPER)}" android:strokeWidth="{f(SW * K)}" android:strokeLineJoin="round" android:strokeLineCap="round"\n'
        f'{i}    android:pathData="{g["glass"]}" />\n'
        f"{i}<!-- Engagement ring, under the head so it sits in the foam: band, stone, stone shading -->\n"
        f'{i}<path android:strokeColor="{argb(SUNSHINE)}" android:strokeWidth="{f(RSW * K)}" android:pathData="{g["ring"]}" />\n'
        f'{i}<path android:fillColor="{argb(PAPER)}" android:pathData="{g["gem"]}" />\n'
        f'{i}<path android:fillColor="{argb(INK, 0.18)}" android:pathData="{g["gem_shade"]}" />\n'
        f"{i}<!-- Head of foam -->\n"
        f'{i}<path android:fillColor="{argb(PAPER)}" android:pathData="{g["foam"]}" />\n'
    )


def android_background():
    return (
        HEAD.format(aapt=AAPT, size=108)
        + "    <!-- Night: ink gradient with a soft coral glow behind the mug. -->\n"
        '    <path android:pathData="M0,0h108v108h-108z">\n'
        '        <aapt:attr name="android:fillColor">\n'
        '            <gradient android:type="linear" android:startX="0" android:startY="0" android:endX="108" android:endY="108"\n'
        f'                android:startColor="{argb(NIGHT_SUNKEN)}" android:endColor="{argb(NIGHT)}" />\n'
        "        </aapt:attr>\n    </path>\n"
        '    <path android:pathData="M0,0h108v108h-108z">\n'
        '        <aapt:attr name="android:fillColor">\n'
        '            <gradient android:type="radial" android:centerX="54" android:centerY="46" android:gradientRadius="44"\n'
        f'                android:startColor="{argb(CORAL, 0.3)}" android:endColor="{argb(CORAL, 0)}" />\n'
        "        </aapt:attr>\n    </path>\n</vector>\n"
    )


def android_foreground():
    return HEAD.format(aapt=AAPT, size=108) + drawing(4) + "</vector>\n"


def android_monochrome():
    g = geometry()
    black = "#FF000000"
    return (
        HEAD.format(aapt="", size=108)
        + "    <!-- Themed icon: the same mug, ring and head as one silhouette, the beer stopping short of the head. -->\n"
        f'    <path android:fillColor="{black}" android:pathData="{g["beer_mono"]}" />\n'
        f'    <path android:strokeColor="{black}" android:strokeWidth="{f(SW * K)}" android:strokeLineJoin="round" android:strokeLineCap="round"\n'
        f'        android:pathData="{g["glass"]}" />\n'
        f'    <path android:strokeColor="{black}" android:strokeWidth="{f(RSW * K)}" android:pathData="{g["ring"]}" />\n'
        f'    <path android:fillColor="{black}" android:pathData="{g["gem"]}" />\n'
        f'    <path android:fillColor="{black}" android:pathData="{g["foam"]}" />\n'
        "</vector>\n"
    )


def compose_mark():
    """The mark for in-app use (Compose resources): the visible 72x72 area, with rounded corners."""
    rr = "M34,18h40a16,16 0,0 1,16 16v40a16,16 0,0 1,-16 16h-40a16,16 0,0 1,-16 -16v-40a16,16 0,0 1,16 -16z"
    decl, vector = HEAD.format(aapt=AAPT, size=72).split("\n", 1)
    return (
        decl
        + "\n<!-- The app icon (androidApp/src/main/res/drawable/ic_launcher_*.xml), cropped to the area launchers show, with rounded corners.\n"
        "     Generated by scripts/app_icon/pint_and_ring.py. -->\n"
        + vector
        + '    <group android:translateX="-18" android:translateY="-18">\n'
        f'        <path android:pathData="{rr}">\n'
        '            <aapt:attr name="android:fillColor">\n'
        '                <gradient android:type="linear" android:startX="18" android:startY="18" android:endX="90" android:endY="90"\n'
        f'                    android:startColor="{argb(NIGHT_SUNKEN)}" android:endColor="{argb(NIGHT)}" />\n'
        "            </aapt:attr>\n        </path>\n"
        + drawing(8)
        + "    </group>\n</vector>\n"
    )


if __name__ == "__main__":
    repo = pathlib.Path(__file__).resolve().parents[2]
    worst = check()
    if worst > 33:
        sys.exit(f"The icon reaches {worst:.2f} from the centre: outside the 33-unit safe zone, a round mask would clip it.")
    res = repo / "androidApp/src/main/res/drawable"
    (res / "ic_launcher_background.xml").write_text(android_background())
    (res / "ic_launcher_foreground.xml").write_text(android_foreground())
    (res / "ic_launcher_monochrome.xml").write_text(android_monochrome())
    (repo / "core/designsystem/src/commonMain/composeResources/drawable/app_mark.xml").write_text(compose_mark())
    (repo / "webApp/src/wasmJsMain/resources/favicon.svg").write_text(svg("favicon") + "\n")
    out = repo / "build/app_icon"
    out.mkdir(parents=True, exist_ok=True)
    (out / "full.svg").write_text(svg("full"))
    (out / "visible.svg").write_text(svg("visible"))
    (out / "mono.svg").write_text(svg("full", mono=True))
    print(f"Icon written (furthest point {worst:.2f} from the centre; safe zone 33). Next: node scripts/app_icon/render_pngs.js")
