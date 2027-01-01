// FRAGMENT
// Starts, updates or stops the Steam Link helper (v5) when SteamVR is the theme. The static o.Y0.b tells others that SteamVR is on.
// Name collision: Y0.b is the static field of class o.Y0, not the field this.Y0.
// Suggested name: updateSteamLink
public final void g7() {
    o.Y0.b = x4();
    if (x4()) {
        // LEFT OUT: Steam
    } else {
        v5 objv53 = this.d0;
        if (objv53 != null) {
            objv53.v(false);
        }
    }
}
