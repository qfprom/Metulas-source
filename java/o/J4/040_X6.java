// FRAGMENT
// Index (0..2) of a window panel id in L9, or -1.
// Suggested name: windowSlotOfPanel
public static int X6(int panel) {
    for (int slot = 0; slot < 3; slot++) {
        if (L9[slot] == panel) {
            return slot;
        }
    }
    return -1;
}
