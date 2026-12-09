"""Episode 1 script: model the junction.

Each segment is one card plus the narration spoken over it. The clip segment
plays the recorded simulation instead of a card.
"""

EPISODE = 1
TITLE = "A traffic light is a state machine"
SUBTITLE = "Model the junction in Java"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode one. A traffic light is not a picture. It is a state "
            "machine with a safety rule, a clock, and a number you can "
            "measure. Today we model one in Java, and every claim we make "
            "runs as a test."
        ),
    ),
    dict(
        kind="bullets",
        heading="The hard part is not the drawing",
        bullets=[
            "Two movements must never be green together",
            "No movement may wait forever",
            "The average wait must be measurable",
        ],
        narration=(
            "Most traffic light examples on the internet are drawing loops. "
            "They animate three circles and stop there. That teaches you "
            "nothing about the hard part. The hard part is three promises. "
            "Two conflicting movements must never be green at the same time. "
            "No movement may wait forever. And the average wait must be "
            "something you can measure. Say those three promises out loud, "
            "and the drawing turns into a data structure, the animation turns "
            "into a clock, and the design turns into something a test can "
            "prove. Everything in this episode serves those three promises."
        ),
    ),
    dict(
        kind="code",
        heading="Twelve movements, not four",
        code=(
            "public enum Movement {\n"
            "    N_THROUGH(Axis.NS, Turn.THROUGH, 'N'),\n"
            "    N_LEFT   (Axis.NS, Turn.LEFT,    'N'),\n"
            "    N_RIGHT  (Axis.NS, Turn.RIGHT,   'N'),\n"
            "    // ... nine more, one trio per approach\n"
            "}"
        ),
        narration=(
            "Start with what actually moves. A four way junction has four "
            "approaches, and each approach can go straight through, turn left "
            "or turn right. That is twelve movements, not four. We use right "
            "hand traffic, so a left turn crosses the traffic coming the other "
            "way, and a right turn merges into the perpendicular road. Each "
            "movement knows its axis and its turn. That is all the data the "
            "safety rule needs."
        ),
    ),
    dict(
        kind="code",
        heading="Where the traffic comes from",
        code=(
            "private double exponential(double rate) {\n"
            "    return -Math.log(1 - random.nextDouble()) / rate;\n"
            "}\n"
            "// 0.10 cars/s through, 0.035 left, 0.05 pedestrians\n"
            "// discharge: 1.8 s headway, 2.4 s for a left turn"
        ),
        narration=(
            "A junction with no traffic is a diagram with extra steps, so we "
            "need demand. Vehicles arrive as a Poisson process: the gap "
            "between arrivals is drawn from an exponential distribution, "
            "seeded by a single number. Through movements get six cars a "
            "minute per approach, left turns two, right turns four, "
            "pedestrians six. Discharge is the other half of the model. A car "
            "needs one point eight seconds of headway to clear the line, a "
            "left turn two point four, a right turn one point six. Demand on "
            "one side, service on the other. Everything we measure later is "
            "just the distance between those two numbers."
        ),
    ),
    dict(
        kind="table",
        heading="The conflict table",
        columns=["Pair", "Verdict"],
        rows=[
            ["Through vs through, same axis", "allowed"],
            ["Through vs through, perpendicular", "conflict"],
            ["Left vs left, same axis", "allowed"],
            ["Left vs opposing through", "conflict"],
            ["Right vs same-axis traffic", "allowed"],
            ["Right vs perpendicular road", "conflict"],
        ],
        narration=(
            "Now the rule itself, in three lines of code. Movements on "
            "different axes always conflict, because a green on one road "
            "stops the other. On the same axis, two left turns pass each "
            "other, so they are allowed together. A left turn conflicts with "
            "the opposing through and right traffic, which it crosses. And a "
            "right turn is treated as conflicting with the perpendicular "
            "road, because it merges into it. That last one is deliberately "
            "conservative. A real junction could let a right turn slip "
            "through on red, but a rule that depends on the gap is not a rule "
            "you can test."
        ),
    ),
    dict(
        kind="code",
        heading="One unsafe phase is impossible",
        code=(
            "public record Phase(String id, Set<Movement> movements) {\n"
            "    public Phase {\n"
            "        if (!safe(movements))\n"
            "            throw new IllegalArgumentException(\n"
            "                \"unsafe phase: \" + id);\n"
            "    }\n"
            "}"
        ),
        narration=(
            "A phase is a set of movements that are green together. We make "
            "the set validate itself in the constructor. If any two "
            "movements in the set conflict, construction throws. That single "
            "check does a lot of work. An unsafe phase cannot exist in "
            "memory, so it cannot be activated by accident, and no later code "
            "needs to re-check it. One enforcement point, and the invariant "
            "holds everywhere."
        ),
    ),
    dict(
        kind="bullets",
        heading="Five phases and an all red gap",
        bullets=[
            "North-south straight and right",
            "North-south left",
            "East-west straight and right",
            "East-west left",
            "Walkers on all four crossings",
        ],
        narration=(
            "The cycle has five phases, in this order: north south straight "
            "and right, north south left, east west straight and right, east "
            "west left, then pedestrians. Between any two phases we insert "
            "two seconds where every vehicle light is red. That gap is the "
            "clearance interval. A car that entered on amber needs time to "
            "leave the junction before the next phase turns green. Skip the "
            "gap, and the conflict rule is true on paper and false in the "
            "street. The pedestrian phase is the one phase with no vehicle "
            "movements at all, so walkers cross all four zebra crossings "
            "while every car waits."
        ),
    ),
    dict(
        kind="code",
        heading="The policy decides the green",
        code=(
            "private void enterPhase(Phase phase) {\n"
            "    signal.activate(phase, now);\n"
            "    gap = false;\n"
            "    phaseEndsAt = now +\n"
            "        policy.greenFor(phase, waitingIn(phase));\n"
            "}"
        ),
        narration=(
            "Green time is a policy, not a constant. When a phase starts, we "
            "ask the policy one question: given what is waiting, how long "
            "should this green last? The fixed policy answers ten seconds for "
            "a straight phase, five for a left turn, six for pedestrians. "
            "The adaptive policy splits a pool of green time by each phase's "
            "share of the waiting traffic, bounded by a minimum and a "
            "maximum so no phase is skipped and none hogs the junction. "
            "Because the decision sits behind an interface, we can swap the "
            "policy without touching the signal, and compare two policies on "
            "the same traffic with the same random seed."
        ),
    ),
    dict(
        kind="code",
        heading="One tick is one method call",
        code=(
            "public void step() {\n"
            "    now += TICK;          // 0.5 s\n"
            "    arrive();\n"
            "    releaseVehicles();\n"
            "    if (now >= phaseEndsAt) nextPhaseOrGap();\n"
            "}"
        ),
        narration=(
            "Here is the part I want you to notice. The simulation has no "
            "threads and no sleep. Time is a double, and one tick is one "
            "method call that advances the clock by half a second. Arrivals, "
            "discharge and phase changes all happen inside that call. A ten "
            "minute run finishes while you blink. And because the clock is a "
            "number instead of a wall, the same seed produces the same "
            "traffic, the same waits and the same frames, every single time. "
            "That is what makes the next episodes possible. Change one "
            "policy, rerun, and every difference came from the change."
        ),
    ),
    dict(
        kind="bullets",
        heading="What the tests prove",
        bullets=[
            "Every phase in the cycle is safe",
            "An unsafe set cannot be constructed",
            "The live phase stays safe over 1200 ticks",
            "Same seed, same result",
            "No movement starves in ten minutes",
        ],
        narration=(
            "So what do we actually assert? That every phase in the cycle is "
            "internally safe. That an unsafe set cannot even be constructed. "
            "That the active phase stays safe over twelve hundred ticks, "
            "which catches a switching bug, not just a bad constant. That "
            "twelve movements exist, one trio per approach. That the same "
            "seed replays the same run. And that in ten simulated minutes no "
            "movement waits forever. Nine tests in total, and they run in "
            "under a second. That speed matters more than the count. Fast "
            "tests get run."
        ),
    ),
    dict(
        kind="code",
        heading="The invariant, as a test",
        code=(
            "@Test\n"
            "void activePhaseStaysSafe() {\n"
            "    Simulator sim = new Simulator(9, new AdaptivePolicy());\n"
            "    for (int i = 0; i < 1200; i++) {\n"
            "        sim.step();\n"
            "        assertTrue(Phase.safe(sim.phase().movements()));\n"
            "    }\n"
            "}"
        ),
        narration=(
            "Look at how the safety promise becomes a test. We build a "
            "simulator with a seed, step it twelve hundred times, and after "
            "every single tick assert that the phase in force is a safe set. "
            "That is stronger than checking the five constants once. A "
            "constant can be right while the switching code is wrong. "
            "Checking the live phase after each tick catches the moment the "
            "state machine hands over, which is exactly where real junctions "
            "fail. If you write one test for this project, write this one."
        ),
    ),
    dict(
        kind="clip",
        heading="Run it",
        caption="60 s, adaptive policy, real time",
        clip="../out/traffic_adaptive.mp4",
        seconds=62.0,
        narration=(
            "Let me show you the run. The junction is drawn from above: three "
            "lanes on every approach, and a painted arrow in each lane so you "
            "can see whether it turns left, goes straight or turns right. The "
            "lamp at the head of each lane turns green when that movement has "
            "the right of way, and the cars queue behind the zebra crossing, "
            "not on it. Watch the order. Straight, then left, then the other "
            "road, then walkers on all four crossings. Watch the all red gap "
            "between phases: every lamp goes red for two seconds. The line at "
            "the bottom tracks the average wait. That number is the ground "
            "truth for every claim we make in this series."
        ),
    ),
    dict(
        kind="table",
        heading="Six small classes",
        columns=["Class", "Role"],
        rows=[
            ["Movement", "geometry and the conflict rule"],
            ["Phase", "a safe set, validated at construction"],
            ["Signal", "holds the active phase"],
            ["Policy", "how long a green lasts"],
            ["Simulator", "the clock, arrivals, discharge"],
            ["Metrics", "every wait, average, p95, max"],
        ],
        narration=(
            "The model is six small classes. Movement knows the geometry. "
            "Phase validates the safety rule. Signal holds the active phase. "
            "Policy decides the green time. Simulator advances the clock. "
            "Metrics records every wait, so we can talk about percentiles "
            "instead of feelings. Six classes, no dependencies, and eight "
            "tests. That is episode one."
        ),
    ),
    dict(
        kind="bullets",
        heading="What this model ignores",
        bullets=[
            "Amber is folded into the two second all red gap",
            "Pedestrians share one phase, no per crossing signal",
            "Flat demand, no morning or evening peak",
            "Cars do not slow down for each other in the box",
        ],
        narration=(
            "One honest slide before we close, because every simulation is a "
            "set of choices. Amber is folded into the all red clearance "
            "interval; we do not model it as its own state. Pedestrians share "
            "one phase, so there is no separate walk signal per crossing. "
            "Demand is flat, with no morning peak, and cars keep a constant "
            "speed inside the junction, so they never slow down for each "
            "other. Each of those is a real limitation and each is a future "
            "episode. Naming them now is what keeps the model honest: we know "
            "exactly which questions it can answer."
        ),
    ),
    dict(
        kind="outro",
        heading="Next: the clock",
        narration=(
            "Next episode, the clock. Why a virtual clock beats sleeping "
            "threads, and how the event loop gives you a simulation you can "
            "replay frame by frame. If this style of learning works for you, "
            "subscribe, and I will see you in episode two."
        ),
    ),
]
