package o;

import android.media.MediaPlayer;

// End of a sound: clears the playing flag and runs the next action. Suggested name: SoundDone.
public final class J1 implements MediaPlayer.OnCompletionListener {
    public final L1 a;
    public final F3 b;

    // Constructor: stores the values.
    public J1(L1 player, F3 next) {
        this.a = player;
        this.b = next;
    }

    // Clears L1.d.c and runs the action.
    public final void onCompletion(MediaPlayer mediaPlayer) {
        F3 f3 = this.b;
        this.a.d.c = false;
        f3.run();
    }
}
