// FRAGMENT
// Starts the video recording service and redraws the dock and the three windows.
// Suggested name: startRecording. Class, not J4 field: o.J4.
public final void w7() {
    CaptureService.D = new p3(this, 0);
    Intent intent = new Intent(this.X0, CaptureService.class).setAction("com.stormwiwormpi.metulas.REC_START").putExtra("code", CaptureService.B).putExtra("data", CaptureService.C);
    this.X0.startForegroundService(intent);
    this.Y0.f(1.0f, "VideoRecord.ogg", false);
    this.R4(1);
    for (int i = 0; i < 3; i++) {
        this.R4(J4.L9[i]);
    }
}
