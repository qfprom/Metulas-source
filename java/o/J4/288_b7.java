// FRAGMENT
// Builds 144 floats for the native side: the solid (touchable) areas of the 8 panels and their sizes.
// [panel * 16 + area * 4 + 0..3] = left, top, right, bottom of area 0..3; [128 + panel * 2] = width, [129 + panel * 2] = height.
// Suggested name: buildSolidRects
public final float[] b7() {
    float[] out = new float[144];
    float barHeight = this.X7();
    J4.a6(out, 1, 0, this.B5);
    J4.a6(out, 1, 1, this.C5);
    J4.a6(out, 1, 2, this.D5);
    int i = 0;
    int[] panelHeights;
    int[] panelWidths;
    while (true) {
        panelHeights = J4.J9;
        panelWidths = J4.I9;
        if (i >= 8) {
            break;
        }
        int offset = i * 2;
        out[offset + 128] = (float) panelWidths[i];
        out[offset + 129] = (float) panelHeights[i];
        i += 1;
    }
    boolean avatarEditor;
    B8: {
        this.g8();
        if (this.I1) {
            I4 mainPanel = this.M3[0];
            if (mainPanel.b && mainPanel.a == D4.p) {
                avatarEditor = true;
                break B8;
            }
        }
        avatarEditor = false;
    }
    int slot = 0;
    float centerX3;
    float contentBottom;
    RectF barRect;
    float centerX2;
    float sideTop;
    int powerOffset;
    float sideBottom;
    int guardianOffset;
    int avatarOffset;
    int browserOffset;
    I4 panel;
    float width;
    float height;
    boolean hasWindowBar;
    boolean hasSmallBar;
    int sizeOffset;
    float topBar;
    float bottom;
    float centerX;
    while (slot < 3) {
        int panelId = J4.L9[slot];
        if (panelId == 2 && this.h5.a()) {
            powerOffset = panelId * 2;
            out[powerOffset + 128] = 1100.0f;
            out[powerOffset + 129] = 640.0f;
            if (this.h5.b != 2) {
                J4.a6(out, panelId, 0, new RectF(0.0f, 0.0f, 1100.0f, 640.0f));
            }
        } else if (panelId == 2 && this.i5.b()) {
            guardianOffset = panelId * 2;
            out[guardianOffset + 128] = 1200.0f;
            out[guardianOffset + 129] = 1270.0f;
            if (!this.i5.h()) {
                J4.a6(out, panelId, 0, this.i5.w);
            }
        } else if (avatarEditor && (panelId == 4 || panelId == 5)) {
            avatarOffset = panelId * 2;
            out[avatarOffset + 128] = 960.0f;
            out[avatarOffset + 129] = 1120.0f;
            J4.a6(out, panelId, 0, new RectF(0.0f, 0.0f, 960.0f, 1120.0f));
        } else if (this.z4 && this.M3[slot].a == D4.l) {
            browserOffset = panelId * 2;
            out[browserOffset + 128] = (float) panelWidths[panelId];
            out[browserOffset + 129] = (float) panelHeights[panelId] - 160.0f - 160.0f;
        } else {
            panel = this.M3[slot];
            width = (float) panel.n;
            height = (float) panel.o;
            hasWindowBar = this.R3(panel.a);
            hasSmallBar = !hasWindowBar && this.S3(this.M3[slot].a);
            sizeOffset = panelId * 2;
            out[sizeOffset + 128] = width;
            if (this.x4()) {
                // LEFT OUT: Steam
            } else if (this.z4() || this.q4() || this.u4()) {
                out[sizeOffset + 129] = height;
                J4.a6(out, panelId, 0, new RectF(0.0f, 0.0f, width, height));
            } else if (this.A4()) {
                topBar = hasWindowBar ? 56.0f : 0.0f;
                bottom = height + topBar;
                out[sizeOffset + 129] = bottom;
                J4.a6(out, panelId, 0, new RectF(0.0f, topBar, width, bottom));
                if (hasWindowBar) {
                    centerX = width * 0.5f;
                    J4.a6(out, panelId, 1, new RectF(centerX - 120.0f, 0.0f, centerX + 120.0f, topBar));
                }
            } else {
                out[sizeOffset + 129] = hasWindowBar ? height + 160.0f : hasSmallBar ? height + 64.0f : height;
                if (hasWindowBar) {
                    contentBottom = height + barHeight;
                    J4.a6(out, panelId, 0, new RectF(0.0f, 0.0f, width, contentBottom));
                    if (this.C4()) {
                        barRect = new RectF(16.0f, 4.0f + contentBottom, width - 16.0f, height + 160.0f);
                    } else {
                        centerX2 = width / 2.0f;
                        barRect = new RectF(centerX2 - 180.0f, contentBottom + 4.0f, centerX2 + 180.0f, height + 160.0f);
                    }
                    J4.a6(out, panelId, 1, barRect);
                    if (this.M3[slot].a == D4.l) {
                        sideTop = contentBottom + 2.0f;
                        sideBottom = contentBottom + 160.0f - 72.0f;
                        J4.a6(out, panelId, 2, new RectF(0.0f, sideTop, 170.0f, sideBottom));
                        J4.a6(out, panelId, 3, new RectF(width - 170.0f, sideTop, width, sideBottom));
                    }
                } else {
                    J4.a6(out, panelId, 0, new RectF(0.0f, 0.0f, width, height));
                    if (hasSmallBar) {
                        centerX3 = width / 2.0f;
                        J4.a6(out, panelId, 1, new RectF(centerX3 - 180.0f, 4.0f + height, centerX3 + 180.0f, height + 64.0f));
                    }
                }
            }
        }
        slot += 1;
    }
    J4.a6(out, 3, 0, this.N2);
    if (this.O2.width() > 1.0f) {
        J4.a6(out, 3, 1, this.O2);
    }
    J4.a6(out, 7, 0, this.z5);
    J4.a6(out, 7, 1, this.A5);
    return out;
}
