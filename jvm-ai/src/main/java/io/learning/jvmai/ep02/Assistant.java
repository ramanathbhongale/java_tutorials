package io.learning.jvmai.ep02;

/** The one port the service depends on, so the framework stays at the edge. */
public interface Assistant {

    String ask(String question);
}
