package o;

// Actions of class L2: 0 = L2.b(), 1 = L2.c(true, true), other = L2.c(false, true).
public final /* synthetic */ class K2 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ L2 b;

    // Stores the target and the number of the action.
    public /* synthetic */ K2(L2 target, int action) {
        this.a = action;
        this.b = target;
    }

    // Runs the action; 1 and above play the select sound first.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.b();
                return;
            case 1:
                this.b.a.Y0.g("sv_select.ogg");
                this.b.c(true, true);
                return;
            default:
                this.b.a.Y0.g("sv_select.ogg");
                this.b.c(false, true);
                return;
        }
    }
}
