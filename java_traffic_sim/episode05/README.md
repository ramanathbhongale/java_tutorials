# Episode 5: fair, and still stopped

14 segments, 1377 words, 8:11. Narration with `en-US_AvaNeural`, the offset
sweep chart, a 40 s two-panel wave animation, and a corridor of three junctions.

## Build

```
python tools/corridor.py 5   # from the module root; writes out/corridor.json
python make_charts.py        # charts/sweep.png
python make_wave_clip.py     # out/wave.mp4, 800 frames
python make_audio.py         # also extracts still.png from the clip
python make_cards.py
python render.py             # out/episode05.mp4
python make_extras.py        # thumbnail.png and youtube_description.txt
```

`mvn -q compile` before the sweep; `make_charts.py` and `make_wave_clip.py` need
`out/corridor.json`.

## What it covers

1. Title: every junction stays fair, the corridor does not
2. What we built in episode four
3. Why one junction cannot show the bug
4. A corridor is three clocks
5. The survival metric and its 2 s floor
6. The offset chart: a plateau at 15-20 s, a cliff on both sides
7. Five-seed table, ten offsets
8. Why adaptive control cannot hold a wave
9. The two-panel wave animation
10. The test that pins the wave
11. What the wave costs: mean falls 3x, p95 does not
12. What we are not claiming
13. What the model still ignores
14. Next: the policy that learns

## Numbers

Five seeds, 1800 s per point, demand 0.45, travel 20 s:

| Offset | fixed survival | fixed avg | adaptive survival | adaptive avg |
|---|---|---|---|---|
| 0 s | 0 % | 25.5 s | 8.4 % | 26.8 s |
| 10 s | 0 % | 32.1 s | 10.8 % | 27.1 s |
| 15 s | 100 % | 20.0 s | 15.3 % | 25.0 s |
| 20 s | 100 % | 8.4 s | 13.7 % | 24.4 s |
| 25 s | 2.0 % | 11.3 s | 7.6 % | 24.5 s |
| 45 s | 0 % | 24.6 s | 2.0 % | 26.4 s |

Fixed p95 is 40.7-42.5 s across the whole sweep, so the wave moves the mean, not
the tail.

## Rules

- Survival counts a wait over 2 s at a stop line after junction one. The floor is
  rolling behind the car in front; changing it changes every number here.
- The two corridor tests assert structure, not a seed: offset 0 gives zero clean
  passes, offset = travel gives 1.0 survival, adaptive's best offset stays under
  0.9. Update them only with a new sweep.
- `render.py` passes `-t` to the card concat. Without it the demuxer holds the
  last image for one extra duration and every later card drifts off its
  narration. Episodes 3 and 4 shipped that bug and were re-uploaded.
