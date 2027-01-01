// FRAGMENT
// Window background: v57 and v50 get a rounded gradient in the light or dark theme, all others the flat colour a.
// The A4() (v17) part that sets the palette a..q cannot be reached here, because r has only one value.
// Suggested name: drawWindowBackground
public final void F5(Canvas canvas, float leftX, float topY, float rightX, float bottomY, float radius) {
    if (C4() || B4()) {
        SharedPreferences prefs = a1;
        boolean lightTheme = prefs.getInt("theme", 0) == 1;
        boolean highContrast = prefs.getBoolean("high_contrast", false);
        Paint paint = w1;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-1);
        if (A4()) {
            a = highContrast ? 0xFF101012 : 0xFF1D1E21;
            b = highContrast ? 0xFF141416 : 0xFF212225;
            c = 0xFF2C2D30;
            d = highContrast ? 0xFF0A0A0C : 0xFF121315;
            e = highContrast ? 0xFF242528 : 0xFF2B2C2F;
            f = highContrast ? -1 : 0xFFF0F0F0;
            g = 0xFFADAFB4;
            h = highContrast ? 0xDDFFFFFF : 0xFF989A9F;
            i = 0xFF1877F2;
            j = 0xFF317CF2;
            k = highContrast ? 0x44FFFFFF : 0x1EFFFFFF;
            l = 0x26FFFFFF;
            m = 0xFF343538;
            n = 0xFF151515;
            o = 0xFF2E2F32;
            p = 0xFF151618;
            q = 0xFF4C4D52;
        } else {
            LinearGradient linearGradient;
            if (lightTheme) {
                linearGradient = new LinearGradient(leftX, topY, rightX, bottomY, highContrast ? 0xFFECEFF3 : 0xFFDEE5EC, highContrast ? 0xFFE2E7EC : 0xFFD2DBE3, Shader.TileMode.CLAMP);
            } else {
                linearGradient = new LinearGradient(leftX, topY, rightX, bottomY, new int[]{highContrast ? 0xFF101722 : 0xFF202C3D, highContrast ? 0xFF111B21 : 0xFF1C2B36, highContrast ? 0xFF0E1B20 : 0xFF172E35}, new float[]{0.0f, 0.52f, 1.0f}, Shader.TileMode.CLAMP);
            }
            paint.setShader(linearGradient);
            canvas.drawRoundRect(leftX, topY, rightX, bottomY, radius, radius, paint);
            paint.setShader(null);
        }
    } else {
        z6(canvas, leftX, topY, rightX, bottomY, radius, a);
    }
}
