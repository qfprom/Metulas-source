// FRAGMENT
// Scrolls the active page to y offset a2, limited to its range. a1: panel id (only for the avatar editor, panels 4 and 5). Suggested name: scrollTo.
// h2/i2: page scroll and limit, l2/m2: settings list, o7/p7: chat, s8/t8 and u8/v8: avatar editor lists.
public final void O6(int panel, float value) {
    if (this.I1) {
        I4 main = this.M3[0];
        if (main.b && main.a == D4.p) {
            if (panel != 4) {
                float rightScroll = Math.max(0.0f, Math.min(this.v8, value));
                if (rightScroll == this.u8) {
                    return;
                }
                this.u8 = rightScroll;
                this.R4(5);
                return;
            }
            float leftScroll = Math.max(0.0f, Math.min(this.t8, value));
            if (leftScroll == this.s8) {
                return;
            }
            this.s8 = leftScroll;
            this.R4(4);
            return;
        }
    }
    if (this.n7 && this.R1 == D4.n) {
        float chatScroll = Math.max(0.0f, Math.min(this.p7, value));
        if (chatScroll != this.o7) {
            this.o7 = chatScroll;
            this.R4(this.N3);
        }
    } else {
        D4 page = this.R1;
        if (page != D4.c) {
            if (page != D4.l || !this.Z0()) {
                D4 page2 = this.R1;
                if (page2 == D4.a || page2 == D4.i || page2 == D4.j || page2 == D4.k || page2 == D4.n || page2 == D4.o || page2 == D4.p || page2 == D4.b && this.u4()) {
                    float scroll = Math.max(0.0f, Math.min(this.i2, value));
                    if (scroll != this.h2) {
                        this.h2 = scroll;
                        this.k2 = -1.0f;
                        long now = SystemClock.uptimeMillis();
                        if (now - this.V1 > 400L) {
                            this.Y0.f(0.35f, "sfx_scroll.ogg", true);
                        }
                        this.V1 = now;
                        this.R4(this.N3);
                    }
                }
            } else {
                T0 browserUi = this.Y0();
                if (browserUi.d == 0) {
                    if (browserUi.e != 4) {
                        S0 column = browserUi.t();
                        if (column != null) {
                            float columnScroll = Math.max(0.0f, Math.min(column.f, value));
                            if (columnScroll != column.e) {
                                column.e = columnScroll;
                                browserUi.i();
                            }
                        }
                    } else {
                        browserUi.R = Math.max(0.0f, Math.min(browserUi.S, value));
                        browserUi.i();
                    }
                }
            }
        } else {
            float listScroll = Math.max(0.0f, Math.min(this.m2, value));
            if (listScroll != this.l2) {
                this.l2 = listScroll;
                this.R4(this.N3);
            }
        }
    }
}
