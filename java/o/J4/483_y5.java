// FRAGMENT
// Starts a settings activity for this package, with the general page as fallback. Suggested name: openSettingsForSelf.
public final boolean y5(String action) {
    J4.H5(60000L);
    boolean opened = this.Z0.t(new Intent(action, Uri.parse("package:" + this.X0.getPackageName())));
    return opened || this.B5(action);
}
