// FRAGMENT
// Draws a drawable icon by its resource name, tinted, centred on (x, y) in a square of the given size.
// Suggested name: drawIcon
public final void M1(Canvas canvas, String iconName, float centerX, float centerY, float size, int color) {
    Drawable drawable = b4(iconName);
    if (drawable != null) {
        drawable.setTint(color);
        float half = size / 2.0f;
        drawable.setBounds((int) (centerX - half), (int) (centerY - half), (int) (centerX + half), (int) (centerY + half));
        drawable.draw(canvas);
    }
}
