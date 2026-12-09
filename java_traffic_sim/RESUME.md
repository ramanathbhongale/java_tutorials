# Resume: next session

Saved 2026-12-10, Australia/Sydney.

## Scheduled on YouTube, private with publishAt (23:30 Sydney each day)

| Date | Video | Id |
|---|---|---|
| 2026-12-11 | 80 GitHub certification questions | `dctdKkhHJAY` |
| 2026-12-12 | 80 GitHub Copilot questions (GH-300) | `grKEdC7FnvI` |
| 2026-12-13 | Traffic ep 1: A state machine | `tjTgck-UfmA` |
| 2026-12-14 | Traffic ep 2: Virtual time | `QDgzsFus_38` |
| 2026-12-15 | Traffic ep 3: Green by demand | `gakLdO1FwKM` |
| 2026-12-16 | Traffic ep 4: Walkers count now | `vOZ6IRxeDRk` |
| 2026-12-17 | Traffic ep 5: Fair, and still stopped | `boWiEwLSbws` |

All have thumbnails, chaptered descriptions and English captions.

Episodes 3 and 4 were re-uploaded: `render.py` used to let the concat demuxer
hold each card group's last image for one extra duration, so the clip drifted
about 35 s late. `render.py` now passes `-t` with the exact card total. The old
ids `x7ocDEifO20` and `gQ7oe3Dwn40` are deleted.

## Shorts

80 uploaded, last slot 2027-02-25. Nothing pending.

## Code

https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim
18 tests pass. Corridor of three junctions, offset as a constructor argument,
survival metric with a 2 s floor.

## Next task: episode 6, a policy that learns

Fixed timing wins the corridor, adaptive wins the single junction, neither
learns. Episode 6:

1. Replace `Policy` with a tabular Q-learning controller over
   (phase, queue bucket) states.
2. Train offline on one demand stream, evaluate on another, and report both.
3. Show the failure mode that matters: what the table does when it meets a
   state it has never seen, and why "greedy on an unseen state" is a safety
   question, not a tuning question.
4. Keep the corridor and single-junction baselines; do not carry episode 5
   survival numbers into the learned-policy claims.

## Parked

- 30-minute set from episodes 4-6 for the interview playlist (ROADMAP row 8).
- Traffic pros and cons 30-minute set.
