package o;

/** Results from the native menu l5, run on the main thread. a = case, b = l5 (b = J4), c and d = values. */
public final class j5 implements Runnable {
    public final int a;
    public final l5 b;
    public final Object c;
    public final Object d;

    public j5(l5 source, Object first, Object second, int which) {
        this.a = which;
        this.b = source;
        this.c = first;
        this.d = second;
    }

    // Case 0: action number c with optional Boolean d. Case 1: setting c gets value d. Both set l5.i to 0.
    @Override
    public final void run() {
        J4 app = this.b.b;
        if (this.a != 0) {
            app.m7(String.valueOf(this.c), this.d);
            this.b.i = 0.0;
            return;
        }
        int action = ((Number) this.c).intValue();
        Boolean value = this.d instanceof Boolean ? (Boolean) this.d : null;
        switch (action) {
            case 2:
            case 3:
                app.c1("exit");
                break;
            case 4:
                app.p7(value != null ? value.booleanValue() : !app.q7());
                break;
            case 8:
                app.f6();
                break;
            case 9:
            case 10:
                app.H4();
                break;
            case 201:
                // window.__openVrSettings in v5
                // LEFT OUT: Steam
                break;
            case 202:
                // window.__selectTab(104) in v5
                // LEFT OUT: Steam
                break;
            case 203:
                app.P7();
                break;
            case 204:
                app.c1("record");
                break;
            default:
                break;
        }
        this.b.i = 0.0;
    }
}
