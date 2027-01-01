package o;

// Collected lambdas of o.t. The smali folder is o/m.1; the class is o.m.
public final class m implements Runnable {
    public final int a; // synthetic: which lambda
    public final t b;   // synthetic

    public m(t b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        t owner = this.b;
        switch (this.a) {
            case 0: // refresh, then note the time and free the flag
                owner.getClass();
                try {
                    owner.o();
                } finally {
                    owner.k = System.currentTimeMillis();
                    owner.j.set(false);
                }
                return;
            case 1:
                owner.h(owner.l);
                return;
            default: // end of the thread pool
                J4.b6(owner.c);
                return;
        }
    }
}
