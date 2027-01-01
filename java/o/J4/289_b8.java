// FRAGMENT
// Record button: stops the running recording, or starts one in the way that is possible now (game capture, overlay, activity).
// Redraws the dock and the three windows at the end.
// Suggested name: toggleRecording
public final void b8() {
    if (CaptureService.y) {
        X0.startService(new Intent(X0, CaptureService.class).setAction("com.stormwiwormpi.metulas.REC_STOP"));
        Y0.f(1.0f, "VideoStop.ogg", false);
    } else if (c1.s) {
        c1.g();
        Y0.f(1.0f, "VideoStop.ogg", false);
    } else if (c1.r) {
        c1.r = false;
        Y0.f(1.0f, "VideoStop.ogg", false);
    } else if (d2.c) {
        String message;
        if (c1.e()) {
            Y0.f(1.0f, "VideoRecord.ogg", false);
            message = "Recording gameplay\u2026";
        } else {
            Y0.g("ui_select_neg_m.ogg");
            message = "Recording couldn't start.";
        }
        U6(message);
    } else if (CaptureService.A || CaptureService.B == -1 && CaptureService.C != null) {
        w7();
    } else if (W2 != null) {
        W2.h = true;
        OverlayActivity overlay = W2;
        overlay.runOnUiThread(new W1(overlay, 5));
    } else {
        Activity activity = X0;
        if (activity instanceof MainActivity) {
            ((MainActivity) activity).c = true;
            MainActivity mainActivity = (MainActivity) X0;
            mainActivity.runOnUiThread(new v1(mainActivity, 17));
        }
    }
    R4(1);
    for (int index = 0; index < 3; index++) {
        R4(L9[index]);
    }
}
