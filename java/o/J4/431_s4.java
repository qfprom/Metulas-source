// FRAGMENT
// True when the file is marked for sync with the mobile app.
// Suggested name: isSynced
public final boolean s4(File file) {
    return file != null && this.a1.getStringSet("synced_media", Collections.EMPTY_SET).contains(file.getAbsolutePath());
}
