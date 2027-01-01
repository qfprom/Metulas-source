package o;

// Actions with a list of texts c: 0 = select a new entry, 1 and other = next value of a choice, 2 = J4.c1.
public final /* synthetic */ class h3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ String[] c;

    // Stores menu, texts and action.
    public /* synthetic */ h3(J4 menu, String[] texts, int action) {
        this.a = action;
        this.b = menu;
        this.c = texts;
    }

    // Runs the action.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0: {
                menu.N4();
                menu.Q4();
                menu.S6 = null;
                menu.Q6 = false;
                int index = -1;
                for (int n = 0; n < menu.s3(); n++) {
                    if (menu.t3(n).equals(this.c[0])) {
                        index = n;
                    }
                }
                if (index >= 0) {
                    menu.K6(index);
                }
                a.k("Added ", this.c[1], menu); // class o/a
                menu.R4(menu.N3);
                return;
            }
            case 1:
                menu.c7 = (menu.c7 + 1) % this.c.length;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 2:
                menu.c1(this.c[4]);
                return;
            default:
                menu.D = (menu.D + 1) % this.c.length;
                menu.F = 0;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
        }
    }
}
