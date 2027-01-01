// FRAGMENT
// Package of the running app (U2, else v2), if it is installed.
// Suggested name: runningPackage
public final String r7() {
    String packageName = this.U2;
    if (packageName == null) {
        packageName = this.v2;
    }
    if (packageName == null || this.D3(packageName) == null) {
        return null;
    }
    return packageName;
}
