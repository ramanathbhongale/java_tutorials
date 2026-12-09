"""Average the engine metrics across seeds, so one lucky seed cannot carry a claim.

    python tools/sweep.py 5

Run from the module root, after `mvn -q compile`. Prints one row per policy and
walker weight, averaged over seeds 1..N.
"""
from __future__ import annotations

import json
import re
import subprocess
import sys
from pathlib import Path

SECONDS = 1800
CLASSES = "C:\\Users\\raman\\hermes_workspace\\video\\java_traffic_sim\\target\\classes"

KEYS = {
    "served": r"served\s+(\d+) vehicles",
    "avg": r"avg wait\s+([\d.]+)",
    "p95": r"p95 wait\s+([\d.]+)",
    "max": r"max wait\s+([\d.]+)",
    "peds": r"peds avg\s+([\d.]+)",
}


def run(args: list[str]) -> dict[str, float]:
    out = subprocess.run(
        ["java", "-cp", CLASSES, "io.learning.traffic.Main", *args,
         "-s", str(SECONDS), "noframes"],
        check=True, capture_output=True, text=True).stdout
    return {k: float(re.search(p, out).group(1)) for k, p in KEYS.items()}


def main() -> None:
    seeds = int(sys.argv[1]) if len(sys.argv) > 1 else 5
    cases = [("fixed", [])]
    cases.append(("adaptive", []))
    for weight in (0.5, 1, 1.5, 2, 3):
        cases.append((f"fair {weight}", ["--walker-weight", str(weight)]))
    print(f"{'policy':<12} {'served':>7} {'avg':>6} {'p95':>6} {'max':>7} {'peds':>7}")
    results = {}
    for name, extra in cases:
        totals = {k: 0.0 for k in KEYS}
        for seed in range(1, seeds + 1):
            row = run([name.split()[0], "--seed", str(seed), *extra])
            for k in totals:
                totals[k] += row[k]
        avg = {k: round(v / seeds, 2) for k, v in totals.items()}
        results[name] = avg
        print(f"{name:<12} {avg['served']:>7.0f} {avg['avg']:>6.1f} "
              f"{avg['p95']:>6.1f} {avg['max']:>7.1f} {avg['peds']:>7.1f}")

    target = Path("out") / "sweep.json"
    target.parent.mkdir(exist_ok=True)
    target.write_text(json.dumps({"seeds": seeds, "seconds": SECONDS,
                                  "results": results}, indent=1),
                      encoding="utf-8")
    print(f"wrote {target}")


if __name__ == "__main__":
    main()
