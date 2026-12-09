# Episode 3: sensors, and a green split by demand

16 segments, 1385 words, 8:17. Narration with `en-US_AvaNeural`, cards in the
series visual language, and a 40 s split-screen clip: fixed on the left,
adaptive on the right, same seed.

## Build

```
python make_audio.py      # also extracts still.png from the clip
python make_cards.py
python render.py          # out/episode03/episode03.mp4
python make_extras.py     # thumbnail.png and youtube_description.txt
```

The clip is two 40 s runs, recorded with the real clock and stacked:

```
java -cp target/classes io.learning.traffic.Main fixed    -s 40 --clock real
java -cp target/classes io.learning.traffic.Main adaptive -s 40 --clock real
ffmpeg -y -framerate 20 -i out/frames-fixed-40/f%05d.png \
  -framerate 20 -i out/frames-adaptive-40/f%05d.png \
  -filter_complex "[0:v]scale=960:540[a];[1:v]scale=960:540[b];[a][b]hstack" \
  -c:v libx264 -pix_fmt yuv420p -crf 20 out/traffic_split.mp4
```

`Main` writes frames to `out/frames-<policy>`, so rename the folder after each
run before starting the next one.

## What it covers

1. Title
2. A detector is a number, not a camera
3. The old signature: three loose ints
4. The `Reading` record
5. Why a total is not enough
6. Validation in the compact constructor
7. Who builds the reading, and when
8. The demand split: 26 s pool, 4 s floor, 18 s ceiling
9. Fixed vs adaptive over 1800 s
10. The number the policy never saw: walkers
11. Why p95 and not the average
12. The pinned digest test
13. Split-screen clip
14. Three decisions
15. What the model ignores
16. Next: pedestrians have no lobby

## Numbers

Seed 42, 1800 s:

| Policy | Served | Avg | p95 | Worst | Ped avg |
|---|---|---|---|---|---|
| fixed | 1446 | 21.5 | 50.1 | 93.2 | 49.8 |
| adaptive | 1444 | 21.7 | 47.2 | 77.8 | 206.8 |

Digests: fixed `3b8d272321dff343`, adaptive `e62d03d91ea22c7c`.

## Rules

- Re-run `Main <policy> -s 1800 noframes` before changing any number in the
  narration or the table card.
- The digest literals in `JunctionTest.digestUnchangedByRefactor` are the
  regression pin for the policy refactor. Update them only when behaviour is
  meant to change, and say so in the commit.
- Walkers are in `Reading` and not in `AdaptivePolicy` on purpose. Episode 4
  fixes that; do not "fix" it here.
