// FRAGMENT
// Returns the profile name, or "Quest User".
// Suggested name: getProfileName.
public final String W5() {
    String name = this.a1.getString("profile_name", "");
    return name.isEmpty() ? "Quest User" : name;
}
