// FRAGMENT
// SteamVR only: gives the SteamVR web bridge, or null. The other looks always get null.
// Suggested name: steamBridgeOrNull.
public final v5 B7() {
    if (!this.x4() || this.d0 == null || PhoneVr.c(this.X0)) {
        return null;
    }
    return this.d0;
}
