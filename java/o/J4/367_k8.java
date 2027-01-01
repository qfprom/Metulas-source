// FRAGMENT
// True when GitHub has another APK than the installed one (different size) and j8 does not already report a newer version.
// Suggested name: hasRebuiltApk
public final boolean k8() {
    if (!this.G6.isEmpty() && !j8()) {
        long length;
        long time;
        try {
            length = new File(this.X0.getApplicationInfo().sourceDir).length();
            time = this.K6;
        } catch (Throwable ignored) {
            return false;
        }
        return length != time;
    }
    return false;
}
