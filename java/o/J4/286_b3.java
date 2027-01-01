// FRAGMENT
// Draws the notification toast (canvas 6): splits "Title: text", picks title and icon from the text, then card, icon tile, title and message.
// Suggested name: drawNotificationToast. Text comes from t2, or F5 when t2 is null. I9/J9 = canvas widths and heights.
public final void b3(Canvas canvas) {
    if (this.u4()) {
        // LEFT OUT: Rift
        return;
    }
    if (this.q4()) {
        // LEFT OUT: Home 1.0
        return;
    }
    String toast = this.t2;
    String text = toast == null ? this.F5 : toast;
    if (text != null) {
        if (!text.isEmpty()) {
            float w, h;
            String title;
            L607: {
                w = (float) J4.I9[6];
                h = (float) J4.J9[6];
                int colon = text.indexOf(": ");
                if (colon <= 0 || colon > 26) {
                    if (text.startsWith("Downloading ") || text.startsWith("Installing ") || text.contains("Wishlist") || text.startsWith("Store")) {
                        title = "Store";
                        break L607;
                    }
                    if (text.startsWith("Closed ") || text.startsWith("Pinned ") || text.startsWith("Unpinned ") || text.startsWith("Removed ")) {
                        title = "Library";
                        break L607;
                    }
                    if (text.contains("Party") || text.startsWith("@")) {
                        title = "People";
                        break L607;
                    }
                    title = "Notification";
                } else {
                    title = text.substring(0, colon);
                    text = text.substring(colon + 2);
                }
            }
            float textW = Math.max(this.X4(title, 23.0f, this.A1), this.X4(text, 21.0f, this.z1));
            float cardH;
            if (this.z4()) {
                cardH = 124.0f;
            } else {
                cardH = this.A4() ? 136.0f : 148.0f;
            }
            float cardW = Math.max(460.0f, Math.min(w - 24.0f, textW + 178.0f));
            float left = (w - cardW) / 2.0f;
            float top = (h - cardH) / 2.0f;
            float radius;
            if (this.z4()) {
                radius = 6.0f;
            } else if (this.A4()) {
                radius = 14.0f;
            } else {
                int radiusUnits = this.C4() ? 18 : 12;
                radius = (float) radiusUnits * 2.0f;
            }
            boolean light = !this.z4() && !this.A4() && this.a1.getInt("theme", 0) == 1;
            int cardColor;
            if (this.z4()) {
                cardColor = 0xf21b1e24;
            } else if (this.A4()) {
                cardColor = 0xf41e232b;
            } else if (this.C4()) {
                cardColor = light ? 0xf5e6ebf0 : 0xf61c2b33;
            } else {
                cardColor = light ? 0xf5efefef : 0xf53b3b3b;
            }
            float right = left + cardW;
            float bottom = top + cardH;
            this.z6(canvas, left, top, right, bottom, radius, cardColor);
            RectF cardRect = new RectF(left, top, right, bottom);
            int strokeColor;
            if (this.z4()) {
                strokeColor = 0x33ffffff;
            } else {
                strokeColor = light ? 0x22000000 : 0x26ffffff;
            }
            RectF iconRect;
            float iconRadius, iconL, iconT, iconR, iconB;
            int iconBack;
            L768: {
                this.C5(canvas, cardRect, radius, strokeColor, 1.5f);
                float iconSize = this.z4() ? 68.0f : 84.0f;
                float iconLeft = left + 28.0f;
                float iconTop = (cardH - iconSize) / 2.0f + top;
                iconRect = new RectF(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize);
                iconRadius = this.C4() || this.z4() ? iconSize / 2.0f : 20.0f;
                iconL = iconRect.left;
                iconT = iconRect.top;
                iconR = iconRect.right;
                iconB = iconRect.bottom;
                if (this.z4()) {
                    iconBack = 0xff1a73e8;
                } else if (this.A4()) {
                    iconBack = 0xff28303d;
                } else if (this.C4()) {
                    if (!light) {
                        iconBack = 0x1fffffff;
                        break L768;
                    }
                    iconBack = 0x16000000;
                } else {
                    iconBack = light ? 0xffdddddd : 0xff28292c;
                }
            }
            this.z6(canvas, iconL, iconT, iconR, iconB, iconRadius, iconBack);
            this.C5(canvas, iconRect, iconRadius, light ? 0x1f000000 : 0x1fffffff, 1.5f);
            String icon;
            if ("Store".equals(title)) {
                icon = "store_filled_24";
            } else if ("People".equals(title)) {
                icon = "friends_filled_24";
            } else if ("Library".equals(title)) {
                icon = "apps_filled_48";
            } else {
                icon = this.C4() ? "notifications_rounded_filled_16" : "notifications_filled_24";
            }
            this.M1(canvas, icon, iconRect.centerX(), iconRect.centerY(), this.z4() ? 34.0f : 40.0f, light ? 0xff1c2b33 : 0xfff1f4f7);
            float textX = iconRect.right + 24.0f;
            float textMaxW = cardW - (textX - left) - 28.0f;
            this.f8(canvas, title, textX, top + (float) (this.z4() ? 52 : 62), 23.0f, light ? 0xff1c2b33 : 0xfff1f4f7, this.A1, Paint.Align.LEFT, textMaxW);
            this.f8(canvas, text, textX, top + (float) (this.z4() ? 88 : 102), 21.0f, light ? 0xff4a5a64 : 0xb8ffffff, this.z1, Paint.Align.LEFT, textMaxW);
        }
    }
}
