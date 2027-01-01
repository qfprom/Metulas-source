// FRAGMENT
// Starts the thread that loads the thumbnails. Suggested name: loadThumbnails
public final void Q4() {
    this.b5 = false;
    this.f5 = true;
    new Thread(new q3(this, 5), "metulas-thumbs").start();
}
