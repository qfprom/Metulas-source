package o;

// Decompiled from o/y4.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for store downloads.
public final class y4 implements Runnable {
    public final int a;
    public final w4 b;
    public final H5 c;
    public final String d;

    // Keeps the values for run().
    public y4(w4 w4Obj, H5 game, String text, int n) {
        this.a = n;
        this.b = w4Obj;
        this.c = game;
        this.d = text;
    }

    // 0: show an error; 1: open the download page.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 shell2 = this.b.a;
                shell2.Y0.g("ui_select_neg_m.ogg");
                String text2 = this.c.b;
                StringBuilder stringBuilder = new StringBuilder();
                shell2.U6(stringBuilder.append(text2).append(": ").append(this.d).toString());
                shell2.R4(shell2.N3);
                return;
            }
            default: { // 1
                w4 w4Obj = this.b;
                w4Obj.getClass();
                String text = a.m("Opening download page for ", this.c.b);
                J4 shell = w4Obj.a;
                shell.U6(text);
                shell.s5(this.d);
                shell.R4(shell.N3);
                return;
            }
        }
    }
}
