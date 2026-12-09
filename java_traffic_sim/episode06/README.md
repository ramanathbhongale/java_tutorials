# Episode 6: confidently wrong

14 segments, 1300 words, 7:56. The learned policy: a table, a fallback, two
counters, and a demand it did not train for.

## Build

```
python make_charts.py        # charts/learned.png, numbers hardcoded below
python make_audio.py
python make_cards.py
python render.py             # out/episode06.mp4
python make_extras.py        # thumbnail.png and youtube_description.txt
```

The chart is drawn from the printed output of:

```
java -cp target/classes io.learning.traffic.Main learn --shift 3.0
```

Run that first and update the arrays in `make_charts.py` if the numbers moved.
There is no clip in this episode; the table card carries the visual.

## What it covers

1. Title: the person writes a table, the junction decides
2. What five episodes taught us
3. What a learned policy looks like here
4. The runtime: a hash lookup and two counters
5. How the table got filled: policy iteration, three seeds
6. Only the cells we actually visited
7. The table, trained on vehicles
8. The comparison chart at two demands
9. The reward is the policy: weight 0.1 against 1.0
10. The cells that were never trained
11. Two tests, one about absence
12. What we are not claiming
13. What a production version needs
14. End of the series

## Numbers

`Main learn --shift 3.0`: trained on seeds 17/23/29 for 900 s at demand 0.55,
evaluated on seed 42 for 1800 s.

| Policy | vehicles | p95 | walkers | unseen |
|---|---|---|---|---|
| fixed | 22.4 | 52.3 | 41.7 | - |
| adaptive | 22.7 | 47.4 | 174.2 | - |
| fair | 21.5 | 44.4 | 36.1 | - |
| learned 0.1 | 20.1 | 44.8 | 34.8 | 0.0 % |
| learned 1.0 | 24.5 | 60.3 | 20.1 | 2.0 % |

At 3x demand (1.65):

| Policy | vehicles | p95 | walkers | unseen |
|---|---|---|---|---|
| fixed | 21.6 | 50.3 | 62.5 | - |
| adaptive | 22.4 | 46.6 | 239.2 | - |
| fair | 21.3 | 46.0 | 36.7 | - |
| learned 0.1 | 19.1 | 41.5 | 52.4 | 1.5 % |
| learned 1.0 | 28.3 | 85.0 | 21.0 | 3.5 % |

## Rules

- The table is pruned to states visited at least twice. Never fill a cell just
  to make the grid look complete; the miss counter is the point.
- Training is policy iteration over `{5, 6, 8, 10, 14}` with a 98 % throughput
  floor. If you change the candidates, re-run the sweep and the chart together.
- The two tests train their own tables in-memory, so they add about four seconds
  to the suite. Keep the training short there; the episode numbers come from the
  900 s training run, not from the tests.
