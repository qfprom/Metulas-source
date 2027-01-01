package o;

// Decompiled from o/E3. Names are the obfuscated ones.
// Runnable for the game store.
public final class E3 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c;
    public final H5 d;

    // Keeps the values for run().
    public E3(J4 shell, boolean flag, H5 game, int n) {
        this.a = n;
        this.b = shell;
        this.c = flag;
        this.d = game;
    }

    // Calls J4.K or J4.g with a game.
    public final void run() {
        switch (this.a) {
            case 0: {
                boolean flag2 = this.c;
                H5 game2 = this.d;
                J4 shell2 = this.b;
                J4.K(shell2, flag2, game2);
                return;
            }
            default: { // 1
                boolean flag = this.c;
                H5 game = this.d;
                J4 shell = this.b;
                J4.g(shell, flag, game);
                return;
            }
        }
    }
}
