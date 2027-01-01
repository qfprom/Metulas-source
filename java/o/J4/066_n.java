// FRAGMENT
// Toggles which list entry is expanded or selected (E7 holds the id of that entry).
// Suggested name: toggleSelectedEntry
public static void n(J4 menu, B4 entry) {
    menu.getClass();
    menu.E7 = entry.a.equals(menu.E7) ? null : entry.a;
    menu.k7 = false;
    menu.R4(menu.N3);
}
