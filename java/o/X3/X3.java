package o;

// Answers a chat notification (E4.a is the partner): 0 and 1 = send a text, other = send a picture.
public final /* synthetic */ class X3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ E4 c;
    public final /* synthetic */ String d;

    // Stores menu, notification, text or picture name, and action.
    public /* synthetic */ X3(J4 menu, E4 item, String text, int action) {
        this.a = action;
        this.b = menu;
        this.c = item;
        this.d = text;
    }

    // Sends with J4.I6(partner, text). 0 leaves J4.H7 as it is.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.E7 = null;
                menu.I6(this.c.a, this.d);
                return;
            case 1:
                menu.E7 = null;
                menu.H7 = false;
                menu.I6(this.c.a, this.d);
                return;
            default:
                menu.H7 = false;
                menu.I6(this.c.a, "[img:" + this.d + "]");
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
        }
    }
}
