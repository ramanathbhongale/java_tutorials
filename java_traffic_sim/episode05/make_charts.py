"""Draw the corridor offset sweep from out/corridor.json.

    python make_charts.py

Two panels: platoon survival and arterial average wait, fixed against adaptive.
"""
from __future__ import annotations

import json
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402

ROOT = Path(__file__).resolve().parent
SWEEP = json.loads((ROOT / ".." / "out" / "corridor.json").read_text(encoding="utf-8"))
CHARTS = ROOT / "charts"
CHARTS.mkdir(exist_ok=True)

BG = "#09101a"
TEXT = "#e2e8f0"
MUTED = "#94a3b8"
AMBER = "#f59e0b"
GREEN = "#34d399"
GRID = "#1e293b"
BLUE = "#60a5fa"


def column(policy: str, key: str) -> list[float]:
    return [row[key] for row in SWEEP[policy]]


def main() -> None:
    offsets = SWEEP["offsets"]
    fig, axes = plt.subplots(1, 2, figsize=(16, 9), dpi=120)
    fig.patch.set_facecolor(BG)

    for ax in axes:
        ax.set_facecolor(BG)
        ax.grid(True, color=GRID, linewidth=1.2)
        ax.tick_params(colors=MUTED, labelsize=15)
        for spine in ax.spines.values():
            spine.set_color(GRID)
        ax.set_xlabel("offset between junctions (s)", color=MUTED, fontsize=16)

    a = axes[0]
    a.plot(offsets, column("fixed", "survival"), color=AMBER, linewidth=4,
           marker="o", markersize=9, label="fixed timing")
    a.plot(offsets, column("adaptive", "survival"), color=BLUE,
           linewidth=4, marker="s", markersize=8, label="adaptive")
    a.axvline(20, color=MUTED, linestyle=":", linewidth=2)
    a.annotate("travel time", (20, 50), textcoords="offset points",
               xytext=(10, 0), color=MUTED, fontsize=15)
    a.set_ylabel("platoon survival (%)", color=MUTED, fontsize=16)
    a.set_title("Vehicles that never stop after junction one", color=TEXT,
                fontsize=21, loc="left", pad=14)
    a.set_ylim(-5, 110)
    a.legend(facecolor=BG, edgecolor=GRID, labelcolor=TEXT, fontsize=15)

    b = axes[1]
    b.plot(offsets, column("fixed", "avg"), color=AMBER, linewidth=4,
           marker="o", markersize=9, label="fixed timing")
    b.plot(offsets, column("adaptive", "avg"), color=BLUE, linewidth=4,
           marker="s", markersize=8, label="adaptive")
    b.axvline(20, color=MUTED, linestyle=":", linewidth=2)
    b.set_ylabel("arterial average wait (s)", color=MUTED, fontsize=16)
    b.set_title("What every vehicle waits along the corridor", color=TEXT,
                fontsize=21, loc="left", pad=14)
    b.legend(facecolor=BG, edgecolor=GRID, labelcolor=TEXT, fontsize=15)

    seeds = SWEEP["seeds"]
    fig.text(0.01, 0.955, "One number decides the wave: the offset", color=TEXT,
             fontsize=30, fontweight="bold")
    fig.text(0.99, 0.955, f"{seeds} seeds, three junctions, 400 m apart",
             color=MUTED, fontsize=15, ha="right")
    fig.tight_layout(rect=(0, 0, 1, 0.90))
    out = CHARTS / "sweep.png"
    fig.savefig(out, facecolor=BG)
    print(f"{out} written")


if __name__ == "__main__":
    main()
