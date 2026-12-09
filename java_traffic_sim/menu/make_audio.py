"""Synthesize the episode narration and write timeline.json + audio/master.wav.

No music bed yet: the series sound is not decided, so the playlist menu is narration
only. Add a bed once the palette is fixed.
"""
from __future__ import annotations

import json
import subprocess
import wave
from pathlib import Path

import numpy as np

import script as S

ROOT = Path(__file__).resolve().parent
AUDIO = ROOT / "audio"
AUDIO.mkdir(exist_ok=True)
CLIP = ROOT / "../episode05/out/wave.mp4"

RATE = 48000
VOICE = "en-US-AvaNeural"
LEAD = 0.35          # card is up this long before speech
TAIL = 0.55          # card stays this long after speech


def say(name: str, text: str) -> Path:
    target = AUDIO / f"{name}.mp3"
    if not target.exists():
        subprocess.run(
            ["edge-tts", "--voice", VOICE, "--text", text,
             "--write-media", str(target)],
            check=True, capture_output=True,
        )
    return target


def probe(path: Path) -> float:
    out = subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration",
         "-of", "default=nw=1:nk=1", str(path)],
        check=True, capture_output=True, text=True,
    ).stdout.strip()
    return float(out)


def decode(path: Path) -> np.ndarray:
    raw = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", str(path), "-f", "f32le",
         "-ac", "1", "-ar", str(RATE), "-"],
        check=True, capture_output=True,
    ).stdout
    return np.frombuffer(raw, dtype=np.float32).copy()


def still() -> None:
    """One frame of the run, used as the clip card and the episode thumbnail."""
    target = ROOT / "still.png"
    if target.exists() or not Path(CLIP).exists():
        return
    subprocess.run(
        ["ffmpeg", "-y", "-v", "error", "-ss", "20", "-i", str(CLIP),
         "-frames:v", "1", str(target)],
        check=True,
    )


def main() -> None:
    still()

    files = []
    for i, seg in enumerate(S.SEGMENTS, 1):
        path = say(f"s{i:02d}", seg["narration"])
        files.append((path, probe(path)))
        print(f"s{i:02d}: {files[-1][1]:.2f}s")

    items: list[dict] = []
    events: list[dict] = []
    cursor = 0.0

    for i, (seg, (path, dur)) in enumerate(zip(S.SEGMENTS, files)):
        if seg["kind"] == "clip":
            length = max(seg["seconds"], dur + 2.0)
            at = cursor + 1.0
        else:
            length = LEAD + dur + (1.2 if seg["kind"] in ("title", "outro")
                                   else TAIL)
            at = cursor + LEAD
        items.append({
            "kind": "clip" if seg["kind"] == "clip" else "card",
            "image": f"cards/{i + 1:03d}_{seg['kind']}.png",
            "clip": str(CLIP) if seg["kind"] == "clip" else None,
            "start": round(cursor, 3),
            "duration": round(length, 3),
        })
        events.append({"file": path.name, "at": round(at, 3)})
        cursor += length

    total = cursor
    master = np.zeros(int(total * RATE) + RATE, dtype=np.float32)
    for event in events:
        pos = int(event["at"] * RATE)
        clip = decode(AUDIO / event["file"])
        end = min(len(master), pos + len(clip))
        master[pos:end] += clip[: end - pos]

    master = master[: int(total * RATE)]
    peak = float(np.max(np.abs(master))) or 1.0
    master = master / peak * 0.89
    pcm = (master * 32767).astype(np.int16)
    stereo = np.repeat(pcm[:, None], 2, axis=1)
    out = AUDIO / "master.wav"
    with wave.open(str(out), "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(stereo.tobytes())

    timeline = {"total": round(total, 3), "items": items, "events": events}
    (ROOT / "timeline.json").write_text(json.dumps(timeline, indent=1),
                                        encoding="utf-8")
    words = sum(len(seg["narration"].split()) for seg in S.SEGMENTS)
    print(f"total {total:.1f}s, {len(items)} segments, {words} words, "
          f"master.wav {out.stat().st_size / 1e6:.1f} MB")


if __name__ == "__main__":
    main()
