"""Draw the learned-policy comparison for episode 6.

    python make_charts.py

Numbers come from `java ... Main learn --shift 3.0` at the module root:
three training seeds, 900 s each, evaluation on seed 42 for 1800 s.
"""
from __future__ import annotations

from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
import numpy as np  # noqa: E402

ROOT = Path(__file__).resolve().parent
CHARTS = ROOT / "charts"
CHARTS.mkdir(exist_ok=True)

BG = "#09101a"
TEXT = "#e2e8f0"
MUTED = "#94a3b8"
AMBER = "#f59e0b"
GREEN = "#34d399"
BLUE = "#60a5fa"
RED = "#f87171"
GRID = "#1e293b"

POLICIES = ["fixed", "adaptive", "fair", "learned 0.1", "learned 1.0"]
TRAIN_VEHICLE = [22.4, 22.7, 21.5, 20.1, 24.5]
TRAIN_WALKER = [41.7, 174.2, 36.1, 34.8, 20.1]
SHIFT_VEHICLE = [21.6, 22.4, 21.3, 19.1, 28.3]
SHIFT_WALKER = [62.5, 239.2, 36.7, 52.4, 21.0]
UNSEEN_TRAIN = [None, None, None, 0.0, 2.0]
UNSEEN_SHIFT = [None, None, None, 1.5, 3.5]


def bars(ax, train, shift, title, ylabel, show_unseen=False):
    x = np.arange(len(POLICIES))
    width = 0.38
    left = ax.bar(x - width / 2, train, width, color=GREEN,
                  label="trained demand")
    right = ax.bar(x + width / 2, shift, width, color=RED,
                   label="3x demand")
    for bar, value, unseen in zip(left, train, UNSEEN_TRAIN):
        ax.text(bar.get_x() + bar.get_width() / 2, value + 3, f"{value:.1f}",
                color=MUTED, fontsize=13, ha="center")
        if unseen is not None and show_unseen:
            ax.text(bar.get_x() + bar.get_width() / 2, value / 2,
                    f"{unseen:.0f}%\nnew", color=BG, fontsize=12,
                    ha="center", va="center", fontweight="bold")
    for bar, value, unseen in zip(right, shift, UNSEEN_SHIFT):
        ax.text(bar.get_x() + bar.get_width() / 2, value + 3, f"{value:.1f}",
                color=MUTED, fontsize=13, ha="center")
        if unseen is not None and show_unseen:
            ax.text(bar.get_x() + bar.get_width() / 2, value / 2,
                    f"{unseen:.0f}%\nnew", color=BG, fontsize=12,
                    ha="center", va="center", fontweight="bold")
    ax.set_title(title, color=TEXT, fontsize=21, loc="left", pad=14)
    ax.set_ylabel(ylabel, color=MUTED, fontsize=16)
    ax.set_xticks(x)
    ax.set_xticklabels(POLICIES, color=MUTED, fontsize=14)
    ax.grid(True, axis="y", color=GRID, linewidth=1.2)
    ax.set_axisbelow(True)
    for spine in ax.spines.values():
        spine.set_color(GRID)
    ax.tick_params(colors=MUTED, labelsize=14)


def main() -> None:
    fig, axes = plt.subplots(1, 2, figsize=(16, 9), dpi=120)
    fig.patch.set_facecolor(BG)
    for ax in axes:
        ax.set_facecolor(BG)

    bars(axes[0], TRAIN_VEHICLE, SHIFT_VEHICLE,
         "Vehicle average wait (s)", "seconds", show_unseen=True)
    bars(axes[1], TRAIN_WALKER, SHIFT_WALKER,
         "Walker average wait (s)", "seconds")
    axes[0].legend(facecolor=BG, edgecolor=GRID, labelcolor=TEXT, fontsize=14)
    axes[1].set_ylim(0, 260)

    fig.text(0.01, 0.955, "The table is only as good as the demand it met",
             color=TEXT, fontsize=30, fontweight="bold")
    fig.text(0.99, 0.955, "3 seeds trained, seed 42 evaluated, 1800 s",
             color=MUTED, fontsize=15, ha="right")
    fig.tight_layout(rect=(0, 0, 1, 0.90))
    out = CHARTS / "learned.png"
    fig.savefig(out, facecolor=BG)
    print(f"{out} written")


if __name__ == "__main__":
    main()
