package o;

import com.stormwiwormpi.metulas.PartyService;

/**
 * 30 lambdas on J4 without further values. a = case, b = J4. Helper names as in r3: R4 draws a panel again,
 * U6 shows a short message, v5 opens the keyboard, p5 opens a page.
 * People page: a7 = tab, D7, E7, e7, g7, k7, l7, H7 = open parts of the page, h2 = scroll position.
 */
public final class I3 implements Runnable {
    public final int a;
    public final J4 b;

    public I3(J4 app, int which) {
        this.a = which;
        this.b = app;
    }

    // Runs the chosen case. Most cases set a field and draw the page again.
    @Override
    public final void run() {
        J4 app = this.b;
        switch (this.a) {
            case 0:
                app.U = false;
                app.s5(null);
                return;
            case 1:
                app.K = -1;
                app.p5(D4.c);
                return;
            case 2:
                app.C = 0;
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 3:
                app.C = 1;
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 4:
                app.a2 = 0;
                app.R4(app.N3);
                return;
            case 5:
                app.Y0.g("sv_select.ogg");
                app.U6("Thumbnail updated");
                for (int index = 0; index < 3; index++) {
                    app.R4(J4.L9[index]);
                }
                return;
            case 6:
                app.S = 0;
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 7:
                // Microphone of the party: T4.N follows J4.f7. UNSURE: true is probably muted.
                app.f7 = !app.f7;
                if (app.d1 != null) {
                    app.d1.N = app.f7;
                    PartyService.g(app.d1.a);
                }
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 8:
                app.a7 = 0;
                app.R4(app.N3);
                return;
            case 9:
                app.Y0.g("ui_select_neg_m.ogg");
                app.U6("Couldn't load selected image");
                return;
            case 10:
                app.a7 = 0;
                app.e7 = false;
                app.D7 = null;
                app.k7 = false;
                app.l7 = false;
                app.E7 = null;
                app.H7 = false;
                app.h2 = 0.0f;
                app.R4(app.N3);
                return;
            case 11:
                app.a7 = 2;
                app.R4(app.N3);
                return;
            case 12:
                app.a7 = 3;
                app.R4(app.N3);
                return;
            case 13:
                app.a7 = 3;
                app.e7 = false;
                app.D7 = null;
                app.k7 = false;
                app.l7 = false;
                app.E7 = null;
                app.h2 = 0.0f;
                app.R4(app.N3);
                return;
            case 14:
                app.a7 = 3;
                app.v5("people_add", null);
                app.R4(app.N3);
                return;
            case 15:
                app.g7 = true;
                app.R4(app.N3);
                return;
            case 16:
                app.l7 = !app.l7;
                app.k7 = false;
                app.E7 = null;
                app.R4(app.N3);
                return;
            case 17:
                app.U6("Cast from the Oculus mobile app or Chromecast.");
                return;
            case 18:
                app.Y0.g("sv_select.ogg");
                app.v5("url", null);
                return;
            case 19:
                app.g0 = 0;
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                app.R4(1);
                return;
            case 20:
                app.V8 = null;
                app.R4(app.N3);
                return;
            case 21:
                app.p5(D4.c);
                app.W1 = 0;
                app.X1 = 4;
                app.R4(app.N3);
                return;
            case 22:
                app.U6("Cast from the headset's system menu or Meta Horizon mobile app.");
                return;
            case 23:
                app.U6("Go Live streaming requires the Meta Horizon mobile app.");
                return;
            case 24:
                app.L8 = 1;
                app.p5(D4.i);
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            case 25:
                app.J7 = -1;
                app.R4(app.N3);
                return;
            case 26:
                app.E4.set(true);
                return;
            case 27:
            case 28:
                app.k5 = (app.k5 + 1) % 2;
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            default:
                app.Y0.g("sv_select.ogg");
                app.g5.N(app.g5.f + 1);
        }
    }
}
