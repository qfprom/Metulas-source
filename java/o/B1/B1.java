package o;

import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.OverlayActivity;
import java.util.function.Consumer;

// Takes over a newly built shell (J4) in the main activity, for a change of the menu version. Suggested name: ShellSwapper.
public final class B1 implements Consumer {
    public final MainActivity a;
    public final J4 b;

    // Constructor: stores the values.
    public B1(MainActivity activity, J4 oldShell) {
        this.a = activity;
        this.b = oldShell;
    }

    // Puts the new shell into the activity, queues the change and moves the open overlay activity to it.
    public final void accept(Object newShell) {
        MainActivity mainActivity = this.a;
        J4 j4 = this.b;
        J4 j42 = (J4) newShell;
        mainActivity.a = j42;
        mainActivity.V.add(new i(mainActivity, j4, j42, 6));
        OverlayActivity overlayActivity = j4.W2;
        if (overlayActivity == null) {
            return;
        }
        String text = overlayActivity.a.U2;
        g5 theg5 = overlayActivity.e;
        if (theg5 != null) {
            overlayActivity.d.removeView(theg5);
            overlayActivity.e = null;
        }
        overlayActivity.a = j42;
        j42.P5(new i(overlayActivity, j42, text, 8));
    }
}
