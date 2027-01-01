// FRAGMENT
// Makes a 184 x 184 gradient avatar with the first letter of a name.
// Suggested name: makeLetterAvatar. Class, not J4 field: o.J4.
public final Bitmap L4(int paletteIndex, String name) {
    Bitmap bitmap = Bitmap.createBitmap(184, 184, Bitmap.Config.ARGB_8888);
    int[] colors = J4.U9[paletteIndex % 6];
    Paint paint = new Paint(1);
    paint.setShader(new LinearGradient(0.0f, 0.0f, 184.0f, 184.0f, colors[0], colors[1], Shader.TileMode.CLAMP));
    Canvas target = new Canvas(bitmap);
    target.drawRect(0.0f, 0.0f, 184.0f, 184.0f, paint);
    paint.setShader(null);
    paint.setColor(-1);
    paint.setTypeface(this.A1);
    paint.setTextSize(100.0f);
    paint.setTextAlign(Paint.Align.CENTER);
    target.drawText(name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT), 92.0f, 127.0f, paint);
    return bitmap;
}
