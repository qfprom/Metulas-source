package o;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;

// Clicks on bookmarks, suggestions and history of the browser. The smali folder is o/y3.1; the class is o.y3.
public final class y3 implements Runnable {
    public final int a;      // synthetic: which lambda
    public final J4 b;       // synthetic
    public final f0 c;       // synthetic: the browser
    public final String[] d; // synthetic: the entry

    public y3(J4 b, f0 c, String[] d, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        f0 web = this.c;
        switch (this.a) {
            case 0: { // removes the bookmark with address d[2]
                shell.getClass();
                String address = this.d[2];
                SharedPreferences prefs = web.e;
                ArrayList marked = f0.m(prefs, "browser_bookmarks");
                marked.removeIf(new W(address, 0));
                f0.t(prefs, "browser_bookmarks", marked);
                web.c.run();
                shell.R4(shell.N3);
                return;
            }
            case 1: // opens suggestion d[2] and ends the typing
                shell.getClass();
                web.h(this.d[2]);
                shell.L3.setLength(0);
                shell.l9 = "";
                shell.m9 = Collections.EMPTY_LIST;
                shell.D3 = false; // field D3
                shell.Y0.g("sv_select.ogg");
                shell.R4(3);
                shell.R4(shell.N3);
                return;
            default: // opens address d[1]
                shell.getClass();
                web.h(this.d[1]);
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
        }
    }
}
