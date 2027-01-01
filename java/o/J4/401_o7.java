// FRAGMENT
// Stores the custom resolution switch and, if above 0, its scale. Suggested name: setCustomResolution
public final void o7(boolean enabled, float scale) {
    this.q0 = enabled;
    SharedPreferences.Editor editor = this.a1.edit().putBoolean("st_custom_res", enabled);
    if (scale > 0.0f) {
        editor.putFloat("st_res_scale", scale);
    }
    editor.apply();
}
