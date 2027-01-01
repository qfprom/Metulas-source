// FRAGMENT
// Returns the slot (0..2) in which a page is open, or -1. Suggested name: slotOfPage
public final int E3(D4 page) {
    int i = 0;
    while (true) {
        if (i >= 3) {
            return -1;
        }
        I4 panel = this.M3[i];
        if (panel.b && panel.a == page) {
            break;
        }
        i++;
    }
    return i;
}
