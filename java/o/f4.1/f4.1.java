package o;

// Opens a Steam community page of a game (X4.c is the id) in the browser panel:
// 0 = main page, 1 = discussions, other = workshop.
public final /* synthetic */ class f4 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ X4 c;

    // Stores menu, game and page.
    public /* synthetic */ f4(J4 menu, X4 game, int action) {
        this.a = action;
        this.b = menu;
        this.c = game;
    }

    // Selects browser mode 1 and opens the address.
    @Override
    public final void run() {
        this.b.g0 = 1;
        switch (this.a) {
            case 0:
                this.b.s5("https://steamcommunity.com/app/" + this.c.c);
                return;
            case 1:
                this.b.s5("https://steamcommunity.com/app/" + this.c.c + "/discussions/");
                return;
            default:
                this.b.s5("https://steamcommunity.com/app/" + this.c.c + "/workshop/");
                return;
        }
    }
}
