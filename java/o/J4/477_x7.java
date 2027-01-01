// FRAGMENT
// Starts the download of a store item in the background, or shows its progress. Suggested name: startStoreDownload.
public final void x7(H5 item) {
    if (item != null) {
        if (item.y) {
            this.U6("Downloading " + item.b + " (" + item.z + "%)\u2026");
        } else {
            this.U6("Downloading " + item.b + " in background\u2026");
            this.V3.c(item, new w4(this));
            this.R4(this.N3);
        }
    }
}
