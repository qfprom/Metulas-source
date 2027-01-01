// FRAGMENT
// Toggles passthrough as the home environment (env_mode 2) and redraws.
// Suggested name: togglePassthroughHome
public final void a8() {
    if (this.L1) {
        int n1 = v3() == 2 ? 0 : 2;
        SharedPreferences sharedPreferences = this.a1;
        sharedPreferences.edit().putInt("env_mode", n1).apply();
        this.Y0.g("sv_select.ogg");
        if (n1 == 2 && C4() && sharedPreferences.getBoolean("boundaryless_mr", true)) {
            U6("Boundary disabled for Mixed Reality");
        }
        R4(this.N3);
    } else {
        U6("Passthrough isn't available right now.");
    }
}
