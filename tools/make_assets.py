#!/usr/bin/env python3
"""CoconPad icon + preview mock (original artwork, Pillow)."""
from PIL import Image, ImageDraw, ImageFont
import os

ROOT = os.path.expanduser("~/workspace/coconpad")

def font(size, bold=False, mono=False):
    paths = []
    if mono:
        paths = ["/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf" if bold
                 else "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"]
    else:
        paths = ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold
                 else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"]
    for p in paths:
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()

# ---------- Icon: green notepad page + pencil, original ----------
S = 512
img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
# rounded square background deep green
d.rounded_rectangle([16, 16, S-16, S-16], radius=96, fill=(24, 92, 46, 255))
d.rounded_rectangle([16, 16, S-16, S-16], radius=96, outline=(120, 220, 140, 255), width=6)
# page
d.rounded_rectangle([120, 84, 356, 428], radius=18, fill=(250, 250, 244, 255))
# folded corner
d.polygon([(300, 84), (356, 140), (300, 140)], fill=(210, 225, 210, 255))
# text lines (code-ish colors)
lines = [(150, 150, 300, (86, 156, 214)), (150, 196, 330, (60, 60, 60)),
         (178, 242, 316, (46, 139, 46)), (178, 288, 290, (60, 60, 60)),
         (150, 334, 262, (163, 21, 21)), (150, 380, 310, (60, 60, 60))]
for x0, y, x1, c in lines:
    d.rounded_rectangle([x0, y, x1, y+18], radius=9, fill=c+(255,))
# pencil diagonal bottom-right
import math
cx, cy, L, W, ang = 372, 356, 210, 44, math.radians(45)
dx, dy = math.cos(ang), math.sin(ang)
px, py = -dy, dx
def pt(a, b): return (cx + a*dx + b*px, cy + a*dy + b*py)
d.polygon([pt(-L/2, -W/2), pt(L/2-40, -W/2), pt(L/2-40, W/2), pt(-L/2, W/2)], fill=(245, 176, 65, 255))
d.polygon([pt(L/2-40, -W/2), pt(L/2, 0), pt(L/2-40, W/2)], fill=(240, 220, 190, 255))
d.polygon([pt(L/2-14, -8), pt(L/2, 0), pt(L/2-14, 8)], fill=(40, 40, 40, 255))
d.polygon([pt(-L/2, -W/2), pt(-L/2+26, -W/2), pt(-L/2+26, W/2), pt(-L/2, W/2)], fill=(235, 130, 150, 255))
os.makedirs(f"{ROOT}/res/drawable", exist_ok=True)
img.save(f"{ROOT}/res/drawable/icon.png")
print("icon ok")

# ---------- Preview mock ----------
W, H = 1280, 800
bg = (30, 30, 30); bar = (51, 51, 51); gutter_bg = (37, 37, 38)
img = Image.new("RGB", (W, H), bg)
d = ImageDraw.Draw(img)
# toolbar
d.rectangle([0, 0, W, 64], fill=bar)
d.text((18, 16), "CoconPad", font=font(28, bold=True), fill=(255, 255, 255))
x = 190
for label in ["Baru", "Buka", "Simpan", "Cari", "↩", "↪", "☰ Menu"]:
    d.text((x, 18), label, font=font(24), fill=(240, 240, 240))
    x += int(d.textlength(label, font=font(24))) + 42
# tabs
tabs = [("● MainActivity.java", True), ("catatan.txt", False), ("script.py", False)]
x = 0
for name, active in tabs:
    w = int(d.textlength(name, font=font(23))) + 70
    d.rectangle([x, 64, x+w, 112], fill=(30, 30, 30) if active else (45, 45, 45))
    d.text((x+16, 76), name, font=font(23), fill=(230, 230, 230) if active else (150, 150, 150))
    d.text((x+w-34, 76), "✕", font=font(22), fill=(150, 150, 150))
    x += w + 3
d.text((x+14, 72), "+", font=font(32, bold=True), fill=(78, 201, 78))
# gutter + code
code = [
    [("package ", (86,156,214)), ("com.crismas.coconpad;", (212,212,212))],
    [],
    [("// Editor gaya Notepad++ untuk Android", (106,153,85))],
    [("public class ", (86,156,214)), ("MainActivity ", (78,201,176)), ("extends ", (86,156,214)), ("Activity {", (212,212,212))],
    [("    String nama = ", (212,212,212)), ('"CoconPad"', (206,145,120)), (";", (212,212,212))],
    [("    int versi = ", (212,212,212)), ("1", (181,206,168)), (";", (212,212,212))],
    [],
    [("    void ", (86,156,214)), ("sapa", (220,220,170)), ("() {", (212,212,212))],
    [("        if ", (86,156,214)), ("(versi > ", (212,212,212)), ("0", (181,206,168)), (") {", (212,212,212))],
    [("            toast(", (212,212,212)), ('"Halo, bro!"', (206,145,120)), (");", (212,212,212))],
    [("        }", (212,212,212))],
    [("    }", (212,212,212))],
    [("}", (212,212,212))],
]
top, lh, gw = 128, 40, 76
d.rectangle([0, 112, gw, H-44], fill=gutter_bg)
# current line highlight (line 9)
d.rectangle([gw, top+8*lh-4, W, top+9*lh-4], fill=(42, 45, 46))
for i, line in enumerate(code):
    y = top + i*lh
    num = str(i+1)
    d.text((gw-14-d.textlength(num, font=font(24, mono=True)), y), num,
           font=font(24, mono=True), fill=(133, 133, 133))
    cx = gw + 22
    for text, color in line:
        d.text((cx, y), text, font=font(25, mono=True), fill=color)
        cx += d.textlength(text, font=font(25, mono=True))
# status bar
d.rectangle([0, H-44, W, H], fill=bar)
d.text((16, H-36), "Ln 9, Kol 13    •    13 baris, 248 karakter    •    Java    •    UTF-8    •    ● belum disimpan",
       font=font(21), fill=(255, 255, 255))
os.makedirs(f"{ROOT}/out", exist_ok=True)
img.save(f"{ROOT}/out/preview-coconpad-v1.png")
print("preview ok")
