"""Episode 6 script: the policy that learns, and the demand it did not meet.

Figures from `java ... Main learn --shift 3.0`: trained on seeds 17/23/29 for
900 s at demand 0.55, evaluated on seed 42 for 1800 s at 0.55 and at 1.65.
"""

EPISODE = 6
TITLE = "Confidently wrong"
SUBTITLE = "What a learned table does off the map"
BRAND = "Learning Java with Ram"

SEGMENTS = [
    dict(
        kind="title",
        heading=TITLE,
        sub=SUBTITLE,
        narration=(
            "Episode six, and the last of the series. Five episodes gave us a "
            "junction, a clock, a detector reading, a fair split and a corridor. "
            "Every one of those policies was written by a person. Today the "
            "person writes a table and a trainer, and the junction decides its "
            "own green times from experience. Then we run it on demand it has "
            "never seen, which is the only test that ever matters, and watch it "
            "be confidently wrong."
        ),
    ),
    dict(
        kind="bullets",
        heading="What five episodes taught us",
        bullets=[
            "Fixed timing is fair but blind",
            "Adaptive timing wins one junction, starves walkers",
            "Fair timing fixes walkers, costs a second of tail",
            "Fixed timing wins the corridor, by offset alone",
        ],
        narration=(
            "A short recap, because the ending depends on it. Fixed timing is "
            "blind but stable. Adaptive timing reads the queue and wins the "
            "single junction, at the cost of starving walkers. The fair policy "
            "puts walkers into the objective and keeps the tail within a second "
            "of adaptive. And in a corridor, fixed timing with the right offset "
            "beats everything, because coordination is worth more than any "
            "within-cycle cleverness. None of those policies learns anything. "
            "All of them were written by us."
        ),
    ),
    dict(
        kind="bullets",
        heading="What a learned policy looks like here",
        bullets=[
            "State: phase plus a bucket of the queue",
            "Action: green seconds from {5, 6, 8, 10, 14}",
            "Table: 5 phases x 6 buckets = 30 cells",
            "Missing cell: fall back to 10 s and count it",
        ],
        narration=(
            "The learned policy is deliberately boring, and that is the point. "
            "The state is the phase plus which of six queue buckets it is "
            "serving, so a quiet through phase and a jammed one can get "
            "different greens. The action is a green time from a short list of "
            "five. The table has thirty cells. When a cell is missing, the "
            "policy does not guess, it returns a fixed ten seconds and increments "
            "a counter, which turns an unknown state into a number a dashboard "
            "can show."
        ),
    ),
    dict(
        kind="code",
        heading="The policy is a lookup and a counter",
        code=(
            "double greenFor(Reading reading) {\n"
            "    Key key = new Key(reading.phase(), bucket(reading.waitingHere()));\n"
            "    Double learned = table.get(key);\n"
            "    if (learned == null) {\n"
            "        misses++;\n"
            "        return fallback;\n"
            "    }\n"
            "    hits++;\n"
            "    return learned;\n"
            "}"
        ),
        narration=(
            "That is the whole runtime. No matrix multiply, no model file, no "
            "inference server: a hash lookup and two counters. The counters are "
            "the part people skip, and they are the part that keeps this "
            "shippable. Coverage, meaning the share of decisions served from the "
            "table, is an operational metric exactly like error rate, and it has "
            "to be reported per junction per hour, because the day coverage "
            "drops is the day the fallback policy is quietly running the street."
        ),
    ),
    dict(
        kind="bullets",
        heading="How the table got filled",
        bullets=[
            "Start from the fixed schedule",
            "Try each candidate green, one cell at a time",
            "Score: vehicle wait + weight x walker wait",
            "Reject any table that serves 2% fewer vehicles",
        ],
        narration=(
            "Training is policy iteration wearing a cheaper coat. Start from the "
            "fixed schedule, then for every cell try each of the five candidate "
            "greens, score the whole junction on three training seeds, and keep "
            "the best. Repeat until nothing improves, which takes about four "
            "seconds of wall time. There is a throughput floor: a table that "
            "serves less than ninety eight percent of what fixed serves is "
            "rejected outright, because average wait is easy to improve by "
            "serving fewer people, and that is not improvement."
        ),
    ),
    dict(
        kind="bullets",
        heading="Only the cells we actually visited",
        bullets=[
            "A cell nobody visited is not a value",
            "30 candidate cells, 15 survive the probe",
            "Unvisited cells are dropped, not guessed",
            "This is what makes the fallback reachable",
        ],
        narration=(
            "One design decision is worth more than the optimiser. After "
            "training, the table is pruned to the cells the junction actually "
            "reached during the probe runs. Fifteen of thirty survive. The "
            "temptation is to fill the rest with a default and call the table "
            "complete, but a cell nobody has visited has no evidence behind it, "
            "and writing a number there is a lie the next reader cannot detect. "
            "Leaving them empty is what makes the miss counter meaningful."
        ),
    ),
    dict(
        kind="code",
        heading="The table, trained on vehicles",
        code=(
            "phase         0   1-2   3-5   6-11  12-23\n"
            "NS straight   8    -     -     8     10\n"
            "NS left       5    5     5     5     -\n"
            "EW straight   -    5     -     10    10\n"
            "EW left       5    5     5     5     -\n"
            "walkers       5    -     -     -     -"
        ),
        narration=(
            "Here is the table, trained mostly on vehicles. Read the rows. "
            "Through phases get eight to ten seconds; left turns get five, "
            "because two movements discharge faster than four. The walker phase "
            "gets five seconds when nobody is waiting, which is a little "
            "uncomfortable and is exactly the kind of thing the reward weight "
            "decided for us. There is no formula left anywhere. Every number is "
            "a lookup result, and every dash is a state this demand never "
            "produced, which is why the fallback exists at all."
        ),
    ),
    dict(
        kind="chart",
        heading="Better on vehicles, and brittle",
        chart="learned.png",
        narration=(
            "The chart is five policies, two demands, two panels. On the demand "
            "it trained for, the vehicle-weighted table wins the left panel "
            "outright: twenty point one seconds average, against twenty two "
            "point four for fixed and twenty one point five for fair, with "
            "walkers at thirty four point eight, slightly better than fair. That "
            "is a real result, and it is not a fluke, it is the same seed "
            "evaluated the same way. Now the red bars, at three times the "
            "demand. Fixed barely moves. Fair barely moves. Adaptive stays "
            "consistent on vehicles and destroys walkers. The vehicle-weighted "
            "table holds fairly well and its walkers double to fifty two "
            "seconds. And the walker-weighted table, which looked like the most "
            "humane thing on the page, has the worst tail of all: eighty five "
            "seconds, from sixty."
        ),
    ),
    dict(
        kind="bullets",
        heading="The reward is the policy",
        bullets=[
            "Walker weight 0.1: 20.1 s vehicles, 34.8 s walkers",
            "Walker weight 1.0: 24.5 s vehicles, 20.1 s walkers",
            "Same trainer, same data, opposite trade",
            "Choosing the weight is a policy decision",
        ],
        narration=(
            "Look again at the two learned bars, because they are the same "
            "trainer and the same seeds. Change one constant, the walker weight, "
            "and the table flips the entire trade: twenty point one seconds for "
            "vehicles and thirty four point eight for walkers on one side, "
            "twenty four point five and twenty point one on the other. Nothing "
            "about the learning algorithm changed. This is episode four's lesson "
            "returning with a receipt: an objective function is a policy, and "
            "whoever picks the weight is making the political decision. Calling "
            "the result machine-learned does not move that decision anywhere."
        ),
    ),
    dict(
        kind="bullets",
        heading="The cells that were never trained",
        bullets=[
            "0.0% unseen on the demand it learned",
            "1.5% unseen at 3x demand, 3.5% for the walker table",
            "One to three decisions in a hundred",
            "Each one silently runs the 10 s fallback",
        ],
        narration=(
            "The printed percentages inside the bars are coverage. On the demand "
            "the table learned, the vehicle-weighted table misses nothing. At "
            "three times the demand it misses one point five percent of "
            "decisions, and the walker-weighted table misses three point five. "
            "That sounds small. In this run a miss rate of three point five "
            "percent on a five-phase cycle means about one decision in thirty "
            "falls through to the fallback, which is a fixed ten seconds chosen "
            "before any of this existed. The table does not degrade gracefully "
            "into something reasonable; it degrades into a constant, and the "
            "only warning is a counter."
        ),
    ),
    dict(
        kind="code",
        heading="Two tests, and one of them is about absence",
        code=(
            "TablePolicy learned = Trainer.train(seeds, 0.55, 600, 0.1);\n"
            "assertTrue(learned.table().size() < 30);\n"
            "assertTrue(learnedWait < fixedWait);\n"
            "\n"
            "TablePolicy shifted = Trainer.train(seeds, 0.55, 600, 0.1);\n"
            "run(shifted, demand 1.65);\n"
            "assertTrue(shifted.unseenShare() > 0);\n"
            "assertEquals(shifted.fallback(),\n"
            "        shifted.greenFor(new Reading(NS_STRAIGHT, 999, 999, 0, 0)));"
        ),
        narration=(
            "Two tests, twenty in the suite. The first trains a table and checks "
            "two things people forget to assert: that it actually beats fixed "
            "timing on vehicles, and that it is smaller than the full grid, "
            "because a full grid means the pruning never happened and the "
            "coverage number is fiction. The second trains the same table, runs "
            "it at three times the demand, and asserts that at least one "
            "decision fell back, and that a reading of nine hundred and ninety "
            "nine vehicles gets exactly the fallback. That second test is a test "
            "about absence, which is the kind of test a learned component needs "
            "and almost never gets."
        ),
    ),
    dict(
        kind="bullets",
        heading="What we are not claiming",
        bullets=[
            "This is planning, not reinforcement learning",
            "Offline training, no online updates",
            "One junction, one demand shape",
            "Fifteen cells is a toy, not a controller",
        ],
        narration=(
            "Four honest limits. This is not reinforcement learning in the sense "
            "the phrase usually carries: we can reset the simulator for free, so "
            "we scored candidate tables instead of learning from one trajectory. "
            "When you can reset the world, planning beats learning every time, "
            "and the interesting engineering starts when you cannot. There are "
            "no online updates, so the table cannot adapt to a Tuesday with a "
            "stadium emptying. It is one junction and one shape of demand, and "
            "fifteen cells is a demonstration, not a controller for a city."
        ),
    ),
    dict(
        kind="bullets",
        heading="What a production version needs",
        bullets=[
            "Coverage as an alert, not a log line",
            "A fallback that is a real policy, not a constant",
            "Per-junction tables, versioned and rollable back",
            "Offline evaluation on demand you did not train on",
        ],
        narration=(
            "If this went near a street, four things would be mandatory. "
            "Coverage would be an alert with a threshold, because a table the "
            "demand has outgrown is a silent downgrade. The fallback would be "
            "the adaptive or fixed policy rather than a constant, so an unknown "
            "state degrades to something that was at least tested. The tables "
            "would be per junction, versioned, and rolled back like any other "
            "deployable, because a bad table is a bad deploy. And evaluation "
            "would always include a demand the training never saw, held back on "
            "purpose, because that is the only number that predicts the day the "
            "road changes."
        ),
    ),
    dict(
        kind="outro",
        heading="End of the series",
        sub="Six episodes, one engine",
        narration=(
            "That is the series. One junction became three, a formula became a "
            "table, and the same lesson arrived every time from a different "
            "direction: correctness is a property of the code, and adequacy is a "
            "property of the objective. The code is public, twenty tests, no "
            "frameworks. Next on the channel, a thirty minute interview set built "
            "from episodes four to six, and a longer discussion of what traffic "
            "engineering and software engineering keep getting wrong about each "
            "other. Thanks for watching."
        ),
    ),
]
