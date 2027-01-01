// FRAGMENT
// Returns the T0 object and creates it on first use.
// Suggested name: getOrCreateT0.
public final T0 Y0() {
    if (this.u5 == null) {
        T0 created = new T0(this);
        this.u5 = created;
        created.c.n = new q3(this, 11);
    }
    return this.u5;
}
