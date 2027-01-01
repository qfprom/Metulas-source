// FRAGMENT
// Swaps the contents of two surfaces (panels, hit areas, pixel buffers) and marks both as fully changed.
// Suggested name: swapSurfaces
public final void K7(int surfaceA, int surfaceB) {
    int slotA = J4.X6(surfaceA);
    int slotB = J4.X6(surfaceB);
    if (slotA < 0 || slotB < 0) {
        return;
    }
    this.g8();
    I4[] slots = this.M3;
    I4 panelA = slots[slotA];
    slots[slotA] = slots[slotB];
    slots[slotB] = panelA;
    List[] hits = this.i1;
    List hitsA = hits[surfaceA];
    hits[surfaceA] = hits[surfaceB];
    hits[surfaceB] = hitsA;
    Iterator it = hits[surfaceA].iterator();
    while (it.hasNext()) {
        ((F4) it.next()).a = surfaceA;
    }
    it = this.i1[surfaceB].iterator();
    while (it.hasNext()) {
        ((F4) it.next()).a = surfaceB;
    }
    if (this.g9 == surfaceA) {
        this.g9 = surfaceB;
    } else if (this.g9 == surfaceB) {
        this.g9 = surfaceA;
    }
    int m4Value = this.m4;
    if (m4Value == surfaceA) {
        this.m4 = surfaceB;
    } else if (m4Value == surfaceB) {
        this.m4 = surfaceA;
    }
    this.u0(slotB);
    // Locks are always taken in index order.
    int[] pixelsLow = this.l1[Math.min(surfaceA, surfaceB)];
    int[] pixelsHigh = this.l1[Math.max(surfaceA, surfaceB)];
    synchronized (pixelsLow) {
        synchronized (pixelsHigh) {
            int[] copy = (int[]) pixelsLow.clone();
            System.arraycopy(pixelsHigh, 0, pixelsLow, 0, pixelsLow.length);
            System.arraycopy(copy, 0, pixelsHigh, 0, pixelsHigh.length);
        }
    }
    synchronized (this.n1) {
        int[] top = this.p1;
        top[surfaceB] = 0;
        top[surfaceA] = 0;
        int[] bottom = this.q1;
        int[] heights = J4.J9;
        bottom[surfaceA] = heights[surfaceA] - 1;
        bottom[surfaceB] = heights[surfaceB] - 1;
        int mask = 1 << surfaceA | 1 << surfaceB;
        this.o1 |= mask;
        int[] top2 = this.V4;
        top2[surfaceB] = 0;
        top2[surfaceA] = 0;
        int[] bottom2 = this.W4;
        bottom2[surfaceA] = heights[surfaceA] - 1;
        bottom2[surfaceB] = heights[surfaceB] - 1;
        this.U4 |= mask;
    }
    for (int slot = 0; slot < 3; slot++) {
        I4 panel = this.M3[slot];
        if (panel.b || panel.d > 0.01f) {
            this.R4(J4.L9[slot]);
        }
    }
    this.R4(1);
}
