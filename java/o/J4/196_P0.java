// FRAGMENT
// Gives the folder that the files page shows: Download, the open folder, or the storage root.
// Suggested name: currentFolder.
public final File P0() {
    File storage = Environment.getExternalStorageDirectory();
    if (this.L8 == 2) {
        return new File(storage, "Download");
    }
    File open = this.R8;
    if (open != null) {
        return open;
    }
    return storage;
}
