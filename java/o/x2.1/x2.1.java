package o;

import android.view.View;

// Click with a short vibration. The smali folder is o/x2.1; the class is o.x2.
public final class x2 implements View.OnClickListener {
    public final int a;      // synthetic: which lambda
    public final Runnable b; // synthetic

    public x2(Runnable b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Vibrates (3 keyboard tap, 1 virtual key), then runs the action. (onClick)
    public final void onClick(View view) {
        switch (this.a) {
            case 0:
                view.performHapticFeedback(3);
                this.b.run();
                return;
            default:
                view.performHapticFeedback(1);
                this.b.run();
                return;
        }
    }
}
