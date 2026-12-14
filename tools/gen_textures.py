#!/usr/bin/env python3
"""Generates every texture of Quillfarer (item, GUI sheet, mod icon). Original artwork, MIT like the rest of the repo.
Run from the repository root:  python3 tools/gen_textures.py
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ASSETS = "src/main/resources/assets/quillfarer/textures"
os.makedirs(f"{ASSETS}/item", exist_ok=True)
os.makedirs(f"{ASSETS}/gui", exist_ok=True)
rng = np.random.default_rng(26)

# ---------- shared bits ----------
def noise(w, h, scale, amp):
    """Smooth value noise in [-amp, amp]."""
    small = rng.random((max(2, h // scale + 2), max(2, w // scale + 2)))
    img = Image.fromarray((small * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC)
    return (np.asarray(img, dtype=np.float32) / 255 - 0.5) * 2 * amp

ICONS = {  # 9x9 bitmaps, '#' = ink
    "all": ["....#....", "....#....", "...###...", "..##.##..", "###...###", "..##.##..", "...###...", "....#....", "....#...."],
    "biome": ["....#....", "...###...", "..#####..", "...###...", "..#####..", ".#######.", "....#....", "....#....", "...###..."],
    "structure": ["#.#.#.#.#", "#########", ".#######.", ".#.###.#.", ".#.###.#.", ".#..#..#.", ".#.###.#.", ".#######.", "#########"],
    "advancement": ["....#....", "....#....", "...###...", "#########", ".#######.", "..#####..", "..#####..", ".###.###.", ".#.....#."],
    "boss": ["#...#...#", "##.###.##", "#########", "#########", ".#######.", ".#######.", ".#######.", ".........", "........."],
    "death": ["..#####..", ".#######.", "##.###.##", "##.###.##", "#########", ".###.###.", "..#####..", "..#.#.#..", "..#####.."],
    "milestone": ["....#....", ".#..#..#.", "..#####..", "...###...", "##.###.##", "...###...", "..#####..", ".#..#..#.", "....#...."],
}
ORDER = ["all", "biome", "structure", "advancement", "boss", "death", "milestone"]
TAB_COLORS = {  # base colour of each bookmark tab
    "all": (214, 168, 70), "biome": (88, 150, 84), "structure": (122, 128, 148), "advancement": (140, 92, 168),
    "boss": (176, 62, 58), "death": (74, 66, 76), "milestone": (222, 128, 52),
}
INK = (74, 50, 32, 255)

def put_icon(img, name, x, y, color):
    px = img.load()
    for j, row in enumerate(ICONS[name]):
        for i, c in enumerate(row):
            if c == "#":
                px[x + i, y + j] = color

# ---------- 1. item texture 16x16 ----------
def make_item():
    P = {
        "o": (24, 34, 31), "d": (30, 66, 56), "m": (46, 92, 78), "l": (72, 130, 108), "g": (236, 196, 96),
        "G": (178, 132, 52), "p": (240, 229, 196), "q": (206, 190, 148), "r": (196, 54, 54), "R": (138, 34, 40),
    }
    art = [
        "................",
        "..oooooooooooo..",
        ".oGlllllllllllo.",
        ".ogmmmmmmmmmmgop",
        ".odmmmmgmmmmmdop",
        ".odmmmmgmmmmmdop",
        ".odmmmgggmmmmdop",
        ".odmmgggggmmmdop",
        ".odmmmgggmmmmdop",
        ".odmmmmgmmmmmdop",
        ".odmmmmgmmmmmdop",
        ".ogmmmmmmmmmmgop",
        ".oGdddddddddddoq",
        "..ooooooooooorRq",
        "...qqqqqqqqqqrR.",
        ".............rR.",
    ]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(art):
        for x, c in enumerate(row):
            if c in P:
                px[x, y] = P[c] + (255,)
    img.save(f"{ASSETS}/item/journal.png")
    return img

# ---------- 2. GUI sheet 512x256 ----------
BOOK_W, BOOK_H = 300, 180

def parchment(w, h):
    base = np.zeros((h, w, 3), np.float32)
    base[:] = (236, 222, 184)
    n = noise(w, h, 18, 7) + noise(w, h, 5, 3) + rng.normal(0, 1.6, (h, w))
    fib = noise(w, h, 2, 2)
    base += (n + fib)[..., None]
    yy, xx = np.mgrid[0:h, 0:w]
    edge = np.minimum.reduce([xx, yy, w - 1 - xx, h - 1 - yy]).astype(np.float32)
    base -= (np.clip(14 - edge, 0, 14) ** 2 / 14.0)[..., None] * np.array([1.2, 1.6, 2.4])
    return base

def make_gui():
    S = 4  # supersampling for the smooth ornaments
    sheet = Image.new("RGBA", (512, 256), (0, 0, 0, 0))

    # --- leather cover with rounded corners
    cover = np.zeros((BOOK_H, BOOK_W, 3), np.float32)
    cover[:] = (38, 82, 70)
    cover += (noise(BOOK_W, BOOK_H, 6, 6) + rng.normal(0, 2.2, (BOOK_H, BOOK_W)))[..., None] * np.array([0.8, 1.0, 0.9])
    cover_img = Image.fromarray(np.clip(cover, 0, 255).astype(np.uint8)).convert("RGBA")
    mask = Image.new("L", (BOOK_W * S, BOOK_H * S), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, BOOK_W * S - 1, BOOK_H * S - 1), radius=9 * S, fill=255)
    mask = mask.resize((BOOK_W, BOOK_H), Image.LANCZOS)
    cover_img.putalpha(mask)

    # --- gold stitching + corner flourishes + embossed edge, drawn big then reduced
    big = Image.new("RGBA", (BOOK_W * S, BOOK_H * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    gold, gold_d = (232, 190, 92, 255), (170, 124, 48, 255)
    d.rounded_rectangle((3 * S, 3 * S, (BOOK_W - 4) * S, (BOOK_H - 4) * S), radius=7 * S, outline=gold_d, width=S // 2)
    for x in range(14, BOOK_W - 14, 6):
        for y in (2, BOOK_H - 3):
            d.ellipse((x * S, y * S, x * S + S, y * S + S), fill=gold)
    for y in range(14, BOOK_H - 14, 6):
        for x in (2, BOOK_W - 3):
            d.ellipse((x * S, y * S, x * S + S, y * S + S), fill=gold)
    for (cx, cy, sx, sy) in ((7, 7, 1, 1), (BOOK_W - 8, 7, -1, 1), (7, BOOK_H - 8, 1, -1), (BOOK_W - 8, BOOK_H - 8, -1, -1)):
        pts = [(cx, cy), (cx + 8 * sx, cy), (cx + 5 * sx, cy + 2 * sy), (cx + 2 * sx, cy + 5 * sy), (cx, cy + 8 * sy)]
        d.polygon([(px_ * S, py_ * S) for px_, py_ in pts], fill=gold)
        d.ellipse(((cx + 3 * sx - 1) * S, (cy + 3 * sy - 1) * S, (cx + 3 * sx + 1) * S, (cy + 3 * sy + 1) * S), fill=gold_d)
    deco = big.resize((BOOK_W, BOOK_H), Image.LANCZOS)
    cover_img.alpha_composite(deco)

    # --- the two pages
    PX0, PX1, PY0, PY1 = 8, 292, 8, 172  # page block (both pages)
    pw, ph = PX1 - PX0, PY1 - PY0
    pages = parchment(pw, ph)
    mid = pw // 2
    xx = np.arange(pw, dtype=np.float32)
    dist = np.minimum(np.abs(xx - mid), 40)
    shade = (1 - dist / 40.0) ** 2.2 * 46  # spine shadow
    pages -= shade[None, :, None] * np.array([0.9, 1.0, 1.2])
    pg = Image.fromarray(np.clip(pages, 0, 255).astype(np.uint8)).convert("RGBA")

    # watermark compass rose on the left page, faint, plus header/footer ornaments
    wm = Image.new("RGBA", (pw * S, ph * S), (0, 0, 0, 0))
    wd = ImageDraw.Draw(wm)
    cx, cy, R = (mid // 2) * S, int(ph * 0.60) * S, 40 * S
    ink = (112, 82, 52, 38)
    wd.ellipse((cx - R, cy - R, cx + R, cy + R), outline=ink, width=S)
    wd.ellipse((cx - R * 0.78, cy - R * 0.78, cx + R * 0.78, cy + R * 0.78), outline=ink, width=S // 2)
    for ang in range(0, 360, 45):
        import math
        a = math.radians(ang)
        length = R * (1.0 if ang % 90 == 0 else 0.62)
        w_ = R * (0.13 if ang % 90 == 0 else 0.07)
        tip = (cx + math.sin(a) * length, cy - math.cos(a) * length)
        l = (cx + math.cos(a) * w_, cy + math.sin(a) * w_)
        r = (cx - math.cos(a) * w_, cy - math.sin(a) * w_)
        wd.polygon([tip, l, r], fill=(112, 82, 52, 46))
    # header rule with a diamond, on both pages
    for pageX in (mid // 2, mid + mid // 2):
        y = 22 * S
        x0, x1 = (pageX - 59) * S, (pageX + 59) * S
        wd.line((x0, y, pageX * S - 6 * S, y), fill=(120, 86, 52, 150), width=S // 2)
        wd.line((pageX * S + 6 * S, y, x1, y), fill=(120, 86, 52, 150), width=S // 2)
        wd.polygon([(pageX * S, y - 3 * S), (pageX * S + 3 * S, y), (pageX * S, y + 3 * S), (pageX * S - 3 * S, y)], fill=(150, 104, 50, 210))
        yb = (ph - 20) * S
        wd.line(((pageX - 22) * S, yb, (pageX + 22) * S, yb), fill=(120, 86, 52, 90), width=S // 2)
    wm = wm.resize((pw, ph), Image.LANCZOS)
    pg.alpha_composite(wm)
    # page-stack lines on the outer edges
    pxl = pg.load()
    for k, a in ((0, 70), (1, 40), (2, 20)):
        for y in range(ph):
            for x in (k, pw - 1 - k):
                r, g, b, _ = pxl[x, y]
                pxl[x, y] = (int(r * (1 - a / 255)), int(g * (1 - a / 255)), int(b * (1 - a / 255)), 255)
    cover_img.alpha_composite(pg, (PX0, PY0))

    # red ribbon bookmark hanging over the spine at the top
    big = Image.new("RGBA", (BOOK_W * S, BOOK_H * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    rx0, rx1, ry1 = 144 * S, 156 * S, 34 * S
    d.polygon([(rx0, 0), (rx1, 0), (rx1, ry1), (150 * S, ry1 - 6 * S), (rx0, ry1)], fill=(176, 48, 52, 255))
    d.line((rx0 + S, 0, rx0 + S, ry1 - S), fill=(210, 84, 84, 255), width=S // 2)
    d.line((rx1 - S, 0, rx1 - S, ry1 - S), fill=(120, 30, 36, 255), width=S // 2)
    ribbon = big.resize((BOOK_W, BOOK_H), Image.LANCZOS)
    cover_img.alpha_composite(ribbon)
    sheet.alpha_composite(cover_img, (0, 0))

    # --- bookmark tabs: row y=190 normal (24x20), row y=212 selected (28x20); cell width 32
    for i, name in enumerate(ORDER):
        base = TAB_COLORS[name]
        for row, (w, y0, bright) in enumerate(((24, 190, 0.0), (28, 212, 0.18))):
            tab = Image.new("RGBA", (w, 20), (0, 0, 0, 0))
            arr = np.zeros((20, w, 4), np.uint8)
            col = np.array([min(255, c + (255 - c) * bright) for c in base])
            for yy_ in range(20):
                arr[yy_, :, :3] = np.clip(col * (1.0 - 0.18 * abs(yy_ - 10) / 10.0), 0, 255)
            arr[:, :, 3] = 255
            tab = Image.fromarray(arr, "RGBA")
            tm = Image.new("L", (w * S, 20 * S), 0)
            ImageDraw.Draw(tm).rounded_rectangle((-8 * S, 0, w * S - 1, 20 * S - 1), radius=5 * S, fill=255)
            tab.putalpha(tm.resize((w, 20), Image.LANCZOS))
            td = ImageDraw.Draw(tab)
            td.line((0, 0, w - 4, 0), fill=(255, 255, 255, 70))
            td.line((0, 19, w - 4, 19), fill=(0, 0, 0, 90))
            put_icon(tab, name, 8 if row == 0 else 10, 5, (252, 246, 228, 255))
            sheet.alpha_composite(tab, (i * 32, y0))

    # --- page arrows (18x10), normal/hover, prev then next
    def arrow(flip, hover):
        img = Image.new("RGBA", (18, 10), (0, 0, 0, 0))
        ad = ImageDraw.Draw(img)
        fill = (150, 92, 36, 255) if hover else (96, 66, 40, 255)
        pts = [(1, 5), (8, 0), (8, 3), (17, 3), (17, 6), (8, 6), (8, 9)]
        pts = [(x, y) for x, y in pts]
        ad.polygon(pts, fill=fill)
        return img.transpose(Image.FLIP_LEFT_RIGHT) if flip else img
    sheet.alpha_composite(arrow(False, False), (0, 236))   # prev
    sheet.alpha_composite(arrow(False, True), (20, 236))   # prev hover
    sheet.alpha_composite(arrow(True, False), (40, 236))   # next
    sheet.alpha_composite(arrow(True, True), (60, 236))    # next hover

    # --- 9x9 ink icons for the entries, x = 100 + 10*i, y = 236
    for i, name in enumerate(ORDER):
        put_icon(sheet, name, 100 + 10 * i, 236, INK)

    sheet.save(f"{ASSETS}/gui/journal.png")
    return sheet

# ---------- 3. mod icon ----------
def make_icon(item):
    size = 512
    bg = np.zeros((size, size, 3), np.float32)
    yy, xx = np.mgrid[0:size, 0:size]
    t = (yy / size)
    bg[..., 0] = 32 + 30 * t
    bg[..., 1] = 74 + 34 * t
    bg[..., 2] = 66 + 26 * t
    bg += noise(size, size, 40, 5)[..., None]
    img = Image.fromarray(np.clip(bg, 0, 255).astype(np.uint8)).convert("RGBA")
    big = item.resize((384, 384), Image.NEAREST)
    shadow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    shadow.paste((0, 0, 0, 110), (64 + 14, 64 + 18), big.split()[3])
    shadow = shadow.filter(ImageFilter.GaussianBlur(10))
    img.alpha_composite(shadow)
    img.alpha_composite(big, (64, 64))
    img.convert("RGB").save("src/main/resources/assets/quillfarer/icon.png")

if __name__ == "__main__":
    item_img = make_item()
    make_gui()
    make_icon(item_img)
    print("textures written")
