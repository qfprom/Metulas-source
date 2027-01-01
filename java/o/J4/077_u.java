// FRAGMENT
// Resets the field of view scale to 1.0, for the running app too if it has its own value. Suggested name: resetFov.
public static void u(J4 self, float unusedValue) {
    self.getClass();
    float rounded = (float) Math.round((unusedValue * 0.9f + 0.6f) * 100.0f) / 100.0f;
    float scale = Math.abs(rounded - 1.0f) < 0.025f ? 1.0f : rounded;
    String appPrefix = self.D5("fov");
    SharedPreferences.Editor editor = self.a1.edit();
    if (appPrefix != null) {
        editor.putFloat(appPrefix.concat("fov"), scale);
    }
    editor.putFloat("st_fov_scale", scale).apply();
    self.R4(self.N3);
}
