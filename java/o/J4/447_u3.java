// FRAGMENT
// Returns the index of the home environment. Home 1.0, Rift and SteamVR have their own.
// Suggested name: homeEnvIndex
public final int u3() {
    if (q4()) {
        // LEFT OUT: Home 1.0 (returns its own index here)
    }
    if (u4()) {
        // LEFT OUT: Rift (returns its own index here)
    }
    if (x4()) {
        // LEFT OUT: Steam (returns its own index here)
    }
    String homeEnv = this.a1.getString("home_env", "desert");
    for (int i = 0; i < s3(); i++) {
        if ((i < 7 || i >= 12) && t3(i).equals(homeEnv)) { // LEFT OUT: the homes 7 to 11
            return i;
        }
    }
    return 1;
}
