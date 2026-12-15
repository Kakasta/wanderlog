#!/usr/bin/env python3
"""Renders the Quillfarer mod icon: the logbook as a small 3D model in the look of Minecraft items (low-resolution
face textures, block-style shading), then lit and framed. Original artwork.
Usage: python3 tools/gen_icon.py [output.png]
"""
import math
import sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

sys.path.insert(0, __file__.rsplit("/", 1)[0] if "/" in __file__ else ".")
import book_art as art

YAW, PITCH = math.radians(-33), math.radians(24)
CANVAS = 1024


def rotate(p):
    x, y, z = p
    cy, sy = math.cos(YAW), math.sin(YAW)
    x1, z1 = cy * x + sy * z, -sy * x + cy * z
    cp, sp = math.cos(PITCH), math.sin(PITCH)
    return x1, cp * y - sp * z1, sp * y + cp * z1


class Scene:
    def __init__(self, scale, cx, cy):
        self.scale, self.cx, self.cy = scale, cx, cy
        self.img = Image.new("RGBA", (CANVAS, CANVAS), (0, 0, 0, 0))

    def screen(self, p):
        x, y, _ = rotate(p)
        return self.cx + self.scale * x, self.cy - self.scale * y

    def face(self, tex, origin, u, v, shade):
        """Draws a texture on a parallelogram: origin = top-left corner, u = right edge, v = down edge (3D vectors)."""
        tw, th = tex.size
        ox, oy = self.screen(origin)
        ux, uy = self.screen([origin[i] + u[i] for i in range(3)])
        vx, vy = self.screen([origin[i] + v[i] for i in range(3)])
        m = np.array([[(ux - ox) / tw, (vx - ox) / th], [(uy - oy) / tw, (vy - oy) / th]])
        inv = np.linalg.inv(m)
        off = -inv @ np.array([ox, oy])
        data = (inv[0, 0], inv[0, 1], off[0], inv[1, 0], inv[1, 1], off[1])
        layer = tex.transform((CANVAS, CANVAS), Image.AFFINE, data, resample=Image.NEAREST)
        arr = np.asarray(layer, dtype=np.float32).copy()
        arr[..., :3] = np.clip(arr[..., :3] * shade, 0, 255)
        self.img.alpha_composite(Image.fromarray(arr.astype(np.uint8), "RGBA"))

    def box(self, cx, cy, cz, w, h, d, front, right, top, shades=(0.94, 0.80, 1.08)):
        x0, x1, y0, y1, z0, z1 = cx - w / 2, cx + w / 2, cy - h / 2, cy + h / 2, cz - d / 2, cz + d / 2
        self.face(top, (x0, y1, z0), (w, 0, 0), (0, 0, d), shades[2])
        self.face(right, (x1, y1, z1), (0, 0, -d), (0, -h, 0), shades[1])
        self.face(front, (x0, y1, z1), (w, 0, 0), (0, -h, 0), shades[0])


def solid(key, size=(2, 2)):
    return Image.new("RGBA", size, art.P[key] + (255,))


def background():
    yy, xx = np.mgrid[0:CANVAS, 0:CANVAS].astype(np.float32)
    r = np.sqrt((xx - CANVAS * 0.5) ** 2 + (yy - CANVAS * 0.46) ** 2) / (CANVAS * 0.72)
    glow = np.clip(1 - r, 0, 1) ** 1.6
    base = np.zeros((CANVAS, CANVAS, 3), np.float32)
    base[...] = (9, 24, 24)
    base += glow[..., None] * np.array([40, 92, 78])
    img = Image.fromarray(np.clip(base, 0, 255).astype(np.uint8)).convert("RGBA")
    rose = Image.new("RGBA", (CANVAS, CANVAS), (0, 0, 0, 0))
    d = ImageDraw.Draw(rose)
    c, R = CANVAS // 2, int(CANVAS * 0.46)
    for rr, w, a in ((R, 6, 46), (int(R * 0.86), 3, 34), (int(R * 0.62), 3, 26)):
        d.ellipse((c - rr, c - rr, c + rr, c + rr), outline=(214, 178, 96, a), width=w)
    for ang in range(0, 360, 45):
        a = math.radians(ang)
        length = R * (1.0 if ang % 90 == 0 else 0.7)
        half = R * (0.06 if ang % 90 == 0 else 0.035)
        tip = (c + math.sin(a) * length, c - math.cos(a) * length)
        l = (c + math.cos(a) * half, c + math.sin(a) * half)
        rt = (c - math.cos(a) * half, c - math.sin(a) * half)
        d.polygon([tip, l, rt], fill=(214, 178, 96, 40))
    img.alpha_composite(rose)
    return img


def sparkle(img, x, y, size, color=(255, 232, 150, 255)):
    px = ImageDraw.Draw(img)
    u = size // 3 or 1
    px.rectangle((x - u // 2, y - size, x + u // 2, y + size), fill=color)
    px.rectangle((x - size, y - u // 2, x + size, y + u // 2), fill=color)
    px.rectangle((x - u, y - u, x + u, y + u), fill=color)


def render(path):
    W, H, D = 13, 14, 4
    scene = Scene(scale=46, cx=CANVAS * 0.50, cy=CANVAS * 0.475)
    # ribbon first so the book hides its upper part and only the hanging end shows
    scene.box(2.2, -H / 2 - 1.2, -0.2, 1.7, 6.2, 0.7, solid("r"), solid("R"), solid("r"))
    scene.box(0, 0, 0, W, H, D, art.face_front(), art.face_right(D, H), art.face_top(W, D))

    book = scene.img
    alpha = book.split()[3]
    shadow = Image.new("RGBA", (CANVAS, CANVAS), (0, 0, 0, 0))
    shadow.paste((0, 0, 0, 150), (22, 34), alpha)
    shadow = shadow.filter(ImageFilter.GaussianBlur(26))
    halo = Image.new("RGBA", (CANVAS, CANVAS), (0, 0, 0, 0))
    halo.paste((255, 214, 120, 90), (0, 0), alpha.filter(ImageFilter.MaxFilter(9)))
    halo = halo.filter(ImageFilter.GaussianBlur(40))

    out = background()
    out.alpha_composite(shadow)
    out.alpha_composite(halo)
    out.alpha_composite(book)
    for x, y, s in ((200, 250, 30), (820, 190, 22), (860, 760, 26), (160, 700, 16), (700, 120, 14)):
        sparkle(out, x, y, s)
    out.convert("RGB").resize((512, 512), Image.LANCZOS).save(path)


if __name__ == "__main__":
    render(sys.argv[1] if len(sys.argv) > 1 else "icon.png")
    print("icon written")
