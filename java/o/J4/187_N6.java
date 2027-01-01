// FRAGMENT
// Saves a boolean setting, refreshes the sound switches and redraws.
// Suggested name: setBooleanSetting.
public final void N6(String key, boolean value) {
    SharedPreferences prefs = this.a1;
    prefs.edit().putBoolean(key, value).apply();
    V4 audio = this.Y0;
    audio.m = prefs.getBoolean("sounds", true);
    audio.n = prefs.getBoolean("hover_sounds", true);
    this.R4(this.N3);
}
