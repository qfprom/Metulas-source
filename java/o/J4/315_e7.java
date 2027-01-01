// FRAGMENT
// State for the Steam settings page as JSON: brightness, refresh rate, render scale. Only the Steam menu uses these keys.
// Suggested name: videoSettingsJson
public final JSONObject e7() throws org.json.JSONException {
    SharedPreferences prefs = this.a1;
    boolean manual = this.q0 || prefs.getBoolean("st_custom_res", false);
    return (new JSONObject()).put("brightness", l5.l((double) this.N3())).put("rate", (double) J4.O9[a.b(prefs, "refresh_rate", 0, 4, 0)]).put("rates", new JSONArray("[72,80,90,120]")).put("manual", manual).put("scale", l5.l(manual ? (double) Math.max(0.2f, Math.min(2.0f, prefs.getFloat("st_res_scale", 1.0f))) : 1.0)).put("w", 2064).put("h", 2208).put("perf", prefs.getBoolean("st_perf_overlay", false)).put("smooth", prefs.getBoolean("st_motion_smooth", false));
}
