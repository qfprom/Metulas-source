// FRAGMENT
// Draws the square profile picture: custom picture, generic person, or coloured tile with the first letter.
// Suggested name: drawSquareAvatar
public final void Q2(Canvas canvas, RectF rect) {
    Bitmap bitmap = this.p6;
    int avatar = this.a1.getInt("avatar", -1);
    if (bitmap == null && avatar < 0) {
        A3(canvas, rect.left, rect.top, rect.right, rect.bottom, 3.0f, 0xFF6B7078, 0xFF3D4148);
        canvas.save();
        canvas.clipRect(rect);
        this.w1.setColor(0xFFC9CDD2);
        canvas.drawCircle(rect.centerX(), rect.height() * 0.4f + rect.top, rect.width() * 0.19f, this.w1);
        canvas.drawCircle(rect.centerX(), rect.height() * 0.1f + rect.bottom, rect.width() * 0.38f, this.w1);
        canvas.restore();
    } else if (bitmap != null && !bitmap.isRecycled()) {
        t1(canvas, rect, bitmap, 3.0f);
    } else {
        int[] ints = J4.U9[Math.max(0, Math.min(5, Math.max(0, avatar)))];
        z3(canvas, rect.left, rect.top, rect.right, rect.bottom, 3.0f, ints[0], ints[1]);
        String profileName = this.a1.getString("profile_name", "");
        f8(canvas, profileName.isEmpty() ? "?" : profileName.substring(0, 1).toUpperCase(Locale.ROOT), rect.centerX(), rect.height() * 0.16f + rect.centerY(), 0.44f * rect.height(), -1, this.A1, Paint.Align.CENTER, 0.0f);
    }
}
