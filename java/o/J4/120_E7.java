// FRAGMENT
// Stops the running media session X3. Suggested name: stopMediaSession
public final void E7() {
    M1 session = this.X3;
    if (session != null) {
        U1 player = session.a;
        player.f(new F1(session, 1));
        player.d();
        this.X3 = null;
    }
}
