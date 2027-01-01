package o;

// Back and forward buttons of the web browser.
public final class K3 implements Runnable {
    public final int a; // synthetic: 0 back, otherwise forward
    public final J4 b;  // synthetic
    public final c0 c;  // synthetic
    public final f0 d;  // synthetic

    public K3(J4 b, c0 c, f0 d, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Runs lambda a; only when the page can go that way (c0.e back, c0.f forward). (run)
    public final void run() {
        J4 shell = this.b;
        c0 tab = this.c;
        f0 web = this.d;
        switch (this.a) {
            case 0:
                shell.getClass();
                if (tab != null && tab.e) {
                    web.b();
                    shell.Y0.g("sfx_back.ogg");
                }
                return;
            default:
                shell.getClass();
                if (tab != null && tab.f) {
                    web.g();
                    shell.Y0.g("sv_select.ogg");
                }
                return;
        }
    }
}
