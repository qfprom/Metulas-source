// FRAGMENT
// Starts an Android settings activity by action, with com.android.settings as fallback. Suggested name: openSystemSettings.
public final boolean B5(String action) {
    J4.H5(60000L);
    t apps = this.Z0;
    boolean opened = apps.t(new Intent(action));
    return opened || apps.n("com.android.settings");
}
