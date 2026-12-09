# Resume: next session

Saved 2026-12-10, Australia/Sydney. The traffic series is finished and scheduled.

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
| 2026-12-18 | Traffic ep 6: Confidently wrong | `m7Gmklv9Ia8` |

All have thumbnails, chaptered descriptions and English captions.

Menu video hMzYWjBqOTw is public, first in playlist PLbbv5GEqcjws
(https://www.youtube.com/playlist?list=PLbbv5GEqcjws). Episodes 1-6 follow it in
order. End-screen specs are in ENDSCREENS.md; the API cannot set them, so they
are a Studio task.

## Shorts

80 uploaded, last slot 2027-02-25. Nothing pending.

## Code

https://github.com/ramanathbhongale/java_tutorials/tree/main/java_traffic_sim
20 tests pass. Junction, clock, reading, fair policy, corridor, learned table.

## Manual Studio task: end screens

Apply the six per-video specs in ENDSCREENS.md (four tiles on the menu, next /
back / playlist on each episode). Do the menu video after 2026-12-18 so all four
tiles resolve.

## Next task: the 30-minute interview set (ROADMAP row 8)

Build from episodes 4-6, not from the whole series:

1. Open with the fairness trade from episode 4: the same policy that is
   defensible locally starves walkers when the metric omits them.
2. Middle: coordination from episode 5. Offset as a constructor argument, the
   plateau and the cliff, why adaptive cannot hold a wave.
3. Close with episode 6: the learned table, coverage, and the unseen-state
   fallback. End on "correctness is a property of the code, adequacy is a
   property of the objective".
4. Format is the interview set: 30 minutes, question and answer voices, one
   chart per segment, no clip. Reuse `make_audio.py` with two voices the way the
   quiz sets do.

## Parked

- Traffic pros and cons 30-minute set.
- A corridor with spillback or a second offset direction, if the series ever
  gets an advanced follow-up. That needs a queue model between junctions first.
