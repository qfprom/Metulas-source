// FRAGMENT
// Returns whether a file passes the search text and the type filter (1 image, 2 video, 3 apk, 4 folder) of the file browser.
// Suggested name: matchesFileFilter. Class, not J4 field: o.J4.
public final boolean T4(File file, String displayName) {
    if (file == null) {
        return false;
    }
    String query = this.Q8.trim().toLowerCase(Locale.ROOT);
    if (!query.isEmpty()) {
        String searchName = file.getName().toLowerCase(Locale.ROOT);
        if (!searchName.contains(query) && !(displayName == null ? "" : displayName.toLowerCase(Locale.ROOT)).contains(query)) {
            return false;
        }
    }
    String name = file.getName().toLowerCase(Locale.ROOT);
    int kind = this.N8;
    if (kind == 1) {
        return !file.isDirectory() && J4.r4(name);
    }
    if (kind == 2) {
        return !file.isDirectory() && J4.D4(name);
    }
    if (kind != 3) {
        if (kind != 4) {
            return true;
        }
        return file.isDirectory();
    }
    return !file.isDirectory() && name.endsWith(".apk");
}
