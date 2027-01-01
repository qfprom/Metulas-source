// FRAGMENT
// Library overlays of the older menus: app menu (a3), sort (a2 == 1) or filter list (a2 == 2) below its button, and the app dialog (N1).
// Suggested name: drawLibraryDropdown
public final void U1(Canvas canvas, float width, float height, RectF sortButton, RectF filterButton) {
    if (u2 != null) {
        a3(canvas, width, height);
    }
    int openList = a2;
    if (openList != 0) {
        String[] options = openList == 1 ? X9 : W9;
        RectF button = openList == 1 ? sortButton : filterButton;
        float buttonBottom = button.bottom;
        RectF listRect = new RectF(button.left, buttonBottom + 8.0f, button.right, buttonBottom + 16.0f + (float) (options.length * 64));
        i6(N3, "dd:dismiss", new RectF(0.0f, 0.0f, width, height), new I3(this, 4));
        float remaining = 1.0f - p2;
        float eased = 1.0f - remaining * remaining * remaining;
        canvas.saveLayerAlpha(listRect.left - 8.0f, listRect.top - 8.0f, 8.0f + listRect.right, listRect.bottom + 16.0f, Math.round(255.0f * eased));
        canvas.translate(0.0f, (1.0f - eased) * -10.0f);
        float listScale = eased * 0.06f + 0.94f;
        canvas.scale(listScale, listScale, listRect.centerX(), listRect.top);
        z6(canvas, listRect.left, listRect.top, listRect.right, listRect.bottom, 12.0f, o);
        C5(canvas, listRect, 12.0f, k, 1.5f);
        int nextIndex;
        for (int optionIndex = 0; optionIndex < options.length; optionIndex = nextIndex) {
            int openList2 = a2;
            float optionsTop = listRect.top + 4.0f;
            nextIndex = optionIndex + 1;
            RectF optRect = new RectF(listRect.left + 6.0f, (float) (optionIndex * 64) + optionsTop, listRect.right - 6.0f, optionsTop + (float) (nextIndex * 64));
            boolean selected = (openList2 == 1 ? Z1 : Y1) == optionIndex;
            w0(canvas, N3, "opt:" + openList2 + ":" + optionIndex, optRect, 8.0f, selected ? i : 0, l, new c2(this, openList2, optionIndex, 4));
            f8(canvas, openList2 == 2 ? options[optionIndex] + " (" + M0(optionIndex) + ")" : options[optionIndex], 20.0f + optRect.left, 9.0f + optRect.centerY(), 24.0f, selected ? 0xFFF0F0F0 : f, selected ? A1 : z1, Paint.Align.LEFT, 0.0f);
        }
        canvas.restore();
    }
    if (w6 != null) {
        N1(canvas, width, height);
    }
}
