// FRAGMENT
// Stores the picked option of the choice popup and closes it.
// Suggested name: chooseOption(shell, index).
public static void p(J4 shell, int index) {
    shell.a1.edit().putInt(shell.e2, index).apply();
    shell.Y0.g("sv_select.ogg");
    shell.R5(shell.e2);
    shell.e2 = null;
    shell.R4(shell.N3);
}
