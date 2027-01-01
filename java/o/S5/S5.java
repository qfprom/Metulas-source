package o;

import android.hardware.HardwareBuffer;
import java.util.ArrayList;

// Result of reading a model: vertex data, lists and GPU buffers that close() frees.
public final class S5 implements AutoCloseable {
    public float[] a;
    public final ArrayList b;
    public final ArrayList c;
    public final ArrayList d;
    public final ArrayList e;   // HardwareBuffer objects
    public int f;
    public String g;

    // Makes the empty lists.
    public S5() {
        this.b = new ArrayList();
        this.c = new ArrayList();
        this.d = new ArrayList();
        this.e = new ArrayList();
    }

    // Closes all hardware buffers.
    @Override
    public final void close() {
        int count = this.e.size();
        for (int n = 0; n < count; n++) {
            ((HardwareBuffer) this.e.get(n)).close();
        }
    }
}
