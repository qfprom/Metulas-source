package o;

import android.media.MediaPlayer;

// Starts a video as soon as the player is ready.
public final /* synthetic */ class I1 implements MediaPlayer.OnPreparedListener {
    public final /* synthetic */ L1 a;
    public final /* synthetic */ F3 b;

    // Stores the surface callback and the "state changed" callback.
    public /* synthetic */ I1(L1 owner, F3 changed) {
        this.a = owner;
        this.b = changed;
    }

    // Stores the duration, marks the video as prepared and playing, starts it.
    @Override
    public final void onPrepared(MediaPlayer player) {
        L1 owner = this.a;
        owner.d.f = player.getDuration();
        owner.d.e = true;
        player.start();
        owner.d.c = true;
        this.b.run();
    }
}
