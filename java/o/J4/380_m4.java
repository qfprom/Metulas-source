// FRAGMENT
// Tells if the clock uses 24 hours. Suggested name: is24Hour
public final boolean m4() {
    SharedPreferences prefs = this.a1;
    Activity activity = this.X0;
    if (prefs.getBoolean("auto_24hour", true)) {
        return DateFormat.is24HourFormat(activity);
    }
    if (prefs.contains("clock24")) {
        return prefs.getBoolean("clock24", false);
    }
    return DateFormat.is24HourFormat(activity);
}
