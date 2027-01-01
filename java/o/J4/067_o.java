// FRAGMENT
// Click on a dock folder or page: opens the built-in page, starts the first installed app of the folder, or opens its app page.
// Suggested name: openDockFolder(shell, folder).
public static void o(J4 shell, z4 folder) {
    if (shell.C4()) {
        shell.Y0.g("v57_dock_click");
    }
    String id = (String) folder.b;
    if (id.equals("store")) {
        shell.V3.f();
        shell.Z7(D4.o);
        return;
    }
    if (id.equals("browser")) {
        if (shell.E3(D4.l) < 0) {
            shell.s5(null);
            return;
        }
        shell.Z7(D4.l);
        return;
    }
    if (id.equals("share")) {
        shell.Z7(D4.e);
        return;
    }
    if (id.equals("explore")) {
        shell.Z7(D4.k);
        return;
    }
    if (id.equals("people")) {
        shell.Z7(D4.n);
        return;
    }
    String[] packages = (String[]) folder.d;
    for (int i = 0; i < packages.length; i++) {
        String packageName = packages[i];
        t appData = shell.Z0;
        if (appData.l(packageName) && appData.n(packageName)) {
            shell.U2 = null;
            shell.i5(packageName);
            shell.s8(packageName, false);
            return;
        }
    }
    if (shell.K1 && shell.R1 == D4.d && shell.S1 == folder) {
        shell.F0(true);
        return;
    }
    shell.S1 = folder;
    shell.x5(D4.d);
}
