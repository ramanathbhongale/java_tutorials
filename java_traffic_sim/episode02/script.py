"""Episode 2 script: virtual time beats sleeping threads.

Each segment is one card plus the narration spoken over it. The clip segment
plays a real-paced run, the slow version of the same code.
"""

EPISODE = 2
TITLE = "Virtual time beats sleeping threads"
SUBTITLE = "A deterministic clock you can replay"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode two. Last time we built the junction. Today we deal with "
            "the thing that quietly ruins simulations: time. Most first "
            "attempts put a thread sleep inside the loop, and that single line "
            "costs you thirty minutes per run, a different result every run, "
            "and no way to debug a failure that happened an hour ago. We fix "
            "all three with one small interface."
        ),
    ),
    dict(
        kind="bullets",
        heading="What sleeping threads cost you",
        bullets=[
            "36,000 sleeps for a 30-minute run",
            "Wall clock drift: no two runs match",
            "A failing run cannot be replayed exactly",
        ],
        narration=(
            "Here is the arithmetic that kills the naive loop. Our tick is "
            "fifty milliseconds, so thirty simulated minutes is thirty six "
            "thousand ticks. Sleep fifty milliseconds each time and the run "
            "takes thirty minutes of your life, plus scheduling overhead, "
            "which measurement puts at about fifteen percent. Worse than the "
            "wait is the drift: the operating system wakes you late, by a "
            "different amount each time, so phase boundaries land in different "
            "places and two runs of the same seed disagree. And when something "
            "goes wrong at minute twenty nine, you cannot replay minute twenty "
            "nine. You get to sit through the whole thing again and hope it "
            "happens."
        ),
    ),
    dict(
        kind="code",
        heading="Two methods and a name",
        code=(
            "public interface Clock {\n"
            "    double now();\n"
            "    void advance(double seconds);\n"
            "    String name();\n"
            "}"
        ),
        narration=(
            "The fix is an interface with two methods. The loop asks the clock "
            "what time it is, and it asks the clock to move forward. That is "
            "the entire contract. Notice what is missing: there is no set, no "
            "reset, no pointer to the outside world. A simulation can only move "
            "forward by the amount somebody asked for, and the clock is the "
            "only object that owns that number. Once time is behind an "
            "interface, the pacing decision becomes a constructor argument "
            "instead of a line buried in a loop."
        ),
    ),
    dict(
        kind="code",
        heading="The virtual clock does nothing",
        code=(
            "public final class VirtualClock implements Clock {\n"
            "    private double now;\n"
            "    public double now() { return now; }\n"
            "    public void advance(double s) { now += s; }\n"
            "    public String name() { return \"virtual\"; }\n"
            "}"
        ),
        narration=(
            "The virtual clock is almost embarrassing. It holds one double and "
            "adds to it. No sleep, no timer, no thread pool. Advance is a single "
            "addition, so a tick costs nanoseconds and a thirty minute run "
            "finishes before you can blink. And because the value only changes "
            "by exactly the amount requested, the arithmetic is identical on "
            "every machine, every JVM, every time. That is what makes the next "
            "episode possible: we can afford to run thousands of experiments, "
            "because an experiment is nearly free."
        ),
    ),
    dict(
        kind="code",
        heading="The real clock paces, never measures",
        code=(
            "public void advance(double seconds) {\n"
            "    now += seconds;\n"
            "    Thread.sleep(Math.round(seconds * 1000));\n"
            "}"
        ),
        narration=(
            "The real clock exists for one reason: so you can watch. It adds "
            "the same amount to the same field, then sleeps, so the run unfolds "
            "at human speed. Look closely at the order of those two lines, "
            "because it is the whole design. Time is advanced first, from the "
            "number the caller asked for, and the sleep is only a pace. We "
            "never read the system clock back into the simulation. If we did, "
            "every late wake up would shift a phase boundary, and the same seed "
            "would stop meaning the same run. The sleep decorates the loop; it "
            "does not feed it."
        ),
    ),
    dict(
        kind="code",
        heading="One tick is one call",
        code=(
            "public void step() {\n"
            "    clock.advance(TICK);\n"
            "    now = clock.now();\n"
            "    arrive();\n"
            "    releaseVehicles();\n"
            "    releasePedestrians();\n"
            "}"
        ),
        narration=(
            "Inside the simulator the change is three lines. Advance the clock, "
            "read the clock, and carry on with the work. The physics, the "
            "queues, the phases, none of that knows which clock it has. That is "
            "the point of putting the boundary here: the simulation asks for "
            "time, it never asks what time it is in the real world. Thirty six "
            "thousand ticks of a thirty minute run become thirty six thousand "
            "method calls, and the loop that used to be a meditation exercise "
            "now fits in a unit test."
        ),
    ),
    dict(
        kind="code",
        heading="A digest makes replay checkable",
        code=(
            "digest = mix(digest, now);\n"
            "digest = mix(digest, phaseIndex);\n"
            "digest = mix(digest, vehiclesServed);\n"
            "digest = mix(digest, totalWaiting());"
        ),
        narration=(
            "Determinism is a claim, so we need evidence. After every tick we "
            "fold four numbers into a running hash: the time, the active phase, "
            "the count of vehicles served, and the total queue length. It is a "
            "multiply and an exclusive or, cheap enough to do thirty six "
            "thousand times. The result is a sixty four bit fingerprint of the "
            "whole run. Two runs that agree on the digest agreed on every tick "
            "in between, not just on the final average. And if they disagree, "
            "you know within one run that you have leaked state, instead of "
            "discovering it in a video comment three weeks later."
        ),
    ),
    dict(
        kind="bullets",
        heading="What a digest is for",
        bullets=[
            "A regression test for behaviour, not just totals",
            "A failing run replays from a seed and a length",
            "Thousands of policy experiments in CI",
        ],
        narration=(
            "This little number earns its keep three times. First, it is a "
            "regression test that actually covers behaviour. Comparing served "
            "counts would still pass if every car moved one tick earlier. "
            "Comparing digests will not. Second, a bug report becomes two "
            "numbers: a seed and a length. Reproduce it locally, breakpoint the "
            "tick you care about, no waiting. Third, continuous integration can "
            "run a whole matrix of policies and seeds in seconds, so a change "
            "that helps one policy and hurts another shows up in the pull "
            "request instead of in production."
        ),
    ),
    dict(
        kind="table",
        heading="Same seed, four ways to run it",
        columns=["Run", "Wall time", "Digest"],
        rows=[
            ["virtual, fixed", "0.2 s", "3b8d 2723"],
            ["virtual, adaptive", "0.2 s", "e62d 03d9"],
            ["real, adaptive", "30 min", "e62d 03d9"],
            ["virtual, adaptive, seed 7", "0.2 s", "differs"],
        ],
        narration=(
            "Here is the matrix from our own engine, seed forty two, thirty "
            "minutes simulated. The virtual fixed run takes about a fifth of a "
            "second and fingerprints as three b eight d two seven two three. "
            "The adaptive run fingerprints differently, because a different "
            "policy means different decisions. Now the important row: the real "
            "clock, the one that sleeps, takes thirty minutes and lands on "
            "exactly the same adaptive digest, e six two d zero three d nine. "
            "Pacing changed. Results did not. And change the seed and the "
            "digest changes, which is what tells us the traffic is actually "
            "random rather than decorative."
        ),
    ),
    dict(
        kind="code",
        heading="The test that proves pacing is not data",
        code=(
            "Simulator paced = new Simulator(Clock.real(), 5, new FixedPolicy());\n"
            "Simulator fast = new Simulator(Clock.virtual(), 5, new FixedPolicy());\n"
            "paced.run(1);\n"
            "fast.run(1);\n"
            "assertEquals(fast.digest(), paced.digest());"
        ),
        narration=(
            "The claim becomes a test in five lines. One simulator is paced by "
            "real sleeps, one runs flat out. Same seed, same policy, one second "
            "simulated. Then we assert the digests are equal. That assertion is "
            "the difference between a design that works and a design that "
            "happens to work on your laptop. It also runs in about a second, so "
            "it stays in the suite. The whole suite is eleven tests and finishes "
            "in seconds, which means it gets run on every commit instead of "
            "being admired in a README."
        ),
    ),
    dict(
        kind="bullets",
        heading="What we measured",
        bullets=[
            "1800 simulated seconds in 0.21 s of wall time",
            "Roughly 8,700 times faster than real time",
            "Sleeping version: 30 minutes plus 15% overshoot",
            "Identical digest on both clocks",
        ],
        narration=(
            "The numbers, measured on this machine. Eighteen hundred simulated "
            "seconds finish in two tenths of a second, which is roughly eight "
            "thousand seven hundred times faster than real time. The sleeping "
            "version of the same run takes half an hour and overshoots by "
            "fifteen percent because of wake up latency. Both produce the same "
            "digest. That ratio is not a micro optimisation, it is the "
            "difference between one experiment per coffee and ten thousand "
            "experiments per commit. Every later episode depends on it."
        ),
    ),
    dict(
        kind="clip",
        heading="The same run, paced by a real clock",
        seconds=60,
        caption="real clock · 20 fps · one second per second",
        narration=(
            "This clip is the engine running with the real clock, so you are "
            "watching it at one times speed. Every lamp change and every car "
            "you see is the same code path we just measured, with one sleep "
            "between ticks. The only difference from the fast run is how long "
            "you are willing to sit there. That is the deal a virtual clock "
            "offers: real behaviour, without real waiting."
        ),
    ),
    dict(
        kind="table",
        heading="Three decisions, one episode",
        columns=["Decision", "Answer"],
        rows=[
            ["Who owns time", "the Clock, not the loop"],
            ["What pacing means", "a constructor argument"],
            ["How replay is proven", "a digest per tick"],
        ],
        narration=(
            "Three decisions carry this episode. Time belongs to an object, not "
            "to a loop, so the run cannot secretly depend on the wall clock. "
            "Pacing is chosen when the simulator is built, so tests get the "
            "fast clock and a demo gets the slow one. And replay is proven by a "
            "digest rather than promised in a comment. None of these are clever "
            "tricks. They are the ordinary shape of a system that wants to be "
            "tested, applied to time, which is the part everyone forgets."
        ),
    ),
    dict(
        kind="bullets",
        heading="What this model still ignores",
        bullets=[
            "Real wake up jitter is measured, not modelled",
            "No sensors or detectors yet",
            "One junction, no coordination",
            "Demand is still a fixed rate",
        ],
        narration=(
            "Honest limits. We measure wake up jitter but we do not model it "
            "inside the simulation, so a real controller that reacts late is "
            "still out of scope. There are no sensors yet, which is the whole "
            "of episode three. There is one junction, so we cannot talk about "
            "coordination along a corridor until episode five. And demand is "
            "still a flat rate with no morning peak. Naming these now keeps us "
            "from claiming more than the code does, which is the habit this "
            "series is really about."
        ),
    ),
    dict(
        kind="outro",
        heading="Next: sensors and the green split",
        sub="Episode 3",
        narration=(
            "Next time we give the controller eyes. Detectors that report what "
            "is actually waiting, a green time that reacts to demand, and the "
            "first honest comparison between a fixed plan and an adaptive one. "
            "The clock we built today is what makes that comparison cheap "
            "enough to trust. See you there."
        ),
    ),
]
