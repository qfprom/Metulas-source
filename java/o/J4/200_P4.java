// FRAGMENT
// Loads the saved settings of the SteamVR menu. Called for every menu version.
// Suggested name: loadSteamSettings.
public final void P4() {
    SharedPreferences prefs = this.a1;
    this.t0 = prefs.getInt("steam_env_idx", 11);
    this.m0 = prefs.getBoolean("st_perf_overlay", false);
    this.n0 = prefs.getBoolean("st_motion_smooth", false);
    this.o0 = prefs.getBoolean("st_fade_grid", true);
    this.p0 = prefs.getBoolean("st_supersample", true);
    this.q0 = prefs.getBoolean("st_custom_res", false);
    this.r0 = prefs.getInt("st_overlay_qual", 0);
    this.s0 = prefs.getBoolean("st_legacy_reproj", false);
}
