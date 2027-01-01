package o;

/**
 * Switches of the settings page. a = case, b = J4, c = current value (the click sets the opposite).
 * J4.P6(key, value) saves a switch.
 */
public final class h4 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c;

    public h4(int which, J4 app, boolean value) {
        this.a = which;
        this.b = app;
        this.c = value;
    }

    // Runs the chosen case.
    @Override
    public final void run() {
        J4 app = this.b;
        boolean next = !this.c;
        switch (this.a) {
            case 0:
                app.a1.edit().putInt("refresh_rate", this.c ? 0 : 4).apply();
                app.R5("refresh_rate");
                app.R4(app.N3);
                return;
            case 1:
                app.a1.edit().putBoolean("auto_time", next).apply();
                if (next) {
                    app.a1.edit().putLong("manual_time_offset_ms", 0L).apply();
                }
                app.R4(1);
                app.R4(app.N3);
                return;
            case 2:
                app.a1.edit().putBoolean("auto_zone", next).apply();
                app.R4(1);
                app.R4(app.N3);
                return;
            case 3:
                app.a1.edit().putBoolean("auto_24hour", next).apply();
                app.R4(1);
                app.R4(app.N3);
                return;
            case 4:
                app.P6("$clock24", next);
                return;
            case 5:
                app.P6("direct_touch", next);
                return;
            case 6:
                app.P6("free_teleport", next);
                return;
            case 7:
                app.P6("auto_wake", next);
                return;
            case 8:
                app.P6("auto_connections", next);
                return;
            case 9:
                app.P6("boundaryless_mr", next);
                return;
            case 10:
                app.P6("fast_hand_tracking", next);
                return;
            case 11:
                app.P6("pt_hand_outline", next);
                return;
            case 12:
                app.P6("boot", next);
                return;
            case 13:
                app.a1.edit().putBoolean("app_sharing", next).apply();
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            default:
                // End of a download that did not finish; here c = cancelled by the user.
                app.D6 = false;
                app.L6 = 0.0f;
                app.J6 = this.c ? "Download cancelled" : "Download failed \u2014 check Wi-Fi and try again";
                if (!this.c) {
                    app.Y0.g("ui_select_neg_m.ogg");
                }
                app.R4(app.N3);
        }
    }
}
