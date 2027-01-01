package o;

import android.content.Context;
import android.widget.FrameLayout;
import java.util.function.Function;

// Decompiled from o/T. Names are the obfuscated ones.
// Builds the frame for the browser.
public final class T implements Function {
    public final f0 a;

    // Keeps the values for run().
    public T(f0 f0Obj) {
        this.a = f0Obj;
    }

    // Creates the frame and keeps it in f0.f.
    public final Object apply(Object object) {
        f0 f0Obj = this.a;
        f0Obj.getClass();
        FrameLayout frameLayout = new FrameLayout(((Context)object));
        f0Obj.f = frameLayout;
        return frameLayout;
    }
}
