package o;

// Collected lambdas of the first setup o.P2.
public final class N2 implements Runnable {
    public final int a; // synthetic: which lambda
    public final P2 b;  // synthetic

    public N2(P2 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        P2 setup = this.b;
        J4 shell = setup.a;
        switch (this.a) {
            case 0: // Continue: next step
                shell.Y0.g("sv_select.ogg");
                setup.N(setup.f + 1);
                return;
            case 1: // Wi-Fi
                shell.Y0.g("sv_select.ogg");
                shell.l7("wifi_panel");
                return;
            case 2:
                shell.Y0.g("sv_select.ogg");
                setup.K(true);
                return;
            case 3: // next step (case 12), first through i5.B when x4() is false; same as case 11
            case 11: {
                shell.Y0.g("sv_select.ogg");
                N2 next = new N2(setup, 12);
                if (shell.x4()) {
                    next.run();
                } else {
                    shell.i5.B(next);
                }
                return;
            }
            case 4:
                shell.y5("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION");
                return;
            case 5:
                shell.y5("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                return;
            case 6:
                shell.y5("android.settings.action.MANAGE_WRITE_SETTINGS");
                return;
            case 7: // back to page 0
                shell.Y0.g("sfx_back.ogg");
                setup.t(0);
                return;
            case 8: // on to page 2
                shell.Y0.g("sv_select.ogg");
                setup.t(2);
                return;
            case 9:
                setup.c();
                return;
            case 10:
                shell.Y0.g("sv_select.ogg");
                return;
            case 12: // next step without a sound
                setup.N(setup.f + 1);
                return;
            case 13:
                shell.v5("setup_name", null);
                return;
            case 14:
                shell.v5("setup_pass", null);
                return;
            case 15: // log in to an account that exists: opens the login form
                shell.E0();
                shell.M7 = true;
                shell.N7 = true;
                shell.O7 = "";
                shell.P7 = "";
                shell.Q7 = "";
                shell.R7 = false;
                shell.S7 = false;
                shell.Y0.g("sv_select.ogg");
                shell.R4(2);
                return;
            case 16: // go on as a guest
                shell.a1.edit().putBoolean("guest_mode", true).putString("profile_name", "").apply();
                shell.L7 = ""; // J4 has a field L7 and a method L7
                if (shell.d1 != null) {
                    shell.d1.s0(true);
                }
                shell.Y0.g("sv_select.ogg");
                if (setup.b == 1 && setup.c == 0) {
                    setup.t(1);
                }
                return;
            case 17: { // make a profile with the typed name; a password of 4 or more characters also makes a backup
                boolean noName = shell.a1.getString("profile_name", "").trim().isEmpty();
                V4 sounds = shell.Y0;
                if (noName) {
                    shell.K7 = "Choose a name first";
                    sounds.g("ui_select_neg_m.ogg");
                    shell.v5("setup_name", null);
                    return;
                }
                shell.E0();
                shell.a1.edit().putBoolean("guest_mode", false).apply();
                shell.L7();
                shell.B6();
                T4 account = shell.d1;
                if (account != null) {
                    account.s0(false);
                    account.U();
                    if (shell.L7.length() >= 4) {
                        String typed = shell.L7;
                        shell.L7 = "";
                        account.q0(typed, new p3(shell, 5));
                    }
                }
                sounds.g("sv_select.ogg");
                if (setup.b == 1 && setup.c == 0) {
                    setup.t(1);
                }
                return;
            }
            case 18: // Back on the first page
                if (shell.a1.getBoolean("setup_again", false)) {
                    setup.f();
                } else {
                    shell.Y0.g("sfx_back.ogg");
                    setup.t(1);
                }
                return;
            case 30: // not in the original: closes the credit popup
                shell.a1.edit().putBoolean("re_credit_seen", true).apply();
                shell.Y0.g("sv_select.ogg");
                shell.R4(2);
                return;
            case 31: // not in the original: switch "Skip setup" of the menu page
                shell.a1.edit().putBoolean("skip_setup", !shell.a1.getBoolean("skip_setup", false)).apply();
                shell.Y0.g("sv_select.ogg");
                shell.R4(2);
                return;
            case 32: // not in the original: switch "No boundary" of the menu page
                shell.i5.setRemoved(!shell.a1.getBoolean("no_boundary", false));
                shell.Y0.g("sv_select.ogg");
                shell.R4(2);
                return;
            default: // start the setup of the chosen menu version d
                if (setup.d < 0) {
                    return;
                }
                shell.Y0.g("ui_success_01.ogg");
                if (shell.a1.getBoolean("skip_setup", false)) { // not in the original: what the setup film saves, without the film
                    if ((setup.d == 2 || setup.d == 3) && !shell.a1.contains("home_env")) {
                        shell.a1.edit().putString("home_env", "dome").apply();
                    }
                    P2.j(shell.a1);
                    shell.s6(setup.d);
                    return;
                }
                shell.a1.edit().putInt("setup_ver", setup.d).putInt("setup_page", 0).putInt("setup_step", 0)
                        .putBoolean("usage_asked", true).commit();
                shell.s6(setup.d);
                return;
        }
    }
}
