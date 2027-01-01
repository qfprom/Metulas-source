package o;

import java.util.List;

// Opens the file viewer with a list and a position: 0 and 2 = from another panel, 1 = inside the files panel,
// other = the same as 0 and J7 = -1.
public final /* synthetic */ class k3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ List c;
    public final /* synthetic */ int d;

    // Stores menu, list, index and action.
    public /* synthetic */ k3(J4 menu, List files, int index, int action) {
        this.a = action;
        this.b = menu;
        this.c = files;
        this.d = index;
    }

    // X8 = list of the viewer, P3 = index, L8 = tab of the files panel.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.L8 = 1;
                menu.p5(D4.i);
                menu.X8 = this.c;
                menu.P3 = this.d;
                menu.R4(menu.N3);
                return;
            case 1:
                menu.Y0.g("sv_select.ogg");
                menu.X8 = this.c;
                menu.P3 = this.d;
                menu.R4(menu.N3);
                return;
            case 2:
                menu.L8 = 1;
                menu.p5(D4.i);
                menu.X8 = this.c;
                menu.P3 = this.d;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            default:
                menu.J7 = -1;
                menu.L8 = 1;
                menu.p5(D4.i);
                menu.X8 = this.c;
                menu.P3 = this.d;
                menu.R4(menu.N3);
                return;
        }
    }
}
