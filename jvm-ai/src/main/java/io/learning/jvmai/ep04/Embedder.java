package io.learning.jvmai.ep04;

/** Whatever produces vectors: a hosted model, a local ONNX session, or the stub. */
public interface Embedder {

    int dimensions();

    double[] embed(String text);
}
