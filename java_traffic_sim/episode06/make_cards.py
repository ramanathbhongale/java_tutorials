"""Draw the cards for episode 6, 1920x1080.

Same visual language as the quiz sets: dark blueprint background, amber
brand, mono panels. The panel is the only place code appears.
"""
from __future__ import annotations

import json
import re
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

import script as S

ROOT = Path(__file__).resolve().parent
CARDS = ROOT / "cards"
CARDS.mkdir(exist_ok=True)

W, H = 1920, 1080
LEFT = 130
BOLD = "C:/Windows/Fonts/segoeuib.ttf"
REGULAR = "C:/Windows/Fonts/segoeui.ttf"
MONO = "C:/Windows/Fonts/consola.ttf"

BG_TOP = (9, 14, 26)
BG_BOTTOM = (17, 25, 42)
TEXT = (226, 232, 240)
MUTED = (148, 163, 184)
AMBER = (245, 158, 11)
GREEN = (52, 211, 153)
RED = (239, 68, 68)
SURFACE = (30, 41, 59)
PANEL = (12, 19, 33)
BORDER = (45, 56, 76)


def font(size: int, bold: bool = True) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(BOLD if bold else REGULAR, size)


def mono(size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(MONO, size)


_BG: Image.Image | None = None


def _build_bg() -> Image.Image:
    img = Image.new("RGB", (W, H), BG_BOTTOM)
    d = ImageDraw.Draw(img)
    for y in range(H):
        k = y / H
        d.line([(0, y), (W, y)], fill=tuple(
            round(BG_TOP[i] + (BG_BOTTOM[i] - BG_TOP[i]) * k) for i in range(3)))

    grid = Image.new("L", (W, H), 0)
    gd = ImageDraw.Draw(grid)
    for x in range(0, W, 60):
        gd.line([(x, 0), (x, H)], fill=14)
    for y in range(0, H, 60):
        gd.line([(0, y), (W, y)], fill=14)
    img.paste(Image.new("RGB", (W, H), (30, 45, 70)), (0, 0), grid)

    glow = Image.new("L", (W, H), 0)
    ImageDraw.Draw(glow).ellipse((-600, -760, W + 600, 560), fill=95)
    glow = glow.filter(ImageFilter.GaussianBlur(190))
    layer = Image.new("RGB", (W, H), (34, 58, 99))
    return Image.composite(layer, img, glow.point(lambda v: int(v * 0.5)))


def background() -> Image.Image:
    global _BG
    if _BG is None:
        _BG = _build_bg()
    return _BG.copy()


def wrap(d: ImageDraw.ImageDraw, text: str, fnt: ImageFont.FreeTypeFont,
         max_w: int) -> list[str]:
    words, lines, current = text.split(), [], ""
    for word in words:
        trial = f"{current} {word}".strip()
        if d.textlength(trial, font=fnt) <= max_w:
            current = trial
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def chrome(d: ImageDraw.ImageDraw) -> None:
    d.text((LEFT, 60), S.BRAND, font=font(30), fill=AMBER)
    d.text((W - LEFT, 62), f"EPISODE {S.EPISODE}", font=font(28, False),
           fill=MUTED, anchor="ra")


TOKENS = re.compile(r'("[^"]*")|(//[^\n]*)|([A-Za-z_$][\w$]*)|(\d[\w.]*)|(\s+)|(.)')
KEYWORDS = {
    "public", "private", "protected", "static", "final", "void", "record",
    "enum", "class", "interface", "implements", "extends", "return", "if",
    "else", "new", "throw", "boolean", "double", "int", "long", "true",
    "false", "null", "var", "this", "import", "package",
}


def paint_code(img: Image.Image, box: tuple[int, int, int, int], code: str) -> None:
    x0, y0, x1, y1 = box
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((x0, y0, x1, y1), radius=30, fill=PANEL,
                        outline=BORDER, width=3)
    d.text((x0 + 34, y0 + 18), "JAVA", font=font(24), fill=AMBER)

    lines = code.split("\n")
    inner_w = (x1 - x0) - 90
    inner_h = (y1 - y0) - 120
    longest = max(len(line) for line in lines)

    size = 44
    while size > 20:
        fnt = mono(size)
        if d.textlength("W" * longest, font=fnt) <= inner_w and \
                len(lines) * int(size * 1.55) <= inner_h:
            break
        size -= 1
    fnt = mono(size)

    y = y0 + 90
    for line in lines:
        x = x0 + 44
        for match in TOKENS.finditer(line):
            string, comment, ident, number, space, other = match.groups()
            text = match.group(0)
            if comment:
                colour = (100, 116, 139)
            elif string:
                colour = (167, 243, 208)
            elif ident and ident in KEYWORDS:
                colour = AMBER
            elif ident and ident[0].isupper():
                colour = (94, 234, 212)
            elif number:
                colour = (253, 186, 116)
            elif ident:
                colour = (203, 213, 225)
            else:
                colour = (148, 163, 184)
            d.text((x, y), text, font=fnt, fill=colour)
            x += d.textlength(text, font=fnt)
        y += int(size * 1.55)


def heading(img: Image.Image, text: str, size: int = 68) -> int:
    d = ImageDraw.Draw(img)
    fnt = font(size)
    lines = wrap(d, text, fnt, W - 2 * LEFT)
    while len(lines) > 2 and fnt.size > 44:
        fnt = font(fnt.size - 4)
        lines = wrap(d, text, fnt, W - 2 * LEFT)
    y = 150
    for line in lines:
        d.text((LEFT, y), line, font=fnt, fill=TEXT)
        y += int(fnt.size * 1.2)
    return y + 40


def title_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    fnt = font(104)
    lines = wrap(d, seg["heading"], fnt, 1450)
    y = 320
    for line in lines:
        d.text((LEFT, y), line, font=fnt, fill=TEXT)
        y += int(fnt.size * 1.15)
    d.text((LEFT, y + 30), seg["sub"], font=font(52, False), fill=AMBER)
    d.text((LEFT, 900), "model  ·  conflict  ·  phase  ·  policy  ·  clock",
           font=font(34, False), fill=MUTED)
    return img


def bullets_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    y = heading(img, seg["heading"])
    d = ImageDraw.Draw(img)
    fnt = font(48)
    for bullet in seg["bullets"]:
        lines = wrap(d, bullet, fnt, W - 2 * LEFT - 90)
        d.rounded_rectangle((LEFT, y + 16, LEFT + 26, y + 42), radius=6, fill=AMBER)
        for i, line in enumerate(lines):
            d.text((LEFT + 70, y + i * 66), line, font=fnt, fill=TEXT)
        y += 66 * len(lines) + 40
    return img


def code_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    heading(img, seg["heading"], 56)
    paint_code(img, (LEFT, 300, W - LEFT, 960), seg["code"])
    return img


def table_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    y = heading(img, seg["heading"])
    d = ImageDraw.Draw(img)

    fnt = font(40)
    head = font(28)
    columns = seg["columns"]
    span = W - 2 * LEFT - 80
    edges = [LEFT + 40 + round(span * i / max(1, len(columns) - 1))
             for i in range(len(columns))]
    for i, col in enumerate(columns):
        anchor = "la" if i == 0 else "ra"
        x = edges[i] if i == 0 else edges[i] + 40
        d.text((x, y + 6), col.upper(), font=head, fill=MUTED, anchor=anchor)
    y += 52

    for row in seg["rows"]:
        d.rounded_rectangle((LEFT, y, W - LEFT, y + 78), radius=16, fill=SURFACE)
        for i, cell in enumerate(row):
            anchor = "la" if i == 0 else "ra"
            x = (LEFT + 40) if i == 0 else edges[i] + 40
            size = fnt
            while d.textlength(cell, font=size) > (span / max(1, len(row) - 1)) - 60 \
                    and size.size > 22:
                size = font(size.size - 2)
            colour = TEXT
            if i == len(row) - 1:
                colour = (GREEN if cell in ("allowed", "yes", "same")
                          else RED if cell in ("conflict", "no")
                          else (94, 234, 212))
            d.text((x, y + 18), cell, font=size, fill=colour, anchor=anchor)
        y += 90
    return img


def clip_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    heading(img, seg["heading"], 56)
    still = ROOT / "still.png"
    if still.exists():
        shot = Image.open(still).convert("RGB")
        box_h = 660
        box_w = int(box_h * 16 / 9)
        shot = shot.resize((box_w, box_h))
        x = (W - box_w) // 2
        y = 300
        img.paste(shot, (x, y))
        d = ImageDraw.Draw(img)
        d.rectangle((x, y, x + box_w, y + box_h), outline=BORDER, width=3)
    d.text((LEFT, 1000), seg["caption"], font=font(32, False), fill=MUTED)
    return img


def outro_card(seg: dict) -> Image.Image:
    img = background()
    d = ImageDraw.Draw(img)
    chrome(d)
    d.text((W // 2, 400), seg["heading"], font=font(92), fill=TEXT, anchor="mm")
    d.text((W // 2, 520), "Virtual time, event loop, determinism",
           font=font(46, False), fill=MUTED, anchor="mm")
    d.text((W // 2, 740), "Eight tests. No dependencies. Java 21.",
           font=font(40, False), fill=(94, 234, 212), anchor="mm")
    d.text((W // 2, 900), S.BRAND, font=font(38), fill=AMBER, anchor="mm")
    return img


def chart_card(seg: dict) -> Image.Image:
    img = Image.open(ROOT / "charts" / seg["chart"]).convert("RGB")
    return img.resize((W, H), Image.LANCZOS)


BUILDERS = {
    "title": title_card,
    "bullets": bullets_card,
    "code": code_card,
    "table": table_card,
    "clip": clip_card,
    "chart": chart_card,
    "outro": outro_card,
}


def main() -> None:
    for old in CARDS.glob("*.png"):
        old.unlink()
    for i, seg in enumerate(S.SEGMENTS, 1):
        image = BUILDERS[seg["kind"]](seg)
        image.save(CARDS / f"{i:03d}_{seg['kind']}.png")
        print(f"card {i}/{len(S.SEGMENTS)} {seg['kind']}")

    index = [{"kind": seg["kind"], "image": f"cards/{i:03d}_{seg['kind']}.png"}
             for i, seg in enumerate(S.SEGMENTS, 1)]
    (ROOT / "cards.json").write_text(json.dumps(index, indent=1), encoding="utf-8")


if __name__ == "__main__":
    main()
