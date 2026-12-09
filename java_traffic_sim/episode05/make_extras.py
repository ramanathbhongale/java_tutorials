"""Build the episode 5 thumbnail and description from the timeline.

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
    "Three fair junctions can still make an unfair corridor. This episode builds "
    "a three-junction corridor, sweeps the offset between the lights, and finds "
    "a cliff: fixed timing at offset 20 s carries 100% of the platoon with no "
    "stop after junction one, arterial average wait 25.5 s to 8.4 s, while "
    "adaptive control never gets above 15.3%.\\n"
    "\\n"
    "Part 5 of 6. Java 21, no frameworks, eighteen JUnit tests.\\n"
    "\\n"
    "In this episode:\\n"
    "- why a single junction cannot show a coordination bug\\n"
    "- a corridor as three clocks started at different times\\n"
    "- platoon survival: never waited more than 2 s after junction one\\n"
    "- the offset sweep: a plateau at 15-20 s, a cliff on both sides\\n"
    "- why adaptive control cannot hold a green wave\\n"
    "- the tail that the wave does not fix, and the limits we are not claiming\\n"
    "\\n"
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
    d.text((1081, 63), "EPISODE 5", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 104), "Offset 20 s", font=font(112), fill=AMBER)
    d.text((56, 226), "no one stops", font=font(104), fill=TEXT)

    d.text((64, 380), "survival      0% to 100%",
           font=font(50, False), fill=MUTED)
    d.text((64, 444), "avg wait   25.5 s to 8.4 s",
           font=font(46, False), fill=MUTED)
    d.text((64, 506), "adaptive tops out at 15%",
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
        "Episode 4 made one junction fair. Episode 6 replaces the policy with a "
        "learned one and asks what happens when it is confidently wrong.",
        "",
        "Code for the series: "
        "https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim",
        "",
        "#java #trafficlights #simulation #distributedsystems #algorithms #javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                 encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
