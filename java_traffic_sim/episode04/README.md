# Episode 4: pedestrians have no lobby

15 segments, 1411 words, 8:39. Narration with `en-US_AvaNeural`, cards in the
series visual language, a five-seed fairness chart, and a 40 s split-screen clip
(adaptive left, fair right, same seed, taken from 60-100 s of a 100 s run).

## Build

```
python tools/sweep.py 5   # from the module root; writes out/sweep.json
python make_charts.py     # charts/frontier.png
python make_audio.py      # also extracts still.png from the clip
python make_cards.py
python render.py          # out/episode04.mp4
python make_extras.py     # thumbnail.png and youtube_description.txt
```

`make_charts.py` needs `out/sweep.json`, so run the sweep first, and run
`mvn -q compile` before either.

## What it covers

1. Title
2. What episode three left behind
3. Why nothing smelled wrong
4. The fix: walkers as weighted demand, one formula
5. Where the weight comes from: 1.8 s / 1.2 s headway ratio
6. The fairness frontier chart
7. Five-seed table, weight 0.5 to 3.0
8. Why five seeds and not one
9. The claim becomes a test
10. What the fix actually cost
11. Split-screen clip
12. Four decisions
13. What we are not claiming
14. What the model ignores
15. Next: three junctions in a row

## Numbers

Seed 42, 1800 s, digest `22dcde5db73498dd` for fair at weight 1.0:

| Policy | Served | Avg | p95 | Worst | Walkers served | Walker avg |
|---|---|---|---|---|---|---|
| fixed | 1446 | 21.5 | 50.1 | 93.2 | 175 | 49.8 |
| adaptive | 1444 | 21.7 | 47.2 | 77.8 | 143 | 206.8 |
| fair 1.0 | 1446 | 22.4 | 48.1 | 87.8 | 187 | 37.4 |

Five-seed averages (the chart and the table card) come from `tools/sweep.py`.

## Rules

- The weight ships at 1.0 because the sweep beat the derived 1.5 on the vehicle
  tail with walkers still five times better than adaptive. If you change the
  default, re-run the sweep, the table card and the narration together.
- `JunctionTest` pins three things for the fair policy: walker average under a
  quarter of adaptive, vehicle p95 under 65 s, and the digest. Update only with
  the numbers, in the same commit.
- Do not add a second weight per crossing here. That is episode 5+ material and
  would need a per-crossing demand model first.
