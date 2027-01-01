// FRAGMENT
// Draws the left panel of the avatar editor (canvas 4): title, mirror switch, group tiles, category list, Exit and Save, and the About or Save dialog.
// Suggested name: drawAvatarMenu. o8 = About dialog open, n8 = save question open, s8/t8 = scroll and maximum, p8 = group, q8 = category.
public final void j1(Canvas canvas, float w, float h) {
    if (!this.y8 && !this.x8) {
        this.M4();
    }
    this.z6(canvas, 0.0f, 0.0f, w, h, 16.0f, 0xff232323);
    this.C5(canvas, new RectF(0.0f, 0.0f, w, h), 16.0f, 0x1affffff, 1.5f);
    this.f8(canvas, "Avatars", 28.0f, 56.0f, 26.0f, -1, this.A1, Paint.Align.LEFT, 320.0f);
    float helpX = this.X4("Avatars", 26.0f, this.A1) + 28.0f + 26.0f;
    RectF helpRect = new RectF(helpX - 20.0f, 26.0f, helpX + 20.0f, 66.0f);
    this.w0(canvas, 4, "av:help", helpRect, 20.0f, 0, 0x22ffffff, new z0(this, 19));
    this.M1(canvas, "question_filled_24", helpRect.centerX(), helpRect.centerY(), 30.0f, this.a4("av:help") ? -1 : 0xffd2d2d2);
    boolean mirrorOn = this.a1.getBoolean("show_home_mirror", false);
    float right = w - 26.0f;
    RectF toggleRect = new RectF(w - 110.0f, 28.0f, right, 70.0f);
    this.w0(canvas, 4, "av:mirTog", toggleRect, 21.0f, mirrorOn ? 0xff1364e7 : 0xff515151, mirrorOn ? 0xff317cf2 : 0xff666666, new T2(0, this, mirrorOn));
    this.w1.setColor(-1);
    canvas.drawCircle(mirrorOn ? toggleRect.right - 21.0f : toggleRect.left + 21.0f, toggleRect.centerY(), 14.5f, this.w1);
    float listBottom = h - 150.0f;
    String[] groupNames = new String[]{"Physical Features", "Clothing and\nAccessories"};
    String[] groupIcons = new String[]{"physicalfeatures_filled_24", "clothing_filled_24"};
    for (int g = 0; g < 2; g++) {
        float groupY = (float) g * 210.0f + 92.0f;
        RectF groupRect = new RectF(26.0f, groupY, 330.0f, 192.0f + groupY);
        boolean groupSelected = this.p8 == g;
        this.w0(canvas, 4, "av:grp:" + g, groupRect, 8.0f, groupSelected ? 0xff47484c : 0xff333438, 0xff515151, new R2(this, g, 3));
        this.M1(canvas, groupIcons[g], groupRect.centerX(), groupRect.top + 66.0f, 44.0f, groupSelected ? -1 : 0xffd2d2d2);
        String[] lines = groupNames[g].split("\n");
        String lastLine;
        float lineX, lineY;
        if (lines.length == 1) {
            lastLine = lines[0];
            lineX = groupRect.centerX();
            lineY = groupRect.top + 130.0f;
        } else {
            this.f8(canvas, lines[0], groupRect.centerX(), groupRect.top + 122.0f, 22.0f, groupSelected ? -1 : 0xffd2d2d2, this.A1, Paint.Align.CENTER, 280.0f);
            lastLine = lines[1];
            lineX = groupRect.centerX();
            lineY = groupRect.top + 150.0f;
        }
        int lineColor = groupSelected ? -1 : 0xffd2d2d2;
        Typeface lineFont = this.A1;
        this.f8(canvas, lastLine, lineX, lineY, 22.0f, lineColor, lineFont, Paint.Align.CENTER, 280.0f);
    }
    RectF scrollRect = new RectF(352.0f, 92.0f, right, listBottom);
    this.z6(canvas, scrollRect.left, scrollRect.top, scrollRect.right, scrollRect.bottom, 8.0f, 0xff2d2d2d);
    this.i6(4, "scroll", scrollRect, null).j = true;
    int hitStart = a.c(this.i1[4], canvas, scrollRect);
    String[] categories = this.p8 == 0 ? J4.oa : J4.pa;
    int i = 0;
    float y = 102.0f - this.s8;
    while (i < categories.length) {
        RectF categoryRect = new RectF(362.0f, y, right - 14.0f, y + 66.0f);
        if (categoryRect.bottom >= 82.0f && categoryRect.top <= listBottom + 10.0f) {
            boolean selected = this.q8 == i;
            this.w0(canvas, 4, "av:cat:" + this.p8 + ":" + i, categoryRect, 8.0f, selected ? 0xff1364e7 : 0, selected ? 0xff317cf2 : 0xff3b3b3b, new R2(this, i, 4));
            this.f8(canvas, categories[i], 22.0f + categoryRect.left, categoryRect.centerY() + 8.0f, 22.0f, selected ? -1 : 0xffd2d2d2, selected ? this.A1 : this.z1, Paint.Align.LEFT, categoryRect.width() - 36.0f);
        }
        i = i + 1;
        y = y + 70.0f;
    }
    canvas.restore();
    this.D0(4, hitStart, scrollRect);
    float maxScroll = Math.max(0.0f, y + this.s8 - listBottom + 12.0f);
    this.t8 = maxScroll;
    this.s8 = Math.max(0.0f, Math.min(this.s8, maxScroll));
    if (this.t8 > 0.0f) {
        float viewH = scrollRect.height() - 16.0f;
        float barH = Math.max(48.0f, viewH * viewH / (this.t8 + viewH));
        float barY = this.s8 / this.t8 * (viewH - barH) + (scrollRect.top + 8.0f);
        float listRight = scrollRect.right;
        this.z6(canvas, listRight - 8.0f, barY, listRight - 3.0f, barY + barH, 2.5f, 0x66ffffff);
    }
    float buttonTop = h - 130.0f;
    float buttonW = (w - 52.0f - 18.0f) / 2.0f;
    float buttonBottom = buttonTop + 62.0f;
    RectF exitRect = new RectF(26.0f, buttonTop, buttonW + 26.0f, buttonBottom);
    this.w0(canvas, 4, "av:exit", exitRect, 8.0f, 0xff3b3b3b, 0xff515151, new z0(this, 21));
    float buttonTextW = buttonW - 16.0f;
    this.f8(canvas, "Exit Without Saving", exitRect.centerX(), exitRect.centerY() + 8.0f, 22.0f, -1, this.A1, Paint.Align.CENTER, buttonTextW);
    RectF saveRect = new RectF(exitRect.right + 18.0f, buttonTop, right, buttonBottom);
    this.w0(canvas, 4, "av:save", saveRect, 8.0f, 0xff1364e7, 0xff317cf2, new z0(this, 22));
    this.f8(canvas, "Save Avatar & Continue", saveRect.centerX(), saveRect.centerY() + 8.0f, 22.0f, -1, this.A1, Paint.Align.CENTER, buttonTextW);
    float publicW = this.X4("Your avatar is public. ", 19.0f, this.z1);
    float learnW = this.X4("Learn More", 19.0f, this.A1);
    float publicX = (w - (publicW + learnW)) / 2.0f;
    float publicY = h - 28.0f;
    this.f8(canvas, "Your avatar is public. ", publicX, publicY, 19.0f, 0xffa5a5a5, this.z1, Paint.Align.LEFT, 0.0f);
    float learnX = publicX + publicW;
    this.f8(canvas, "Learn More", learnX, publicY, 19.0f, -1, this.A1, Paint.Align.LEFT, 0.0f);
    this.i6(4, "av:learn", new RectF(learnX - 12.0f, h - 54.0f, learnX + learnW + 12.0f, h - 10.0f), new z0(this, 19));
    float buttonCx, buttonY, buttonSize, buttonMaxW;
    String buttonLabel;
    Typeface buttonFont;
    if (this.o8) {
        this.i1[4].clear();
        this.z6(canvas, 0.0f, 0.0f, w, h, 16.0f, 0xcc000000);
        float aboutLeft = (w - 740.0f) / 2.0f;
        float aboutTop = (h - 340.0f) / 2.0f;
        float aboutRight = aboutLeft + 740.0f;
        float aboutBottom = aboutTop + 340.0f;
        this.z6(canvas, aboutLeft, aboutTop, aboutRight, aboutBottom, 12.0f, 0xff232323);
        this.C5(canvas, new RectF(aboutLeft, aboutTop, aboutRight, aboutBottom), 12.0f, 0x33ffffff, 1.5f);
        float aboutX = aboutLeft + 32.0f;
        this.f8(canvas, "About Avatars", aboutX, aboutTop + 62.0f, 27.0f, -1, this.A1, Paint.Align.LEFT, 676.0f);
        this.v8(canvas, "Customize your upper-body Avatar with Body build, Skin Tone, Hair, Face Shape, Eyebrows, Eyes, Eyelashes, Nose, Mouth, Face Markings, Facial Hair, and Outfits. Turn the Avatars toggle off at the top to use your classic ghost hands instead.", aboutX, aboutTop + 112.0f, 676.0f, 20.0f, 0xffd2d2d2, 30.0f);
        RectF gotItRect = new RectF(aboutRight - 196.0f, aboutBottom - 84.0f, aboutRight - 28.0f, aboutBottom - 28.0f);
        this.w0(canvas, 4, "av:learnOk", gotItRect, 8.0f, 0xff1364e7, 0xff317cf2, new z0(this, 23));
        buttonCx = gotItRect.centerX();
        buttonY = gotItRect.centerY() + 8.0f;
        buttonLabel = "Got It";
        buttonSize = 21.0f;
        buttonFont = this.A1;
        buttonMaxW = 0.0f;
    } else {
        if (!this.n8) {
            return;
        }
        this.i1[4].clear();
        this.z6(canvas, 0.0f, 0.0f, w, h, 16.0f, 0xcc000000);
        float dialogLeft = (w - 700.0f) / 2.0f;
        float dialogTop = (h - 310.0f) / 2.0f;
        float dialogRight = dialogLeft + 700.0f;
        float dialogBottom = dialogTop + 310.0f;
        this.z6(canvas, dialogLeft, dialogTop, dialogRight, dialogBottom, 12.0f, 0xff232323);
        this.C5(canvas, new RectF(dialogLeft, dialogTop, dialogRight, dialogBottom), 12.0f, 0x33ffffff, 1.5f);
        float dialogCx = dialogLeft + 350.0f;
        this.f8(canvas, "Save Changes to Your Avatar?", dialogCx, dialogTop + 74.0f, 28.0f, -1, this.A1, Paint.Align.CENTER, 652.0f);
        this.f8(canvas, "You have unsaved changes. Save before exiting?", dialogCx, dialogTop + 126.0f, 21.0f, 0xffd2d2d2, this.z1, Paint.Align.CENTER, 644.0f);
        float discardLeft = dialogLeft + 28.0f;
        float dialogButtonTop = dialogBottom - 92.0f;
        float dialogButtonBottom = dialogBottom - 28.0f;
        RectF discardRect = new RectF(discardLeft, dialogButtonTop, discardLeft + 312.0f, dialogButtonBottom);
        this.w0(canvas, 4, "av:conf:disc", discardRect, 8.0f, 0xff3b3b3b, 0xff515151, new z0(this, 24));
        this.f8(canvas, "Discard Changes", discardRect.centerX(), discardRect.centerY() + 8.0f, 22.0f, -1, this.A1, Paint.Align.CENTER, 300.0f);
        RectF confirmRect = new RectF(dialogLeft + 48.0f + 312.0f, dialogButtonTop, dialogRight - 28.0f, dialogButtonBottom);
        this.w0(canvas, 4, "av:conf:save", confirmRect, 8.0f, 0xff1364e7, 0xff317cf2, new z0(this, 22));
        buttonCx = confirmRect.centerX();
        buttonY = confirmRect.centerY() + 8.0f;
        buttonLabel = "Save Changes";
        buttonSize = 22.0f;
        buttonFont = this.A1;
        buttonMaxW = 300.0f;
    }
    this.f8(canvas, buttonLabel, buttonCx, buttonY, buttonSize, -1, buttonFont, Paint.Align.CENTER, buttonMaxW);
}
