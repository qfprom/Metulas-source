// FRAGMENT
// Tells if the active account may see this app: admin account, "app_sharing" on, app flag g, N7(app) >= 0, or listed in "acct_apps_<id>".
// Suggested name: canAccountUseApp
public final boolean o4(s app) {
    if (app == null) {
        return false;
    }
    if (!this.n4()) {
        SharedPreferences prefs = this.a1;
        if (!prefs.getBoolean("app_sharing", false) && !app.g && J4.N7(app) < 0) {
            Set shared = prefs.getStringSet(a.m("acct_apps_", this.a8), Collections.EMPTY_SET);
            return shared != null && shared.contains(app.a);
        }
    }
    return true;
}
