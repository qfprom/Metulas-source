// FRAGMENT
// Draws the pause page of the running app (v2): v1, then v17, then v44, v50 and v57. Draws the library when there is no app.
// Suggested name: drawPausePage. Class, not J4 field: o.D4.
public final void u2(Canvas canvas, float width, float height) {
    s app = this.D3(this.v2);
    if (app == null) {
        this.R1 = D4.a;
        this.T1(canvas, width, height);
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0
        return;
    }
    if (this.z4()) {
        RectF v1Rect = new RectF(0.0f, 0.0f, width, height);
        Bitmap v1Shot = this.F4 == null || this.F4.isRecycled() || !app.a.equals(this.G4) ? null : this.F4;
        Bitmap v1Custom = v1Shot == null ? this.L3(app.a) : v1Shot;
        Bitmap v1Image = v1Custom == null ? app.m : v1Custom;
        if (v1Image == null || v1Image.isRecycled()) {
            this.z6(canvas, 0.0f, 0.0f, width, height, 12.0f, 0xFF1F2326);
        } else {
            this.l1(canvas, v1Rect, v1Image, 12.0f, 1.0f, 255);
        }
        this.z6(canvas, 0.0f, 0.0f, width, height, 12.0f, 0xBD1D2224);
        float centerX = width * 0.5f;
        float titleY = height * 0.34f;
        this.f8(canvas, app.b, centerX, titleY, 48.0f, -1, this.z1, Paint.Align.CENTER, width - 120.0f);
        this.f8(canvas, "Paused", centerX, titleY + 54.0f, 24.0f, 0xFFD2D6DC, this.z1, Paint.Align.CENTER, 320.0f);
        boolean v1Recording = this.t4();
        float v1ButtonY = height * 0.58f;
        float v1FirstX = centerX - 300.0f;
        String[] v1Ids = new String[]{"v1res:quit", "v1res:go", "v1res:photo", "v1res:rec"};
        String[] v1Icons = new String[]{"close_filled_24", "play_filled_24", "camera_filled_24", "video_capture_filled_24"};
        String[] v1Labels = new String[]{"Quit", "Resume", "Take Photo", v1Recording ? "Recording" : "Record Video"};
        Runnable[] v1Actions = new Runnable[]{new o3(this, app, 5), new o3(this, app, 6), new x3(this, 19), new x3(this, 20)};
        for (int b = 0; b < 4; b++) {
            float v1ButtonX = (float) b * 200.0f + v1FirstX;
            float v1ButtonB = v1ButtonY + 46.0f;
            boolean v1Active = b == 3 && v1Recording;
            this.w0(canvas, this.N3, v1Ids[b], new RectF(v1ButtonX - 46.0f, v1ButtonY - 46.0f, v1ButtonX + 46.0f, v1ButtonB), 46.0f, v1Active ? 0xFFF4F5F7 : 0x664A4E54, v1Active ? -1 : 0xAA6A7078, v1Actions[b]);
            this.M1(canvas, v1Icons[b], v1ButtonX, v1ButtonY, 34.0f, v1Active ? 0xFF1A1C1F : 0xFFEAECEF);
            if (v1Active) {
                this.w1.setColor(0xFFE52938);
                canvas.drawCircle(v1ButtonX - 8.0f, v1ButtonY, 5.5f, this.w1);
            }
            this.f8(canvas, v1Labels[b], v1ButtonX, v1ButtonB + 34.0f, 21.0f, 0xFFE6E8EC, this.z1, Paint.Align.CENTER, 184.0f);
        }
        return;
    }
    if (this.A4()) {
        float imageB = height * 0.5f;
        float barH = height * 0.22f;
        RectF imageRect = new RectF(0.0f, 0.0f, width, imageB);
        Bitmap v17Custom = this.L3(app.a);
        Bitmap v17Image = v17Custom == null ? app.m : v17Custom;
        if (v17Image == null || v17Image.isRecycled()) {
            this.z6(canvas, 0.0f, 0.0f, width, imageB + 20.0f, 16.0f, app.n);
            Bitmap v17Background = app.l;
            if (v17Background != null && !v17Background.isRecycled()) {
                this.l1(canvas, imageRect, app.l, 16.0f, 1.0f, 180);
            }
            Bitmap v17Icon = app.k;
            if (v17Icon != null && !v17Icon.isRecycled()) {
                float iconCx = width * 0.5f;
                float iconHalf = 0.58f * imageB * 0.5f;
                float iconCy = imageB * 0.5f;
                canvas.drawBitmap(app.k, null, new RectF(iconCx - iconHalf, iconCy - iconHalf, iconCx + iconHalf, iconCy + iconHalf), this.x1);
            }
        } else {
            this.l1(canvas, new RectF(0.0f, 0.0f, width, imageB + 20.0f), v17Image, 16.0f, 1.0f, 255);
        }
        Paint paint = this.w1;
        paint.setColor(0xFF232428);
        float barB = imageB + barH;
        canvas.drawRect(0.0f, imageB, width, barB, paint);
        float barCy = barH * 0.5f + imageB;
        this.f8(canvas, app.b, 48.0f, 13.0f + barCy, 38.0f, 0xFFF2F2F2, this.z1, Paint.Align.LEFT, width - 560.0f);
        float buttonT = barCy - 37.0f;
        float buttonR = width - 44.0f;
        float buttonB = buttonT + 74.0f;
        RectF goRect = new RectF(buttonR - 216.0f, buttonT, buttonR, buttonB);
        float quitR = goRect.left - 24.0f;
        RectF quitRect = new RectF(quitR - 216.0f, buttonT, quitR, buttonB);
        this.w0(canvas, this.N3, "resume:close", quitRect, 8.0f, 0xFF3E4046, 0xFF52555D, new o3(this, app, 9));
        this.f8(canvas, "Quit", quitRect.centerX(), quitRect.centerY() + 9.0f, 24.0f, 0xFFF0F0F0, this.A1, Paint.Align.CENTER, 0.0f);
        this.w0(canvas, this.N3, "resume:go", goRect, 8.0f, this.i, this.j, new o3(this, app, 2));
        this.f8(canvas, "Resume", goRect.centerX(), goRect.centerY() + 9.0f, 24.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        canvas.save();
        canvas.clipRect(0.0f, barB, width, height);
        this.z6(canvas, 0.0f, barB - 20.0f, width, height, 16.0f, 0xFF17181B);
        canvas.restore();
        paint.setColor(0x1AFFFFFF);
        canvas.drawRect(0.0f, barB, width, barB + 1.5f, paint);
        boolean v17Recording = this.t4();
        String[] v17Labels = new String[]{v17Recording ? "Stop Video" : "Record Video", "Screenshot", "Cast", "Go Live", "Invite", "Block & Report"};
        String[] v17Icons = new String[]{v17Recording ? "stop_circle_filled_24" : "video_camera_filled_24", "camera_filled_24", "headset_casting_filled_24", "video_capture_filled_24", "friends_filled_24", "bug_filled_24"};
        String[] v17Ids = new String[]{"v17res:rec", "v17res:shot", "v17res:cast", "v17res:live", "v17res:inv", "v17res:rep"};
        Runnable[] v17Actions = new Runnable[]{new z0(this, 26), new f3(this, 15), new H3(this, 21), new H3(this, 22), new H3(this, 23), new o3(this, app, 10)};
        float cellW = width / 6.0f;
        for (int c = 0; c < 6; c++) {
            RectF cellRect = new RectF((float) c * cellW + 12.0f, barB + 14.0f, (float) (c + 1) * cellW - 12.0f, height - 14.0f);
            boolean v17Active = c == 0 && v17Recording;
            this.w0(canvas, this.N3, v17Ids[c], cellRect, 10.0f, v17Active ? 0x55D92626 : 0, 0x22FFFFFF, v17Actions[c]);
            this.M1(canvas, v17Icons[c], cellRect.centerX(), cellRect.centerY() - 22.0f, 38.0f, v17Active ? 0xFFFF5B5B : 0xFFEAEAEA);
            this.f8(canvas, v17Labels[c], cellRect.centerX(), cellRect.centerY() + 34.0f, 20.0f, 0xFFD0D2D6, this.z1, Paint.Align.CENTER, cellW - 20.0f);
        }
        return;
    }
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    if (this.x4()) {
        // LEFT OUT: Steam
        return;
    }
    RectF page = new RectF(0.0f, 0.0f, width, height);
    boolean v57 = this.C4();
    float corner = v57 ? 0.0f : 24.0f;
    canvas.save();
    if (!v57) {
        Path clip = new Path();
        clip.addRoundRect(page, corner, corner, Path.Direction.CW);
        canvas.clipPath(clip);
    }
    Bitmap custom = this.L3(app.a);
    Bitmap image = custom == null ? app.m : custom;
    if (image == null) {
        this.w1.setColor(app.n);
        canvas.drawRect(page, this.w1);
        if (app.l != null) {
            this.x1.setAlpha(185);
            canvas.drawBitmap(app.l, null, page, this.x1);
            this.x1.setAlpha(255);
        }
        Bitmap icon = app.k;
        if (icon != null) {
            float artCx = 0.68f * width;
            float artCy = 0.42f * height;
            float artHalf = 0.46f * height / 2.0f;
            canvas.drawBitmap(icon, null, new RectF(artCx - artHalf, artCy - artHalf, artCx + artHalf, artCy + artHalf), this.x1);
        }
    } else {
        float aspect = width / height;
        boolean wider = (float) image.getWidth() / (float) image.getHeight() > aspect;
        int cropW = !wider ? image.getWidth() : Math.round((float) image.getHeight() * aspect);
        int cropH = !wider ? Math.round((float) image.getWidth() / aspect) : image.getHeight();
        canvas.drawBitmap(image, new Rect((image.getWidth() - cropW) / 2, (image.getHeight() - cropH) / 2, (image.getWidth() + cropW) / 2, (image.getHeight() + cropH) / 2), page, this.x1);
    }
    Paint shade = new Paint(1);
    shade.setShader(new LinearGradient(0.0f, height * (v57 ? 0.25f : 0.15f), 0.0f, height, new int[]{0x08000000, v57 ? 0x92060B10 : 0x88080A0D, v57 ? 0xF2080E14 : 0xEE0B0D10}, new float[]{0.0f, 0.58f, 1.0f}, Shader.TileMode.CLAMP));
    canvas.drawRect(page, shade);
    canvas.restore();
    if (v57) {
        float v57GoT = height - 96.0f;
        float v57RowY = v57GoT - 56.0f;
        this.f8(canvas, app.b, 56.0f, v57RowY - 54.0f, 44.0f, -1, this.A1, Paint.Align.LEFT, 0.65f * width);
        boolean v57Recording = this.t4();
        String[] v57Icons = new String[]{"friends_filled_24", "camera_filled_24", v57Recording ? "stop_circle_filled_24" : "video_camera_filled_24", "headset_casting_filled_24"};
        String[] v57Ids = new String[]{"resume:people", "resume:photo", "resume:rec", "resume:cast"};
        Runnable[] v57Actions = new Runnable[]{new m3(this, 20), new f3(this, 15), new z0(this, 26), new f3(this, 14)};
        for (int k = 0; k < 4; k++) {
            float v57X = (float) k * 70.0f + 84.0f;
            boolean v57Active = k == 2 && v57Recording;
            this.w0(canvas, this.N3, v57Ids[k], new RectF(v57X - 28.0f, v57RowY - 28.0f, v57X + 28.0f, v57RowY + 28.0f), 28.0f, v57Active ? 0xFFD92626 : 0xCC2C3842, v57Active ? 0xFFEF3B3B : 0xE63D4E5B, v57Actions[k]);
            float press = this.T5(this.N3, v57Ids[k]);
            if (v57Active) {
                float stopHalf = press * 9.0f;
                this.z6(canvas, v57X - stopHalf, v57RowY - stopHalf, v57X + stopHalf, v57RowY + stopHalf, 2.5f, -1);
            } else {
                this.M1(canvas, v57Icons[k], v57X, v57RowY, press * 25.0f, -1);
            }
        }
        float v57GoB = v57GoT + 58.0f;
        RectF v57GoRect = new RectF(56.0f, v57GoT, 332.0f, v57GoB);
        this.w0(canvas, this.N3, "resume:go", v57GoRect, 29.0f, this.i, 0xFF1A78F0, new o3(this, app, 2));
        this.f8(canvas, "Resume", v57GoRect.centerX(), v57GoRect.centerY() + 7.5f, 21.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        float v57QuitL = v57GoRect.right + 18.0f;
        RectF v57QuitRect = new RectF(v57QuitL, v57GoT, 276.0f + v57QuitL, v57GoB);
        this.w0(canvas, this.N3, "resume:close", v57QuitRect, 29.0f, 0xD834424C, 0xEE465865, new o3(this, app, 3));
        this.f8(canvas, "Quit", v57QuitRect.centerX(), v57QuitRect.centerY() + 7.5f, 21.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
        return;
    }
    float goT = height - 144.0f;
    float rowY = goT - 96.0f;
    String title = app.b;
    float titleW = width * 0.62f;
    String lastLine;
    float lastLineY;
    Typeface titleFace;
    if (!(this.X4(title, 54.0f, this.A1) > titleW)) {
        lastLine = title;
        lastLineY = rowY - 72.0f;
        titleFace = this.A1;
    } else {
        int split = title.lastIndexOf(32, title.length() * 2 / 3);
        if (split <= 0) {
            lastLine = title;
            lastLineY = rowY - 72.0f;
            titleFace = this.A1;
        } else {
            this.f8(canvas, title.substring(0, split), 68.0f, rowY - 134.0f, 54.0f, -1, this.A1, Paint.Align.LEFT, titleW);
            lastLine = title.substring(split + 1);
            lastLineY = rowY - 70.0f;
            titleFace = this.A1;
        }
    }
    this.f8(canvas, lastLine, 68.0f, lastLineY, 54.0f, -1, titleFace, Paint.Align.LEFT, titleW);
    String[] icons = new String[]{"camera_filled_24", this.t4() ? "stop_circle_filled_24" : "video_camera_filled_24", "headset_casting_filled_24", "friends_filled_24"};
    String[] ids = new String[]{"resume:photo", "resume:rec", "resume:cast", "resume:info"};
    Runnable[] actions = new Runnable[]{new f3(this, 15), new z0(this, 26), new f3(this, 14), new o3(this, app, 4)};
    for (int i = 0; i < 4; i++) {
        float x = (float) i * 88.0f + 102.0f;
        RectF circle = new RectF(x - 34.0f, rowY - 34.0f, x + 34.0f, rowY + 34.0f);
        boolean active = i == 1 && this.t4();
        this.w0(canvas, this.N3, ids[i], circle, 34.0f, active ? 0xFFFF5B5B : 0xD0323438, active ? 0xFFFF7070 : 0xEE50545C, actions[i]);
        this.M1(canvas, icons[i], x, rowY, 34.0f, -1);
    }
    float goB = goT + 80.0f;
    this.R7(canvas, "resume:go", new RectF(68.0f, goT, 468.0f, goB), "Resume", true, new o3(this, app, 0));
    this.w0(canvas, this.N3, "resume:close", new RectF(492.0f, goT, 892.0f, goB), this.C4() ? 40.0f : 8.0f, this.C4() ? 0xD8283943 : 0xD83B3D42, this.C4() ? 0xEE394F5C : 0xEE50535A, new o3(this, app, 1));
    this.f8(canvas, "Quit", 692.0f, goT + 40.0f + 10.0f, 26.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
}
