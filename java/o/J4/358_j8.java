// FRAGMENT
// Tells if an app update is available: compares the version name, or for the tag "v14" the APK size (K6) and time (M6).
// Suggested name: isUpdateAvailable
public final boolean j8() {
    if (this.G6.isEmpty()) {
        return false;
    }
    if (!this.F6.equalsIgnoreCase("v14")) {
        return J4.i8(this.F6);
    }
    try {
        if (new File(this.X0.getApplicationInfo().sourceDir).length() == this.K6) {
            return false;
        }
        return this.M6 > this.X0.getPackageManager().getPackageInfo(this.X0.getPackageName(), 0).lastUpdateTime;
    } catch (Throwable ignored) {
        return false;
    }
}
