// FRAGMENT
// Returns the field of view scale (0.6..1.5) for an app, or the global one.
// Suggested name: fovScaleFor
public final float i3(String packageName) {
    SharedPreferences sharedPreferences = this.a1;
    return Math.max(0.6f, Math.min(1.5f, sharedPreferences.getFloat(packageName != null && !packageName.isEmpty() && sharedPreferences.contains("vcfg_" + packageName + "_fov") ? "vcfg_" + packageName + "_fov" : "st_fov_scale", 1.0f)));
}
