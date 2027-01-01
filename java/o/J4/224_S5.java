// FRAGMENT
// State of a settings toggle; "$..." keys are computed, the others are preferences (default "1" means on).
// Suggested name: getToggleState
public final boolean S5(String key, String defaultText) {
    SharedPreferences prefs = a1;
    switch (key) {
        case "$autostart":
            if (!Settings.canDrawOverlays(X0) || !prefs.getBoolean("autostart", false)) {
                return false;
            }
            return true;
        case "$clock24":
            return m4();
        case "$pt":
            if (v3() != 2) {
                return false;
            }
            return true;
        case "$dnd":
            return !prefs.getBoolean("sounds", true);
        default:
            return prefs.getBoolean(key, "1".equals(defaultText));
    }
}
