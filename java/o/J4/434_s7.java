// FRAGMENT
// Sets the time until the headset sleeps and picks the nearest entry of Q9. 0 or less means 14400 s.
// Suggested name: setAutoSleep.
public final void s7(int seconds) {
    int effective = seconds > 0 ? seconds : 14400;
    int i = 1;
    int nearest = 0;
    while (i < 5) {
        if (Math.abs(J4.Q9[i] - effective) < Math.abs(J4.Q9[nearest] - effective)) {
            nearest = i;
        }
        i++;
    }
    this.a1.edit().putInt("auto_sleep", nearest).putInt("sleep_sec", seconds).apply();
    Activity activity = this.X0;
    try {
        if (Settings.System.canWrite(activity)) {
            Settings.System.putInt(activity.getContentResolver(), "screen_off_timeout", effective * 1000);
            return;
        }
    } catch (Throwable ex) {
    }
    this.U6("Allow \"Modify system settings\" so Metulas can change when the headset sleeps.");
    this.y5("android.settings.action.MANAGE_WRITE_SETTINGS");
}
