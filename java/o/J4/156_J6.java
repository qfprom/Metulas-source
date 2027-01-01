// FRAGMENT
// Sets the brightness 0.02..1 in the pref, in Android (if allowed) and in the window.
// Suggested name: setBrightness.
public final void J6(float value) {
    Activity activity = this.X0;
    float level = Math.max(0.02f, Math.min(1.0f, value));
    this.a1.edit().putFloat("brightness", level).apply();
    boolean systemSet = false;
    try {
        if (Settings.System.canWrite(activity)) {
            ContentResolver resolver = activity.getContentResolver();
            Settings.System.putInt(resolver, "screen_brightness_mode", 0);
            Settings.System.putInt(resolver, "screen_brightness", Math.max(2, Math.min(255, Math.round(255.0f * level))));
            systemSet = true;
        }
    } catch (Throwable ex) {
    }
    activity.runOnUiThread(new A3(this, systemSet, level));
    if (!systemSet && !this.m6) {
        this.m6 = true;
        this.U6("Allow Modify System Settings in Permissions to save brightness across apps");
    }
}
