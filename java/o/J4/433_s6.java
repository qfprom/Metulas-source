// FRAGMENT
// Switches to another menu version (pref "menu_ver"), unless a switch runs.
// Suggested name: switchMenuVersion.
public final void s6(int version) {
    if (this.i4 != null) {
        return;
    }
    this.a1.edit().putInt("menu_ver", version).commit();
    this.Y0.f(0.9f, "ui_appear.ogg", true);
    this.P5(new r3(this, 18));
    this.X0.runOnUiThread(new r3(this, 25));
}
