// FRAGMENT
// Settings window of v17 and Quest v1: the page list on the left, page u on the right (0 Quick Actions .. 8 About, 9 Wi-Fi).
// Also draws the open drop-down list (e2, f2) and the Passthrough Shortcut pop-up (w).
// Suggested name: drawSettingsV17
public final void H2(Canvas canvas, float width, float height) {
    boolean isV1 = z4();
    if (isV1) {
        int page = u;
        if (page == 0 || page == 6) {
            u = 1;
        }
    }
    canvas.save();
    canvas.clipRect(0.0f, 0.0f, 316.0f, height);
    z6(canvas, 0.0f, 0.0f, 340.0f, height, isV1 ? 12.0f : 16.0f, isV1 ? 0xFF1A1B1E : 0xFF040507);
    canvas.restore();
    canvas.save();
    canvas.clipRect(316.0f, 0.0f, width, height);
    z6(canvas, 292.0f, 0.0f, width, height, isV1 ? 12.0f : 16.0f, isV1 ? 0xFF232428 : 0xFF141517);
    canvas.restore();
    f8(canvas, "Settings", 34.0f, 68.0f, 34.0f, -1, A1, Paint.Align.LEFT, 266.0f);
    int[] pages = isV1 ? new int[]{1, 2, 3, 4, 5, 7, 8} : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    String[] pageTitles = new String[]{"Quick Actions", "Device", "Guardian", "Storage", "Applications", "Virtual Environment", "Experimental Features", "Menu Version", "About"};
    float navTop = 104.0f;
    for (int index = 0; index < pages.length; index++) {
        int navPage = pages[index];
        RectF navRect = new RectF(16.0f, navTop, 300.0f, navTop + 56.0f);
        int page2 = u;
        boolean navSelected = page2 == navPage || page2 == 9 && navPage == (isV1 ? 1 : 0);
        w0(canvas, N3, a.f("v17set:nav:", navPage), navRect, 6.0f, navSelected ? i : 0, navSelected ? j : 0x22FFFFFF, new F3(this, navPage, 20));
        f8(canvas, pageTitles[navPage], navRect.left + 18.0f, navRect.centerY() + 8.0f, 21.0f, navSelected ? -1 : 0xFFB8BAC0, navSelected ? A1 : z1, Paint.Align.LEFT, navRect.width() - 28.0f);
        navTop += 62.0f;
    }
    float contentRight = width - 44.0f;
    if (isV1 || u != 0) {
        int page3 = u;
        String pageTitle = page3 == 9 ? "Wi-Fi" : pageTitles[Math.max(0, Math.min(8, page3))];
        float contentBottom = height - 18.0f;
        if (u == 9) {
            RectF backQaRect = new RectF(360.0f, 22.0f, 486.0f, 66.0f);
            w0(canvas, N3, "v17:back_qa", backQaRect, 6.0f, e, l, new T2(12, this, isV1));
            M1(canvas, "arrow_left_filled_24", backQaRect.left + 24.0f, backQaRect.centerY(), 22.0f, -1);
            f8(canvas, "Back", backQaRect.left + 48.0f, backQaRect.centerY() + 7.0f, 20.0f, -1, A1, Paint.Align.LEFT, 70.0f);
            f8(canvas, pageTitle, 506.0f, 54.0f, 24.0f, 0xFFDADCE0, A1, Paint.Align.LEFT, contentRight - 360.0f - 160.0f);
        } else {
            f8(canvas, pageTitle, 360.0f, 56.0f, 24.0f, 0xFFDADCE0, A1, Paint.Align.LEFT, contentRight - 360.0f);
        }
        RectF scrollRect = new RectF(352.0f, 82.0f, contentRight + 12.0f, contentBottom);
        if (!w && e2 == null) {
            i6(N3, "scroll", scrollRect, null).j = true;
        }
        canvas.save();
        canvas.clipRect(scrollRect);
        int firstHit = i1[N3].size();
        float rowY = 92.0f - l2;
        switch (u) {
            case 1:
                String[] frequencies = new String[]{"Automatic", "50 Hz", "60 Hz"};
                int frequency = a.b(a1, "v17_track_freq", 0, 2, 0);
                M1(canvas, "vibration_filled_24", 382.0f, rowY + 48.0f, 32.0f, 0xFFE8EAED);
                float rowWidth = contentRight - 360.0f;
                float maxWidth = rowWidth - 320.0f;
                f8(canvas, "Tracking Frequency", 428.0f, rowY + 38.0f, 23.0f, 0xFFF2F2F2, A1, Paint.Align.LEFT, maxWidth);
                v8(canvas, "Troubleshoot tracking problems by selecting the power frequency of sockets in your region", 428.0f, rowY + 66.0f, maxWidth, 18.5f, 0xFF9EA0A6, 24.0f);
                float deviceRight = contentRight - 12.0f;
                RectF tfRect = new RectF(contentRight - 210.0f, rowY + 20.0f, deviceRight, rowY + 78.0f);
                w0(canvas, N3, "v17dev:tf", tfRect, 6.0f, 0xFF2B2D32, 0xFF3C3F46, new P3(this, frequencies, tfRect, 0));
                f8(canvas, frequencies[frequency], tfRect.left + 20.0f, tfRect.centerY() + 7.0f, 20.0f, 0xFFE8EAED, z1, Paint.Align.LEFT, tfRect.width() - 54.0f);
                M1(canvas, "chevron_down_filled_24", tfRect.right - 26.0f, tfRect.centerY(), 22.0f, 0xFFB8BAC0);
                rowY += 112.0f;
                boolean v17Tracking = a1.getBoolean("v17_tracking", true);
                M1(canvas, "guardian_filled_24", 382.0f, rowY + 44.0f, 32.0f, 0xFFE8EAED);
                float toggleTextWidth = rowWidth - 220.0f;
                f8(canvas, "Tracking", 428.0f, rowY + 38.0f, 23.0f, 0xFFF2F2F2, A1, Paint.Align.LEFT, toggleTextWidth);
                f8(canvas, "Detects your device's movement and position in a playing area", 428.0f, rowY + 66.0f, 18.5f, 0xFF9EA0A6, z1, Paint.Align.LEFT, toggleTextWidth);
                Y7(canvas, "v17dev:trk", deviceRight, rowY + 8.0f, v17Tracking, new T2(13, this, v17Tracking));
                rowY += 112.0f;
                if (!isV1) {
                    M1(canvas, "desktop_filled_24", 382.0f, rowY + 44.0f, 32.0f, 0xFFE8EAED);
                    float linkTextWidth = rowWidth - 180.0f;
                    f8(canvas, "Enable Oculus Link (Beta)", 428.0f, rowY + 38.0f, 23.0f, 0xFFF2F2F2, A1, Paint.Align.LEFT, linkTextWidth);
                    f8(canvas, "Access Rift apps while your Quest is plugged into your PC", 428.0f, rowY + 66.0f, 18.5f, 0xFF9EA0A6, z1, Paint.Align.LEFT, linkTextWidth);
                    RectF linkRect = new RectF(contentRight - 76.0f, rowY + 18.0f, deviceRight, rowY + 74.0f);
                    w0(canvas, N3, "v17dev:link", linkRect, 8.0f, 0, 0x26FFFFFF, new O3(this, 1));
                    M1(canvas, "open_tab_filled_24", linkRect.centerX(), linkRect.centerY(), 28.0f, 0xFFB8BAC0);
                    rowY += 112.0f;
                }
                boolean v17RecDot = a1.getBoolean("v17_rec_dot", false);
                M1(canvas, "video_capture_filled_24", 382.0f, rowY + 44.0f, 32.0f, 0xFFE8EAED);
                f8(canvas, "Video Capture Indicator", 428.0f, rowY + 38.0f, 23.0f, 0xFFF2F2F2, A1, Paint.Align.LEFT, toggleTextWidth);
                f8(canvas, "Show a red dot when casting, live-streaming or recording", 428.0f, rowY + 66.0f, 18.5f, 0xFF9EA0A6, z1, Paint.Align.LEFT, toggleTextWidth);
                Y7(canvas, "v17dev:recdot", deviceRight, rowY + 8.0f, v17RecDot, new T2(14, this, v17RecDot));
                float modelY = W6(canvas, "v17dev:hap", W6(canvas, "v17dev:vol", d7(canvas, "display", 360.0f, deviceRight, d7(canvas, "power", 360.0f, deviceRight, rowY + 126.0f) + 14.0f) + 14.0f, 360.0f, deviceRight, "Headset Volume", "volume"), 360.0f, deviceRight, "Controller Vibration", "haptics");
                String[] controllerModels = new String[]{"Quest 2 (White)", "Quest 1 (Black)", "Quest 3 / 3S (Touch Plus)", "Quest Pro (Touch Pro)", "Rift CV1 (Touch)", "Oculus Go"};
                int controllerModel = a.b(a1, "ctrl_model_q1", 1, 5, 0);
                float soundsY = y6(canvas, modelY, 360.0f, deviceRight, "Controller Model", "Which controllers you see in your hands", 380.0f);
                RectF cmRect = new RectF(deviceRight - 330.0f, modelY + 22.0f, deviceRight, modelY + 74.0f);
                w0(canvas, N3, "v17dev:cm", cmRect, 8.0f, "ctrl_model_q1".equals(e2) ? l : e, l, new P3(this, controllerModels, cmRect, 1));
                f8(canvas, controllerModels[controllerModel], cmRect.left + 18.0f, cmRect.centerY() + 7.0f, 22.0f, f, A1, Paint.Align.LEFT, cmRect.width() - 52.0f);
                M1(canvas, "chevron_down_filled_24", cmRect.right - 22.0f, cmRect.centerY(), 22.0f, f);
                boolean sounds = a1.getBoolean("sounds", true);
                float hoverSoundsY = y6(canvas, soundsY, 360.0f, deviceRight, "UI Sounds", "Play Oculus Quest system interface sounds", 140.0f);
                Y7(canvas, "v17dev:snd", deviceRight, soundsY, sounds, new T2(15, this, sounds));
                boolean hoverSounds = a1.getBoolean("hover_sounds", true);
                rowY = y6(canvas, hoverSoundsY, 360.0f, deviceRight, "Hover Sounds", "Play subtle hover feedback when pointing at buttons", 140.0f);
                Y7(canvas, "v17dev:hsnd", deviceRight, hoverSoundsY, hoverSounds, new T2(16, this, hoverSounds));
                break;
            case 2:
                float guardianRight = contentRight - 12.0f;
                float passthroughY = y6(canvas, rowY, 360.0f, guardianRight, "Guardian Mode", a.m("Current boundary: ", F9), 300.0f);
                M5(canvas, "v17gd:mode", guardianRight, rowY, F9, new O3(this, 2));
                boolean passthroughOn = v3() == 2;
                float setupY = y6(canvas, passthroughY, 360.0f, guardianRight, "Passthrough", "View your real surroundings while in Oculus Home", 140.0f);
                Y7(canvas, "v17gd:pt", guardianRight, passthroughY, passthroughOn, new r3(this, 8));
                float clearY = y6(canvas, setupY, 360.0f, guardianRight, "Set Up Guardian", "Draw or adjust your Roomscale or Stationary play area", 260.0f);
                M5(canvas, "v17gd:setup", guardianRight, setupY, "Set Up", new r3(this, 12));
                float boundaryY = y6(canvas, clearY, 360.0f, guardianRight, "Clear Guardian History", "Remove the boundary you drew in Metulas", 260.0f);
                M5(canvas, "v17gd:clear", guardianRight, clearY, "Clear", new O3(this, 3));
                float resetY = y6(canvas, boundaryY, 360.0f, guardianRight, "Headset Boundary", "Open the setup of the headset\u2019s own boundary", 260.0f);
                M5(canvas, "v17gd:meta", guardianRight, boundaryY, "Open", new C3(this, 25));
                rowY = y6(canvas, resetY, 360.0f, guardianRight, "Reset View", "Recenter your view and Oculus Home menu", 260.0f);
                M5(canvas, "v17gd:rec", guardianRight, resetY, "Reset", new c3(this, 25));
                boolean noBoundary = a1.getBoolean("no_boundary", false); // not in the original
                float noBoundaryY = rowY;
                rowY = y6(canvas, noBoundaryY, 360.0f, guardianRight, "No Boundary", "Nothing warns you about walls. The headset\u2019s own boundary is off in Metulas too", 140.0f);
                Y7(canvas, "v17gd:none", guardianRight, noBoundaryY, noBoundary, new T2(30, this, noBoundary));
                break;
            case 3:
                rowY = d7(canvas, "storage", 360.0f, contentRight - 12.0f, rowY);
                break;
            case 4:
                rowY = d7(canvas, "apps", 360.0f, contentRight - 12.0f, rowY);
                break;
            case 5:
                rowY = d7(canvas, "env", 360.0f, contentRight - 12.0f, rowY);
                break;
            case 6:
                boolean handTracking = a1.getBoolean("hand_tracking", true);
                float experimentsRight = contentRight - 12.0f;
                float autoHandsY = y6(canvas, rowY, 360.0f, experimentsRight, "Hand Tracking", "Use your hands to navigate and interact in VR without controllers", 140.0f);
                Y7(canvas, "v17ex:ht", experimentsRight, rowY, handTracking, new T2(17, this, handTracking));
                boolean v17AutoHands = a1.getBoolean("v17_auto_hands", true);
                float shortcutY = y6(canvas, autoHandsY, 360.0f, experimentsRight, "Auto-Enable Hands or Controllers", "Automatically switch between Touch controllers and hand tracking", 140.0f);
                Y7(canvas, "v17ex:asw", experimentsRight, autoHandsY, v17AutoHands, new T2(18, this, v17AutoHands));
                boolean v17PtShortcut = a1.getBoolean("v17_pt_shortcut", true);
                float multiWindowY = y6(canvas, shortcutY, 360.0f, experimentsRight, "Passthrough Shortcut", "Double-tap the left or right side of your headset to enter Passthrough", 140.0f);
                Y7(canvas, "v17ex:pt", experimentsRight, shortcutY, v17PtShortcut, new T2(19, this, v17PtShortcut));
                boolean v17MultiWin = a1.getBoolean("v17_multi_win", true);
                float nightY = y6(canvas, multiWindowY, 360.0f, experimentsRight, "Multiple Windows", "Open up to 3 browser and system windows side by side in Oculus Home", 140.0f);
                Y7(canvas, "v17ex:mw", experimentsRight, multiWindowY, v17MultiWin, new T2(20, this, v17MultiWin));
                boolean nightOn = a1.getBoolean("night", false);
                float bluetoothY = y6(canvas, nightY, 360.0f, experimentsRight, "Night Display", "Use warmer colors to reduce eye strain in low light", 140.0f);
                Y7(canvas, "v17ex:night", experimentsRight, nightY, nightOn, new T2(21, this, nightOn));
                rowY = y6(canvas, bluetoothY, 360.0f, experimentsRight, "Bluetooth Pairing", "Pair a Bluetooth keyboard or gamepad with your Oculus Quest", 220.0f);
                M5(canvas, "v17ex:bt", experimentsRight, bluetoothY, "Pair", new H3(this, 25));
                break;
            case 7:
                rowY = d7(canvas, "menu_ver", 360.0f, contentRight - 12.0f, rowY);
                break;
            case 8:
                String versionText = isV1 ? "3.60.71.150513939" : "17.0.0.244.462.216761196";
                float aboutRight = contentRight - 12.0f;
                float updateY = y6(canvas, y6(canvas, y6(canvas, rowY, 360.0f, aboutRight, "Version", versionText, 0.0f), 360.0f, aboutRight, "OS Version", Build.DISPLAY, 0.0f), 360.0f, aboutRight, "Runtime Version", versionText, 0.0f) + 18.0f;
                f8(canvas, "Software Update", 360.0f, updateY + 32.0f, 24.0f, f, A1, Paint.Align.LEFT, contentRight - 360.0f);
                rowY = J2(canvas, 360.0f, aboutRight, updateY + 48.0f);
                break;
            case 9:
                rowY = d7(canvas, "wifi", 360.0f, contentRight - 12.0f, rowY);
                break;
        }
        canvas.restore();
        D0(N3, firstHit, scrollRect);
        float maxScroll = Math.max(0.0f, rowY + l2 - contentBottom + 24.0f);
        m2 = maxScroll;
        l2 = Math.max(0.0f, Math.min(l2, maxScroll));
        float scrollRange = m2;
        if (scrollRange > 1.0f) {
            float viewHeight = contentBottom - 82.0f;
            float thumbHeight = Math.max(56.0f, viewHeight / (scrollRange + viewHeight) * viewHeight);
            float thumbTop = a.p(l2, m2, viewHeight - thumbHeight, 82.0f);
            z6(canvas, width - 20.0f, thumbTop, width - 12.0f, thumbTop + thumbHeight, 4.0f, 0x88FFFFFF);
        }
        if (e2 != null && f2 != null) {
            i6(N3, "ch:dismiss", new RectF(0.0f, 0.0f, width, height), new c3(this, 9));
            String[] options = f2;
            int count = options.length;
            float widestOption = 0.0f;
            for (int index3 = 0; index3 < count; index3++) {
                widestOption = Math.max(widestOption, X4(options[index3], 22.0f, A1));
            }
            RectF anchor = g2;
            float listWidth = Math.max(Math.max(anchor == null ? 280.0f : anchor.width(), 280.0f), Math.min(460.0f, widestOption + 92.0f));
            String[] options2 = f2;
            float listHeight = (float) Math.max(0, options2.length - 1) * 4.0f + ((float) options2.length * 56.0f + 20.0f);
            RectF anchor2 = g2;
            float listLeft = Math.max(340.0f, Math.min(width - listWidth - 24.0f, anchor2 == null ? width - listWidth - 48.0f : anchor2.right - listWidth));
            RectF anchor3 = g2;
            float listTopWanted = anchor3 == null ? (height - listHeight) * 0.5f : anchor3.bottom + 8.0f;
            float listTop = !(listTopWanted + listHeight > height - 16.0f) || anchor3 == null ? listTopWanted : Math.max(16.0f, anchor3.top - listHeight - 8.0f);
            float listRight = listLeft + listWidth;
            float listBottom = listHeight + listTop;
            z6(canvas, listLeft, listTop, listRight, listBottom, 10.0f, o);
            C5(canvas, new RectF(listLeft, listTop, listRight, listBottom), 10.0f, 0x2AFFFFFF, 1.2f);
            i6(N3, "ch:card", new RectF(listLeft, listTop, listRight, listBottom), null);
            int chosen = a.b(a1, e2, d2, f2.length - 1, 0);
            for (int index4 = 0; index4 < f2.length; index4++) {
                float optionTop = (float) index4 * 60.0f + (listTop + 10.0f);
                RectF chRect = new RectF(listLeft + 10.0f, optionTop, listRight - 10.0f, optionTop + 56.0f);
                boolean isChosen = index4 == chosen;
                w0(canvas, N3, a.f("ch:", index4), chRect, 6.0f, isChosen ? i : 0, isChosen ? j : l, new R2(this, index4, 9));
                f8(canvas, f2[index4], chRect.left + 16.0f, chRect.centerY() + 8.0f, 21.0f, -1, isChosen ? A1 : z1, Paint.Align.LEFT, chRect.width() - 52.0f);
                if (isChosen) {
                    M1(canvas, "check_alt_filled_24", chRect.right - 24.0f, chRect.centerY(), 20.0f, -1);
                }
            }
        }
        if (w) {
            i1[N3].clear();
            z6(canvas, 0.0f, 0.0f, width, height, 16.0f, 0xB8000000);
            float popupLeft = (width - 680.0f) * 0.5f;
            float popupTop = (height - 540.0f) * 0.5f;
            float popupRight = popupLeft + 680.0f;
            float popupBottom = popupTop + 540.0f;
            z6(canvas, popupLeft, popupTop, popupRight, popupBottom, 12.0f, 0xFF2B2D31);
            C5(canvas, new RectF(popupLeft, popupTop, popupRight, popupBottom), 12.0f, 0x26FFFFFF, 1.5f);
            RectF bannerRect = new RectF(popupLeft, popupTop, popupRight, popupTop + 240.0f);
            w1.setShader(new LinearGradient(bannerRect.left, bannerRect.top, bannerRect.right, bannerRect.bottom, 0xFF1D243A, 0xFF3E1F47, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bannerRect, 12.0f, 12.0f, w1);
            w1.setShader(null);
            float bannerBottom = bannerRect.bottom;
            canvas.drawRect(bannerRect.left, bannerBottom - 16.0f, bannerRect.right, bannerBottom, w1);
            w1.setColor(0x331877F2);
            canvas.drawCircle(bannerRect.centerX(), bannerRect.centerY(), 78.0f, w1);
            w1.setColor(0x551877F2);
            canvas.drawCircle(bannerRect.centerX(), bannerRect.centerY(), 54.0f, w1);
            M1(canvas, "headset_filled_24", bannerRect.centerX(), bannerRect.centerY(), 64.0f, -1);
            f8(canvas, "2\u00d7", bannerRect.centerX() + 68.0f, bannerRect.centerY() - 22.0f, 26.0f, 0xFF76C4FF, A1, Paint.Align.CENTER, 0.0f);
            float popupCenterX = popupLeft + 340.0f;
            f8(canvas, "Passthrough Shortcut", popupCenterX, popupTop + 294.0f, 30.0f, -1, A1, Paint.Align.CENTER, 616.0f);
            v8(canvas, "Tap the left or right side of your headset twice to turn on Passthrough camera at any time. Double-tap again to exit Passthrough and return to VR.", popupLeft + 48.0f, popupTop + 342.0f, 584.0f, 20.0f, 0xFFC4C6CC, 28.0f);
            RectF okRect = new RectF(popupCenterX - 140.0f, popupBottom - 78.0f, 140.0f + popupCenterX, popupBottom - 24.0f);
            w0(canvas, N3, "v17pt:ok", okRect, 8.0f, 0xFF42444A, i, new O3(this, 4));
            f8(canvas, "Done", okRect.centerX(), okRect.centerY() + 8.0f, 21.0f, -1, A1, Paint.Align.CENTER, 0.0f);
        }
    } else {
        float firstColumnRight = 360.0f + (contentRight - 360.0f - 18.0f) * 0.5f;
        G6(canvas, "v17:bright", new RectF(360.0f, 64.0f, firstColumnRight, 146.0f), "screen_brightness_on_filled_24", "screen_brightness_on_filled_24", N3(), new p3(this, 9));
        float secondColumnLeft = firstColumnRight + 18.0f;
        G6(canvas, "v17:vol", new RectF(secondColumnLeft, 64.0f, contentRight, 146.0f), "volume_off_filled_24", "volume_on_filled_24", o8(), new p3(this, 12));
        boolean micMuted = y4();
        boolean night = a1.getBoolean("night", false);
        boolean doNotDisturb = !a1.getBoolean("sounds", true);
        Object[][] quickItems = new Object[][]{new Object[]{"v17q:mic", micMuted ? "microphone_off_filled_24" : "microphone_on_filled_24", micMuted ? "Unmute Microphone" : "Mute Microphone", Boolean.valueOf(micMuted), new r3(this, 15)}, new Object[]{"v17q:night", "night_mode_filled_24", "Night Display", Boolean.valueOf(night), new T2(4, this, night)}, new Object[]{"v17q:dnd", "do_not_disturb_on_filled_24", "Do Not Disturb", Boolean.valueOf(doNotDisturb), new T2(5, this, doNotDisturb)}, new Object[]{"v17q:reset", "move_filled_24", "Reset View", Boolean.FALSE, new c3(this, 25)}, new Object[]{"v17q:pt", "pass_through_filled_24", "Passthrough", Boolean.valueOf(v3() == 2), new r3(this, 8)}};
        float hoverX = 0.0f;
        String hoverLabel = null;
        for (int index2 = 0; index2 < 5; index2++) {
            float quickLeft = (float) index2 * 128.0f + 360.0f;
            RectF quickRect = new RectF(quickLeft, 172.0f, quickLeft + 112.0f, 256.0f);
            boolean quickOn = ((Boolean) quickItems[index2][3]).booleanValue();
            Object[] quickItem = quickItems[index2];
            String hitId = (String) quickItem[0];
            w0(canvas, N3, hitId, quickRect, 6.0f, quickOn ? i : 0xFF282A2F, quickOn ? j : 0xFF3A3C43, new e3(4, (Runnable) quickItem[4], this));
            M1(canvas, (String) quickItems[index2][1], quickRect.centerX(), quickRect.centerY(), 32.0f, -1);
            boolean notHovered = !a4(hitId);
            hoverX = notHovered ? hoverX : quickRect.centerX();
            hoverLabel = notHovered ? hoverLabel : (String) quickItems[index2][2];
        }
        boolean wifiConnected = q8();
        RectF wifiRect = new RectF(360.0f, 286.0f, firstColumnRight, 510.0f);
        w0(canvas, N3, "v17q:wifi", wifiRect, 6.0f, 0xFF24262A, 0xFF34363C, new O3(this, 5));
        M1(canvas, wifiConnected ? "wifi_on_filled_24" : "wifi_off_filled_24", wifiRect.left + 44.0f, wifiRect.top + 52.0f, 32.0f, -1);
        f8(canvas, "Wi-Fi", wifiRect.left + 84.0f, wifiRect.top + 61.0f, 25.0f, -1, A1, Paint.Align.LEFT, wifiRect.width() - 120.0f);
        f8(canvas, wifiConnected ? r8() : "Not Connected", wifiRect.left + 32.0f, wifiRect.bottom - 34.0f, 20.0f, 0xFFB8BAC0, z1, Paint.Align.LEFT, wifiRect.width() - 88.0f);
        M1(canvas, "chevron_right_filled_24", wifiRect.right - 34.0f, wifiRect.bottom - 42.0f, 22.0f, 0xFFB8BAC0);
        RectF gdRect = new RectF(secondColumnLeft, 286.0f, contentRight, 510.0f);
        w0(canvas, N3, "v17q:gd", gdRect, 6.0f, 0xFF45474D, 0xFF555860, new M3(this, 29));
        M1(canvas, "guardian_filled_24", gdRect.left + 44.0f, gdRect.top + 52.0f, 32.0f, -1);
        f8(canvas, "Guardian", gdRect.left + 84.0f, gdRect.top + 61.0f, 25.0f, -1, A1, Paint.Align.LEFT, gdRect.width() - 120.0f);
        f8(canvas, F9, gdRect.left + 32.0f, gdRect.bottom - 34.0f, 20.0f, 0xFFE6E7EC, z1, Paint.Align.LEFT, gdRect.width() - 88.0f);
        M1(canvas, "chevron_right_filled_24", gdRect.right - 34.0f, gdRect.bottom - 42.0f, 22.0f, 0xFFE6E7EC);
        if (hoverLabel != null) {
            float tipWidth = X4(hoverLabel, 18.0f, A1) + 28.0f;
            float tipHalf = 0.5f * tipWidth;
            float tipLeft = Math.max(360.0f, Math.min(contentRight - tipWidth, hoverX - tipHalf));
            z6(canvas, tipLeft, 130.0f, tipLeft + tipWidth, 164.0f, 6.0f, 0xEE0C0D0F);
            f8(canvas, hoverLabel, tipLeft + tipHalf, 153.0f, 18.0f, -1, A1, Paint.Align.CENTER, tipWidth - 10.0f);
        }
    }
}
