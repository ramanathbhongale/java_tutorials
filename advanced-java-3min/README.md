# Advanced Java in 3 Minutes: runnable demos

Companion code for the **Advanced Java in 3 Minutes** series. Each episode covers one of the 87 advanced Java interview questions with a runnable Java 21 demo. The demo shows the failure first, then the fix, in one program so the measured output can be compared directly.

## Run one episode

Use JDK 21 or newer. No build tool is needed because each demo is a single source file.

```sh
cd ep01
java Ep01.java
```

On Windows PowerShell, `java Ep02.java` in the episode folder works the same way. Output values that depend on timing, such as lost-update counts or first-call milliseconds, vary by run. The fixed path is the stable result to check.

## Episode map

| Episode | Interview question | Episode title | Demo |
|---|---|---|---|
| 01 | What does the Java memory model guarantee? | No Happens-Before, No Guarantee | [`ep01/Ep01.java`](ep01/Ep01.java) |
| 02 | How does volatile work? | Volatile Makes It Visible, Not Atomic | [`ep02/Ep02.java`](ep02/Ep02.java) |
| 03 | synchronized or ReentrantLock? | ReentrantLock Only When You Need More | [`ep03/Ep03.java`](ep03/Ep03.java) |
| 04 | What causes a deadlock and how do you break it? | Deadlock Needs One Lock Order | [`ep04/Ep04.java`](ep04/Ep04.java) |
| 05 | Livelock or starvation, what is the difference? | Busy Is Not Progress | [`ep05/Ep05.java`](ep05/Ep05.java) |
| 06 | wait and notify, or sleep? | Sleep Holds The Lock, Wait Releases It | [`ep06/Ep06.java`](ep06/Ep06.java) |
| 07 | Why does wait sit inside a while loop? | Waking Is Not The Condition | [`ep07/Ep07.java`](ep07/Ep07.java) |
| 08 | How does ThreadLocal leak memory? | Pooled Threads Outlive Their Task | [`ep08/Ep08.java`](ep08/Ep08.java) |
| 09 | How do you size a thread pool? | Pool Size Is Measured, Not Guessed | [`ep09/Ep09.java`](ep09/Ep09.java) |
| 10 | What are the ThreadPoolExecutor parameters? | The Queue Fills Before The Pool Grows | [`ep10/Ep10.java`](ep10/Ep10.java) |
| 11 | What are the rejection policies? | Rejection Is Your Backpressure Choice | [`ep11/Ep11.java`](ep11/Ep11.java) |
| 12 | Executor or ForkJoinPool? | ForkJoin Is For Work That Splits | [`ep12/Ep12.java`](ep12/Ep12.java) |
| 13 | What is CompletableFuture for? | Compose Async Work, Do Not Block For It | [`ep13/Ep13.java`](ep13/Ep13.java) |
| 14 | thenApply or thenCompose? | thenApply Maps, thenCompose Flattens | [`ep14/Ep14.java`](ep14/Ep14.java) |
| 15 | What do allOf and anyOf do? | allOf Waits, anyOf Races | [`ep15/Ep15.java`](ep15/Ep15.java) |
| 16 | What is CAS? | Compare And Swap, Retry On Failure | [`ep16/Ep16.java`](ep16/Ep16.java) |
| 17 | AtomicLong or LongAdder? | Spread The Hot Counter With LongAdder | [`ep17/Ep17.java`](ep17/Ep17.java) |
| 18 | How does ConcurrentHashMap scale? | Lock Per Bin, Atomic Per Key | [`ep18/Ep18.java`](ep18/Ep18.java) |
| 19 | When is CopyOnWriteArrayList right? | Copy On Write For Read-Mostly Lists | [`ep19/Ep19.java`](ep19/Ep19.java) |
| 20 | Which BlockingQueue do you pick? | Bound The Queue, Expose Backpressure | [`ep20/Ep20.java`](ep20/Ep20.java) |
| 21 | CountDownLatch or CyclicBarrier? | Latch Waits Once, Barrier Repeats | [`ep21/Ep21.java`](ep21/Ep21.java) |
| 22 | What does Semaphore control? | Permits Cap Concurrency, Not Ownership | [`ep22/Ep22.java`](ep22/Ep22.java) |
| 23 | What is Phaser for? | One Barrier, Many Phases, Changing Parties | [`ep23/Ep23.java`](ep23/Ep23.java) |
| 24 | What is safe publication? | Publish After Construction, Not Before | [`ep24/Ep24.java`](ep24/Ep24.java) |
| 25 | Are immutable objects thread safe? | Immutable Shares Freely, Mutable Leaks | [`ep25/Ep25.java`](ep25/Ep25.java) |
| 26 | Is SimpleDateFormat thread safe? | One Shared Formatter, Wrong Dates | [`ep26/Ep26.java`](ep26/Ep26.java) |
| 27 | Why is java.time thread safe? | Time Objects That Never Change | [`ep27/Ep27.java`](ep27/Ep27.java) |
| 28 | What are the JVM memory areas? | Heap Shared, Stacks Per Thread | [`ep28/Ep28.java`](ep28/Ep28.java) |
| 29 | Metaspace or PermGen? | PermGen Left In Java 8 | [`ep29/Ep29.java`](ep29/Ep29.java) |
| 30 | What is a GC root? | Reachable From A Root Survives | [`ep30/Ep30.java`](ep30/Ep30.java) |
| 31 | How does generational GC work? | Most Objects Die Young | [`ep31/Ep31.java`](ep31/Ep31.java) |
| 32 | G1 or ZGC? | G1 For Balance, ZGC For Pauses | [`ep32/Ep32.java`](ep32/Ep32.java) |
| 33 | What is a stop-the-world pause? | Every Collector Still Stops The World | [`ep33/Ep33.java`](ep33/Ep33.java) |
| 34 | Name the common OutOfMemoryError kinds. | Read The OOM Name First | [`ep34/Ep34.java`](ep34/Ep34.java) |
| 35 | What causes StackOverflowError? | Recursion Ends At The Stack Limit | [`ep35/Ep35.java`](ep35/Ep35.java) |
| 36 | -Xmx or -Xms? | Initial Heap Or Maximum Heap? | [`ep36/Ep36.java`](ep36/Ep36.java) |
| 37 | How does a Java program leak memory? | The Static Map That Never Forgets | [`ep37/Ep37.java`](ep37/Ep37.java) |
| 38 | Weak, soft or strong reference? | Strong, Soft, Weak: Who Lets Go? | [`ep38/Ep38.java`](ep38/Ep38.java) |
| 39 | Cleaner or finalize? | Close It Now, Do Not Wait For GC | [`ep39/Ep39.java`](ep39/Ep39.java) |
| 40 | What are the class loading phases? | Load, Link, Initialize: Once Per Class | [`ep40/Ep40.java`](ep40/Ep40.java) |
| 41 | What is parent delegation? | Parent First: Ask Before You Load | [`ep41/Ep41.java`](ep41/Ep41.java) |
| 42 | Classpath or module path? | Flat Classpath Or Explicit Modules? | [`ep42/Ep42.java`](ep42/Ep42.java) |
| 43 | What does JPMS give you? | Strong Encapsulation, Even Against Reflection | [`ep43/Ep43.java`](ep43/Ep43.java) |
| 44 | Why is reflection slower? | Reflection's Bill: Checks, Boxing, Inlining | [`ep44/Ep44.java`](ep44/Ep44.java) |
| 45 | MethodHandle or reflection? | Lookup Once, Invoke Many | [`ep45/Ep45.java`](ep45/Ep45.java) |
| 46 | What is a dynamic proxy? | A Proxy Born At Runtime | [`ep46/Ep46.java`](ep46/Ep46.java) |
| 47 | What does retention control in an annotation? | Retention Decides Who Sees It | [`ep47/Ep47.java`](ep47/Ep47.java) |
| 48 | What are the JIT tiers? | Tiered Compilation Warms Up In Stages | [`ep48/Ep48.java`](ep48/Ep48.java) |
| 49 | What is escape analysis? | Escape Analysis Lets Objects Vanish | [`ep49/Ep49.java`](ep49/Ep49.java) |
| 50 | What is a TLAB? | Each Thread Bumps Its Own Pointer | [`ep50/Ep50.java`](ep50/Ep50.java) |
| 51 | What is in an object header? | Three Words In Every Object Header | [`ep51/Ep51.java`](ep51/Ep51.java) |
| 52 | What are compressed oops? | Compressed Oops Halve References | [`ep52/Ep52.java`](ep52/Ep52.java) |
| 53 | What is JFR? | Record Production With JFR | [`ep53/Ep53.java`](ep53/Ep53.java) |
| 54 | Which jcmd commands do you use first? | Four jcmd Commands Before A Profiler | [`ep54/Ep54.java`](ep54/Ep54.java) |
| 55 | How do you read a heap dump? | Dominator Size Finds The Leak | [`ep55/Ep55.java`](ep55/Ep55.java) |
| 56 | What is a safepoint? | Safepoints Are Where The JVM Pauses | [`ep56/Ep56.java`](ep56/Ep56.java) |
| 57 | What happened to biased locking? | Biased Locking Is Gone | [`ep57/Ep57.java`](ep57/Ep57.java) |
| 58 | What does sealed buy you? | Sealed Closes The Hierarchy | [`ep58/Ep58.java`](ep58/Ep58.java) |
| 59 | What is an exhaustive pattern switch? | Every Case, No Default | [`ep59/Ep59.java`](ep59/Ep59.java) |
| 60 | What is a record pattern? | Patterns That Unpack | [`ep60/Ep60.java`](ep60/Ep60.java) |
| 61 | How does a switch over a sealed type handle null? | Null Is A Selector Too | [`ep61/Ep61.java`](ep61/Ep61.java) |
| 62 | What is a SequencedCollection? | First And Last, Defined | [`ep62/Ep62.java`](ep62/Ep62.java) |
| 63 | What are Stream Gatherers? | Custom Stream Steps | [`ep63/Ep63.java`](ep63/Ep63.java) |
| 64 | What is ScopedValue? | A Value For One Call Tree | [`ep64/Ep64.java`](ep64/Ep64.java) |
| 65 | Is structured concurrency final yet? | Orphan Siblings | [`ep65/Ep65.java`](ep65/Ep65.java) |
| 66 | Virtual threads or reactive? | The Pool Runs Out | [`ep66/Ep66.java`](ep66/Ep66.java) |
| 67 | Why do virtual threads pin? | Why Virtual Threads Pin | [`ep67/Ep67.java`](ep67/Ep67.java) |
| 68 | What was JEP 491? | The JEP That Removed Pinning | [`ep68/Ep68.java`](ep68/Ep68.java) |
| 69 | Which JDK releases are LTS? | Every Fourth Release Is the Safe One | [`ep69/Ep69.java`](ep69/Ep69.java) |
| 70 | What is class data sharing? | Shared Once, Mapped Everywhere | [`ep70/Ep70.java`](ep70/Ep70.java) |
| 71 | When is a native image worth it? | Startup Is The Product | [`ep71/Ep71.java`](ep71/Ep71.java) |
| 72 | FFM API or JNI? | No C Glue, No Crash | [`ep72/Ep72.java`](ep72/Ep72.java) |
| 73 | Why is sun.misc.Unsafe being removed? | Unsafe Is Not A Public Contract | [`ep73/Ep73.java`](ep73/Ep73.java) |
| 74 | What is the risk of Java serialization? | Deserialisation Runs Code Before You Check It | [`ep74/Ep74.java`](ep74/Ep74.java) |
| 75 | How do you handle an exception in CompletableFuture? | A Failed Stage Stays Silent | [`ep75/Ep75.java`](ep75/Ep75.java) |
| 76 | What is the common pool? | Never Block The Common Pool | [`ep76/Ep76.java`](ep76/Ep76.java) |
| 77 | How do you read a thread dump? | Read The Cycle, Not The Noise | [`ep77/Ep77.java`](ep77/Ep77.java) |
| 78 | What is false sharing? | Two Fields, One Cache Line | [`ep78/Ep78.java`](ep78/Ep78.java) |
| 79 | Why use JMH for microbenchmarks? | Warm Up Before You Measure | [`ep79/Ep79.java`](ep79/Ep79.java) |
| 80 | What is a thread state? | A Thread Has Six States | [`ep80/Ep80.java`](ep80/Ep80.java) |
| 81 | How do you interrupt a thread? | Interrupt Asks, It Does Not Kill | [`ep81/Ep81.java`](ep81/Ep81.java) |
| 82 | What is lock striping? | One Lock Becomes Many | [`ep82/Ep82.java`](ep82/Ep82.java) |
| 83 | shutdown or shutdownNow? | shutdown Finishes, shutdownNow Interrupts | [`ep83/Ep83.java`](ep83/Ep83.java) |
| 84 | What is a thread factory for? | Threads Need Names And A Handler | [`ep84/Ep84.java`](ep84/Ep84.java) |
| 85 | What does a ReadWriteLock allow? | Many Readers Or One Writer | [`ep85/Ep85.java`](ep85/Ep85.java) |
| 86 | What is StampedLock? | Optimistic Reads Need Validation | [`ep86/Ep86.java`](ep86/Ep86.java) |
| 87 | What is double-checked locking done right? | Double-Checked Locking Needs volatile | [`ep87/Ep87.java`](ep87/Ep87.java) |

## How the demos are organised

The questions stay in the original bank order. Topics run in blocks: memory model and locks, executors and CompletableFuture, atomics and concurrent collections, JVM and GC, class loading and reflection, JIT and profiling, modern Java, platform and native access, and concurrency practice.

Every demo prints both the broken path and the fixed path. The source for each episode is the only file needed; there are no shared helpers or hidden dependencies.
