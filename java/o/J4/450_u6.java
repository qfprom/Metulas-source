// FRAGMENT
// Restores the original version of a changed app: keeps its obb and data folders, uninstalls it, then the original is installed.
// Suggested name: restoreOriginal
public final void u6(s app) {
    File[] originals = V1.b(X0, app.a);
    if (originals == null) {
        Y0.g("ui_select_neg_m.ogg");
        U6("Metulas no longer has the original of " + app.b + ". Uninstall it and install it again to get it back.");
    } else {
        t4 = originals;
        r4 = app.a;
        s4 = app.b;
        String packageName = app.a;
        if (packageName != null && !packageName.isEmpty()) {
            String[] folders = new String[]{"Android/obb", "Android/data"};
            for (int folderIndex = 0; folderIndex < 2; folderIndex++) {
                String folder = folders[folderIndex];
                try {
                    File parent = new File(Environment.getExternalStorageDirectory(), folder);
                    File dataFolder = new File(parent, packageName);
                    File backup = new File(parent, packageName + "._metulas_bak");
                    if (dataFolder.isDirectory()) {
                        b5(dataFolder, backup);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        U6("Removing the changed " + app.b + ", then the original comes back\u2026");
        h8(app);
        R4(N3);
    }
}
