// FRAGMENT
// Gives the search history of the active account as a list.
// Suggested name: searchHistory.
public final ArrayList W3() {
    ArrayList history = new ArrayList();
    String[] parts = this.a1.getString(this.c0("history"), "").split(",");
    int count = parts.length;
    for (int i = 0; i < count; i++) {
        String entry = parts[i];
        if (!entry.isEmpty()) {
            history.add(entry);
        }
    }
    return history;
}
