// FRAGMENT
// Click on the library button of the dock: resets filter, sort and scroll, then opens the library.
// Suggested name: onDockLibraryClick.
public static void V(J4 shell) {
    shell.Y0.g("v57_dock_click");
    shell.T = -1;
    shell.L = 0;
    shell.M = 0;
    shell.h2 = 0.0f;
    if (shell.E3(D4.a) < 0) {
        shell.p5(D4.a);
    } else {
        shell.R4(J4.L9[shell.E3(D4.a)]);
    }
    shell.R4(1);
}
