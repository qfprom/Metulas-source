// FRAGMENT
// Sets the 17 theme colours a to q for the active menu version, the light/dark mode and high contrast.
// Suggested name: applyThemeColors. Order of the tests matters: v1, v17, v57/v50, then v44.
public final void k0() {
    SharedPreferences prefs = this.a1;
    boolean highContrast = prefs.getBoolean("high_contrast", false);
    boolean light = prefs.getInt("theme", 0) == 1;
    if (this.x4()) {
        // LEFT OUT: Steam (ends with return)
    }
    if (this.u4()) {
        // LEFT OUT: Rift (ends with return)
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0 (ends with return)
    }
    // v1 (2019)
    if (this.z4()) {
        this.a = highContrast ? 0xFF141518 : 0xFF222327;
        this.b = highContrast ? 0xFF18191C : 0xFF26272B;
        this.c = 0xFF33353A;
        this.d = highContrast ? 0xFF101114 : 0xFF1D1E22;
        this.e = highContrast ? 0xFF282A2F : 0xFF2F3136;
        this.f = highContrast ? 0xFFFFFFFF : 0xFFEEEEEE;
        this.g = 0xFFD0D2D6;
        this.h = highContrast ? 0xDDFFFFFF : 0xFF999B9F;
        this.i = 0xFF0880FA;
        this.j = 0xFF419FFF;
        this.k = highContrast ? 0x44FFFFFF : 0x22FFFFFF;
        this.l = 0x26FFFFFF;
        this.m = 0xFF3A3C42;
        this.n = 0xFF141518;
        this.o = 0xFF2C2E33;
        this.p = 0xFF111214;
        this.q = 0xFF52545A;
        return;
    }
    // v17 (2020)
    if (this.A4()) {
        this.a = highContrast ? 0xFF0E0F11 : 0xFF141517;
        this.b = highContrast ? 0xFF0E0F11 : 0xFF1A1B1E;
        this.c = 0xFF28292D;
        this.d = 0xFF050608;
        this.e = highContrast ? 0xFF222327 : 0xFF26272B;
        this.f = highContrast ? 0xFFFFFFFF : 0xFFF0F0F0;
        this.g = 0xFFB0B2B7;
        this.h = highContrast ? 0xDDFFFFFF : 0xFF95979C;
        this.i = 0xFF0C64E8;
        this.j = 0xFF2B7EF6;
        this.k = highContrast ? 0x44FFFFFF : 0x1AFFFFFF;
        this.l = 0x24FFFFFF;
        this.m = 0xFF303237;
        this.n = 0xFF111214;
        this.o = 0xFF2A2B2F;
        this.p = 0xFF141517;
        this.q = 0xFF494B50;
        return;
    }
    // v57 and v50
    if (this.C4() || this.B4()) {
        if (light) {
            int windowColor = highContrast ? 0xFFE9EEF2 : 0xFFD9E0E7;
            this.a = windowColor;
            this.b = windowColor;
            this.c = 0xFFC5CFD8;
            this.d = 0xFFCCD4DC;
            this.e = highContrast ? 0xFFFFFFFF : 0xFFE9EEF2;
            int textColor = highContrast ? 0xFF000000 : 0xFF1C2B33;
            this.f = textColor;
            this.g = textColor;
            this.h = highContrast ? 0xDD000000 : 0xFF53636D;
            this.i = 0xFF0064E0;
            this.j = 0xFF0A84FF;
            this.k = highContrast ? 0x55000000 : 0x24000000;
            this.l = 0x18000000;
            this.m = 0xFFC8D1DA;
            this.n = 0xFFF1F4F7;
            this.o = 0xFFF1F4F7;
            this.p = 0xFFF1F4F7;
            this.q = 0xFFB0BCC6;
            return;
        }
        this.a = highContrast ? 0xFF111B21 : 0xFF1E2B36;
        this.b = highContrast ? 0xFF121A24 : 0xFF222A37;
        this.c = 0xFF34424E;
        this.d = highContrast ? 0xFF0D151A : 0xFF18222D;
        this.e = highContrast ? 0xFF283943 : 0xFF313F4A;
        int textColorDark = highContrast ? 0xFFFFFFFF : 0xFFF1F4F7;
        this.f = textColorDark;
        this.g = textColorDark;
        this.h = highContrast ? 0xDDFFFFFF : 0xFF9EB0BC;
        this.i = 0xFF0064E0;
        this.j = 0xFF0A84FF;
        this.k = highContrast ? 0x55FFFFFF : 0x22FFFFFF;
        this.l = 0x22FFFFFF;
        this.m = 0xFF2D3946;
        this.n = 0xFF16202B;
        this.o = 0xFF1B2632;
        this.p = 0xFF1B222D;
        this.q = 0xFF3E4E5C;
        if (this.B4()) {
            this.p = 0xFF0B151C;
        }
        return;
    }
    // Dead code in the original: A4() (v17) already returned above, these values are never used.
    if (this.A4()) {
        this.a = highContrast ? 0xFF101012 : 0xFF1D1E21;
        this.b = highContrast ? 0xFF141416 : 0xFF212225;
        this.c = 0xFF2C2D30;
        this.d = highContrast ? 0xFF0A0A0C : 0xFF121315;
        this.e = highContrast ? 0xFF242528 : 0xFF2B2C2F;
        this.f = highContrast ? 0xFFFFFFFF : 0xFFF0F0F0;
        this.g = 0xFFADAFB4;
        this.h = highContrast ? 0xDDFFFFFF : 0xFF989A9F;
        this.i = 0xFF1877F2;
        this.j = 0xFF317CF2;
        this.k = highContrast ? 0x44FFFFFF : 0x1EFFFFFF;
        this.l = 0x26FFFFFF;
        this.m = 0xFF343538;
        this.n = 0xFF151515;
        this.o = 0xFF2E2F32;
        this.p = 0xFF151618;
        this.q = 0xFF4C4D52;
        return;
    }
    // v44, dark
    if (!light) {
        int windowColorV44 = highContrast ? 0xFF141414 : 0xFF2D2D2D;
        this.a = windowColorV44;
        this.b = windowColorV44;
        this.c = highContrast ? 0xFF2A2A2A : 0xFF3B3B3B;
        this.d = highContrast ? 0xFF0F0F0F : 0xFF232323;
        this.e = highContrast ? 0xFF262626 : 0xFF3B3B3B;
        this.f = highContrast ? 0xFFFFFFFF : 0xFFF0F0F0;
        this.g = highContrast ? 0xFFE8E8EC : 0xFFA8A8AC;
        this.h = highContrast ? 0xDDFFFFFF : 0x99FFFFFF;
        this.i = 0xFF024ABE;
        this.j = highContrast ? 0xFF5A9CFF : 0xFF317CF2;
        this.k = highContrast ? 0x66FFFFFF : 0x26FFFFFF;
        this.l = 0x33FFFFFF;
        this.m = 0x19FFFFFF;
        this.n = 0xFF151515;
        this.o = 0xFF515151;
        this.p = 0xF0121212;
        this.q = 0xFF515151;
        return;
    }
    // v44, light
    int windowColorV44Light = highContrast ? 0xFFEAEAEA : 0xFFC5C5C5;
    this.a = windowColorV44Light;
    this.b = windowColorV44Light;
    this.c = 0xFFACACAC;
    this.d = highContrast ? 0xFFDADADA : 0xFFBBBBBB;
    this.e = highContrast ? 0xFFFFFFFF : 0xFFD9D9D9;
    this.f = highContrast ? 0xFF000000 : 0xFF232323;
    this.g = highContrast ? 0xFF111111 : 0xFF5A5A5F;
    this.h = highContrast ? 0xDD000000 : 0x99000000;
    this.i = 0xFF1364E7;
    this.j = 0xFF1364E7;
    this.k = highContrast ? 0x66000000 : 0x26000000;
    this.l = 0x33000000;
    this.m = 0x0C000000;
    this.n = 0xFFF2F2F2;
    this.o = 0xFFF2F2F2;
    this.p = 0xEEE6E6E6;
    this.q = 0xFFAFAFAF;
}
