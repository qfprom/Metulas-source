package o;

import android.media.MediaPlayer;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.io.File;

// Surface callback of the video viewer: makes the player when the surface is there.
// Suggested name: VideoSurfaceCallback.
public final class L1 implements SurfaceHolder.Callback {
    public final /* synthetic */ File a;
    public final /* synthetic */ SurfaceView b;
    public final /* synthetic */ F3 c;
    public final /* synthetic */ M1 d;

    // Stores player state, file, view and "state changed" callback.
    public L1(M1 state, File file, SurfaceView view, F3 changed) {
        this.a = file;
        this.b = view;
        this.c = changed;
        this.d = state;
    }

    // Does nothing.
    @Override
    public final void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    // Makes the player for the file and prepares it; on an error sets M1.d and calls back.
    @Override
    public final void surfaceCreated(SurfaceHolder holder) {
        try {
            this.d.b = new MediaPlayer();
            this.d.b.setDataSource(this.a.getPath());
            this.d.b.setDisplay(holder);
            this.d.b.setOnVideoSizeChangedListener(new k1(this.b, 1));
            this.d.b.setOnPreparedListener(new I1(this, this.c));
            this.d.b.setOnCompletionListener(new J1(this, this.c));
            this.d.b.setOnErrorListener(new K1(this, this.c));
            this.d.b.prepareAsync();
        } catch (Exception e) {
            this.d.d = true;
            this.c.run();
        }
    }

    // Does nothing.
    @Override
    public final void surfaceDestroyed(SurfaceHolder holder) {
    }
}
