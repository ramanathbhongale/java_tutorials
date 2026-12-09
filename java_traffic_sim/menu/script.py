"""Playlist menu video: three paths, thirty seconds, no episode number.

The end screen, added in Studio, carries the four choices. This file only has to
name them and stay short enough to watch twice.
"""

EPISODE = 0
TITLE = "Six episodes, one engine"
SUBTITLE = "Pick a path below"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Java traffic lights, six episodes, one engine. Every episode runs "
            "about eight minutes and stands alone, so you can start anywhere. "
            "The four cards at the end of this video jump straight to the most "
            "useful places, and the full playlist is in the description."
        ),
    ),
    dict(
        kind="bullets",
        heading="Where to start",
        bullets=[
            "New here: episode 1, the state machine",
            "Care about fairness: episode 4",
            "Want coordination: episode 5, the corridor",
            "Want the learned table: episode 6",
        ],
        narration=(
            "If you are new, start at episode one and build the engine from "
            "scratch. If you care about fairness, episode four puts walkers into "
            "the formula and measures what vehicles pay. If you want the "
            "coordination puzzle, episode five puts three junctions in a row and "
            "shows why local fairness does not compose. And if you want the "
            "learned policy, episode six trains a table and then breaks it with "
            "demand it never saw."
        ),
    ),
    dict(
        kind="outro",
        heading="Pick one",
        sub="Cards on screen now",
        narration=(
            "Pick one of the four cards, or open the playlist for the full order. "
            "Java twenty one, no frameworks, all the code public. See you in "
            "there."
        ),
    ),
]
