// FRAGMENT
// Draws the Accounts page: sign-in card, account cards and the App Sharing switch. Returns the y below it.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawAccountsPage
public final float g1(Canvas canvas, float left, float right, float y) {
    p3();
    L7();
    if (!this.y8 && !this.x8) {
        M4();
    }
    float y2 = v8(canvas, "Add up to 3 additional people on this device. Admins can manage settings and permissions for other accounts.", left, y + 18.0f, right - left - 130.0f, 19.0f, this.h, 28.0f);
    RectF rect = new RectF(left, y2 - 4.0f, left + 130.0f, 32.0f + y2);
    float y3 = y2 + 20.0f;
    int color = a4("acct:learn") ? 0xFF6BA6FF : this.f;
    boolean flag = false;
    Paint.Align align = Paint.Align.LEFT;
    f8(canvas, "Learn More", left, y3, 19.0f, color, this.A1, align, 130.0f);
    i6(this.N3, "acct:learn", rect, new k4(this, 4));
    float y4 = y2 + 50.0f;
    boolean isGuest = p4();
    if (!isGuest) {
        T4 objT4 = this.d1;
        if (objT4 != null && objT4.E()) {
            flag = true;
        }
    }
    RectF rect2 = new RectF(left, y4, right, 96.0f + y4);
    z6(canvas, rect2.left, rect2.top, rect2.right, rect2.bottom, 12.0f, this.e);
    String text = isGuest ? "Guest Mode (Not Signed In)" : "Signed in as @".concat(W5());
    String text2 = isGuest ? "Log in to recover your @username, friends & chats, or create a new account" : flag ? "AES-256-GCM encrypted backup is active" : "Set a password to back up your friends, chats & data";
    f8(canvas, text, rect2.left + 22.0f, 38.0f + rect2.top, 21.0f, this.f, this.A1, align, rect2.width() - 390.0f);
    f8(canvas, text2, rect2.left + 22.0f, rect2.top + 68.0f, 16.0f, this.h, this.z1, align, rect2.width() - 390.0f);
    float x = rect2.right;
    RectF rect3;
    k4 action;
    String hitId;
    String label;
    if (isGuest) {
        R7(canvas, "acct:signUp", new RectF(x - 332.0f, rect2.top + 22.0f, x - 186.0f, rect2.bottom - 22.0f), "Sign Up", false, new k4(this, 5));
        float x2 = rect2.right;
        rect3 = new RectF(x2 - 172.0f, rect2.top + 22.0f, x2 - 20.0f, rect2.bottom - 22.0f);
        action = new k4(this, 6);
        hitId = "acct:logIn";
        label = "Log In";
    } else {
        R7(canvas, "acct:logIn", new RectF(x - 360.0f, rect2.top + 22.0f, x - 230.0f, rect2.bottom - 22.0f), "Log In", false, new k4(this, 6));
        float x3 = rect2.right;
        rect3 = new RectF(x3 - 216.0f, rect2.top + 22.0f, x3 - 20.0f, rect2.bottom - 22.0f);
        label = flag ? "Change Pass" : "Set Password";
        action = new k4(this, 7);
        hitId = "acct:setPass";
    }
    R7(canvas, hitId, rect3, label, true, action);
    float y5 = y4 + 116.0f;
    float x4 = left;
    for (int i = 0; i < this.Y7.size(); i++) {
        A4 objA4 = (A4) this.Y7.get(i);
        boolean flag2 = objA4.a.equals(this.a8);
        RectF rect4 = new RectF(x4, y5, 198.0f + x4, 242.0f + y5);
        String hitId2 = a.f("acct:card:", i);
        w0(canvas, this.N3, hitId2, rect4, 12.0f, this.e, this.l, new B0(this, flag2, objA4, i));
        if (flag2) {
            C5(canvas, rect4, 12.0f, 0xCC317CF2, 2.5f);
        }
        f1(canvas, objA4, rect4.centerX(), rect4.top + 86.0f, 48.0f);
        String text3 = objA4.g ? "Admin" : "Secondary";
        Paint.Align align2 = Paint.Align.CENTER;
        f8(canvas, text3, rect4.centerX(), rect4.top + 162.0f, 17.0f, this.h, this.z1, align2, 178.0f);
        f8(canvas, objA4.b, rect4.centerX(), 204.0f + rect4.top, 21.0f, this.f, this.A1, align2, 174.0f);
        x4 += 216.0f;
    }
    float y6 = y5 + 288.0f;
    boolean appSharing = this.a1.getBoolean("app_sharing", false);
    float f1 = y6(canvas, y6, left, right, "App Sharing", "Share all of your apps from the Oculus Store with other people on this device", 140.0f);
    Y7(canvas, "acct:appShare", right, y6, appSharing, new h4(13, this, appSharing));
    return f1 + 24.0f;
}
