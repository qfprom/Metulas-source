// FRAGMENT
// Copies party, host, invitation and microphone state from the social client and redraws dock and call bar after a change.
// Suggested name: syncPartyState.
public final void M7() {
    T4 social = this.d1;
    if (social == null) {
        return;
    }
    boolean changed = !Objects.equals(this.A7, social.q) || this.e1 != this.d1.s;
    this.A7 = this.d1.q;
    this.f1 = this.d1.r;
    this.e1 = this.d1.s;
    if (changed) {
        this.R4(1);
        this.R4(7);
    }
    this.j7 = this.d1.u;
    int mic = this.d1.t;
    this.d7 = mic;
    this.f7 = mic == 1;
}
