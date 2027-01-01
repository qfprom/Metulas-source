package o;

// Two lambdas for an entry of the Steam Workshop page. The smali folder is o/g4.1; the class is o.g4.
public final class g4 implements Runnable {
    public final int a; // synthetic: which lambda
    public final J4 b;  // synthetic
    public final a5 c;  // synthetic: the entry

    public g4(J4 b, a5 c, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Runs lambda a. (run)
    public final void run() {
        a5 entry = this.c;
        J4 shell = this.b;
        switch (this.a) {
            case 0: { // subscribe or unsubscribe; b5.c holds the subscribed numbers
                shell.getClass();
                String id = entry.a;
                boolean subscribed = false;
                if (id != null) {
                    if (b5.c.contains(id)) {
                        b5.c.remove(id);
                    } else {
                        b5.c.add(id);
                        subscribed = true;
                    }
                }
                shell.Y0.g(subscribed ? "steam_toggle_on" : "steam_toggle_off");
                shell.U6("Workshop: " + (subscribed ? "Subscribed to " : "Unsubscribed from ") + entry.b);
                shell.R4(shell.N3);
                return;
            }
            default: // opens the page of the entry
                shell.Y0.g("sv_select.ogg");
                shell.g0 = 1;
                shell.s5(entry.e);
                return;
        }
    }
}
