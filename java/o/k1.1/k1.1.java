package o;

import android.media.MediaPlayer;
import android.view.SurfaceView;
import android.widget.FrameLayout;

// Video size listener: 0 = menu video player, 1 = fit a SurfaceView in 1280 x 720. Suggested name: VideoSizeListener.
// The class name is o.k1; the folder has the suffix .1 because Windows ignores the letter case.
public final class k1 implements MediaPlayer.OnVideoSizeChangedListener {
    public final int a;
    public final Object b;

    // Stores the values.
    public k1(Object obj, int n) {
        this.a = n;
        this.b = obj;
    }

    // Implements the interface or base class.
    public final void onVideoSizeChanged(MediaPlayer mediaPlayer, int n, int n2) {
        switch (this.a) {
            case 0: {
                n1 on1 = (n1) this.b;
                on1.getClass();
                if (n <= 0 || n2 <= 0) {
                    return;
                }
                on1.i = n;
                on1.j = n2;
                return;
            }
            default: {
                if (n <= 0 || n2 <= 0) {
                    return;
                }
                float f = (float) n;
                float f2 = (float) n2;
                float f3 = Math.min(1280.0f / f, 720.0f / f2);
                ((SurfaceView) this.b).setLayoutParams(new FrameLayout.LayoutParams(Math.round(f * f3), Math.round(f2 * f3), 17));
                return;
            }
        }
    }
}
