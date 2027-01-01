// FRAGMENT
// Chooses side slot 1 or 2 for the next window: a closed one first, else the one with the lower time value I4.i.
// Suggested name: pickSideSlot
public final int L5() {
    I4[] slots = this.M3;
    I4 first = slots[1];
    if (first.b) {
        I4 second = slots[2];
        if (!second.b || first.i > second.i) {
            return 2;
        }
    }
    return 1;
}
