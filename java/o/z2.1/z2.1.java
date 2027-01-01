package o;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewPropertyAnimator;

// Decompiled from o/z2.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Button that shrinks a little while it is pressed.
public final class z2 implements View.OnTouchListener {

    // Scales to 0.92 in 70 ms, back in 130 ms.
    public final boolean onTouch(View view, MotionEvent motionEvent) {
        ViewPropertyAnimator viewPropertyAnimator;
        long time;
        int n = motionEvent.getActionMasked();
        if (n == 0) {
            viewPropertyAnimator = view.animate().scaleX(0.92f).scaleY(0.92f);
            time = 70L;
            viewPropertyAnimator.setDuration(time).start();
        } else {
            if (n == 1 || n == 3) {
                viewPropertyAnimator = view.animate().scaleX(1.0f).scaleY(1.0f);
                time = 130L;
                viewPropertyAnimator.setDuration(time).start();
            }
        }
        return false;
    }
}
