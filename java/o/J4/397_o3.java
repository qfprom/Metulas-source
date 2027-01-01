// FRAGMENT
// Ends the call or leaves the party. Suggested name: hangUp. A7: partner or party name.
public final void o3() {
    boolean wasCall = this.j7 || this.d1 != null && this.d1.u;
    boolean wasActive = this.A7 != null;
    NotifListener.i(this.X0);
    T4 social = this.d1;
    if (social != null) {
        social.p();
    }
    this.M6(false);
    if (wasActive) {
        this.Y0.f(0.9f, wasCall ? "msgr_vr_hangup.ogg" : "oculus_parties_hangup.ogg", false);
        this.U6(wasCall ? "Call ended" : "Left Party");
    }
    this.A7 = null;
    this.f1 = null;
    this.j7 = false;
    this.g7 = false;
    this.h7 = false;
    this.R4(1);
    this.R4(this.N3);
}
