package o;

// Actions on a chat or notification c. J4.z7 = open chat, D7 = open small profile, E7 = text being written.
public final /* synthetic */ class i3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ E4 c;

    // Stores menu, item and action.
    public /* synthetic */ i3(J4 menu, E4 item, int action) {
        this.a = action;
        this.b = menu;
        this.c = item;
    }

    // Runs the action. T4.N marks a chat as read.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0: // open the people panel with this chat
                menu.p5(D4.n);
                menu.a7 = 1;
                menu.z7 = this.c.a;
                if (menu.d1 != null) {
                    menu.d1.N(this.c.a);
                }
                menu.R4(1);
                menu.R4(menu.N3);
                return;
            case 1:
                J4.Z(menu, this.c);
                return;
            case 2:
                J4.b(menu, this.c);
                return;
            case 3: // small menu of a row on or off
                menu.C7 = this.c.a.equals(menu.C7) ? null : this.c.a;
                menu.R4(menu.N3);
                return;
            case 4: // from the small profile to the chat
                menu.D7 = null;
                menu.a7 = 1;
                menu.z7 = this.c.a;
                if (menu.d1 != null) {
                    menu.d1.N(this.c.a);
                }
                menu.R4(menu.N3);
                return;
            case 5:
                menu.D7 = this.c.a;
                menu.R4(menu.N3);
                return;
            case 6: // open the chat and close everything else
                menu.a7 = 1;
                menu.z7 = this.c.a;
                menu.e7 = false;
                menu.D7 = null;
                menu.k7 = false;
                menu.m7 = false;
                menu.E7 = null;
                menu.H7 = false;
                menu.h2 = 0.0f;
                if (menu.d1 != null) {
                    menu.d1.N(this.c.a);
                }
                menu.R4(1);
                menu.R4(menu.N3);
                return;
            case 7:
                J4.w(menu, this.c);
                return;
            case 8:
                J4.N(menu, this.c);
                return;
            case 9: // change to this chat in the list
                menu.z7 = this.c.a;
                menu.k7 = false;
                menu.m7 = false;
                menu.E7 = null;
                menu.h2 = 0.0f;
                if (menu.d1 != null) {
                    menu.d1.N(this.c.a);
                }
                menu.R4(1);
                menu.R4(menu.N3);
                return;
            case 10:
                menu.k7 = false;
                menu.E7 = null;
                menu.D7 = this.c.a;
                menu.R4(menu.N3);
                return;
            default:
                menu.v7(this.c.b);
                return;
        }
    }
}
