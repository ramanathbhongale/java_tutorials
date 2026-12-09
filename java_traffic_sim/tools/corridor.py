"""Sweep the corridor offset, average over seeds, and write out/corridor.json.

    python tools/corridor.py 5

Run from the module root after `mvn -q compile`.
"""
from __future__ import annotations

import json
import re
import subprocess
import sys
from pathlib import Path

SECONDS = 1800
CLASSES = "C:\\Users\\raman\\hermes_workspace\\video\\java_traffic_sim\\target\\classes"
OFFSETS = [0, 5, 10, 15, 20, 25, 30, 35, 40, 45]
KEYS = {
    "complete": r"complete\s+(\d+) through",
    "survival": r"survival\s+([\d.]+)%",
    "stops": r"stops\s+([\d.]+) per",
    "avg": r"arterial avg ([\d.]+) s",
    "p95": r"p95 ([\d.]+) s",
}


def run(policy: str, offset: float, seed: int) -> dict[str, float]:
    out = subprocess.run(
        ["java", "-cp", CLASSES, "io.learning.traffic.Main", "corridor",
         "--policy", policy, "--offset", str(offset), "--seed", str(seed),
         "-s", str(SECONDS)],
        check=True, capture_output=True, text=True).stdout
    return {k: float(re.search(p, out).group(1)) for k, p in KEYS.items()}


def main() -> None:
    seeds = int(sys.argv[1]) if len(sys.argv) > 1 else 5
    data: dict[str, dict[str, list[float]]] = {"offsets": OFFSETS}
    for policy in ("fixed", "adaptive"):
        rows = []
        for offset in OFFSETS:
            totals = {k: 0.0 for k in KEYS}
            for seed in range(1, seeds + 1):
                row = run(policy, offset, seed)
                for k in totals:
                    totals[k] += row[k]
            rows.append({k: round(v / seeds, 2) for k, v in totals.items()})
            print(policy, offset, rows[-1])
        data[policy] = rows

    target = Path("out") / "corridor.json"
    target.parent.mkdir(exist_ok=True)
    target.write_text(json.dumps({"seeds": seeds, "seconds": SECONDS,
                                  **data}, indent=1), encoding="utf-8")
    print(f"wrote {target}")


if __name__ == "__main__":
    main()
