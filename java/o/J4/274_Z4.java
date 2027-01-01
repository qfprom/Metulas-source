// FRAGMENT
// Asks for a menu toggle, with a 450 ms lock, when e5 is set.
// Suggested name: requestMenuToggle.
public final void Z4() {
    long now = SystemClock.uptimeMillis();
    if (now - this.f3 < 450L || now - this.e3 < 450L) {
        return;
    }
    this.f3 = now;
    this.Y2 = now;
    if (!this.e5) {
        return;
    }
    this.P5(new z0(this, 25));
}
