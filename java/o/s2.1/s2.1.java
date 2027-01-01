package o;

import com.stormwiwormpi.metulas.MainActivity;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Slider values of the menu J2: even cases give the position 0..1 (Float), odd cases the text. a = case, b = J2.
 * MainActivity: H = factor 0.4..2.2, D = factor 0.65..1.3, A = 52..76 mm, B = 0..0.35, E = -0.15..0.15.
 * J2.B = 0.35..1. UNSURE: names of the sliders; A is the eye distance.
 */
public final class s2 implements Supplier {
    public final int a;
    public final J2 b;

    public s2(J2 menu, int which) {
        this.a = which;
        this.b = menu;
    }

    // Value for the chosen case. o.a.e(x, y) = x + y.
    @Override
    public final Object get() {
        MainActivity activity = this.b.a;
        switch (this.a) {
            case 0:
                return (activity.H - 0.4f) / 1.8f;
            case 1:
                return String.format(Locale.US, "%.1f\u00d7", activity.H);
            case 2:
                return (this.b.B - 0.35f) / 0.65f;
            case 3:
                return o.a.e(Math.round(this.b.B * 100.0f), "%");
            case 4:
                return (activity.D - 0.65f) / 0.65f;
            case 5:
                return o.a.e(Math.round(activity.D * 100.0f), "%");
            case 6:
                return (activity.A - 52.0f) / 24.0f;
            case 7:
                return o.a.e(Math.round(activity.A), " mm");
            case 8:
                return activity.B / 0.35f;
            case 9:
                return o.a.e(Math.round(activity.B * 100.0f), "%");
            case 10:
                return (activity.E + 0.15f) / 0.3f;
            default:
                return String.format(Locale.US, "%+d%%", Math.round(activity.E * 100.0f));
        }
    }
}
