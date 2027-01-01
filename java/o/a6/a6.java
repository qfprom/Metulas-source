package o;

// Digit key of the pairing window o.f6. The sixth digit starts the pairing on thread "metulas-pairing".
public final class a6 implements Runnable {
    public final f6 a;   // synthetic
    public final char b; // synthetic: the digit

    public a6(f6 a, char b) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Adds the digit. (run)
    public final void run() {
        f6 window = this.a;
        if (window.h || window.g.length() >= 6) {
            return;
        }
        window.g.append(this.b);
        window.i();
        if (window.g.length() < 6) {
            return;
        }
        window.h = true;
        String code = window.g.toString();
        window.e.setText("Connecting\u2026");
        new Thread(new Z5(window, code, 1), "metulas-pairing").start();
    }
}
