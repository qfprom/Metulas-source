// FRAGMENT
// Returns the app label for a capture file named "<package>-..."; cached in a9. Suggested name: captureAppName
public final String z0(File file) {
    String name = file.getName();
    int dash = name.indexOf('-');
    if (dash <= 0) {
        return name;
    }
    String pkg = name.substring(0, dash);
    HashMap cache = this.a9;
    String label = (String) cache.get(pkg);
    if (label != null) {
        return label;
    }
    if (pkg.equals("com.oculus.vrshell") || pkg.equals("com.oculus.systemux")) {
        label = "Home";
    } else if (pkg.equals(this.X0.getPackageName())) {
        label = "Metulas";
    } else {
        try {
            PackageManager packages = this.X0.getPackageManager();
            label = packages.getApplicationLabel(packages.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            label = pkg;
        }
    }
    cache.put(pkg, label);
    return label;
}
