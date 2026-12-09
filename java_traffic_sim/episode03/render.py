"""Assemble cards and the simulation clip into the episode video.

Cards are still PNGs; the clip is the recorded run. Both are encoded with the
same settings so the concat demuxer can join them without re-encoding.
"""
from __future__ import annotations

import json
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parent
OUT = ROOT / "out"
OUT.mkdir(exist_ok=True)
PARTS = OUT / "parts"
PARTS.mkdir(exist_ok=True)

CARD_VF = "fps=30,format=yuv420p"
ENCODE = ["-c:v", "libx264", "-preset", "veryfast", "-crf", "20",
          "-pix_fmt", "yuv420p", "-profile:v", "high"]


def run(cmd: list[str]) -> None:
    subprocess.run(cmd, check=True, capture_output=True)


def card_part(images: list[tuple[Path, float]], index: int) -> Path:
    listing = PARTS / f"part{index:02d}.txt"
    lines = []
    for path, duration in images:
        lines.append(f"file '{path.as_posix()}'")
        lines.append(f"duration {duration:.3f}")
    lines.append(f"file '{images[-1][0].as_posix()}'")
    listing.write_text("\n".join(lines) + "\n", encoding="utf-8")

    total = sum(duration for _, duration in images)
    target = PARTS / f"part{index:02d}.mp4"
    # -t: the concat demuxer holds the repeated last image for one more full
    # duration, which drifts every later card off its narration.
    run(["ffmpeg", "-y", "-v", "error", "-f", "concat", "-safe", "0",
         "-i", str(listing), "-t", f"{total:.3f}", "-vf", CARD_VF, *ENCODE,
         "-an", str(target)])
    return target


def clip_part(item: dict, index: int) -> Path:
    target = PARTS / f"part{index:02d}.mp4"
    vf = ("scale=1920:1080:flags=lanczos,fps=30,"
          "tpad=stop_mode=clone:stop_duration=6,format=yuv420p")
    run(["ffmpeg", "-y", "-v", "error", "-i", item["clip"],
         "-t", f"{item['duration']:.3f}", "-vf", vf, *ENCODE, "-an", str(target)])
    return target


def main() -> None:
    timeline = json.loads((ROOT / "timeline.json").read_text(encoding="utf-8"))
    items = timeline["items"]

    parts: list[Path] = []
    pending: list[tuple[Path, float]] = []

    for item in items:
        if item["kind"] == "clip":
            if pending:
                parts.append(card_part(pending, len(parts) + 1))
                pending = []
            parts.append(clip_part(item, len(parts) + 1))
        else:
            pending.append((ROOT / item["image"], item["duration"]))
    if pending:
        parts.append(card_part(pending, len(parts) + 1))

    listing = OUT / "concat.txt"
    listing.write_text(
        "\n".join(f"file '{p.as_posix()}'" for p in parts) + "\n",
        encoding="utf-8")

    video = OUT / "video.mp4"
    run(["ffmpeg", "-y", "-v", "error", "-f", "concat", "-safe", "0",
         "-i", str(listing), "-c", "copy", str(video)])

    target = OUT / "episode03.mp4"
    run(["ffmpeg", "-y", "-v", "error", "-i", str(video),
         "-i", str(ROOT / "audio/master.wav"),
         "-c:v", "copy", "-c:a", "aac", "-b:a", "192k",
         "-shortest", "-movflags", "+faststart", str(target)])

    got = float(subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration",
         "-of", "default=nw=1:nk=1", str(target)],
        check=True, capture_output=True, text=True).stdout.strip())
    expected = timeline["total"]
    assert abs(got - expected) < 0.5, f"duration {got} vs timeline {expected}"
    print(f"{target} {target.stat().st_size / 1e6:.1f} MB, "
          f"{int(got) // 60}:{int(got) % 60:02d}")


if __name__ == "__main__":
    main()
