"""Build the episode 3 thumbnail and description from the timeline.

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

DESCRIPTION_HEAD = (
    "A traffic light that ignores traffic is a metronome. This episode gives "
    "the controller a detector reading and a green split by demand, then "
    "measures the gain: six percent off the p95 wait, seventeen percent off the "
    "worst wait, same throughput. It also measures what the split broke.\n"
    "\n"
    "Part 3 of 6. Java 21, no frameworks, fourteen JUnit tests.\n"
    "\n"
    "In this episode:\n"
    "- what an inductive loop actually reports, and what it does not\n"
    "- a Reading record, validated where the data enters\n"
    "- the demand split: 26 s pool, 4 s floor, 18 s ceiling\n"
    "- a 30-minute fixed vs adaptive comparison on the same demand\n"
    "- walkers: invisible to the formula, four times the wait\n"
    "- a pinned digest test, so the refactor is proven, not trusted\n"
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
    d.text((1081, 63), "EPISODE 3", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 108), "Green", font=font(136), fill=AMBER)
    d.text((56, 252), "by demand", font=font(128), fill=TEXT)
    d.text((56, 392), "not by clock", font=font(104), fill=MUTED)

    d.text((64, 520), "p95  50.1 s to 47.2 s",
           font=font(42, False), fill=MUTED)
    d.text((64, 574), "worst  93.2 s to 77.8 s",
           font=font(42, False), fill=MUTED)
    d.text((64, 628), "walkers  49.8 s to 206.8 s",
           font=font(40, False), fill=AMBER)
    d.text((64, 678), "Learning Java with Ram", font=font(28), fill=GREEN)

    size = 340
    art = Image.open(FACE).convert("RGB").resize((size, size), Image.LANCZOS)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    left, top = 1020 - size // 2, 430 - size // 2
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
        "Episode 2 removed the sleep. Episode 4 puts pedestrians into the "
        "formula and checks whether the vehicle tail survives it.",
        "",
        "Code for the series: "
        "https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim",
        "",
        "#java #trafficlights #simulation #algorithms #optimisation #javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                  encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
