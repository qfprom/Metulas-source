// FRAGMENT
// Returns the world scale for an app or the global one. Mode 0 is 1.0, mode 2 allows 0.1..10, other modes 0.5..2.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: worldScaleFor
public final float n3(String packageName) {
    SharedPreferences sharedPreferences = this.a1;
    String text = packageName != null && !packageName.isEmpty() && sharedPreferences.contains("vcfg_" + packageName + "_wsm") ? a.i("vcfg_", packageName, "_") : "";
    int intValue = sharedPreferences.getInt(text.isEmpty() ? "world_scale_mode" : text.concat("wsm"), 0);
    if (intValue != 0) {
        return Math.max(intValue == 2 ? 0.1f : 0.5f, Math.min(intValue == 2 ? 10.0f : 2.0f, sharedPreferences.getFloat(text.isEmpty() ? "world_scale" : text.concat("ws"), 1.0f)));
    }
    return 1.0f;
}
