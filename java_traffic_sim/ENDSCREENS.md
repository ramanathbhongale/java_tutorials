# End screens and the playlist menu

The YouTube Data API cannot create end screens. Everything below is applied in
Studio once per video, about two minutes each.

## Why this design

The player has no menu and no input. The two things that do work on normal
uploads are:

1. A playlist, which YouTube renders as a clickable list next to the player.
2. End screens, which render up to four clickable tiles in the last 20 seconds.

Together they give a menu: the playlist is the list, the end screen is the four
big buttons after each episode.

## Playlist

`Java Traffic Lights: 6 Episodes`
https://www.youtube.com/playlist?list=PLbbv5GEqcjws

Order: menu video, then episodes 1-6. Public. The menu video's description
carries the link.

| Position | Video | Id |
|---|---|---|
| 0 | Menu: six episodes, pick a path | `hMzYWjBqOTw` |
| 1 | Episode 1: a state machine | `tjTgck-UfmA` |
| 2 | Episode 2: virtual time | `QDgzsFus_38` |
| 3 | Episode 3: green by demand | `gakLdO1FwKM` |
| 4 | Episode 4: walkers count now | `vOZ6IRxeDRk` |
| 5 | Episode 5: fair, and still stopped | `boWiEwLSbws` |
| 6 | Episode 6: confidently wrong | `m7Gmklv9Ia8` |

## End screen template

In Studio: video, End screen, Import from template once you have built one.
Place four video elements, all with the same size box on the right-hand side,
title visible, and leave the last two seconds clean.

Do not put an element over the lower fifth of the frame; the player draws the
progress bar there.

### Menu video `hMzYWjBqOTw` (last 20 s)

| Tile | Label | Video |
|---|---|---|
| 1 | Start at episode 1 | `tjTgck-UfmA` |
| 2 | Fairness: episode 4 | `vOZ6IRxeDRk` |
| 3 | Corridor: episode 5 | `boWiEwLSbws` |
| 4 | Learned table: episode 6 | `m7Gmklv9Ia8` |

### Episode 1 `tjTgck-UfmA`

| Tile | Label | Video |
|---|---|---|
| 1 | Next: virtual time | `QDgzsFus_38` |
| 2 | Playlist | playlist element |

### Episode 2 `QDgzsFus_38`

| Tile | Label | Video |
|---|---|---|
| 1 | Next: green by demand | `gakLdO1FwKM` |
| 2 | Back: episode 1 | `tjTgck-UfmA` |
| 3 | Playlist | playlist element |

### Episode 3 `gakLdO1FwKM`

| Tile | Label | Video |
|---|---|---|
| 1 | Next: walkers count | `vOZ6IRxeDRk` |
| 2 | Back: episode 2 | `QDgzsFus_38` |
| 3 | Playlist | playlist element |

### Episode 4 `vOZ6IRxeDRk`

| Tile | Label | Video |
|---|---|---|
| 1 | Next: the corridor | `boWiEwLSbws` |
| 2 | Back: episode 3 | `gakLdO1FwKM` |
| 3 | Playlist | playlist element |

### Episode 5 `boWiEwLSbws`

| Tile | Label | Video |
|---|---|---|
| 1 | Next: the learned table | `m7Gmklv9Ia8` |
| 2 | Back: episode 4 | `vOZ6IRxeDRk` |
| 3 | Playlist | playlist element |

### Episode 6 `m7Gmklv9Ia8`

| Tile | Label | Video |
|---|---|---|
| 1 | Start from episode 1 | `tjTgck-UfmA` |
| 2 | Episode 4: fairness | `vOZ6IRxeDRk` |
| 3 | Episode 5: corridor | `boWiEwLSbws` |
| 4 | Playlist | playlist element |

## Order of work

1. Publish date passes for each episode; end screens can be added while private,
   they just are not visible yet.
2. Apply the six specs above.
3. Re-check the menu video: its four tiles must point at published episodes, so
   do it after 2026-12-18.
4. Optionally set the playlist as the channel's featured playlist; that part is
   also Studio-only.

## Not available

- No API endpoint for end screens, cards, or channel layout.
- No branching inside the player.
- Cards are still limited to one at a time mid-video; end screens carry four.
