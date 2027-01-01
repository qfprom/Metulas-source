// FRAGMENT
// Returns the current time, with the manual offset when automatic time is off.
// Suggested name: menuTime
public final Date j3() {
    SharedPreferences sharedPreferences = this.a1;
    long time = sharedPreferences.getBoolean("auto_time", true) ? 0L : sharedPreferences.getLong("manual_time_offset_ms", 0L);
    return new Date(System.currentTimeMillis() + time);
}
