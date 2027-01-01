// FRAGMENT
// Closes a running app: fades, takes the audio focus for 400 ms and tries all ways to stop the process. Suggested name: closeApp.
// U2: package of the running app, v2: last app, d6: closed packages.
public final void G0(s app) {
    if (app == null) {
        return;
    }
    if (this.W2 != null) {
        this.W2.a();
        this.Y2 = SystemClock.uptimeMillis();
        this.b3.post(new V3(this, 8));
    }
    if (app.a.equals(this.U2) || this.U2 != null) {
        this.e8(900L, 280L);
    }
    this.d6.add(app.a);
    if (app.a.equals(this.v2)) {
        this.v2 = null;
    }
    if (app.a.equals(this.U2)) {
        this.U2 = null;
    }
    this.W4();
    ReturnService.h(this.X0);
    ReturnService.f(this.X0);
    AppCloserService.a(null, false);
    String packageName = app.a;
    try {
        AudioManager audioManager = (AudioManager) this.X0.getSystemService("audio");
        if (audioManager != null) {
            AudioFocusRequest focusRequest = new AudioFocusRequest.Builder(2).setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build()).setOnAudioFocusChangeListener(new R3()).build();
            audioManager.requestAudioFocus(focusRequest);
            this.b3.postDelayed(new O(audioManager, focusRequest, 29), 400L);
        }
    } catch (Throwable ignored) {
    }
    try {
        ActivityManager activityManager = (ActivityManager) this.X0.getSystemService("activity");
        if (activityManager != null) {
            activityManager.killBackgroundProcesses(packageName);
            try {
                activityManager.restartPackage(packageName);
            } catch (Throwable ignored) {
            }
        }
    } catch (Exception ignored) {
    }
    try {
        Method forceStop = ActivityManager.class.getMethod("forceStopPackage", new Class[]{String.class});
        forceStop.invoke(this.X0.getSystemService("activity"), new Object[]{packageName});
    } catch (Throwable ignored) {
    }
    new Thread(new b2(12, packageName, this), "metulas-kill").start();
    this.Y0.g("ui_disappear2");
    this.U6("Closed " + app.b);
    this.R4(1);
    int[] panelIds = J4.L9;
    for (int i = 0; i < 3; i++) {
        this.R4(panelIds[i]);
    }
}
