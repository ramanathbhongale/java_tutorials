# java-traffic

Deterministic four-way junction simulation and top-down road renderer for the
traffic lights series.
No GUI, no threads in the model: one tick is one method call.

## Build and test

```
mvn -q test
```

## Run

```
mvn -q compile
java -cp target/classes io.learning.traffic.Main adaptive -s 60
java -cp target/classes io.learning.traffic.Main fixed -s 60
```

- `-s <seconds>` sets the simulated length, default 60.
- `noframes` skips PNG output, for metric comparisons only.
- Frames land in `out/frames-<policy>/fNNNNN.png`, one per 0.5 s tick.

## Encode a clip

```
ffmpeg -y -framerate 20 -i out/frames-adaptive/f%05d.png ^
  -c:v libx264 -pix_fmt yuv420p -crf 20 out/traffic_adaptive.mp4
```

`-framerate 2` plays one tick (0.5 s of simulation) per half second of video, so
the clip runs at real time.

## Layout

| File | Role |
|---|---|
| `Movement` | eight turning movements, conflict rule |
| `Phase` | safe movement sets, validated at construction |
| `Signal` | holds the active phase |
| `Simulator` | virtual clock, arrivals, discharge, gaps, metrics |
| `Policy`, `FixedPolicy`, `AdaptivePolicy` | green-time decision |
| `Metrics` | wait samples, average, p95, max |
| `FrameDumper` | headless PNG dashboard |
| `Main` | scenario runner |

## Status

Engine, tests and renderer are complete. Episode 1 is built:
`episode01/out/episode01.mp4`, 7:49, 15 segments, 60 s engine clip.

See `PLAN.md` for the six-episode outline and the measured fixed-versus-adaptive
comparison, and `episode01/README.md` for the episode build order.
