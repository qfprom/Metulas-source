package o;

import android.media.SoundPool;
import android.os.SystemClock;

/** A sound of V4 has been loaded. Suggested name: SoundLoaded. */
public final class U4 implements SoundPool.OnLoadCompleteListener {
    public final V4 a;

    // Keeps the sounds.
    public U4(V4 sounds) {
        this.a = sounds;
    }

    // Notes success in V4.l and plays the sound if it was asked for (V4.t) less than 350 ms ago (V4.u).
    @Override
    public final void onLoadComplete(SoundPool pool, int sound, int status) {
        V4 sounds = this.a;
        boolean play;
        synchronized (sounds.l) {
            sounds.l.put(Integer.valueOf(sound), Boolean.valueOf(status == 0));
            play = status == 0 && sound == sounds.t && SystemClock.uptimeMillis() - sounds.u < 350L;
            if (sound == sounds.t) {
                sounds.t = 0;
            }
        }
        if (play) {
            pool.play(sound, sounds.v, sounds.w, 1, 0, 1.0f);
        }
    }
}
