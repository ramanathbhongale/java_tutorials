# Event-driven code on virtual threads

An in-process order bus with three blocking listeners. Publish runs them on the
caller's thread, so the customer waits for every listener. Then publish hands
each order to its own virtual thread.

## Run

```bat
run.cmd
```

Expected output from the recorded run:

```text
INLINE: listeners run on the publishing thread
  orders          : 6
  listeners       : 3
  slowest publish : 947 ms
  total           : 5.67 s
  handled         : 18

VIRTUAL: one virtual thread per order
  orders          : 6
  listeners       : 3
  slowest publish : 3 ms
  total           : 0.95 s
  handled         : 18

publish() 947 ms became 3 ms.
```

The check confirms both runs deliver all 18 listener calls, publish returns in
under 60 ms on the virtual path, and the virtual run finishes in less than a
quarter of the inline time.

## Act 1: the slow path

```bat
show-broken.cmd
```

Publishes the same six orders with the listeners inline. Every `publish()` call
pays for the receipt email at 300 ms, the warehouse reservation at 500 ms, and
analytics at 120 ms. Nothing fails. The order confirmation is simply 947 ms
late, and the total is the sum of every listener.

## Act 2: the change

The bus keeps the same listeners and the same order. Only the dispatch changes:

```java
try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
    for (OrderPlaced order : orders) {
        pool.submit(() -> {
            for (Listener listener : listeners) {
                listener.onOrderPlaced(order);
            }
        });
    }
}
```

## The point

One virtual thread per event keeps listeners in order and lets separate orders
run at the same time. Publish becomes a hand-off instead of a batch of work, so
the caller returns in milliseconds.

Ordering between listeners is preserved because one thread runs the whole
listener chain for a single order. If listener order does not matter, use one
virtual thread per listener for more parallelism.

Virtual threads do not remove downstream limits. A warehouse API that allows
five concurrent reservations still needs a `Semaphore` or a bounded pool. CPU
work such as report rendering belongs on a fixed platform pool sized to the
cores. On JDK 21, keep long blocking calls out of `synchronized` blocks.
