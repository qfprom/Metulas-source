package o;

import android.content.Context;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.FrameLayout;
import java.io.File;
import java.util.function.Function;

// Decompiled from o/H1. Names are the obfuscated ones.
// Builds the view of the video player.
public final class H1 implements Function {
    public final M1 a;
    public final File b;
    public final F3 c;

    // Keeps the values for run().
    public H1(M1 m1Obj, File file, F3 f3Obj) {
        this.a = m1Obj;
        this.b = file;
        this.c = f3Obj;
    }

    // Black frame with a 1280 x 720 surface in the middle.
    public final Object apply(Object object) {
        Context context = (Context)object;
        M1 m1Obj = this.a;
        m1Obj.getClass();
        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(-0x1000000);
        SurfaceView surfaceView = new SurfaceView(context);
        frameLayout.addView(surfaceView, new FrameLayout.LayoutParams(1280, 720, 17));
        SurfaceHolder surfaceHolder = surfaceView.getHolder();
        F3 f3Obj = this.c;
        File file = this.b;
        surfaceHolder.addCallback(new L1(m1Obj, file, surfaceView, f3Obj));
        return frameLayout;
    }
}
