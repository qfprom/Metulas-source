// FRAGMENT
// Starts the photo countdown. Suggested name: startPhotoCountdown. Q3: state, T3: start time, R3: last shown number.
public final void P7() {
    if (this.Q3 == 0) {
        this.Q3 = 1;
        this.T3 = this.F1;
        this.R3 = -1;
        this.Y0.f(0.8f, "camera_focus.ogg", false);
    }
}
