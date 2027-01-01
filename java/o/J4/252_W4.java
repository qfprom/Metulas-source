// FRAGMENT
// Chance of 1 in 100, at most every 3000 ms, to start a hidden animation (Y5 = running, a6 = its time, Z5 = v3() is 2).
// It ends in J3 after 7.15 seconds. Suggested name: maybeStartEasterEgg
public final void W4() {
    if (this.K5 || this.Y5 || this.w4()) {
        return;
    }
    long now = SystemClock.uptimeMillis();
    if (now - this.c6 < 3000L) {
        return;
    }
    this.c6 = now;
    if (this.b6.nextInt(100) != 0) {
        return;
    }
    boolean envModeIs2 = this.v3() == 2;
    if (this.Y5) {
        return;
    }
    this.Y5 = true;
    this.Z5 = envModeIs2;
    this.a6 = 0.0;
    this.O5 = -1.0;
    this.R4(2);
    this.R4(1);
}
