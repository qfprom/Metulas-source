// FRAGMENT
// Date dialog (P5 == 1) and time dialog (P5 != 1) in the Android style, light or dark.
// Fields: S5 year, T5 month, U5 day, Q5 year list shown, X5 first year of the list, V5 hour, W5 minute, R5 minutes are being set.
// Suggested name: drawDateTimeDialog
public final void v1(Canvas canvas, float width, float height) {
    boolean lightTheme = a1.getInt("theme", 0) == 1;
    Paint paint = w1;
    paint.setColor(0x99000000);
    canvas.drawRect(0.0f, 0.0f, width, height, paint);
    i6(N3, "dtm:bg", new RectF(0.0f, 0.0f, width, height), new M3(this, 8));
    int accentColor = lightTheme ? 0xFF024ABE : 0xFF4F9BFC;
    int selectedTextColor = lightTheme ? -1 : 0xFF111111;
    int primaryTextColor = lightTheme ? 0xDE000000 : -1;
    int secondaryTextColor = lightTheme ? 0x8A000000 : 0x99FFFFFF;
    int clockFaceColor = lightTheme ? 0xFFEEEEEE : 0xFF3D3D3D;
    float cardLeft = (width - 760.0f) / 2.0f;
    float cardTop = (height - 470.0f) / 2.0f;
    float headerRight = cardLeft + 228.0f;
    float cardRight = cardLeft + 760.0f;
    float cardBottom = cardTop + 470.0f;
    z6(canvas, cardLeft + 4.0f, cardTop + 10.0f, cardRight + 4.0f, cardBottom + 10.0f, 8.0f, 0x55000000);
    z6(canvas, cardLeft, cardTop, cardRight, cardBottom, 8.0f, lightTheme ? -1 : 0xFF303030);
    i6(N3, "dtm:card", new RectF(cardLeft, cardTop, cardRight, cardBottom), null);
    Path path = a.d(canvas);
    path.addRoundRect(new RectF(cardLeft, cardTop, cardRight, cardBottom), 8.0f, 8.0f, Path.Direction.CW);
    canvas.clipPath(path);
    paint.setColor(lightTheme ? 0xFF024ABE : 0xFF555555);
    canvas.drawRect(cardLeft, cardTop, headerRight, cardBottom, paint);
    canvas.restore();
    if (P5 == 1) {
        Calendar calendar = Calendar.getInstance(l3());
        calendar.set(S5, T5, 1);
        int actualMaximum = calendar.getActualMaximum(5);
        if (U5 > actualMaximum) {
            U5 = actualMaximum;
        }
        if (U5 < 1) {
            U5 = 1;
        }
        calendar.set(5, U5);
        String weekdayText = new SimpleDateFormat("EEE,", Locale.getDefault()).format(calendar.getTime());
        String dateText = new SimpleDateFormat("MMM d", Locale.getDefault()).format(calendar.getTime());
        float headerInnerLeft = cardLeft + 18.0f;
        float headerInnerRight = headerRight - 18.0f;
        RectF yrTogRect = new RectF(headerInnerLeft, cardTop + 24.0f, headerInnerRight, cardTop + 66.0f);
        w0(canvas, N3, "dtm:yrTog", yrTogRect, 8.0f, 0, 0x22FFFFFF, new M3(this, 16));
        f8(canvas, String.valueOf(S5), yrTogRect.left + 10.0f, yrTogRect.centerY() + 8.0f, 22.0f, Q5 ? -1 : 0xB3FFFFFF, A1, Paint.Align.LEFT, 0.0f);
        RectF calTogRect = new RectF(headerInnerLeft, cardTop + 70.0f, headerInnerRight, cardTop + 182.0f);
        w0(canvas, N3, "dtm:calTog", calTogRect, 8.0f, 0, 0x20FFFFFF, new M3(this, 17));
        int dateColor = Q5 ? 0xB3FFFFFF : -1;
        f8(canvas, weekdayText, calTogRect.left + 10.0f, calTogRect.top + 42.0f, 36.0f, dateColor, A1, Paint.Align.LEFT, 184.0f);
        f8(canvas, dateText, calTogRect.left + 10.0f, calTogRect.top + 88.0f, 36.0f, dateColor, A1, Paint.Align.LEFT, 184.0f);
        float bodyTop = cardTop + 16.0f;
        if (Q5) {
            float yearCenterX = headerRight + 266.0f;
            float arrowLeft = yearCenterX - 48.0f;
            float arrowRight = yearCenterX + 48.0f;
            RectF yupRect = new RectF(arrowLeft, bodyTop, arrowRight, bodyTop + 34.0f);
            w0(canvas, N3, "dtm:yup", yupRect, 17.0f, 0, l, new M3(this, 18));
            canvas.save();
            canvas.rotate(180.0f, yupRect.centerX(), yupRect.centerY());
            M1(canvas, "chevron_down_filled_24", yupRect.centerX(), yupRect.centerY(), 20.0f, secondaryTextColor);
            canvas.restore();
            float yearsTop = bodyTop + 36.0f;
            for (int index = 0; index < 7; index++) {
                int year = X5 + index;
                float yearTop = (float) index * 44.0f + yearsTop;
                RectF yrRect = new RectF(headerRight + 60.0f, yearTop, headerRight + 532.0f - 60.0f, yearTop + 44.0f);
                boolean isYear = year == S5;
                w0(canvas, N3, a.f("dtm:yr:", year), yrRect, 8.0f, 0, l, new F3(this, year, 15));
                f8(canvas, String.valueOf(year), yrRect.centerX(), (float) (isYear ? 11 : 8) + yrRect.centerY(), isYear ? 30.0f : 21.0f, isYear ? accentColor : primaryTextColor, isYear ? A1 : z1, Paint.Align.CENTER, 0.0f);
            }
            float downTop = a.a((float) 7, 44.0f, yearsTop, 2.0f);
            RectF ydnRect = new RectF(arrowLeft, downTop, arrowRight, downTop + 34.0f);
            w0(canvas, N3, "dtm:ydn", ydnRect, 17.0f, 0, l, new M3(this, 19));
            M1(canvas, "chevron_down_filled_24", ydnRect.centerX(), ydnRect.centerY(), 20.0f, secondaryTextColor);
        } else {
            float monthTop = bodyTop + 2.0f;
            float monthBottom = 48.0f + bodyTop;
            RectF pmRect = new RectF(headerRight + 20.0f, monthTop, headerRight + 68.0f, monthBottom);
            float bodyRight = headerRight + 532.0f;
            RectF nmRect = new RectF(bodyRight - 68.0f, monthTop, bodyRight - 20.0f, monthBottom);
            w0(canvas, N3, "dtm:pm", pmRect, 24.0f, 0, l, new M3(this, 20));
            canvas.save();
            canvas.scale(-1.0f, 1.0f, pmRect.centerX(), pmRect.centerY());
            M1(canvas, "chevron_right_filled_24", pmRect.centerX(), pmRect.centerY(), 22.0f, primaryTextColor);
            canvas.restore();
            w0(canvas, N3, "dtm:nm", nmRect, 24.0f, 0, l, new M3(this, 21));
            M1(canvas, "chevron_right_filled_24", nmRect.centerX(), nmRect.centerY(), 22.0f, primaryTextColor);
            f8(canvas, ga[T5] + " " + S5, headerRight + 266.0f, bodyTop + 32.0f, 20.0f, primaryTextColor, A1, Paint.Align.CENTER, 0.0f);
            float daysLeft = headerRight + 28.0f;
            float weekdayY = bodyTop + 72.0f;
            for (int index2 = 0; index2 < 7; index2++) {
                f8(canvas, ha[index2], a.a((float) index2, 68.0f, daysLeft, 34.0f), weekdayY, 16.0f, secondaryTextColor, A1, Paint.Align.CENTER, 0.0f);
            }
            calendar.set(5, 1);
            int firstWeekday = calendar.get(7) - 1;
            float daysTop = weekdayY + 14.0f;
            for (int index3 = 1; index3 <= actualMaximum; index3++) {
                int cell = index3 - 1 + firstWeekday;
                float centerX = a.a((float) (cell % 7), 68.0f, daysLeft, 34.0f);
                float centerY = a.a((float) (cell / 7), 46.0f, daysTop, 23.0f);
                boolean isDay = index3 == U5;
                RectF dayRect = new RectF(centerX - 21.0f, centerY - 21.0f, centerX + 21.0f, centerY + 21.0f);
                if (isDay) {
                    paint.setColor(accentColor);
                    canvas.drawCircle(centerX, centerY, 20.0f, paint);
                }
                w0(canvas, N3, a.f("dtm:day:", index3), dayRect, 21.0f, 0, l, new F3(this, index3, 16));
                f8(canvas, String.valueOf(index3), centerX, centerY + 6.0f, 18.0f, isDay ? selectedTextColor : primaryTextColor, isDay ? A1 : z1, Paint.Align.CENTER, 0.0f);
            }
        }
    } else {
        boolean is24Hour = m4();
        int shownHour = V5;
        if (!is24Hour) {
            shownHour %= 12;
            shownHour = shownHour == 0 ? 12 : shownHour;
        }
        Locale locale = Locale.US;
        String minuteText = String.format(locale, "%02d", new Object[]{Integer.valueOf(W5)});
        float timeCenterX = cardLeft + 114.0f;
        float timeY = (is24Hour ? 0.48f : 0.4f) * 470.0f + cardTop;
        float timeTop = timeY - 40.0f;
        float timeBottom = timeY + 34.0f;
        RectF thRect = new RectF(timeCenterX - 96.0f, timeTop, timeCenterX - 12.0f, timeBottom);
        w0(canvas, N3, "dtm:th", thRect, 8.0f, 0, 0x22FFFFFF, new M3(this, 22));
        f8(canvas, String.format(locale, "%02d", new Object[]{Integer.valueOf(shownHour)}), thRect.centerX(), thRect.centerY() + 18.0f, 52.0f, R5 ? 0x99FFFFFF : -1, A1, Paint.Align.CENTER, 0.0f);
        f8(canvas, ":", timeCenterX, timeY + 14.0f, 48.0f, 0xCCFFFFFF, A1, Paint.Align.CENTER, 0.0f);
        RectF tmRect = new RectF(timeCenterX + 12.0f, timeTop, timeCenterX + 96.0f, timeBottom);
        w0(canvas, N3, "dtm:tm", tmRect, 8.0f, 0, 0x22FFFFFF, new M3(this, 9));
        f8(canvas, minuteText, tmRect.centerX(), tmRect.centerY() + 18.0f, 52.0f, R5 ? -1 : 0x99FFFFFF, A1, Paint.Align.CENTER, 0.0f);
        if (!is24Hour) {
            boolean isPm = V5 >= 12;
            float amPmLeft = timeCenterX - 38.0f;
            float amPmRight = timeCenterX + 38.0f;
            RectF amRect = new RectF(amPmLeft, timeY + 52.0f, amPmRight, timeY + 88.0f);
            RectF pm2Rect = new RectF(amPmLeft, timeY + 92.0f, amPmRight, timeY + 128.0f);
            w0(canvas, N3, "dtm:am", amRect, 8.0f, 0, 0x22FFFFFF, new M3(this, 11));
            f8(canvas, "AM", amRect.centerX(), amRect.centerY() + 7.0f, 20.0f, isPm ? 0x80FFFFFF : -1, A1, Paint.Align.CENTER, 0.0f);
            w0(canvas, N3, "dtm:pm2", pm2Rect, 8.0f, 0, 0x22FFFFFF, new M3(this, 12));
            f8(canvas, "PM", pm2Rect.centerX(), pm2Rect.centerY() + 7.0f, 20.0f, isPm ? -1 : 0x80FFFFFF, A1, Paint.Align.CENTER, 0.0f);
        }
        float clockX = headerRight + 266.0f;
        float clockY = cardTop + 206.0f;
        paint.setColor(clockFaceColor);
        canvas.drawCircle(clockX, clockY, 166.0f, paint);
        boolean innerRing;
        if (!is24Hour || R5) {
            innerRing = false;
        } else {
            int hour = V5;
            innerRing = hour == 0 || hour >= 13;
        }
        int position = (R5 ? W5 / 5 : V5) % 12;
        double angle = ((double) position * 30.0 - 90.0) * 3.141592653589793 / 180.0;
        float handLength = innerRing ? 94.0f : 136.0f;
        float handX = (float) Math.cos(angle) * handLength + clockX;
        float handY = (float) Math.sin(angle) * handLength + clockY;
        paint.setColor(accentColor);
        paint.setStrokeWidth(3.5f);
        canvas.drawLine(clockX, clockY, handX, handY, paint);
        canvas.drawCircle(clockX, clockY, 6.0f, paint);
        canvas.drawCircle(handX, handY, innerRing ? 21.0f : 23.0f, paint);
        for (int mark = 0; mark < 12; mark++) {
            double angle2 = ((double) mark * 30.0 - 90.0) * 3.141592653589793 / 180.0;
            float markX = (float) Math.cos(angle2) * 136.0f + clockX;
            float markY = (float) Math.sin(angle2) * 136.0f + clockY;
            String markText = R5 ? String.format(Locale.US, "%02d", new Object[]{Integer.valueOf(mark * 5)}) : String.valueOf(mark == 0 ? 12 : mark);
            boolean markSelected = !innerRing && mark == position;
            w0(canvas, N3, a.f("dtm:clk:", mark), new RectF(markX - 24.0f, markY - 24.0f, markX + 24.0f, markY + 24.0f), 24.0f, 0, l, new N3(mark, this, is24Hour));
            f8(canvas, markText, markX, markY + 7.0f, 19.0f, markSelected ? selectedTextColor : primaryTextColor, markSelected ? A1 : z1, Paint.Align.CENTER, 0.0f);
            if (is24Hour && !R5) {
                int hour24 = mark == 0 ? 0 : mark + 12;
                float innerX = (float) Math.cos(angle2) * 94.0f + clockX;
                float innerY = (float) Math.sin(angle2) * 94.0f + clockY;
                boolean innerSelected = innerRing && mark == position;
                w0(canvas, N3, a.f("dtm:clk24:", mark), new RectF(innerX - 20.0f, innerY - 20.0f, innerX + 20.0f, innerY + 20.0f), 20.0f, 0, l, new F3(this, hour24, 14));
                f8(canvas, String.format(Locale.US, "%02d", new Object[]{Integer.valueOf(hour24)}), innerX, innerY + 6.0f, 16.0f, innerSelected ? selectedTextColor : secondaryTextColor, innerSelected ? A1 : z1, Paint.Align.CENTER, 0.0f);
            }
        }
    }
    float buttonTop = cardBottom - 62.0f;
    float buttonBottom = buttonTop + 44.0f;
    RectF setRect = new RectF(cardRight - 104.0f, buttonTop, cardRight - 20.0f, buttonBottom);
    w0(canvas, N3, "dtm:set", setRect, 8.0f, 0, l, P5 == 1 ? new M3(this, 13) : new M3(this, 14));
    f8(canvas, "OK", setRect.centerX(), setRect.centerY() + 7.0f, 19.0f, accentColor, A1, Paint.Align.CENTER, 0.0f);
    float setLeft = setRect.left;
    RectF cancelRect = new RectF(setLeft - 118.0f, buttonTop, setLeft - 10.0f, buttonBottom);
    w0(canvas, N3, "dtm:cancel", cancelRect, 8.0f, 0, l, new M3(this, 15));
    f8(canvas, "CANCEL", cancelRect.centerX(), cancelRect.centerY() + 7.0f, 19.0f, accentColor, A1, Paint.Align.CENTER, 0.0f);
}
