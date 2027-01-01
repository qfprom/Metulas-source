package o;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import com.stormwiwormpi.metulas.WindowServer;
import java.util.Arrays;

/**
 * Motion sensor of WindowServer. Values that arrive with the same time form one packet; the packet is
 * used when the next time arrives. Values 1 to 3 are acceleration, 4 to 6 turning speed.
 * Suggested name: MotionListener.
 */
public final class Y5 implements SensorEventListener {
    public final float[][] a;  // values of the packet
    public int b;              // number of values in it
    public long c;             // its time
    public long d;             // time of the packet before
    public final WindowServer e;

    // Room for 64 values per packet.
    public Y5(WindowServer server) {
        this.e = server;
        this.a = new float[64][];
    }

    // Not used.
    @Override
    public final void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    // Adds up the turning speed in the history u (WindowServer.j) and in z4 (WindowServer.A).
    @Override
    public final void onSensorChanged(SensorEvent event) {
        if (event.values.length < 7) {
            return;
        }
        if (event.timestamp != this.c && this.b > 0) {
            float step = this.d == 0L ? 0.0f
                : ((float) (this.c - this.d) / 1.0E9f) / (float) this.b;
            u head = this.e.j;
            if (step > 0.0f && step < 0.02f) {
                for (int n = 0; n < this.b; n++) {
                    float[] value = this.a[n];
                    if (head != null) {
                        synchronized (head) {
                            addToHead(head, value, step);
                        }
                    }
                    z4 plain = this.e.A;
                    synchronized (plain) {
                        plain.b = z5.E((float[]) plain.b,
                            z5.o(value[4] * step, value[5] * step, value[6] * step));
                    }
                }
                if (head != null) {
                    synchronized (head) {
                        if (head.c != null) {
                            head.g[head.i & 255] = this.c;
                            head.h[head.i & 255] = head.c;
                            head.j[head.i & 255] = head.m;
                            head.i = head.i + 1;
                        }
                    }
                }
                z4 plain = this.e.A;
                synchronized (plain) {
                    z5.R((float[]) plain.b);
                    ((long[]) plain.c)[plain.a & 4095] = this.c;
                    ((float[][]) plain.d)[plain.a & 4095] = (float[]) plain.b;
                    plain.a = plain.a + 1;
                }
            }
            this.d = this.c;
            this.b = 0;
        }
        this.c = event.timestamp;
        if (this.b < this.a.length) {
            this.a[this.b++] = Arrays.copyOf(event.values, 7);
        }
    }

    // One value for the head (inline in the original, inside the lock on head).
    private static void addToHead(u head, float[] value, float step) {
        float gx = value[4];
        float gy = value[5];
        float gz = value[6];
        head.k[0] += (double) gx;
        head.k[1] += (double) gy;
        head.k[2] += (double) gz;
        head.k[3] += (double) (gz * gz + (gy * gy + gx * gx));
        head.l = head.l + 1;
        // Every 400 values: if the headset is at rest, move the gyroscope error 20 percent to the mean.
        if (head.l == 400) {
            double count = (double) head.l;
            double mx = head.k[0] / count;
            double my = head.k[1] / count;
            double mz = head.k[2] / count;
            double spread = head.k[3] / count - mx * mx - my * my - mz * mz;
            double away = Math.sqrt(Math.pow(mx - (double) head.b[0], 2.0)
                + Math.pow(my - (double) head.b[1], 2.0) + Math.pow(mz - (double) head.b[2], 2.0));
            if (spread < 4.0E-5 && away < 0.02) {
                head.b[0] = (float) ((mx - (double) head.b[0]) * 0.2 + (double) head.b[0]);
                head.b[1] = (float) ((my - (double) head.b[1]) * 0.2 + (double) head.b[1]);
                head.b[2] = (float) ((mz - (double) head.b[2]) * 0.2 + (double) head.b[2]);
            }
            Arrays.fill(head.k, 0.0);
            head.l = 0;
        }
        float[] turn = z5.Q(head.a, gx - head.b[0], gy - head.b[1], gz - head.b[2]);
        float[] pull = z5.Q(head.a, value[1], value[2], value[3]);
        double force = Math.sqrt((double) (pull[2] * pull[2] + (pull[1] * pull[1] + pull[0] * pull[0])));
        if (force < 1.0) {
            return;
        }
        if (head.c == null) {
            float x = (float) ((double) pull[0] / force);
            float[] start = {(float) (-((double) pull[2] / force)), 0.0f, x,
                (float) ((double) pull[1] / force + 1.0)};
            z5.R(start);
            head.c = start;
            head.d = x;
            head.e = (float) ((double) pull[1] / force);
            head.f = (float) ((double) pull[2] / force);
        }
        head.c = z5.E(head.c, z5.o(turn[0] * step, turn[1] * step, turn[2] * step));
        float part = Math.min(1.0f, 20.0f * step);
        head.d = o.a.o(pull[0] / 9.81f, head.d, part, head.d);
        head.e = o.a.o(pull[1] / 9.81f, head.e, part, head.e);
        head.f = o.a.o(pull[2] / 9.81f, head.f, part, head.f);
        double length = Math.sqrt((double) (head.f * head.f + (head.e * head.e + head.d * head.d)));
        // Near 1 g the acceleration is gravity: turn slowly so that up fits.
        if (Math.abs(length - 1.0) < 0.08) {
            float[] up = z5.Q(z5.x(head.c), 0.0f, 1.0f, 0.0f);
            float fix = (float) ((double) step * 0.6 / length);
            head.c = z5.E(head.c, z5.o(
                (head.e * up[2] - head.f * up[1]) * fix,
                (head.f * up[0] - up[2] * head.d) * fix,
                (head.d * up[1] - head.e * up[0]) * fix));
        }
        z5.R(head.c);
        head.m = o.a.o((float) Math.sqrt((double) (turn[2] * turn[2]
            + (turn[1] * turn[1] + turn[0] * turn[0]))), head.m, part, head.m);
    }
}
