// FRAGMENT
// Time zone for the clock: the one of the headset, or the chosen entry of ea.
// Suggested name: clockTimeZone
public final TimeZone l3() {
    SharedPreferences prefs = a1;
    if (prefs.getBoolean("auto_zone", true)) {
        return TimeZone.getDefault();
    }
    int zoneIndex = prefs.getInt("tz_idx", 0);
    if (zoneIndex <= 0 || zoneIndex >= ea.length || ea[zoneIndex].isEmpty()) {
        return TimeZone.getDefault();
    }
    return TimeZone.getTimeZone(ea[zoneIndex]);
}
