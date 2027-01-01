// FRAGMENT
// Draws the small v50 menu preview (window with a 4 x 2 app grid and the dock below), used when there is no picture for it.
// Suggested name: drawV50Preview
public final void e3(Canvas canvas, RectF rect, float radius) {
    Paint paint = w1;
    float leftX = rect.left;
    paint.setShader(new LinearGradient(leftX, rect.top, leftX, rect.bottom, 0xFF4B3A63, 0xFF1A1626, Shader.TileMode.CLAMP));
    paint.setStyle(Paint.Style.FILL);
    paint.setAlpha(255);
    canvas.drawRoundRect(rect, radius, radius, paint);
    paint.setShader(null);
    canvas.save();
    canvas.translate(rect.centerX(), rect.centerY());
    float scale = Math.min(rect.width() / 300.0f, rect.height() / 160.0f);
    canvas.scale(scale, scale);
    Paint shapePaint = new Paint(1);
    shapePaint.setColor(0xFF0B151C);
    canvas.drawRoundRect(-92.0f, -70.0f, 92.0f, 32.0f, 9.0f, 9.0f, shapePaint);
    shapePaint.setColor(0xFF1E2B36);
    canvas.drawRoundRect(-92.0f, -70.0f, 92.0f, 20.0f, 9.0f, 9.0f, shapePaint);
    canvas.drawRect(-92.0f, 8.0f, 92.0f, 20.0f, shapePaint);
    shapePaint.setColor(0xFF313F4A);
    canvas.drawRoundRect(-82.0f, -62.0f, 20.0f, -52.0f, 5.0f, 5.0f, shapePaint);
    shapePaint.setColor(0xFF0064E0);
    canvas.drawRoundRect(50.0f, -62.0f, 82.0f, -52.0f, 5.0f, 5.0f, shapePaint);
    for (int index = 0; index < 8; index++) {
        float tileLeft = (float) (index % 4) * 42.0f + -82.0f;
        float tileTop = (float) (index / 4) * 30.0f + -45.0f;
        int[] tileColors = S9[index];
        float tileRight = tileLeft + 38.0f;
        float tileBottom = tileTop + 25.0f;
        shapePaint.setShader(new LinearGradient(tileLeft, tileTop, tileRight, tileBottom, tileColors[0], tileColors[1], Shader.TileMode.CLAMP));
        canvas.drawRoundRect(tileLeft, tileTop, tileRight, tileBottom, 5.0f, 5.0f, shapePaint);
        shapePaint.setShader(null);
    }
    shapePaint.setColor(0xFFF1F4F7);
    canvas.drawRoundRect(-14.0f, 25.0f, 14.0f, 27.0f, 1.0f, 1.0f, shapePaint);
    canvas.drawCircle(-82.0f, 26.0f, 1.8f, shapePaint);
    shapePaint.setColor(0xFF222A37);
    canvas.drawRoundRect(-78.0f, 42.0f, 78.0f, 68.0f, 8.0f, 8.0f, shapePaint);
    shapePaint.setColor(0xFFF1F4F7);
    canvas.drawRoundRect(-70.0f, 49.0f, -52.0f, 52.0f, 1.5f, 1.5f, shapePaint);
    canvas.drawRoundRect(-70.0f, 57.0f, -58.0f, 60.0f, 1.5f, 1.5f, shapePaint);
    int[] dockTiles = new int[]{2, 0, 8, 6, 1};
    for (int dockIndex = 0; dockIndex < 5; dockIndex++) {
        float dockLeft = (float) dockIndex * 19.0f + -38.0f;
        int[] dockColors = S9[dockTiles[dockIndex]];
        float dockRight = dockLeft + 16.0f;
        shapePaint.setShader(new LinearGradient(dockLeft, 47.0f, dockRight, 63.0f, dockColors[0], dockColors[1], Shader.TileMode.CLAMP));
        canvas.drawRoundRect(dockLeft, 47.0f, dockRight, 63.0f, 4.5f, 4.5f, shapePaint);
        shapePaint.setShader(null);
    }
    shapePaint.setColor(0xFF34424E);
    canvas.drawRoundRect(57.0f, 47.0f, 73.0f, 63.0f, 4.5f, 4.5f, shapePaint);
    canvas.restore();
}
