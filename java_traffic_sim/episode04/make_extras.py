"""Build the episode 4 thumbnail and description from the timeline.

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
    "Adaptive control gave vehicles a better tail and multiplied the walker "
    "wait by four. This episode puts pedestrians into the formula, then measures "
    "what vehicles pay: walkers 206.8 s to 37.4 s, p95 47.2 s to 48.1 s, "
    "throughput unchanged.\n"
    "\n"
    "Part 4 of 6. Java 21, no frameworks, sixteen JUnit tests.\n"
    "\n"
    "In this episode:\n"
    "- why a metric that leaves walkers out is a policy that ignores them\n"
    "- the fair split: walkers as weighted vehicle demand, one formula\n"
    "- where the 1.5 weight comes from: a 1.8 s / 1.2 s headway ratio\n"
    "- a five-seed sweep from weight 0.5 to 3.0, and the frontier it draws\n"
    "- why weight 1.0 is close to free, and why 3.0 is a choice for humans\n"
    "- three pinned tests: walkers, vehicle tail, and the run digest\n"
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
    d.text((1081, 63), "EPISODE 4", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 108), "Walkers", font=font(126), fill=AMBER)
    d.text((56, 240), "count now", font=font(120), fill=TEXT)

    d.text((64, 396), "wait  206.8 s to 37.4 s",
           font=font(52, False), fill=MUTED)
    d.text((64, 462), "p95   47.2 s to 48.1 s",
           font=font(48, False), fill=MUTED)
    d.text((64, 524), "throughput unchanged",
           font=font(44, False), fill=GREEN)
    d.text((64, 626), "Learning Java with Ram", font=font(30), fill=AMBER)

    size = 330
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
        "Episode 3 built the detector reading. Episode 5 builds a corridor of "
        "three junctions and finds that local fairness does not compose.",
        "",
        "Code for the series: "
        "https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim",
        "",
        "#java #trafficlights #simulation #fairness #algorithms #javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                  encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
