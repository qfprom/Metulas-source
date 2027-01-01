package o;

import java.util.ArrayList;

// Collected lambdas of the desktop o.T0 (file manager, terminal, PC link).
public final class K0 implements Runnable {
    public final int a; // synthetic: which lambda
    public final T0 b;  // synthetic

    public K0(T0 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        T0 desk = this.b;
        switch (this.a) {
            case 0: // Cut: remember the chosen file, W true means move
                desk.V = desk.U;
                desk.W = true;
                desk.a.U6("Open a folder and choose Paste");
                return;
            case 1: // Rename: opens the keyboard with the old name
                desk.Y = true;
                desk.Z = false;
                desk.c0.setLength(0);
                desk.c0.append(desk.U.getName());
                desk.a.v5("desk_name", null);
                return;
            case 2: // Terminal button: stop the running command, otherwise run the typed one
                if (desk.x0 != null) {
                    java.lang.Process running = desk.x0;
                    if (running != null) {
                        running.destroyForcibly();
                    }
                } else {
                    desk.D(desk.t0.toString());
                }
                return;
            case 3: { // Terminal: one command back in the history u0
                ArrayList history = desk.u0;
                if (history.isEmpty()) {
                    return;
                }
                int at = desk.v0;
                if (at <= 0) {
                    at = history.size();
                }
                desk.v0 = at - 1;
                desk.t0.setLength(0);
                desk.t0.append((String) history.get(desk.v0));
                return;
            }
            case 4: // Terminal: keyboard
                desk.a.Y0.g("sv_select.ogg");
                desk.a.v5("desk_term", null);
                return;
            case 5: { // PC link: disconnect
                desk.e = 0;
                J5 link = desk.c.t;
                if (link != null) {
                    link.g("{\"t\":\"bye\"}");
                    link.k = true;
                    if (link.a != null) {
                        try {
                            link.a.close();
                        } catch (Exception ignored) {
                        }
                    }
                }
                return;
            }
            case 6:
                desk.a.U6("That file isn't plain text");
                return;
            case 7:
                desk.a.U6("Couldn't open that file");
                return;
            default: { // PC link: disconnect and forget the pairing code
                desk.e = 0;
                J5 link = desk.c.t;
                if (link != null) {
                    link.g("{\"t\":\"bye\"}");
                    link.k = true;
                    if (link.a != null) {
                        try {
                            link.a.close();
                        } catch (Exception ignored) {
                        }
                    }
                }
                K5 share = desk.c;
                synchronized (share) {
                    share.k.edit().remove("webshare_code").apply();
                    share.v = 0;
                    share.m.run();
                }
                return;
            }
        }
    }
}
