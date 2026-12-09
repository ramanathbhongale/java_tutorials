"""Build the episode 2 thumbnail and description from the timeline.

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
    "A traffic simulator that sleeps between ticks takes thirty minutes per "
    "run, drifts on every wake up, and cannot replay a failure. This episode "
    "replaces the sleep with a clock you can swap.\n"
    "\n"
    "Part 2 of 6. Java 21, no frameworks, eleven JUnit tests.\n"
    "\n"
    "In this episode:\n"
    "- a Clock interface with two methods and no way to go backwards\n"
    "- a virtual clock that runs 1,800 simulated seconds in 0.2 s\n"
    "- a real clock that paces the loop without feeding it\n"
    "- a per-tick digest, so replay is a test and not a promise\n"
    "- the same seed, two clocks, one identical result\n"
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
    d.text((1081, 63), "EPISODE 2", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 96), "No sleep.", font=font(124), fill=AMBER)
    d.text((56, 232), "No drift.", font=font(112), fill=TEXT)
    d.text((56, 350), "Real replay", font=font(112), fill=TEXT)

    d.text((64, 486), "1800 s simulated in 0.2 s",
           font=font(42, False), fill=MUTED)
    d.text((64, 542), "same seed, same digest", font=font(38, False), fill=MUTED)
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
        "Episode 1 models the junction. Episode 3 gives the controller eyes: "
        "detectors, demand, and a fair share of green.",
        "",
        "Code for the series: "
        "https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim",
        "",
        "#java #simulation #concurrency #clock #testing #javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                  encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
