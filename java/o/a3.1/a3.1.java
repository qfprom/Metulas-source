package o;

import java.util.ArrayList;

// Decompiled from o/a3.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable for store clicks on one game (c).
public final class a3 implements Runnable {
    public final int a;
    public final J4 b;
    public final H5 c;

    // Keeps the values for run().
    public a3(J4 shell, H5 game, int n) {
        this.a = n;
        this.b = shell;
        this.c = game;
    }

    // Runs job a for the game.
    public final void run() {
        String text;
        String text2;
        String text3;
        switch (this.a) {
            case 0: {
                J4 shell12 = this.b;
                H5 game8 = this.c;
                shell12.getClass();
                if (game8.A != null) {
                    text3 = game8.A;
                } else {
                    text3 = "Downloading\u2026";
                }
                shell12.U6(text3);
                return;
            }
            case 1: {
                J4.W(this.b, this.c);
                return;
            }
            case 2: {
                J4 shell11 = this.b;
                shell11.V3.H(this.c);
                shell11.Y0.g("sv_select.ogg");
                shell11.R4(shell11.N3);
                return;
            }
            case 3: {
                this.b.A5(this.c);
                return;
            }
            case 4: {
                J4.h(this.b, this.c);
                return;
            }
            case 5: {
                J4 shell10 = this.b;
                H5 game7 = this.c;
                shell10.z9 = game7;
                shell10.V3.i(game7);
                shell10.p5(D4.o);
                return;
            }
            case 6: {
                H5 game6 = this.c;
                J4 shell9 = this.b;
                shell9.z9 = game6;
                shell9.J = 0;
                shell9.V3.i(game6);
                shell9.Y0.g("sv_select.ogg");
                shell9.R4(shell9.N3);
                return;
            }
            case 7: {
                J4 shell8 = this.b;
                ArrayList arrayList2 = shell8.j0;
                H5 game5 = this.c;
                arrayList2.remove(game5);
                arrayList2.add(0, game5);
                if (arrayList2.size() > 5) {
                    arrayList2.remove((arrayList2.size() - 1));
                }
                shell8.z9 = game5;
                shell8.l0 = 0;
                shell8.a0 = 0.0f;
                shell8.Y0.g("steam_detail_in");
                shell8.R4(shell8.N3);
                return;
            }
            case 8: {
                J4.q(this.b, this.c);
                return;
            }
            case 9: {
                J4 shell7 = this.b;
                shell7.z9 = this.c;
                shell7.l0 = 0;
                shell7.a0 = 0.0f;
                shell7.Y0.g("steam_detail_in");
                shell7.R4(shell7.N3);
                return;
            }
            case 10: {
                H5 game4 = this.c;
                J4 shell6 = this.b;
                shell6.z9 = game4;
                shell6.l0 = 0;
                shell6.Y0.g("steam_detail_in");
                shell6.R4(shell6.N3);
                return;
            }
            case 11: {
                J4 shell5 = this.b;
                ArrayList arrayList = shell5.j0;
                H5 game3 = this.c;
                arrayList.remove(game3);
                arrayList.add(0, game3);
                shell5.z9 = game3;
                shell5.l0 = 0;
                shell5.a0 = 0.0f;
                shell5.p5(D4.o);
                shell5.Y0.g("steam_detail_in");
                shell5.R4(shell5.N3);
                return;
            }
            case 12: {
                J4 shell4 = this.b;
                boolean flag = shell4.V3.H(this.c);
                if (flag) {
                    text = "steam_toggle_on";
                } else {
                    text = "steam_toggle_off";
                }
                shell4.Y0.g(text);
                if (flag) {
                    text2 = "Added to Wishlist";
                } else {
                    text2 = "Removed from Wishlist";
                }
                shell4.U6("Store: ".concat(text2));
                shell4.R4(shell4.N3);
                return;
            }
            case 13: {
                J4 shell3 = this.b;
                H5 game2 = this.c;
                shell3.z9 = game2;
                shell3.J = 0;
                shell3.V3.i(game2);
                shell3.Y0.g("sv_select.ogg");
                shell3.p5(D4.o);
                return;
            }
            case 14: {
                J4 shell2 = this.b;
                shell2.r9 = false;
                shell2.A5(this.c);
                return;
            }
            default: { // 15
                J4 shell = this.b;
                H5 game = this.c;
                shell.z9 = game;
                shell.V3.i(game);
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
        }
    }
}
