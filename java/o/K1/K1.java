package o;

import android.media.MediaPlayer;

/** Error of a film in L1. Suggested name: FilmError. */
public final class K1 implements MediaPlayer.OnErrorListener {
    public final L1 a;
    public final F3 b;

    // Keeps the player and what to run after it.
    public K1(L1 player, F3 after) {
        this.a = player;
        this.b = after;
    }

    // Marks the end (L1.d.d) and goes on.
    @Override
    public final boolean onError(MediaPlayer media, int what, int extra) {
        this.a.d.d = true;
        this.b.run();
        return true;
    }
}
