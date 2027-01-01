// FRAGMENT
// Starts the recording of Metulas only, without the Android screen capture.
// Suggested name: startMenuOnlyRecording
public final void k5() {
    this.c1.r = true;
    int i = 0;
    this.Y0.f(1.0f, "VideoRecord.ogg", false);
    this.U6("Recording Metulas only (allow screen capture to record inside games).");
    this.R4(1);
    int[] panelIds = J4.L9;
    while (true) {
        if (i >= 3) {
            return;
        }
        this.R4(panelIds[i]);
        i += 1;
    }
}
