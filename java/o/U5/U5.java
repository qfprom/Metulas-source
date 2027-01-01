package o;

import android.os.SharedMemory;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// A screen picture from WindowServer: width, height and the RGBA pixels after the header of 16 bytes. (Picture)
public final class U5 implements AutoCloseable {
    public final int a;        // width
    public final int b;        // height
    public final ByteBuffer c; // pixels
    public final ByteBuffer d; // mapped shared memory to free, null for the picture sent in parts

    // Reads the header; shared says that the buffer is mapped shared memory. (Picture)
    public U5(ByteBuffer bytes, boolean shared) {
        bytes.order(ByteOrder.LITTLE_ENDIAN);
        this.a = bytes.getInt(0);
        this.b = bytes.getInt(4);
        ByteBuffer pixels = bytes.duplicate();
        pixels.position(16);
        this.c = pixels.slice();
        this.d = shared ? bytes : null;
    }

    // Frees the shared memory. (close)
    public final void close() {
        if (this.d != null) {
            SharedMemory.unmap(this.d);
        }
    }
}
