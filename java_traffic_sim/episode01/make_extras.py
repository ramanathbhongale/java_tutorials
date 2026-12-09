"""Build the episode 1 thumbnail and description from the timeline.

    python make_extras.py
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

from make_cards import AMBER, BG_BOTTOM, BG_TOP, GREEN, MUTED, TEXT, font

sys.path.insert(0, str(Path(__file__).resolve().parent))
import script  # noqa: E402

ROOT = Path(__file__).resolve().parent
TIMELINE = json.loads((ROOT / "timeline.json").read_text(encoding="utf-8"))
FACE = ROOT.parent.parent / "avatar_800.png"

TITLE = "A Traffic Light Is a State Machine"
DESCRIPTION_HEAD = (
    "Build a traffic light simulator in plain Java: twelve movements, five "
    "phases, a conflict rule you can test, a virtual clock, and a top-down "
    "road view drawn from the engine itself.\n"
    "\n"
    "Part 1 of 6. Java 21, no frameworks, no runtime dependencies, nine JUnit "
    "tests.\n"
    "\n"
    "In this episode:\n"
    "- a four-way junction with three lanes per approach: left, straight, "
    "right\n"
    "- painted lane arrows, stop lines, zebra crossings and signal lamps\n"
    "- an all-red clearance gap between phases\n"
    "- fixed and adaptive green time on the same demand\n"
    "- the safety invariant checked at construction\n"
    "\n"
    "Chapters"
)


def stamp(seconds: float) -> str:
    total = int(seconds)
    return f"{total // 60}:{total % 60:02d}"


def thumbnail() -> Image.Image:
    w, h = 1280, 720
    img = Image.new("RGB", (w, h), BG_BOTTOM)
    d = ImageDraw.Draw(img)
    for y in range(h):
        k = y / h
        d.line([(0, y), (w, y)], fill=tuple(
            round(BG_TOP[i] + (BG_BOTTOM[i] - BG_TOP[i]) * k) for i in range(3)))

    d.text((64, 46), "JAVA TRAFFIC LIGHTS", font=font(34), fill=GREEN)
    d.rounded_rectangle((946, 36, 1216, 90), radius=26, fill=AMBER)
    d.text((1081, 63), "EPISODE 1", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 96), "Traffic lights", font=font(124), fill=AMBER)
    d.text((56, 232), "are a state", font=font(112), fill=TEXT)
    d.text((56, 350), "machine", font=font(112), fill=TEXT)

    d.text((64, 486), "12 movements, 5 phases, one rule",
           font=font(42, False), fill=MUTED)
    d.text((64, 542), "9 tests, no frameworks", font=font(38, False), fill=MUTED)
    d.text((64, 626), "Learning Java with Ram", font=font(30), fill=AMBER)

    size = 350
    art = Image.open(FACE).convert("RGB").resize((size, size), Image.LANCZOS)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    left, top = 1010 - size // 2, 430 - size // 2
    img.paste(art, (left, top), mask)
    d.ellipse((left - 5, top - 5, left + size + 4, top + size + 4),
              outline=AMBER, width=6)
    return img


def description() -> str:
    lines = [DESCRIPTION_HEAD]
    for item, segment in zip(TIMELINE["items"], script.SEGMENTS):
        lines.append(f"{stamp(item['start'])} {segment['heading']}")
    lines += [
        "",
        "The whole project is plain Java, so you can run it with one command.",
        "Episode 2 adds the clock and shows why a virtual clock beats sleeps.",
        "",
        "#java #trafficlights #simulation #concurrency #statemachine "
        "#javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                  encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
