"""Draw the fairness frontier from out/sweep.json.

    python make_charts.py

One figure, 1920x1080, same palette as the cards: pedestrian wait falls as the
walker weight rises, and the vehicle tail pays for it.
"""
from __future__ import annotations

import json
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402

ROOT = Path(__file__).resolve().parent
SWEEP = json.loads((ROOT / ".." / "out" / "sweep.json").read_text(encoding="utf-8"))
CHARTS = ROOT / "charts"
CHARTS.mkdir(exist_ok=True)

BG = "#09101a"
TEXT = "#e2e8f0"
MUTED = "#94a3b8"
AMBER = "#f59e0b"
GREEN = "#34d399"
RED = "#ef4444"
GRID = "#1e293b"


def series(name: str, key: str) -> float:
    return SWEEP["results"][name][key]


def main() -> None:
    weights = [0.5, 1, 1.5, 2, 3]
    names = [f"fair {w}" for w in weights]
    peds = [series(n, "peds") for n in names]
    p95 = [series(n, "p95") for n in names]
    adaptive_peds, fixed_peds = series("adaptive", "peds"), series("fixed", "peds")
    adaptive_p95, fixed_p95 = series("adaptive", "p95"), series("fixed", "p95")

    fig, axes = plt.subplots(1, 2, figsize=(16, 9), dpi=120)
    fig.patch.set_facecolor(BG)

    for ax in axes:
        ax.set_facecolor(BG)
        ax.grid(True, color=GRID, linewidth=1.2)
        ax.tick_params(colors=MUTED, labelsize=15)
        for spine in ax.spines.values():
            spine.set_color(GRID)
        ax.set_xlabel("walker weight (vehicle slots per walker)",
                      color=MUTED, fontsize=16)

    a = axes[0]
    a.plot(weights, peds, color=AMBER, linewidth=4, marker="o", markersize=9)
    a.axhline(adaptive_peds, color=RED, linestyle="--", linewidth=2.5,
              label=f"adaptive: {adaptive_peds:.0f} s")
    a.axhline(fixed_peds, color=GREEN, linestyle=":", linewidth=2.5,
              label=f"fixed: {fixed_peds:.0f} s")
    a.set_ylabel("pedestrian average wait (s)", color=MUTED, fontsize=16)
    a.set_title("Walkers: what they stop paying", color=TEXT, fontsize=22,
                loc="left", pad=14)
    a.legend(facecolor=BG, edgecolor=GRID, labelcolor=TEXT, fontsize=15)
    for w, v in zip(weights, peds):
        a.annotate(f"{v:.0f}", (w, v), textcoords="offset points", xytext=(0, 14),
                   color=TEXT, fontsize=14, ha="center")

    b = axes[1]
    b.plot(weights, p95, color=AMBER, linewidth=4, marker="o", markersize=9)
    b.axhline(adaptive_p95, color=RED, linestyle="--", linewidth=2.5,
              label=f"adaptive: {adaptive_p95:.1f} s")
    b.axhline(fixed_p95, color=GREEN, linestyle=":", linewidth=2.5,
              label=f"fixed: {fixed_p95:.1f} s")
    b.set_ylabel("vehicle p95 wait (s)", color=MUTED, fontsize=16)
    b.set_title("Vehicles: what they start paying", color=TEXT, fontsize=22,
                loc="left", pad=14)
    b.legend(facecolor=BG, edgecolor=GRID, labelcolor=TEXT, fontsize=15)
    for w, v in zip(weights, p95):
        b.annotate(f"{v:.1f}", (w, v), textcoords="offset points", xytext=(0, 14),
                   color=TEXT, fontsize=14, ha="center")

    seeds = SWEEP["seeds"]
    seconds = int(SWEEP["seconds"])
    fig.text(0.01, 0.955, "The fairness frontier", color=TEXT, fontsize=30,
             fontweight="bold")
    fig.text(0.99, 0.955, f"{seeds} seeds, {seconds} s each", color=MUTED,
             fontsize=15, ha="right")
    fig.tight_layout(rect=(0, 0, 1, 0.90))
    out = CHARTS / "frontier.png"
    fig.savefig(out, facecolor=BG)
    print(f"{out} written")


if __name__ == "__main__":
    main()
