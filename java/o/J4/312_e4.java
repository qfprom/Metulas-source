// FRAGMENT
// Takes the newest .jpg/.jpeg/.png of Pictures, Download, Oculus/Screenshots and DCIM as the 360 degree background.
// Suggested name: importNewestSkybox
public final void e4() {
    File storage = Environment.getExternalStorageDirectory();
    File[] folders = new File[]{new File(storage, "Pictures"), new File(storage, "Download"), new File(storage, "Oculus/Screenshots"), new File(storage, "DCIM")};
    File newest = null;
    for (int index = 0; index < 4; index++) {
        File folder = folders[index];
        if (folder.isDirectory()) {
            File[] entries = folder.listFiles();
            if (entries != null) {
                int count = entries.length;
                for (int entryIndex = 0; entryIndex < count; entryIndex++) {
                    File entry = entries[entryIndex];
                    if (entry.isFile()) {
                        String lowerName = entry.getName().toLowerCase(Locale.ROOT);
                        newest = !lowerName.endsWith(".jpg") && !lowerName.endsWith(".jpeg") && !lowerName.endsWith(".png") || newest != null && entry.lastModified() <= newest.lastModified() ? newest : entry;
                    }
                }
            }
        }
    }
    if (newest == null) {
        U6("Put a panoramic .jpg/.png in Pictures or Download first");
    } else {
        new Thread(new w3(this, newest, 16), "metulas-skybox").start();
    }
}
