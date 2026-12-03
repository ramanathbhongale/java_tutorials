# Platform thread limits

A fixed pool of platform threads handles blocking work. The build is green, all
requests finish, and the cost appears as queue time.

## Run

```bat
run.cmd
```

Expected output from the recorded run:

```text
NORMAL THREADS: fixed pool, blocking work
  pool size       : 4 platform threads
  requests        : 32
  blocking work   : 200 ms per request
  elapsed         : 1.67 s
  max concurrency : 4
  max queue wait  : 1468 ms
  completed       : 32
```

`check` confirms that all 32 requests completed, exactly four ran at once, and
at least one request waited in the queue.

## Show a blocked request

```bat
show-starvation.cmd
```

Expected output:

```text
ONE PLATFORM THREAD: slow request blocks the next one
  slow request held the thread for 700 ms
  next request waited 704 ms before it could start
```

## The point

A platform thread is a thin wrapper over an operating-system thread. When the
task calls `Thread.sleep`, a socket, or a database driver, the OS thread stays
occupied and cannot run another task. The pool caps concurrency, so the
remaining requests wait in the queue.

Adding threads raises the cap, but each platform thread reserves native stack
space and costs the OS a schedulable thread. That trade-off is the subject of
the next episode: virtual threads.
