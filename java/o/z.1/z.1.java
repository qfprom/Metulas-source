package o;

import android.media.MediaDataSource;

// Media source from a byte array. Suggested name: ByteArrayMediaSource.
public final class z extends MediaDataSource {
    public final byte[] a;

    // Constructor: stores the data.
    public z(byte[] data) {
        super();
        this.a = data;
    }

    // Nothing to close.
    public final void close() {
    }

    // Length of the data.
    public final long getSize() {
        return (long) this.a.length;
    }

    // Copies a part; -1 at the end.
    public final int readAt(long position, byte[] buffer, int offset, int size) {
        byte[] bytes = this.a;
        if (position >= (long) bytes.length) {
            return -1;
        }
        int n = (int) Math.min((long) size, (long) bytes.length - position);
        System.arraycopy(bytes, (int) position, buffer, offset, n);
        return n;
    }
}
