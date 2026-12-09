"""Animate the green wave for episode 5.

    python make_wave_clip.py

Two timing panels, offset 0 and offset 20, three junctions each, one car
travelling the corridor. 18 s at 20 fps, played at 2.5x simulation speed, so the
20 s drive crosses in about 13 s. Output: out/wave.mp4.
"""
from __future__ import annotations

import shutil
import subprocess
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent
FRAMES = ROOT / "out" / "wave-frames"
OUT = ROOT / "out" / "wave.mp4"

W, H = 1920, 1080
BG = (9, 16, 26)
TEXT = (226, 232, 240)
MUTED = (148, 163, 184)
AMBER = (245, 158, 11)
GREEN = (52, 211, 153)
RED = (239, 68, 68)
GRID = (30, 41, 59)
PANEL = (17, 25, 42)

CYCLE = 46
GREEN_LEN = 10
TRAVEL = 20
LEFT = 250
RIGHT = 1800
FPS = 20
SECONDS = 40
AXIS = 60  # simulated seconds across the x axis

from PIL import ImageFont

FONT_BOLD = "C:/Windows/Fonts/segoeuib.ttf"
FONT = "C:/Windows/Fonts/segoeui.ttf"


def font(size: int, bold: bool = True):
    return ImageFont.truetype(FONT_BOLD if bold else FONT, size)


def windows(start: float) -> list[tuple[float, float]]:
    out = []
    t = start
    while t < AXIS + CYCLE:
        out.append((t, t + GREEN_LEN))
        t += CYCLE
    return out


def x_of(t: float) -> float:
    return LEFT + (RIGHT - LEFT) * t / AXIS


def panel(d: ImageDraw.ImageDraw, top: int, offset: float, label: str,
          now: float) -> None:
    d.rounded_rectangle((60, top, W - 60, top + 380), radius=18, fill=PANEL)
    d.text((92, top + 22), label, font=font(34), fill=TEXT)
    rows = [top + 100 + i * 88 for i in range(3)]
    for i, y in enumerate(rows):
        d.text((92, y - 16), f"J{i + 1}", font=font(30, False), fill=MUTED)
        d.line([(LEFT, y), (RIGHT, y)], fill=GRID, width=2)
        for start, end in windows(i * offset):
            if end <= 0 or start >= AXIS:
                continue
            x1, x2 = x_of(max(0, start)), x_of(min(AXIS, end))
            lit = start <= now < end
            d.rounded_rectangle((x1, y - 12, x2, y + 12), radius=8,
                                fill=GREEN if lit else (22, 62, 52))

    # the car: leaves junction one at t = 1
    departure = 1.0
    for i, y in enumerate(rows):
        arrive = departure + i * TRAVEL
        if arrive > now:
            continue
        colour = GREEN if any(s <= arrive < e for s, e in windows(i * offset)) else RED
        cx = x_of(arrive)
        d.ellipse((cx - 13, y - 13, cx + 13, y + 13), fill=TEXT)
        d.ellipse((cx - 9, y - 9, cx + 9, y + 9), fill=colour)
    d.line([(x_of(now), top + 74), (x_of(now), top + 350)], fill=AMBER, width=3)
    d.text((x_of(now) + 10, top + 74), f"{now:4.1f} s", font=font(24, False),
           fill=AMBER)


def frame(now: float, index: int) -> None:
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.text((60, 34), "One car, two offsets", font=font(46), fill=TEXT)
    d.text((60, 92), "green for the through movement, 46 s cycle, 10 s green",
           font=font(26, False), fill=MUTED)
    d.text((W - 60, 60), f"t = {now:4.1f} s", font=font(30), fill=AMBER,
           anchor="ra")
    panel(d, 150, 0, "offset 0 s: the car meets red twice", now)
    panel(d, 570, 20, "offset 20 s: the car meets green twice", now)
    d.text((60, 1000), "dots: where the car is when it reaches each stop line",
           font=font(24, False), fill=MUTED)
    img.save(FRAMES / f"f{index:04d}.png")


def main() -> None:
    shutil.rmtree(FRAMES, ignore_errors=True)
    FRAMES.mkdir(parents=True)
    frames = FPS * SECONDS
    for i in range(frames):
        frame(min(AXIS, i / FPS * AXIS / SECONDS), i)
    subprocess.run(
        ["ffmpeg", "-y", "-v", "error", "-framerate", str(FPS),
         "-i", str(FRAMES / "f%04d.png"), "-c:v", "libx264", "-preset",
         "veryfast", "-crf", "20", "-pix_fmt", "yuv420p", str(OUT)],
        check=True)
    print(f"{OUT} written, {frames} frames")


if __name__ == "__main__":
    main()
