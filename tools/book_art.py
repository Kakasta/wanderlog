"""Pixel art of the Quillfarer logbook: the 16x16 item sprite and the face textures used by the 3D icon render.
Original artwork. Shared by gen_textures.py and gen_icon.py."""
from PIL import Image

P = {  # palette
    "o": (16, 28, 26),      # outline
    "d": (24, 56, 48),      # leather, shadow
    "m": (40, 86, 72),      # leather, base
    "l": (64, 120, 100),    # leather, light
    "h": (96, 156, 128),    # leather, highlight
    "g": (246, 206, 100),   # gold
    "G": (176, 128, 48),    # gold, shadow
    "w": (255, 244, 200),   # gold, gleam
    "p": (246, 236, 208),   # page
    "q": (206, 190, 150),   # page, shade
    "r": (204, 58, 58),     # ribbon
    "R": (138, 34, 42),     # ribbon, shade
}


def _put(img, x, y, key):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), P[key] + (255,))


def cover_interior(iw, ih):
    """The front cover without any outline: leather, spine ridge, gold corners and the compass star."""
    img = Image.new("RGBA", (iw, ih), (0, 0, 0, 0))
    for y in range(ih):
        for x in range(iw):
            _put(img, x, y, "m")
    for y in range(ih):                      # spine: dark edge then a light ridge
        _put(img, 0, y, "d")
        _put(img, 1, y, "l")
    for x in range(2, iw):                   # light from the top left
        _put(img, x, 0, "l")
        _put(img, x, ih - 1, "d")
    for y in range(1, ih):
        _put(img, iw - 1, y, "d")
    _put(img, 2, 1, "h")
    for y in (3, ih - 4):                    # gold bands across the spine
        _put(img, 0, y, "G")
        _put(img, 1, y, "g")
    x0, x1, y0, y1 = 3, iw - 2, 2, ih - 2    # gold corner brackets
    for cx, cy, sx, sy in ((x0, y0, 1, 1), (x1, y0, -1, 1), (x0, y1, 1, -1), (x1, y1, -1, -1)):
        for dx, dy in ((0, 0), (sx, 0), (0, sy)):
            _put(img, cx + dx, cy + dy, "g")
    cx, cy = (2 + iw - 1) // 2, (ih - 1) // 2
    star = [(0, -2), (0, -1), (0, 1), (0, 2), (-2, 0), (-1, 0), (1, 0), (2, 0),
            (-1, -1), (1, -1), (-1, 1), (1, 1)]
    for dx, dy in star:
        _put(img, cx + dx, cy + dy, "g")
    _put(img, cx, cy, "w")
    return img


def cover_with_outline():
    inner = cover_interior(11, 12)
    img = Image.new("RGBA", (13, 14), (0, 0, 0, 0))
    for x in range(1, 12):
        _put(img, x, 0, "o")
        _put(img, x, 13, "o")
    for y in range(1, 13):
        _put(img, 0, y, "o")
        _put(img, 12, y, "o")
    img.alpha_composite(inner, (1, 1))
    return img


def item_sprite():
    """16x16 inventory sprite: closed logbook seen from the front and a little from the right."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    img.alpha_composite(cover_with_outline(), (0, 0))
    for y in range(1, 14):                   # page block on the right
        _put(img, 13, y, "p")
        _put(img, 14, y, "q")
        _put(img, 15, y, "o")
    _put(img, 13, 0, "o")
    _put(img, 14, 0, "o")
    for x in range(1, 15):                   # page block along the bottom
        _put(img, x, 14, "q" if x % 2 == 0 else "p")
    for x in range(1, 16):
        _put(img, x, 15, "o")
    for y in (14, 15):                       # red ribbon bookmark hanging out
        _put(img, 9, y, "r")
        _put(img, 10, y, "R")
    return img


def face_front():
    return cover_interior(13, 14)


def face_right(depth=4, height=14):
    img = Image.new("RGBA", (depth, height), (0, 0, 0, 0))
    for y in range(height):
        _put(img, 0, y, "d")
        _put(img, depth - 1, y, "d")
        for x in range(1, depth - 1):
            _put(img, x, y, "p" if x % 2 == 1 else "q")
    return img


def face_top(width=13, depth=4):
    img = Image.new("RGBA", (width, depth), (0, 0, 0, 0))
    for x in range(width):
        _put(img, x, 0, "d")                 # back board
        _put(img, x, depth - 1, "l")         # front board
        for y in range(1, depth - 1):
            _put(img, x, y, "p" if y % 2 == 1 else "q")
    for y in range(depth):                   # the spine runs along the left
        _put(img, 0, y, "d")
        _put(img, 1, y, "l" if y in (0, depth - 1) else "m")
    return img
