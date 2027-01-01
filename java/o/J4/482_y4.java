// FRAGMENT
// True when the microphone is muted by pref "mic_muted", by the party mute (f7) or by Android.
// Suggested name: isMicMuted
public final boolean y4() {
    if (this.a1.getBoolean("mic_muted", false) || this.f7) {
        return true;
    }
    try {
        AudioManager audio = (AudioManager) this.X0.getSystemService("audio");
        if (audio != null && audio.isMicrophoneMute()) {
            return true;
        }
    } catch (Throwable ignored) {
    }
    return false;
}
