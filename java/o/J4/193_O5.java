// FRAGMENT
// Handles one pointer sample for a surface (see the arguments below): hover, press, sliders, scroll, browser, app window and grabbing.
// panelId: 0 cover, 1 dock, 2 main window, 3 keyboard, 4 and 5 side windows, 6 toast, 7 call badge, 64 web dashboard, -1 none; x, y in panel pixels; scroll is the stick or wheel value.
// Result bits: 1 hover changed, 2 clicked, 4 panel grabbed, 8 resize grabbed (16 = handle id ends with ":r"), from bit 8 on the grabbed panel. Suggested name: handlePointer
public final int O5(int inputPanel, float x, float y, boolean pressed, float scroll) {
    boolean overlayActive = this.n8();
    if (this.g5.a() && !overlayActive) {
        P2 setup = this.g5;
        boolean setupPress = pressed && !setup.u;
        setup.u = pressed;
        if (setupPress && setup.b == 2) {
            O2[] setupSteps = setup.e;
            if (setupSteps.length != 0) {
                J4 menu = setup.a;
                if (menu.F1 - setup.g >= 1.5) {
                    int stepKind = setupSteps[setup.f].a;
                    if (stepKind == 11 || stepKind == 25 || stepKind == 31 || (stepKind == 33 || stepKind == 20) && menu.a1.getBoolean("setup_again", false)) {
                        menu.Y0.g("sv_select.ogg");
                        setup.N(setup.f + 1);
                    }
                }
            }
        }
    }
    int panelId = inputPanel;
    if (panelId == 64) {
        v5 web = this.d0;
        if (web != null && this.N1 > 0.6f) {
            float webX = x * 1.5f;
            float webY = y * 1.5f;
            boolean wasPressed = web.J;
            boolean moved = Math.abs(y - web.M) + Math.abs(x - web.L) > 0.6f && (!web.I || !pressed);
            web.J = pressed;
            if (!pressed && !wasPressed) {
                web.I = false;
            }
            boolean wasInside = web.K;
            boolean entered = wasInside ^ true;
            web.K = true;
            if (moved) {
                web.L = x;
                web.M = y;
            }
            float webScroll = web.I && pressed ? 0.0f : scroll;
            if (pressed != wasPressed || moved || (!wasInside || webScroll != 0.0f)) {
                web.a.runOnUiThread(new q5(web, pressed, wasPressed, x, y, webX, webY, moved, entered, webScroll));
            }
        }
        panelId = -1;
    } else {
        v5 web2 = this.d0;
        if (web2 != null && web2.K) {
            web2.K = false;
            boolean webWasPressed = web2.J;
            web2.J = false;
            web2.a.runOnUiThread(new p5(web2, webWasPressed, web2.L * 1.5f, web2.M * 1.5f));
        }
    }
    boolean avatarEditor;
    int slot;
    B52: {
        slot = J4.X6(panelId);
        if (this.I1) {
            I4 mainPanel = this.M3[0];
            if (mainPanel.b && mainPanel.a == D4.p) {
                avatarEditor = true;
                break B52;
            }
        }
        avatarEditor = false;
    }
    if (slot >= 0 && slot != this.O3 && !avatarEditor) {
        this.g8();
        this.u0(slot);
    }
    int activePanel = overlayActive && (panelId != 2 || this.h5.b == 2 || this.i5.b() && this.i5.h()) ? -1 : panelId;
    if (this.N1 < 0.6f && !overlayActive) {
        activePanel = -1;
    }
    if (slot >= 0 && !avatarEditor && (this.O1 < 0.6f && !overlayActive)) {
        activePanel = -1;
    }
    if (avatarEditor && activePanel == 2 && !overlayActive) {
        activePanel = -1;
    }
    if (activePanel == 3 && this.Q1 < 0.6f) {
        activePanel = -1;
    }
    F4 hit = activePanel < 0 ? null : this.C3(x, y, activePanel, false);
    String hitId = hit == null ? null : hit.c;
    int hitPanel = hit == null ? -1 : hit.a;
    if (hitPanel == 1 && "grab:dock".equals(hitId) && Math.abs(x - this.K2) > 4.0f) {
        this.K2 = x;
        if (this.C4()) {
            this.R4(1);
        }
    }
    if (hitPanel == 3 && "grab:key".equals(hitId) && Math.abs(x - this.L2) > 4.0f) {
        this.L2 = x;
        if (this.C4()) {
            this.R4(3);
        }
    }
    if (this.C4() && "grab:main".equals(hitId)) {
        int hitSlot = J4.X6(hitPanel);
        if (hitSlot >= 0 && hitSlot < 3 && Math.abs(x - this.M2[hitSlot]) > 4.0f) {
            this.M2[hitSlot] = x;
            this.R4(hitPanel);
        }
    }
    int hoverResult;
    B152: {
        if (!TextUtils.equals(hitId, this.w2) || hitPanel != this.b2) {
            if (this.a7()) {
                String oldHitId = this.w2;
                if (oldHitId != null) {
                    this.x2 = oldHitId;
                    this.z2 = this.b2;
                    this.D2 = this.C2;
                }
            }
            this.R4(this.b2);
            this.w2 = hitId;
            this.b2 = hitPanel;
            this.C2 = this.a7() ? 0.0f : 1.0f;
            if (hitPanel == 1) {
                this.F2 = 0.0f;
            }
            if ((this.h5() || this.A4()) && hitId != null && (hitId.startsWith("dock:") || hitId.startsWith("dock17:") || (hitId.startsWith("run:") || hitId.startsWith("dyn:")) || (hitId.startsWith("app:") || hitId.startsWith("v17app:"))) && !this.R2.containsKey(hitId)) {
                this.R2.put(hitId, Float.valueOf(0.0f));
            }
            if (this.h5() && hitPanel == 3 && hitId != null && ((hitId.startsWith("key:") || hitId.startsWith("kb:")) && !this.T2.containsKey(hitId))) {
                this.T2.put(hitId, Float.valueOf(0.0f));
            }
            this.R4(this.b2);
            if (hit != null && !hit.k && hit.i == null && (!this.q4() && !this.u4() && !this.x4() || this.F1 - this.I2 >= 0.3)) {
                int hoverPanel = hit.a;
                if (hoverPanel == 3) {
                    this.Y0.f(0.45f, "kb_hover.ogg", true);
                } else {
                    int hoverSlot = J4.X6(hoverPanel);
                    if (this.C4() && hoverSlot >= 0 && this.M3[hoverSlot].a == D4.b) {
                        this.Y0.f(0.55f, "qam_hover.ogg", true);
                    } else {
                        this.Y0.f(0.45f, "sfx_hover.ogg", true);
                    }
                }
                hoverResult = 1;
                break B152;
            }
        }
        hoverResult = 0;
    }
    boolean onBrowser = hit != null && hit.l && this.f9 != null;
    boolean onAppWindow = hit != null && hit.m && this.l4 != null;
    if (activePanel >= 0) {
        this.s5 = x;
        this.t5 = y;
    }
    C4 activeTouch = this.m5;
    if (activeTouch == null) {
        if (hit != null) {
            C4 touchTarget = hit.i;
            if (touchTarget != null) {
                if (!pressed || this.E3) {
                    if (!pressed) {
                        RectF touchRect = hit.b;
                        touchTarget.b(3, x - touchRect.left, y - touchRect.top);
                    }
                } else {
                    this.m5 = touchTarget;
                    this.n5 = hit.a;
                    RectF pressRect = hit.b;
                    float pressLeft = pressRect.left;
                    this.o5 = pressLeft;
                    float pressTop = pressRect.top;
                    this.p5 = pressTop;
                    float localX = x - pressLeft;
                    this.q5 = localX;
                    float localY = y - pressTop;
                    this.r5 = localY;
                    touchTarget.b(0, localX, localY);
                }
            }
        }
    } else {
        if (activePanel == this.n5) {
            this.q5 = x - this.o5;
            this.r5 = y - this.p5;
        }
        if (pressed) {
            activeTouch.b(1, this.q5, this.r5);
        } else {
            this.m5 = null;
            activeTouch.b(2, this.q5, this.r5);
        }
    }
    if (onBrowser) {
        RectF browserRect = hit.b;
        this.v3 = x - browserRect.left;
        this.w3 = y - browserRect.top;
    }
    if (onAppWindow) {
        RectF windowRect = hit.b;
        this.o4 = x - windowRect.left;
        this.p4 = y - windowRect.top;
    }
    String releaseSound = "sfx_release_main.ogg";
    int panelSlot;
    if (!this.n4 || this.l4 == null) {
        panelSlot = slot;
        if (pressed && !this.E3 && onAppWindow) {
            ((U1) this.l4.d).h(0, this.o4, this.p4);
            this.n4 = true;
            this.Y0.g("sfx_press.ogg");
        }
    } else if (pressed && onAppWindow) {
        panelSlot = slot;
        ((U1) this.l4.d).h(2, this.o4, this.p4);
    } else {
        panelSlot = slot;
        if (!pressed) {
            ((U1) this.l4.d).h(1, this.o4, this.p4);
            this.Y0.g(releaseSound);
            this.n4 = false;
        }
    }
    boolean overBrowser;
    boolean overAppWindow;
    int result;
    B213: {
        if (this.s3) {
            f0 browser = this.f9;
            if (browser != null) {
                if (!pressed || !onBrowser) {
                    result = hoverResult;
                    overBrowser = onBrowser;
                    overAppWindow = onAppWindow;
                    if (pressed) {
                        break B213;
                    }
                    if (!this.u3) {
                        browser.a.h(1, this.v3, this.w3);
                        f0 browser2 = this.f9;
                        browser2.a.f(new K(browser2.y(), new v3(5, browser2, this), 1));
                        this.Y0.g(releaseSound);
                    }
                    this.s3 = false;
                    this.u3 = false;
                    break B213;
                }
                if (this.u3) {
                    result = hoverResult;
                    overBrowser = onBrowser;
                    overAppWindow = onAppWindow;
                } else {
                    overBrowser = onBrowser;
                    overAppWindow = onAppWindow;
                    if (Math.hypot((double) (this.v3 - this.x3), (double) (this.w3 - this.y3)) < 28.0 && this.F1 - this.B3 > 0.52) {
                        this.u3 = true;
                        this.f9.a.h(3, this.v3, this.w3);
                        float holdX = this.v3;
                        float holdY = this.w3;
                        f0 browser3 = this.f9;
                        result = hoverResult;
                        browser3.a.f(new Y(browser3.y(), new G3(this, browser3, x, y), holdX, holdY));
                        break B213;
                    }
                    result = hoverResult;
                }
                if (this.u3) {
                    break B213;
                }
                this.f9.a.h(2, this.v3, this.w3);
                break B213;
            }
        }
        result = hoverResult;
        overBrowser = onBrowser;
        overAppWindow = onAppWindow;
        if (pressed && !this.E3 && overBrowser) {
            float downX = this.v3;
            this.x3 = downX;
            float downY = this.w3;
            this.y3 = downY;
            this.B3 = this.F1;
            this.u3 = false;
            this.f9.a.h(0, downX, downY);
            this.s3 = true;
            this.Y0.g("sfx_press.ogg");
        }
    }
    String grabSound = "sfx_grab.ogg";
    int grabResult;
    if (!pressed || this.E3 || (hit == null || !hit.n)) {
        if (!pressed || this.E3 || (hit == null || !hit.k)) {
            if (!pressed && this.I3) {
                int releasedPanel = this.B2;
                this.I3 = false;
                this.B2 = -1;
                this.Y0.g(releasedPanel == 1 ? "v57_dock_drop" : "sfx_drop.ogg");
                this.R4(releasedPanel);
            }
            int flags;
            if (!pressed || this.E3) {
                B287: {
                    if (pressed && this.E3) {
                        F4 pressedHit = this.n3;
                        if (pressedHit != null) {
                            H4 slider = pressedHit.g;
                            if (slider != null && activePanel == pressedHit.a) {
                                RectF sliderRect = pressedHit.b;
                                slider.b(J4.C0((x - sliderRect.left) / sliderRect.width()));
                                this.R4(activePanel);
                                break B287;
                            }
                        }
                    }
                    if (pressed && this.E3) {
                        F4 scrollHit = this.o3;
                        if (scrollHit != null && activePanel == scrollHit.a) {
                            F4 pressedHit2 = this.n3;
                            if (Math.abs(y - this.n2) > (pressedHit2 == null || pressedHit2.e == null ? 26.0f : 48.0f) && !this.F3) {
                                this.F3 = true;
                                this.Y0.f(0.6f, this.C4() ? "sfx_scroll.ogg" : "sv_swipe.ogg", true);
                            }
                            if (this.F3) {
                                this.O6(activePanel, this.o2 - (y - this.n2));
                            }
                        }
                    }
                }
                flags = result;
            } else {
                this.n3 = hit;
                if (this.a7() && hit != null && (hit.e != null || hit.g != null)) {
                    this.y2 = hit.c;
                    int pressedPanel = hit.a;
                    this.A2 = pressedPanel;
                    this.R4(pressedPanel);
                }
                B254: {
                    this.o3 = activePanel < 0 ? null : this.C3(x, y, activePanel, true);
                    this.n2 = y;
                    this.p3 = this.F1;
                    this.r3 = false;
                    this.t3 = false;
                    this.F3 = false;
                    this.o2 = this.N0(activePanel);
                    if (hit != null && hit.o) {
                        Runnable repeatAction = hit.e;
                        if (repeatAction != null) {
                            repeatAction.run();
                            this.t3 = true;
                            this.q3 = this.F1 + 0.36;
                            flags = result | 2;
                            break B254;
                        }
                    }
                    flags = result;
                }
                if (hit != null && hit.e != null && (hit.a != 3 && !this.x4())) {
                    V4 sounds3 = this.Y0;
                    if (this.x5) {
                        sounds3.g("direct_press");
                    } else {
                        sounds3.g("sfx_press.ogg");
                    }
                }
                if (hit != null) {
                    H4 slider2 = hit.g;
                    if (slider2 != null) {
                        RectF sliderRect2 = hit.b;
                        slider2.b(J4.C0((x - sliderRect2.left) / sliderRect2.width()));
                        this.R4(hit.a);
                    }
                }
            }
            if (!pressed && this.E3) {
                boolean nearPressed;
                boolean sameHit;
                F4 pressedHit4;
                B308: {
                    F4 pressedHit3 = this.n3;
                    sameHit = pressedHit3 != null && hit != null && (hit.a == pressedHit3.a && TextUtils.equals(hit.c, pressedHit3.c));
                    pressedHit4 = this.n3;
                    if (pressedHit4 != null && activePanel == pressedHit4.a) {
                        RectF pressedRect = pressedHit4.b;
                        if (pressedRect != null && !pressedHit4.k && (!pressedHit4.n && pressedHit4.g == null) && (x >= pressedRect.left - 40.0f && x <= pressedRect.right + 40.0f && (y >= pressedRect.top - 40.0f && y <= pressedRect.bottom + 40.0f))) {
                            nearPressed = true;
                            break B308;
                        }
                    }
                    nearPressed = false;
                }
                if (pressedHit4 != null && !this.F3 && !this.t3 && ((sameHit || nearPressed) && pressedHit4.e != null)) {
                    String pressedId = pressedHit4.c;
                    if (pressedId == null) {
                        pressedId = "";
                    }
                    boolean dockButton = pressedHit4.a == 1 && !pressedId.startsWith("grab:") && !pressedId.startsWith("dp:");
                    boolean holdSound = (this.q4() || this.u4() || this.x4()) && this.n3.a != 3;
                    if (this.n3.a != 3 && !holdSound && (!this.C4() && !this.A4() && !this.z4() || !dockButton && (!"close".equals(pressedId) && !"minimize".equals(pressedId)))) {
                        this.Y0.g(releaseSound);
                    }
                    this.I2 = this.F1;
                    if (holdSound) {
                        V4 sounds = this.Y0;
                        sounds.y = null;
                        sounds.z = 1.0f;
                        sounds.x = Thread.currentThread();
                    }
                    try {
                        F4 held = this.n3;
                        Runnable longPress = held.f;
                        if (longPress != null && this.F1 - this.p3 > 0.45) {
                            longPress.run();
                        } else {
                            held.e.run();
                        }
                    } finally {
                        if (holdSound) {
                            V4 sounds2 = this.Y0;
                            sounds2.x = null;
                            String heldSound = sounds2.y;
                            if (heldSound != null) {
                                releaseSound = heldSound;
                            }
                            float heldVolume = sounds2.z;
                            sounds2.y = null;
                            sounds2.f(heldVolume, releaseSound, true);
                        }
                    }
                    flags |= 2;
                }
                this.n3 = null;
                this.o3 = null;
                this.F3 = false;
                this.t3 = false;
                if (this.r3) {
                    this.R4(3);
                }
            }
            this.E3 = pressed;
            if (panelSlot < 0 || activePanel < 0 || Math.abs(scroll) <= 0.15f) {
                return flags;
            }
            if (overBrowser) {
                this.f9.a.g(this.v3, this.w3, scroll * 0.35f);
                return flags;
            }
            if (hit != null && hit.i != null && this.Y0().d == 1) {
                RectF touchRect2 = hit.b;
                hit.i.a(x - touchRect2.left, y - touchRect2.top, scroll);
                return flags;
            }
            if (overAppWindow) {
                ((U1) this.l4.d).g(this.o4, this.p4, scroll * 0.35f);
                return flags;
            }
            D4 kind = this.R1;
            if (kind == D4.c) {
                this.w4 = -scroll * 1400.0f;
                return flags;
            }
            if (kind != D4.a && kind != D4.i && (kind != D4.j && kind != D4.k) && (kind != D4.n && kind != D4.o)) {
                this.O6(activePanel, this.N0(activePanel) - scroll * 20.0f);
                return flags;
            }
            this.v4 = -scroll * 1500.0f;
            return flags;
        }
        this.I3 = true;
        int grabbedPanel = hit.a;
        this.B2 = grabbedPanel;
        V4 sounds4 = this.Y0;
        if (grabbedPanel == 1) {
            grabSound = "v57_dock_grab";
        }
        sounds4.g(grabSound);
        this.R4(hit.a);
        this.E3 = true;
        grabResult = result | 4;
    } else {
        this.I3 = true;
        this.B2 = hit.a;
        this.Y0.g(grabSound);
        this.E3 = true;
        grabResult = result | 8 | (hit.c.endsWith(":r") ? 16 : 0);
    }
    return grabResult | hit.a << 8;
}
