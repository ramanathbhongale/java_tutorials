# Episode 2: virtual time beats sleeping threads

15 segments, 1312 words, 8:27. Narration with `en-US_AvaNeural`, cards in the
series visual language, and a 60 s clip of the engine paced by the real clock.

## Build

```
python make_audio.py      # also extracts still.png from the clip
python make_cards.py
python render.py          # out/episode02.mp4
python make_extras.py     # thumbnail.png and youtube_description.txt
```

The clip is `../out/traffic_real.mp4`, recorded with `--clock real`:

```
java -cp target/classes io.learning.traffic.Main adaptive -s 60 --clock real
ffmpeg -y -framerate 20 -i out/frames-adaptive/f%05d.png \
  -c:v libx264 -pix_fmt yuv420p -crf 20 out/traffic_real.mp4
```

## What it covers

1. Title
2. What sleeping threads cost: 36,000 sleeps, drift, no replay
3. The `Clock` interface
4. `VirtualClock`: one double and an addition
5. `RealClock`: advance first, sleep second
6. `Simulator.step` asks the clock for time
7. The per-tick digest
8. What a digest is for: regression test, bug replay, CI matrix
9. Run matrix: virtual and real, same digest
10. The test that proves pacing is not data
11. Measured numbers
12. Clip: the same run paced by a real clock
13. Three decisions
14. What the model ignores
15. Next: sensors and the green split

## Rules

- Numbers in narration must match the engine. Re-run
  `Main adaptive -s 1800 noframes` before changing the speed claim.
- `--clock real` is a pace, never an input: `RealClock` advances first, then
  sleeps. Do not read `System.nanoTime()` into the simulation.
- The digest covers time, phase, served count and queues. Add a field only if
  a rerun disagreement should be caught by it.
