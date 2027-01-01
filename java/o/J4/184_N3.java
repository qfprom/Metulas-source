// FRAGMENT
// Returns the screen brightness from 0.02 to 1, or the saved value if the system setting is not readable.
// Suggested name: getBrightness.
public final float N3() {
    try {
        int value = Settings.System.getInt(this.X0.getContentResolver(), "screen_brightness", -1);
        if (value >= 0) {
            return Math.max(0.02f, Math.min(1.0f, (float) value / 255.0f));
        }
    } catch (Throwable ignored) {
    }
    return this.a1.getFloat("brightness", 1.0f);
}
