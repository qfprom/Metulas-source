// FRAGMENT
// Removes the custom profile picture and goes back to the default avatar; redraws panels 1, 2, 4 and 5.
// Suggested name: resetProfilePicture
public static void l(J4 menu) {
    menu.V5().delete();
    menu.p6 = null;
    menu.a1.edit().putBoolean("use_default_pfp", true).putInt("avatar", -1).apply();
    T4 objT4 = menu.d1;
    if (objT4 != null) {
        objT4.T();
        menu.d1.U();
    }
    menu.Y0.g("sv_select.ogg");
    menu.R4(1);
    int[] ints = J4.L9;
    for (int i = 0; i < 3; i++) {
        menu.R4(ints[i]);
    }
}
