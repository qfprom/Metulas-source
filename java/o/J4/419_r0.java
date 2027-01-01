// FRAGMENT
// Draws the own profile picture as a circle: photo, default photo, or gradient with first letter. Suggested name: drawOwnAvatar
public final void r0(Canvas canvas, float cx, float cy, float radius) {
    Bitmap ownPhoto = this.p6;
    int avatarId = this.a1.getInt("avatar", -1);
    Bitmap photo = ownPhoto != null || avatarId >= 0 ? ownPhoto : this.M3();
    if (photo != null) {
        Path clip = a.d(canvas);
        clip.addCircle(cx, cy, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.drawBitmap(photo, null, new RectF(cx - radius, cy - radius, cx + radius, radius + cy), this.x1);
        canvas.restore();
    } else {
        int[] gradient = J4.U9[Math.max(0, Math.min(5, avatarId))];
        this.w1.setColor(0xFFFFFFFF);
        this.w1.setShader(new LinearGradient(cx - radius, cy - radius, cx + radius, cy + radius, gradient[0], gradient[1], Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, this.w1);
        this.w1.setShader(null);
        String profileName = this.a1.getString("profile_name", "");
        if (profileName.isEmpty()) {
            this.M1(canvas, "profile_filled_48", cx, cy, 1.25f * radius, 0xFFFFFFFF);
        } else {
            this.f8(canvas, profileName.substring(0, 1).toUpperCase(Locale.ROOT), cx, 0.36f * radius + cy, radius * 1.05f, 0xFFFFFFFF, this.A1, Paint.Align.CENTER, 0.0f);
        }
    }
}
