// FRAGMENT
// Installs the given APK files, or opens the "unknown apps" permission page first.
// Suggested name: installApks
public final void k4(File[] files, String label) {
    if (files != null && files.length != 0) {
        try {
            q4 = files[0];
            H5(90000L);
            if (X0.getPackageManager().canRequestPackageInstalls()) {
                e4 = System.currentTimeMillis() + 120000L;
                f4 = System.currentTimeMillis() + 120000L;
                U6("Installing " + (label == null ? files[0].getName() : label) + "\u2026");
                new Thread(new O(this, files, 25), "metulas-pkg-inst").start();
            } else {
                X0.startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + X0.getPackageName())).addFlags(0x10000000));
                U6("Allow Metulas to install apps, then tap Install again.");
            }
        } catch (Throwable error) {
            a.k("Couldn't start installer: ", error.getMessage(), this);
        }
    }
}
