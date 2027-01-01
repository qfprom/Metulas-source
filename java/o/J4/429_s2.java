// FRAGMENT
// Draws the Quick Settings panel (not the PC desktop; only the left out Rift part lists desktop windows).
// v57 and the pair v44/v50 are drawn here; v17 and v1 use H2, with u = 0 (v17) or 1 (v1).
// Suggested name: drawQuickSettings
// Note: o.a, o.s, o.I and so on are classes of package "o"; fields of J4 have the same names.
public final void s2(Canvas canvas, float w, float h) {
    if (this.x4()) {
        // LEFT OUT: Steam (draws nothing here)
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift (window list "r2dp:")
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0 (this.E2)
        return;
    }
    if (this.A4() || this.z4()) {
        this.u = this.z4() ? 1 : 0;
        this.H2(canvas, w, h);
        return;
    }
    if (!this.C4()) {
        this.i6(this.N3, "qs:bat", new RectF(44.0f, 44.0f, 160.0f, 100.0f), null);
        this.M1(canvas, this.t0(), 64.0f, 72.0f, 38.0f, this.f);
        String batteryText = this.b4 < 0 ? "--" : o.a.e(this.b4, "%");
        Paint.Align align2 = Paint.Align.LEFT;
        this.f8(canvas, batteryText, 90.0f, 81.0f, 23.0f, this.f, this.z1, align2, 0.0f);
        this.i6(this.N3, "qs:lc", new RectF(164.0f, 44.0f, 272.0f, 100.0f), null);
        this.M1(canvas, "touch_2_left_filled_24", 184.0f, 72.0f, 32.0f, this.f);
        this.f8(canvas, this.W3.a < 0 ? "--" : o.a.e(this.W3.a, "%"), 204.0f, 81.0f, 23.0f, this.f, this.z1, align2, 0.0f);
        this.i6(this.N3, "qs:rc", new RectF(274.0f, 44.0f, 382.0f, 100.0f), null);
        this.M1(canvas, "touch_2_right_filled_24", 294.0f, 72.0f, 32.0f, this.f);
        this.f8(canvas, this.W3.b < 0 ? "--" : o.a.e(this.W3.b, "%"), 314.0f, 81.0f, 23.0f, this.f, this.z1, align2, 0.0f);
        this.f8(canvas, this.G3("EEE, MMM d, yyyy", Locale.getDefault()), w / 2.0f, 82.0f, 26.0f, this.f, this.z1, Paint.Align.CENTER, 0.0f);
        float innerRight44 = w - 44.0f;
        RectF settingsRect = new RectF(innerRight44 - (this.X4("Settings", 26.0f, this.z1) + 84.0f), 38.0f, innerRight44, 106.0f);
        this.w0(canvas, this.N3, "qs:settings", settingsRect, 8.0f, 0x00000000, this.l, new r3(this, 7));
        this.M1(canvas, "settings_filled_24", settingsRect.left + 34.0f, settingsRect.centerY(), 36.0f, this.f);
        this.f8(canvas, "Settings", settingsRect.left + 62.0f, settingsRect.centerY() + 9.0f, 26.0f, this.f, this.z1, align2, 0.0f);
        float rowWidth44 = w - 88.0f;
        float volume44 = this.o8();
        float volumeRight44 = (rowWidth44 - 24.0f) / 2.0f + 44.0f;
        this.F6(canvas, "qs:volume", new RectF(44.0f, 134.0f, volumeRight44, 214.0f), volume44 < 0.01f ? "volume_off_filled_24" : "volume_on_filled_24", volume44, new p3(this, 3));
        RectF brightnessRect44 = new RectF(volumeRight44 + 24.0f, 134.0f, innerRight44, 214.0f);
        this.F6(canvas, "qs:brightness", brightnessRect44, "screen_brightness_on_filled_24", this.N3(), new p3(this, 4));
        float tileWidth44 = (rowWidth44 - 48.0f) / 3.0f;
        boolean wifiOn44 = this.q8();
        float wifiRight44 = tileWidth44 + 44.0f;
        this.U7(canvas, "qs:wifi", new RectF(44.0f, 238.0f, wifiRight44, 478.0f), wifiOn44 ? "wifi_on_filled_24" : "wifi_off_filled_24", "Wi-Fi", wifiOn44 ? "Connected" : "Not connected", new r3(this, 11));
        RectF guardianRect44 = new RectF(wifiRight44 + 24.0f, 238.0f, o.a.a(tileWidth44, 2.0f, 44.0f, 24.0f), 478.0f);
        this.U7(canvas, "qs:guardian", guardianRect44, "guardian_filled_24", "Guardian", this.F9, new r3(this, 12));
        RectF linkRect44 = new RectF(o.a.l(tileWidth44, 24.0f, 2.0f, 44.0f), 238.0f, innerRight44, 478.0f);
        this.U7(canvas, "qs:link", linkRect44, "oculus_airlink_filled_24", "Oculus Air Link", "Not Connected", new r3(this, 13));
        boolean soundsOff44 = !this.a1.getBoolean("sounds", true);
        boolean night44 = this.a1.getBoolean("night", false);
        boolean micMuted44 = this.y4();
        Boolean off44 = Boolean.FALSE;
        Object[] resetButton44 = new Object[] {"qs:reset", "move_filled_24", "Reset view", off44, new c3(this, 25)};
        Object[] muteButton44 = new Object[] {"qs:mute", micMuted44 ? "microphone_off_filled_24" : "microphone_on_filled_24", micMuted44 ? "Microphone muted" : "Mute Microphone", Boolean.valueOf(micMuted44), new r3(this, 15)};
        Object[] nightButton44 = new Object[] {"qs:night", "night_mode_filled_24", "Night display", Boolean.valueOf(night44), new T2(4, this, night44)};
        Object[] dndButton44 = new Object[] {"qs:dnd", "do_not_disturb_on_filled_24", "Do not disturb", Boolean.valueOf(soundsOff44), new T2(5, this, soundsOff44)};
        boolean passthrough44 = this.v3() == 2;
        Object[] passthroughButton44 = new Object[] {"qs:pt", "pass_through_filled_24", "Passthrough", Boolean.valueOf(passthrough44), new r3(this, 8)};
        Object[] viewButton44 = new Object[] {"qs:view", "desktop_filled_24", "Switch View", Boolean.valueOf(this.a1.getBoolean("full_view", false)), new r3(this, 9)};
        Object[] photoButton44 = new Object[] {"qs:photo", "camera_filled_24", "Take photo", off44, new f3(this, 15)};
        String recIcon44 = this.t4() ? "stop_circle_filled_24" : "video_capture_filled_24";
        String recLabel44 = this.t4() ? "Stop recording" : "Record video";
        Object[] recButton44 = new Object[] {"qs:rec", recIcon44, recLabel44, Boolean.valueOf(this.t4()), new z0(this, 26)};
        Object[] handsButton44 = new Object[] {"qs:hands", "hand_tracking_filled_24", "Hand tracking", Boolean.valueOf(this.a1.getBoolean("hand_tracking", true)), new r3(this, 10)};
        Object[][] buttons44 = new Object[][] {resetButton44, muteButton44, nightButton44, dndButton44, passthroughButton44, viewButton44, photoButton44, recButton44, handsButton44, new Object[] {"qs:voice", "assistant_filled_24", this.W6 ? "Listening\u2026" : "Voice Cmd", Boolean.valueOf(this.W6), new f3(this, 13)}};
        float buttonTop44 = 506.0f;
        float buttonLeft44 = 44.0f;
        int b44 = 0;
        while (true) {
            if (b44 >= 10) {
                return;
            }
            Object[] button44 = buttons44[b44];
            if (buttonLeft44 + 224.0f > innerRight44 + 1.0f) {
                buttonLeft44 = 44.0f;
                buttonTop44 = buttonTop44 + 96.0f;
            }
            String buttonId44 = (String) button44[0];
            if (!"qs:mute".equals(buttonId44) && !"qs:rec".equals(buttonId44)) {
                RectF buttonRect44 = new RectF(buttonLeft44, buttonTop44, 224.0f + buttonLeft44, 80.0f + buttonTop44);
                this.d4(canvas, buttonId44, buttonRect44, (String) button44[1], ((Boolean) button44[3]).booleanValue(), this.i, this.l, (Runnable) button44[4]);
            } else {
                RectF redButtonRect44 = new RectF(buttonLeft44, buttonTop44, 224.0f + buttonLeft44, 80.0f + buttonTop44);
                this.d4(canvas, buttonId44, redButtonRect44, (String) button44[1], ((Boolean) button44[3]).booleanValue(), 0xFFFF5B5B, 0xFFFF5A5A, (Runnable) button44[4]);
            }
            buttonLeft44 = buttonLeft44 + 240.0f;
            b44++;
        }
    }
    this.a1.getInt("theme", 0); // the result is not used
    Drawable drawable = this.b4(this.l8());
    if (drawable != null) {
        drawable.setTint(this.f);
        drawable.setBounds((int) 46.0f, (int) 41.0f, (int) 90.0f, (int) 67.0f);
        drawable.draw(canvas);
    }
    String batteryText57 = this.b4 < 0 ? "--" : o.a.e(this.b4, "%");
    Paint.Align align = Paint.Align.LEFT;
    float batteryTextRight = 100.0f + this.f8(canvas, batteryText57, 100.0f, 62.0f, 22.0f, this.f, this.A1, align, 0.0f);
    this.M1(canvas, "headset_filled_16", batteryTextRight + 22.0f, 54.0f, 28.0f, this.f);
    float leftTouchX = batteryTextRight + 66.0f;
    this.M1(canvas, "touch_2_left_filled_24", leftTouchX, 54.0f, 30.0f, this.f);
    String leftTouchText = this.W3.a < 0 ? "--" : o.a.e(this.W3.a, "%");
    float leftTouchTextX = leftTouchX + 22.0f;
    float rightTouchX = leftTouchTextX + this.f8(canvas, leftTouchText, leftTouchTextX, 62.0f, 22.0f, this.f, this.z1, align, 0.0f) + 36.0f;
    this.M1(canvas, "touch_2_right_filled_24", rightTouchX, 54.0f, 30.0f, this.f);
    this.f8(canvas, this.W3.b < 0 ? "--" : o.a.e(this.W3.b, "%"), rightTouchX + 22.0f, 62.0f, 22.0f, this.f, this.z1, align, 0.0f);
    this.f8(canvas, this.G3("EEE, MMM d, yyyy", Locale.getDefault()), w / 2.0f, 63.0f, 25.0f, this.f, this.A1, Paint.Align.CENTER, 0.0f);
    float innerRight = w - 46.0f;
    RectF settingsRect2 = new RectF(innerRight - (this.X4("Settings", 24.0f, this.A1) + 84.0f), 24.0f, innerRight, 84.0f);
    this.w0(canvas, this.N3, "qs:settings", settingsRect2, 30.0f, 0x00000000, this.l, new r3(this, 7));
    this.M1(canvas, "settings_filled_24", settingsRect2.left + 34.0f, settingsRect2.centerY(), 32.0f, this.f);
    this.f8(canvas, "Settings", settingsRect2.left + 60.0f, settingsRect2.centerY() + 8.0f, 24.0f, this.f, this.A1, align, 0.0f);
    float rowWidth = w - 92.0f;
    float volume = this.o8();
    float halfRight = (rowWidth - 24.0f) / 2.0f + 46.0f;
    this.H6(canvas, "qs:volume", new RectF(46.0f, 108.0f, halfRight, 162.0f), volume < 0.01f ? "volume_off_filled_24" : "volume_on_filled_24", volume, new p3(this, 3));
    float halfLeft = halfRight + 24.0f;
    RectF brightnessRect = new RectF(halfLeft, 108.0f, innerRight, 162.0f);
    this.H6(canvas, "qs:brightness", brightnessRect, "screen_brightness_on_filled_24", this.N3(), new p3(this, 4));
    boolean wifiOn = this.q8();
    boolean passthroughOn = this.v3() == 2;
    RectF wifiRect = new RectF(46.0f, 190.0f, halfRight, 376.0f);
    String wifiIcon = wifiOn ? "wifi_on_filled_24" : "wifi_off_filled_24";
    String wifiText = wifiOn ? this.r8() : "Not Connected";
    this.V7(canvas, "qs:wifi", wifiRect, wifiIcon, "Wi-Fi", wifiText, false, new r3(this, 11));
    this.V7(canvas, "qs:pt", new RectF(halfLeft, 190.0f, innerRight, 376.0f), passthroughOn ? "new_pass_through_on_filled_24" : "new_pass_through_off_filled_24", "Passthrough", passthroughOn ? "On" : "Off", passthroughOn, new r3(this, 8));
    float thirdWidth = (rowWidth - 48.0f) / 3.0f;
    float guardianRight = thirdWidth + 46.0f;
    this.V7(canvas, "qs:guardian", new RectF(46.0f, 404.0f, guardianRight, 590.0f), "guardian_filled_24", "Boundary", this.F9, false, new r3(this, 12));
    RectF bluetoothRect = new RectF(guardianRight + 24.0f, 404.0f, o.a.a(thirdWidth, 2.0f, 46.0f, 24.0f), 590.0f);
    this.V7(canvas, "qs:bt", bluetoothRect, "bluetooth_filled_24", "Bluetooth", "Not Connected", false, new H3(this, 25));
    RectF linkRect = new RectF(o.a.l(thirdWidth, 24.0f, 2.0f, 46.0f), 404.0f, innerRight, 590.0f);
    this.V7(canvas, "qs:link", linkRect, "oculus_airlink_filled_24", "Quest Link", "Not Connected", false, new r3(this, 13));
    boolean soundsOff = !this.a1.getBoolean("sounds", true);
    boolean nightOn = this.a1.getBoolean("night", false);
    boolean micMuted = this.y4();
    boolean fullView = this.a1.getBoolean("full_view", false);
    boolean handTracking = this.a1.getBoolean("hand_tracking", true);
    Object[] muteButton = new Object[] {"qs:mute", micMuted ? "microphone_off_filled_24" : "microphone_on_filled_24", "Microphone", Boolean.valueOf(micMuted), Integer.valueOf(micMuted ? 0xFFB92328 : this.i), new r3(this, 15)};
    Boolean off = Boolean.FALSE;
    Object[] resetButton = new Object[] {"qs:reset", "move_filled_24", "Reset view", off, Integer.valueOf(this.i), new c3(this, 25)};
    Object[] nightButton = new Object[] {"qs:night", "night_mode_filled_24", "Night mode", Boolean.valueOf(nightOn), Integer.valueOf(this.i), new T2(4, this, nightOn)};
    Object[] dndButton = new Object[] {"qs:dnd", "do_not_disturb_on_filled_24", "Do Not Disturb", Boolean.valueOf(soundsOff), Integer.valueOf(this.i), new T2(5, this, soundsOff)};
    Object[] voiceButton = new Object[] {"qs:voice", "assistant_filled_24", this.W6 ? "Listening\u2026" : "Voice Commands", Boolean.valueOf(this.W6), Integer.valueOf(this.i), new f3(this, 13)};
    Object[] viewButton = new Object[] {"qs:view", "desktop_filled_24", "Switch view", Boolean.valueOf(fullView), Integer.valueOf(this.i), new T2(8, this, fullView)};
    Object[] bugButton = new Object[] {"qs:bug", "bug_filled_24", "Report problem", off, Integer.valueOf(this.i), new H3(this, 24)};
    Object[] moveButton = new Object[] {"qs:move", "move_reposition_alt_filled_24", "Move", off, Integer.valueOf(this.i), new c3(this, 25)};
    Object[] photoButton = new Object[] {"qs:photo", "camera_filled_24", "Take photo", off, Integer.valueOf(this.i), new f3(this, 15)};
    String recIcon = this.t4() ? "stop_circle_filled_24" : "video_capture_filled_24";
    String recLabel = this.t4() ? "Stop video" : "Record video";
    Object[][] buttons = new Object[][] {muteButton, resetButton, nightButton, dndButton, voiceButton, viewButton, bugButton, moveButton, photoButton, new Object[] {"qs:rec", recIcon, recLabel, Boolean.valueOf(this.t4()), Integer.valueOf(0xFFB92328), new z0(this, 26)}, new Object[] {"qs:hands", "hand_tracking_filled_24", "Hand tracking", Boolean.valueOf(handTracking), Integer.valueOf(this.i), new T2(9, this, handTracking)}};
    float buttonWidth = (rowWidth - (float) 5 * 24.0f) / (float) 6;
    for (int i = 0; i < 11; i++) {
        Object[] button = buttons[i];
        float buttonLeft = o.a.l(buttonWidth, 24.0f, (float) (i % 6), 46.0f);
        float buttonTop = (float) (i / 6) * 170.0f + 618.0f;
        float buttonBottom = 144.0f + buttonTop;
        if (buttonBottom > h - 8.0f) {
            break;
        }
        RectF buttonRect = new RectF(buttonLeft, buttonTop, buttonLeft + buttonWidth, buttonBottom);
        String hitId = (String) button[0];
        boolean isOn = ((Boolean) button[3]).booleanValue();
        int onColor = ((Integer) button[4]).intValue();
        int hand = this.N3;
        int buttonColor = isOn ? onColor : this.e;
        this.w0(canvas, hand, hitId, buttonRect, 24.0f, buttonColor, this.l, new o.O(this, button, 27));
        float pressScale = this.T5(this.N3, hitId);
        int contentColor = isOn ? 0xFFFFFFFF : this.f;
        canvas.save();
        canvas.scale(pressScale, pressScale, buttonRect.centerX(), buttonRect.centerY());
        this.M1(canvas, (String) button[1], buttonRect.centerX(), buttonRect.centerY() - 16.0f, 36.0f, contentColor);
        this.f8(canvas, (String) button[2], buttonRect.centerX(), buttonRect.bottom - 26.0f, 17.0f, contentColor, this.z1, Paint.Align.CENTER, buttonWidth - 14.0f);
        canvas.restore();
    }
}

