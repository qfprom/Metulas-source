// FRAGMENT
// Runs once after the boot: resumes the web share, then starts the setup wizard or opens the first windows.
// Suggested name: openStartPages.
public final void d0() {
    long sinceWebShare = System.currentTimeMillis() - this.a1.getLong("webshare_live", 0L);
    if (sinceWebShare > 0L && sinceWebShare < 600000L) {
        T0 server = this.Y0();
        server.getClass();
        server.F = SystemClock.uptimeMillis();
        server.c.j();
    }
    if (P2.w(this.a1) || this.a1.getInt("setup_ver", -1) >= 0 && !this.x4()) {
        P2 setup = this.g5;
        if (P2.w(setup.a.a1)) {
            setup.b = 1;
            setup.c = a.b(setup.a.a1, "setup_page", 0, 2, 0);
            setup.d = setup.a.a1.getInt("setup_was", -1);
        } else {
            setup.b = 2;
            if ((setup.a.r == 2 || setup.a.r == 3) && !setup.a.a1.contains("home_env")) {
                setup.a.a1.edit().putString("home_env", "dome").apply();
            }
            // O2 = one setup step: type, title, text, video, first button, second button.
            // g = environment phase, h and i = two numbers of the step (times in ms or an index). UNSURE: meaning of g, h and i.
            O2[] steps = new O2[0];
            if (setup.a.v4()) {
                // LEFT OUT: Home 1.0 / Rift
            } else if (setup.a.r == 3) {
                O2 step15 = new O2(30, null, null, null, "Continue in English", null);
                step15.g = 5;
                O2 step16 = new O2(31, "Download the Oculus App", "www.oculus.com/app", null, null, null);
                step16.g = 5;
                O2 step17 = new O2(32, "Updating your Headset", "You will be notified on your phone when your headset is ready.", null, null, null);
                step17.g = 5;
                O2 step18 = new O2(33, null, null, "v1/quest_nux_fit_fit_and_horizontal.mp4", null, null);
                step18.g = 5;
                O2 step19 = new O2(25, null, null, null, null, null);
                step19.g = 5;
                O2 step20 = new O2(33, null, null, "v1/quest_nux_fit_vertical.mp4", null, null);
                step20.g = 5;
                O2 step21 = new O2(25, null, null, null, null, null);
                step21.g = 5;
                step21.h = 1;
                step21.i = 0;
                O2 step22 = new O2(33, null, null, "v1/quest_nux_fit_transition.mp4", null, null);
                step22.g = 5;
                O2 step23 = new O2(34, "HEALTH & SAFETY WARNING!", "Read and follow all warnings and instructions included with the Oculus Quest before use. Oculus Quest should be adjusted for each user. Not for use by children under 13. Remain seated or stationary when using the Oculus Quest. Stop use if you experience any discomfort or health reactions. More at www.oculus.com/warnings", null, "Acknowledge", null);
                step23.g = 5;
                O2 step24 = new O2(35, "Welcome to the Guardian System Setup", "The Guardian System helps you stay within your cleared play area. To begin setup, pick up your controllers and press Continue.", null, "Continue", null);
                step24.g = 5;
                O2 step25 = new O2(35, "Guardian System Boundary Set", "This is your Guardian System boundary. Make sure this area is clear each time you enter VR. You can adjust this at any time in your settings.", null, "Done", null);
                step25.g = 5;
                step25.h = 1;
                step25.i = 0;
                steps = new O2[] {step15, step16, step17, step18, step19, step20, step21, step22, step23, step24, step25};
            } else if (setup.a.r == 2) {
                O2 step26 = new O2(10, null, null, "v17/hmd_charging.mp4", null, null);
                step26.g = 0;
                O2 step27 = new O2(11, null, null, "v17/controller_batteries.mp4", null, null);
                step27.g = 0;
                O2 step28 = new O2(20, null, null, "v17/headset_fit.mp4", null, null);
                step28.g = 0;
                O2 step29 = new O2(12, null, null, "v17/controller_orientation.mp4", null, null);
                step29.g = 0;
                O2 step30 = new O2(21, null, null, null, null, null);
                step30.g = 0;
                O2 step31 = new O2(22, "Oculus Quest Setup", "Please stay seated for setup.", null, "Continue", null);
                step31.g = 0;
                O2 step32 = new O2(18, "No Wi-Fi Connection", "Please connect to a Wi-Fi network to continue setup.", null, "Wi-Fi Settings", "Not Now");
                step32.g = 0;
                O2 step33 = new O2(24, null, null, null, null, null);
                step33.g = 0;
                O2 step34 = new O2(23, "Update Complete", "Next you\u2019ll get to know your device and home environment.", null, "Continue", null);
                step34.g = 3;
                O2 step35 = new O2(14, "Headset Fit", "Make sure the bottom strap of your headset sits comfortably at the base of your head.", "v17/fit_and_focus_fit.mp4", "Continue", null);
                step35.g = 3;
                O2 step36 = new O2(14, "Clarity", "Tilt or reposition the headset against your face to improve clarity.", "v17/fit_and_focus_clarity.mp4", "Calibrate", null);
                step36.g = 3;
                O2 step37 = new O2(25, null, null, null, null, null);
                step37.g = 5;
                O2 step38 = new O2(14, "Lens Spacing", "Use the slider on the bottom left of the headset to align the lenses with your eyes.", "v17/fit_and_focus_focus.mp4", "Calibrate", null);
                step38.g = 3;
                O2 step39 = new O2(25, null, null, null, null, null);
                step39.g = 5;
                step39.h = 1;
                step39.i = 0;
                O2 step40 = new O2(3, null, null, "v17/health_and_safety.mp4", "Acknowledge", null);
                step40.g = 3;
                O2 step41 = new O2(4, "Create Guardian Boundary", "Guardian is an Oculus safety feature that helps you stay within your play area. The virtual boundary you create will appear in VR to alert you when you get close to it.", "v17/guardian_setup.mp4", "Continue", null);
                step41.g = 3;
                O2 step42 = new O2(16, "Show Universal Menu", "Press the Oculus button once to access the universal menu.", "v17/oculus_button.mp4", "Press Oculus Button", null);
                step42.g = 3;
                O2 step43 = new O2(23, "Welcome", "This is your VR home environment.", null, "Continue", null);
                step43.g = 4;
                steps = new O2[] {step26, step27, step28, step29, step30, step31, step32, step33, step34, step35, step36, step37, step38, step39, step40, step41, step42, step43};
            } else {
                int version = setup.a.r;
                boolean hasAvatarStep = setup.a.J7();
                boolean isV57 = version == 1;
                String button = isV57 ? "Meta" : "Meta Quest";
                O2 step44 = new O2(10, null, null, "quest/hmd_charging.mp4", null, null);
                step44.g = 0;
                O2 step45 = new O2(11, "oculus.com/pairing", null, "quest/controller_batteries.mp4", null, null);
                step45.g = 0;
                O2 step46 = new O2(12, null, null, "quest/controller_orientation.mp4", null, null);
                step46.g = 0;
                O2 step47 = new O2(17, null, null, "quest/controller_navigation.mp4", null, null);
                step47.g = 0;
                O2 step48 = new O2(13, "Check Clarity", "Adjust the headset on your face until you can see the screen clearly.", "quest/clarity.mp4", "Continue", null);
                step48.g = 0;
                step48.h = 3000;
                step48.i = 4500;
                O2 step49 = new O2(13, "Adjust Lens Spacing if Needed", "If the screen is blurry, remove your headset and move the lenses left or right to find the clearest view.", "quest/lens_spacing.mp4", "Continue", null);
                step49.g = 0;
                step49.h = 3000;
                step49.i = 6000;
                O2 step50 = new O2(15, "Please Stay Seated for Setup", "Find a seat with space to move your arms before continuing.", null, "Continue", null);
                step50.g = 0;
                O2 step51 = new O2(18, "No Wi-Fi Connection", "Please connect to a Wi-Fi network to continue setup.", null, "Wi-Fi Settings", "Not Now");
                step51.g = 1;
                O2 step52 = new O2(3, null, null, "quest/health_and_safety.mp4", "Acknowledge", null);
                step52.g = 1;
                O2 step53 = new O2(2, "Your Headset is Updating to the Latest Software", null, "quest/ota_headset.mp4", null, null);
                step53.g = 1;
                O2 step54 = new O2(4, isV57 ? "Create Boundary" : "Create Guardian Boundary", (isV57 ? "A boundary" : "Guardian").concat(" is a Quest safety feature that helps you stay within your play area. The virtual boundary you create will appear in VR to alert you when you get close to it."), "quest/guardian_setup.mp4", "Continue", null);
                step54.g = 2;
                O2 step55 = new O2(14, "Reset Your View", a.i("To try it, turn your head in a different direction, then press and hold the ", button, " button to recenter the screen."), "quest/oculus_button_recenter.mp4", "Continue", null);
                step55.g = 2;
                O2 step56 = new O2(16, "Device Setup Complete", a.i("To view your home environment and universal menu, press the button now. You can press the ", button, " button to exit apps and return to the universal menu anytime."), "quest/oculus_button.mp4", isV57 ? "Press the Meta button to finish" : a.i("Press the ", button, " Button"), null);
                step56.g = 2;
                ArrayList stepList = new ArrayList(Arrays.asList(new O2[] {step44, step45, step46, step47, step48, step49, step50, step51, step52, step53, step54, step55, step56}));
                if (hasAvatarStep) {
                    int avatarIndex = stepList.size() - 2;
                    O2 step57 = new O2(6, "Avatar", null, null, null, null);
                    step57.g = 2;
                    stepList.add(avatarIndex, step57);
                }
                steps = (O2[]) stepList.toArray(new O2[0]);
            }
            setup.e = steps;
            setup.f = a.b(setup.a.a1, "setup_step", 0, steps.length - 1, 0);
        }
        J4 shell = setup.a;
        setup.g = shell.F1;
        shell.R4(2);
        I4[] setupSlots = this.M3;
        I4 setupWindow = setupSlots[0];
        setupWindow.b = true;
        this.R1 = D4.h;
        setupWindow.a = D4.h;
        double openTime = this.F1;
        this.S3 = openTime;
        setupWindow.i = openTime;
        setupSlots[1].b = false;
        setupSlots[2].b = false;
    } else if (this.C4()) {
        this.g8();
        I4[] homeSlots = this.M3;
        I4 exploreWindow = homeSlots[0];
        exploreWindow.b = true;
        exploreWindow.a = D4.k;
        exploreWindow.i = this.F1;
        exploreWindow.n = 1624;
        exploreWindow.o = 1040;
        homeSlots[1].b = false;
        if (this.a1.getBoolean("auto_connections", true)) {
            I4 connectionsWindow = this.M3[2];
            connectionsWindow.b = true;
            connectionsWindow.a = D4.r;
            connectionsWindow.i = this.F1;
            connectionsWindow.n = 540;
            connectionsWindow.o = 1040;
        } else {
            this.M3[2].b = false;
        }
        this.u0(0);
        for (int slot = 0; slot < 3; slot++) {
            this.R4(J4.L9[slot]);
        }
    } else if (this.x4()) {
        // LEFT OUT: Steam
    }
    this.V6(true);
    this.N1 = 1.0f;
    if (!this.w4() && this.a1.getBoolean("auto_sec_upd", true) && !this.E6) {
        this.N6 = true;
        this.B0();
    }
    if (!this.w4()) {
        this.W4();
    }
}
