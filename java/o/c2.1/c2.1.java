package o;

/** Lambdas of the menu with two numbers, chosen by a. Suggested name: MenuChoice. */
public final class c2 implements Runnable {
    public final int a;
    public final J4 b;
    public final int c;
    public final int d;

    // Keeps the menu, the two numbers and the case number.
    public c2(J4 menu, int first, int second, int which) {
        this.a = which;
        this.b = menu;
        this.c = first;
        this.d = second;
    }

    // 0 K7, 1 and 2 change one value of the list O0/Z5, 3 page and tab, other: tab Z1 or Y1.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.K7(this.c, this.d);
                return;
            case 1: {
                int[] values = menu.O0();
                values[this.c] = this.d;
                menu.Z5(values);
                return;
            }
            case 2: {
                int[] values = menu.O0();
                values[this.c] = this.c == 4 ? Math.round(J4.xa[this.d] * 100.0f) : this.d;
                menu.Z5(values);
                return;
            }
            case 3:
                menu.t5(this.c);
                menu.X1 = Math.max(0, Math.min(J4.la[this.c].length + -1, this.d));
                menu.R4(menu.N3);
                return;
            default:
                if (this.c == 1) {
                    menu.Z1 = this.d;
                } else {
                    menu.Y1 = this.d;
                }
                menu.a2 = 0;
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
        }
    }
}
