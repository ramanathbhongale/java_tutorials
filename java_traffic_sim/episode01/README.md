# Episode 1: a traffic light is a state machine

15 segments, 1293 words, 8:15. Narration with `en-US-AvaNeural`, cards in the
quiz visual language, and a 60 s road view clip from the engine.

## Build

```
python make_cards.py
python make_audio.py      # also extracts still.png for the clip card
python render.py          # out/episode01.mp4
python make_extras.py     # thumbnail.png and youtube_description.txt
```

Order matters once only: `make_audio.py` writes `still.png`, so run it before
`make_cards.py` on a clean checkout, or just run all three in the order above
and then `make_cards.py` again.

## What it covers

1. Title
2. The hard part is not the drawing: three promises
3. Twelve movements, not four
4. Where the traffic comes from: Poisson arrivals, headways
5. The conflict table, including right turns
6. One unsafe phase is impossible
7. Five phases and the all red gap
8. The policy decides the green
9. One tick is one method call
10. What the tests prove
11. The invariant, as a test
12. Run it: 60 s clip of the road view
13. Six small classes
14. What this model ignores
15. Next: the clock

## Notes

- Narration must match the code. Changing `FixedPolicy` numbers means changing
  the script: ten seconds through, five left, six pedestrians.
- The clip is `../out/traffic_adaptive.mp4`, upscaled to 1920x1080. Regenerate
  it with the engine before rebuilding if the model changes.
- `still.png` doubles as the thumbnail source.
- No music bed. Add one when the series sound is decided.
