// FRAGMENT
// Software Update section of the settings (GitHub releases of Metulas). v57 (C4) has the flat layout, v44, v50 and v17 the card layout.
// Returns the next row y. Fields: C6 checking, D6 downloading, L6 progress, F6 version, G6 download link, H6 notes, I6 date, J6 status, K6 size.
// Suggested name: drawSoftwareUpdate
public final float J2(Canvas canvas, float leftX, float rightX, float topY) {
    if (!E6 && !C6) {
        B0();
    }
    boolean isV57 = C4();
    boolean updateAvailable = j8();
    if (!isV57) {
        RectF headerCard = new RectF(leftX, topY, rightX, 128.0f + topY);
        z6(canvas, headerCard.left, headerCard.top, headerCard.right, headerCard.bottom, 8.0f, e);
        M1(canvas, "oculus_filled_48", headerCard.left + 44.0f, headerCard.centerY(), 46.0f, i);
        f8(canvas, a.i("Metulas v14 (", A4() ? "v17" : "v44", " Shell)"), headerCard.left + 84.0f, headerCard.top + 48.0f, 25.0f, f, A1, Paint.Align.LEFT, headerCard.width() - 320.0f);
        f8(canvas, a.i("Package: ", X0.getPackageName(), "  \u00b7  GitHub: stormwiwormPI/Metulas"), headerCard.left + 84.0f, 80.0f + headerCard.top, 17.0f, h, z1, Paint.Align.LEFT, headerCard.width() - 320.0f);
        String statusText2;
        if (C6) {
            statusText2 = "Checking GitHub for the latest Metulas release\u2026";
        } else {
            statusText2 = D6 ? String.format(Locale.US, "Downloading Metulas %s\u2026 %.0f%%", new Object[]{F6, Float.valueOf(L6 * 100.0f)}) : J6.isEmpty() ? "Ready to check for updates" : J6;
        }
        f8(canvas, statusText2, headerCard.left + 84.0f, 108.0f + headerCard.top, 17.0f, D6 ? j : h, z1, Paint.Align.LEFT, headerCard.width() - 320.0f);
        RectF checkAgainRect = new RectF(headerCard.right - 224.0f, headerCard.centerY() - 26.0f, headerCard.right - 20.0f, headerCard.centerY() + 26.0f);
        w0(canvas, N3, "upd:check", checkAgainRect, 8.0f, C6 ? 0x443B3B3B : l, i, !C6 && !D6 ? new a4(this, 21) : null);
        f8(canvas, C6 ? "Checking\u2026" : "Check Again", checkAgainRect.centerX(), checkAgainRect.centerY() + 7.0f, 19.0f, f, A1, Paint.Align.CENTER, checkAgainRect.width() - 16.0f);
        float cardTop = topY + 148.0f;
        if (G6.isEmpty()) {
            return cardTop;
        }
        float cardHeight = D6 ? 228.0f : 196.0f;
        RectF updateCard = new RectF(leftX, cardTop, rightX, cardTop + cardHeight);
        z6(canvas, updateCard.left, updateCard.top, updateCard.right, updateCard.bottom, 8.0f, e);
        C5(canvas, updateCard, 8.0f, updateAvailable ? 0xAA317CF2 : 0x24FFFFFF, updateAvailable ? 2.0f : 1.0f);
        f8(canvas, a.m(updateAvailable ? "Update Available: Metulas " : "Latest Release on GitHub: Metulas ", F6), updateCard.left + 24.0f, 42.0f + updateCard.top, 23.0f, f, A1, Paint.Align.LEFT, updateCard.width() - 290.0f);
        f8(canvas, a.i("Metulas.apk  \u00b7  ", K6 <= 0L ? "APK" : String.format(Locale.US, "%.1f MB", new Object[]{Float.valueOf((float) K6 / 1048576.0f)}), I6.isEmpty() ? "" : a.m("  \u00b7  Updated ", I6)), updateCard.left + 24.0f, 72.0f + updateCard.top, 17.0f, h, z1, Paint.Align.LEFT, updateCard.width() - 290.0f);
        v8(canvas, H6.isEmpty() ? "Download and install the latest signed Metulas APK directly from GitHub Releases." : H6, updateCard.left + 24.0f, 106.0f + updateCard.top, updateCard.width() - 48.0f, 17.0f, h, 24.0f);
        float cardRight = updateCard.right;
        float cardY = updateCard.top;
        RectF updateNowRect = new RectF(cardRight - 252.0f, cardY + 24.0f, cardRight - 22.0f, cardY + 78.0f);
        w0(canvas, N3, "upd:install", updateNowRect, 8.0f, D6 ? 0x551364E7 : i, j, D6 ? null : new a4(this, 20));
        f8(canvas, D6 ? String.format(Locale.US, "Downloading %.0f%%", new Object[]{Float.valueOf(L6 * 100.0f)}) : updateAvailable ? "Update Now" : "Download & Update", updateNowRect.centerX(), updateNowRect.centerY() + 7.0f, 19.0f, 0xFFF0F0F0, A1, Paint.Align.CENTER, updateNowRect.width() - 16.0f);
        if (D6) {
            float barTop = updateCard.bottom - 34.0f;
            float barBottom = barTop + 12.0f;
            z6(canvas, updateCard.left + 24.0f, barTop, updateCard.right - 24.0f, barBottom, 6.0f, 0x33FFFFFF);
            float barLeft = updateCard.left + 24.0f;
            z6(canvas, barLeft, barTop, barLeft + Math.max(12.0f, Math.max(0.0f, Math.min(1.0f, L6)) * (updateCard.width() - 48.0f)), barBottom, 6.0f, j);
        }
        return cardHeight + 24.0f + cardTop;
    }
    String statusText;
    if (C6) {
        statusText = "Checking for updates\u2026";
    } else {
        statusText = D6 ? String.format(Locale.US, "Downloading Metulas %s\u2026 %.0f%%", new Object[]{F6, Float.valueOf(L6 * 100.0f)}) : updateAvailable ? a.i("System Version ", F6, " Update") : "System Version 57.0.0.205.363.514289012  \u00b7  Metulas v14";
    }
    float wrapWidth = rightX - leftX;
    float textWidth = wrapWidth - 340.0f;
    f8(canvas, "Software Update", leftX, topY + 34.0f, 24.0f, f, A1, Paint.Align.LEFT, textWidth);
    f8(canvas, statusText, leftX, topY + 64.0f, 18.0f, !D6 && !updateAvailable ? h : j, z1, Paint.Align.LEFT, textWidth);
    int fillColor;
    int hoverColor;
    a4 primaryAction;
    String primaryText;
    int textColor;
    if (D6) {
        primaryText = String.format(Locale.US, "Downloading %.0f%%", new Object[]{Float.valueOf(L6 * 100.0f)});
        fillColor = 0x550064E0;
        textColor = 0xFFF0F0F0;
        primaryAction = null;
        hoverColor = 0x550064E0;
    } else if (C6) {
        fillColor = e;
        textColor = h;
        primaryText = "Checking\u2026";
        primaryAction = null;
        hoverColor = fillColor;
    } else if (updateAvailable) {
        fillColor = i;
        hoverColor = j;
        primaryAction = new a4(this, 20);
        primaryText = "Update Now";
        textColor = 0xFFF0F0F0;
    } else {
        primaryText = G6.isEmpty() ? "Check for Updates" : "No Updates Available";
        fillColor = e;
        hoverColor = l;
        textColor = f;
        primaryAction = new a4(this, 21);
    }
    float primaryTop = topY + 14.0f;
    RectF v57PrimaryRect = new RectF(rightX - Math.max(228.0f, X4(primaryText, 19.0f, A1) + 52.0f), primaryTop, rightX, 54.0f + primaryTop);
    w0(canvas, N3, "upd:v57_primary", v57PrimaryRect, 27.0f, fillColor, hoverColor, primaryAction);
    f8(canvas, primaryText, v57PrimaryRect.centerX(), v57PrimaryRect.centerY() + 7.0f, 19.0f, textColor, A1, Paint.Align.CENTER, v57PrimaryRect.width() - 16.0f);
    float contentY = topY + 86.0f;
    if (D6) {
        float progressTop = contentY + 4.0f;
        float progressBottom = contentY + 14.0f;
        z6(canvas, leftX, progressTop, rightX, progressBottom, 5.0f, m);
        z6(canvas, leftX, progressTop, Math.max(12.0f, Math.max(0.0f, Math.min(1.0f, L6)) * wrapWidth) + leftX, progressBottom, 5.0f, i);
        contentY += 28.0f;
    }
    float rowY = 18.0f + v8(canvas, !updateAvailable || H6.isEmpty() ? "Please keep your headset on and at least 50% charged. Your headset will automatically restart after the update is complete." : H6, leftX, contentY + 18.0f, wrapWidth, 17.0f, h, 24.0f);
    if (!C6 && !D6 && !updateAvailable && !G6.isEmpty()) {
        float smallButtonBottom = rowY + 46.0f;
        RectF checkRect = new RectF(leftX, rowY, 220.0f + leftX, smallButtonBottom);
        w0(canvas, N3, "upd:check", checkRect, 23.0f, e, l, new a4(this, 21));
        f8(canvas, "Check for Updates", checkRect.centerX(), checkRect.centerY() + 6.5f, 17.5f, f, A1, Paint.Align.CENTER, checkRect.width() - 16.0f);
        float checkRight = checkRect.right;
        RectF installRect = new RectF(checkRight + 14.0f, rowY, checkRight + 250.0f, smallButtonBottom);
        w0(canvas, N3, "upd:install", installRect, 23.0f, e, l, new a4(this, 20));
        f8(canvas, a.m("Reinstall ", F6), installRect.centerX(), installRect.centerY() + 6.5f, 17.5f, f, A1, Paint.Align.CENTER, installRect.width() - 16.0f);
        rowY += 66.0f;
    }
    w1.setColor(k);
    canvas.drawRect(leftX, rowY, rightX, rowY + 1.0f, w1);
    rowY += 14.0f;
    boolean autoSwUpd = a1.getBoolean("auto_sw_upd", true);
    float rowY2 = y6(canvas, rowY, leftX, rightX, "Automatically power headset to update", "When your headset is powered off and charging, it will briefly power on to apply available updates and power off when complete.", 140.0f);
    Y7(canvas, "upd:auto1", rightX, rowY, autoSwUpd, new T2(23, this, autoSwUpd));
    boolean autoSecUpd = a1.getBoolean("auto_sec_upd", true);
    float versionY = y6(canvas, rowY2, leftX, rightX, "Software updates", "Automatically check GitHub (stormwiwormPI/Metulas) for the latest updates", 140.0f);
    Y7(canvas, "upd:auto2", rightX, rowY2, autoSecUpd, new T2(24, this, autoSecUpd));
    w1.setColor(k);
    canvas.drawRect(leftX, versionY + 6.0f, rightX, versionY + 7.0f, w1);
    return y6(canvas, y6(canvas, y6(canvas, versionY + 22.0f, leftX, rightX, "Version", "57.0.0.205.363.514289012 (Metulas v14)", 0.0f), leftX, rightX, "OS Version", Build.DISPLAY, 0.0f), leftX, rightX, "Runtime Version", "57.0.0.214.363.514291104", 0.0f);
}
