// FRAGMENT
// Render resolution scale (0.2 to 2.0) of an app: own value vcfg_<package>_res, else the global one if it is on. Suggested name: resolutionScale.
public final float k3(String packageName) {
    SharedPreferences prefs = this.a1;
    String key;
    if (packageName == null || packageName.isEmpty() || !prefs.contains("vcfg_" + packageName + "_res")) {
        if (!this.q0 && !prefs.getBoolean("st_custom_res", false)) {
            return 1.0f;
        }
        key = "st_res_scale";
    } else {
        key = "vcfg_" + packageName + "_res";
    }
    return Math.max(0.2f, Math.min(2.0f, prefs.getFloat(key, 1.0f)));
}
