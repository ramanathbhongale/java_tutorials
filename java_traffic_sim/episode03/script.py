"""Episode 3 script: sensors, and a green split by demand.

Each segment is one card plus the narration spoken over it. The clip segment
plays two recorded runs side by side, fixed on the left, adaptive on the right.
"""

EPISODE = 3
TITLE = "Sensors: split the green by demand"
SUBTITLE = "One reading, one decision"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode three. A traffic light that ignores traffic is a metronome. "
            "To react, the controller needs to know what is waiting, and the "
            "moment you add that, you have a policy with an input. Today we give "
            "the policy a proper reading instead of loose numbers, split the "
            "green by demand, and measure what we gained. Then we look at what "
            "we broke."
        ),
    ),
    dict(
        kind="bullets",
        heading="A detector is a number, not a camera",
        bullets=[
            "Real junctions use inductive loops under the lane",
            "The loop counts vehicles, it does not identify them",
            "One reading per phase start is enough to react",
            "Our engine already holds the queues, so the detector is a query",
        ],
        narration=(
            "First, demystify the sensor. A real junction has inductive loops "
            "buried under each lane, a coil of wire that changes inductance when "
            "metal rolls over it. It counts vehicles and it measures occupancy, "
            "and that is all. No camera, no number plate, no model. Our engine "
            "already tracks a queue per movement, so the detector is a query, "
            "and the interesting design question is not how to sense, it is what "
            "shape of data to hand the policy."
        ),
    ),
    dict(
        kind="code",
        heading="The old signature was three loose ints",
        code=(
            "double greenFor(Phase phase,\n"
            "                int waitingHere,\n"
            "                int waitingTotal);"
        ),
        narration=(
            "After episode two the policy took a phase and two counts. It works, "
            "and it is the kind of signature that quietly stops working. Two "
            "integers in a row can be swapped and the compiler says nothing. "
            "There is no place to put a pedestrian count, which episode four "
            "will need. And a policy can grow a habit of reaching back into the "
            "simulator for one more detail, because nothing stops it. Every new "
            "sensor becomes a new parameter, and every caller changes."
        ),
    ),
    dict(
        kind="code",
        heading="One reading, with a name",
        code=(
            "public record Reading(Phase phase,\n"
            "                     int waitingHere,\n"
            "                     int waitingTotal,\n"
            "                     int walkersWaiting,\n"
            "                     double second) {\n"
            "    public int waitingElsewhere() {\n"
            "        return waitingTotal - waitingHere;\n"
            "    }\n"
            "}"
        ),
        narration=(
            "So the policy now takes one object: a reading. The phase that just "
            "went green, what is waiting on it, what is waiting anywhere, how "
            "many walkers are at the kerb, and the clock second the sample was "
            "taken. It is a record, so it is immutable and it prints itself in a "
            "debugger. The derived count, waiting elsewhere, is a method, not a "
            "field, so it can never disagree with its inputs. This is the whole "
            "sensor model of the series: a value object that the policy cannot "
            "look behind."
        ),
    ),
    dict(
        kind="bullets",
        heading="Why a total is not enough",
        bullets=[
            "Two phases can have the same total, different composition",
            "A left queue of one blocks more than a through queue of one",
            "Walkers are invisible to a vehicle count",
            "The reading records what was measured, not what was assumed",
        ],
        narration=(
            "Why keep both counts? Because an aggregate hides the thing you care "
            "about. Ten cars waiting for the through phase and ten waiting for a "
            "left turn look identical in the total, but the left phase discharges "
            "on a longer headway, so it needs more time for the same queue. And "
            "walkers never appear in a vehicle count at all. The reading keeps "
            "the measurements separate precisely so a policy can be wrong in a "
            "way we can see, rather than wrong in a way we cannot."
        ),
    ),
    dict(
        kind="code",
        heading="The reading validates itself",
        code=(
            "public Reading {\n"
            "    if (waitingHere < 0\n"
            "            || waitingTotal < waitingHere\n"
            "            || walkersWaiting < 0) {\n"
            "        throw new IllegalArgumentException(\n"
            "                \"inconsistent reading: \" + this);\n"
            "    }\n"
            "}"
        ),
        narration=(
            "A compact constructor runs before the record is built, so an "
            "impossible reading cannot exist. More waiting on this phase than "
            "waiting anywhere is nonsense, and it now fails at the detector "
            "instead of producing a negative green time later. The test for "
            "this is two lines: assert that the bad reading throws, and assert "
            "that the good one reports seven vehicles elsewhere. We validate at "
            "the boundary, once, where the data enters, not in every policy that "
            "consumes it."
        ),
    ),
    dict(
        kind="code",
        heading="Who builds the reading",
        code=(
            "private void enterPhase(Phase phase) {\n"
            "    signal.activate(phase, now);\n"
            "    gap = false;\n"
            "    Reading reading = new Reading(phase,\n"
            "            waitingIn(phase), totalWaiting(),\n"
            "            pedestriansWaiting(), now);\n"
            "    phaseEndsAt = now + policy.greenFor(reading);\n"
            "}"
        ),
        narration=(
            "Here is the seam. The simulator builds the reading at the instant "
            "it turns a light green, and hands it over. Everything the sensor "
            "knows is captured in one place, at one moment, and the policy never "
            "sees the junction itself. Notice the ordering, too. The phase is "
            "activated before the sample, so the reading describes the world the "
            "green is about to act on, not the world after the first car leaves. "
            "A refactor this small is easy to get subtly wrong, which is why the "
            "next test exists."
        ),
    ),
    dict(
        kind="code",
        heading="The split, in four lines",
        code=(
            "int total = Math.max(reading.waitingTotal(), 1);\n"
            "double share = totalGreen\n"
            "        * reading.waitingHere() / total;\n"
            "return Math.max(minGreen,\n"
            "        Math.min(maxGreen, share));"
        ),
        narration=(
            "The adaptive policy divides a twenty six second pool of green by "
            "demand. A phase holding a third of the queue gets a third of the "
            "pool. The maximum guards division by zero on an empty junction, and "
            "then two clamps do the real work. A floor of four seconds means a "
            "phase that looks quiet still moves somebody, so it never starves. A "
            "ceiling of eighteen seconds means no phase can hog the junction "
            "even when it holds every car in the model. Those two numbers are "
            "the policy, and they are a judgement, not a derivation."
        ),
    ),
    dict(
        kind="table",
        heading="Same demand, two policies, thirty minutes",
        columns=["Policy", "Served", "Avg wait", "p95", "Worst"],
        rows=[
            ["fixed", "1446", "21.5 s", "50.1 s", "93.2 s"],
            ["adaptive", "1444", "21.7 s", "47.2 s", "77.8 s"],
        ],
        narration=(
            "Thirty simulated minutes, seed forty two, same demand. Fixed serves "
            "fourteen forty six vehicles with an average wait of twenty one and a "
            "half seconds, a ninety fifth percentile of fifty point one and a "
            "worst case of ninety three point two. Adaptive serves fourteen forty "
            "four, which is within noise, and cuts the ninety fifth percentile to "
            "forty seven point two and the worst case to seventy seven point "
            "eight. Six percent off the tail and seventeen percent off the worst "
            "wait, for the same throughput. That is the gain the sensors bought."
        ),
    ),
    dict(
        kind="bullets",
        heading="The number the policy never saw",
        bullets=[
            "Walkers served fell from 175 to 143",
            "Pedestrian average wait rose from 49.8 s to 206.8 s",
            "The split divides green by vehicle demand only",
            "A policy optimises exactly what you give it",
        ],
        narration=(
            "Now the part that matters. Walkers served fell from a hundred and "
            "seventy five to a hundred and forty three, and their average wait "
            "went from forty nine point eight seconds to two hundred and six "
            "point eight. The policy is not malicious. It was handed a vehicle "
            "count, it optimised the vehicle count, and it is very good at that. "
            "Walkers are in the reading we just built and they are not in the "
            "formula, so four times the wait is not a bug in the code, it is the "
            "code doing precisely what we asked. Episode four is about fixing it "
            "without giving up the tail."
        ),
    ),
    dict(
        kind="bullets",
        heading="Averages hide the cars that matter",
        bullets=[
            "The average driver waits 21.7 s under adaptive",
            "One driver in twenty waits longer than 47.2 s",
            "The worst waited 77.8 s on a 30-minute run",
            "p95 is the number a city gets complaints about",
        ],
        narration=(
            "One aside on why we quote percentiles. The average wait under the "
            "adaptive policy is twenty one point seven seconds, which sounds "
            "fine, and it is, for the majority. The ninety fifth percentile says "
            "one driver in twenty waits more than forty seven point two seconds, "
            "and the worst case says somebody sat at that light for seventy seven "
            "point eight seconds. Averages are comfortable and useless for "
            "complaints. When a council gets a letter, it is not from the average "
            "driver. That is why every comparison in this series quotes the tail, "
            "and why a six percent cut on the tail is worth more than it looks."
        ),
    ),
    dict(
        kind="code",
        heading="A refactor you can prove",
        code=(
            "Simulator adaptive =\n"
            "        new Simulator(42, new AdaptivePolicy());\n"
            "adaptive.run(1800);\n"
            "assertEquals(0xe62d03d91ea22c7cL,\n"
            "        adaptive.digest(),\n"
            "        \"did the policy decisions move?\");"
        ),
        narration=(
            "Changing a policy interface is exactly the kind of refactor that "
            "silently changes behaviour, so we do not trust it, we prove it. The "
            "digest from episode two is pinned as a literal in the test, and the "
            "whole thirty minute adaptive run has to land on the same sixteen "
            "hexadecimal digits. Same for fixed. That is five lines of test that "
            "would catch a single decision made one tick late, and it is why the "
            "reading refactor was safe to do in an afternoon. When the numbers "
            "later move on purpose, we update the literal and say so in the "
            "commit message."
        ),
    ),
    dict(
        kind="clip",
        heading="Forty seconds of the same junction",
        caption="left: fixed · right: adaptive · same seed, same demand",
        seconds=40,
        narration=(
            "Here is the same forty seconds of demand recorded twice, fixed on "
            "the left, adaptive on the right, same seed. Watch the length of "
            "each green. The fixed controller holds the through phase for ten "
            "seconds whether one car is waiting or nine. The adaptive controller "
            "reads the queue, and a long queue earns a longer green. Both are "
            "safe, both clear the junction, and only one of them looked at the "
            "traffic before deciding."
        ),
    ),
    dict(
        kind="table",
        heading="Three decisions",
        columns=["Decision", "Answer"],
        rows=[
            ["What the policy sees", "one immutable reading"],
            ["Where validation lives", "the reading's constructor"],
            ["How behaviour is pinned", "a digest, as a test"],
            ["What is still missing", "walkers in the formula"],
        ],
        narration=(
            "Three decisions carry the episode. The policy sees one immutable "
            "reading, so it cannot wander into the simulator for a fifth number. "
            "Validation lives in the reading's constructor, so bad data stops at "
            "the boundary. And behaviour is pinned by a digest test rather than "
            "by trust. The fourth row is the one we did not fix: the walker count "
            "is in the reading and not in the sum, and the measurement says so "
            "loudly."
        ),
    ),
    dict(
        kind="bullets",
        heading="What this model still ignores",
        bullets=[
            "One reading per phase start, no extension during green",
            "No per-lane occupancy, only queue length",
            "Demand is still a flat rate, no morning peak",
            "Two seconds of all red costs throughput",
            "One junction, so no coordination",
        ],
        narration=(
            "Honest limits. A real actuated controller keeps sampling during the "
            "green and extends while cars keep crossing the loop; we take one "
            "reading and commit. We count queued vehicles, not occupancy, so a "
            "lane full of stopped cars reads the same as a lane with room. Demand "
            "is a flat rate, so there is no morning peak to recover from. The two "
            "second all red gap is pure lost capacity. And one junction means we "
            "cannot talk about a corridor until episode five. Naming the limits "
            "keeps the claims honest."
        ),
    ),
    dict(
        kind="outro",
        heading="Next: pedestrians have no lobby",
        sub="Episode 4",
        narration=(
            "Next time, the four hundred percent problem. Walkers were in the "
            "reading and never in the formula, so we add a floor and a share for "
            "them, and we check whether the vehicle tail survives it. That "
            "episode is the argument of the whole series: a policy optimises what "
            "it measures, so deciding what to measure is the engineering. See you "
            "there."
        ),
    ),
]
