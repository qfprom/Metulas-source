// FRAGMENT
// Gives an RGBA frame to the c1 server if it is active and not busy.
// Suggested name: submitFrame.
public final void o5(byte[] rgba, int width, int height) {
    o0 server = this.c1;
    if (server == null || !server.s || width <= 0 || height <= 0) {
        return;
    }
    int size = width * height * 4;
    if (rgba.length < size || !server.x.compareAndSet(false, true)) {
        return;
    }
    byte[] buffer = server.v;
    if (buffer == null || buffer.length != size) {
        server.v = new byte[size];
    }
    System.arraycopy(rgba, 0, server.v, 0, size);
    server.w.execute(new n0(server, width, height, server.v));
}
