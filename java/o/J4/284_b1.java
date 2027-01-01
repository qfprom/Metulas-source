// FRAGMENT
// Display name of the user; falls back to the username (W5). Suggested name: getDisplayName
public final String b1() {
    String displayName = this.a1.getString("display_name", "").trim();
    if (displayName.isEmpty()) {
        return this.W5();
    }
    return displayName;
}
