# Virtual thread best practices

Two rules that virtual threads do not change, shown with numbers.

1. A monitor pins its carrier. Eight sleeping virtual threads on one carrier
   take 1652 ms with `synchronized` and 232 ms with `ReentrantLock`.
2. Cheap threads are not backpressure. Five hundred calls hit a downstream that
   accepts ten at a time: peak 500 unbounded, peak 10 with `Semaphore(10)`.

## Run

```bat
run.cmd
```

Expected output from the recorded run (JDK 21.0.12.1, 8 cores):

```text
PINNED: one carrier, 8 virtual threads, monitor lock
MONITOR elapsed=1652

FREE: one carrier, 8 virtual threads, ReentrantLock
REENTRANT elapsed=232

FAN-OUT: 500 calls, no bound
FANOUT calls=500 peak=500 elapsed=93

FAN-OUT: 500 calls, Semaphore(10)
FANOUT calls=500 peak=10 elapsed=2368

CHECK OK: monitor 1662 ms vs lock 242 ms on one carrier; fan-out peak 500 vs 10 bounded
```

Each scenario runs in its own JVM because
`jdk.virtualThreadScheduler.parallelism` is read once at startup. `Check` starts
those JVMs itself, so a single `run.cmd` is enough.

## Rule 1: keep blocking calls out of `synchronized`

```bat
show-broken.cmd
```

```text
VirtualThread[#29]/runnable@ForkJoinPool-1-worker-1 reason:MONITOR
    ...
    demo.Pinning.sleep(Pinning.java:77)
    demo.Pinning.lambda$run$0(Pinning.java:54) <== monitors:1
```

A virtual thread that blocks inside a `synchronized` block cannot unmount: the
monitor belongs to the carrier thread. With one carrier and eight threads, the
sleeps run one after another. A `ReentrantLock` lets the thread unmount, so the
same eight sleeps overlap.

`jdk.tracePinnedThreads=full` prints the stack and the monitor count. Use it
when a virtual threaded service stops scaling but shows no error.

## Rule 2: bound the downstream with a semaphore

```java
if (permits != null) {
    permits.acquire();
}
try {
    downstream.call();
} finally {
    permits.release();
}
```

Virtual threads make the caller cheap, not the callee. Five hundred virtual
threads all reach the downstream in 93 ms. `Semaphore(10)` holds the peak at 10
and takes 2368 ms, which is the honest cost of the limit.

## Best practices

- Use virtual threads for blocking I/O. For CPU-bound work, use a bounded
  platform-thread pool sized to the cores.
- Never pool virtual threads. Create one per task; the JDK scheduler handles
  carriers.
- Replace `synchronized` with `ReentrantLock` when a blocking call happens
  inside the critical section.
- Bound every downstream: `Semaphore`, a connection pool, or a queue. Thread
  count is not a limit.
- Prefer `StructuredTaskScope` when a request fans out and needs cancellation.
- Carry request context in `ScopedValue` (preview on JDK 21) or a plain
  argument, not in thread locals that outlive the task.
- Keep timeouts on every blocking call, and test with one carrier
  (`-Djdk.virtualThreadScheduler.parallelism=1`) to expose pinning.
