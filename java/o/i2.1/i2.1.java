package o;

import java.util.Arrays;

// One Euro filter for groups of numbers: calm when slow, direct when fast. The smali folder is o/i2.1; the class is
// o.i2. (OneEuroFilter)
public final class i2 {
    public final float[] a; // filtered values
    public final float[] b; // filtered speed
    public final float c;   // lowest cut-off frequency
    public final float d;   // how much speed raises it
    public boolean e;       // has a first value
    public float f;         // factor for the cut-off

    public i2(int count, float c, float d) {
        this.f = 1.0f;
        this.a = new float[count];
        this.b = new float[count];
        this.c = c;
        this.d = d;
    }

    // Takes new values after some seconds. Each group of numbers shares one speed. (filter)
    public final void a(float[] values, int group, float seconds) {
        float[] now = this.a;
        float[] speed = this.b;
        int count = now.length;
        if (!this.e) {
            System.arraycopy(values, 0, now, 0, count);
            Arrays.fill(speed, 0.0f);
            this.e = true;
            return;
        }
        float turn = 9.424778f * seconds; // 2 pi * 1.5 Hz
        float speedPart = turn / (turn + 1.0f);
        int start = 0;
        while (start < count) {
            int end = start + group;
            float sum = 0.0f;
            for (int n = start; n < end; n++) {
                float next = ((values[n] - now[n]) / seconds - speed[n]) * speedPart + speed[n];
                speed[n] = next;
                sum += next * next;
            }
            float cut = (this.d * (float) Math.sqrt(sum) + this.c) * this.f * 6.2831855f * seconds;
            float part = cut / (cut + 1.0f);
            for (int n = start; n < end; n++) {
                now[n] = o.a.o(values[n], now[n], part, now[n]); // (value - now) * part + now
            }
            start = end;
        }
    }
}
