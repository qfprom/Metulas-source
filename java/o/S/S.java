package o;

import android.widget.FrameLayout;
import com.stormwiwormpi.metulas.MainActivity;
import java.util.Iterator;

// Size change: 0 = resize all browser tabs, other = J4.K7(width, height).
public final /* synthetic */ class S implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ int b;
    public final /* synthetic */ int c;
    public final /* synthetic */ Object d;

    // Stores target, two numbers and action.
    public /* synthetic */ S(Object target, int first, int second, int action) {
        this.a = action;
        this.d = target;
        this.b = first;
        this.c = second;
    }

    // Runs the action.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                f0 browser = (f0) this.d;
                Iterator tabs = browser.i.iterator();
                while (tabs.hasNext()) {
                    c0 tab = (c0) tabs.next();
                    if (tab.a != null && !browser.m) {
                        tab.a.setLayoutParams(new FrameLayout.LayoutParams(this.b, this.c));
                    }
                }
                return;
            }
            default:
                ((MainActivity) this.d).a.K7(this.b, this.c);
                return;
        }
    }
}
