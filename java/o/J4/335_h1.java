// FRAGMENT
// Draws the two account dialogs over the current panel: "Log In to Your Account" (this.M7) or
// "Set/Change Account Password" (this.T7). Nothing is drawn when both are false.
// Suggested name: drawAccountDialogs
// Note: o.a, o.s, o.i and so on are classes of package "o"; fields of J4 have the same names.
public final void h1(Canvas canvas, float w, float h) {
    List[] hitLists = this.i1;
    String label;
    boolean primary;
    RectF rect;
    String hitId;
    U2 onClick;
    if (!this.M7) {
        if (!this.T7) {
            return;
        }
        hitLists[this.N3].clear();
        this.z6(canvas, 0.0f, 0.0f, w, h, 24.0f, 0xC4000000);
        float passLeft = (w - 580.0f) / 2.0f;
        float passTop = (h - 340.0f) / 2.0f;
        float passRight = 580.0f + passLeft;
        float passBottom = passTop + 340.0f;
        this.z6(canvas, passLeft, passTop, passRight, passBottom, 20.0f, this.a);
        this.C5(canvas, new RectF(passLeft, passTop, passRight, passBottom), 20.0f, 0x2AFFFFFF, 1.5f);
        T4 social = this.d1;
        String passTitle = social != null && social.E() ? "Change Account Password" : "Set Account Password";
        float passX = passLeft + 32.0f;
        Paint.Align align3 = Paint.Align.LEFT;
        this.f8(canvas, passTitle, passX, passTop + 54.0f, 25.0f, this.f, this.A1, align3, 516.0f);
        this.f8(canvas, "Encrypts your friends, chats, avatar, and settings with AES-256-GCM so you can log in anytime.", passX, passTop + 86.0f, 16.0f, this.h, this.z1, align3, 516.0f);
        float passInnerRight = passRight - 32.0f;
        RectF passFieldRect = new RectF(passX, passTop + 124.0f, passInnerRight, 180.0f + passTop);
        this.w0(canvas, this.N3, "auth:passField", passFieldRect, 12.0f, this.e, this.l, new U2(this, 21));
        String passFieldText;
        if (this.U7.isEmpty()) {
            passFieldText = "Tap to enter password (min 4 chars)\u2026";
        } else {
            passFieldText = "\u2022".repeat(this.U7.length()); // inlined Kotlin CharSequence.repeat(n)
        }
        float passTextX = passFieldRect.left + 18.0f;
        float passTextY = passFieldRect.centerY() + 7.0f;
        int passTextColor = this.U7.isEmpty() ? this.h : this.f;
        Paint.Align align4 = Paint.Align.LEFT;
        this.f8(canvas, passFieldText, passTextX, passTextY, 20.0f, passTextColor, this.z1, align4, passFieldRect.width() - 36.0f);
        if (!this.V7.isEmpty()) {
            this.f8(canvas, this.V7, passX, passTop + 216.0f, 17.0f, this.W7 ? 0xFFFF5B5B : this.i, this.z1, align4, 516.0f);
        }
        float passButtonTop = passBottom - 74.0f;
        float passButtonBottom = passButtonTop + 52.0f;
        this.R7(canvas, "auth:passCancel", new RectF(passRight - 360.0f, passButtonTop, passRight - 216.0f, passButtonBottom), "Cancel", false, new U2(this, 22));
        RectF passSaveRect = new RectF(passRight - 202.0f, passButtonTop, passInnerRight, passButtonBottom);
        boolean saving = this.X7;
        label = saving ? "Saving\u2026" : "Save Password";
        primary = !saving && this.U7.length() >= 4;
        rect = passSaveRect;
        hitId = "auth:passSave";
        onClick = new U2(this, 23);
    } else {
        hitLists[this.N3].clear();
        this.z6(canvas, 0.0f, 0.0f, w, h, 24.0f, 0xC4000000);
        float left = (w - 600.0f) / 2.0f;
        float top = (h - 430.0f) / 2.0f;
        float right = 600.0f + left;
        float bottom = top + 430.0f;
        this.z6(canvas, left, top, right, bottom, 20.0f, this.a);
        this.C5(canvas, new RectF(left, top, right, bottom), 20.0f, 0x2AFFFFFF, 1.5f);
        float loginX = left + 32.0f;
        Paint.Align align = Paint.Align.LEFT;
        this.f8(canvas, "Log In to Your Account", loginX, top + 54.0f, 26.0f, this.f, this.A1, align, 536.0f);
        this.f8(canvas, "Restore your @username, friends, chats, avatar, and settings.", loginX, top + 84.0f, 17.0f, this.h, this.z1, align, 536.0f);
        this.f8(canvas, "Username", loginX, top + 124.0f, 17.0f, this.h, this.A1, align, 200.0f);
        float loginInnerRight = right - 32.0f;
        RectF loginUserRect = new RectF(loginX, top + 134.0f, loginInnerRight, top + 188.0f);
        this.w0(canvas, this.N3, "auth:loginUser", loginUserRect, 12.0f, this.e, this.l, new U2(this, 17));
        String userFieldText;
        if (!this.D3 || !this.s2.equals("login_user")) {
            userFieldText = this.O7.isEmpty() ? "Tap to enter @username\u2026" : o.a.m("@", this.O7);
        } else {
            StringBuilder typed = this.L3;
            userFieldText = typed.length() == 0 ? "|" : o.a.i("@", String.valueOf(typed), "|");
        }
        this.f8(canvas, userFieldText, loginUserRect.left + 18.0f, loginUserRect.centerY() + 7.0f, 20.0f, !this.O7.isEmpty() || (this.D3 && this.s2.equals("login_user")) ? this.f : this.h, this.z1, align, loginUserRect.width() - 36.0f);
        this.f8(canvas, "Password", loginX, top + 220.0f, 17.0f, this.h, this.A1, align, 200.0f);
        RectF loginPassRect = new RectF(loginX, top + 230.0f, loginInnerRight, top + 284.0f);
        this.w0(canvas, this.N3, "auth:loginPass", loginPassRect, 12.0f, this.e, this.l, new U2(this, 18));
        String passwordText;
        if (this.P7.isEmpty()) {
            passwordText = "Tap to enter password\u2026";
        } else {
            passwordText = "\u2022".repeat(this.P7.length()); // inlined Kotlin CharSequence.repeat(n)
        }
        float passwordX = loginPassRect.left + 18.0f;
        float passwordY = loginPassRect.centerY() + 7.0f;
        int passwordColor = this.P7.isEmpty() ? this.h : this.f;
        Paint.Align align2 = Paint.Align.LEFT;
        this.f8(canvas, passwordText, passwordX, passwordY, 20.0f, passwordColor, this.z1, align2, loginPassRect.width() - 36.0f);
        if (!this.Q7.isEmpty()) {
            this.f8(canvas, this.Q7, loginX, top + 318.0f, 17.0f, this.R7 ? 0xFFFF5B5B : this.i, this.z1, align2, 536.0f);
        }
        float loginButtonTop = bottom - 74.0f;
        float loginButtonBottom = loginButtonTop + 52.0f;
        this.R7(canvas, "auth:loginCancel", new RectF(right - 380.0f, loginButtonTop, right - 236.0f, loginButtonBottom), "Cancel", false, new U2(this, 19));
        primary = !this.S7 && !this.O7.trim().isEmpty() && !this.P7.isEmpty();
        RectF loginSubmitRect = new RectF(right - 222.0f, loginButtonTop, loginInnerRight, loginButtonBottom);
        label = this.S7 ? "Logging In\u2026" : "Log In & Restore";
        rect = loginSubmitRect;
        hitId = "auth:loginSubmit";
        onClick = new U2(this, 20);
    }
    this.R7(canvas, hitId, rect, label, primary, onClick);
}

