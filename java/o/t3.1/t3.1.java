package o;

// Browser tab actions with a tab number or menu entry d. J4.h9 is the open small page of the browser (0 = none).
public final /* synthetic */ class t3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ f0 c;
    public final /* synthetic */ int d;

    // Job 2: entry of the browser menu.
    public /* synthetic */ t3(int entry, f0 browser, J4 menu) {
        this.a = 2;
        this.b = menu;
        this.d = entry;
        this.c = browser;
    }

    // Stores menu, browser, tab and job.
    public /* synthetic */ t3(J4 menu, f0 browser, int tab, int action) {
        this.a = action;
        this.b = menu;
        this.c = browser;
        this.d = tab;
    }

    // f0: u = select tab, c = close tab (false when none is left), n = new tab, h = open an address.
    @Override
    public final void run() {
        J4 menu = this.b;
        f0 browser = this.c;
        switch (this.a) {
            case 0:
                browser.u(this.d);
                menu.h9 = 0;
                menu.R4(menu.N3);
                return;
            case 1:
                if (!browser.c(this.d)) {
                    menu.F0(false);
                }
                menu.R4(menu.N3);
                return;
            case 2:
                switch (this.d) {
                    case 0: // new tab, second parameter true
                        browser.n(null, true);
                        menu.h9 = 0;
                        break;
                    case 1:
                        browser.A();
                        menu.h9 = 0;
                        break;
                    case 2:
                        menu.h9 = 2;
                        break;
                    case 3:
                        menu.h9 = 4;
                        break;
                    case 4:
                        menu.h9 = 3;
                        break;
                    case 5: // close all tabs but one and show the start page
                        while (browser.i.size() > 1) {
                            browser.c(browser.i.size() - 1);
                        }
                        browser.h("https://metulas.local/browser/newtab.html");
                        menu.h9 = 0;
                        break;
                    default: // delete the history
                        browser.a.f(new I(browser, 4));
                        browser.e.edit().remove("browser_history").apply();
                        menu.h9 = 0;
                        break;
                }
                menu.R4(menu.N3);
                return;
            case 3:
                browser.u(this.d);
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 4:
                if (!browser.c(this.d)) {
                    browser.n(null, false);
                }
                menu.Y0.g("sfx_back.ogg");
                menu.R4(menu.N3);
                return;
            case 5:
                browser.u(this.d);
                menu.h9 = 0;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            default:
                if (!browser.c(this.d)) {
                    menu.F0(false);
                }
                menu.h9 = 0;
                menu.R4(menu.N3);
                return;
        }
    }
}
