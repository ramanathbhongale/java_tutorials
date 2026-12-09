"""Build the episode 6 thumbnail and description from the timeline.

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
    "The last episode of the series replaces the formula with a table: phase plus "
    "queue bucket, green seconds from a short list, trained on three seeds and "
    "evaluated on demand it never saw. On the demand it learned, the table beats "
    "fair timing on vehicles (20.1 s to 21.5 s) and matches it on walkers. At 3x "
    "demand the walker-weighted table's worst wait climbs from 60 s to 85 s, and "
    "1.5-3.5% of decisions fall through to a fallback nobody chose.\\n"
    "\n"
    "Part 6 of 6. Java 21, no frameworks, twenty JUnit tests.\\n"
    "\n"
    "In this episode:\\n"
    "- a policy that is a hash lookup, a fallback and two counters\\n"
    "- training as policy iteration over a 30-cell table, pruned to 15\\n"
    "- the throughput floor that stops a table gaming the average\\n"
    "- why the reward weight decides the trade, not the algorithm\\n"
    "- coverage as an operational metric, and unseen states as a safety case\\n"
    "- what a production version would have to monitor and roll back\\n"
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
    d.text((1081, 63), "EPISODE 6", font=font(28), fill=BG_TOP, anchor="mm")

    d.text((56, 104), "Learned", font=font(120), fill=AMBER)
    d.text((56, 232), "not wise", font=font(120), fill=TEXT)

    d.text((64, 388), "vehicles  20.1 s at home", font=font(44, False),
           fill=MUTED)
    d.text((64, 448), "walker p95  60 s to 85 s off-map", font=font(42, False),
           fill=MUTED)
    d.text((64, 510), "3.5% of decisions never seen",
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
        "The series: episode 1 state machine, 2 virtual time, 3 detector "
        "reading, 4 fair split, 5 corridor offset, 6 learned table.",
        "",
        "Code for the series: "
        "https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim",
        "",
        "#java #machinelearning #trafficlights #simulation #algorithms #javainterview",
    ]
    return "\n".join(lines)


if __name__ == "__main__":
    thumbnail().save(ROOT / "thumbnail.png")
    (ROOT / "youtube_description.txt").write_text(description(),
                                                 encoding="utf-8")
    print("thumbnail.png and youtube_description.txt written")
