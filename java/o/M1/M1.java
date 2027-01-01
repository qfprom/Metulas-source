package o;

import android.app.Activity;
import android.media.MediaPlayer;
import java.io.File;

/** Video player on a surface of 1280 x 720 (U1). Suggested name: VideoPlayer. */
public final class M1 {
    public final U1 a;
    public MediaPlayer b;
    public volatile boolean c;                   // playing
    public volatile boolean d;                   // UNSURE: set outside this class
    public volatile boolean e;                   // ready
    public volatile int f;                       // UNSURE: set outside this class

    // Makes the surface; O case 16 runs H1, which opens the file. onFrame runs for new pictures.
    public M1(Activity activity, File file, F3 onFrame) {
        this.a = new U1(activity, 1280, 720, onFrame);
        activity.runOnUiThread(new O(this.a, new H1(this, file, onFrame), 16));
    }
}
