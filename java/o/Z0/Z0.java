package o;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// Decompiled from o/Z0. Names are the obfuscated ones.
// Writes little endian numbers to a file.
public final class Z0 implements AutoCloseable {
    public final BufferedOutputStream a;
    public final ByteBuffer b;

    // Opens the file with a 64 KB buffer.
    public Z0(File file) throws java.io.IOException {
        this.b = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        this.a = new BufferedOutputStream(new FileOutputStream(file), 65536);
    }

    // Writes a float.
    public final void a(float f) throws java.io.IOException {
        ByteBuffer byteBuffer = this.b;
        byteBuffer.clear();
        byteBuffer.putFloat(f);
        this.a.write(byteBuffer.array(), 0, 4);
    }

    // Writes an int.
    public final void b(int n) throws java.io.IOException {
        ByteBuffer byteBuffer = this.b;
        byteBuffer.clear();
        byteBuffer.putInt(n);
        this.a.write(byteBuffer.array(), 0, 4);
    }

    // Writes the low 32 bits of a long.
    public final void c(long time) throws java.io.IOException {
        ByteBuffer byteBuffer = this.b;
        byteBuffer.clear();
        byteBuffer.putInt((int)time);
        this.a.write(byteBuffer.array(), 0, 4);
    }

    // Closes the file.
    public final void close() throws java.io.IOException {
        this.a.close();
    }
}
