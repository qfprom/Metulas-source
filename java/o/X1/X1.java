package o;

import android.graphics.Bitmap;
import com.stormwiwormpi.metulas.OverlayActivity;
import java.util.function.Consumer;

/** Lambdas that take one value, chosen by a. Suggested name: ResultTask. */
public final class X1 implements Consumer {
    public final int a;
    public final Object b;

    // Keeps the owner and the case number.
    public X1(Object owner, int which) {
        this.a = which;
        this.b = owner;
    }

    // 0 menu is ready for OverlayActivity, 1 and 2 send a picture (d2.k) and go on, other: new text in J4.a4.
    @Override
    public final void accept(Object value) {
        switch (this.a) {
            case 0: {
                OverlayActivity activity = (OverlayActivity) this.b;
                J4 menu = (J4) value;
                String old = activity.a.U2;
                if (activity.e != null) {
                    activity.d.removeView(activity.e);
                    activity.e = null;
                }
                activity.a = menu;
                menu.P5(new i(activity, menu, old, 8));
                return;
            }
            case 1:
                d2.k(0, (Bitmap) value);
                ((h) this.b).run();
                return;
            case 2:
                d2.k(1, (Bitmap) value);
                ((Runnable) this.b).run();
                return;
            default: {
                J4 menu = (J4) this.b;
                menu.a4 = (String) value;
                menu.U3.c();
                int[] panels = J4.L9;
                for (int n = 0; n < 3; n++) {
                    menu.R4(panels[n]);
                }
            }
        }
    }
}
