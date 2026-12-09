"""Episode 4 script: pedestrians have no lobby.

Each segment is one card plus the narration spoken over it. The chart segment
is the five-seed fairness frontier; the clip is adaptive on the left, fair on
the right.
"""

EPISODE = 4
TITLE = "Pedestrians have no lobby"
SUBTITLE = "Put the walkers in the formula"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode four. Last time we gave the policy a detector reading and "
            "learned an uncomfortable number: walkers went from forty nine "
            "seconds of average wait to two hundred and six. Nothing crashed. "
            "Every test passed. The policy did exactly what we asked, which is "
            "the problem. Today we put walkers in the formula, then measure what "
            "vehicle traffic pays for it."
        ),
    ),
    dict(
        kind="bullets",
        heading="What episode three left behind",
        bullets=[
            "Walkers served fell from 175 to 143",
            "Average walker wait: 49.8 s, then 206.8 s",
            "Vehicle p95 improved: 50.1 s to 47.2 s",
            "Every test still passed",
        ],
        narration=(
            "Here is the scoreboard from the last episode, seed forty two. "
            "Adaptive control cut the vehicle ninety fifth percentile by three "
            "seconds and the worst wait by fifteen, which is a real gain. It also "
            "cut the number of walkers served and quadrupled the average walker "
            "wait, from forty nine point eight seconds to two hundred and six "
            "point eight. No exception was thrown, because there was nothing to "
            "throw. The code is correct and the outcome is indefensible."
        ),
    ),
    dict(
        kind="bullets",
        heading="Why nothing smelled wrong",
        bullets=[
            "The reading had walkersWaiting since episode three",
            "The formula never read the field",
            "A total is a sum of what you chose to add",
            "A metric is a promise about who matters",
        ],
        narration=(
            "The reading already carried a walker count. We added that field and "
            "then never used it, which is the most common way a fairness bug "
            "enters a system: the data is there, the formula is somewhere else, "
            "and nobody owns the gap. The green split sums vehicle demand. "
            "Anything not in that sum is not in the objective, and anything not "
            "in the objective is invisible to the optimiser, however visible it is "
            "on the pavement. That is not a Java problem, it is a specification "
            "problem wearing a Java costume."
        ),
    ),
    dict(
        kind="code",
        heading="The fix is two lines",
        code=(
            "double walkerDemand = walkersWaiting * weight;\n"
            "double here = walking ? walkerDemand : waitingHere;\n"
            "double total = waitingTotal + walkerDemand;\n"
            "double share = totalGreen * here / total;\n"
            "return clamp(share, minGreen, maxGreen);"
        ),
        narration=(
            "The fair policy is the adaptive policy with walkers converted into "
            "vehicle equivalents and added to both sides of the fraction. "
            "Walkers count in the denominator, so the pool is shared with them, "
            "and they count in the numerator of their own phase, so a long "
            "pedestrian queue earns a long green. Vehicle phases still get their "
            "share of the vehicle demand. One formula, five lines, no special "
            "cases, and the clamps from episode three still hold the junction "
            "together."
        ),
    ),
    dict(
        kind="bullets",
        heading="Where the weight comes from",
        bullets=[
            "A walker leaves the kerb every 1.2 s",
            "A through vehicle leaves every 1.8 s",
            "Headway ratio: one walker is 1.5 vehicle slots",
            "That is the starting point, not the answer",
        ],
        narration=(
            "To put a walker in a vehicle queue you need an exchange rate, and "
            "the engine already tells you one. A walker crosses the kerb every "
            "one point two seconds, a through vehicle every one point eight, so "
            "one walker occupies about one point five vehicle slots of green "
            "time. Notice this is not a moral weight, it is a headway ratio, and "
            "it is derived from two constants we already wrote down. That gives "
            "us a defensible starting value and, more importantly, something to "
            "measure against instead of argue about."
        ),
    ),
    dict(
        kind="chart",
        heading="The fairness frontier",
        chart="frontier.png",
        narration=(
            "So we swept the weight from half a vehicle to three, five seeds per "
            "point, eighteen hundred seconds each. The left panel is what walkers "
            "stop paying: two hundred seconds at zero weight, seventy nine at "
            "half, thirty six at one, and it flattens out in the twenties no "
            "matter how hard you push. The right panel is what vehicles start "
            "paying: the vehicle ninety fifth percentile climbs from forty seven "
            "to sixty as the weight grows, crossing the adaptive line around "
            "weight one. The shape is the whole story. Walker benefit is steep at "
            "first and saturates. Vehicle cost is flat at first and then "
            "accelerates."
        ),
    ),
    dict(
        kind="table",
        heading="Five seeds, thirty minutes each",
        columns=["Policy", "Avg", "p95", "Worst", "Walkers"],
        rows=[
            ["adaptive", "22.6 s", "48.7 s", "101.1 s", "196.0 s"],
            ["fair 0.5", "21.6 s", "47.0 s", "95.7 s", "78.6 s"],
            ["fair 1.0", "22.1 s", "48.3 s", "99.4 s", "36.3 s"],
            ["fair 1.5", "23.0 s", "51.4 s", "108.9 s", "26.1 s"],
            ["fair 3.0", "25.7 s", "60.6 s", "132.9 s", "21.1 s"],
        ],
        narration=(
            "The numbers behind the chart, averaged over five seeds. Adaptive "
            "holds walkers at a hundred and ninety six seconds. A weight of one "
            "drops that to thirty six, and lands the vehicle ninety fifth "
            "percentile at forty eight point three, which is a tenth of a second "
            "better than adaptive. Read that again: a weight of one is not a "
            "trade-off, it is close to a free improvement on every figure in the "
            "row. At half a vehicle it is even better for cars, forty seven and "
            "ninety five point seven worst case, but walkers still wait seventy "
            "nine seconds. Weight three buys another fifteen seconds for walkers "
            "and costs vehicles twelve on the tail. Between one and three the "
            "curve is genuinely a choice, and that choice belongs to a human, not "
            "to a default in a record."
        ),
    ),
    dict(
        kind="bullets",
        heading="Why five seeds and not one",
        bullets=[
            "One seed is deterministic, not representative",
            "A single run can be lucky in both directions",
            "Five seeds made the curve monotonic",
            "Report the spread, then argue about the mean",
        ],
        narration=(
            "A word on method, because this is where simulation work usually "
            "gets sloppy. The engine is deterministic, so a single seed is "
            "perfectly reproducible, and that makes it tempting to run seed forty "
            "two and quote the result. Our own single-seed sweep was not "
            "monotonic: weight two looked worse than weight one point five on "
            "maximum wait, purely because a different queue formed at a different "
            "moment. Five seeds smoothed the curve and made the ordering stable. "
            "Determinism buys reproducibility, not representativeness. Those are "
            "different claims and only one of them is a test."
        ),
    ),
    dict(
        kind="code",
        heading="The claim becomes a test",
        code=(
            "Simulator fair = new Simulator(42, new FairPolicy());\n"
            "fair.run(1800);\n"
            "assertTrue(fair.metrics().averagePedestrianWait()\n"
            "        < adaptive.metrics().averagePedestrianWait() / 4);\n"
            "assertTrue(fair.metrics().p95VehicleWait() < 65);\n"
            "assertEquals(0x22dcde5db73498ddL, fair.digest());"
        ),
        narration=(
            "The result is pinned three ways. Walker average wait must stay below "
            "a quarter of the adaptive value, so the starvation cannot come back. "
            "The vehicle ninety fifth percentile must stay under sixty five "
            "seconds, so a future tweak cannot quietly ruin cars while the walker "
            "test still passes. And the run's digest is pinned, so any change in "
            "behaviour shows up as a broken literal, not as a number that drifted "
            "by one percent in a slide. Two thresholds and a fingerprint. That is "
            "enough to keep this honest without turning the suite into a "
            "benchmark harness."
        ),
    ),
    dict(
        kind="bullets",
        heading="What the fix actually cost",
        bullets=[
            "Vehicle p95: 47.2 s adaptive, 48.1 s fair at seed 42",
            "Worst wait: 77.8 s to 87.8 s",
            "Walkers: 206.8 s to 37.4 s",
            "Throughput unchanged: 1444 to 1446 vehicles served",
        ],
        narration=(
            "At seed forty two, the run we use for every card, the fair policy "
            "serves two more vehicles than adaptive, moves the ninety fifth "
            "percentile from forty seven point two to forty eight point one, and "
            "the worst wait from seventy seven point eight to eighty seven point "
            "eight. One vehicle in twenty waits a second longer. Walkers wait "
            "thirty seven seconds instead of two hundred and six. If you are "
            "looking for a free lunch, this is not quite it, but it is close "
            "enough that the burden of proof has moved. The policy that ignores "
            "walkers is now the one that has to justify itself."
        ),
    ),
    dict(
        kind="clip",
        heading="Forty seconds, adaptive left, fair right",
        caption="same seed and demand · fair counts walkers as demand",
        seconds=40,
        narration=(
            "The clip is the same forty seconds recorded twice, from the same "
            "seed, adaptive on the left and fair on the right. Watch the walker "
            "phase. Adaptive gives it six seconds, fixed and short, so walkers "
            "queue while vehicles keep earning green. Fair lets the pedestrian "
            "phase grow with the queue at the kerb, so the crossing clears and "
            "the next vehicle phase starts with an emptier approach. Forty "
            "seconds is too short for the tail difference to show, which is why "
            "we measured for thirty minutes."
        ),
    ),
    dict(
        kind="table",
        heading="Four decisions",
        columns=["Decision", "Answer"],
        rows=[
            ["Who counts", "vehicles plus walkers, weighted"],
            ["Where the weight lives", "a parameter, not a constant"],
            ["How we picked it", "a five-seed sweep"],
            ["What keeps it honest", "walker, vehicle and digest tests"],
        ],
        narration=(
            "Four decisions. Walkers count in the objective, because a metric "
            "that omits them is a policy that ignores them. The exchange rate is "
            "a constructor parameter, so a junction with a different walker "
            "headway can be tuned without editing a formula. The operating point "
            "came from a sweep over five seeds, not from the most elegant "
            "derivation. And three tests hold the result: walkers cannot starve, "
            "vehicles cannot blow up, and the digest cannot move silently. Notice "
            "that the weight is a knob, not a truth, and the episode says so out "
            "loud."
        ),
    ),
    dict(
        kind="bullets",
        heading="What we are not claiming",
        bullets=[
            "The weight is not a moral value",
            "This is not a global optimum, only a better point",
            "Demand is synthetic, not measured from a street",
            "A fair queue is not the same as a short wait",
        ],
        narration=(
            "Before the closing section, four things this episode does not claim. "
            "The weight is not a moral value; it is a headway ratio that we tuned, "
            "and a city would set it by policy, not by arithmetic. This is not a "
            "global optimum, it is one better point on one junction. The demand "
            "is synthetic, generated from arrival rates we chose, so the absolute "
            "waits mean nothing outside this model, only the comparison does. And "
            "a fair share of green is not the same as a short wait, because a "
            "phase can be given time and still hand it to a queue that cannot "
            "clear. Those distinctions are the difference between a demo and an "
            "engineering claim."
        ),
    ),
    dict(
        kind="bullets",
        heading="What this model still ignores",
        bullets=[
            "One weight for all four crossings",
            "No walk button, no per-crossing demand",
            "No countdown timer or clearance interval",
            "Walkers are counted at the kerb, never mid-crossing",
            "Still one junction",
        ],
        narration=(
            "Honest limits. All four crossings share one weight, so a busy "
            "crossing and an empty one are treated alike. There is no walk "
            "button, which in a real junction is a demand signal and also a "
            "source of fraud. There is no countdown and no clearance interval, so "
            "a walker who starts late is simply not modelled. And walkers exist "
            "only as a count at the kerb, not as bodies in the road. One junction, "
            "still. Episode five changes that and finds a new class of problem: "
            "two lights that are each fair can still be unfair together."
        ),
    ),
    dict(
        kind="outro",
        heading="Next: three junctions in a row",
        sub="Episode 5",
        narration=(
            "Next time we build a corridor of three junctions and discover that "
            "local fairness does not compose. Two intersections can each run a "
            "perfect policy and still produce a wave of stopped traffic between "
            "them, because the offset between their cycles decides whether a "
            "platoon survives. That is coordination, and it is where the series "
            "stops being about one object and starts being about a system. See "
            "you there."
        ),
    ),
]
