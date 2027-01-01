// FRAGMENT
// Draws one window into its canvas: size per theme, frame, title bar or window bar, grab handle, then the page itself (u1).
// Suggested name: drawWindow. Theme J4.r: 0 v44, 1 v57 (C4), 2 v17 (A4), 3 v1 (z4), 4 Home 1.0 (q4), 5 Rift (u4), 6 SteamVR (x4), 7 v50 (B4).
// D4: a LIBRARY, b QUICK, h WELCOME, i FILES, k EXPLORE, l BROWSER, n PEOPLE, o STORE, q PLUGIN, r CONNECTIONS, s PC. T1/U1 = window size in pixels, H2 = open animation, E1 = content offset y.
public final void a2(Canvas canvas) {
    if (!this.z4 || this.R1 != D4.l) {
        if (this.g5.a() && this.R1 == D4.h) {
            if (this.T1 != this.g5.Q() || this.U1 != this.g5.v()) {
                this.T1 = this.g5.Q();
                this.U1 = this.g5.v();
                this.r6(this.N3, 1.0f);
            }
            this.g5.l(canvas, (float) this.T1, (float) this.U1);
            return;
        }
        if (this.A4()) {
            if (this.R1 != D4.l && (this.T1 != 1480 || this.U1 != 860)) {
                this.T1 = 1480;
                this.U1 = 860;
                this.r6(this.N3, 1.0f);
            }
            float w = (float) this.T1;
            float h = (float) this.U1;
            boolean hasTitleBar = this.R3(this.R1);
            float barH = hasTitleBar ? 56.0f : 0.0f;
            if (hasTitleBar) {
                float pillLeft = (w - 216.0f) * 0.5f;
                float pillRight = pillLeft + 216.0f;
                float pillBodyRight = pillRight - 50.0f;
                this.z6(canvas, pillLeft, 6.0f, pillBodyRight, 48.0f, 21.0f, 0xe61f2024);
                this.C5(canvas, new RectF(pillLeft, 6.0f, pillBodyRight, 48.0f), 21.0f, 0x26ffffff, 1.2f);
                float moveLeft = 54.0f + pillLeft;
                RectF v17LeftRect = new RectF(pillLeft + 4.0f, 8.0f, moveLeft, 46.0f);
                this.w0(canvas, this.N3, "v17:left", v17LeftRect, 18.0f, 0, 0x28ffffff, new V3(this, 14));
                this.f8(canvas, "\u2039", v17LeftRect.centerX(), v17LeftRect.centerY() + 9.0f, 28.0f, 0xffe8e8e8, this.A1, Paint.Align.CENTER, 0.0f);
                float moveRight = pillLeft + 112.0f;
                RectF moveRect = new RectF(moveLeft, 8.0f, moveRight, 46.0f);
                if (this.a4("grab:main") || this.I3 && this.B2 == this.N3) {
                    this.z6(canvas, moveRect.left, moveRect.top, moveRect.right, moveRect.bottom, 18.0f, 0x28ffffff);
                }
                this.M1(canvas, "move_filled_24", moveRect.centerX(), moveRect.centerY(), 20.0f, 0xffe8e8e8);
                this.i6(this.N3, "grab:main", moveRect, null).k = true;
                RectF v17RightRect = new RectF(moveRight, 8.0f, pillLeft + 162.0f, 46.0f);
                this.w0(canvas, this.N3, "v17:right", v17RightRect, 18.0f, 0, 0x28ffffff, new V3(this, 20));
                this.f8(canvas, "\u203a", v17RightRect.centerX(), v17RightRect.centerY() + 9.0f, 28.0f, 0xffe8e8e8, this.A1, Paint.Align.CENTER, 0.0f);
                RectF closeRect = new RectF(pillRight - 42.0f, 6.0f, pillRight, 48.0f);
                this.w0(canvas, this.N3, "close", closeRect, 21.0f, 0xe61f2024, 0xff3a3c42, new V3(this, 28));
                this.C5(canvas, closeRect, 21.0f, 0x26ffffff, 1.2f);
                this.M1(canvas, "close_filled_24", closeRect.centerX(), closeRect.centerY(), 18.0f, 0xfff0f0f0);
            }
            float bottom = barH + h;
            this.F5(canvas, 0.0f, barH, w, bottom, 16.0f);
            canvas.save();
            canvas.clipRect(0.0f, barH, w, bottom);
            canvas.translate(0.0f, barH);
            this.E1 = barH;
            this.u1(canvas, w, h);
            this.E1 = 0.0f;
            canvas.restore();
            this.C5(canvas, new RectF(0.75f, barH + 0.75f, w - 0.75f, bottom - 0.75f), 16.0f, 0x1affffff, 1.2f);
            return;
        }
        if (this.x4()) {
            // LEFT OUT: Steam
            return;
        }
        if (this.u4()) {
            // LEFT OUT: Rift
            return;
        }
        if (this.q4()) {
            // LEFT OUT: Home 1.0
            return;
        }
        if (this.z4()) {
            if (this.R1 != D4.l && (this.T1 != 1480 || this.U1 != 860)) {
                this.T1 = 1480;
                this.U1 = 860;
                this.r6(this.N3, 1.0f);
            }
            float w = (float) this.T1;
            float h = (float) this.U1;
            if (this.R1 != D4.a && this.R1 != D4.l && (this.R1 != D4.n || this.g7 || this.p4()) && (this.R1 != D4.i || this.B >= 0)) {
                this.z6(canvas, 0.0f, 0.0f, w, h, 12.0f, 0xff26272b);
                this.C5(canvas, new RectF(0.75f, 0.75f, w - 0.75f, h - 0.75f), 12.0f, 0xff3a3c42, 1.2f);
            }
            canvas.save();
            canvas.clipRect(0.0f, 0.0f, w, h);
            this.E1 = 0.0f;
            this.u1(canvas, w, h);
            canvas.restore();
            return;
        }
        L911: {
            int defaultW = this.C4() ? 1624 : 1536;
            int defaultH = this.C4() ? 1040 : 960;
            int texture;
            float scale;
            if (this.R1 != D4.o || this.T1 == 1920 && this.U1 == 920) {
                if (this.R1 != D4.b || !this.C4() || this.T1 == 1352 && this.U1 == 1040) {
                    if (this.R1 != D4.r || this.T1 == 540 && this.U1 == defaultH) {
                        if (this.R1 == D4.l || this.R1 == D4.o || this.R1 == D4.q || this.R1 == D4.r || this.R1 == D4.b && this.C4() || this.T1 == defaultW && this.U1 == defaultH) {
                            break L911;
                        }
                        this.T1 = defaultW;
                    } else {
                        this.T1 = 540;
                    }
                    this.U1 = defaultH;
                } else {
                    this.T1 = 1352;
                    this.U1 = 1040;
                }
                texture = this.N3;
                scale = 1.0f;
            } else {
                this.T1 = 1920;
                this.U1 = 920;
                texture = this.N3;
                scale = 1.12f;
            }
            this.r6(texture, scale);
        }
        float w = (float) this.T1;
        float h = (float) this.U1;
        float barH = this.X7();
        boolean hasTitleBar = this.R3(this.R1);
        boolean v57 = this.C4();
        float radius = (float) (v57 ? 11 : 12) * 2.0f;
        if (!v57 || !hasTitleBar) {
            if (hasTitleBar) {
                canvas.save();
                canvas.clipRect(0.0f, 0.0f, w, h);
                this.F5(canvas, 0.0f, 0.0f, w, h + 40.0f, radius);
                canvas.restore();
            } else {
                this.F5(canvas, 0.0f, 0.0f, w, h, radius);
            }
            if (!this.B4() || !(this.H2 < 0.995f) || this.R1 == D4.l || this.R1 == D4.q) {
                this.u1(canvas, w, h);
            } else {
                float eased = J4.h3(this.H2);
                float zoom = 0.015f * eased + 0.985f;
                canvas.saveLayerAlpha(0.0f, 0.0f, w, h, Math.round((eased * 0.75f + 0.25f) * 255.0f));
                canvas.scale(zoom, zoom, w * 0.5f, h * 0.5f);
                this.u1(canvas, w, h);
                canvas.restore();
            }
            if (!hasTitleBar) {
                if (this.S3(this.R1)) {
                    float grabY = h + 24.0f;
                    boolean grabHover = this.a4("grab:main");
                    float centerX = w / 2.0f;
                    this.z6(canvas, centerX - (float) (grabHover ? 110 : 90), grabY, (float) (grabHover ? 110 : 90) + centerX, grabY + 12.0f, 6.0f, grabHover ? -1 : 0xccf0f0f0);
                    this.i6(this.N3, "grab:main", new RectF(centerX - 180.0f, h + 4.0f, centerX + 180.0f, h + 64.0f), null).k = true;
                }
                return;
            }
            canvas.save();
            float barBottom = h + barH;
            canvas.clipRect(0.0f, h, w, barBottom);
            this.z6(canvas, 0.0f, h - 40.0f, w, barBottom, radius, this.p);
            canvas.restore();
            float buttonTop = h + 6.0f;
            float buttonBottom = barBottom - 6.0f;
            RectF closeRect = new RectF(12.0f, buttonTop, 84.0f, buttonBottom);
            this.w0(canvas, this.N3, "close", closeRect, 8.0f, 0, this.l, new V3(this, 28));
            this.M1(canvas, "close_filled_24", closeRect.centerX(), closeRect.centerY(), 36.0f, this.f);
            RectF minimizeRect = new RectF(92.0f, buttonTop, 164.0f, buttonBottom);
            this.w0(canvas, this.N3, "minimize", minimizeRect, 8.0f, 0, this.l, new a4(this, 11));
            this.z6(canvas, minimizeRect.centerX() - 14.0f, minimizeRect.centerY() - 2.0f, minimizeRect.centerX() + 14.0f, minimizeRect.centerY() + 2.0f, 2.0f, this.f);
            float centerX = w / 2.0f;
            this.f8(canvas, this.E5(), centerX, barH / 2.0f + h + 9.0f, 26.0f, this.f, this.z1, Paint.Align.CENTER, w - 400.0f);
            if (this.R1 == D4.l) {
                RectF moreRect = new RectF(w - 92.0f, buttonTop, w - 20.0f, buttonBottom);
                this.w0(canvas, this.N3, "b:more2", moreRect, 8.0f, 0, this.l, new a4(this, 4));
                this.M1(canvas, "more_horizontal_filled_24", moreRect.centerX(), moreRect.centerY(), 34.0f, this.f);
            }
            float grabY = barBottom + 24.0f;
            boolean grabHover = this.a4("grab:main");
            this.z6(canvas, centerX - (float) (grabHover ? 110 : 90), grabY, (float) (grabHover ? 110 : 90) + centerX, grabY + 12.0f, 6.0f, grabHover ? -1 : 0xccf0f0f0);
            this.i6(this.N3, "grab:main", new RectF(centerX - 180.0f, barBottom + 4.0f, centerX + 180.0f, h + 160.0f), null).k = true;
            if (this.R1 == D4.l) {
                this.t2(canvas, w, barBottom);
            }
            return;
        }
        float totalH;
        L1070: {
            totalH = h + barH;
            this.F5(canvas, 0.0f, 0.0f, w, totalH, radius);
            canvas.save();
            canvas.clipRect(0.0f, 0.0f, w, barH);
            this.z6(canvas, 0.0f, 0.0f, w, barH + radius, radius, this.p);
            canvas.restore();
            this.w1.setColor(this.a1.getInt("theme", 0) == 1 ? 0x16000000 : 0x0effffff);
            canvas.drawRect(0.0f, barH - 1.5f, w, barH, this.w1);
            D4 panel = this.R1;
            this.i6(this.N3, "grab:main_bar", new RectF(panel == D4.l || panel == D4.k ? 84.0f : 24.0f, 0.0f, w - 156.0f, barH), null).k = true;
            float iconX, iconY, iconSize;
            if (this.R1 == D4.l) {
                RectF moreRect = new RectF(18.0f, 8.0f, 72.0f, barH - 8.0f);
                this.w0(canvas, this.N3, "b:more2", moreRect, moreRect.height() / 2.0f, 0, this.l, new a4(this, 4));
                iconX = moreRect.centerX();
                iconY = moreRect.centerY();
                iconSize = this.T5(this.N3, "b:more2") * 26.0f;
            } else {
                if (this.R1 != D4.k) {
                    break L1070;
                }
                RectF moreRect = new RectF(18.0f, 8.0f, 72.0f, barH - 8.0f);
                this.w0(canvas, this.N3, "ex:more", moreRect, moreRect.height() / 2.0f, 0, this.l, new a4(this, 5));
                iconX = moreRect.centerX();
                iconY = moreRect.centerY();
                iconSize = this.T5(this.N3, "ex:more") * 24.0f;
            }
            this.M1(canvas, "more_horizontal_filled_16", iconX, iconY, iconSize, this.f);
        }
        float centerX = w / 2.0f;
        this.f8(canvas, this.E5(), centerX, barH / 2.0f + 7.5f, 21.0f, this.f, this.A1, Paint.Align.CENTER, w - 360.0f);
        float buttonBottom = barH - 8.0f;
        RectF closeRect = new RectF(w - 72.0f, 8.0f, w - 18.0f, buttonBottom);
        this.w0(canvas, this.N3, "close", closeRect, closeRect.height() / 2.0f, 0, this.l, new V3(this, 28));
        this.M1(canvas, "close_filled_16", closeRect.centerX(), closeRect.centerY(), this.T5(this.N3, "close") * 22.0f, this.f);
        float closeLeft = closeRect.left;
        RectF minimizeRect = new RectF(closeLeft - 58.0f, 8.0f, closeLeft - 4.0f, buttonBottom);
        this.w0(canvas, this.N3, "minimize", minimizeRect, minimizeRect.height() / 2.0f, 0, this.l, new a4(this, 11));
        this.M1(canvas, "minimize_filled_16", minimizeRect.centerX(), minimizeRect.centerY(), this.T5(this.N3, "minimize") * 22.0f, this.f);
        float contentH = Math.max(120.0f, h - 24.0f);
        canvas.save();
        float contentBottom = totalH - 24.0f;
        canvas.clipRect(0.0f, barH, w, contentBottom);
        canvas.translate(0.0f, barH);
        this.E1 = barH;
        if (!(this.H2 < 0.995f) || this.R1 == D4.l || this.R1 == D4.q) {
            this.u1(canvas, w, contentH);
        } else {
            float eased = J4.h3(this.H2);
            canvas.saveLayerAlpha(0.0f, 0.0f, w, contentH, Math.round((eased * 0.75f + 0.25f) * 255.0f));
            float zoom = eased * 0.015f + 0.985f;
            canvas.scale(zoom, zoom, w * 0.5f, contentH * 0.5f);
            this.u1(canvas, w, contentH);
            canvas.restore();
        }
        this.E1 = 0.0f;
        canvas.restore();
        canvas.save();
        canvas.clipRect(0.0f, contentBottom, w, totalH);
        this.F5(canvas, 0.0f, 0.0f, w, totalH, radius);
        canvas.restore();
        this.C5(canvas, new RectF(0.75f, 0.75f, w - 0.75f, totalH - 0.75f), radius, this.a1.getInt("theme", 0) == 1 ? 0x1e000000 : 0x1cffffff, 1.4f);
        int slot = J4.X6(this.N3);
        float hoverAnim = slot < 0 || slot >= 3 ? 0.0f : this.J2[slot];
        float pointerX = slot < 0 || slot >= 3 ? -1.0f : this.M2[slot];
        float grabAlpha = this.a4("grab:main") || this.I3 && this.B2 == this.N3 ? Math.max(0.01f, J4.h3(hoverAnim)) : J4.h3(hoverAnim);
        if (grabAlpha > 0.01f) {
            this.f3(canvas, pointerX >= 0.0f ? Math.max(128.0f, Math.min(w - 128.0f, pointerX)) : centerX, totalH + 22.0f, 128.0f, 5.5f, grabAlpha);
        }
        this.i6(this.N3, "grab:main", new RectF(16.0f, totalH - 2.0f, w - 16.0f, h + 160.0f), null).k = true;
        if (this.R1 == D4.l) {
            this.t2(canvas, w, totalH);
        }
    }
}
