// FRAGMENT
// Returns the package names of the pinned apps.
// Suggested name: getPinnedApps.
public final ArrayList N5() {
    ArrayList result = new ArrayList();
    String key = this.c0("pinned");
    String[] parts = this.a1.getString(key, "").split(",");
    int count = parts.length;
    for (int i = 0; i < count; i++) {
        String part = parts[i];
        if (!part.isEmpty()) {
            result.add(part);
        }
    }
    return result;
}
