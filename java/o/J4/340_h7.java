// FRAGMENT
// Closes the main panel and moves the home environment page to another target. Suggested name: goToHomeTarget
public final void h7(String target) {
    if (this.M3[0].b) {
        this.u0(0);
        this.F0(false);
        this.g8();
    }
    this.J0 = 1;
    this.d0.e("window.__goto", new Object[]{target});
}
