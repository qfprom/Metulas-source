package o;

import android.graphics.SurfaceTexture;
import com.stormwiwormpi.metulas.MainActivity;

// Marks that a surface texture has a new picture. The smali folder is o/h1.1; the class is o.h1.
public final class h1 implements SurfaceTexture.OnFrameAvailableListener {
    public final int a;    // synthetic: which lambda
    public final Object b; // synthetic

    public h1(Object b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Sets the flag of the owner. (onFrameAvailable)
    public final void onFrameAvailable(SurfaceTexture texture) {
        switch (this.a) {
            case 0: // video on a GPU layer
                ((n1) this.b).w = true;
                return;
            case 1: // phone camera
                ((MainActivity) this.b).P = true;
                return;
            case 2: // WebXR page
                ((J4) this.b).C4 = true; // field C4
                return;
            case 3:
                // LEFT OUT: Steam (((g5) b).f = true)
                return;
            default:
                // LEFT OUT: Steam (((v5) b).f = true)
                return;
        }
    }
}
