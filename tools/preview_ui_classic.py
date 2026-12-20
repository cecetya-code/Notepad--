#!/usr/bin/env python3
"""CoconPad classic Notepad++-style UI preview (light + dark). Flat, utilitarian.
No gradients/glow/pills. Square tabs, menu bar, small toolbar icons, segmented status."""
from PIL import Image, ImageDraw, ImageFont

SS = 2
W, H = 1080, 1920
SANS = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"
SANSB = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
MONOB = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"

def F(path, size): return ImageFont.truetype(path, size * SS)

class C:
    def __init__(self, img): self.d = ImageDraw.Draw(img)
    def r(self, box, **kw): self.d.rectangle([v * SS for v in box], **kw)
    def rr(self, box, rad, **kw): self.d.rounded_rectangle([v * SS for v in box], rad * SS, **kw)
    def line(self, pts, fill, w=1): self.d.line([(x * SS, y * SS) for x, y in pts], fill=fill, width=w * SS)
    def txt(self, xy, s, font, fill, anchor="la"): self.d.text((xy[0] * SS, xy[1] * SS), s, font=font, fill=fill, anchor=anchor)
    def tw(self, s, font): return self.d.textlength(s, font=font) / SS
    def ell(self, box, **kw): self.d.ellipse([v * SS for v in box], **kw)
    def poly(self, pts, **kw): self.d.polygon([(x * SS, y * SS) for x, y in pts], **kw)

LIGHT = dict(
    chrome="#F0F0F0", chrome2="#E4E4E4", border="#B4B4B4", border2="#D0D0D0",
    text="#1A1A1A", dim="#555555", editor="#FFFFFF", gutter="#F0F0F0",
    gutnum="#6E6E6E", caret="#E9E9F5", tab_off="#DCDCDC", tab_on="#FFFFFF",
    menu_bg="#FFFFFF", menu_hl="#CCE8FF", status="#F0F0F0", seg="#FFFFFF",
    key="#F7F7F7", key_bd="#C4C4C4", icon="#333333", icon2="#666666",
    kw="#0000FF", com="#008000", string="#808080", num="#FF8000", plain="#000000",
    type_="#000000", accent="#F28C28", dirty="#D32F2F", saved="#2E7D32",
)
DARK = dict(
    chrome="#2D2D30", chrome2="#252526", border="#1B1B1C", border2="#3F3F46",
    text="#E6E6E6", dim="#A8A8A8", editor="#1E1E1E", gutter="#252526",
    gutnum="#858585", caret="#2A2D2E", tab_off="#2D2D30", tab_on="#1E1E1E",
    menu_bg="#2D2D30", menu_hl="#3E3E42", status="#2D2D30", seg="#252526",
    key="#333337", key_bd="#1B1B1C", icon="#D4D4D4", icon2="#9A9A9A",
    kw="#569CD6", com="#6A9955", string="#CE9178", num="#B5CEA8", plain="#D4D4D4",
    type_="#4EC9B0", accent="#F28C28", dirty="#F44747", saved="#6A9955",
)

CODE = [
    [("// CoconPad - sesi dipulihkan otomatis", "com")],
    [("package", "kw"), (" com.crismas.coconpad;", "plain")],
    [],
    [("public", "kw"), (" ", "plain"), ("class", "kw"), (" MainActivity ", "type_"), ("extends", "kw"), (" Activity {", "plain")],
    [("    String nama = ", "plain"), ('"CoconPad"', "string"), (";", "plain")],
    [("    ", "plain"), ("int", "kw"), (" versi = ", "plain"), ("3", "num"), (";", "plain")],
    [("    ", "plain"), ("boolean", "kw"), (" autosave = ", "plain"), ("true", "kw"), (";", "plain")],
    [],
    [("    ", "plain"), ("void", "kw"), (" sapa() {", "plain")],
    [("        ", "plain"), ("if", "kw"), (" (versi > ", "plain"), ("0", "num"), (") {", "plain")],
    [('            toast(', "plain"), ('"Halo, bro!"', "string"), (");", "plain")],
    [("        }", "plain")],
    [("    }", "plain")],
    [],
    [("    // tab coretan tetap nongol lagi", "com")],
    [("    ", "plain"), ("void", "kw"), (" simpanSesi() {", "plain")],
    [("        sesi.tulisSemuaTab();", "plain")],
    [("    }", "plain")],
    [("}", "plain")],
]

def icon(c, kind, cx, cy, col, col2):
    """Small crisp line icons, ~34px box centered cx,cy."""
    s = 17
    if kind == "new":
        c.r([cx - 11, cy - 15, cx + 11, cy + 15], outline=col, width=2 * SS)
        c.line([(cx, cy - 7), (cx, cy + 7)], col, 2); c.line([(cx - 7, cy), (cx + 7, cy)], col, 2)
    elif kind == "open":
        c.poly([(cx - 16, cy - 8), (cx - 6, cy - 8), (cx - 2, cy - 3), (cx + 16, cy - 3),
                (cx + 16, cy + 12), (cx - 16, cy + 12)], outline=col, width=2 * SS)
    elif kind == "save":
        c.r([cx - 13, cy - 15, cx + 13, cy + 15], outline=col, width=2 * SS)
        c.r([cx - 7, cy - 15, cx + 7, cy - 4], outline=col, width=2 * SS)
        c.r([cx - 8, cy + 3, cx + 8, cy + 15], outline=col, width=2 * SS)
    elif kind == "saveall":
        c.r([cx - 16, cy - 12, cx + 6, cy + 15], outline=col2, width=2 * SS)
        c.r([cx - 6, cy - 15, cx + 16, cy + 12], outline=col, width=2 * SS)
        c.r([cx, cy - 15, cx + 11, cy - 5], outline=col, width=2 * SS)
    elif kind == "close":
        c.r([cx - 11, cy - 15, cx + 11, cy + 15], outline=col, width=2 * SS)
        c.line([(cx - 6, cy - 6), (cx + 6, cy + 6)], col, 2); c.line([(cx + 6, cy - 6), (cx - 6, cy + 6)], col, 2)
    elif kind == "cut":
        c.ell([cx - 14, cy + 2, cx - 4, cy + 13], outline=col, width=2 * SS)
        c.ell([cx + 4, cy + 2, cx + 14, cy + 13], outline=col, width=2 * SS)
        c.line([(cx - 9, cy + 3), (cx + 11, cy - 15)], col, 2)
        c.line([(cx + 9, cy + 3), (cx - 11, cy - 15)], col, 2)
    elif kind == "copy":
        c.r([cx - 14, cy - 8, cx + 4, cy + 15], outline=col2, width=2 * SS)
        c.r([cx - 4, cy - 15, cx + 14, cy + 8], outline=col, width=2 * SS)
    elif kind == "paste":
        c.r([cx - 12, cy - 12, cx + 12, cy + 16], outline=col, width=2 * SS)
        c.r([cx - 5, cy - 16, cx + 5, cy - 9], outline=col, width=2 * SS)
        for i in range(3): c.line([(cx - 7, cy - 2 + i * 6), (cx + 7, cy - 2 + i * 6)], col2, 2)
    elif kind == "undo":
        c.d.arc([(cx - 13) * SS, (cy - 13) * SS, (cx + 13) * SS, (cy + 13) * SS], 90, 320, fill=col, width=3 * SS)
        c.poly([(cx - 16, cy - 4), (cx - 5, cy - 4), (cx - 11, cy + 5)], fill=col)
    elif kind == "redo":
        c.d.arc([(cx - 13) * SS, (cy - 13) * SS, (cx + 13) * SS, (cy + 13) * SS], 220, 90, fill=col, width=3 * SS)
        c.poly([(cx + 16, cy - 4), (cx + 5, cy - 4), (cx + 11, cy + 5)], fill=col)
    elif kind == "find":
        c.ell([cx - 14, cy - 14, cx + 6, cy + 6], outline=col, width=3 * SS)
        c.line([(cx + 4, cy + 4), (cx + 15, cy + 15)], col, 3)
    elif kind == "replace":
        c.ell([cx - 15, cy - 13, cx + 1, cy + 3], outline=col, width=3 * SS)
        c.line([(cx, cy + 2), (cx + 8, cy + 10)], col, 3)
        c.line([(cx + 2, cy + 13), (cx + 16, cy + 13)], col, 2)
        c.poly([(cx + 16, cy + 13), (cx + 10, cy + 9), (cx + 10, cy + 17)], fill=col)
    elif kind == "zoomin":
        c.ell([cx - 14, cy - 14, cx + 6, cy + 6], outline=col, width=3 * SS)
        c.line([(cx + 4, cy + 4), (cx + 15, cy + 15)], col, 3)
        c.line([(cx - 4, cy - 4), (cx - 4, cy + 4)], col, 2); c.line([(cx - 8, cy), (cx, cy)], col, 2) if False else None
        c.line([(cx - 9, cy - 4), (cx + 1, cy - 4)], col, 2)
    elif kind == "wrap":
        for i, wdt in enumerate([26, 26, 16]):
            c.line([(cx - 14, cy - 10 + i * 9), (cx - 14 + wdt, cy - 10 + i * 9)], col, 2)
        c.line([(cx + 12, cy - 1), (cx + 12, cy + 8), (cx + 2, cy + 8)], col, 2)
        c.poly([(cx + 2, cy + 8), (cx + 8, cy + 4), (cx + 8, cy + 12)], fill=col)

def floppy(c, x, y, col):
    c.r([x, y, x + 24, y + 24], fill=col)
    c.r([x + 6, y + 2, x + 17, y + 9], fill="#E8E8E8")   # shutter
    c.r([x + 13, y + 3, x + 16, y + 8], fill=col)          # shutter hole
    c.r([x + 4, y + 13, x + 20, y + 22], fill="#FFFFFF")   # label
    c.line([(x + 6, y + 17), (x + 18, y + 17)], "#B0B0B0", 1)

def draw(pal, dark=False, dropdown=False, findbar=False):
    img = Image.new("RGB", (W * SS, H * SS), pal["chrome"])
    c = C(img)
    f_menu = F(SANS, 30); f_title = F(SANS, 28); f_tab = F(SANS, 29)
    f_code = F(MONO, 33); f_codeb = F(MONOB, 33); f_gut = F(MONO, 30)
    f_status = F(SANS, 25); f_key = F(MONO, 30)

    # ---- title bar
    c.r([0, 0, W, 64], fill=pal["chrome"])
    # small app mark: green page with folded corner (original, flat)
    c.r([18, 14, 54, 50], fill="#7AC74F", outline="#4E8A2E", width=2 * SS)
    c.poly([(42, 14), (54, 26), (42, 26)], fill="#FFFFFF", outline="#4E8A2E")
    for i in range(3):
        c.line([(24, 30 + i * 7), (48, 30 + i * 7)], "#2F5D1B", 2)
    c.txt((68, 32), "MainActivity.java - CoconPad", f_title, pal["text"], "lm")
    c.txt((W - 24, 32), "—   ▢   ✕", f_title, pal["dim"], "rm")
    c.line([(0, 64), (W, 64)], pal["border"], 1)

    # ---- menu bar (classic N++)
    c.r([0, 65, W, 129], fill=pal["chrome"])
    menus = ["File", "Edit", "Cari", "Lihat", "Bahasa", "Pengaturan", "?"]
    x = 14
    for i, m in enumerate(menus):
        wdt = c.tw(m, f_menu)
        if dropdown and i == 0:
            c.r([x - 10, 70, x + wdt + 10, 124], fill=pal["menu_hl"] if not dark else pal["menu_hl"],
                outline=pal["border"], width=1 * SS)
        c.txt((x, 97), m, f_menu, pal["text"], "lm")
        x += wdt + 34
    c.line([(0, 129), (W, 129)], pal["border2"], 1)

    # ---- toolbar icons with separators
    c.r([0, 130, W, 214], fill=pal["chrome"])
    tools = ["new", "open", "save", "saveall", "close", None, "cut", "copy", "paste",
             None, "undo", "redo", None, "find", "replace", None, "zoomin", "wrap"]
    x = 40
    for t in tools:
        if t is None:
            c.line([(x - 14, 146), (x - 14, 198)], pal["border"], 1)
            c.line([(x - 12, 146), (x - 12, 198)], "#FFFFFF" if not dark else "#3F3F46", 1)
            x += 14
            continue
        if t == "save":  # hovered/active state, flat highlight like Win32 toolbar
            c.r([x - 30, 142, x + 30, 202], fill=pal["menu_hl"], outline=pal["border"], width=1 * SS)
        icon(c, t, x, 172, pal["icon"], pal["icon2"])
        x += 62
    c.line([(0, 214), (W, 214)], pal["border"], 1)

    # ---- tab strip: square tabs, top corners barely rounded, active merges into editor
    tab_y0, tab_y1 = 215, 291
    c.r([0, tab_y0, W, tab_y1], fill=pal["chrome2"])
    tabs = [("MainActivity.java", True, True), ("lirik.lrc", True, False),
            ("script.py", False, False), ("config.json", False, False), ("catatan.txt", True, False)]
    x = 6
    for name, dirty, active in tabs:
        wdt = int(c.tw(name, f_tab)) + 96
        bg = pal["tab_on"] if active else pal["tab_off"]
        # tab body with 4px top rounding
        c.rr([x, tab_y0 + 8, x + wdt, tab_y1 + 6], 4, fill=bg, outline=pal["border"], width=1 * SS)
        if active:
            c.r([x + 1, tab_y0 + 8, x + wdt - 1, tab_y0 + 13], fill=pal["accent"])  # N++ orange top line
            c.r([x + 1, tab_y1 - 2, x + wdt - 1, tab_y1 + 4], fill=bg)  # merge into editor
        floppy(c, x + 14, tab_y0 + 34, pal["dirty"] if dirty else pal["saved"])
        c.txt((x + 46, tab_y0 + 45), name, f_tab, pal["text"] if active else pal["dim"], "lm")
        xx, xy = x + wdt - 20, tab_y0 + 45
        c.line([(xx - 6, xy - 6), (xx + 6, xy + 6)], pal["dim"], 2)
        c.line([(xx + 6, xy - 6), (xx - 6, xy + 6)], pal["dim"], 2)
        x += wdt + 2
        if x > W - 120: break
    c.line([(0, tab_y1), (W, tab_y1)], pal["border"], 1)

    # ---- editor
    ed_y0 = tab_y1 + 1
    quick_h, status_h = 92, 64
    find_h = 84 if findbar else 0
    ed_y1 = H - quick_h - status_h - find_h
    c.r([0, ed_y0, W, ed_y1], fill=pal["editor"])
    gut_w = 104
    c.r([0, ed_y0, gut_w, ed_y1], fill=pal["gutter"])
    c.line([(gut_w, ed_y0), (gut_w, ed_y1)], pal["border2"], 1)
    c.r([gut_w + 1, ed_y0, gut_w + 34, ed_y1], fill=pal["gutter"])  # fold margin
    line_h = 52
    caret_line = 9  # 0-based, line 10
    for i, parts in enumerate(CODE):
        y = ed_y0 + 18 + i * line_h
        if y > ed_y1 - 40: break
        if i == caret_line:
            c.r([gut_w + 35, y - 6, W, y + line_h - 10], fill=pal["caret"])
        c.txt((gut_w - 14, y + 18), str(i + 1), f_gut, pal["gutnum"], "rm")
        if parts and parts[0][0].rstrip().endswith("{") or (parts and "{" in "".join(p for p, _ in parts)):
            c.r([gut_w + 8, y + 8, gut_w + 26, y + 26], outline=pal["gutnum"], width=1 * SS)
            c.line([(gut_w + 12, y + 17), (gut_w + 22, y + 17)], pal["gutnum"], 2)
        cx = gut_w + 48
        for text, kind in parts:
            font = f_codeb if kind == "kw" else f_code
            c.txt((cx, y + 18), text, font, pal[kind], "lm")
            cx += c.tw(text, font)
        if i == caret_line:
            c.line([(cx + 4, y), (cx + 4, y + 38)], pal["text"], 3)

    # ---- dropdown File menu (classic, flat, shortcuts, checkmarks)
    if dropdown:
        items = [("Baru", "Ctrl+N", False), ("Buka...", "Ctrl+O", False),
                 ("File Terakhir", ">", False), None,
                 ("Simpan", "Ctrl+S", False), ("Simpan Sebagai...", "Ctrl+Alt+S", False),
                 ("Simpan Semua", "Ctrl+Shift+S", False), None,
                 ("Tutup Tab", "Ctrl+W", False), ("Tutup Semua Tab", "", False), None,
                 ("Autosave Sesi", "", True), ("Keluar", "Alt+F4", False)]
        mw, ih = 500, 58
        mx, my = 4, 129
        mh = ih * len(items) + 16
        c.r([mx + 5, my + 5, mx + mw + 5, my + mh + 5], fill="#9A9A9A" if not dark else "#141414")
        c.r([mx, my, mx + mw, my + mh], fill=pal["menu_bg"], outline=pal["border"], width=1 * SS)
        y = my + 8
        for it in items:
            if it is None:
                c.line([(mx + 40, y + ih // 2), (mx + mw - 12, y + ih // 2)], pal["border2"], 1)
            else:
                label, sc, check = it
                if label == "Simpan":
                    c.r([mx + 2, y + 2, mx + mw - 2, y + ih - 2], fill=pal["menu_hl"])
                if check:
                    cy = y + ih // 2
                    c.line([(mx + 14, cy), (mx + 20, cy + 7), (mx + 30, cy - 8)], pal["text"], 3)
                c.txt((mx + 48, y + ih // 2), label, f_menu, pal["text"], "lm")
                if sc:
                    c.txt((mx + mw - 20, y + ih // 2), sc, F(SANS, 26), pal["dim"], "rm")
            y += ih

    # ---- find bar (classic strip)
    if findbar:
        fy = ed_y1
        c.r([0, fy, W, fy + find_h], fill=pal["chrome"])
        c.line([(0, fy), (W, fy)], pal["border"], 1)
        c.txt((18, fy + find_h // 2), "Find:", f_status, pal["text"], "lm")
        c.r([110, fy + 14, 560, fy + find_h - 14], fill=pal["editor"], outline=pal["border"], width=1 * SS)
        c.txt((124, fy + find_h // 2), "simpanSesi", f_code, pal["plain"], "lm")
        bx = 576
        for label in ["Find Next", "Count", "x"]:
            bw = int(c.tw(label, f_status)) + 36
            c.r([bx, fy + 14, bx + bw, fy + find_h - 14], fill=pal["chrome2"], outline=pal["border"], width=1 * SS)
            c.txt((bx + bw // 2, fy + find_h // 2), label, f_status, pal["text"], "mm")
            bx += bw + 12

    # ---- quick keys: flat key caps
    qy = H - status_h - quick_h
    c.r([0, qy, W, qy + quick_h], fill=pal["chrome"])
    c.line([(0, qy), (W, qy)], pal["border"], 1)
    keys = ["Tab", "{", "}", "(", ")", "[", "]", ";", "=", '"', "'", "<-", "->", "Del"]
    kw_ = (W - 24 - (len(keys) - 1) * 8) // len(keys)
    x = 12
    for k in keys:
        c.r([x, qy + 12, x + kw_, qy + quick_h - 14], fill=pal["key"], outline=pal["key_bd"], width=1 * SS)
        c.line([(x, qy + quick_h - 14), (x + kw_, qy + quick_h - 14)], pal["border"], 3)
        c.txt((x + kw_ // 2, qy + quick_h // 2 - 1), k, f_key, pal["text"], "mm")
        x += kw_ + 8

    # ---- status bar: segmented inset panels, N++ wording
    sy = H - status_h
    c.r([0, sy, W, H], fill=pal["status"])
    c.line([(0, sy), (W, sy)], pal["border"], 1)
    segs = [("Ln : 10   Col : 24", 252), ("Length : 248   Lines : 19", 302),
            ("Java", 88), ("UTF-8", 98), ("Autosave 19:18", 190), ("INS", 64)]
    x = 6
    for label, wdt in segs:
        if x + wdt > W - 4: break
        c.r([x, sy + 8, x + wdt, H - 8], fill=pal["seg"], outline=pal["border2"], width=1 * SS)
        c.txt((x + 14, sy + status_h // 2), label, f_status, pal["text"], "lm")
        x += wdt + 6

    return img.resize((W, H), Image.LANCZOS)

light = draw(LIGHT, dark=False, dropdown=True)
light.save("/home/hatch/workspace/coconpad/out/preview-coconpad-ui-classic-light.png")
dark = draw(DARK, dark=True, findbar=True)
dark.save("/home/hatch/workspace/coconpad/out/preview-coconpad-ui-classic-dark.png")
print("ok")
