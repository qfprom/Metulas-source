package o;

import android.media.MediaPlayer;
import android.os.SystemClock;

/**
 * Prepared callback of the media player. Suggested name: PlayerPrepared. a=player, b=load number.
 */
public final class l1 implements MediaPlayer.OnPreparedListener {
    public final n1 a;
    public final int b;

    // Stores the captured values.
    public l1(n1 player, int generation) {
        this.a = player;
        this.b = generation;
    }

    // Starts the video when it is still the newest load. Suggested name: onPrepared.
    public final void onPrepared(MediaPlayer mediaPlayer) {
        n1 player = this.a;
        int generation = this.b;
        synchronized (player) {
            if (generation != player.c) {
                return;
            }
        }
        player.k = mediaPlayer.getDuration();
        player.x = false;
        player.w = false;
        mediaPlayer.start();
        player.g = SystemClock.uptimeMillis();
        player.f = true;
        player.j(generation);
    }
}
