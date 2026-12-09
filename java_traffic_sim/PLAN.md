# Traffic lights series: plan

Six episodes, 8-10 minutes each, then one 30-minute "AI in traffic lights,
advantages and disadvantages" set cut from episodes 4-6 for the interview
playlist.

Audience: Java developers, advanced. Concurrency, scheduling and measurement,
not beginner syntax.

Visuals: headless frames from the engine, assembled with ffmpeg. No GUI, no
screen capture. The animation is data, so it can be re-rendered when a number
changes.

## Model

Four-way junction, right-hand traffic, twelve movements: straight, left and
right from each of N, E, S, W. Three lanes per approach, each movement in its
own lane, so through and right traffic never queue in the same place.

Pedestrians cross at four zebra crossings, in a phase where every vehicle light
is red.

Five phases: NS straight and right, NS left, EW straight and right, EW left,
pedestrian crossing. Two seconds of all-red between phases.

Safety invariant: a phase is a set of movements that do not conflict, checked
at construction, so no lamp can go green against another.

The renderer is a top-down road view: asphalt, lane arrows, stop lines, zebra
crossings, signal lamps, queued cars, moving cars and walkers, one PNG per
0.05 s tick.

## Episode outline

| # | Title | Code focus | Measured |
|---|---|---|---|
| 1 | Model the junction: twelve movements, five phases | enums, records, invariants, first test | none yet |
| 2 | Virtual time beats sleeping threads | clock interface, pacing, replay digest | same digest on both clocks |
| 3 | Sensors: split the green by demand | strategy pattern, policy interface | avg and p95 wait |
| 4 | Pedestrians have no lobby: starvation by demand share | fairness, minimum green, walk requests | pedestrian wait |
| 5 | A corridor of three junctions | coordination, offsets | throughput, platoon survival |
| 6 | Fixed, adaptive and learned timing | measurement, Q-learning | wait, p95, worst case |

## Finding to build episodes 3, 4 and 6 on

Two 1800-second runs, seed 42, same demand:

| Policy | Served | Avg wait | p95 wait | Max wait | Pedestrian avg |
|---|---|---|---|---|---|
| Fixed | 1446 | 21.5 s | 50.1 s | 93.2 s | 49.8 s |
| Adaptive | 1444 | 21.7 s | 47.2 s | 77.8 s | 206.8 s |

Adaptive cuts vehicle p95 by six percent and the worst wait by sixteen
percent, and multiplies pedestrian wait by four. The adaptive policy divides
green time by vehicle demand, and walkers are not in that demand. That is the
whole argument of the series: a policy optimises what it measures. It is the
material for episode 4 and for the 30-minute pros and cons set, with numbers
from our own engine.

## Production pipeline

1. `mvn -q test` and `java -cp target/classes io.learning.traffic.Main <policy> -s <seconds>`
2. frames land in `out/frames-<policy>/fNNNNN.png`, one per 0.5 s tick.
3. `ffmpeg -framerate 2 -i out/frames-<policy>/f%05d.png -c:v libx264 -pix_fmt yuv420p out/clip.mp4`
   gives real-time playback.
4. Episode video: existing slide and TTS pipeline, with these clips as inserts.

## Episode 1 deliverable

- Script: why a junction is a state machine, not a drawing.
- Cards: the eight movements, the conflict table, the five phases.
- Demo clip: 60 s adaptive run, showing lanes, arrows, lamps, queues and walkers.
- Takeaway: safety is an invariant you can test, not a picture you trust.

Built. `episode01/out/episode01.mp4`, 7:49, 15 segments, 1236 words, 60 s clip.
Still missing: thumbnail with face, description, and any upload decision.

## Episode 2 deliverable

- Script: why a sleep inside the loop costs 30 minutes, determinism and replay.
- Cards: the Clock interface, both clocks, the tick, the digest, the run matrix.
- Demo clip: 60 s recorded with --clock real, so playback is one times speed.
- Takeaway: time is an input behind an interface, and replay is proven by a digest.

Built. episode02/out/episode02.mp4, 8:27, 15 segments, 1312 words.
Measured: 1800 simulated seconds in 0.21 s, same digest as the sleeping run.

## Episode 3 deliverable

- Script: a detector is a count, a validated Reading, the demand split, the
  measured gain, and the walkers the formula ignores.
- Cards: old signature, Reading, validation, the seam in enterPhase, the
  four-line split, the 1800 s table, the digest pin.
- Demo clip: 40 s split screen, fixed left, adaptive right, same seed.
- Takeaway: give the policy one immutable reading, and pin behaviour with a
  digest so an interface refactor is proven, not trusted.

Built. episode03/out/episode03.mp4, 8:17, 16 segments, 1385 words.
Measured: p95 50.1 to 47.2 s, worst 93.2 to 77.8 s, walkers 49.8 to 206.8 s.

## Episode 4 deliverable

- Script: walkers were in the reading and never in the formula, so the policy
  optimised them away. The fix is one formula and one exchange rate.
- Cards: the scoreboard, the fair split, the headway derivation, the five-seed
  frontier chart, the sweep table, the three pinned tests, the cost table.
- Demo clip: 40 s split screen, adaptive left, fair right, same seed.
- Takeaway: a metric is a promise about who matters, and the weight is a
  measurement, not a truth.

Built. episode04/out/episode04.mp4, 8:39, 15 segments, 1411 words.
Measured, seed 42: walkers 206.8 to 37.4 s, p95 47.2 to 48.1 s, throughput
1444 to 1446. Five seeds: fair 1.0 gives p95 48.3 against adaptive 48.7 and
walker wait 36.3 against 196.0.

## Episode 5 deliverable

- Script: three junctions, each locally fair, one corridor that is not. The
  missing property is coordination, and it is worth about 17 s per vehicle.
- Cards: three clocks, the survival metric, the offset sweep, the adaptive
  failure, the tail that does not move, the limits.
- Demo clip: 40 s two-panel animation, offset 0 against offset 20, one car.
- Takeaway: a local optimum is only local to something; the offset is a
  constructor argument, not a policy improvement.

Built. episode05/out/episode05.mp4, 8:11, 14 segments, 1377 words.
Measured, five seeds: fixed timing at offset 20 s carries 100% of the platoon
with 0.94 stops per vehicle and 8.4 s arterial average, against 0% survival and
25.5 s at offset 0. Adaptive never exceeds 15.3% survival at any offset.

## Episode 6 deliverable

- Script: replace the formula with a table, train it on three seeds, then run it
  on demand it never saw. The failure is coverage, not correctness.
- Cards: the lookup runtime, the pruning rule, the table, the two-demand chart,
  the reward-weight flip, the unseen-state counts, the production checklist.
- Takeaway: a learned table is a lookup with no interpolation; the reward weight
  is the policy, and coverage is an alert.

Built. episode06/out/episode06.mp4, 7:56, 14 segments, 1300 words.
Trained on seeds 17/23/29 at demand 0.55, evaluated seed 42 at 0.55 and 1.65.
Vehicle-weighted table: 20.1 s vehicles, 34.8 s walkers at home, 19.1 and 52.4
at 3x demand, 1.5% unseen. Walker-weighted table: 24.5 and 20.1 at home, 28.3
and 21.0 at 3x, worst p95 85 s, 3.5% unseen.

## Deliberate simplifications

- `ponytail:` the policy reads the reading once, at phase start, not during the
  green. Upgrade path: sample each tick and extend while cars keep arriving.
- `ponytail:` pedestrians only cross in the scatter phase, no per-crosswalk
  walk signal. Upgrade path: episode 4 adds per-crosswalk requests and a
  fairness bound.
- `ponytail:` the renderer is a dashboard, not a road map. Upgrade path: a
  geometric map once the numbers are settled.
- `ponytail:` arrivals are Poisson with fixed rates, no peak-hour profile.
  Upgrade path: a demand profile per episode when comparing policies.
