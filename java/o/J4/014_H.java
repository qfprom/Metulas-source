// FRAGMENT
// File browser: go up to the parent of the given folder. Static body of a button action.
// Suggested name: openParentFolder
public static void H(J4 menu, File folder) {
    menu.getClass();
    menu.R8 = folder.getParentFile();
    menu.S8 = null;
    menu.O8 = 0;
    menu.h2 = 0.0f;
    menu.Y0.g("sfx_back.ogg");
    menu.R4(menu.N3);
}
