// FRAGMENT
// Draws the round picture of a person: own picture, stored file, built-in avatar e on a gradient, default picture or plain circle.
// Suggested name: drawPersonPicture
public final void f1(Canvas canvas, A4 person, float centerX, float centerY, float radius) {
    if (person.a.equals(this.a8)) {
        this.r0(canvas, centerX, centerY, radius);
        return;
    }
    Bitmap picture;
    B7: {
        String fileName = person.h;
        if (fileName != null && !fileName.isEmpty()) {
            File file = new File(this.X0.getFilesDir(), person.h);
            if (file.exists()) {
                picture = J4.V0(file, 160);
                break B7;
            }
        }
        picture = null;
    }
    Paint imagePaint = this.x1;
    if (picture == null) {
        Bitmap[] builtIn = this.w8;
        if (builtIn[person.e] != null) {
            Path clip = a.d(canvas);
            clip.addCircle(centerX, centerY, radius, Path.Direction.CW);
            canvas.clipPath(clip);
            Paint gradient = new Paint(1);
            float left = centerX - radius;
            float top = centerY - radius;
            float right = centerX + radius;
            float bottom = centerY + radius;
            gradient.setShader(new LinearGradient(left, top, right, bottom, 0xFF23385C, 0xFF141822, Shader.TileMode.CLAMP));
            canvas.drawRect(left, top, right, bottom, gradient);
            canvas.drawBitmap(builtIn[person.e], null, new RectF(left, centerY - 0.92f * radius, right, 1.32f * radius + centerY), imagePaint);
            canvas.restore();
            return;
        }
    }
    if (picture != null) {
        Path clip2 = a.d(canvas);
        clip2.addCircle(centerX, centerY, radius, Path.Direction.CW);
        canvas.clipPath(clip2);
        canvas.drawBitmap(picture, null, new RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius), imagePaint);
        canvas.restore();
        return;
    }
    Bitmap defaultPicture = this.M3();
    if (defaultPicture == null) {
        Paint fill = this.w1;
        fill.setColor(this.i);
        canvas.drawCircle(centerX, centerY, radius, fill);
        return;
    }
    Path clip3 = a.d(canvas);
    clip3.addCircle(centerX, centerY, radius, Path.Direction.CW);
    canvas.clipPath(clip3);
    canvas.drawBitmap(defaultPicture, null, new RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius), imagePaint);
    canvas.restore();
}
