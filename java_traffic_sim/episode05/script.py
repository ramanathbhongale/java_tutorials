"""Episode 5 script: three junctions, one offset.

The chart is the offset sweep from tools/corridor.py; the clip is the same car
at offset 0 and offset 20. Figures are five-seed averages, 1800 s each.
"""

EPISODE = 5
TITLE = "Fair, and still stopped"
SUBTITLE = "Why local fairness does not compose"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode five. Four episodes, one junction, and the policy at the "
            "end of it is defensible: vehicles and walkers share the green, and "
            "the walker queue stays near thirty six seconds. Today we build a "
            "second junction and a third, and bring the same local policy with "
            "us. Every junction stays fair. The corridor does not, because "
            "fairness was never the only property that mattered. The other one "
            "is coordination, and it is worth about seventeen seconds per "
            "vehicle."
        ),
    ),
    dict(
        kind="bullets",
        heading="What we built last time",
        bullets=[
            "One immutable Reading per tick",
            "One policy: split green by weighted demand",
            "Walkers counted at 1.0 vehicle slot",
            "16 tests, digest pinned, one junction",
        ],
        narration=(
            "The engine from episode four is small enough to hold in your head. "
            "A noble reading goes into a policy, a number of seconds comes out, "
            "and the junction obeys. Walkers count as one vehicle slot, so they "
            "cannot starve. Sixteen tests hold it. The part that matters today "
            "is what the object does not contain: the word next. There is no "
            "notion of a car arriving from somewhere else, because there is "
            "nowhere else."
        ),
    ),
    dict(
        kind="bullets",
        heading="Why one junction cannot show the bug",
        bullets=[
            "Every vehicle appears at the stop line",
            "Every vehicle leaves and is forgotten",
            "No downstream, so no wave to break",
            "A local optimum is only local to something",
        ],
        narration=(
            "A single junction is a closed world. Cars appear out of a Poisson "
            "process, they get served, they vanish. Because nothing downstream "
            "exists, the policy can be optimal in the strongest sense and still "
            "be hopeless, the same way a chess engine can win every exchange and "
            "lose the game. Put three of these in a row and one new quantity "
            "appears that no single junction can see: the time between the "
            "moment a platoon is released here and the moment the same platoon "
            "reaches the next stop line."
        ),
    ),
    dict(
        kind="code",
        heading="A corridor is three clocks",
        code=(
            "for (int k = 0; k < 3; k++) {\n"
            "    offsets[k] = k * offset;\n"
            "    junctions.add(new Simulator(\n"
            "            Clock.virtual(-offsets[k]), seed + k,\n"
            "            policy, suppressed, demand));\n"
            "}"
        ),
        narration=(
            "The corridor is built out of the junction we already have, and the "
            "only new idea is that each one gets its own clock with a different "
            "start. Junction two begins its cycle twenty seconds after junction "
            "one, junction three another twenty after that. Because the "
            "simulator now asks its clock for the time instead of assuming zero, "
            "this compiles, and the whole cycle structure shifts without "
            "touching a single phase. That is what the clock interface was for "
            "in episode two, and this is the first time it earns its keep."
        ),
    ),
    dict(
        kind="bullets",
        heading="The number that only exists in a corridor",
        bullets=[
            "A through car travels 400 m in 20 s",
            "It arrives with its waiting time intact",
            "Survival: never waited more than 2 s after junction one",
            "The 2 s floor is rolling behind the car in front",
        ],
        narration=(
            "Through traffic moves from stop line to stop line after a fixed "
            "twenty seconds, which is four hundred metres at twenty metres per "
            "second, and it carries its waiting time with it. Now we can define "
            "the interesting metric: survival. Take every car that passes all "
            "three junctions, and count the ones that never waited more than two "
            "seconds at any stop line after the first. The two second floor "
            "matters. A car that rolls up behind another car for a fraction of a "
            "second has not been stopped by a signal, it has been stopped by "
            "traffic, and the distinction is what makes the number readable at "
            "all."
        ),
    ),
    dict(
        kind="chart",
        heading="Twenty seconds is worth everything",
        chart="sweep.png",
        narration=(
            "So sweep the offset from zero to forty five seconds, five seeds per "
            "point. The left card is survival. Fixed timing is flat at zero all "
            "the way to ten seconds, then jumps: fifteen seconds gives a hundred "
            "percent, twenty gives a hundred percent, and by twenty five it has "
            "collapsed back to two percent. That is not a gradual curve, it is a "
            "cliff with a plateau on top of it. The right panel explains why: "
            "arterial average wait falls from twenty five and a half seconds at "
            "zero, to thirty two seconds at ten, to eight and a half seconds at "
            "twenty. A third of the wait, from one constructor argument."
        ),
    ),
    dict(
        kind="table",
        heading="Five seeds, ten offsets",
        columns=["Offset", "Fixed surv.", "Fixed avg", "Adaptive surv.", "Adaptive avg"],
        rows=[
            ["0 s", "0.0 %", "25.5 s", "8.4 %", "26.8 s"],
            ["10 s", "0.0 %", "32.1 s", "10.8 %", "27.1 s"],
            ["15 s", "100 %", "20.0 s", "15.3 %", "25.0 s"],
            ["20 s", "100 %", "8.4 s", "13.7 %", "24.4 s"],
            ["25 s", "2.0 %", "11.3 s", "7.6 %", "24.5 s"],
            ["45 s", "0.0 %", "24.6 s", "2.0 %", "26.4 s"],
        ],
        narration=(
            "The table is the same sweep, six rows of it. Read the two policies "
            "against each other. Adaptive control, which beat fixed timing on "
            "the single junction, never gets above fifteen percent survival "
            "anywhere on this axis, and it does not care much where the offset "
            "is, because its own cycle length keeps changing. Fixed timing, "
            "which lost on the single junction, gets a perfect wave. The same "
            "code, the same demand, the same seed. One policy is better when the "
            "question is who gets the green, the other is better when the "
            "question is whether the green is in the right place at the right "
            "time."
        ),
    ),
    dict(
        kind="bullets",
        heading="Why adaptive cannot hold a wave",
        bullets=[
            "A wave needs a stable cycle length",
            "Adaptive changes its split every tick",
            "The offset drifts against the platoon",
            "Fairness is a within-cycle property",
        ],
        narration=(
            "The mechanism is simple and it is not a bug in the policy. A green "
            "wave exists because the travel time between stop lines is fixed and "
            "the cycle is fixed, so a platoon that leaves on green arrives on "
            "green. Adaptive control earns its wins by changing the split in "
            "response to demand, which changes the effective cycle, which moves "
            "every future green window. The offset was tuned against a cycle "
            "that no longer exists by the time the cars arrive. Local "
            "optimisation is not illegal here, it is just answering a different "
            "question from the one the corridor is asking, and no amount of "
            "local correctness fixes that."
        ),
    ),
    dict(
        kind="clip",
        heading="One car, two offsets",
        caption="green for the through movement · 46 s cycle, 10 s green",
        seconds=40,
        narration=(
            "The clip makes it concrete. Same car, same cycle, two different "
            "offsets, and the top panel is the one we would ship if we only ever "
            "looked at one junction: it leaves on green, arrives on red, waits, "
            "leaves on green, arrives on red. Two stops for one car. The bottom "
            "panel shifts the downstream cycles by twenty seconds and the car "
            "meets green, green, green. Nothing about the car changed. Nothing "
            "about the demand changed. One number in a constructor did, and it "
            "is worth more than any policy improvement we have made in this "
            "series."
        ),
    ),
    dict(
        kind="code",
        heading="Pin the wave, not the numbers",
        code=(
            "Corridor flat = new Corridor(42, new FixedPolicy(), 0);\n"
            "Corridor wave = new Corridor(42, new FixedPolicy(), 20);\n"
            "flat.run(900);\n"
            "wave.run(900);\n"
            "assertEquals(0, flat.cleanPasses());\n"
            "assertEquals(1.0, wave.survival(), 1e-9);\n"
            "assertTrue(wave.averageStops() < flat.averageStops() - 1.5);"
        ),
        narration=(
            "The test pins the shape, not the arithmetic. Offset zero must "
            "produce zero clean passes, offset equal to travel time must carry "
            "the whole platoon, and the wave must save more than one and a half "
            "stops per vehicle. A second test sweeps every offset for the "
            "adaptive policy and asserts its best survival stays under ninety "
            "percent, which is the honest way to say adaptive cannot hold a "
            "wave, and the honest reason is that we are testing a structural "
            "claim rather than one lucky seed. Eighteen tests now, and the "
            "corridor ones run in about three seconds."
        ),
    ),
    dict(
        kind="bullets",
        heading="What the wave costs",
        bullets=[
            "p95 barely moves: 40.8 s fixed, 44.1 s adaptive",
            "The tail is set by cross traffic, not the arterial",
            "Average falls 3x; the 95th percentile refuses",
            "A mean is a story about most cars",
        ],
        narration=(
            "Now the honest part, because the average is doing a lot of work in "
            "that table. Arterial average wait drops from twenty five and a half "
            "seconds to eight and a half, but the ninety fifth percentile barely "
            "moves, forty and a half seconds either way. Through traffic is "
            "twenty percent of the vehicles in this model; the rest are turning "
            "or arriving from the side street, and their tail is set by the "
            "cross street, which the offset does nothing for. So the wave helps "
            "the majority a great deal and the unlucky minority not at all. If "
            "you only reported the mean, you would have shipped this without "
            "ever seeing the cars it does not help."
        ),
    ),
    dict(
        kind="bullets",
        heading="What we are not claiming",
        bullets=[
            "The corridor is three junctions, not a network",
            "Travel time is constant, no queues between lights",
            "Demand is 0.45 of the single-junction rate",
            "The demand model has no turning fractions",
        ],
        narration=(
            "Four limits, stated before anyone finds them. Two hundred metres "
            "between stop lines is a simplification; in reality a queue from "
            "junction two would spill back into junction one and the two "
            "controllers would need to know about each other. Travel time is "
            "constant, so there is no platoon dispersion and no slow car to "
            "split the wave. Demand is scaled to zero point four five, low "
            "enough that junction one is not saturated, because a saturated "
            "corridor is a different problem with a different answer. And "
            "turning fractions are still the same for every approach, which real "
            "junctions never are. This demonstrates a mechanism, it does not "
            "model a road."
        ),
    ),
    dict(
        kind="bullets",
        heading="What this model still ignores",
        bullets=[
            "No spillback between junctions",
            "No platoon dispersion, no trucks",
            "One global offset for both directions",
            "No detection of upstream releases",
        ],
        narration=(
            "The list of ignored physics. There is no spillback, so a full "
            "approach never blocks the junction behind it, and that is the "
            "failure mode that turns a green wave into a gridlock in a real "
            "city. There is no dispersion, so a platoon stays sharp over four "
            "hundred metres, which is generous. Both directions share one "
            "offset, and in a real corridor you cannot usually satisfy both at "
            "once. And nothing detects that a platoon has been released "
            "upstream, so the controller cannot react to it even in principle. "
            "Every one of those is a week of work and a new class of bug."
        ),
    ),
    dict(
        kind="outro",
        heading="Next: the policy that learns",
        sub="Episode 6",
        narration=(
            "Next time we close the loop. Fixed timing wins on the corridor, "
            "adaptive wins on the single junction, and neither of them learns "
            "anything from yesterday. Episode six replaces the policy with a "
            "table of state-action values, trains it on demand it will never see "
            "again, and asks the only question that matters about a learning "
            "system in a safety-critical place: what happens on the day it is "
            "confidently wrong. See you there."
        ),
    ),
]
