// FRAGMENT
// Applies a setting right after it was changed (key = preference name). menu_ver is the theme and is read into r.
// Suggested name: onSettingChanged
public final void R5(String key) {
    key.getClass();
    switch (key) {
        case "auto_connections":
            if (!this.C4()) {
                return;
            }
            B98: {
                boolean showConnections = this.a1.getBoolean("auto_connections", true);
                if (!showConnections) {
                    I4 sidePanel = this.M3[2];
                    if (sidePanel.b && sidePanel.a == D4.r) {
                        sidePanel.b = false;
                        sidePanel.d = 0.0f;
                        break B98;
                    }
                }
                if (showConnections) {
                    I4[] panels = this.M3;
                    if (!panels[2].b && !panels[1].b) {
                        I4 connections = new I4();
                        panels[2] = connections;
                        connections.a = D4.r;
                        connections.b = true;
                        connections.i = this.F1;
                        connections.d = 0.0f;
                    }
                }
            }
            this.R4(J4.L9[2]);
            return;
        case "st_sort":
        case "st_cat":
            this.B6.clear();
            this.R4(this.N3);
            return;
        case "text_size":
        case "bold_text":
            this.j0();
            for (int panel = 0; panel < 8; panel++) {
                this.R4(panel);
            }
            return;
        case "cap_indicator":
            this.R4(1);
            return;
        case "tz_idx":
            this.R4(1);
            this.R4(this.N3);
            return;
        case "menu_ver":
            this.r = J4.questMenu(a.b(this.a1, "menu_ver", 0, 7, 0));
            V4 sounds = this.Y0;
            int theme = this.r;
            sounds.getClass();
            int soundTheme = Math.max(0, Math.min(7, theme));
            sounds.o = soundTheme;
            sounds.c(soundTheme);
            this.j1.clear();
            this.j0();
            this.k0();
            f0 browser = this.f9;
            if (browser != null) {
                browser.o();
            }
            B80: {
                if (this.r == 1) {
                    if (this.a1.getBoolean("auto_connections", true)) {
                        I4[] panels2 = this.M3;
                        if (!panels2[2].b && !panels2[1].b) {
                            I4 mainPanel = panels2[0];
                            if (mainPanel.b) {
                                D4 mainKind = mainPanel.a;
                                if (mainKind == D4.p || mainKind == D4.h) {
                                    break B80;
                                }
                            }
                            I4 connections2 = new I4();
                            panels2[2] = connections2;
                            connections2.a = D4.r;
                            connections2.b = true;
                            connections2.i = this.F1;
                            connections2.d = 0.0f;
                        }
                    }
                } else {
                    I4 sidePanel2 = this.M3[2];
                    if (sidePanel2.b && sidePanel2.a == D4.r) {
                        sidePanel2.b = false;
                        sidePanel2.d = 0.0f;
                    }
                }
            }
            for (int panel = 0; panel < 8; panel++) {
                this.R4(panel);
            }
            return;
        case "sr_speed":
            if (this.a1.getBoolean("screen_reader", false)) {
                this.c7("Screen reader speed updated");
                return;
            }
            return;
        case "lib_filter_def":
            this.Y1 = a.b(this.a1, "lib_filter_def", 0, 4, 0);
            return;
        case "auto_sleep":
            this.s7(J4.Q9[a.b(this.a1, "auto_sleep", 1, 4, 0)]);
            return;
        case "theme":
        case "high_contrast":
            this.k0();
            f0 browser2 = this.f9;
            if (browser2 != null) {
                browser2.o();
            }
            for (int panel = 0; panel < 8; panel++) {
                this.R4(panel);
            }
            return;
        case "lib_sort_def":
            this.Z1 = a.b(this.a1, "lib_sort_def", 0, 1, 0);
            return;
        case "guard_color":
            this.i5.r();
            return;
        case "screen_reader":
            if (this.a1.getBoolean("screen_reader", false)) {
                this.c7("Screen reader enabled");
                return;
            }
            TextToSpeech speech = this.G5;
            if (speech != null) {
                try {
                    speech.stop();
                } catch (Throwable error) {
                    // ignored
                }
            }
            return;
        default:
            return;
    }
}
