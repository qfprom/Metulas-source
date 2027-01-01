// FRAGMENT
// Sets the media volume (0 to 1) and plays a tick at most once every 280 ms.
// Suggested name: setVolume.
public final void Q6(float level) {
    AudioManager audio = this.b1;
    int volume = Math.round(level * (float) audio.getStreamMaxVolume(3));
    if (volume > 0) {
        try {
            audio.adjustStreamVolume(3, 100, 0);
        } catch (Throwable ignored) {
        }
    }
    if (volume != audio.getStreamVolume(3)) {
        audio.setStreamVolume(3, volume, 0);
        long now = SystemClock.uptimeMillis();
        if (now - this.I0 > 280L) {
            this.I0 = now;
            String sound = this.x4() ? "steam_volume" : "sfx_scroll.ogg";
            this.Y0.f(this.x4() ? 0.55f : 0.28f, sound, true);
        }
    }
}
