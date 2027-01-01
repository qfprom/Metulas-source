package o;

import android.view.MotionEvent;
import android.view.View;
import com.stormwiwormpi.metulas.MainActivity;

// Touch on the phone screen. The smali folder is o/y1.1; the class is o.y1.
public final class y1 implements View.OnTouchListener {
    public final MainActivity a; // synthetic

    public y1(MainActivity a) { // synthetic
        this.a = a;
    }

    // Calls MainActivity.c. (onTouch)
    public final boolean onTouch(View view, MotionEvent event) {
        return MainActivity.c(this.a, view, event);
    }
}
