package o;

import java.io.Serializable;

// Two uses joined by the optimiser: a ring of 4096 sensor readings (first constructor: a count, b newest orientation,
// c times, d orientations), and a plain record of a number with three values (the other two constructors).
// The smali folder is o/z4.1; the class is o.z4.
public final class z4 {
    public int a;
    public Serializable b;
    public final Serializable c;
    public final Serializable d;

    // Empty ring. (constructor)
    public z4() {
        this.b = new float[] {0.0f, 0.0f, 0.0f, 1.0f};
        this.c = new long[4096];
        this.d = new float[4096][];
    }

    // Record. (constructor)
    public z4(int a, String b, String c, String d) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Record with a list of names. (constructor)
    public z4(String b, String c, int a, String... d) {
        this.b = b;
        this.c = c;
        this.a = a;
        this.d = d;
    }

    // Orientation at a time, between the two nearest readings; null when the ring does not reach it. (orientationAt)
    public synchronized float[] a(long time) {
        int low = Math.max(0, this.a - 4095);
        int high = this.a - 1;
        if (this.a < 2) {
            return null;
        }
        long[] times = (long[]) this.c;
        if (time < times[low & 4095] || time > times[high & 4095]) {
            return null;
        }
        while (high - low > 1) {
            int middle = (low + high) >>> 1;
            if (times[middle & 4095] <= time) {
                low = middle;
            } else {
                high = middle;
            }
        }
        float[][] turns = (float[][]) this.d;
        low &= 4095;
        high &= 4095;
        float[] from = turns[low];
        float[] step = z5.C(z5.E(z5.x(from), turns[high])); // turn between both as a vector
        float part = (float) (time - times[low]) / (float) Math.max(1L, times[high] - times[low]);
        return z5.E(from, z5.o(step[0] * part, step[1] * part, step[2] * part));
    }
}
