package o;

// Decompiled from o/C0. Names are the obfuscated ones.
// Runnable for desktop window buttons.
public final class C0 implements Runnable {
    public final int a;
    public final T0 b;
    public final Runnable c;

    // Keeps the values for run().
    public C0(T0 desk, Runnable runnable, int n) {
        this.a = n;
        this.b = desk;
        this.c = runnable;
    }

    // Runs the action and refreshes the desktop; job 0 also plays a sound.
    public final void run() {
        switch (this.a) {
            case 0: {
                Runnable runnable = this.c;
                T0 desk2 = this.b;
                desk2.a.Y0.g("sv_select.ogg");
                runnable.run();
                desk2.i();
                return;
            }
            default: { // 1
                T0 desk = this.b;
                desk.getClass();
                this.c.run();
                desk.i();
                return;
            }
        }
    }
}
