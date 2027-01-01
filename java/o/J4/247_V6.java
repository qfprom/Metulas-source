// FRAGMENT
// Shows or hides the menu with its sound; on hide, returns to the paused app. Suggested name: setMenuVisible
public final void V6(boolean visible) {
    this.I1 = visible;
    V4 sounds = this.Y0;
    String sound;
    if (visible) {
        this.J1 = true;
        sound = "ui_appear.ogg";
    } else {
        sound = "ui_disappear.ogg";
    }
    sounds.g(sound);
    if (!visible) {
        String pausedPkg = this.U2;
        if (pausedPkg != null) {
            s app = this.D3(pausedPkg);
            this.U2 = null;
            if (app != null) {
                this.F4(app, true);
            }
        }
    }
}
