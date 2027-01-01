package o;

import android.media.MediaPlayer;

// Error of a video on GPU layer b: ends it. The smali folder is o/g1.1; the class is o.g1.
public final class g1 implements MediaPlayer.OnErrorListener {
    public final n1 a;  // synthetic
    public final int b; // synthetic

    public g1(n1 a, int b) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Calls n1.b with the number. (onError)
    public final boolean onError(MediaPlayer player, int what, int extra) {
        this.a.b(this.b);
        return true;
    }
}
