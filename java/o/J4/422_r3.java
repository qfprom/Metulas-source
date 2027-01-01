// FRAGMENT
// SteamVR only: reads the two Steam logos once. The decoded pictures are not kept.
// Suggested name: loadSteamLogos.
public final void r3() {
    Activity activity = this.X0;
    if (!this.u0) {
        this.u0 = true;
        try {
            byte[] steamVrLogo = z5.K(activity, "steam/steamvr_white.png");
            if (steamVrLogo != null && steamVrLogo.length > 0) {
                BitmapFactory.decodeByteArray(steamVrLogo, 0, steamVrLogo.length);
            }
        } catch (Throwable ex) {
        }
        try {
            byte[] steamOsLogo = z5.K(activity, "steam/steamos_powered_white.png");
            if (steamOsLogo != null && steamOsLogo.length > 0) {
                BitmapFactory.decodeByteArray(steamOsLogo, 0, steamOsLogo.length);
            }
        } catch (Throwable ex) {
        }
    }
}
