package o;

import android.webkit.ValueCallback;
import java.util.ArrayList;

// LEFT OUT in use: only the Steam page (v5) asks for this value. Passes the answer of the page on.
public final /* synthetic */ class w5 implements ValueCallback {
    public final /* synthetic */ y5 a;
    public final /* synthetic */ int b;
    public final /* synthetic */ ArrayList c;

    // Stores key navigation, direction and the list of targets.
    public /* synthetic */ w5(y5 navigation, int direction, ArrayList targets) {
        this.a = navigation;
        this.b = direction;
        this.c = targets;
    }

    // Posts g0 (job 4) with the answer to the menu thread.
    @Override
    public final void onReceiveValue(Object value) {
        this.a.a.P5(new g0(this.a, this.b, (String) value, this.c, 4));
    }
}
