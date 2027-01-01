// FRAGMENT
// Media volume from 0 to 1.
// Suggested name: volume
public final float o8() {
    AudioManager audio = b1;
    int maxVolume = audio.getStreamMaxVolume(3);
    if (maxVolume > 0) {
        return (float) audio.getStreamVolume(3) / (float) maxVolume;
    }
    return 0.0f;
}
