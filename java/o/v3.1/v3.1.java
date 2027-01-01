package o;

// Buttons of the browser. The smali folder is o/v3.1; the class is o.v3.
public final class v3 implements Runnable {
    public final int a; // synthetic: which lambda
    public final J4 b;  // synthetic
    public final f0 c;  // synthetic: the browser

    public v3(int a, f0 c, J4 b) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        f0 web = this.c;
        switch (this.a) {
            case 0: { // home page
                shell.getClass();
                c0 tab = web.y();
                web.h(tab != null && tab.h ? "https://metulas.local/browser/newtab_private.html"
                        : "https://metulas.local/browser/newtab.html");
                shell.h9 = 0;
                shell.R4(shell.N3);
                return;
            }
            case 1:
                J4.t(shell, web);
                return;
            case 2: // smaller
                shell.getClass();
                web.w(web.k - 10); // field k
                shell.R4(shell.N3);
                return;
            case 3: // larger
                shell.getClass();
                web.w(web.k + 10);
                shell.R4(shell.N3);
                return;
            case 4: // clear history
                shell.getClass();
                web.e.edit().remove("browser_history").apply();
                web.c.run();
                shell.R4(shell.N3);
                return;
            case 5: // a text field of the page has the focus: keyboard (case 12)
                shell.getClass();
                shell.P5(new v3(12, web, shell));
                return;
            case 6:
                shell.getClass();
                web.q();
                shell.Y0.g("sv_select.ogg");
                return;
            case 7:
                shell.Y0.g("sv_select.ogg");
                web.h("https://www.youtube.com");
                shell.R4(shell.N3);
                return;
            case 8:
                shell.Y0.g("sv_select.ogg");
                web.h("https://www.google.com");
                shell.R4(shell.N3);
                return;
            case 9:
                shell.getClass();
                web.A();
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            case 10: // clear browsing data
                shell.getClass();
                web.getClass();
                web.a.f(new I(web, 4));
                web.e.edit().remove("browser_history").apply();
                shell.U6("Browsing data cleared");
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            case 11: { // close all tabs but one, then the home page
                shell.getClass();
                while (web.i.size() > 1) {
                    web.c(web.i.size() - 1); // method c
                }
                c0 tab = web.y();
                web.h(tab != null && tab.h ? "https://metulas.local/browser/newtab_private.html"
                        : "https://metulas.local/browser/newtab.html");
                shell.Y0.g("sfx_back.ogg");
                shell.R4(shell.N3);
                return;
            }
            case 12:
                if (shell.f9 == web) {
                    shell.v5("web", null);
                }
                return;
            default: // new tab, not private
                shell.getClass();
                web.n(null, false);
                shell.h9 = 0;
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
        }
    }
}
