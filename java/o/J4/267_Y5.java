// FRAGMENT
// Adds the rows top..bottom of a surface to both lists of changed rows (p1/q1 with mask o1, V4/W4 with mask U4).
// Suggested name: markRowsChanged
public final void Y5(int surface, int top, int bottom) {
    synchronized (this.n1) {
        int bit = 1 << surface;
        if ((this.o1 & bit) == 0) {
            this.p1[surface] = top;
            this.q1[surface] = bottom;
        } else {
            this.p1[surface] = Math.min(this.p1[surface], top);
            this.q1[surface] = Math.max(this.q1[surface], bottom);
        }
        this.o1 |= bit;
        if ((this.U4 & bit) == 0) {
            this.V4[surface] = top;
            this.W4[surface] = bottom;
        } else {
            this.V4[surface] = Math.min(this.V4[surface], top);
            this.W4[surface] = Math.max(this.W4[surface], bottom);
        }
        this.U4 |= bit;
    }
    this.u4 = true;
}
