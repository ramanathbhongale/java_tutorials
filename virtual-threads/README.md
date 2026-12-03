# Virtual threads

The same 32 blocking requests from the platform-thread episode, now with one
virtual thread per task.

## Run

```bat
run.cmd
```

Expected output from the recorded run:

```text
PLATFORM: fixed pool of 4
  requests        : 32
  blocking work   : 200 ms per request
  elapsed         : 1.68 s
  max concurrency : 4
  max queue wait  : 1473 ms
  completed       : 32

VIRTUAL: one virtual thread per task
  requests        : 32
  blocking work   : 200 ms per request
  elapsed         : 0.22 s
  max concurrency : 32
  max queue wait  : 15 ms
  completed       : 32

Same work. 1.68 s became 0.22 s.
```

The check confirms that both runs finish all 32 requests, the platform pool
stays at 4 concurrent tasks, and the virtual run reaches 32 concurrent tasks
with no meaningful queue.

## The point

`Executors.newVirtualThreadPerTaskExecutor()` creates one virtual thread per
task. The JDK schedules those virtual threads onto a small set of carrier
threads. When a virtual thread blocks in `Thread.sleep`, a socket, or a JDBC
call, it unmounts from its carrier. The carrier is free to run another virtual
thread.

Virtual threads remove the one-OS-thread-per-request cost for blocking work.
They do not add CPU cores. CPU-bound work still needs a fixed pool sized to the
available processors.

On JDK 21, a virtual thread can pin its carrier while blocking inside a
`synchronized` block or a native frame. Keep long blocking calls out of
`synchronized` blocks, or use `ReentrantLock` when the lock must be held across
a blocking call.
