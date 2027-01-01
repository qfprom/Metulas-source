// FRAGMENT
// One step of the whole menu (on the menu thread): advances all animations, redraws dirty panels and returns the frame values.
// deltaSeconds is the time since the last step (capped at 0.1 s). The result has 53 floats and is read by the native frame call.
// Suggested name: updateFrame
public final float[] J3(float deltaSeconds) {
    float dt = deltaSeconds <= 0.1f ? deltaSeconds : 0.1f;
    if (this.i4 != null) {
        return this.v6(dt);
    }
    float coverAlpha;
    double dtSeconds;
    B28: {
        dtSeconds = (double) dt;
        this.F1 += dtSeconds;
        if (!this.G1) {
            if (!this.M1) {
                if (this.x4()) {
                    // LEFT OUT: Steam
                    coverAlpha = 1.0f;
                    break B28;
                }
                if (!this.H1 && this.F1 >= 0.6 && (this.Y0.d() || this.F1 > 9.0)) {
                    if (this.a1.getBoolean("boot_sound", true) && this.Y0.d()) {
                        this.Y0.f(1.0f, "startup.mp3", false);
                    }
                    this.H1 = true;
                }
                double uptime = this.F1;
                float bootAlpha = uptime < 0.6 || uptime >= 5.0 ? 0.0f : 1.0f;
                if (uptime >= 5.0) {
                    this.G1 = true;
                    this.d0();
                    this.e8(220L, 320L);
                }
                coverAlpha = bootAlpha;
                break B28;
            }
            this.G1 = true;
            this.d0();
        }
        coverAlpha = 0.0f;
    }
    if (this.Y3) {
        this.Y3 = false;
        String returnPackage = this.Z3;
        this.Z3 = null;
        String servicePackage = ReturnService.h(this.X0);
        if (returnPackage == null) {
            returnPackage = servicePackage;
        }
        boolean falseReturn = SystemClock.uptimeMillis() - this.Y2 < 2500L && returnPackage == null;
        if (this.G1 && !falseReturn) {
            B57: {
                if (ReturnService.g(this.X0)) {
                    this.v2 = null;
                    this.U2 = null;
                    this.V2 = null;
                    this.R4(1);
                    this.W4();
                } else {
                    if (returnPackage != null) {
                        s returnApp = this.D3(returnPackage);
                        if (returnApp != null) {
                            Activity activity = this.X0;
                            if (f1.j(activity, returnApp) && f1.m(activity) == 0 && !f1.q(activity)) {
                                this.v2 = null;
                                this.U2 = null;
                                this.V2 = null;
                                this.R4(1);
                                break B57;
                            }
                        }
                    }
                    if (returnPackage == null || this.D3(returnPackage) == null) {
                        String lastPackage = this.v2;
                        if (lastPackage != null && this.D3(lastPackage) != null) {
                            s lastApp = this.D3(this.v2);
                            if (lastApp != null) {
                                Activity activity2 = this.X0;
                                if (f1.j(activity2, lastApp) && f1.m(activity2) == 0 && !f1.q(activity2)) {
                                    break B57;
                                }
                            }
                            this.U2 = this.v2;
                            this.p5(D4.g);
                            this.I1 = true;
                            this.N1 = 1.0f;
                            this.O1 = 1.0f;
                            this.M3[this.O3].d = 1.0f;
                            this.J1 = true;
                            this.R4(1);
                            this.R4(this.N3);
                        }
                    } else {
                        this.V2 = returnPackage;
                        this.U2 = returnPackage;
                        this.v2 = returnPackage;
                        this.p5(D4.g);
                        this.I1 = true;
                        this.N1 = 1.0f;
                        this.O1 = 1.0f;
                        this.M3[this.O3].d = 1.0f;
                        this.J1 = true;
                        this.R4(1);
                        this.R4(this.N3);
                        this.b3.postDelayed(new F3(this, this.c3.get(), 5), 260L);
                    }
                }
            }
            this.a1.edit().remove("return_until").apply();
            if (returnPackage == null) {
                this.U3.c();
            }
            if (!this.I1) {
                this.V6(true);
            }
        }
        this.R4(this.N3);
    }
    String pendingToast = this.a4;
    if (pendingToast != null) {
        this.a4 = null;
        this.U6(pendingToast);
        this.R4(1);
    }
    this.P1 = this.G1 ? 1.0f : 0.0f;
    boolean menuVisible = this.I1;
    this.N1 = J4.m0(this.N1, menuVisible ? 1.0f : 0.0f, (menuVisible ? 6.5f : 8.0f) * dt);
    float oldMainAlpha = this.M3[0].d;
    float oldKeyboardAlpha = this.Q1;
    float oldToastAlpha = this.q2;
    this.g8();
    int slotIndex = 0;
    while (true) {
        float fadeSpeed = 7.2f;
        if (slotIndex >= 3) {
            break;
        }
        I4 panel = this.M3[slotIndex];
        float panelAlpha = panel.d;
        boolean panelOpen = panel.b;
        float panelTarget = panelOpen ? 1.0f : 0.0f;
        if (!panelOpen) {
            fadeSpeed = 9.2f;
        }
        panel.d = J4.m0(panelAlpha, panelTarget, dt * fadeSpeed);
        slotIndex += 1;
    }
    this.u0(this.O3);
    this.g7();
    boolean keyboardOpen = this.D3 && this.I1;
    this.Q1 = J4.m0(this.Q1, keyboardOpen ? 1.0f : 0.0f, (keyboardOpen ? 8.5f : 10.5f) * dt);
    if (Math.abs(this.v4) <= 6.0f) {
        this.v4 = 0.0f;
    } else {
        float newScroll = Math.max(0.0f, Math.min(this.i2, this.v4 * dt + this.h2));
        if (newScroll == this.h2) {
            this.v4 = 0.0f;
        } else {
            this.h2 = newScroll;
            this.R4(this.N3);
        }
        this.v4 *= (float) Math.exp(dtSeconds * -11.5);
    }
    if (Math.abs(this.w4) <= 6.0f) {
        this.w4 = 0.0f;
    } else {
        float newSettingsScroll = Math.max(0.0f, Math.min(this.m2, this.w4 * dt + this.l2));
        if (newSettingsScroll == this.l2) {
            this.w4 = 0.0f;
        } else {
            this.l2 = newSettingsScroll;
            this.R4(this.N3);
        }
        this.w4 *= (float) Math.exp(-11.5 * dtSeconds);
    }
    float topButtonAlpha = J4.m0(this.j2, this.M3[this.O3].b && this.R1 == D4.a && this.h2 > 140.0f ? 1.0f : 0.0f, dt * 8.0f);
    if (topButtonAlpha != this.j2) {
        this.j2 = topButtonAlpha;
        this.R4(this.N3);
    }
    float scrollTarget = this.k2;
    if (scrollTarget >= 0.0f) {
        if (Math.abs(this.h2 - scrollTarget) >= 2.0f) {
            float scrollNow = this.h2;
            this.h2 = Math.min(1.0f, dt * 14.0f) * (this.k2 - scrollNow) + scrollNow;
        } else {
            this.h2 = this.k2;
            this.k2 = -1.0f;
        }
        this.R4(this.N3);
    }
    boolean dialogOpen = this.a2 != 0 || this.u2 != null || this.e2 != null;
    if (this.x4()) {
        // LEFT OUT: Steam
    }
    if (dialogOpen && !this.r2) {
        this.p2 = 0.0f;
    }
    B140: {
        this.r2 = dialogOpen;
        if (dialogOpen) {
            float dialogAlpha = this.p2;
            if (dialogAlpha < 1.0f) {
                this.p2 = J4.m0(dialogAlpha, 1.0f, dt * 10.5f);
                this.R4(this.N3);
                break B140;
            }
        }
        if (!dialogOpen) {
            this.p2 = 0.0f;
        }
    }
    float mainAlphaBefore;
    if (this.a7() || this.A4()) {
        if (this.w2 != null) {
            float hoverIn = this.C2;
            if (hoverIn < 1.0f) {
                this.C2 = J4.m0(hoverIn, 1.0f, dt * 10.5f);
                this.R4(this.b2);
            }
        }
        if (this.x2 != null) {
            float hoverOut = this.D2;
            if (hoverOut > 0.0f) {
                this.D2 = J4.m0(hoverOut, 0.0f, dt * 7.5f);
                this.R4(this.z2);
                if (this.D2 <= 0.001f) {
                    this.x2 = null;
                    this.z2 = -1;
                }
            }
        }
        boolean pressActive;
        B159: {
            if (this.E3) {
                F4 pressedHit = this.n3;
                if (pressedHit != null) {
                    String pressedId = this.y2;
                    if (pressedId != null && pressedId.equals(pressedHit.c) && TextUtils.equals(this.w2, this.y2)) {
                        pressActive = true;
                        break B159;
                    }
                }
            }
            pressActive = false;
        }
        float pressTarget = pressActive ? 1.0f : 0.0f;
        float pressAlpha = this.E2;
        if (pressAlpha != pressTarget) {
            this.E2 = J4.m0(pressAlpha, pressTarget, dt * (pressActive ? 11.5f : 13.5f));
            this.R4(this.A2);
            if (this.E2 <= 0.001f && !pressActive) {
                this.y2 = null;
                this.A2 = -1;
            }
        }
        B176: {
            if (this.b2 == 1) {
                String dockHover = this.w2;
                if (dockHover != null && !dockHover.startsWith("grab:")) {
                    float dockHoverAlpha = this.F2;
                    if (dockHoverAlpha >= 1.0f) {
                        break B176;
                    }
                    this.F2 = J4.m0(dockHoverAlpha, 1.0f, dt * 7.2f);
                    this.R4(1);
                    break B176;
                }
            }
            if (this.F2 > 0.0f) {
                this.F2 = 0.0f;
            }
        }
        float dockGrabTarget = this.b2 == 1 && "grab:dock".equals(this.w2) || this.I3 && this.B2 == 1 ? 1.0f : 0.0f;
        float dockGrabAlpha = this.G2;
        if (dockGrabAlpha != dockGrabTarget) {
            this.G2 = J4.m0(dockGrabAlpha, dockGrabTarget, (dockGrabTarget <= 0.5f ? 6.5f : 8.0f) * dt);
            this.R4(1);
        }
        for (int barSlot = 0; barSlot < 3; barSlot++) {
            int barPanel = J4.L9[barSlot];
            float barTarget = this.b2 == barPanel && "grab:main".equals(this.w2) || this.I3 && this.B2 == barPanel ? 1.0f : 0.0f;
            float[] barAlphas = this.J2;
            float barAlpha = barAlphas[barSlot];
            if (barAlpha != barTarget) {
                barAlphas[barSlot] = J4.m0(barAlpha, barTarget, dt * (barTarget <= 0.5f ? 6.5f : 8.0f));
                this.R4(barPanel);
            }
        }
        float openAnim = this.H2;
        if (openAnim < 1.0f) {
            float openStep;
            B215: {
                float openDuration;
                if (this.u4()) {
                    openDuration = 0.396f;
                } else {
                    if (!this.x4()) {
                        openStep = dt * 6.0f;
                        break B215;
                    }
                    openDuration = 0.32f;
                }
                openStep = dt / openDuration;
            }
            this.H2 = J4.m0(openAnim, 1.0f, openStep);
            this.R4(this.N3);
        }
        if (!this.P2.isEmpty()) {
            Iterator switchIt = this.P2.keySet().iterator();
            boolean switchMoved = false;
            while (switchIt.hasNext()) {
                String switchKey = (String) switchIt.next();
                float switchValue = ((Float) this.P2.get(switchKey)).floatValue();
                Float switchTarget = (Float) this.Q2.get(switchKey);
                float switchGoal = switchTarget == null ? switchValue : switchTarget.floatValue();
                if (Math.abs(switchValue - switchGoal) <= 0.002f) {
                    if (switchValue == switchGoal) {
                        continue;
                    }
                    this.P2.put(switchKey, Float.valueOf(switchGoal));
                } else {
                    this.P2.put(switchKey, Float.valueOf(J4.m0(switchValue, switchGoal, dt * 6.5f)));
                }
                switchMoved = true;
            }
            if (switchMoved) {
                this.R4(this.N3);
            }
        }
        if (this.R2.isEmpty()) {
            mainAlphaBefore = oldMainAlpha;
        } else {
            Iterator hoverIt = this.R2.entrySet().iterator();
            boolean dockChanged = false;
            boolean windowChanged = false;
            while (hoverIt.hasNext()) {
                Map.Entry hoverEntry = (Map.Entry) hoverIt.next();
                String hoverKey = (String) hoverEntry.getKey();
                boolean isDockItem = hoverKey.startsWith("dock:") || hoverKey.startsWith("dock17:") || (hoverKey.startsWith("run:") || hoverKey.startsWith("dyn:"));
                boolean hovered = hoverKey.equals(this.w2) && (isDockItem && this.b2 == 1 || !isDockItem && this.b2 != 1);
                float hoverSpeed = this.A4() ? isDockItem ? hovered ? 5.0f : 6.0f : hovered ? 2.4f : 4.5f : hovered ? 9.5f : 7.5f;
                float keepAlpha = oldMainAlpha;
                float hoverValue = J4.m0(((Float) hoverEntry.getValue()).floatValue(), hovered ? 1.0f : 0.0f, dt * hoverSpeed);
                if (hoverValue != ((Float) hoverEntry.getValue()).floatValue()) {
                    if (isDockItem) {
                        dockChanged = true;
                    } else {
                        windowChanged = true;
                    }
                }
                if (hoverValue > 0.001f || hovered) {
                    hoverEntry.setValue(Float.valueOf(hoverValue));
                } else {
                    hoverIt.remove();
                }
                oldMainAlpha = keepAlpha;
            }
            mainAlphaBefore = oldMainAlpha;
            if (dockChanged) {
                this.R4(1);
            }
            if (windowChanged) {
                this.R4(this.N3);
            }
        }
        if (!this.S2.isEmpty() || !this.T2.isEmpty()) {
            Iterator keyFlashIt = this.S2.entrySet().iterator();
            boolean keysChanged = false;
            while (keyFlashIt.hasNext()) {
                Map.Entry flashEntry = (Map.Entry) keyFlashIt.next();
                float flashValue = Math.max(0.0f, ((Float) flashEntry.getValue()).floatValue() - 5.8f * dt);
                if (flashValue > 0.002f) {
                    flashEntry.setValue(Float.valueOf(flashValue));
                } else {
                    keyFlashIt.remove();
                }
                keysChanged = true;
            }
            Iterator keyHoverIt = this.T2.entrySet().iterator();
            while (keyHoverIt.hasNext()) {
                Map.Entry keyEntry = (Map.Entry) keyHoverIt.next();
                boolean keyHovered = this.b2 == 3 && ((String) keyEntry.getKey()).equals(this.w2);
                float keyValue = J4.m0(((Float) keyEntry.getValue()).floatValue(), keyHovered ? 1.0f : 0.0f, (keyHovered ? 14.0f : 10.0f) * dt);
                if (keyValue != ((Float) keyEntry.getValue()).floatValue()) {
                    keysChanged = true;
                }
                if (keyValue > 0.002f || keyHovered) {
                    keyEntry.setValue(Float.valueOf(keyValue));
                } else {
                    keyHoverIt.remove();
                }
            }
            if (keysChanged) {
                this.R4(3);
            }
        }
    } else {
        mainAlphaBefore = oldMainAlpha;
    }
    if (this.M3[0].d != mainAlphaBefore || this.Q1 != oldKeyboardAlpha || this.q2 != oldToastAlpha) {
        this.u4 = true;
    }
    if (this.u5 != null || this.Z0() && this.E3(D4.l) >= 0) {
        boolean browserOpen = this.Z0() && this.E3(D4.l) >= 0;
        boolean desktopShown = browserOpen && (!this.D7() || this.J0 == 101);
        this.I5(desktopShown);
        int pcSlot = this.E3(D4.s);
        this.Y0().M(browserOpen || pcSlot >= 0 || this.u4() && this.E3(D4.b) >= 0, (desktopShown || pcSlot >= 0) && this.I1 && (this.e5 || d2.f()));
        if ((browserOpen || pcSlot >= 0) && (this.F1 - this.v5 > 0.1 && this.u5.K())) {
            this.v5 = this.F1;
            int[] panelIds = J4.L9;
            if (pcSlot < 0) {
                pcSlot = this.E3(D4.l);
            }
            this.R4(panelIds[pcSlot]);
        }
    }
    int minute = (int) (System.currentTimeMillis() / 60000L);
    if (minute != this.c2) {
        this.c2 = minute;
        this.R4(1);
        int[] panelIds2 = J4.L9;
        for (int m = 0; m < 3; m++) {
            this.R4(panelIds2[m]);
        }
    }
    if (this.e5 && this.F1 - this.H9 > 8.0 && (this.E3(D4.b) >= 0 || this.E3(D4.c) >= 0)) {
        this.H9 = this.F1;
        this.d6();
    }
    if (this.t2 != null && this.F1 > this.m3) {
        this.t2 = null;
    }
    B370: {
        float toastSpeed = this.u4() ? 3.2f : this.q4() ? 4.5f : 9.0f;
        float toastAlpha = J4.m0(this.q2, this.t2 == null ? 0.0f : 1.0f, toastSpeed * dt);
        this.q2 = toastAlpha;
        if (toastAlpha > 0.005f && (this.u4() || this.x4() || this.q4())) {
            if (this.t2 != null) {
                double toastNow = this.F1;
                if (toastNow - this.l3 >= 0.72 && this.m3 - toastNow >= 0.65) {
                    break B370;
                }
            }
            this.R4(6);
        }
    }
    int countdownKind = this.Q3;
    if (countdownKind != 0) {
        int secondsLeft = 3 - (int) (this.F1 - this.T3);
        if (secondsLeft > 0 && secondsLeft != this.R3) {
            this.R3 = secondsLeft;
            this.Y0.f(1.0f, countdownKind == 1 && secondsLeft == 1 ? "camera_focus.ogg" : "Effect_Tick.ogg", false);
            this.R4(1);
        }
        if (this.F1 - this.T3 >= 3.0) {
            if (this.Q3 == 1) {
                if (!d2.c) {
                    this.J3 = true;
                } else {
                    d2.j(this, new I3(this, 26));
                }
                this.Y0.f(1.0f, "camera_click.ogg", false);
            } else {
                if (!d2.c) {
                    this.c1.r = true;
                } else {
                    this.c1.e();
                }
                this.Y0.f(1.0f, "VideoRecord.ogg", false);
            }
            this.Q3 = 0;
            this.R4(1);
            int[] panelIds3 = J4.L9;
            for (int n = 0; n < 3; n++) {
                this.R4(panelIds3[n]);
            }
        }
    }
    M1 modelView = this.X3;
    if (modelView != null && modelView.c) {
        this.R4(this.N3);
    }
    T4 social = this.d1;
    if (social != null && social.M && (this.g7 && this.E3(D4.n) >= 0)) {
        double voiceNow = this.F1;
        if (voiceNow - this.q7 >= 0.065) {
            this.q7 = voiceNow;
            int peopleSlot = this.E3(D4.n);
            if (peopleSlot >= 0) {
                this.R4(J4.L9[peopleSlot]);
            }
        }
    }
    boolean redrawAll = this.I4;
    if (redrawAll) {
        this.I4 = false;
    }
    int dirty;
    synchronized (this) {
        dirty = this.k1;
        this.k1 = 0;
    }
    if (redrawAll) {
        dirty = 255;
    }
    for (int panelId = 0; panelId < 8; panelId++) {
        if ((1 << panelId & dirty) == 0) {
            continue;
        }
        try {
            int panelSlot = J4.X6(panelId);
            int oldSlot = this.O3;
            if (panelSlot >= 0) {
                this.g8();
                this.u0(panelSlot);
            }
            Bitmap panelBitmap = this.g1[panelId];
            synchronized (panelBitmap) {
                this.g6(panelId);
            }
            if (panelSlot >= 0) {
                this.g8();
                this.u0(oldSlot);
            }
            if (redrawAll) {
                // Changes the first and last stored pixel, so that X5 sends the whole panel again.
                int[] shownPixels = this.l1[panelId];
                if (shownPixels != null && shownPixels.length > 0) {
                    synchronized (shownPixels) {
                        int[] pixels = this.l1[panelId];
                        pixels[0] ^= 1;
                        int lastPixel = pixels.length - 1;
                        pixels[lastPixel] ^= 1;
                    }
                }
            }
            this.X5(panelId);
        } catch (Throwable error) {
            Log.e("Metulas", "redraw panel " + panelId, error);
        }
    }
    this.g8();
    if (this.J1) {
        this.r1 += 1.0f;
    }
    if (this.J3) {
        this.s1 += 1.0f;
    }
    String pausedApp = this.U2;
    if (pausedApp == null) {
        pausedApp = this.Z3;
    }
    if (!Objects.equals(pausedApp, this.y6)) {
        this.y6 = pausedApp;
        if (pausedApp == null) {
            z5.b += 1;
            if (z5.a != 0) {
                z5.a = 0;
                MainActivity.nativeStill(null, 0, 0, null, 0, 0);
            }
        } else {
            z5.O(this, pausedApp);
        }
    }
    int background;
    boolean questTheme;
    boolean avatarEditor;
    B463: {
        background = pausedApp == null ? this.v3() : !this.L1 || z5.f() ? 1 : 2;
        questTheme = this.J7();
        if (questTheme && this.I1) {
            I4 mainPanel = this.M3[0];
            if (mainPanel.b && mainPanel.a == D4.p) {
                avatarEditor = true;
                break B463;
            }
        }
        avatarEditor = false;
    }
    float leftAlpha;
    float rightAlpha;
    float mirrorMode;
    float dockAlpha;
    float mainAlpha;
    B495: {
        boolean welcomeOpen = this.w4();
        dockAlpha = avatarEditor || welcomeOpen ? 0.0f : this.N1;
        mainAlpha = avatarEditor ? 0.0f : this.N1 * this.M3[0].d;
        leftAlpha = avatarEditor ? this.N1 : welcomeOpen ? 0.0f : this.M3[1].d * this.N1;
        rightAlpha = avatarEditor ? this.N1 : welcomeOpen ? 0.0f : this.N1 * this.M3[2].d;
        if (questTheme) {
            if (avatarEditor || welcomeOpen && this.g5.b() && this.a1.getBoolean("show_home_mirror", false)) {
                mirrorMode = 2.0f;
                break B495;
            }
            if (this.a1.getBoolean("show_home_mirror", false) && background == 0 && this.G1) {
                mirrorMode = 1.0f;
                break B495;
            }
        }
        mirrorMode = 0.0f;
    }
    int envIndex = this.u3();
    this.g5.M();
    if (this.g5.a()) {
        envIndex = this.g5.H(envIndex);
        mainAlpha = this.g5.R() * mainAlpha;
        background = 0;
    }
    float greyPassthrough = this.a1.getBoolean("pt_grey", false) ? 1.0f : 0.0f;
    float sceneFade = this.P1 * this.g5.G(dt);
    float pointerOn = this.N1 <= 0.5f ? 0.0f : 1.0f;
    float blackCover = this.J0();
    int chosenBackground = background;
    boolean inAvatarEditor = avatarEditor;
    int shownEnv = envIndex;
    float sceneAlpha = 0.0f;
    float introTime = 0.0f;
    int shownBackground = 0;
    boolean introPlays = false; // the old boot intro covers the scene
    boolean introEnded = false; // it ends in this frame
    boolean blank = false;      // only the cover (panel 0) is visible
    if (this.K5) {
        // Hidden intro: the clock was set to 1 January 2021 (A0).
        double introClock = this.N5 + dtSeconds;
        this.N5 = introClock;
        if (introClock < 3.0) {
            if (introClock - this.O5 >= 0.025) {
                this.O5 = introClock;
                this.R4(0);
            }
            shownEnv = introClock < 1.0 ? envIndex : 4;
            blank = true;
        } else if (introClock >= 7.95) {
            if (introClock >= 10.95) {
                this.K5 = false;
                this.L5 = false;
                this.M5 = 0.0f;
                this.a1.edit().putBoolean("auto_time", true).putLong("manual_time_offset_ms", 0L).apply();
                introEnded = true;
            } else {
                if (introClock - this.O5 >= 0.025) {
                    this.O5 = introClock;
                    this.R4(0);
                }
                blank = true;
            }
        } else {
            if (!this.L5) {
                this.L5 = true;
                this.I1 = true;
                this.N1 = 1.0f;
                this.J1 = true;
                this.r1 += 1.0f;
                this.R4(2);
                this.R4(1);
            }
            double introSeconds = this.N5 - 3.0;
            double introOffset = 0.0;
            if (introSeconds >= 3.5) {
                introOffset = Math.min(9.45, introSeconds - 3.5 + 8.0);
            }
            sceneAlpha = (float) Math.min(1.0, introSeconds / 0.42);
            introTime = (float) introOffset + 10.0f;
            pointerOn = this.N1 <= 0.5f ? 0.0f : 1.0f;
            shownEnv = 4;
            introPlays = true;
        }
    } else if (this.Y5) {
        // The same intro by chance (1 in 100, W4) after a game was closed.
        double introClock = this.a6 + dtSeconds;
        this.a6 = introClock;
        if (introClock >= 4.95) {
            if (introClock >= 7.15) {
                this.Y5 = false;
                this.Z5 = false;
                this.M5 = 0.0f;
                introEnded = true;
            } else {
                if (introClock - this.O5 >= 0.025) {
                    this.O5 = introClock;
                    this.R4(0);
                }
                blank = true;
            }
        } else {
            double introOffset = 0.0;
            if (introClock >= 3.5) {
                introOffset = Math.min(9.45, introClock - 3.5 + 8.0);
            }
            shownEnv = this.Z5 ? 4 : envIndex;
            sceneAlpha = (float) Math.min(1.0, this.a6 / 0.42);
            introTime = (float) introOffset + 10.0f;
            pointerOn = this.N1 <= 0.5f ? 0.0f : 1.0f;
            introPlays = true;
        }
    } else if (this.x4() && !this.G1) {
        // LEFT OUT: Steam (boot; only the cover is visible)
        blank = true;
    } else if (this.i6 && this.G1) {
        // An app starts: the loading picture is animated at 40 Hz.
        double loadingClock = this.k6 + dtSeconds;
        this.k6 = loadingClock;
        if (loadingClock - this.l6 >= 0.025) {
            this.l6 = loadingClock;
            this.R4(0);
        }
        blank = true;
    } else {
        float fadeIn = this.M5;
        if (fadeIn >= 1.0f) {
            sceneAlpha = sceneFade;
        } else {
            float newFadeIn = Math.min(1.0f, dt / 0.42f + fadeIn);
            this.M5 = newFadeIn;
            sceneAlpha = newFadeIn * sceneFade;
        }
        shownBackground = chosenBackground;
    }
    if (introEnded) {
        this.R4(0);
        this.R4(2);
        this.R4(1);
        shownBackground = chosenBackground;
    }
    if (introPlays) {
        coverAlpha = 0.0f;
        blackCover = 0.0f;
    }
    if (blank) {
        rightAlpha = 0.0f;
        coverAlpha = 1.0f;
        dockAlpha = 0.0f;
        pointerOn = 0.0f;
        mainAlpha = 0.0f;
        leftAlpha = 0.0f;
        blackCover = 0.0f;
    }
    float powerFade = this.h5.f(dt);
    if (powerFade < 1.0f) {
        sceneAlpha *= powerFade;
    }
    float pointerOn2;
    if (this.h5.a()) {
        mainAlpha = this.h5.g();
        pointerOn2 = this.h5.b == 2 ? 0.0f : 1.0f;
        rightAlpha = 0.0f;
        shownBackground = 0;
        coverAlpha = 0.0f;
        dockAlpha = 0.0f;
        leftAlpha = 0.0f;
        blackCover = 0.0f;
    } else {
        pointerOn2 = pointerOn;
    }
    float finalSceneAlpha = this.i5.F(dt, this.G1, this.e5 && !this.z4 && this.U2 == null) * sceneAlpha;
    float dockAlpha2;
    float finalPointerOn;
    if (!this.i5.b() || this.h5.a()) {
        finalPointerOn = pointerOn2;
        dockAlpha2 = dockAlpha;
    } else {
        mainAlpha = this.i5.G();
        dockAlpha2 = 0.0f;
        rightAlpha = 0.0f;
        coverAlpha = 0.0f;
        finalPointerOn = 1.0f;
        leftAlpha = 0.0f;
        blackCover = 0.0f;
    }
    s1 guardian = this.i5;
    if (guardian.b() || guardian.c == 14) {
        J4 guardianMenu = guardian.a;
        if (guardianMenu.L1 && !guardianMenu.s && !this.h5.a()) {
            shownBackground = 2;
        }
    }
    String callName = this.e1 == null ? "" : this.e1.b;
    String castName = this.A7;
    if (castName == null) {
        castName = "";
    }
    T4 social2 = this.d1;
    float finalDockAlpha = dockAlpha2;
    float finalIntroTime = introTime;
    float finalRightAlpha = rightAlpha;
    String badgeKey = callName + "|" + castName + "|" + this.f7 + "|" + (social2 != null && social2.C) + "|" + (this.E3(D4.e) >= 0) + "|" + (this.C4() ? 1 : 0);
    if (!badgeKey.equals(this.y5)) {
        this.y5 = badgeKey;
        this.R4(7);
    }
    float storeItem;
    float badge;
    B616: {
        badge = !this.C4() || this.K5 || this.Y5 || this.e1 == null && this.A7 == null ? 0.0f : this.N1;
        if (this.I1) {
            I4 mainPanel2 = this.M3[0];
            if (mainPanel2.b && mainPanel2.a == D4.o && (this.z9 != null && !this.K5) && !this.Y5) {
                storeItem = 1.0f;
                break B616;
            }
        }
        storeItem = 0.0f;
    }
    float outBackground;
    float placeCounter;
    float keyboardAlpha;
    float photoCounter;
    float ownRecorder;
    float badgeAlpha;
    float storeItemOpen;
    float night;
    float outEnv;
    float thumbEnv;
    float haptics;
    float handTracking;
    float captureEye;
    float captureFps;
    float scaleCounter;
    float scalePanel;
    float scaleValue;
    float indicator;
    B644: {
        outBackground = (float) shownBackground;
        placeCounter = this.r1;
        keyboardAlpha = inAvatarEditor || this.K5 || this.n8() ? 0.0f : this.N1 * this.Q1;
        photoCounter = this.s1;
        ownRecorder = this.c1.r && !CaptureService.y ? 1.0f : 0.0f;
        badgeAlpha = badge;
        storeItemOpen = storeItem;
        night = this.a1.getBoolean("night", false) ? 1.0f : 0.0f;
        outEnv = (float) shownEnv;
        thumbEnv = (float) this.T7();
        haptics = this.a1.getFloat("haptics", 1.0f);
        handTracking = this.a1.getBoolean("hand_tracking", true) ? 1.0f : 0.0f;
        captureEye = (float) this.a1.getInt("cap_eye", 0);
        captureFps = this.a1.getInt("cap_fps", 1) == 0 ? 24.0f : 36.0f;
        scaleCounter = this.t1;
        scalePanel = this.u1;
        scaleValue = this.v1;
        if (this.a1.getBoolean("cap_indicator", true)) {
            if (this.c1.r || this.c1.s || CaptureService.y) {
                indicator = 1.0f;
                break B644;
            }
            if (this.Q3 != 0) {
                indicator = 2.0f;
                break B644;
            }
        }
        indicator = 0.0f;
    }
    float controllerModel = (float) this.Q0();
    float outIndicator = indicator;
    float fullView = this.a1.getBoolean("full_view", false) ? 1.0f : 0.0f;
    float outToastAlpha = this.K5 ? 0.0f : this.N1 * this.q2;
    float browserVideo = !this.z4 || this.f9 == null || this.K5 ? 0.0f : (float) (this.g9 + 1);
    float heightOffset = (this.a1.getBoolean("adjust_height", false) ? 0.4f : 0.0f) - this.i5.l();
    if (this.K5 || this.n8()) {
        mirrorMode = 0.0f;
    }
    float partyLive;
    float avatarScale;
    float outFaceA;
    float avatarId;
    float avatarView;
    float skinTone;
    float hairColor;
    int stubbleBits;
    float outFaceB;
    float outfitColor;
    int mirrorBit;
    B673: {
        avatarId = (float) this.q0("av_id");
        avatarView = this.m8;
        skinTone = (float) this.q0("av_skin_tone");
        hairColor = (float) this.q0("av_hair_color");
        outfitColor = (float) this.q0("av_outfit_color");
        T4 social3 = this.d1;
        partyLive = social3 == null || !social3.C || (!this.d1.M || this.K5) ? 0.0f : 1.0f;
        avatarScale = this.a1.getFloat("av_scale", 1.0f);
        float faceA = (float) (this.q0("av_face_shape") & 15 | (this.q0("av_brow_shape") & 15) << 4 | (this.q0("av_eye_shape") & 15) << 8 | (this.q0("av_eye_color") & 15) << 12);
        int nose = this.q0("av_nose_shape");
        float faceB = (float) ((this.q0("av_mouth_shape") & 15) << 4 | nose & 15 | (this.q0("av_lash_style") & 15) << 8 | (this.q0("av_face_mark") & 15) << 12 | (this.q0("av_face_lines") & 15) << 16);
        int stubble = this.q0("av_stubble") & 15;
        if (questTheme) {
            outFaceB = faceB;
            outFaceA = faceA;
            stubbleBits = stubble;
            if (this.a1.getBoolean("show_home_mirror", false)) {
                mirrorBit = 16;
                break B673;
            }
        } else {
            outFaceB = faceB;
            outFaceA = faceA;
            stubbleBits = stubble;
        }
        mirrorBit = 0;
    }
    float faceC = (float) (stubbleBits | mirrorBit | (this.a1.getBoolean("hide_mirror_glass", false) ? 32 : 0));
    float colorFilter = (float) this.a1.getInt("color_filter", 0);
    float[] refreshRates = new float[]{90.0f, 72.0f, 80.0f, 90.0f, 120.0f};
    float refreshRate = refreshRates[a.b(this.a1, "refresh_rate", 0, 4, 0)];
    boolean swapSticks = this.a1.getBoolean("swap_thumbsticks", false);
    // inputFlags: 1 swapped sticks, 2 swapped menu buttons, 4 and 8 dominant hand, 16 v57, 32 direct touch, 64 free teleport,
    // 128 fast hand tracking, 2048 hand outline in passthrough, 8192 v17, 16384 v1, 32768 Home 1.0, 65536 Rift, 131072 Steam,
    // 262144 v50, 524288 stick navigation possible (y5.i), 1048576 stick navigation active (y5.c).
    float inputFlags = (float) ((this.a1.getBoolean("swap_menu_buttons", false) ? 2 : 0)
            | (swapSticks ? 1 : 0)
            | (this.a1.getInt("dominant_hand", 0) & 3) << 2
            | (this.C4() ? 16 : 0)
            | ((this.C4() || this.u4()) && this.a1.getBoolean("direct_touch", true) ? 32 : 0)
            | ((this.C4() || this.x4()) && this.a1.getBoolean("free_teleport", true) ? 64 : 0)
            | (this.C4() && this.a1.getBoolean("fast_hand_tracking", true) ? 128 : 0)
            | (this.a1.getBoolean("pt_hand_outline", true) ? 2048 : 0)
            | (this.A4() ? 8192 : 0)
            | (this.z4() ? 16384 : 0)
            | (this.q4() ? 32768 : 0)
            | (this.u4() ? 65536 : 0)
            | (this.x4() ? 131072 : 0)
            | (this.B4() ? 262144 : 0)
            | (this.o6.i() ? 524288 : 0)
            | (this.o6.c ? 0x00100000 : 0));
    if (this.n8()) {
        storeItemOpen = 0.0f;
    }
    if (this.n8()) {
        badgeAlpha = 0.0f;
    }
    float renderFlags;
    float outInputFlags;
    float outWorldScale;
    float floorMode;
    float fovScale;
    float resolutionScale;
    B742: {
        float worldScale = this.n3(null);
        fovScale = this.i3(null);
        resolutionScale = this.k3(null);
        renderFlags = this.m3();
        if (this.h5.a()) {
            outInputFlags = inputFlags;
            outWorldScale = worldScale;
            floorMode = 2.0f;
        } else {
            B741: {
                if (this.i5.b()) {
                    B739: {
                        s1 guardian2 = this.i5;
                        if (guardian2.b()) {
                            outInputFlags = inputFlags;
                            outWorldScale = worldScale;
                        } else {
                            outInputFlags = inputFlags;
                            outWorldScale = worldScale;
                            if (guardian2.c != 14) {
                                break B739;
                            }
                        }
                        J4 guardianMenu2 = guardian2.a;
                        if (guardianMenu2.L1 && !guardianMenu2.s) {
                            break B741;
                        }
                    }
                    floorMode = 1.0f;
                    break B742;
                }
                outInputFlags = inputFlags;
                outWorldScale = worldScale;
            }
            floorMode = this.g5.P();
        }
    }
    float handMode;
    B749: {
        if (!this.h5.a()) {
            if (this.i5.p()) {
                handMode = 2.0f;
                break B749;
            }
            if (!this.i5.b()) {
                handMode = this.g5.i();
                break B749;
            }
        }
        handMode = 0.0f;
    }
    float[] out = new float[53];
    out[0] = finalSceneAlpha; // home scene visibility 0..1 (setup, intro, guardian and power fades multiplied)
    out[1] = outBackground; // background mode: 0 home scene, 1 picture of the paused game, 2 passthrough
    out[2] = coverAlpha; // alpha of panel 0 (boot screen and loading cover picture)
    out[3] = finalDockAlpha; // alpha of panel 1 (dock)
    out[4] = mainAlpha; // alpha of panel 2 (main window)
    out[5] = placeCounter; // counter: +1 places the menu in front of the user again
    out[6] = finalPointerOn; // 1 if pointers belong to the menu (menu more than half visible), else 0
    out[7] = keyboardAlpha; // alpha of panel 3 (keyboard)
    out[8] = photoCounter; // counter: +1 takes a photo
    out[9] = ownRecorder; // 1 while the own recorder runs (not the Android capture service)
    out[10] = night; // night display 0/1
    out[11] = leftAlpha; // alpha of panel 4 (side window, slot 1)
    out[12] = finalRightAlpha; // alpha of panel 5 (side window, slot 2)
    out[13] = outEnv; // index of the home environment (setup can give 254 or 255)
    out[14] = thumbEnv; // environment that needs a preview picture, or -1
    out[15] = haptics; // controller vibration strength
    out[16] = handTracking; // hand tracking 0/1
    out[17] = captureEye; // eye for captures (cap_eye)
    out[18] = captureFps; // capture frame rate, 24 or 36
    out[19] = scaleCounter; // counter: +1 applies the next two values (window scale command)
    out[20] = scalePanel; // panel id for the scale command
    out[21] = scaleValue; // scale for the scale command
    out[22] = outIndicator; // capture indicator: 0 off, 1 recording, 2 countdown
    out[23] = controllerModel; // controller model number (Q0)
    out[24] = fullView; // far curved view 0/1 (full_view)
    out[25] = outToastAlpha; // alpha of panel 6 (toast)
    out[26] = browserVideo; // full-screen browser video: 0 off, else 1 + panel id
    out[27] = heightOffset; // height offset in metres
    out[28] = mirrorMode; // avatar mirror: 0 off, 1 in the home, 2 avatar editor or setup step
    out[29] = avatarId; // avatar id
    out[30] = avatarView; // avatar editor: turn of the avatar (m8, the Rotate View buttons)
    out[31] = skinTone; // avatar skin tone
    out[32] = hairColor; // avatar hair colour
    out[33] = outfitColor; // avatar outfit colour
    out[34] = blackCover; // black loading cover 1..0 (J0)
    out[35] = partyLive; // 1 while in a party with a live connection, UNSURE: T4.C and T4.M
    out[36] = avatarScale; // avatar scale
    out[37] = outFaceA; // packed: face shape | brow << 4 | eye shape << 8 | eye colour << 12
    out[38] = outFaceB; // packed: nose | mouth << 4 | lashes << 8 | face mark << 12 | face lines << 16
    out[39] = faceC; // packed: stubble | 16 home mirror on | 32 mirror glass hidden
    out[40] = colorFilter; // colour filter number
    out[41] = refreshRate; // display refresh rate in Hz
    out[42] = outInputFlags; // bit flags, see inputFlags above
    out[43] = greyPassthrough; // grey passthrough 0/1
    out[44] = finalIntroTime; // old boot intro time + 10, or 0 if it does not play
    out[45] = storeItemOpen; // 1 if a store item is open in the main window
    out[46] = badgeAlpha; // alpha of panel 7 (call and cast badge, v57 only)
    out[47] = outWorldScale; // world scale
    out[48] = fovScale; // field of view scale
    out[49] = resolutionScale; // render resolution scale
    out[50] = renderFlags; // flags from m3 (supersampling, overlay quality, smoothing and so on)
    out[51] = floorMode; // floor mode: 0 home, 1 setup or guardian, 2 power screen. UNSURE
    out[52] = handMode; // hand display mode: 0 normal, 2 setup or guardian demo. UNSURE
    boolean monoAudio = this.a1.getBoolean("mono_audio", false);
    float audioBalance = Math.max(-1.0f, Math.min(1.0f, this.a1.getFloat("audio_balance", 0.0f)));
    this.d5.f = monoAudio;
    this.d5.g = audioBalance;
    this.Y0.q = monoAudio;
    this.Y0.r = audioBalance;
    F4 tooltipHit = this.n3;
    if (tooltipHit != null && tooltipHit.d != null && (!this.r3 && this.F1 - this.p3 > 0.45)) {
        this.r3 = true;
        this.R4(3);
    }
    F4 repeatHit = this.n3;
    if (repeatHit != null && repeatHit.o && (repeatHit.e != null && this.E3) && (TextUtils.equals(this.w2, repeatHit.c) && this.F1 >= this.q3)) {
        this.n3.e.run();
        int repeatPanel = this.n3.a;
        this.q3 = this.F1 + (repeatPanel == 3 ? 0.065 : 0.14);
        this.R4(repeatPanel);
    }
    e ambience;
    String ambienceFile;
    B780: {
        ambience = this.d5;
        if (!this.n8()) {
            if (this.g5.a()) {
                if (this.G1 && this.e5 && this.a1.getBoolean("env_sounds", true)) {
                    ambienceFile = this.g5.y();
                    break B780;
                }
            } else if (!this.K5 && !this.Y5 && (this.G1 && this.e5) && (!this.z4 && chosenBackground == 0 && (this.a1.getBoolean("env_sounds", true) && this.c5[envIndex]))) {
                ambienceFile = this.e0(envIndex);
                break B780;
            }
        }
        ambienceFile = null;
    }
    ambience.d(ambienceFile);
    this.J1 = false;
    this.J3 = false;
    return out;
}
