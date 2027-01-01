package o;

import android.hardware.display.DisplayManager;
import com.stormwiwormpi.metulas.MainActivity;

// Display listener of the main activity. Suggested name: MainDisplayListener.
public final class D1 implements DisplayManager.DisplayListener {
    public final /* synthetic */ MainActivity a;

    // Stores the activity.
    public D1(MainActivity activity) {
        this.a = activity;
    }

    // Does nothing.
    @Override
    public final void onDisplayAdded(int displayId) {
    }

    // Lets the activity react to a changed display (for example another refresh rate).
    @Override
    public final void onDisplayChanged(int displayId) {
        this.a.o();
    }

    // Does nothing.
    @Override
    public final void onDisplayRemoved(int displayId) {
    }
}
