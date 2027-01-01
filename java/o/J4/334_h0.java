// FRAGMENT
// Gives the name of an installed app, or the package name.
// Suggested name: appLabel.
public final String h0(String packageName) {
    try {
        PackageManager manager = this.X0.getPackageManager();
        String label = manager.getApplicationLabel(manager.getApplicationInfo(packageName, 0)).toString();
        return label;
    } catch (Exception ex) {
        return packageName;
    }
}
