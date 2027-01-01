// FRAGMENT
// Not in the original: limits the menu number to 0..7 and replaces the left-out menus (4 Home 1.0, 5 Rift, 6 Steam) by v44.
public static int questMenu(int version) {
    int limited = Math.max(0, Math.min(7, version));
    return limited >= 4 && limited <= 6 ? 0 : limited;
}
