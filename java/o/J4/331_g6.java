// FRAGMENT
// Redraws one UI canvas: clears it, resets its hit list i1[index] and calls the page for it. 0 loading dots or logo, 1 dock (w1), 2 power menu or window, 3 Q1, 4/5 avatar editor, 6 toast (b3), 7 call bar (v57).
// Suggested name: renderCanvas. The bodies of L2 (power menu: b 1 = question, else progress; e restart; c/d start and last time; k/l icon paths) and of o6 (y5: focus ring) are inlined here by the compiler.
// Theme power.a.r as in a2. The ternaries on `steam` keep the Steam colours.
public final void g6(int index) {
    Canvas canvas;
    L1120: {
        canvas = this.h1[index];
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        this.i1[index] = new ArrayList();
        this.n6 = index;
        if (index == 0) {
            if (this.K5 || this.Y5 || this.i6 && this.G1 || this.i4 != null) {
                double startTime;
                if (this.K5) {
                    startTime = this.N5;
                } else {
                    startTime = this.Y5 ? this.a6 : this.k6;
                }
                double phase = startTime * 1.35 % 3.0;
                for (int i = 0; i < 3; i++) {
                    double distance = Math.abs(phase - (double) i);
                    float pulse = (float) Math.pow((Math.cos(Math.min(1.0, (distance > 1.5 ? 3.0 - distance : distance) / 1.15) * 3.141592653589793) + 1.0) * 0.5, 1.35);
                    int grey = Math.max(150, Math.min(255, Math.round(105.0f * pulse + 150.0f)));
                    this.w1.setColor(Math.max(58, Math.min(255, Math.round(197.0f * pulse + 58.0f))) << 24 | grey << 16 | grey << 8 | grey);
                    canvas.drawCircle((float) (i - 1) * 58.0f + 512.0f, 512.0f, pulse * 4.5f + 13.5f, this.w1);
                }
            } else if (this.x4()) {
                // LEFT OUT: Steam
            } else {
                this.M1(canvas, "oculus_filled_48", 512.0f, 512.0f, 900.0f, -1);
            }
        } else if (index == 1) {
            this.w1(canvas);
        } else if (index == 3) {
            this.Q1(canvas);
        } else if (index == 6) {
            this.b3(canvas);
        } else if (index == 7) {
            this.z5 = new RectF();
            this.A5 = new RectF();
            if (this.C4()) {
                float w = (float) J4.I9[7];
                float h = (float) J4.J9[7];
                boolean light = this.a1.getInt("theme", 0) == 1;
                int pillColor = light ? 0xf0e3e9ee : 0xf0212b37;
                int strokeColor = light ? 0x22000000 : 0x28ffffff;
                if (this.e1 == null || this.A7 != null) {
                    if (this.A7 != null) {
                        float barLeft = (w - 480.0f) / 2.0f;
                        RectF bar = new RectF(barLeft, 16.0f, 480.0f + barLeft, 96.0f);
                        this.z6(canvas, bar.left, bar.top, bar.right, bar.bottom, 44.0f, pillColor);
                        this.C5(canvas, bar, 44.0f, strokeColor, 1.4f);
                        this.i6(7, "grab:call", new RectF(bar.left, bar.top, bar.right, bar.bottom), null).k = true;
                        RectF viewRect = new RectF(bar.left + 8.0f, bar.top + 8.0f, bar.right - 204.0f, bar.bottom - 8.0f);
                        this.w0(canvas, 7, "dp:view", viewRect, 36.0f, 0, this.l, new d4(this, 5));
                        this.M1(canvas, "phone_filled_24", bar.left + 44.0f, bar.centerY(), 32.0f, 0xff2bd47d);
                        this.f8(canvas, this.A7, bar.left + 80.0f, bar.centerY() + 8.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, viewRect.width() - 78.0f);
                        float cy = bar.centerY();
                        float leaveRight = bar.right - 18.0f;
                        float buttonTop = cy - 25.0f;
                        float buttonBottom = cy + 25.0f;
                        RectF leaveRect = new RectF(leaveRight - 50.0f, buttonTop, leaveRight, buttonBottom);
                        this.w0(canvas, 7, "dp:leave", leaveRect, 25.0f, 0, 0x38e52938, new d4(this, 8));
                        this.M1(canvas, "party_leave_filled_24", leaveRect.centerX(), leaveRect.centerY(), 28.0f, 0xffe52938);
                        T4 link = this.d1;
                        boolean sharing = link != null && link.C;
                        float shareRight = leaveRect.left - 12.0f;
                        RectF shareRect = new RectF(shareRight - 50.0f, buttonTop, shareRight, buttonBottom);
                        this.w0(canvas, 7, "dp:share", shareRect, 25.0f, sharing ? this.i : 0, this.l, new T2(25, this, sharing));
                        this.M1(canvas, "desktop_filled_24", shareRect.centerX(), shareRect.centerY(), 25.0f, sharing ? -1 : this.f);
                        float muteRight = shareRect.left - 12.0f;
                        RectF muteRect = new RectF(muteRight - 50.0f, buttonTop, muteRight, buttonBottom);
                        this.w0(canvas, 7, "dp:mute", muteRect, 25.0f, this.f7 ? 0x38e52938 : 0, this.l, new d4(this, 12));
                        this.M1(canvas, this.f7 ? "microphone_off_filled_24" : "microphone_on_filled_24", muteRect.centerX(), muteRect.centerY(), 25.0f, this.f7 ? 0xffff5a5f : this.f);
                        float smallLeft = (w - 122.0f) / 2.0f;
                        float smallTop = bar.bottom + 10.0f;
                        float smallRight = 122.0f + smallLeft;
                        RectF smallBar = new RectF(smallLeft, smallTop, smallRight, smallTop + 50.0f);
                        this.z6(canvas, smallBar.left, smallBar.top, smallBar.right, smallBar.bottom, 25.0f, pillColor);
                        this.C5(canvas, smallBar, 25.0f, strokeColor, 1.2f);
                        RectF camRect = new RectF(smallBar.left + 6.0f, smallBar.top + 4.0f, smallBar.centerX() - 2.0f, smallBar.bottom - 4.0f);
                        float camRadius = camRect.height() / 2.0f;
                        int camColor;
                        if (this.E3(D4.e) < 0) {
                            camColor = 0;
                        } else {
                            camColor = light ? 0xffb6c3ce : 0xff394c58;
                        }
                        this.w0(canvas, 7, "dp:cam", camRect, camRadius, camColor, this.l, new d4(this, 18));
                        this.M1(canvas, "camera_filled_24", camRect.centerX(), camRect.centerY(), 21.0f, this.f);
                        RectF callToggleRect = new RectF(smallBar.centerX() + 2.0f, smallBar.top + 4.0f, smallBar.right - 6.0f, smallBar.bottom - 4.0f);
                        this.w0(canvas, 7, "dp:calltog", callToggleRect, callToggleRect.height() / 2.0f, light ? 0xffc0cbd4 : 0xff3a4a55, this.l, new d4(this, 22));
                        this.M1(canvas, "phone_filled_24", callToggleRect.centerX(), callToggleRect.centerY(), 21.0f, 0xff2bd47d);
                        if (this.a4("grab:call") || this.a4("grab:call_bar") || this.I3 && this.B2 == 7) {
                            this.f3(canvas, w / 2.0f, smallBar.bottom + 8.0f, 64.0f, 4.5f, 1.0f);
                        }
                        this.i6(7, "grab:call_bar", new RectF(smallLeft - 30.0f, smallBar.bottom - 2.0f, smallRight + 30.0f, h), null).k = true;
                        this.z5 = new RectF(bar.left - 6.0f, bar.top - 6.0f, bar.right + 6.0f, bar.bottom + 6.0f);
                        this.A5 = new RectF(smallBar.left - 6.0f, smallBar.top - 6.0f, smallBar.right + 6.0f, h);
                    }
                } else {
                    R4 call = this.e1;
                    float ringLeft = (w - 648.0f) / 2.0f;
                    float ringTop = (h - 82.0f) / 2.0f - 10.0f;
                    RectF ringBar = new RectF(ringLeft, ringTop, 648.0f + ringLeft, 82.0f + ringTop);
                    this.z6(canvas, ringBar.left, ringBar.top, ringBar.right, ringBar.bottom, 44.0f, pillColor);
                    this.C5(canvas, ringBar, 44.0f, strokeColor, 1.4f);
                    this.i6(7, "grab:call", new RectF(ringBar.left, ringBar.top, ringBar.right, ringBar.bottom), null).k = true;
                    this.M1(canvas, "phone_filled_24", 42.0f + ringBar.left, ringBar.centerY(), 30.0f, 0xff2bd47d);
                    this.f8(canvas, call.b + " is calling\u2026", ringBar.left + 74.0f, ringBar.centerY() + 8.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, 312.0f);
                    float answerTop = ringBar.centerY() - 25.0f;
                    float declineRight = ringBar.right - 16.0f;
                    float answerBottom = answerTop + 50.0f;
                    RectF declineRect = new RectF(declineRight - 116.0f, answerTop, declineRight, answerBottom);
                    this.w0(canvas, 7, "dp:decline", declineRect, 25.0f, 0xffd92b3a, 0xffe8414f, new a4(this, 23));
                    this.f8(canvas, "Decline", declineRect.centerX(), declineRect.centerY() + 7.5f, 19.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
                    float acceptRight = declineRect.left - 12.0f;
                    RectF acceptRect = new RectF(acceptRight - 120.0f, answerTop, acceptRight, answerBottom);
                    this.w0(canvas, 7, "dp:accept", acceptRect, 25.0f, 0xff1d9e5b, 0xff28b76c, new e4(this, call, 0));
                    this.f8(canvas, "Answer", acceptRect.centerX(), acceptRect.centerY() + 7.5f, 19.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
                    this.z5 = new RectF(ringBar.left - 6.0f, ringBar.top - 6.0f, ringBar.right + 6.0f, ringBar.bottom + 6.0f);
                }
            }
        } else if (index != 2 || !this.h5.a()) {
            if (index != 2 || !this.i5.b()) {
                if (this.I1) {
                    I4 window = this.M3[0];
                    if (window.b && window.a == D4.p && index == 4) {
                        this.j1(canvas, 960.0f, 1120.0f);
                        break L1120;
                    }
                }
                if (this.I1) {
                    I4 window2 = this.M3[0];
                    if (window2.b && window2.a == D4.p && index == 5) {
                        this.k1(canvas);
                        break L1120;
                    }
                }
                this.a2(canvas);
            } else {
                this.i5.g(canvas);
            }
        } else {
            L2 power = this.h5;
            J4 powerUi = power.a;
            power.d = powerUi.F1;
            boolean steam = powerUi.x4();
            boolean v1 = power.a.r == 3;
            float titleSize = power.a.r == 2 || power.a.r == 0 ? 48.0f : 56.0f;
            Typeface titleFont = Typeface.create("sans-serif-black", 0);
            Typeface textFont = Typeface.create("sans-serif", 0);
            if (steam) {
                // LEFT OUT: Steam (own fonts)
            }
            if (power.b == 1) {
                float dialogH = (float) ((v1 ? 48 : 0) + 187) * 2.0f;
                float dialogTop = (640.0f - dialogH) / 2.0f;
                float dialogBottom = dialogH + dialogTop;
                power.a.z6(canvas, 30.0f, dialogTop, 1070.0f, dialogBottom, 20.0f, steam ? 0xff171d25 : 0xff111111);
                if (v1) {
                    power.a.z6(canvas, 478.0f, dialogTop - 72.0f, 622.0f, dialogTop + 72.0f, 72.0f, 0xffd8d8d8);
                    power.a.z6(canvas, 486.0f, dialogTop - 64.0f, 614.0f, dialogTop + 64.0f, 64.0f, 0xff000000);
                    Path powerIcon = power.l;
                    if (powerIcon == null) {
                        powerIcon = L2.e("M18,19.95C16.9,19.95 16,19.06 16,17.95L16,2C16,0.9 16.9,0 18,0C19.1,0 20,0.9 20,2L20,17.95C20,19.06 19.1,19.95 18,19.95zM18,38C8.07,38 0,29.93 0,20C0,14.12 2.89,8.59 7.72,5.23L10.01,8.51C6.25,11.13 4,15.43 4,20C4,27.72 10.28,34 18,34C25.72,34 32,27.72 32,20C32,15.43 29.75,11.13 25.99,8.51L28.28,5.23C33.11,8.59 36,14.12 36,20C36,29.93 27.93,38 18,38z");
                        power.l = powerIcon;
                    }
                    Paint iconPaint = new Paint(1);
                    iconPaint.setColor(0xffd8d8d8);
                    canvas.save();
                    canvas.translate(514.0f, dialogTop - 38.0f);
                    canvas.scale(2.0f, 2.0f);
                    canvas.drawPath(powerIcon, iconPaint);
                    canvas.restore();
                }
                float titleTop = dialogTop + 110.0f;
                power.a.f8(canvas, "Power off", 550.0f, titleTop + 52.0f, titleSize, 0xffdddddd, titleFont, Paint.Align.CENTER, 0.0f);
                if (v1) {
                    power.a.f8(canvas, "Do you want to shut down?", 550.0f, titleTop + 68.0f + 48.0f + 38.0f, 40.0f, 0xffdddddd, textFont, Paint.Align.CENTER, 0.0f);
                }
                float buttonsTop = dialogBottom - 148.0f;
                String[] labels = new String[]{"Cancel", "Restart", "Power off"};
                Runnable[] actions = new Runnable[]{new K2(power, 0), new K2(power, 1), new K2(power, 2)};
                for (int i = 0; i < 3; i++) {
                    RectF button = new RectF((float) i * 314.66666f + 78.0f + 12.0f, buttonsTop, (float) (i + 1) * 314.66666f + 78.0f - 12.0f, buttonsTop + 80.0f);
                    J4 buttonUi = power.a;
                    String id = "pw:" + i;
                    int buttonColor;
                    if (i == 2) {
                        buttonColor = steam ? 0xff1a9fff : 0xff005bb7;
                    } else {
                        buttonColor = 0xff363636;
                    }
                    buttonUi.w0(canvas, 2, id, button, 9.0f, buttonColor, i == 2 ? 0xff0880fa : 0xff555555, actions[i]);
                    power.a.f8(canvas, labels[i], button.centerX(), button.centerY() + 10.0f, 28.0f, -1, power.a.A1, Paint.Align.CENTER, button.width() - 24.0f);
                }
            } else {
                power.a.z6(canvas, 230.0f, 118.0f, 870.0f, 522.0f, 20.0f, steam ? 0xff171d25 : 0xff111111);
                double blink = (power.a.F1 - power.c) % 3.0 / 1.5;
                int logoColor = Color.argb(Math.round((0.5f - (float) Math.cos((double) (float) (blink < 1.0 ? 1.0 - blink : blink - 1.0) * 3.141592653589793) * 0.5f) * 255.0f), 221, 221, 221);
                if (steam) {
                    // LEFT OUT: Steam (own logo)
                } else {
                    Path logo = power.k;
                    if (logo == null) {
                        logo = L2.e("M75.38,38.22C74.04,39.14 72.57,39.69 70.98,39.95C69.4,40.2 67.82,40.15 66.23,40.15L33.52,40.15C31.93,40.15 30.35,40.2 28.76,39.95C27.17,39.69 25.7,39.13 24.37,38.22C21.7,36.37 20.09,33.36 20.09,30.11C20.1,26.86 21.7,23.85 24.37,22.01C25.7,21.09 27.18,20.54 28.77,20.28C30.35,20.03 31.93,20.08 33.52,20.08L66.23,20.08C67.82,20.08 69.4,20.03 70.99,20.29C72.57,20.54 74.05,21.1 75.38,22.02C78.05,23.86 79.66,26.87 79.65,30.12C79.65,33.37 78.05,36.38 75.38,38.22M88.57,6.82C85.05,4 81.04,2.05 76.66,1C74.16,0.4 71.65,0.13 69.08,0.05C67.18,-0.01 65.29,0 63.39,0L36.36,0C34.46,0 32.56,-0.01 30.66,0.05C28.09,0.13 25.59,0.4 23.08,1C18.71,2.06 14.69,4 11.18,6.82C4.11,12.49 -0,21.06 0,30.12C0,39.18 4.12,47.74 11.18,53.41C14.69,56.23 18.71,58.18 23.09,59.23C25.59,59.83 28.1,60.1 30.66,60.18C32.56,60.25 34.46,60.23 36.36,60.23L63.39,60.23C65.29,60.23 67.19,60.25 69.09,60.18C71.65,60.1 74.16,59.83 76.67,59.23C81.04,58.18 85.06,56.23 88.57,53.41C95.64,47.74 99.75,39.17 99.75,30.11C99.75,21.05 95.63,12.49 88.57,6.82z");
                        power.k = logo;
                    }
                    Paint logoPaint = new Paint(1);
                    logoPaint.setColor(logoColor);
                    canvas.save();
                    canvas.translate(510.0f, 166.0f);
                    canvas.scale(0.8f, 0.8f);
                    canvas.drawPath(logo, logoPaint);
                    canvas.restore();
                }
                power.a.f8(canvas, power.e ? "Restart" : "Power off", 550.0f, 314.0f, titleSize, 0xffdddddd, titleFont, Paint.Align.CENTER, 0.0f);
                power.a.f8(canvas, power.e ? "Restarting\u2026" : "Shutting down\u2026", 550.0f, 414.0f, 40.0f, 0xffdddddd, textFont, Paint.Align.CENTER, 0.0f);
            }
        }
    }
    if (this.o6.c && index == this.o6.d && this.o6.h != null) {
        String focusId = this.o6.e;
        if (focusId != null) {
            J4 ui = this.o6.a;
            F4 hit = ui.f5(index, focusId);
            if (hit != null && hit.b != null) {
                RectF focusRect = new RectF(hit.b);
                focusRect.inset(-3.0f, -3.0f);
                focusRect.left = Math.max(2.0f, focusRect.left);
                focusRect.top = Math.max(2.0f, focusRect.top);
                focusRect.right = Math.min(ui.g5(index) - 2.0f, focusRect.right);
                focusRect.bottom = Math.min(ui.d5(index) - 2.0f, focusRect.bottom);
                if (focusRect.width() > 4.0f && focusRect.height() > 4.0f) {
                    float focusMaxRadius;
                    L1192: {
                        if (ui.u4() || ui.q4()) {
                            focusMaxRadius = 4.0f;
                        } else {
                            if (ui.x4()) {
                                focusMaxRadius = 6.0f;
                                break L1192;
                            }
                            if (!ui.h5()) {
                                focusMaxRadius = 16.0f;
                                break L1192;
                            }
                            focusMaxRadius = 26.0f;
                        }
                    }
                    float focusRadius;
                    int focusColor;
                    L1219: {
                        focusRadius = Math.min(focusMaxRadius, Math.min(focusRect.width(), focusRect.height()) / 2.0f);
                        if (ui.u4() || ui.q4()) {
                            focusColor = 0xff2fa9e8;
                        } else {
                            if (ui.x4()) {
                                focusColor = -1;
                                break L1219;
                            }
                            focusColor = 0xfff2f6fa;
                        }
                    }
                    ui.C5(canvas, focusRect, focusRadius, focusColor, 3.5f);
                }
            }
        }
    }
    this.n6 = -1;
}
