package o;

// Party events: 0 = the state of the party changed, other = the party ended.
public final /* synthetic */ class t4 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ w4 b;

    // Stores receiver and event.
    public /* synthetic */ t4(w4 owner, int action) {
        this.a = action;
        this.b = owner;
    }

    // Updates the menu; the end of a party plays the leave sound even with sounds off.
    @Override
    public final void run() {
        J4 menu = this.b.a;
        switch (this.a) {
            case 0:
                menu.M7();
                menu.R4(1);
                for (int n = 0; n < 3; n++) {
                    menu.R4(J4.L9[n]);
                }
                return;
            default:
                menu.Y0.f(0.9f, "oculus_parties_leave.ogg", false);
                menu.M6(false);
                menu.f7 = false;
                menu.d7 = 0;
                menu.M7();
                menu.g7 = false;
                menu.n7 = false;
                menu.a4 = "Party ended";
                menu.R4(1);
                for (int n = 0; n < 3; n++) {
                    menu.R4(J4.L9[n]);
                }
                return;
        }
    }
}
