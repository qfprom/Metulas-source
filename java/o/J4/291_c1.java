// FRAGMENT
// Runs the action of a settings row, keyed by its text id. "url:..." opens the address in the browser.
// Suggested name: runRowAction
public final void c1(String actionId) {
    if (actionId.startsWith("url:")) {
        this.s5(actionId.substring(4));
        return;
    }
    switch (actionId) {
        case "guardian":
            this.H4();
            break;
        case "explore":
            this.p5(D4.k);
            break;
        case "calibrate":
            this.U6("Thumbstick calibration runs in your headset\'s own Settings.");
            break;
        case "people":
            this.p5(D4.n);
            break;
        case "airlink":
            this.G4();
            break;
        case "record":
            this.b8();
            v5 web = this.d0;
            if (web != null) {
                web.c.i = 0.0;
            }
            break;
        case "recenter":
            this.f6();
            break;
        case "open_avatar":
            this.r5();
            break;
        case "bug":
            this.U6("Thanks. Problems are reported from your headset\'s own Settings.");
            break;
        case "exit":
            Activity activity = this.X0;
            Objects.requireNonNull(activity);
            activity.runOnUiThread(new Q3(activity, 0));
            break;
        case "nacc":
            this.w5();
            break;
        case "guardian_meta":
            this.T3();
            break;
        case "guardian_page":
            this.p5(D4.m);
            break;
        case "photo":
            this.P7();
            break;
        case "check_updates":
            this.U6("Your headset installs updates itself. Metulas is up to date.");
            break;
        case "lib_reset":
            this.a1.edit().remove("lib_sort_def").remove("lib_filter_def").apply();
            this.Z1 = 0;
            this.Y1 = 0;
            this.Y0.g("sv_select.ogg");
            this.U6("Library filters reset");
            break;
        case "guardian_clear":
            this.i5.n();
            this.d6();
            if (this.C4()) {
                this.U6("Boundary history cleared");
            } else {
                this.U6("Guardian history cleared");
            }
            break;
        case "lang_settings":
            if (!this.B5("android.settings.LOCALE_SETTINGS")) {
                this.U6("Language settings aren\'t available.");
            }
            break;
        case "a11y_settings":
            if (!this.B5("android.settings.ACCESSIBILITY_SETTINGS")) {
                this.U6("Accessibility settings aren\'t available.");
            }
            break;
        case "power_off":
            L2 power = this.h5;
            power.b = 1;
            J4 menu = power.a;
            power.c = menu.F1;
            menu.Y0.g("ui_appear2");
            menu.Q5(true);
            break;
        case "caption_settings":
            if (!this.B5("android.settings.CAPTIONING_SETTINGS") && !this.B5("android.settings.ACCESSIBILITY_SETTINGS")) {
                this.U6("Caption settings aren\'t available.");
            }
            break;
        case "guardian_settings":
            this.p5(D4.c);
            this.W1 = 2;
            this.X1 = 0;
            this.l2 = 0.0f;
            break;
        case "display_settings":
            if (!this.B5("android.settings.DISPLAY_SETTINGS")) {
                this.U6("Display settings aren\'t available.");
            }
            break;
        case "date_settings":
            if (!this.B5("android.settings.DATE_SETTINGS")) {
                this.U6("Date settings aren\'t available.");
            }
            break;
        case "redo_setup":
            SharedPreferences prefs = this.a1;
            prefs.edit().putBoolean("welcomed", false).putBoolean("setup_again", true).putInt("setup_was", prefs.getInt("menu_ver", 0)).putInt("setup_ver", -1).putInt("setup_page", 2).putInt("setup_step", 0).commit();
            this.s6(this.r);
            break;
        case "bluetooth":
            if (!this.B5("android.settings.BLUETOOTH_SETTINGS")) {
                this.U6("Bluetooth settings aren\'t available.");
            }
            break;
        default:
            break;
    }
    this.R4(this.N3);
}
