package o;

// Account list: 0 = J4.i (switch to the account), other = remove the account from the headset.
public final /* synthetic */ class n3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ A4 c;

    // Stores menu, account and action.
    public /* synthetic */ n3(J4 menu, A4 account, int action) {
        this.a = action;
        this.b = menu;
        this.c = account;
    }

    // Runs the action.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                J4.i(this.b, this.c);
                return;
            default:
                this.b.Y7.remove(this.c);
                this.b.B6();
                this.b.g8 = -1;
                this.b.Y0.g("sfx_back.ogg");
                a.k("Removed ", this.c.b, this.b); // class o/a
                this.b.R4(this.b.N3);
                return;
        }
    }
}
