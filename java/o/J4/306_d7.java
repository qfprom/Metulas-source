// FRAGMENT
// Draws one settings page by its id and returns the y below the last row. Shared by the settings screens of all menu versions.
// pageId: accounts, profile, storage, exp_features, notif_apps, inside, skybox, update, vision, menu_ver, env, apps, perm, wifi, power, theme, display, datetime.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawSettingsPage
public final float d7(Canvas canvas, String pageId, float left, float right, float y) {
    pageId.getClass();
    float y23;
    float f6;
    Runnable action; // one of d4, C3 or r3; all are Runnable
    String hitId;
    String label;
    switch (pageId) {
        case "accounts":
        case "profile": {
            return g1(canvas, left, right, y);
        }
        case "storage": {
            // Storage: usage bar, category and sort menus, multi-select, list of apps or media
            try {
                boolean isV57 = C4();
                boolean flag = this.a1.getInt("theme", 0) == 1;
                StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
                double d1 = (double) statFs.getTotalBytes() / 1000000000.0;
                double d2 = (double) statFs.getAvailableBytes() / 1000000000.0;
                double d3 = Math.max(0.0, d1 - d2);
                ArrayList arrayList = new ArrayList();
                ArrayList arrayList2 = new ArrayList();
                Iterator iterator = this.U3.b.iterator();
                long time = 0L;
                long time2 = 0L;
                while (iterator.hasNext()) {
                    E1 row = (E1) iterator.next();
                    File file = row.a;
                    long time3 = file == null ? 0L : file.length();
                    if (row.b) {
                        time2 += time3;
                        arrayList.add(row);
                    } else {
                        time += time3;
                        arrayList2.add(row);
                    }
                }
                double d4 = (double) time2 / 1000000000.0;
                double d5 = (double) time / 1000000000.0;
                double d6 = d4 + d5;
                double d7 = Math.min(0.22 * d3, 11.0);
                double d8 = Math.max(0.0, d3 - d6 - d7);
                if (isV57) {
                    float y2 = y + 36.0f;
                    f8(canvas, "Device Storage", left, y2, 23.0f, this.f, this.A1, Paint.Align.LEFT, 300.0f);
                    f8(canvas, String.format(Locale.US, "%.0f GB free of %.0f GB", new Object[] {Double.valueOf(d2), Double.valueOf(d1)}), right, y2, 21.0f, this.h, this.z1, Paint.Align.RIGHT, 340.0f);
                } else {
                    f8(canvas, String.format(Locale.US, "%.2f GB free of %.2f GB", new Object[] {Double.valueOf(d2), Double.valueOf(d1)}), left, y + 40.0f, 28.0f, this.f, this.A1, Paint.Align.LEFT, right - left);
                }
                float maxWidth = right - left;
                float y3 = y + 58.0f;
                float f1 = isV57 ? 20.0f : 24.0f;
                float y4 = y3 + f1;
                float radius = f1 / 2.0f;
                z6(canvas, left, y3, right, y4, radius, isV57 ? flag ? 0xFFC5CFD8 : 0xFF2B3B45 : this.m);
                canvas.save();
                Path path = new Path();
                path.addRoundRect(new RectF(left, y3, right, y4), radius, radius, Path.Direction.CW);
                canvas.clipPath(path);
                if (isV57) {
                    float f2 = d1 > 0.0 ? Math.max(12.0f, (float) (d8 / d1) * maxWidth) : 0.0f;
                    float f3 = d1 > 0.0 && d4 > 0.001 ? Math.max(6.0f, (float) (d4 / d1) * maxWidth) : 0.0f;
                    float x = d1 > 0.0 && d5 > 0.001 ? Math.max(6.0f, (float) (d5 / d1) * maxWidth) : 0.0f;
                    this.w1.setColor(0xFFFF6B7A);
                    float x2 = left + f2;
                    canvas.drawRect(left, y3, x2, y4, this.w1);
                    this.w1.setColor(0xFFFF8A3D);
                    float x3 = x2 + f3;
                    canvas.drawRect(x2, y3, x3, y4, this.w1);
                    this.w1.setColor(0xFFF5B83D);
                    canvas.drawRect(x3, y3, x3 + x, y4, this.w1);
                } else {
                    float f4 = d1 > 0.0 ? (float) (d8 / d1) * maxWidth : 0.0f;
                    float f5 = d1 > 0.0 ? (float) (d6 / d1) * maxWidth : 0.0f;
                    float x4 = d1 > 0.0 ? (float) (d7 / d1) * maxWidth : 0.0f;
                    this.w1.setColor(0xFF317CF2);
                    float x5 = left + f4;
                    canvas.drawRect(left, y3, x5, y4, this.w1);
                    this.w1.setColor(0xFF4CD964);
                    float x6 = x5 + f5;
                    canvas.drawRect(x5, y3, x6, y4, this.w1);
                    this.w1.setColor(0xFF8E9299);
                    canvas.drawRect(x6, y3, x6 + x4, y4, this.w1);
                }
                canvas.restore();
                float y5 = y4 + 30.0f;
                int[] ints = isV57 ? new int[] {0xFFFF6B7A, 0xFFFF8A3D, 0xFFF5B83D} : new int[] {0xFF317CF2, 0xFF4CD964, 0xFF8E9299, 0xFF5A5D63};
                String[] items;
                if (isV57) {
                    items = new String[] {"Applications", "Videos", "Images"};
                } else {
                    Locale locale = Locale.US;
                    items = new String[] {String.format(locale, "Apps (%.1f GB)", new Object[] {Double.valueOf(d8)}), String.format(locale, "Media (%.1f GB)", new Object[] {Double.valueOf(d6)}), String.format(locale, "System (%.1f GB)", new Object[] {Double.valueOf(d7)}), String.format(locale, "Free (%.1f GB)", new Object[] {Double.valueOf(d2)})};
                }
                float x7 = left;
                for (int i = 0; i < items.length; i++) {
                    this.w1.setColor(ints[i]);
                    canvas.drawCircle(x7 + 6.0f, y5 - 5.0f, 5.5f, this.w1);
                    x7 = f8(canvas, items[i], x7 + 18.0f, y5, 17.0f, this.h, this.z1, Paint.Align.LEFT, 0.0f) + 32.0f + x7;
                }
                y = y5 + 36.0f;
                String[] items2 = new String[] {"Applications", "Videos", "Images", "Unknown Sources"};
                String[] items3 = new String[] {"Largest to Smallest", "Smallest to Largest", "A-Z", "Newest"};
                int n1 = Math.max(0, Math.min(3, this.a1.getInt("st_cat", 0)));
                int n2 = Math.max(0, Math.min(3, this.a1.getInt("st_sort", 0)));
                float radius2 = isV57 ? 24.0f : 8.0f;
                float y6 = y + 32.0f;
                Paint.Align align = Paint.Align.LEFT;
                f8(canvas, "Manage Storage", left, y6, 23.0f, this.f, this.A1, align, 260.0f);
                float x8 = right - 216.0f;
                float y7 = y + 48.0f;
                RectF rect = new RectF(x8, y, right, y7);
                float x9 = rect.left - 14.0f;
                RectF rect2 = new RectF(x9 - 212.0f, y, x9, y7);
                w0(canvas, this.N3, "st:cat", rect2, radius2, "st_cat".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items2, rect2, 6));
                f8(canvas, items2[n1], rect2.left + 18.0f, rect2.centerY() + 6.5f, 18.5f, this.f, this.A1, align, rect2.width() - 48.0f);
                M1(canvas, "chevron_down_filled_24", rect2.right - 22.0f, rect2.centerY(), 20.0f, this.f);
                w0(canvas, this.N3, "st:sort", rect, radius2, "st_sort".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items3, rect, 7));
                f8(canvas, items3[n2], rect.left + 18.0f, 6.5f + rect.centerY(), 18.5f, this.f, this.A1, align, rect.width() - 48.0f);
                M1(canvas, "chevron_down_filled_24", rect.right - 22.0f, rect.centerY(), 20.0f, this.f);
                y += 66.0f;
                if (!this.B6.isEmpty()) {
                    RectF rect3 = new RectF(left, y, right, y + 58.0f);
                    z6(canvas, rect3.left, rect3.top, rect3.right, rect3.bottom, isV57 ? 24.0f : 8.0f, isV57 ? 0x28FF5A5F : 0x33D9383E);
                    int count = this.B6.size();
                    f8(canvas, count + " selected", rect3.left + 20.0f, rect3.centerY() + 7.0f, 19.0f, this.f, this.A1, align, 200.0f);
                    float x10 = rect3.right;
                    RectF rect4 = new RectF(x10 - 340.0f, rect3.top + 8.0f, x10 - 220.0f, rect3.bottom - 8.0f);
                    w0(canvas, this.N3, "st:selClr", rect4, isV57 ? 21.0f : 8.0f, this.e, this.l, new d4(this, 21));
                    float x11 = rect4.centerX();
                    float y8 = rect4.centerY() + 6.0f;
                    Paint.Align align2 = Paint.Align.CENTER;
                    f8(canvas, "Clear", x11, y8, 17.5f, this.f, this.A1, align2, 0.0f);
                    float x12 = rect3.right;
                    RectF rect5 = new RectF(x12 - 208.0f, rect3.top + 8.0f, x12 - 12.0f, rect3.bottom - 8.0f);
                    w0(canvas, this.N3, "st:selDel", rect5, isV57 ? 21.0f : 8.0f, 0xFFC62828, 0xFFE53935, new b4(this, n1, 3));
                    f8(canvas, n1 != 1 && n1 != 2 ? "Uninstall Selected" : "Delete Selected", rect5.centerX(), rect5.centerY() + 6.0f, 17.5f, -1, this.A1, align2, rect5.width() - 12.0f);
                    y += 70.0f;
                }
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                float radius3 = isV57 ? 20.0f : 8.0f;
                if (n1 != 1 && n1 != 2) {
                    ArrayList arrayList3 = new ArrayList();
                    Iterator iterator2 = this.Z0.l.iterator();
                    while (iterator2.hasNext()) {
                        s objs = (s) iterator2.next();
                        if (!objs.h && (n1 != 3 || objs.f) && (n1 != 0 || !objs.g)) {
                            arrayList3.add(objs);
                        }
                    }
                    Collections.sort(arrayList3, new i4(n2, 1));
                    if (arrayList3.isEmpty()) {
                        f8(canvas, "No installed apps in this category.", left, y + 40.0f, 20.0f, this.h, this.z1, Paint.Align.LEFT, maxWidth);
                        y += 70.0f;
                    }
                    for (int j = 0; j < arrayList3.size(); j++) {
                        s objs2 = (s) arrayList3.get(j);
                        boolean flag2 = this.B6.contains(objs2.a);
                        RectF rect6 = new RectF(left + 4.0f, y + 28.0f, left + 32.0f, 56.0f + y);
                        w0(canvas, this.N3, "st:cb:" + j, rect6, 6.0f, flag2 ? this.i : isV57 ? 0xFF283842 : this.e, this.l, new Y2(this, flag2, objs2, 1));
                        if (flag2) {
                            M1(canvas, "check_alt_filled_24", rect6.centerX(), rect6.centerY(), 18.0f, -1);
                        }
                        f0(canvas, new RectF(left + 52.0f, y + 12.0f, left + 112.0f, 72.0f + y), objs2, radius3, false);
                        long time4 = objs2.i;
                        String text = time4 <= 0L ? "Installed" : Formatter.formatShortFileSize(this.X0, time4);
                        String text2 = objs2.j <= 0L ? "" : simpleDateFormat.format(new Date(objs2.j));
                        if (!text2.isEmpty()) {
                            text = text + " - " + text2;
                        }
                        String text3 = objs2.b;
                        float x13 = left + 132.0f;
                        float y9 = y + 36.0f;
                        int color = this.f;
                        Typeface typeface = this.A1;
                        Paint.Align align3 = Paint.Align.LEFT;
                        float maxWidth2 = maxWidth - 290.0f;
                        f8(canvas, text3, x13, y9, 20.5f, color, typeface, align3, maxWidth2);
                        f8(canvas, text, x13, y + 63.0f, 16.5f, this.h, this.z1, align3, maxWidth2);
                        float x14 = right - 114.0f;
                        float y10 = y + 16.0f;
                        float x15 = right - 62.0f;
                        float y11 = y + 68.0f;
                        RectF rect7 = new RectF(x14, y10, x15, y11);
                        w0(canvas, this.N3, "st:data:" + j, rect7, isV57 ? 26.0f : 8.0f, 0, this.l, new o3(this, objs2, 21));
                        M1(canvas, "storage_filled_24", rect7.centerX(), rect7.centerY(), 24.0f, this.h);
                        RectF rect8 = new RectF(right - 52.0f, y10, right, y11);
                        boolean flag3 = objs2.a.equals(this.X0.getPackageName());
                        boolean flag4 = false;
                        if (!flag3 && !objs2.g) {
                            flag4 = true;
                        }
                        w0(canvas, this.N3, "st:del:" + j, rect8, isV57 ? 26.0f : 8.0f, 0, flag4 ? this.l : 0, flag4 ? new o3(this, objs2, 22) : null);
                        M1(canvas, "trash_filled_24", rect8.centerX(), rect8.centerY(), 24.0f, flag4 ? this.h : 0x44FFFFFF);
                        if (!isV57) {
                            this.w1.setColor(this.k);
                            float y12 = y + 84.0f;
                            canvas.drawRect(left, y12 - 1.0f, right, y12, this.w1);
                        }
                        y += 84.0f;
                    }
                } else {
                    if (n1 == 1) {
                        arrayList2 = arrayList;
                    }
                    ArrayList arrayList4 = new ArrayList(arrayList2);
                    Collections.sort(arrayList4, new i4(n2, 0));
                    if (arrayList4.isEmpty()) {
                        f8(canvas, n1 == 1 ? "No videos stored on this headset." : "No screenshots stored on this headset.", left, y + 40.0f, 20.0f, this.h, this.z1, align, maxWidth);
                        y += 70.0f;
                    }
                    J4 objJ4 = this;
                    for (int k = 0; k < arrayList4.size(); k++) {
                        E1 row2 = (E1) arrayList4.get(k);
                        File file2 = row2.a;
                        if (file2 != null) {
                            String absolutePath = file2.getAbsolutePath();
                            boolean flag5 = objJ4.B6.contains(absolutePath);
                            RectF rect9 = new RectF(left + 4.0f, y + 28.0f, left + 32.0f, y + 56.0f);
                            objJ4.w0(canvas, objJ4.N3, "st:cb:" + k, rect9, 6.0f, flag5 ? objJ4.i : isV57 ? 0xFF283842 : objJ4.e, objJ4.l, new U3(objJ4, flag5, absolutePath, 1));
                            if (flag5) {
                                M1(canvas, "check_alt_filled_24", rect9.centerX(), rect9.centerY(), 18.0f, -1);
                            }
                            RectF rect10 = new RectF(left + 52.0f, y + 12.0f, left + 112.0f, 72.0f + y);
                            Bitmap bitmap = row2.e;
                            if (bitmap != null && !bitmap.isRecycled()) {
                                t1(canvas, rect10, row2.e, radius3);
                            } else {
                                z6(canvas, rect10.left, rect10.top, rect10.right, rect10.bottom, radius3, this.e);
                                M1(canvas, row2.b ? "video_capture_filled_24" : "camera_filled_24", rect10.centerX(), rect10.centerY(), 26.0f, this.h);
                            }
                            String text4 = Formatter.formatShortFileSize(this.X0, file2.length());
                            String name = file2.getName();
                            float x16 = left + 132.0f;
                            float y13 = y + 36.0f;
                            int color2 = this.f;
                            Typeface typeface2 = this.A1;
                            Paint.Align align4 = Paint.Align.LEFT;
                            float maxWidth3 = maxWidth - 270.0f;
                            f8(canvas, name, x16, y13, 20.0f, color2, typeface2, align4, maxWidth3);
                            String text5 = simpleDateFormat.format(new Date(row2.c));
                            f8(canvas, text4 + " - " + text5, x16, y + 63.0f, 16.5f, this.h, this.z1, align4, maxWidth3);
                            RectF rect11 = new RectF(right - 52.0f, y + 16.0f, right, y + 68.0f);
                            w0(canvas, this.N3, "st:mdel:" + k, rect11, isV57 ? 26.0f : 8.0f, 0, this.l, new w3(this, file2, 14));
                            M1(canvas, "trash_filled_24", rect11.centerX(), rect11.centerY(), 24.0f, this.h);
                            if (!isV57) {
                                this.w1.setColor(this.k);
                                float y14 = y + 84.0f;
                                canvas.drawRect(left, y14 - 1.0f, right, y14, this.w1);
                            }
                            y += 84.0f;
                            objJ4 = this;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return y + 18.0f;
        }
        case "exp_features": {
            // Experimental features
            boolean isV572 = C4();
            float radius4 = (float) (isV572 ? 14 : 6) * 2.0f;
            RectF rect12 = new RectF(left, y + 4.0f, right, y + 92.0f);
            z6(canvas, rect12.left, rect12.top, rect12.right, rect12.bottom, radius4, isV572 ? this.a1.getInt("theme", 0) == 1 ? 0xFFC5CFD8 : 0xFF15222A : this.e);
            M1(canvas, "info_filled_24", rect12.left + 34.0f, rect12.centerY(), 26.0f, this.h);
            v8(canvas, "Keep in mind experimental features may stop working at any time. Please enable these features with caution as they may increase your risk of unexpected behavior.", rect12.left + 64.0f, rect12.top + 36.0f, rect12.width() - 88.0f, 17.5f, this.h, 24.0f);
            float y15 = rect12.bottom + 20.0f;
            float y16 = y6(canvas, y15, left, right, "Reset Experimental Features", "All feature settings will reset to default", 290.0f);
            M5(canvas, "exp:resetAll", right, y15, "Reset All to Default", new d4(this, 29));
            f8(canvas, "Experimental Features", left, y16 + 40.0f, 21.0f, this.f, this.A1, Paint.Align.LEFT, right - left);
            float y17 = y16 + 58.0f;
            boolean directTouch = this.a1.getBoolean("direct_touch", true);
            float y18 = y6(canvas, y17, left, right, "Direct Touch (Tablet Mode)", "Physically touch buttons, scroll lists, and type with your fingers in Near view", 140.0f);
            Y7(canvas, "exp:dt", right, y17, directTouch, new h4(5, this, directTouch));
            boolean freeTeleport = this.a1.getBoolean("free_teleport", true);
            float y19 = y6(canvas, y18, left, right, "Free-Form Home Teleportation", "Push the thumbstick forward in Home to aim a teleport arc anywhere on the floor", 140.0f);
            Y7(canvas, "exp:tp", right, y18, freeTeleport, new h4(6, this, freeTeleport));
            boolean autoConnections = this.a1.getBoolean("auto_connections", true);
            float y20 = y6(canvas, y19, left, right, "Auto-Open Connections Panel", "Automatically open the Connections side panel next to Horizon Feed on boot in v57", 140.0f);
            Y7(canvas, "exp:ac", right, y19, autoConnections, new h4(8, this, autoConnections));
            boolean boundarylessMr = this.a1.getBoolean("boundaryless_mr", true);
            float y21 = y6(canvas, y20, left, right, "Boundaryless Mixed Reality", "Automatically disable boundary alerts in passthrough & mixed-reality apps", 140.0f);
            Y7(canvas, "exp:mr", right, y20, boundarylessMr, new h4(9, this, boundarylessMr));
            boolean fastHandTracking = this.a1.getBoolean("fast_hand_tracking", true);
            float y22 = y6(canvas, y21, left, right, "Fast Motion Hand Tracking (2.2)", "Lower tracking latency for quick gestures and direct touch typing", 140.0f);
            Y7(canvas, "exp:fh", right, y21, fastHandTracking, new h4(10, this, fastHandTracking));
            boolean ptHandOutline = this.a1.getBoolean("pt_hand_outline", true);
            y23 = y6(canvas, y22, left, right, "Show Hand Outline in Passthrough", "Show a subtle silhouette around your hands when reaching over menus in Passthrough", 140.0f);
            Y7(canvas, "exp:ptho", right, y22, ptHandOutline, new h4(11, this, ptHandOutline));
            f6 = y6(canvas, y23, left, right, "Quest Link / Air Link", "Access PC VR apps from your computer wirelessly", 260.0f);
            action = new r3(this, 13);
            hitId = "exp:airlink";
            label = "Open Air Link";
            break;
        }
        case "notif_apps": {
            // Apps that sent notifications
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            Iterator iterator3 = NotifListener.b.iterator();
            while (iterator3.hasNext()) {
                StatusBarNotification statusBarNotification = (StatusBarNotification) iterator3.next();
                Integer integer = (Integer) linkedHashMap.get(statusBarNotification.getPackageName());
                linkedHashMap.put(statusBarNotification.getPackageName(), Integer.valueOf(integer == null ? 1 : integer.intValue() + 1));
            }
            if (linkedHashMap.isEmpty()) {
                return v8(canvas, "Apps will show up here when you first receive notifications from them on your headset.", left, y + 40.0f, right - left, 22.0f, this.h, 32.0f);
            }
            Iterator iterator4 = linkedHashMap.entrySet().iterator();
            while (iterator4.hasNext()) {
                Map.Entry entry = (Map.Entry) iterator4.next();
                y = y6(canvas, y, left, right, h0((String) entry.getKey()), String.valueOf(entry.getValue()).concat(((Integer) entry.getValue()).intValue() == 1 ? " notification" : " notifications"), 0.0f);
            }
            return y;
        }
        case "inside": {
            // Games that open inside Metulas
            float maxWidth4 = right - left;
            float y24 = v8(canvas, "VR games open inside Metulas, with the menu, field of view and world scale in them. The games aren't changed, and have their own saves there. Switch one off to open it normally, as its own app. Games that check that they are the original always do.", left, y + 34.0f, maxWidth4, 21.0f, this.h, 28.0f) + 18.0f;
            Iterator iterator5 = this.Z0.l.iterator();
            int n3 = 0;
            while (iterator5.hasNext()) {
                s objs3 = (s) iterator5.next();
                int n4 = i4(objs3);
                if (n4 >= 0) {
                    n3++;
                    String text6 = f1.w(this.X0, objs3.a);
                    boolean on = text6 == null;
                    float f7 = y6(canvas, y24, left, right, objs3.b, n4 == 1 ? "Has an old Metulas menu built in" : on ? "Opens inside Metulas" : "checks".equals(text6) ? "Opens normally: it checks that it's the original" : "asks".equals(text6) ? "Opens normally: it asks Meta whether you have it" : "unfit".equals(text6) ? "Opens normally: it can't run inside Metulas" : "Opens normally", n4 == 1 ? 260.0f : 120.0f);
                    if (n4 == 1) {
                        M5(canvas, a.m("in:restore:", objs3.a), right, y24, "Restore original", new o3(this, objs3, 24));
                        y24 = f7;
                    } else if (!"checks".equals(text6) && !"unfit".equals(text6)) {
                        Y7(canvas, a.m("in:", objs3.a), right, y24, on, new Y2(this, on, objs3, 2));
                        y24 = f7;
                    } else {
                        y24 = f7;
                    }
                }
            }
            if (n3 != 0) {
                return y24;
            }
            return v8(canvas, "No VR games are installed yet.", left, y24 + 26.0f, maxWidth4, 22.0f, this.f, 30.0f);
        }
        case "skybox": {
            // Custom skybox (8 tiles)
            float radius5 = (float) (C4() ? 14 : 8) * 2.0f;
            float maxWidth5 = right - left;
            f8(canvas, "Custom Skyboxes (v54\u2013v57) replace the outer sky backdrop of your Home environment with preset horizons or your own panoramic image.", left, y + 32.0f, 19.5f, this.h, this.z1, Paint.Align.LEFT, maxWidth5);
            float y25 = y + 58.0f;
            int n5 = a.b(this.a1, "skybox_idx", 0, 7, 0);
            String[] items4 = new String[] {"Environment Default", "Twilight Aurora", "Deep Space Nebula", "Golden Sunset", "Alpine Dawn", "Cyber Horizon", "Starry Night", "Custom Panorama"};
            int[][] table = new int[][] {new int[] {0xFF283A47, 0xFF141E26}, new int[] {0xFF163D5E, 0xFF4BE0A8}, new int[] {0xFF1C1048, 0xFF8C2DA8}, new int[] {0xFF5C2359, 0xFFFF8F3F}, new int[] {0xFF2C5E9E, 0xFFF5B88E}, new int[] {0xFF1B1045, 0xFF12B8D6}, new int[] {0xFF0A1428, 0xFF1E3254}, new int[] {0xFF2D3C45, 0xFF18262F}};
            float x17 = (maxWidth5 - 36.0f) / 3.0f;
            for (int m = 0; m < 8; m++) {
                float x18 = a.l(x17, 18.0f, (float) (m % 3), left);
                float y26 = (float) (m / 3) * 184.0f + y25;
                RectF rect13 = new RectF(x18, y26, x18 + x17, 166.0f + y26);
                boolean flag6 = n5 == m;
                if (m == 7) {
                    File file3 = new File(this.X0.getFilesDir(), "skybox_custom.jpg");
                    w0(canvas, this.N3, a.f("sky:", m), rect13, radius5, this.e, this.l, new w3(this, file3, 15));
                    if (file3.isFile()) {
                        Bitmap bitmap2 = x0(file3);
                        if (bitmap2 != null) {
                            t1(canvas, new RectF(rect13.left, rect13.top, rect13.right, rect13.bottom - 44.0f), bitmap2, radius5);
                        }
                    } else {
                        M1(canvas, "view_gallery_filled_24", rect13.centerX(), rect13.centerY() - 18.0f, 36.0f, this.h);
                    }
                } else {
                    w0(canvas, this.N3, a.f("sky:", m), rect13, radius5, this.e, this.l, new h(this, m, items4, 10));
                    RectF rect14 = new RectF(rect13.left + 8.0f, rect13.top + 8.0f, rect13.right - 8.0f, rect13.bottom - 46.0f);
                    this.w1.setColor(-1);
                    float left2 = rect14.left;
                    int[] ints2 = table[m];
                    this.w1.setShader(new LinearGradient(left2, rect14.top, left2, rect14.bottom, ints2[0], ints2[1], Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(rect14, 20.0f, 20.0f, this.w1);
                    this.w1.setShader(null);
                }
                if (flag6) {
                    C5(canvas, rect13, radius5, this.j, 3.2f);
                }
                f8(canvas, items4[m], rect13.left + 14.0f, rect13.bottom - 16.0f, 18.0f, this.f, flag6 ? this.A1 : this.z1, Paint.Align.LEFT, x17 - 44.0f);
                if (flag6) {
                    M1(canvas, "check_box_circle_filled_24", rect13.right - 22.0f, rect13.bottom - 22.0f, 20.0f, this.j);
                }
            }
            y23 = a.a((float) 3, 184.0f, 14.0f, y25);
            f6 = y6(canvas, y23, left, right, "Import Panoramic Skybox", "Pick the latest photo from Pictures, Downloads, or Oculus Screenshots as your custom skybox", 280.0f);
            action = new d4(this, 28);
            label = "Import Latest";
            hitId = "sky:import";
            break;
        }
        case "update": {
            // Software update
            return J2(canvas, left, right, y);
        }
        case "vision": {
            // Accessibility: vision
            int n6 = a.b(this.a1, "color_filter", 0, 4, 0);
            f8(canvas, "Color Correction Preview", left, y + 32.0f, 20.0f, this.h, this.A1, Paint.Align.LEFT, 0.0f);
            float y27 = y + 46.0f;
            int[] ints3 = new int[] {0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF43A047, 0xFF00ACC1, 0xFF1E88E5, 0xFF8E24AA};
            float f8 = (right - left) / (float) 7;
            Path path2 = a.d(canvas);
            float y28 = 54.0f + y27;
            path2.addRoundRect(new RectF(left, y27, right, y28), 10.0f, 10.0f, Path.Direction.CW);
            canvas.clipPath(path2);
            int n7 = 0;
            while (n7 < 7) {
                int n8 = ints3[n7];
                float f9 = (float) (n8 >> 16 & 255) / 255.0f;
                float f10 = (float) (n8 >> 8 & 255) / 255.0f;
                float f11 = (float) (n8 & 255) / 255.0f;
                float f12;
                float f13;
                if (n6 == 1) {
                    f12 = 0.28f * f10 + 0.72f * f9;
                    f13 = f10 * 0.72f + 0.28f * f9;
                    f11 = f11 * 0.92f + f9 * 0.08f;
                } else if (n6 == 2) {
                    f12 = 0.44f * f10 + 0.56f * f9;
                    f13 = 0.58f * f10 + f9 * 0.42f;
                    f11 = f11 * 0.94f + f10 * 0.06f;
                } else if (n6 == 3) {
                    f12 = f9 * 0.95f + 0.05f * f10;
                    f13 = 0.44f * f11 + 0.56f * f10;
                    f11 = f11 * 0.52f + f10 * 0.48f;
                } else if (n6 == 4) {
                    f12 = f9 * 0.8f;
                    f13 = f10 * 0.76f;
                    f11 *= 0.64f;
                } else {
                    f12 = f9;
                    f13 = f10;
                }
                this.w1.setColor(Math.min(255, Math.round(f11 * 255.0f)) | (Math.min(255, Math.round(f12 * 255.0f)) << 16 | 0xFF000000 | Math.min(255, Math.round(f13 * 255.0f)) << 8));
                int n9 = n7 + 1;
                canvas.drawRect((float) n7 * f8 + left, y27, a.a((float) n9, f8, left, 1.0f), y28, this.w1);
                n7 = n9;
            }
            canvas.restore();
            float y29 = y28 + 14.0f;
            String[] items5 = new String[] {"Off", "Deuteranomaly (Red-Green)", "Protanomaly (Red-Green)", "Tritanomaly (Blue-Yellow)", "Low Glare"};
            float y30 = y6(canvas, y29, left, right, "Color Correction", "Adjust display colors to help distinguish red-green or blue-yellow tones", 340.0f);
            RectF rect15 = new RectF(right - Math.max(230.0f, X4(items5[n6], 20.0f, this.A1) + 64.0f), y29 + 22.0f, right, y29 + 74.0f);
            w0(canvas, this.N3, "vis:cf", rect15, C4() ? rect15.height() / 2.0f : 8.0f, "color_filter".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items5, rect15, 2));
            Paint.Align align5 = Paint.Align.LEFT;
            f8(canvas, items5[n6], rect15.left + 16.0f, rect15.centerY() + 7.0f, 20.0f, this.f, this.A1, align5, rect15.width() - 48.0f);
            M1(canvas, "chevron_down_filled_24", rect15.right - 22.0f, rect15.centerY(), 22.0f, this.f);
            String[] items6 = new String[] {"Small", "Medium (Default)", "Large", "Extra Large", "Largest"};
            int n10 = a.b(this.a1, "text_size", 1, 4, 0);
            float y31 = y6(canvas, y30, left, right, "Text Size", "Change the text size for the universal menu and supported Meta Quest apps", 320.0f);
            RectF rect16 = new RectF(right - Math.max(210.0f, X4(items6[n10], 21.0f, this.A1) + 66.0f), y30 + 22.0f, right, y30 + 74.0f);
            w0(canvas, this.N3, "vis:ts", rect16, C4() ? rect16.height() / 2.0f : 8.0f, "text_size".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items6, rect16, 3));
            f8(canvas, items6[n10], rect16.left + 16.0f, rect16.centerY() + 7.0f, 21.0f, this.f, this.A1, align5, rect16.width() - 48.0f);
            M1(canvas, "chevron_down_filled_24", rect16.right - 22.0f, rect16.centerY(), 22.0f, this.f);
            boolean boldText = this.a1.getBoolean("bold_text", false);
            float y32 = y6(canvas, y31, left, right, "Bold Text", "Make text in the menus heavier and easier to read", 140.0f);
            Y7(canvas, "vis:bold", right, y31, boldText, new T2(27, this, boldText));
            boolean highContrast = this.a1.getBoolean("high_contrast", false);
            float y33 = y6(canvas, y32, left, right, "High Contrast", "Increase text, button, and divider contrast across menus", 140.0f);
            Y7(canvas, "vis:hc", right, y32, highContrast, new T2(28, this, highContrast));
            boolean screenReader = this.a1.getBoolean("screen_reader", false);
            float y34 = y6(canvas, y33, left, right, "Screen Reader", "Speak notifications, menus, and actions aloud using text-to-speech", 140.0f);
            Y7(canvas, "vis:sr", right, y33, screenReader, new T2(29, this, screenReader));
            String[] items7 = new String[] {"Slow", "Normal", "Fast"};
            int n11 = a.b(this.a1, "sr_speed", 1, 2, 0);
            canvas.saveLayerAlpha(left - 16.0f, y34, right + 16.0f, y34 + 104.0f, screenReader ? 255 : 98);
            float y35 = y6(canvas, y34, left, right, "Screen Reader Speed", "Choose how fast the screen reader speaks", 280.0f);
            RectF rect17 = new RectF(right - Math.max(180.0f, X4(items7[n11], 21.0f, this.A1) + 64.0f), y34 + 22.0f, right, y34 + 74.0f);
            if (screenReader) {
                w0(canvas, this.N3, "vis:spd", rect17, C4() ? rect17.height() / 2.0f : 8.0f, "sr_speed".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items7, rect17, 4));
            } else {
                z6(canvas, rect17.left, rect17.top, rect17.right, rect17.bottom, C4() ? rect17.height() / 2.0f : 8.0f, this.e);
            }
            f8(canvas, items7[n11], rect17.left + 16.0f, rect17.centerY() + 7.0f, 21.0f, this.f, this.A1, align5, rect17.width() - 48.0f);
            M1(canvas, "chevron_down_filled_24", rect17.right - 22.0f, rect17.centerY(), 22.0f, this.f);
            canvas.restore();
            boolean night = this.a1.getBoolean("night", false);
            y23 = y6(canvas, y35, left, right, "Night Display", "Change your display to warmer colors, which may be easier on your eyes", 140.0f);
            Y7(canvas, "vis:night", right, y35, night, new T2(21, this, night));
            f6 = y6(canvas, y23, left, right, "System Accessibility", "Open the headset's Android accessibility settings", 260.0f);
            action = new d4(this, 13);
            hitId = "vis:sys";
            label = "Open";
            break;
        }
        case "menu_ver": {
            // Menu version (cards from J4.M9 in the order J4.N9)
            float maxWidth6 = right - left;
            f8(canvas, "Switch between authentic Meta Quest firmware UI versions \u2014 applies live to Home and to the menu in games", left, y + 34.0f, 21.0f, this.h, this.z1, Paint.Align.LEFT, maxWidth6);
            float y36 = y + 66.0f;
            int n12 = this.r;
            float x19 = (maxWidth6 - (float) 3 * 14.0f) / (float) 4;
            for (int i2 = 0; i2 < J4.N9.length; i2++) {
                z4 objz4 = J4.M9[J4.N9[i2]];
                float x20 = a.l(x19, 14.0f, (float) (i2 % 4), left);
                float y37 = (float) (i2 / 4) * 270.0f + y36;
                RectF rect18 = new RectF(x20, y37, x20 + x19, 256.0f + y37);
                int index = objz4.a;
                d2(canvas, rect18, objz4, n12 == index, a.f("mver:", index), new W3(this, objz4, 2));
            }
            float y38 = a.a((float) 2, 270.0f, 4.0f, y36);
            RectF rect19 = new RectF(left, y38, right, y38 + 92.0f);
            z6(canvas, rect19.left, rect19.top, rect19.right, rect19.bottom, (float) (C4() ? 14 : 6) * 2.0f, this.e);
            M1(canvas, "info_filled_24", rect19.left + 38.0f, rect19.centerY(), 28.0f, this.j);
            v8(canvas, "v57 mode loads genuine Quest 2 v57 firmware files (OptimisticText typography, Theme.Qds colors, v57 icons, and VrShell/SystemUX audio) and stays synced with the in-game patched menu.", rect19.left + 70.0f, rect19.top + 36.0f, rect19.width() - 94.0f, 19.0f, this.h, 26.0f);
            return y38 + 108.0f;
        }
        case "env": {
            // Virtual environment
            return C1(canvas, left, right, y);
        }
        case "apps": {
            // Installed apps
            float y39 = y6(canvas, y, left, right, "Refresh", "Look for newly installed apps", 330.0f);
            M5(canvas, "set:refresh", right, y, "Refresh", new d4(this, 23));
            List list = this.Z0.l;
            int n13 = 0;
            while (n13 < list.size()) {
                s objs4 = (s) list.get(n13);
                Bitmap bitmap3 = objs4.k;
                if (bitmap3 != null) {
                    canvas.drawBitmap(bitmap3, null, new RectF(left, y39 + 20.0f, 56.0f + left, 76.0f + y39), this.x1);
                }
                float x21 = 76.0f + left;
                Paint.Align align6 = Paint.Align.LEFT;
                float maxWidth7 = right - left - 420.0f;
                f8(canvas, objs4.b, x21, 44.0f + y39, 26.0f, this.f, this.z1, align6, maxWidth7);
                f8(canvas, objs4.f ? a.h(objs4.a, " \u00b7 Unknown Sources") : objs4.a, x21, y39 + 76.0f, 19.0f, this.h, this.z1, align6, maxWidth7);
                this.w1.setColor(this.k);
                float y40 = y39 + 96.0f;
                canvas.drawRect(left, y39 + 95.0f, right, y40, this.w1);
                M5(canvas, a.m("appinfo:", objs4.a), right, y39, "App Info", new o3(this, objs4, 23));
                n13++;
                y39 = y40;
            }
            return y39;
        }
        case "perm": {
            // Permissions
            float y41 = y6(canvas, y, left, right, "Usage Access", "Come back when you close an app, and open Metulas with the Meta button", 330.0f);
            M5(canvas, "sec:usage", right, y, ReturnService.b(this.X0) ? "Allowed" : "Allow", new z0(this, 7));
            float y42 = y6(canvas, y41, left, right, "All Files Access", "Save and show photos and videos in the Oculus folders", 330.0f);
            M5(canvas, "sec:files", right, y41, o0.a() ? "Allowed" : "Allow", new r3(this, 23));
            float y43 = y6(canvas, y42, left, right, "Display Over Other Apps", "Start Metulas when the headset turns on", 330.0f);
            M5(canvas, "sec:overlay", right, y42, y0() ? "Allowed" : "Allow", new d4(this, 25));
            y23 = y6(canvas, y43, left, right, "Notification Access", NotifListener.a(this.X0) ? "Show your headset's notifications in Metulas" : "Restricted on Android? Tap App Info \u2192 \u22ee \u2192 Allow restricted settings first", 450.0f);
            if (!NotifListener.a(this.X0)) {
                M5(canvas, "sec:notifInfo", right - (X4("Allow", 23.0f, this.A1) + 48.0f) - 12.0f, y43, "App Info", new z0(this, 9));
            }
            M5(canvas, "sec:notif", right, y43, NotifListener.a(this.X0) ? "Allowed" : "Allow", new z0(this, 8));
            f6 = y6(canvas, y23, left, right, "Modify System Settings", "Control the headset's real screen brightness from Quick Settings", 330.0f);
            label = Settings.System.canWrite(this.X0) ? "Allowed" : "Allow";
            action = new d4(this, 27);
            hitId = "sec:write";
            break;
        }
        case "wifi": {
            // Wi-Fi
            float y44 = y6(canvas, y, left, right, "Wi-Fi", q8() ? a.m("Connected to ", r8()) : "Not connected", 340.0f);
            M5(canvas, "wifi:panel", right, y, "Switch / Toggle", new d4(this, 19));
            float y45 = y6(canvas, y44, left, right, "IP Address", l4(), 0.0f);
            float y46 = y6(canvas, y45, left, right, "Nearby Networks", this.z6.isEmpty() ? "Tap Scan to find networks" : a.e(this.z6.size(), " networks found"), 340.0f);
            M5(canvas, "wifi:scan", right, y45, "Scan", new d4(this, 20));
            List list2 = this.z6;
            int index2 = 0;
            while (index2 < Math.min(12, list2.size())) {
                ScanResult scanResult = (ScanResult) list2.get(index2);
                String capabilities = scanResult.capabilities;
                String text7 = capabilities != null && (capabilities.contains("WPA") || scanResult.capabilities.contains("WEP")) ? "Secured" : "Open";
                int n14 = WifiManager.calculateSignalLevel(scanResult.level, 4);
                float f14 = y6(canvas, y46, left, right, scanResult.SSID, text7 + " \u00b7 Signal " + (n14 + 1) + "/4", 300.0f);
                M5(canvas, a.f("wifi:net:", index2), right, y46, "Connect", new i(this, scanResult, text7, 14));
                index2++;
                y46 = f14;
            }
            return y46;
        }
        case "power": {
            // Power
            boolean autoWake = this.a1.getBoolean("auto_wake", true);
            float y47 = y6(canvas, y, left, right, "Auto-Wake Headset", "Automatically wake your headset when you put it on", 140.0f);
            Y7(canvas, "pwr:wake", right, y, autoWake, new h4(7, this, autoWake));
            String[] items8 = new String[] {"15 seconds", "1 minute", "3 minutes", "15 minutes", "4 hours"};
            int n15 = a.b(this.a1, "auto_sleep", 1, 4, 0);
            float y48 = y6(canvas, y47, left, right, "Auto-Sleep Headset", "Choose how long before your headset enters sleep mode when not in use", 320.0f);
            RectF rect20 = new RectF(right - Math.max(210.0f, X4(items8[n15], 22.0f, this.A1) + 70.0f), y47 + 22.0f, right, y47 + 74.0f);
            w0(canvas, this.N3, "pwr:sleep", rect20, C4() ? rect20.height() / 2.0f : 8.0f, "auto_sleep".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items8, rect20, 8));
            f8(canvas, items8[n15], rect20.left + 18.0f, rect20.centerY() + 7.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, rect20.width() - 52.0f);
            M1(canvas, "chevron_down_filled_24", rect20.right - 22.0f, rect20.centerY(), 22.0f, this.f);
            float y49 = y6(canvas, y48, left, right, "Power Off", "Turn off or restart the headset", 260.0f);
            M5(canvas, "pwr:off", right, y48, "Power Off", new H3(this, 16));
            float y50 = y6(canvas, y49, left, right, "Redo Setup", "Account, permissions, menu version and the headset's own setup", 260.0f);
            M5(canvas, "pwr:redo", right, y49, "Start", new H3(this, 17));
            boolean boot = this.a1.getBoolean("boot", true);
            float y51 = y6(canvas, y50, left, right, "Startup Screen", "Show the Oculus boot screen when Metulas opens", 140.0f);
            Y7(canvas, "pwr:boot", right, y50, boot, new h4(12, this, boot));
            boolean on2 = S5("$autostart", "0");
            float y52 = y6(canvas, y51, left, right, "Start When the Headset Turns On", "Open Metulas after the headset boots", 140.0f);
            Y7(canvas, "pwr:as", right, y51, on2, new T2(26, this, on2));
            y23 = y6(canvas, y52, left, right, "Reset View", "Bring the menu back in front of you", 260.0f);
            M5(canvas, "pwr:rec", right, y52, "Reset", new d4(this, 11));
            f6 = y6(canvas, y23, left, right, "Exit Metulas", "Return to the headset's current home", 260.0f);
            action = new C3(this, 13);
            hitId = "pwr:exit";
            label = "Exit";
            break;
        }
        case "theme": {
            // Dark (0) or light (1) theme
            float maxWidth8 = right - left;
            f8(canvas, "Change the appearance of system features and Meta Quest apps", left, y + 36.0f, 22.0f, this.h, this.z1, Paint.Align.LEFT, maxWidth8);
            float y53 = y + 66.0f;
            int theme = this.a1.getInt("theme", 0);
            float f15 = (maxWidth8 - 28.0f) / 2.0f;
            for (int i3 = 0; i3 < 2; i3++) {
                boolean flag7 = i3 == 1;
                boolean flag8 = theme == i3;
                float x22 = a.l(f15, 28.0f, (float) i3, left);
                float x23 = x22 + f15;
                float y54 = 250.0f + y53;
                RectF rect21 = new RectF(x22, y53, x23, y54);
                float radius6 = (float) (C4() ? 14 : 8) * 2.0f;
                w0(canvas, this.N3, a.f("thm:", i3), rect21, radius6, this.e, this.l, new b4(this, i3, 2));
                if (flag8) {
                    C5(canvas, rect21, radius6, this.i, 3.5f);
                }
                RectF rect22 = new RectF(x22 + 16.0f, y53 + 16.0f, x23 - 16.0f, y54 - 68.0f);
                float radius7 = (float) (C4() ? 10 : 6) * 2.0f;
                int color3 = C4() ? flag7 ? 0xFFD9E0E7 : 0xFF1C2B33 : flag7 ? 0xFFDADDE2 : 0xFF1D1F24;
                int color4 = C4() ? flag7 ? 0xFFCED7DF : 0xFF15222A : flag7 ? 0xFFE8EAEE : 0xFF282B31;
                z6(canvas, rect22.left, rect22.top, rect22.right, rect22.bottom, radius7, color3);
                float x24 = rect22.left;
                z6(canvas, x24, rect22.top, rect22.width() * 0.3f + x24, rect22.bottom, radius7, color4);
                float x25 = rect22.left;
                z6(canvas, x25 + 10.0f, rect22.top + 22.0f, rect22.width() * 0.3f + x25 - 10.0f, rect22.top + 42.0f, C4() ? 10.0f : 6.0f, C4() ? flag7 ? 0xFFB8C4CE : 0xFF2E3E48 : 0xFF1C6CF0);
                float x26 = rect22.left;
                z6(canvas, x26 + 10.0f, rect22.top + 52.0f, rect22.width() * 0.24f + x26, rect22.top + 64.0f, 6.0f, flag7 ? 0xFFB8BDC7 : 0xFF474C57);
                float x27 = rect22.left;
                z6(canvas, x27 + 10.0f, rect22.top + 74.0f, rect22.width() * 0.22f + x27, rect22.top + 86.0f, 6.0f, flag7 ? 0xFFB8BDC7 : 0xFF474C57);
                float x28 = rect22.width() * 0.36f + rect22.left;
                float f16 = (rect22.right - x28 - 24.0f) / 2.0f;
                int color5 = C4() ? flag7 ? 0xFFE9EEF2 : 0xFF2B3B45 : flag7 ? 0xFFF4F5F7 : 0xFF363A43;
                float radius8 = C4() ? 16.0f : 8.0f;
                float y55 = rect22.top;
                float x29 = x28 + f16;
                z6(canvas, x28, y55 + 22.0f, x29, y55 + 82.0f, radius8, color5);
                float y56 = rect22.top;
                z6(canvas, x29 + 12.0f, y56 + 22.0f, rect22.right - 12.0f, y56 + 82.0f, radius8, color5);
                z6(canvas, x28, rect22.top + 94.0f, rect22.right - 12.0f, rect22.bottom - 16.0f, radius8, color5);
                f8(canvas, flag7 ? "Light" : "Dark", x22 + 22.0f, y54 - 24.0f, 24.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
                float x30 = x23 - 34.0f;
                float y57 = y54 - 32.0f;
                Paint paint = this.w1;
                if (flag8) {
                    paint.setColor(this.i);
                    canvas.drawCircle(x30, y57, 15.0f, this.w1);
                    M1(canvas, "check_alt_filled_24", x30, y57, 18.0f, -1);
                } else {
                    paint.setStyle(Paint.Style.STROKE);
                    this.w1.setStrokeWidth(2.4f);
                    this.w1.setColor(this.h);
                    canvas.drawCircle(x30, y57, 14.0f, this.w1);
                    this.w1.setStyle(Paint.Style.FILL);
                }
            }
            return y53 + 250.0f + 24.0f;
        }
        case "display": {
            // Display
            float y58 = W6(canvas, "disp:fov", W6(canvas, "disp:ws", W6(canvas, "disp:br", y, left, right, "Brightness", "brightness"), left, right, "World Scale", "world_scale"), left, right, "Field of View", "fov");
            boolean night2 = this.a1.getBoolean("night", false);
            float y59 = y6(canvas, y58, left, right, "Night Display", "Change your display to warmer colors, which may be easier on your eyes", 140.0f);
            Y7(canvas, "disp:night", right, y58, night2, new T2(21, this, night2));
            boolean on3 = this.a1.getInt("refresh_rate", 0) == 4;
            float y60 = y6(canvas, y59, left, right, "120 Hz Refresh Rate", "Increase your display refresh rate to 120 Hz when requested by supported apps. This may affect battery usage, headset temperature, and the visual quality of some system features.", 140.0f);
            Y7(canvas, "disp:120", right, y59, on3, new h4(0, this, on3));
            String[] items9 = new String[] {"Auto (90 Hz)", "72 Hz", "80 Hz", "90 Hz", "120 Hz"};
            int n16 = a.b(this.a1, "refresh_rate", 0, 4, 0);
            float y61 = y6(canvas, y60, left, right, "Display Refresh Rate", a.g("Manually set headset display refresh rate (Active now: ", Math.round(this.K4), " Hz)"), 320.0f);
            RectF rect23 = new RectF(right - Math.max(210.0f, X4(items9[n16], 22.0f, this.A1) + 70.0f), y60 + 22.0f, right, y60 + 74.0f);
            w0(canvas, this.N3, "disp:rr", rect23, C4() ? rect23.height() / 2.0f : 8.0f, "refresh_rate".equals(this.e2) ? this.l : this.e, this.l, new P3(this, items9, rect23, 5));
            f8(canvas, items9[n16], rect23.left + 18.0f, rect23.centerY() + 7.0f, 22.0f, this.f, this.A1, Paint.Align.LEFT, rect23.width() - 52.0f);
            M1(canvas, "chevron_down_filled_24", rect23.right - 22.0f, rect23.centerY(), 22.0f, this.f);
            boolean highContrast2 = this.a1.getBoolean("high_contrast", false);
            y23 = y6(canvas, y61, left, right, "Contrast", "Increase text, button, and divider contrast across menus", 140.0f);
            Y7(canvas, "disp:hc", right, y61, highContrast2, new T2(28, this, highContrast2));
            f6 = y6(canvas, y23, left, right, "System Display Settings", "Open the headset's Android display & sleep timeout settings", 260.0f);
            action = new d4(this, 24);
            label = "Open";
            hitId = "disp:sys";
            break;
        }
        case "datetime": {
            // Date and time
            int color6 = this.a1.getInt("theme", 0) == 1 ? 0xFF024ABE : 0xFF4F9BFC;
            boolean autoTime = this.a1.getBoolean("auto_time", true);
            boolean autoZone = this.a1.getBoolean("auto_zone", true);
            boolean auto24hour = this.a1.getBoolean("auto_24hour", true);
            float y62 = y6(canvas, y, left, right, "Use network-provided time", null, 140.0f);
            Y7(canvas, "dt:auto", right, y, autoTime, new h4(1, this, autoTime));
            float x31 = left - 12.0f;
            float x32 = right + 12.0f;
            RectF rect24 = new RectF(x31, y62 + 4.0f, x32, y62 + 92.0f);
            if (autoTime) {
                i6(this.N3, "dt:openDateDis", rect24, new d4(this, 15));
            } else {
                w0(canvas, this.N3, "dt:openDate", rect24, 8.0f, 0, this.l, new d4(this, 14));
            }
            float x33 = left - 16.0f;
            float x34 = right + 16.0f;
            canvas.saveLayerAlpha(x33, y62, x34, y62 + 104.0f, autoTime ? 98 : 255);
            float y63 = y6(canvas, y62, left, right, "Date", G3("MMMM d, yyyy", Locale.getDefault()), 80.0f);
            canvas.restore();
            RectF rect25 = new RectF(x31, y63 + 4.0f, x32, y63 + 92.0f);
            if (autoTime) {
                i6(this.N3, "dt:openTimeDis", rect25, new d4(this, 17));
            } else {
                w0(canvas, this.N3, "dt:openTime", rect25, 8.0f, 0, this.l, new d4(this, 16));
            }
            canvas.saveLayerAlpha(x33, y63, x34, y63 + 104.0f, autoTime ? 98 : 255);
            float y64 = y6(canvas, y63, left, right, "Time", G3(m4() ? "HH:mm" : "h:mm a", Locale.getDefault()), 80.0f);
            canvas.restore();
            float y65 = y64 + 10.0f;
            float y66 = y6(canvas, y65, left, right, "Use network-provided time zone", null, 140.0f);
            Y7(canvas, "dt:autoZone", right, y65, autoZone, new h4(2, this, autoZone));
            TimeZone timeZone = l3();
            int n17 = timeZone.getOffset(j3().getTime()) / 60000;
            String subtitle = a.n(String.format(Locale.US, "GMT%s%02d:%02d", new Object[] {n17 < 0 ? "-" : "+", Integer.valueOf(Math.abs(n17) / 60), Integer.valueOf(Math.abs(n17) % 60)}), " ", timeZone.getDisplayName(timeZone.inDaylightTime(j3()), 1, Locale.getDefault()));
            RectF rect26 = new RectF(x31, y66 + 4.0f, x32, y66 + 92.0f);
            if (!autoZone) {
                w0(canvas, this.N3, "dt:tz", rect26, 8.0f, "tz_idx".equals(this.e2) ? this.l : 0, this.l, new G1(this, right, y66, 1));
            }
            canvas.saveLayerAlpha(x33, y66, x34, y66 + 104.0f, autoZone ? 98 : 255);
            float y67 = y6(canvas, y66, left, right, "Time zone", subtitle, 60.0f);
            canvas.restore();
            f8(canvas, "Time format", left, y67 + 48.0f, 21.0f, color6, this.A1, Paint.Align.LEFT, right - left);
            float y68 = y67 + 62.0f;
            float y69 = y6(canvas, y68, left, right, "Use locale default", null, 140.0f);
            Y7(canvas, "dt:auto24", right, y68, auto24hour, new h4(3, this, auto24hour));
            boolean is24Hour = m4();
            canvas.saveLayerAlpha(x33, y69, x34, y69 + 104.0f, auto24hour ? 98 : 255);
            float f17 = y6(canvas, y69, left, right, "Use 24-hour format", is24Hour ? "13:00" : "1:00 PM", 140.0f);
            if (auto24hour) {
                RectF rect27 = new RectF(right - 84.0f, y69 + 28.0f, right, y69 + 68.0f);
                z6(canvas, rect27.left, rect27.top, rect27.right, rect27.bottom, 20.0f, is24Hour ? this.i : this.q);
                this.w1.setColor(-1);
                canvas.drawCircle(is24Hour ? rect27.right - 20.0f : rect27.left + 20.0f, rect27.centerY(), 15.0f, this.w1);
            } else {
                Y7(canvas, "dt:24h", right, y69, is24Hour, new h4(4, this, is24Hour));
            }
            canvas.restore();
            return f17;
        }
        default: {
            return y;
        }
    }
    M5(canvas, hitId, right, y23, label, action);
    return f6;
}
