# AI on the JVM

Code for the 12-episode series on the Learning Java with Ram channel.
One package per episode, `io.learning.jvmai.epNN`. The project grows: each
episode adds to the same codebase.

Build one episode's self-check:

```
mvn -q -pl jvm-ai compile
java -ea -cp jvm-ai/target/classes io.learning.jvmai.ep01.Main
```

JDK 21. No runtime dependencies in the first block: the JDK's own
`java.net.http` is enough to call a hosted model, and an episode adds a
dependency only when it needs one, and says why on a slide.
