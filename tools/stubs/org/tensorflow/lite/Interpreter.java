package org.tensorflow.lite;
public class Interpreter implements AutoCloseable { // compile-time signatures only
    public static class Options { public Options setNumThreads(int n) { return this; } public Options setUseNNAPI(boolean b) { return this; } public Options setUseXNNPACK(boolean b) { return this; } }
    public Interpreter(java.nio.ByteBuffer b, Options o) { } public void run(Object a, Object b) { } public void close() { }
    public void runForMultipleInputsOutputs(Object[] a, java.util.Map<Integer, Object> b) { } public int getOutputTensorCount() { return 0; }
}
