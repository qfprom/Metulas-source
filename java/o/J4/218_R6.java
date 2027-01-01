// FRAGMENT
// Saves the world scale, global and for the running game if there is one. Mode 0 means exactly 1.0.
// Suggested name: setWorldScale
public final void R6(float scale) {
    String gamePrefix = this.D5("wsm");
    SharedPreferences.Editor editor = this.a1.edit();
    int mode = 1;
    if (gamePrefix != null) {
        editor.putFloat(gamePrefix.concat("ws"), scale).putInt(gamePrefix.concat("wsm"), 1);
    }
    SharedPreferences.Editor editor2 = editor.putFloat("world_scale", scale);
    if (Math.abs(scale - 1.0f) < 0.01f) {
        mode = 0;
    }
    editor2.putInt("world_scale_mode", mode).apply();
    this.R4(this.N3);
}
