// FRAGMENT
// Starts voice input for a target, or asks for the microphone permission first.
// Suggested name: startVoiceInput.
public final void y7(String target) {
    if (!this.a1.getBoolean("voice_commands", true)) {
        this.U6("Voice Commands are turned off in Accessibility \u203a Mobility");
        return;
    }
    if (this.X0.checkSelfPermission("android.permission.RECORD_AUDIO") == 0) {
        this.X6 = target;
        this.Y0.f(0.8f, "kb_transcribe_ding.ogg", false);
        this.X0.runOnUiThread(new r3(this, 14));
        return;
    }
    this.Y6 = target;
    J4.H5(30000L);
    this.X0.requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 203);
    this.U6("Allow Microphone permission for Voice Commands");
}
