// FRAGMENT
// Stores the microphone mute state and passes it to the capture, party and voice services.
// Suggested name: setMicMuted
public final void M6(boolean muted) {
    a1.edit().putBoolean("mic_muted", muted).apply();
    CaptureService.z = muted;
    PartyService.e(X0, muted);
    T4 social = d1;
    if (social != null) {
        social.N = muted;
        PartyService.g(social.a);
    }
}
