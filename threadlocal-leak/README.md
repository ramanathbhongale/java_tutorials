# Thread locals that outlive the request

A request stores its tenant in a `ThreadLocal`. The request fails before it can
clean up. The next request lands on the same pooled thread and is served as the
previous tenant.

## Run

```bat
run.cmd
```

Expected output:

```text
THREAD LOCAL CONTEXT
  no cleanup   : second request saw acme
  finally block: second request saw none
  child thread : saw acme

request two was served as tenant acme.

CHECK OK: stale tenant acme leaked across requests; finally cleanup fixed it; child virtual thread inherited acme
```

## Act 1: the leak

```java
pool.submit(() -> {
    TENANT.set("acme");
    throw new IllegalStateException("acme request failed");
});
```

The task throws before `TENANT.remove()` runs. The pool thread keeps the value.
The next task on that thread reads `acme`, even though its own request never set
a tenant. Nothing logs. The invoice goes to the wrong tenant.

A `finally` block removes the value, and the second request reads `none`. That
is correct, and it depends on every future change to the same code remembering
the `finally`.

## Act 2: inheritance

`InheritableThreadLocal` copies the value into every child thread created inside
the request. A virtual thread started during request `acme` keeps `acme` for its
whole life. Virtual threads are cheap, so code starts them freely, and each one
carries a copy of the context.

## Rules

- Clear every thread local in a `finally` block, on the same thread that set it.
- Prefer `ScopedValue` for request context: the value cannot outlive its block.
- Never use `InheritableThreadLocal` to pass request data to a child task. Pass
  the value as an argument, or bind it with a scope.
- Treat a pooled thread as shared state. Anything you leave on it, the next
  request inherits.
