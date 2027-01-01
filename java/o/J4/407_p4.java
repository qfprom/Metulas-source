// FRAGMENT
// True in guest mode or when no profile name is set. Suggested name: isGuest
public final boolean p4() {
    SharedPreferences prefs = this.a1;
    return prefs.getBoolean("guest_mode", false) || prefs.getString("profile_name", "").trim().isEmpty();
}
