package io.learning.jvmai.ep03;

/** The model as the extractor sees it: one turn in, one reply out. */
interface Model {

    String reply(String prompt);
}
