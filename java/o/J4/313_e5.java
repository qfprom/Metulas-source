// FRAGMENT
// Returns whether the Steam home is ready and neither h5 nor the welcome panel is active.
// Suggested name: isSteamHomeUsable.
public final boolean e5() {
    return this.D7() && !this.h5.a() && !this.w4();
}
