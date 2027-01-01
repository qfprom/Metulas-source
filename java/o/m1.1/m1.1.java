package o;

import android.media.MediaPlayer;
import android.os.SystemClock;

/** End of a film in n1. Suggested name: FilmEnded. */
public final class m1 implements MediaPlayer.OnCompletionListener {
    public final n1 a;
    public final int b;

    // Keeps the player and the number of this playback.
    public m1(n1 player, int number) {
        this.a = player;
        this.b = number;
    }

    // Marks the end (d) and its time (h), unless another playback (n1.c) has started.
    @Override
    public final void onCompletion(MediaPlayer media) {
        n1 player = this.a;
        synchronized (player) {
            if (this.b != player.c) {
                return;
            }
        }
        player.h = SystemClock.uptimeMillis();
        player.d = true;
    }
}
