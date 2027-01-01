// FRAGMENT
// Installs the original APK files that wait in t4.
// Suggested name: installPendingOriginal.
public static void b0(J4 shell) {
    File[] files = shell.t4;
    if (files == null) {
        return;
    }
    shell.t4 = null;
    shell.a4 = a.i("Installing the original ", shell.s4, "\u2026");
    shell.k4(files, shell.s4);
}
