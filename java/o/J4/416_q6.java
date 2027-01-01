// FRAGMENT
// Asks for the microphone permission (RECORD_AUDIO) through the overlay activity or the main activity. Suggested name: requestMicPermission.
public final void q6() {
    OverlayActivity overlay = this.W2;
    if (overlay == null) {
        Activity activity = this.X0;
        if ((activity instanceof MainActivity)) {
            MainActivity main = (MainActivity) activity;
            main.getClass();
            main.runOnUiThread(new v1(main, 9));
        }
    } else {
        overlay.runOnUiThread(new W1(overlay, 4));
    }
}
