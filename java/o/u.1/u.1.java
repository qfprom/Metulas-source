package o;

import java.util.Arrays;

/** Head rotation from the motion sensor with its last 256 values. Suggested name: HeadHistory. */
public final class u {
    public final float[] a;       // rotation from sensor to head (quaternion)
    public final float[] b;       // error of the gyroscope at rest
    public float[] c;             // rotation now (quaternion), null before the first value
    public float d;               // smoothed direction of gravity x, y, z
    public float e;
    public float f;
    public final long[] g;        // times
    public final float[][] h;     // rotations
    public int i;                 // number of values written
    public final float[] j;       // turning speeds
    public final double[] k;      // sums for the rest check: x, y, z, squares
    public int l;                 // number of values in k
    public float m;               // smoothed turning speed

    // The first four values are the sensor rotation, the next three the gyroscope error.
    public u(float[] setup) {
        float[] error = new float[3];
        this.b = error;
        this.g = new long[256];
        this.h = new float[256][];
        this.j = new float[256];
        this.k = new double[6];
        this.a = Arrays.copyOf(setup, 4);
        System.arraycopy(setup, 4, error, 0, 3);
    }

    // Rotation at a time in nanoseconds, interpolated; null if it is too old or more than 100 ms ahead.
    // Suggested name: at.
    public final synchronized float[] a(long time) {
        for (int n = this.i - 1; n >= 0 && n > this.i + -256; n--) {
            int slot = n & 255;
            int next = (n + 1) & 255;
            if (this.g[slot] > time) {
                continue;
            }
            if (n == this.i - 1) {
                return time - this.g[slot] < 100000000L ? this.h[slot] : null;
            }
            float[] turn = z5.C(z5.E(z5.x(this.h[slot]), this.h[next]));
            float part = (float) (time - this.g[slot]) / (float) Math.max(1L, this.g[next] - this.g[slot]);
            return z5.E(this.h[slot], z5.o(turn[0] * part, turn[1] * part, turn[2] * part));
        }
        return null;
    }
}
