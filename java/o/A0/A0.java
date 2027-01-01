package o;

// Click action on a browser tab in the desktop: 0 = select the tab, 1 = close it. Suggested name: BrowserTabAction.
public final class A0 implements Runnable {
    public final int a;
    public final T0 b;
    public final f0 c;
    public final int d;

    // Stores the values.
    public A0(T0 desktop, f0 browser, int n, int n2) {
        this.a = n2;
        this.b = desktop;
        this.c = browser;
        this.d = n;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.a.Y0.g("sv_select.ogg");
                this.c.u(this.d);
                return;
            }
            default: {
                this.b.a.Y0.g("sfx_back.ogg");
                this.c.c(this.d);
                return;
            }
        }
    }
}
