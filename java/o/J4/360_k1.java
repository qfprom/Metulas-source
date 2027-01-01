// FRAGMENT
// Draws the right panel of the avatar editor (canvas 5, 960 x 1120): undo, redo, sub tabs or Randomize, and the option grid of the chosen category.
// Suggested name: drawAvatarOptions. p8 = group, q8 = category, r8 = sub tab, u8/v8 = scroll and maximum, D8/E8 = undo and redo lists, w8 = avatar previews, O0() = avatar configuration.
public final void k1(Canvas canvas) {
    if (!this.y8 && !this.x8) {
        this.M4();
    }
    this.z6(canvas, 0.0f, 0.0f, 960.0f, 1120.0f, 16.0f, 0xff232323);
    this.C5(canvas, new RectF(0.0f, 0.0f, 960.0f, 1120.0f), 16.0f, 0x1affffff, 1.5f);
    String[] categories = this.p8 == 0 ? J4.oa : J4.pa;
    String category = categories[Math.max(0, Math.min(categories.length - 1, this.q8))];
    boolean noUndo = this.D8.isEmpty();
    RectF undoRect = new RectF(22.0f, 20.0f, 74.0f, 72.0f);
    this.w0(canvas, 5, "av:undo", undoRect, 8.0f, 0, noUndo ? 0 : 0xff3b3b3b, noUndo ? null : new z0(this, 12));
    this.M1(canvas, "undo_filled_24", undoRect.centerX(), undoRect.centerY(), 28.0f, noUndo ? 0x55d2d2d2 : -1);
    boolean noRedo = this.E8.isEmpty();
    RectF redoRect = new RectF(82.0f, 20.0f, 134.0f, 72.0f);
    this.w0(canvas, 5, "av:redo", redoRect, 8.0f, 0, noRedo ? 0 : 0xff3b3b3b, noRedo ? null : new z0(this, 13));
    this.M1(canvas, "redo_filled_24", redoRect.centerX(), redoRect.centerY(), 28.0f, noRedo ? 0x55d2d2d2 : -1);
    if ("Hair".equals(category) || "Eyes".equals(category) || "Facial Hair".equals(category) || "Outfits".equals(category)) {
        String firstTab;
        if ("Eyes".equals(category)) {
            firstTab = "Shape";
        } else {
            firstTab = "Facial Hair".equals(category) ? "Stubble" : "Style";
        }
        String secondTab = "Facial Hair".equals(category) ? "Beards" : "Color";
        for (int i = 0; i < 2; i++) {
            float tabX = (float) i * 158.0f + 628.0f;
            RectF tabRect = new RectF(tabX, 22.0f, tabX + 148.0f, 70.0f);
            boolean tabSelected = this.r8 == i;
            this.w0(canvas, 5, "av:tab:" + i, tabRect, 8.0f, tabSelected ? 0xff1364e7 : 0xff2d2d2d, tabSelected ? 0xff317cf2 : 0xff3b3b3b, new R2(this, i, 0));
            this.f8(canvas, i == 0 ? firstTab : secondTab, tabRect.centerX(), tabRect.centerY() + 7.0f, 20.0f, tabSelected ? -1 : 0xffd2d2d2, tabSelected ? this.A1 : this.z1, Paint.Align.CENTER, 0.0f);
        }
    } else {
        RectF randomRect = new RectF(778.0f, 22.0f, 934.0f, 70.0f);
        this.w0(canvas, 5, "av:rand", randomRect, 8.0f, 0xff2d2d2d, 0xff3b3b3b, new z0(this, 14));
        this.f8(canvas, "Randomize", randomRect.centerX(), randomRect.centerY() + 7.0f, 20.0f, 0xffd2d2d2, this.A1, Paint.Align.CENTER, 0.0f);
    }
    RectF scrollRect;
    int hitStart;
    float endY;
    L1421: {
        scrollRect = new RectF(20.0f, 92.0f, 936.0f, 1096.0f);
        this.i6(5, "scroll", scrollRect, null).j = true;
        hitStart = a.c(this.i1[5], canvas, scrollRect);
        float top = 92.0f - this.u8;
        int[] config = this.O0();
        Paint bitmapPaint = new Paint(3);
        float two = 2.0f;
        float cellW = (904.0f - two * 16.0f) / 3.0f;
        float cellH = 1.04f * cellW;
        boolean skin = "Skin Tone".equals(category);
        boolean hairColor = "Hair".equals(category) && this.r8 == 1;
        boolean outfitColor = "Outfit Color".equals(category) || "Outfits".equals(category) && this.r8 == 1;
        float contentH;
        if (skin || hairColor || outfitColor || "Eyes".equals(category) && this.r8 == 1) {
            int slot;
            if (skin) {
                slot = 1;
            } else if (hairColor) {
                slot = 2;
            } else {
                slot = outfitColor ? 3 : 8;
            }
            int[] colors;
            if (skin) {
                colors = J4.sa;
            } else if (hairColor) {
                colors = J4.ta;
            } else {
                colors = outfitColor ? J4.ua : J4.va;
            }
            String[] colorNames;
            L1258: {
                if (skin) {
                    colorNames = new String[]{"Default", "Porcelain", "Ivory", "Warm Fair", "Peach", "Golden", "Honey", "Caramel", "Bronze", "Chestnut", "Umber", "Espresso", "Deep", "Beige", "Olive", "Sienna"};
                } else if (hairColor) {
                    colorNames = new String[]{"Default", "Jet Black", "Espresso", "Chestnut", "Auburn", "Honey Blonde", "Platinum", "Ginger", "Crimson", "Cobalt", "Violet", "Rose", "Silver"};
                } else {
                    if (!outfitColor) {
                        colorNames = new String[]{"Default", "Dark Brown", "Warm Brown", "Hazel", "Amber", "Ocean Blue", "Ice Blue", "Emerald", "Steel Grey", "Violet"};
                        break L1258;
                    }
                    colorNames = new String[]{"Default", "Charcoal", "Navy", "Meta Blue", "Forest", "Olive", "Crimson", "Rust", "Mustard", "Sand", "Plum", "Coral", "White"};
                }
            }
            int i = 0;
            while (true) {
                if (i >= colors.length) {
                    contentH = (float) ((colors.length + 2) / 3) * 182.0f;
                    break;
                }
                float x = (cellW + 16.0f) * (float) (i % 3) + 26.0f;
                float y = (float) (i / 3) * 182.0f + top;
                RectF cell = new RectF(x, y, x + cellW, 166.0f + y);
                if (cell.bottom >= 80.0f && cell.top <= 1108.0f) {
                    boolean selected = config[slot] == i;
                    String id = "av:sw:" + slot + ":" + i;
                    this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.a4(id) ? 0xff3b3b3b : 0xff2d2d2d);
                    if (i == 0) {
                        this.M1(canvas, "refresh_filled_48", cell.centerX(), cell.centerY() - 16.0f, 38.0f, 0xffd2d2d2);
                    } else {
                        this.w1.setColor(colors[i]);
                        canvas.drawCircle(cell.centerX(), cell.centerY() - 16.0f, 40.0f, this.w1);
                        this.C5(canvas, new RectF(cell.centerX() - 40.0f, cell.centerY() - 56.0f, cell.centerX() + 40.0f, cell.centerY() + 24.0f), 40.0f, 0x33ffffff, 1.5f);
                    }
                    this.f8(canvas, colorNames[i], cell.centerX(), cell.bottom - 18.0f, 18.0f, selected ? -1 : 0xffd2d2d2, selected ? this.A1 : this.z1, Paint.Align.CENTER, cellW - 16.0f);
                    if (selected) {
                        this.C5(canvas, cell, 8.0f, 0xff317cf2, 3.5f);
                    }
                    this.i6(5, id, cell, new c2(this, slot, i, 1));
                }
                i = i + 1;
            }
        } else if ("Body".equals(category) || "Face Shape".equals(category) || "Eyebrows".equals(category) || "Eyes".equals(category) && this.r8 == 0 || "Eyelashes".equals(category) || "Nose".equals(category) || "Mouth".equals(category) || "Face Markings".equals(category) || "Face Lines".equals(category) || "Facial Hair".equals(category) && this.r8 == 0) {
            String[] optionNames;
            int slot;
            if ("Body".equals(category)) {
                optionNames = J4.wa;
                slot = 4;
            } else if ("Face Shape".equals(category)) {
                optionNames = J4.ya;
                slot = 5;
            } else if ("Eyebrows".equals(category)) {
                optionNames = J4.za;
                slot = 6;
            } else if ("Eyes".equals(category)) {
                optionNames = J4.Aa;
                slot = 7;
            } else if ("Nose".equals(category)) {
                optionNames = J4.Ca;
                slot = 9;
            } else if ("Mouth".equals(category)) {
                optionNames = J4.Da;
                slot = 10;
            } else if ("Eyelashes".equals(category)) {
                optionNames = J4.Ba;
                slot = 11;
            } else if ("Face Markings".equals(category)) {
                optionNames = J4.Ea;
                slot = 12;
            } else {
                optionNames = "Face Lines".equals(category) ? J4.Fa : J4.Ga;
                slot = "Face Lines".equals(category) ? 13 : 14;
            }
            int i = 0;
            while (true) {
                if (i >= optionNames.length) {
                    contentH = (float) ((optionNames.length + 2) / 3) * 208.0f;
                    break;
                }
                float x = (cellW + 16.0f) * (float) (i % 3) + 26.0f;
                float y = (float) (i / 3) * 208.0f + top;
                RectF cell = new RectF(x, y, x + cellW, 192.0f + y);
                if (cell.bottom >= 80.0f && cell.top <= 1108.0f) {
                    boolean selected;
                    L995: {
                        int value = slot == 4 ? Math.round(J4.xa[i] * 100.0f) : i;
                        if (slot == 4) {
                            if (Math.abs(config[4] - value) > 2) {
                                selected = false;
                                break L995;
                            }
                        } else if (config[slot] != i) {
                            selected = false;
                            break L995;
                        }
                        selected = true;
                    }
                    String id = "av:ft:" + slot + ":" + i;
                    this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.a4(id) ? 0xff3b3b3b : 0xff2d2d2d);
                    this.i1(canvas, category, i, cell.centerX(), cell.centerY() - 16.0f, selected);
                    this.f8(canvas, optionNames[i], cell.centerX(), cell.bottom - 18.0f, 19.0f, selected ? -1 : 0xffd2d2d2, selected ? this.A1 : this.z1, Paint.Align.CENTER, cellW - 16.0f);
                    if (selected) {
                        this.C5(canvas, cell, 8.0f, 0xff317cf2, 3.5f);
                    }
                    this.i6(5, id, cell, new c2(this, slot, i, 2));
                }
                i = i + 1;
            }
        } else if ("Rotate View".equals(category)) {
            float[] angles = new float[]{-90.0f, -45.0f, 0.0f, 45.0f, 90.0f, 180.0f};
            String[] angleNames = new String[]{"Left 90\u00b0", "Left 45\u00b0", "Front 0\u00b0", "Right 45\u00b0", "Right 90\u00b0", "Back 180\u00b0"};
            int i = 0;
            while (true) {
                if (i >= 6) {
                    endY = two * 164.0f + top;
                    break L1421;
                }
                float angle = angles[i];
                float x = (cellW + 16.0f) * (float) (i % 3) + 26.0f;
                float y = (float) (i / 3) * 164.0f + top;
                RectF cell = new RectF(x, y, x + cellW, y + 148.0f);
                boolean selected = Math.abs(this.m8 - angle) < 2.0f;
                String id = "av:rot:" + i;
                this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, this.a4(id) ? 0xff3b3b3b : 0xff2d2d2d);
                this.f8(canvas, angleNames[i], cell.centerX(), cell.centerY() + 8.0f, 22.0f, selected ? -1 : 0xffd2d2d2, this.A1, Paint.Align.CENTER, cellW - 16.0f);
                if (selected) {
                    this.C5(canvas, cell, 8.0f, 0xff317cf2, 3.5f);
                }
                this.i6(5, id, cell, new S2(this, angle, 0));
                i = i + 1;
            }
        } else {
            if ("Profile Photo".equals(category)) {
                RectF photoCard = new RectF(26.0f, top, 930.0f, top + 440.0f);
                this.z6(canvas, photoCard.left, photoCard.top, photoCard.right, photoCard.bottom, 8.0f, 0xff2d2d2d);
                Bitmap photo = this.w8[config[0]];
                if (photo != null) {
                    RectF photoRect = new RectF(photoCard.centerX() - 120.0f, photoCard.top + 36.0f, photoCard.centerX() + 120.0f, photoCard.top + 276.0f);
                    Path circle = a.d(canvas);
                    circle.addCircle(photoRect.centerX(), photoRect.centerY(), 120.0f, Path.Direction.CW);
                    canvas.clipPath(circle);
                    canvas.drawBitmap(photo, null, photoRect, bitmapPaint);
                    canvas.restore();
                }
                this.f8(canvas, "Use your current Avatar as your Profile Photo.", photoCard.centerX(), 322.0f + photoCard.top, 21.0f, 0xffd2d2d2, this.z1, Paint.Align.CENTER, photoCard.width() - 48.0f);
                RectF setPhotoRect = new RectF(photoCard.centerX() - 180.0f, photoCard.bottom - 88.0f, photoCard.centerX() + 180.0f, photoCard.bottom - 26.0f);
                this.w0(canvas, 5, "av:setPfp", setPhotoRect, 8.0f, 0xff1364e7, 0xff317cf2, new z0(this, 16));
                this.f8(canvas, "Set as Profile Photo", setPhotoRect.centerX(), setPhotoRect.centerY() + 8.0f, 22.0f, -1, this.A1, Paint.Align.CENTER, 0.0f);
                endY = top + 460.0f;
                break L1421;
            }
            int[] avatarIds;
            L726: {
                if ("Eyewear".equals(category)) {
                    avatarIds = J4.qa;
                } else if (!"Facial Hair".equals(category) || this.r8 != 1) {
                    avatarIds = new int[32];
                    int n = 0;
                    while (true) {
                        if (n >= 32) {
                            break L726;
                        }
                        avatarIds[n] = n;
                        n = n + 1;
                    }
                } else {
                    avatarIds = J4.ra;
                }
            }
            int i = 0;
            while (true) {
                if (i >= avatarIds.length) {
                    endY = (cellH + 16.0f) * (float) ((avatarIds.length + 2) / 3) + top;
                    break L1421;
                }
                int avatarId = avatarIds[i];
                float x = (cellW + 16.0f) * (float) (i % 3) + 26.0f;
                float y = (cellH + 16.0f) * (float) (i / 3) + top;
                float cellBottom = y + cellH;
                if (cellBottom >= 80.0f && y <= 1108.0f) {
                    RectF cell = new RectF(x, y, x + cellW, cellBottom);
                    boolean selected = config[0] == avatarId;
                    String id = "av:pick:" + avatarId;
                    boolean hover = this.a4(id);
                    this.z6(canvas, cell.left, cell.top, cell.right, cell.bottom, 8.0f, hover ? 0xff3b3b3b : 0xff2d2d2d);
                    Bitmap preview = this.w8[avatarId];
                    if (preview == null) {
                        this.M1(canvas, "fb_avatar_filled_24", cell.centerX(), cell.centerY(), 46.0f, 0xffd2d2d2);
                    } else {
                        RectF previewRect = new RectF(cell.left + 8.0f, cell.top + 8.0f, cell.right - 8.0f, cell.bottom - 8.0f);
                        Path clip = a.d(canvas);
                        clip.addRoundRect(previewRect, 4.0f, 4.0f, Path.Direction.CW);
                        canvas.clipPath(clip);
                        canvas.drawBitmap(preview, null, previewRect, bitmapPaint);
                        canvas.restore();
                    }
                    L830: {
                        int borderColor;
                        float borderW;
                        if (selected) {
                            borderColor = 0xff317cf2;
                            borderW = 3.5f;
                        } else {
                            if (!hover) {
                                break L830;
                            }
                            borderColor = 0x55ffffff;
                            borderW = 1.5f;
                        }
                        this.C5(canvas, cell, 8.0f, borderColor, borderW);
                    }
                    this.i6(5, id, cell, new R2(this, avatarId, 1));
                }
                i = i + 1;
            }
        }
        endY = contentH + top;
    }
    canvas.restore();
    this.D0(5, hitStart, scrollRect);
    float maxScroll = Math.max(0.0f, endY + this.u8 - 1096.0f + 24.0f);
    this.v8 = maxScroll;
    this.u8 = Math.max(0.0f, Math.min(this.u8, maxScroll));
    if (this.v8 > 0.0f) {
        float barH = Math.max(64.0f, 1008016.0f / (this.v8 + 1004.0f));
        float barY = this.u8 / this.v8 * (1004.0f - barH) + 92.0f;
        this.z6(canvas, 944.0f, barY, 949.0f, barY + barH, 2.5f, 0x66ffffff);
    }
}
