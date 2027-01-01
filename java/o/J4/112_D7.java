// FRAGMENT
// True when the SteamVR menu (r == 6) has its web view d0 ready. Suggested name: isSteamWebReady.
public final boolean D7() {
    if (!this.x4()) {
        return false;
    }
    v5 steamWeb = this.d0;
    return steamWeb != null && steamWeb.h;
}
