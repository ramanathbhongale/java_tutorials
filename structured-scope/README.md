# Structured concurrency

A quote needs four services. One of them fails. This module shows what happens
with a plain executor, then with a single `StructuredTaskScope` that owns every
task.

## Run

```bat
run.cmd
```

Expected output from the recorded run:

```text
MANUAL: executor, no owner
  elapsed   : 538 ms
  total     : 70
  error     : shipping offline
  leaked    : 1 still running when the method returned
  cancelled : 0
  finished  : 3

STRUCTURED: one scope owns every task
  elapsed   : 153 ms
  total     : 0
  error     : shipping offline
  leaked    : 0 still running when the method returned
  cancelled : 3
  finished  : 4

quote 70 of 105. 1 task(s) left running.
```

The check confirms the manual run returns the partial quote 70, never cancels a
sibling, and leaves one task running. The scope run surfaces the failure,
cancels all three siblings, leaves nothing running, and finishes sooner.

## Act 1: an executor with no owner

```bat
show-broken.cmd
```

Four tasks are submitted: pricing at 300 ms, inventory at 500 ms, shipping
fails at 120 ms, audit takes 1200 ms. The loop calls `get()` in order. Shipping
throws, the caller catches `ExecutionException`, and returns a quote of 70
instead of 105. The audit task keeps running after the method returns, and the
other tasks are never cancelled.

Nothing fails to compile. The quote is simply wrong, and the group has no owner.

## Act 2: one scope owns the tasks

```java
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var pricing = scope.fork(() -> work("pricing", 300, 30, false));
    var inventory = scope.fork(() -> work("inventory", 500, 40, false));
    var shipping = scope.fork(() -> work("shipping", 120, 15, true));
    var audit = scope.fork(() -> work("audit", 1200, 20, false));

    scope.join();
    scope.throwIfFailed();
    return pricing.get() + inventory.get() + shipping.get() + audit.get();
}
```

The scope is the parent. When shipping fails, `ShutdownOnFailure` interrupts the
siblings, `join()` returns, and `throwIfFailed()` rethrows the cause. There is
no partial quote and no orphan task.

## The point

An executor gives you threads, not ownership. Structured concurrency makes the
group explicit: fork, join, then handle the outcome in one place. Cancellation
travels down the tree, so a failed quote does not leave background work running.

## Preview status

`StructuredTaskScope` is a preview API on JDK 21 (JEP 453). Compile and run with
`--enable-preview`, and pin the exact JDK: the API changed in later releases.
Preview code is not a drop-in production dependency.

## The limits

- A task must respond to interruption. Blocking calls that ignore interrupts
  cannot be cancelled.
- The scope does not bound concurrency. A thousand forks still create a thousand
  virtual threads; use a semaphore for downstream limits.
- `ShutdownOnFailure` fails on the first failure. `ShutdownOnSuccess` does the
  opposite and cancels the rest when the first result arrives.
