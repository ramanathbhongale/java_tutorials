# Agentic AI in Java

Code for the 24-episode series on the Learning Java with Ram channel.
One package per episode, `io.learning.agentic.epNN`. The project grows: each
episode adds to the same codebase, so the last episode is a working agent built
from the ones before it.

Build one episode's self-check:

```
mvn -q -pl agentic-ai compile
java -ea -cp agentic-ai/target/classes io.learning.agentic.ep01.Main
```

JDK 21. No runtime dependencies; an episode adds one only when it needs one, and
says why on a slide.
