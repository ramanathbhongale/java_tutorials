# AI on the JVM

Code for the 12-episode series on the Learning Java with Ram channel.
One package per episode, `io.learning.jvmai.epNN`. The project grows: each
episode adds to the same codebase.

Build one episode's self-check:

```
mvn -q -pl jvm-ai compile dependency:copy-dependencies -DoutputDirectory=target/lib
java -ea -cp "jvm-ai/target/classes;jvm-ai/target/lib/*" io.learning.jvmai.ep01.Main
java -ea -cp "jvm-ai/target/classes;jvm-ai/target/lib/*" io.learning.jvmai.ep02.Main
```

Episode 1 has no dependencies at all: `java -ea -cp jvm-ai/target/classes
io.learning.jvmai.ep01.Main` is enough for it. Episode 2 pulls LangChain4j and
Spring AI, pinned to the versions in the pom, which is the point of the episode.

JDK 21. The first episode has no dependencies: the JDK's own `java.net.http`
is enough to call a hosted model. Episode 2 adds LangChain4j and Spring AI to
show the same tool-calling feature twice; each dependency is pinned and says
why on a slide.
