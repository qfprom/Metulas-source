package o;

import com.stormwiwormpi.metulas.MainActivity;
import java.util.function.IntConsumer;

/** Choices in the menu J2. a = case, b = J2 (a = MainActivity). */
public final class p2 implements IntConsumer {
    public final int a;
    public final J2 b;

    public p2(J2 menu, int which) {
        this.a = which;
        this.b = menu;
    }

    // Runs the chosen case with the chosen number. UNSURE: meaning of MainActivity f and g.
    @Override
    public final void accept(int choice) {
        MainActivity activity = this.b.a;
        switch (this.a) {
            case 0:
                activity.u();
                return;
            case 1:
                activity.v();
                return;
            case 2:
                activity.s();
                return;
            case 3:
                activity.g = choice == 0;
                if (activity.f) {
                    activity.h(true, activity.g);
                } else {
                    this.b.m();
                }
                return;
            case 4:
                activity.q();
                return;
            default:
                if (choice == 2) {
                    choice = activity.g ? 2 : 3;
                }
                activity.n(choice);
        }
    }
}
