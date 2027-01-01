// FRAGMENT
// Draws the small sketch for one avatar option: body, face shape, eyebrows, eyes, eyelashes, nose, mouth, markings, lines or facial hair.
// Suggested name: drawAvatarOptionIcon. Nothing is drawn for other categories.
public final void i1(Canvas canvas, String category, int option, float cx, float cy, boolean selected) {
    Paint line = new Paint(1);
    line.setStyle(Paint.Style.STROKE);
    line.setStrokeCap(Paint.Cap.ROUND);
    line.setStrokeJoin(Paint.Join.ROUND);
    line.setColor(selected ? -1 : 0xffd2d2d2);
    line.setStrokeWidth(4.5f);
    Paint fill = new Paint(1);
    fill.setStyle(Paint.Style.FILL);
    fill.setColor(selected ? 0xff7cb4ff : 0xff8c929c);
    if ("Body".equals(category)) {
        float bodyScale = J4.xa[Math.max(0, Math.min(J4.xa.length - 1, option))];
        fill.setColor(selected ? 0xff5fa2ff : 0xff9aa0aa);
        canvas.drawCircle(cx, cy - 42.0f, 16.0f, fill);
        Path body = new Path();
        float shoulder = 38.0f * bodyScale;
        float waist = bodyScale * 25.0f;
        float shoulderY = cy - 16.0f;
        body.moveTo(cx - shoulder, shoulderY);
        body.quadTo(cx, cy - 26.0f, cx + shoulder, shoulderY);
        float waistY = cy + 44.0f;
        body.lineTo(cx + waist, waistY);
        body.lineTo(cx - waist, waistY);
        body.close();
        canvas.drawPath(body, fill);
        return;
    }
    if ("Face Shape".equals(category)) {
        float[] faceW = new float[]{34.0f, 30.0f, 40.0f, 36.0f, 36.0f, 28.0f, 35.0f, 26.0f, 42.0f};
        float[] faceH = new float[]{44.0f, 46.0f, 40.0f, 42.0f, 44.0f, 50.0f, 45.0f, 46.0f, 42.0f};
        float[] jawW = new float[]{26.0f, 22.0f, 34.0f, 35.0f, 16.0f, 22.0f, 18.0f, 20.0f, 36.0f};
        int k = Math.max(0, Math.min(8, option));
        Path face = new Path();
        face.moveTo(cx - faceW[k], cy - faceH[k] * 0.2f);
        float faceTop = cy - faceH[k];
        face.quadTo(cx - faceW[k], faceTop, cx, faceTop);
        float faceRight = faceW[k] + cx;
        float rightH = faceH[k];
        face.quadTo(faceRight, cy - rightH, faceRight, cy - rightH * 0.2f);
        float jawH = faceH[k];
        face.quadTo(jawW[k] + cx, jawH * 0.68f + cy, cx, jawH + cy);
        float leftH = faceH[k];
        face.quadTo(cx - jawW[k], 0.68f * leftH + cy, cx - faceW[k], cy - leftH * 0.2f);
        face.close();
        fill.setColor(selected ? 0x33317cf2 : 0x22ffffff);
        canvas.drawPath(face, fill);
        canvas.drawPath(face, line);
        return;
    }
    if ("Eyebrows".equals(category)) {
        float[] browArch = new float[]{10.0f, 20.0f, 2.0f, 10.0f, 14.0f, 16.0f, 6.0f, 15.0f, 19.0f};
        float[] browTilt = new float[]{0.0f, 4.0f, -1.0f, 0.0f, 2.0f, 5.0f, 11.0f, -4.0f, 7.0f};
        int k = Math.max(0, Math.min(8, option));
        line.setStrokeWidth(new float[]{7.0f, 6.5f, 7.5f, 12.0f, 4.0f, 7.0f, 8.0f, 6.5f, 9.5f}[k]);
        int side = -1;
        while (true) {
            if (side > 1) {
                return;
            }
            Path brow = new Path();
            float browInner = (float) (side * 12) + cx;
            float browOuter = (float) (side * 54) + cx;
            float tilt = browTilt[k] * 0.5f;
            brow.moveTo(browInner, tilt + cy);
            brow.quadTo((browInner + browOuter) * 0.5f, cy - browArch[k], browOuter, cy - tilt);
            canvas.drawPath(brow, line);
            side = side + 2;
        }
    }
    if ("Eyes".equals(category)) {
        float[] eyeScale = new float[]{1.0f, 1.24f, 1.05f, 0.72f, 1.0f, 1.0f, 1.18f, 1.12f, 0.85f};
        float[] eyeGap = new float[]{26.0f, 26.0f, 28.0f, 26.0f, 33.0f, 20.0f, 25.0f, 29.0f, 23.0f};
        int k = Math.max(0, Math.min(8, option));
        int side = -1;
        while (true) {
            if (side > 1) {
                return;
            }
            float eyeX = (float) side * eyeGap[k] + cx;
            float scale = eyeScale[k];
            float eyeHalfW = 21.0f * scale;
            float eyeHalfH = scale * 13.0f;
            Path eye = new Path();
            float eyeLeft = eyeX - eyeHalfW;
            eye.moveTo(eyeLeft, cy);
            eye.quadTo(eyeX, cy - eyeHalfH, eyeHalfW + eyeX, cy);
            eye.quadTo(eyeX, eyeHalfH + cy, eyeLeft, cy);
            canvas.drawPath(eye, line);
            fill.setColor(selected ? 0xff4f9bfc : 0xffd2d2d2);
            canvas.drawCircle(eyeX, cy, eyeScale[k] * 6.5f, fill);
            side = side + 2;
        }
    }
    if ("Eyelashes".equals(category)) {
        if (option != 5) {
            float lashStyle = (float) option;
            Path lid = new Path();
            float lidY = cy + 8.0f;
            lid.moveTo(cx - 38.0f, lidY);
            lid.quadTo(cx, cy - 12.0f, cx + 38.0f, lidY);
            canvas.drawPath(lid, line);
            line.setStrokeWidth(lashStyle * 0.6f + 2.6f);
            int lash = -2;
            while (true) {
                if (lash > 2) {
                    return;
                }
                float lashX = (float) (lash * 14) + cx;
                float lashY = cy - 2.0f + (float) Math.abs(lash) * 2.5f;
                canvas.drawLine(lashX, lashY, (float) (lash * 4) + lashX, lashY - (5.5f * lashStyle + 10.0f), line);
                lash = lash + 1;
            }
        }
        this.M1(canvas, "close_filled_24", cx, cy, 34.0f, selected ? -1 : 0xffa5a5a5);
        return;
    }
    if ("Nose".equals(category)) {
        float[] noseW = new float[]{16.0f, 10.0f, 24.0f, 13.0f, 14.0f, 15.0f, 20.0f, 22.0f};
        float[] noseH = new float[]{28.0f, 30.0f, 26.0f, 20.0f, 38.0f, 24.0f, 34.0f, 28.0f};
        int k = Math.max(0, Math.min(7, option));
        Path nose = new Path();
        nose.moveTo(cx - 4.0f, cy - noseH[k]);
        nose.lineTo(cx - noseW[k] * 0.6f, noseH[k] * 0.45f + cy);
        float leftNoseH = noseH[k];
        nose.quadTo(cx - noseW[k], leftNoseH * 0.75f + cy, cx, leftNoseH * 0.65f + cy);
        float rightNoseW = noseW[k];
        float rightNoseH = noseH[k];
        nose.quadTo(cx + rightNoseW, 0.75f * rightNoseH + cy, rightNoseW * 0.6f + cx, rightNoseH * 0.45f + cy);
        nose.lineTo(cx + 4.0f, cy - noseH[k]);
        canvas.drawPath(nose, line);
        return;
    }
    if ("Mouth".equals(category)) {
        float[] mouthW = new float[]{30.0f, 32.0f, 30.0f, 42.0f, 22.0f, 34.0f, 28.0f, 34.0f};
        float[] lipH = new float[]{11.0f, 17.0f, 6.0f, 12.0f, 12.0f, 12.0f, 16.0f, 9.0f};
        float[] smile = new float[]{0.0f, 2.0f, 0.0f, 10.0f, 2.0f, 12.0f, -4.0f, 6.0f};
        int k = Math.max(0, Math.min(7, option));
        Path mouth = new Path();
        mouth.moveTo(cx - mouthW[k], cy - smile[k] * 0.5f);
        mouth.quadTo(cx, cy - lipH[k], mouthW[k] + cx, cy - smile[k] * 0.5f);
        float halfSmile = smile[k] * 0.5f;
        mouth.quadTo(cx, cy + lipH[k] + halfSmile, cx - mouthW[k], cy - halfSmile);
        fill.setColor(selected ? 0x44317cf2 : 0x26ffffff);
        canvas.drawPath(mouth, fill);
        canvas.drawPath(mouth, line);
        return;
    }
    if ("Face Markings".equals(category) || "Face Lines".equals(category) || "Facial Hair".equals(category)) {
        if (option == 0) {
            this.M1(canvas, "close_filled_24", cx, cy, 34.0f, selected ? -1 : 0xffa5a5a5);
            return;
        }
        line.setStrokeWidth(3.0f);
        line.setColor(0x66ffffff);
        float headLeft = cx - 28.0f;
        float headRight = cx + 28.0f;
        float headBottom = cy + 36.0f;
        canvas.drawOval(new RectF(headLeft, cy - 36.0f, headRight, headBottom), line);
        fill.setColor(selected ? -1 : 0xffd2d2d2);
        if ("Face Markings".equals(category)) {
            if (option == 1 || option == 2) {
                int n = 0;
                while (true) {
                    if (n >= (option == 2 ? 9 : 5)) {
                        return;
                    }
                    canvas.drawCircle(cx - 18.0f + (float) (n % 5 * 9), cy - 4.0f + (float) (n / 5 * 9), 2.5f, fill);
                    n = n + 1;
                }
            }
            if (option == 3 || option == 4) {
                canvas.drawCircle(cx + (float) (option == 3 ? 13 : -13), cy + 6.0f, 4.5f, fill);
            } else {
                fill.setColor(0x88e87878);
                float cheekY = cy + 2.0f;
                canvas.drawCircle(cx - 16.0f, cheekY, 9.0f, fill);
                canvas.drawCircle(cx + 16.0f, cheekY, 9.0f, fill);
            }
            return;
        }
        if (!"Face Lines".equals(category)) {
            fill.setColor(selected ? 0xaaffffff : 0x88d2d2d2);
            if (option == 4) {
                canvas.drawRoundRect(new RectF(cx - 16.0f, cy + 8.0f, cx + 16.0f, cy + 16.0f), 4.0f, 4.0f, fill);
            } else if (option == 3) {
                canvas.drawArc(new RectF(cx - 18.0f, cy + 4.0f, cx + 18.0f, headBottom), 0.0f, 180.0f, true, fill);
            } else {
                canvas.drawArc(new RectF(headLeft, cy - 2.0f, headRight, headBottom), 0.0f, 180.0f, true, fill);
            }
            return;
        }
        line.setColor(selected ? -1 : 0xffd2d2d2);
        if (option == 1 || option == 4) {
            float foldTop = cy + 4.0f;
            float foldBottom = cy + 20.0f;
            canvas.drawLine(cx - 14.0f, foldTop, cx - 18.0f, foldBottom, line);
            canvas.drawLine(cx + 14.0f, foldTop, cx + 18.0f, foldBottom, line);
        }
        if (option == 2 || option == 4) {
            float browLineTop = cy - 22.0f;
            canvas.drawLine(cx - 16.0f, browLineTop, cx + 16.0f, browLineTop, line);
            float browLineLow = cy - 15.0f;
            canvas.drawLine(cx - 14.0f, browLineLow, cx + 14.0f, browLineLow, line);
        }
        if (option == 3 || option == 4) {
            float crowOuterY = cy - 4.0f;
            float crowInnerY = cy - 2.0f;
            canvas.drawLine(cx - 20.0f, crowOuterY, cx - 8.0f, crowInnerY, line);
            canvas.drawLine(cx + 8.0f, crowInnerY, cx + 20.0f, crowOuterY, line);
        }
    }
}
