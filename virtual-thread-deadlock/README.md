# Deadlocks with virtual threads

Two virtual threads move money between the same two accounts in opposite order.
Both block. The JVM deadlock detector reports nothing.

## Run

```bat
run.cmd
```

Expected output from the recorded run:

```text
OPPOSITE LOCK ORDER
  elapsed       : 2091 ms
  completed     : 0 of 2
  stuck threads : 2
  ThreadMXBean  : no deadlock found

ORDERED BY ACCOUNT ID
  elapsed       : 212 ms
  completed     : 2 of 2
  stuck threads : 0
  ThreadMXBean  : no deadlock found

opposite order: 2 stuck, detector saw nothing.
```

The check confirms the opposite order completes nothing and leaves both threads
alive, the ordered run completes both transfers quickly, and
`ThreadMXBean.findDeadlockedThreads()` returns null in both cases.

## Act 1: opposite lock order

```bat
show-broken.cmd
```

`Transfer` takes the source account lock, sleeps 100 ms, then takes the
destination lock. Thread one locks account 1 then wants account 2. Thread two
locks account 2 then wants account 1. Neither can proceed, and neither releases
what it already holds.

## Act 2: one lock order

```java
Account first = to.id() < from.id() ? to : from;
Account second = first == from ? to : from;
first.lock().lock();
second.lock().lock();
```

Both threads now take the lower id first, so the second thread waits for the
first to finish instead of holding a lock the other needs. No cycle, no
deadlock.

## The point

Virtual threads change what a blocked thread costs. They do not change lock
semantics: a cycle in the wait-for graph is still a deadlock.

On JDK 21, `ThreadMXBean.findDeadlockedThreads()` does not report virtual
threads, so the usual detector stays quiet while the service hangs. Use
`jcmd <pid> Thread.dump_to_file -format=json` to inspect virtual threads.

## Best practices

- Acquire multiple locks in one global order, derived from stable data such as
  an account id, never from argument or arrival order.
- Prefer a single lock. If a second lock is unavoidable, keep the critical
  section short and never call out while holding it.
- Use `tryLock(timeout)` when you cannot guarantee an order, and treat the
  timeout as a failure, not a retry loop.
- On JDK 21, keep blocking I/O out of `synchronized` blocks; a pinned carrier
  can stall other virtual threads.
- Bound the downstream with a semaphore, and test the failing order in CI. A
  deadlock test that only uses one order proves nothing.
