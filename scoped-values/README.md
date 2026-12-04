# Scoped values instead of thread locals

The same request context, bound to a block. The value exists while the block
runs, is inherited by forked tasks, and is unreadable afterwards.

## Run

```bat
run.cmd
```

Expected output on JDK 21 (preview API):

```text
SCOPED VALUE CONTEXT
  request      : acme
  nested bind  : globex
  after nested : acme
  forked task  : acme
  after run    : bound=false, readable=false

the tenant ended with the block, not the thread.

CHECK OK: acme inside, globex nested, acme restored, acme in fork; unbound after the block
```

## Act 1: the thread local leak

```bat
show-broken.cmd
```

Runs the `threadlocal-leak` module: a failed request leaves `acme` on a pooled
thread, and the next request is served as `acme`.

## Act 2: the scope

```java
static final ScopedValue<String> TENANT = ScopedValue.newInstance();

ScopedValue.where(TENANT, "acme").run(() -> {
    handle();                 // TENANT.get() == "acme"
});
// TENANT.isBound() == false
```

`get()` throws `NoSuchElementException` outside the block, so a stale value is
not representable. Nested binds are restored when the inner block ends.

Forked `StructuredTaskScope` subtasks inherit the binding, which is what makes
the pair work: the scope owns the tasks, and the binding follows them.

## Limits

- `ScopedValue` is a preview API on JDK 21 (JEP 446). Compile and run with
  `--enable-preview`, and pin the JDK; the API changed in later releases.
- Values are immutable. Rebind with a nested `where`, do not mutate.
- The binding is visible only to code called inside the block. Pass the value as
  an argument when a method must run outside it.
- A thread pool does not share bindings between tasks. Each task needs its own
  `where(...).run(...)`.
