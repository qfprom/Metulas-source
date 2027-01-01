// FRAGMENT
// Number of the controller model for the current theme. v1 and v17 use pref "ctrl_model_q1", the others "ctrl_model".
// Suggested name: getControllerModel
public final int Q0() {
    P2 p2_ = this.g5;
    if (p2_ != null && p2_.b == 1) {
        return 0;
    }
    SharedPreferences prefs = this.a1;
    if (this.x4()) {
        // LEFT OUT: Steam (returned 6 when pref "steam_ctrl" (default 0) is 1, else 7)
    }
    if (this.u4()) {
        // LEFT OUT: Rift (returned 4)
    }
    if (this.z4() || this.A4()) {
        return prefs != null ? prefs.getInt("ctrl_model_q1", 1) : 1;
    }
    return prefs != null ? prefs.getInt("ctrl_model", 0) : 0;
}
