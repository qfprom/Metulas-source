package o;

import android.app.Activity;

/**
 * Closes or restarts the activity. Suggested name: ActivityTask. a=action, b=activity.
 */
public final class Q3 implements Runnable {
    public final int a;
    public final Activity b;

    // Stores the captured values.
    public Q3(Activity activity, int action) {
        this.a = action;
        this.b = activity;
    }

    // 0: finish; other: V1.d (restart helper, see that class). Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.finish();
                return;
            default:
                V1.d(this.b);
                return;
        }
    }
}
