package o;

import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;
import java.util.function.BooleanSupplier;

/**
 * Switch states of the phone settings. Suggested name: PhoneSwitchState. a=which switch, b=settings page.
 */
public final class r2 implements BooleanSupplier {
    public final int a;
    public final Object b;

    // Stores the captured values.
    public r2(Object owner, int which) {
        this.a = which;
        this.b = owner;
    }

    // Returns the state of switch a. Suggested name: getAsBoolean.
    public final boolean getAsBoolean() {
        switch (this.a) {
            case 0:
                return ((J2) this.b).a.j;
            case 1:
                return ((J2) this.b).a.r;
            case 2: {
                MainActivity activity = ((J2) this.b).a;
                if (activity.U == null) {
                    activity.U = new f6(activity);
                }
                return activity.U.b.getBoolean("app_windows", true) && WindowLink.f();
            }
            case 3:
                return ((J2) this.b).a.i;
            case 4:
                return ((J2) this.b).a.h;
            case 5:
                return ((J2) this.b).a.e;
            case 6:
                return ((J2) this.b).a.k;
            default:
                return ((f6) this.b).d == null;
        }
    }
}
