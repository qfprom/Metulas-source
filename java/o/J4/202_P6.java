// FRAGMENT
// Switch of a settings row. Keys with $ are special, all others are stored as a boolean and then applied by R5.
// Suggested name: setSwitch
public final void P6(String key, boolean on) {
    key.getClass();
    switch (key) {
        case "$autostart":
            if (Settings.canDrawOverlays(this.X0)) {
                this.N6("autostart", on);
                return;
            }
            this.y5("android.settings.action.MANAGE_OVERLAY_PERMISSION");
            return;
        case "$clock24":
            this.a1.edit().putBoolean("auto_24hour", false).putBoolean("clock24", on).apply();
            this.R4(1);
            this.R4(this.N3);
            return;
        case "$pt":
            this.a8();
            return;
        case "no_boundary": // not in the original
            this.i5.setRemoved(on);
            this.R4(this.N3);
            return;
        case "$dnd":
            this.N6("sounds", on ^ true);
            return;
        default:
            this.N6(key, on);
            this.R5(key);
            return;
    }
}
