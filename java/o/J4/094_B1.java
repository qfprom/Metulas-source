// FRAGMENT
// Draws the Edit Profile page: back, done, picture buttons, display name, user name and bio rows.
// Suggested name: drawEditProfile
public final void B1(Canvas canvas, float width) {
    float right = width - 56.0f;
    RectF backRect = new RectF(56.0f, 32.0f, 110.0f, 86.0f);
    this.w0(canvas, this.N3, "eprof:back", backRect, 27.0f, this.e, this.l, new O3(this, 6));
    this.M1(canvas, "arrow_left_filled_24", backRect.centerX(), backRect.centerY(), 24.0f, this.f);
    Paint.Align left = Paint.Align.LEFT;
    this.f8(canvas, "Edit Profile", 128.0f, 68.0f, 28.0f, this.f, this.A1, left, 300.0f);
    this.R7(canvas, "eprof:done", new RectF(right - 140.0f, 32.0f, right, 86.0f), "Done", true, new O3(this, 8));
    this.r0(canvas, 132.0f, 194.0f, 68.0f);
    this.f8(canvas, "Profile Picture", 234.0f, 148.0f, 22.0f, this.f, this.A1, left, 300.0f);
    this.R7(canvas, "eprof:pick", new RectF(234.0f, 170.0f, 418.0f, 226.0f), "Pick Photo", false, new O3(this, 9));
    RectF defaultRect;
    O3 defaultAction;
    if (this.J7()) {
        this.R7(canvas, "eprof:avPfp", new RectF(432.0f, 170.0f, 648.0f, 226.0f), "Use Avatar Photo", false, new z0(this, 16));
        defaultRect = new RectF(662.0f, 170.0f, 850.0f, 226.0f);
        defaultAction = new O3(this, 10);
    } else {
        defaultRect = new RectF(432.0f, 170.0f, 626.0f, 226.0f);
        defaultAction = new O3(this, 10);
    }
    this.R7(canvas, "eprof:defPfp", defaultRect, "Default Photo", false, defaultAction);
    float userNameY = this.y6(canvas, 292.0f, 56.0f, right, "Display Name", this.b1(), 220.0f);
    this.M5(canvas, "eprof:dname", right, 292.0f, "Edit", new O3(this, 11));
    float bioY = this.y6(canvas, userNameY, 56.0f, right, "Username", "@".concat(this.W5()), 220.0f);
    this.M5(canvas, "eprof:uname", right, userNameY, "Change", new f3(this, 26));
    String bio = this.U5();
    if (bio.isEmpty()) {
        bio = "Add a short bio to your profile";
    }
    this.y6(canvas, bioY, 56.0f, right, "Bio", bio, 220.0f);
    this.M5(canvas, "eprof:bio", right, bioY, "Edit", new O3(this, 12));
}
