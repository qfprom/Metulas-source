// FRAGMENT
// Starts one background thread that loads the avatar thumbnails (C3 case 9); x8 = started, y8 = ready.
// Suggested name: loadAvatarThumbs
public final void M4() {
    if (this.y8 || this.x8) {
        return;
    }
    this.x8 = true;
    new Thread(new C3(this, 9), "metulas-avthumbs").start();
}
