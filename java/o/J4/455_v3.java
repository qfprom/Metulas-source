// FRAGMENT
// Gives the background mode: 2 = passthrough, 0 = environment.
// Suggested name: environmentMode.
public final int v3() {
    if (this.a1.getInt("env_mode", 0) != 2 || !this.L1) {
        return 0;
    }
    return 2;
}
