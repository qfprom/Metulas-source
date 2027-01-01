package o;

import android.media.MediaPlayer;

// Decompiled from o/p1.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Starts a player when it is ready.
public final class p1 implements MediaPlayer.OnPreparedListener {

    // Starts the player.
    public final void onPrepared(MediaPlayer mediaPlayer) {
        mediaPlayer.start();
    }
}
