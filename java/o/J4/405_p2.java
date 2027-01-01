// FRAGMENT
// Draws the round avatar of a person (picture, colour with first letter, or the default picture) and the green online dot.
// Suggested name: drawContactAvatar. J4.U9: gradient colour pairs, G7: pictures from disk, T4.j: pictures in memory.
public final void p2(Canvas canvas, E4 contact, float x, float y, float radius) {
    T4 social = this.d1;
    Bitmap picture;
    if (social == null) {
        picture = null;
    } else {
        String contactId = contact.a;
        picture = contactId == null ? null : (Bitmap) social.j.get(contactId);
    }
    if (picture == null && contact.a != null) {
        HashMap avatars = this.G7;
        synchronized (avatars) {
            picture = (Bitmap) this.G7.get(contact.a);
        }
    }
    Bitmap shown = picture;
    if (picture == null) {
        int colorIndex = contact.h;
        if (colorIndex >= 0) {
            int[] colors = J4.U9[colorIndex % 6];
            this.w1.setColor(-1);
            this.w1.setShader(new LinearGradient(x - radius, y - radius, x + radius, y + radius, colors[0], colors[1], Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, radius, this.w1);
            this.w1.setShader(null);
            String name = contact.b;
            this.f8(canvas, name == null || name.isEmpty() ? "?" : contact.b.substring(0, 1).toUpperCase(Locale.ROOT), x, 0.36f * radius + y, 0.95f * radius, -1, this.A1, Paint.Align.CENTER, 0.0f);
        } else {
            shown = this.M3();
            if (shown == null) {
                this.w1.setColor(0xff4a4d52);
                canvas.drawCircle(x, y, radius, this.w1);
            }
        }
    }
    if (shown != null) {
        Path clip = a.d(canvas);
        clip.addCircle(x, y, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.drawBitmap(shown, null, new RectF(x - radius, y - radius, x + radius, y + radius), this.x1);
        canvas.restore();
    }
    if (contact.e) {
        this.w1.setColor(this.e);
        float offset = 0.72f * radius;
        float dotX = x + offset;
        float dotY = offset + y;
        canvas.drawCircle(dotX, dotY, 0.25f * radius, this.w1);
        this.w1.setColor(0xff4cd964);
        canvas.drawCircle(dotX, dotY, 0.18f * radius, this.w1);
    }
}
