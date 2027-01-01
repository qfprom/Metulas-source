// FRAGMENT
// Draws the Settings window of v44, v50 and v57 and hands the other menu versions to their own methods.
// Also draws the account pop-ups, the date/time dialog (P5) and the open drop-down list (e2, f2).
// Suggested name: drawSettings
public final void D2(Canvas canvas, float width, float height) {
    if (x4()) {
        // LEFT OUT: Steam (G2)
    } else if (u4()) {
        // LEFT OUT: Rift (F2)
    } else if (q4()) {
        // LEFT OUT: Home 1.0 (E2)
    } else if (!A4() && !z4()) {
        int category = Math.max(0, Math.min(ja.length - 1, W1));
        String[] categoryInfo = ja[category];
        G4[] tabs = la[category];
        int tab = Math.max(0, Math.min(tabs.length - 1, X1));
        SharedPreferences prefs = a1;
        boolean lightTheme = prefs.getInt("theme", 0) == 1;
        boolean isV57 = C4();
        Paint paint = w1;
        if (isV57) {
            paint.setColor(d);
            canvas.drawRect(0.0f, 0.0f, 420.0f, height, paint);
            if (tabs.length > 5) {
                z6(canvas, 411.0f, 118.0f, 416.0f, Math.min(height - 60.0f, (float) (tabs.length * 56 + 118)), 2.5f, lightTheme ? 0x44000000 : 0xAAFFFFFF);
            }
        } else {
            paint.setColor(lightTheme ? 0x1F000000 : 0x1AFFFFFF);
            canvas.drawRect(418.5f, 0.0f, 420.0f, height, paint);
        }
        RectF backRect = new RectF(18.0f, 22.0f, 92.0f, 96.0f);
        w0(canvas, N3, "set:back", backRect, isV57 ? 37.0f : 12.0f, 0, l, new c3(this, 6));
        M1(canvas, isV57 ? "arrow_left_filled_24" : "category_all_filled_24", backRect.centerX(), backRect.centerY(), isV57 ? 34.0f : 40.0f, f);
        f8(canvas, !isV57 || !categoryInfo[0].equals("Guardian") ? !isV57 || !categoryInfo[0].equals("Hands and Controllers") ? categoryInfo[0] : "Movement Tracking" : "Physical Space", 14.0f + backRect.right, backRect.centerY() + 10.0f, isV57 ? 28.0f : 30.0f, f, A1, Paint.Align.LEFT, 300.0f);
        float tabStep = Math.min(82.0f, (height - 126.0f) / (float) tabs.length);
        int nextTab;
        for (int index = 0; index < tabs.length; index = nextTab) {
            nextTab = index + 1;
            RectF subRect = new RectF(18.0f, (float) index * tabStep + 118.0f, 402.0f, (float) nextTab * tabStep + 118.0f - 10.0f);
            boolean selected = index == tab;
            float radius = isV57 ? subRect.height() / 2.0f : 8.0f;
            w0(canvas, N3, a.f("sub:", index), subRect, radius, selected ? isV57 ? lightTheme ? 0xFFB8C4CE : 0xFF2B3B45 : 0xFF1C6CF0 : 0, selected ? 0x1FFFFFFF : l, new R2(this, index, 8));
            int iconColor = selected && !isV57 ? 0xFFF0F0F0 : f;
            float scale = T5(N3, "sub:" + index);
            canvas.save();
            canvas.scale(scale, scale, subRect.centerX(), subRect.centerY());
            M1(canvas, tabs[index].b, subRect.left + 36.0f, subRect.centerY(), 32.0f, iconColor);
            f8(canvas, tabs[index].a, subRect.left + 74.0f, 9.0f + subRect.centerY(), 25.0f, iconColor, !isV57 || !selected ? z1 : A1, Paint.Align.LEFT, subRect.width() - 88.0f);
            canvas.restore();
        }
        float contentRight = width - 52.0f;
        float contentBottom = height - 8.0f;
        String[] rows = tabs[tab].c;
        boolean accountsPage = rows.length == 1 && "X|accounts".equals(rows[0]);
        Paint.Align align;
        float maxWidth;
        int textColor;
        String title;
        float titleX;
        Typeface typeface;
        if (!isV57 || accountsPage) {
            title = tabs[tab].a;
            textColor = f;
            typeface = A1;
            maxWidth = accountsPage ? 220.0f : contentRight - 464.0f;
            titleX = 464.0f;
            align = Paint.Align.LEFT;
        } else {
            title = tabs[tab].a;
            titleX = (464.0f + contentRight) / 2.0f;
            textColor = f;
            typeface = A1;
            maxWidth = contentRight - 464.0f;
            align = Paint.Align.CENTER;
        }
        f8(canvas, title, titleX, 68.0f, 28.0f, textColor, typeface, align, maxWidth);
        ArrayList accounts = Y7;
        if (accountsPage) {
            RectF addBtnRect = new RectF(contentRight - 210.0f, 28.0f, contentRight, 86.0f);
            w0(canvas, N3, "acct:addBtn", addBtnRect, isV57 ? 29.0f : 10.0f, e, l, new c3(this, 7));
            M1(canvas, "friends_add_filled_24", addBtnRect.left + 30.0f, addBtnRect.centerY(), 26.0f, f);
            f8(canvas, "Add Account", addBtnRect.left + 54.0f, addBtnRect.centerY() + 8.0f, 20.0f, f, A1, Paint.Align.LEFT, addBtnRect.width() - 62.0f);
            if (!prefs.getBoolean("acct_tip_dismissed", false) && accounts.size() < 4) {
                float tipLeft = addBtnRect.left - 394.0f - 16.0f;
                if (tipLeft > 629.0f) {
                    float tipRadius = (float) (isV57 ? 14 : 6) * 2.0f;
                    float tipRight = tipLeft + 394.0f;
                    z6(canvas, tipLeft, 16.0f, tipRight, 98.0f, tipRadius, isV57 ? e : lightTheme ? 0xFFF2F3F5 : 0xFF1D2026);
                    C5(canvas, new RectF(tipLeft, 16.0f, tipRight, 98.0f), tipRadius, lightTheme ? 0x20000000 : 0x22FFFFFF, 1.2f);
                    paint.setColor(0xFF1C6CF0);
                    float centerX = tipLeft + 36.0f;
                    canvas.drawCircle(centerX, 57.0f, 22.0f, paint);
                    M1(canvas, "tips_filled_24", centerX, 57.0f, 24.0f, -1);
                    float tipTextX = tipLeft + 70.0f;
                    f8(canvas, "You can add another", tipTextX, 50.0f, 17.0f, f, A1, Paint.Align.LEFT, 276.0f);
                    f8(canvas, "account to your headset.", tipTextX, 74.0f, 17.0f, h, z1, Paint.Align.LEFT, 276.0f);
                    RectF tipXRect = new RectF(tipRight - 44.0f, 34.0f, tipRight - 8.0f, 70.0f);
                    w0(canvas, N3, "acct:tipX", tipXRect, 18.0f, 0, l, new c3(this, 8));
                    M1(canvas, "close_filled_24", tipXRect.centerX(), tipXRect.centerY(), 18.0f, h);
                }
            }
        }
        RectF scrollRect = new RectF(420.0f, 108.0f, width, contentBottom);
        i6(N3, "scroll", scrollRect, null).j = true;
        List[] hitLists = i1;
        int firstHit = a.c(hitLists[N3], canvas, scrollRect);
        float contentEnd = C2(canvas, tabs[tab].c, 464.0f, contentRight, 108.0f - l2);
        canvas.restore();
        D0(N3, firstHit, scrollRect);
        float maxScroll = Math.max(0.0f, contentEnd + l2 - contentBottom + 24.0f);
        m2 = maxScroll;
        l2 = Math.min(l2, maxScroll);
        float scrollRange = m2;
        if (scrollRange > 0.0f) {
            float viewHeight = contentBottom - 108.0f;
            float thumbHeight = Math.max(60.0f, viewHeight * viewHeight / (scrollRange + viewHeight));
            float thumbTop = a.p(l2, m2, viewHeight - thumbHeight, 108.0f);
            z6(canvas, width - 30.0f, thumbTop, width - 22.0f, thumbTop + thumbHeight, 4.0f, 0x99FFFFFF);
        }
        if (accountsPage) {
            if (!M7 && !T7) {
                if (f8) {
                    hitLists[N3].clear();
                    z6(canvas, 0.0f, 0.0f, width, height, 24.0f, 0xB8000000);
                    float learnLeft = (width - 600.0f) / 2.0f;
                    float learnTop = (height - 320.0f) / 2.0f;
                    float learnRight = learnLeft + 600.0f;
                    float learnBottom = learnTop + 320.0f;
                    z6(canvas, learnLeft, learnTop, learnRight, learnBottom, 20.0f, a);
                    C5(canvas, new RectF(learnLeft, learnTop, learnRight, learnBottom), 20.0f, 0x2AFFFFFF, 1.5f);
                    float learnTextX = learnLeft + 32.0f;
                    f8(canvas, "Accounts on This Headset", learnTextX, learnTop + 56.0f, 26.0f, f, A1, Paint.Align.LEFT, 536.0f);
                    v8(canvas, "You can add up to 3 additional people to share this headset. Each account keeps its own username, profile photo, and Meta Avatar. Turning on App Sharing lets other accounts launch apps installed on this headset.", learnTextX, learnTop + 98.0f, 536.0f, 19.0f, h, 29.0f);
                    R7(canvas, "acct:learnOk", new RectF(learnRight - 180.0f, learnBottom - 78.0f, learnRight - 28.0f, learnBottom - 24.0f), "Got It", true, new O3(this, 26));
                } else {
                    int menuAccount = g8;
                    if (menuAccount < 0 || menuAccount >= accounts.size()) {
                        if (e8) {
                            hitLists[N3].clear();
                            z6(canvas, 0.0f, 0.0f, width, height, 24.0f, 0xB8000000);
                            float addLeft = (width - 560.0f) / 2.0f;
                            float addTop = (height - 360.0f) / 2.0f;
                            float addRight = 560.0f + addLeft;
                            float addBottom = addTop + 360.0f;
                            z6(canvas, addLeft, addTop, addRight, addBottom, 20.0f, a);
                            C5(canvas, new RectF(addLeft, addTop, addRight, addBottom), 20.0f, 0x2AFFFFFF, 1.5f);
                            float addTextX = addLeft + 32.0f;
                            f8(canvas, "Add Account", addTextX, addTop + 54.0f, 26.0f, f, A1, Paint.Align.LEFT, 496.0f);
                            f8(canvas, "Account Name", addTextX, addTop + 104.0f, 18.0f, h, A1, Paint.Align.LEFT, 200.0f);
                            float addInnerRight = addRight - 32.0f;
                            RectF newNameRect = new RectF(addTextX, addTop + 118.0f, addInnerRight, addTop + 174.0f);
                            w0(canvas, N3, "acct:newName", newNameRect, 12.0f, e, l, new O3(this, 28));
                            f8(canvas, h8.isEmpty() ? "Tap to enter name\u2026" : h8, newNameRect.left + 18.0f, newNameRect.centerY() + 7.0f, 21.0f, h8.isEmpty() ? h : f, z1, Paint.Align.LEFT, newNameRect.width() - 36.0f);
                            f8(canvas, "Avatar", addTextX, addTop + 216.0f, 18.0f, h, A1, Paint.Align.LEFT, 200.0f);
                            int[] avatarIds = new int[]{0, 3, 5, 8, 12, 18, 24};
                            for (int index2 = 0; index2 < 7; index2++) {
                                int avatarId = avatarIds[index2];
                                float avatarX = addLeft + 62.0f + (float) (index2 * 70);
                                float avatarY = addTop + 258.0f;
                                RectF avRect = new RectF(avatarX - 28.0f, avatarY - 28.0f, avatarX + 28.0f, avatarY + 28.0f);
                                z6(canvas, avRect.left, avRect.top, avRect.right, avRect.bottom, 28.0f, 0xFF1A2230);
                                Bitmap[] avatarBitmaps = w8;
                                if (avatarBitmaps[avatarId] != null) {
                                    Path path = a.d(canvas);
                                    path.addCircle(avatarX, avatarY, 26.0f, Path.Direction.CW);
                                    canvas.clipPath(path);
                                    canvas.drawBitmap(avatarBitmaps[avatarId], null, new RectF(avatarX - 26.0f, avatarY - 24.0f, 26.0f + avatarX, avatarY + 34.0f), x1);
                                    canvas.restore();
                                }
                                if (i8 == avatarId) {
                                    C5(canvas, avRect, 28.0f, 0xFF317CF2, 3.0f);
                                }
                                i6(N3, a.f("acct:av:", index2), avRect, new F3(this, avatarId, 25));
                            }
                            float addButtonTop = addBottom - 74.0f;
                            float addButtonBottom = addButtonTop + 52.0f;
                            R7(canvas, "acct:addCancel", new RectF(addRight - 340.0f, addButtonTop, addRight - 196.0f, addButtonBottom), "Cancel", false, new O3(this, 29));
                            R7(canvas, "acct:addConfirm", new RectF(addRight - 182.0f, addButtonTop, addInnerRight, addButtonBottom), "Add Account", true, new V3(this, 0));
                        }
                    } else {
                        A4 account = (A4) accounts.get(g8);
                        boolean isCurrent = account.a.equals(a8);
                        hitLists[N3].clear();
                        z6(canvas, 0.0f, 0.0f, width, height, 24.0f, 0xB8000000);
                        float accountLeft = (width - 480.0f) / 2.0f;
                        float accountTop = (height - 320.0f) / 2.0f;
                        float accountRight = accountLeft + 480.0f;
                        float accountBottom = accountTop + 320.0f;
                        z6(canvas, accountLeft, accountTop, accountRight, accountBottom, 20.0f, a);
                        C5(canvas, new RectF(accountLeft, accountTop, accountRight, accountBottom), 20.0f, 0x2AFFFFFF, 1.5f);
                        float accountCenterX = accountLeft + 240.0f;
                        f1(canvas, account, accountCenterX, accountTop + 82.0f, 46.0f);
                        f8(canvas, account.b, accountCenterX, accountTop + 160.0f, 24.0f, f, A1, Paint.Align.CENTER, 440.0f);
                        f8(canvas, a.n(account.g ? "Admin" : "Secondary", "  \u2022  @", account.c), accountCenterX, accountTop + 190.0f, 17.0f, h, z1, Paint.Align.CENTER, 440.0f);
                        float accountButtonTop = accountBottom - 78.0f;
                        if (isCurrent) {
                            R7(canvas, "acct:doClose", new RectF(accountRight - 180.0f, accountButtonTop, accountRight - 28.0f, accountButtonTop + 54.0f), "Close", false, new O3(this, 27));
                        } else {
                            float accountButtonBottom = accountButtonTop + 54.0f;
                            R7(canvas, "acct:doSwitch", new RectF(accountLeft + 28.0f, accountButtonTop, accountCenterX - 8.0f, accountButtonBottom), "Switch Account", true, new n3(this, account, 0));
                            if (account.g) {
                                R7(canvas, "acct:doCancel", new RectF(accountCenterX + 8.0f, accountButtonTop, accountRight - 28.0f, accountButtonBottom), "Cancel", false, new O3(this, 27));
                            } else {
                                R7(canvas, "acct:doRem", new RectF(accountCenterX + 8.0f, accountButtonTop, accountRight - 28.0f, accountButtonBottom), "Remove", false, new n3(this, account, 1));
                            }
                        }
                    }
                }
            } else {
                h1(canvas, width, height);
            }
        }
        if (P5 != 0) {
            v1(canvas, width, height);
        }
        if (e2 != null && f2 != null) {
            float remaining = 1.0f - p2;
            float eased = 1.0f - remaining * remaining * remaining;
            i6(N3, "ch:dismiss", new RectF(0.0f, 0.0f, width, height), new c3(this, 9));
            int color = C4() ? o : lightTheme ? 0xFFEBEBEB : 0xFF515151;
            int selectedColor = lightTheme ? 0x22000000 : 0x2AFFFFFF;
            float listRadius = (float) (C4() ? 16 : 6) * 2.0f;
            String[] options = f2;
            int count = options.length;
            float widestOption = 0.0f;
            for (int index3 = 0; index3 < count; index3++) {
                widestOption = Math.max(widestOption, X4(options[index3], 23.0f, A1));
            }
            RectF anchor = g2;
            float listWidth = Math.max(Math.max(anchor == null ? 280.0f : anchor.width(), 280.0f), Math.min(480.0f, widestOption + 96.0f));
            String[] options2 = f2;
            float listHeight = (float) Math.max(0, options2.length - 1) * 4.0f + ((float) options2.length * 60.0f + 24.0f);
            RectF anchor2 = g2;
            float listLeft = Math.max(36.0f, Math.min(width - listWidth - 24.0f, anchor2 == null ? width - listWidth - 48.0f : anchor2.right - listWidth));
            RectF anchor3 = g2;
            float listTopWanted = anchor3 == null ? (height - listHeight) / 2.0f : anchor3.bottom + 8.0f;
            float listTop = !(listTopWanted + listHeight > height - 16.0f) || anchor3 == null ? listTopWanted : Math.max(16.0f, anchor3.top - listHeight - 8.0f);
            float listRight = listLeft + listWidth;
            float listBottom = listTop + listHeight;
            canvas.saveLayerAlpha(listLeft - 12.0f, listTop - 12.0f, listRight + 12.0f, listBottom + 20.0f, Math.round(255.0f * eased));
            canvas.translate(0.0f, (1.0f - eased) * -8.0f);
            z6(canvas, listLeft + 2.0f, listTop + 6.0f, listRight + 2.0f, listBottom + 6.0f, listRadius, 0x44000000);
            z6(canvas, listLeft, listTop, listRight, listBottom, listRadius, color);
            C5(canvas, new RectF(listLeft, listTop, listRight, listBottom), listRadius, lightTheme ? 0x22000000 : 0x26FFFFFF, 1.2f);
            i6(N3, "ch:card", new RectF(listLeft, listTop, listRight, listBottom), null);
            int chosen = a.b(prefs, e2, d2, f2.length - 1, 0);
            for (int index4 = 0; index4 < f2.length; index4++) {
                float optionTop = (float) index4 * 64.0f + (listTop + 12.0f);
                RectF chRect = new RectF(listLeft + 12.0f, optionTop, listRight - 12.0f, optionTop + 60.0f);
                boolean isChosen = index4 == chosen;
                w0(canvas, N3, a.f("ch:", index4), chRect, (float) (C4() ? 10 : 4) * 2.0f, isChosen ? selectedColor : 0, l, new R2(this, index4, 9));
                f8(canvas, f2[index4], chRect.left + 16.0f, chRect.centerY() + 8.0f, 23.0f, f, isChosen ? A1 : z1, Paint.Align.LEFT, chRect.width() - 56.0f);
                if (isChosen) {
                    M1(canvas, "check_alt_filled_24", chRect.right - 24.0f, chRect.centerY(), 22.0f, f);
                }
            }
            canvas.restore();
        }
    } else {
        H2(canvas, width, height);
    }
}
