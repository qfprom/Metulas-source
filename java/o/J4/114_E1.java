// FRAGMENT
// Draws the file options popup of the Files page (install, open, sync, share, rename, details, delete).
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: drawFileMenu
public final void E1(Canvas canvas, float width, float height, float minX, float right) {
    File file = this.S8;
    if (file != null && file.exists()) {
        i6(this.N3, "fmenu:dismiss", new RectF(0.0f, 0.0f, width, height), new x3(this, 6));
        String text = file.getName().toLowerCase(Locale.ROOT);
        boolean flag = file.isDirectory();
        boolean flag2 = !flag && text.endsWith(".apk");
        boolean flag3 = !flag && J4.r4(text);
        boolean flag4 = !flag && J4.D4(text);
        boolean flag5 = flag3 || flag4;
        boolean flag6 = flag5 && s4(file);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        w3 action;
        if (flag2) {
            arrayList.add("Install APK");
            arrayList2.add("download_filled_24");
            arrayList4.add(Boolean.FALSE);
            action = new w3(this, file, 1);
        } else {
            arrayList.add(flag ? "Open folder" : flag4 ? "Play" : "Open");
            arrayList2.add(flag ? "folder_filled_24" : flag4 ? "play_filled_24" : flag3 ? "view_gallery_filled_24" : "file_filled_24");
            arrayList4.add(Boolean.FALSE);
            action = new w3(this, file, 2);
        }
        arrayList3.add(action);
        if (flag5) {
            arrayList.add(flag6 ? "Unsync" : "Sync to Mobile App");
            arrayList2.add(flag6 ? "sync_off_filled_24" : "sync_circle_filled_24");
            Boolean booleanValue = Boolean.FALSE;
            arrayList4.add(booleanValue);
            arrayList3.add(new w3(this, file, 3));
            arrayList.add("Share");
            arrayList2.add("share_filled_24");
            arrayList4.add(booleanValue);
            arrayList3.add(new w3(this, file, 4));
        }
        arrayList.add("Rename");
        arrayList2.add("edit_filled_24");
        Boolean booleanValue2 = Boolean.FALSE;
        arrayList4.add(booleanValue2);
        arrayList3.add(new w3(this, file, 5));
        arrayList.add("File details");
        arrayList2.add("info_filled_24");
        arrayList4.add(booleanValue2);
        arrayList3.add(new w3(this, file, 6));
        arrayList.add("Delete");
        arrayList2.add("trash_filled_24");
        arrayList4.add(Boolean.TRUE);
        arrayList3.add(new w3(this, file, 7));
        float y = (float) arrayList.size() * 62.0f + 16.0f;
        RectF rect = this.W8;
        float f1 = rect == null ? right - 340.0f - 24.0f : rect.right - 340.0f;
        float f2 = rect == null ? 120.0f : rect.bottom + 6.0f;
        if (f2 + y > height - 20.0f && rect != null) {
            f2 = rect.top - y - 6.0f;
        }
        float x = Math.max(minX, Math.min(width - 340.0f - 20.0f, f1));
        float y2 = Math.max(20.0f, Math.min(height - y - 20.0f, f2));
        RectF rect2 = new RectF(x, y2, x + 340.0f, y + y2);
        boolean isV57 = C4();
        float radius = (float) (isV57 ? 16 : 4) * 2.0f;
        float radius2 = (float) (isV57 ? 10 : 3) * 2.0f;
        if (isV57) {
            z6(canvas, rect2.left + 2.0f, rect2.top + 6.0f, rect2.right + 2.0f, rect2.bottom + 6.0f, radius, 0x55000000);
        }
        z6(canvas, rect2.left, rect2.top, rect2.right, rect2.bottom, radius, this.o);
        C5(canvas, rect2, radius, this.k, 1.4f);
        int index = 0;
        while (index < arrayList.size()) {
            float y3 = rect2.top + 8.0f;
            int n1 = index + 1;
            RectF rect3 = new RectF(rect2.left + 8.0f, (float) index * 62.0f + y3, rect2.right - 8.0f, (float) n1 * 62.0f + y3);
            boolean flag7 = ((Boolean) arrayList4.get(index)).booleanValue();
            w0(canvas, this.N3, a.f("fopt:", index), rect3, radius2, 0, this.l, (Runnable) arrayList3.get(index));
            M1(canvas, (String) arrayList2.get(index), 32.0f + rect3.left, rect3.centerY(), 26.0f, flag7 ? isV57 ? 0xFFFF6B6B : 0xFFFF5B5B : this.f);
            f8(canvas, (String) arrayList.get(index), 64.0f + rect3.left, rect3.centerY() + 8.0f, 22.0f, flag7 ? isV57 ? 0xFFFF6B6B : 0xFFFF5B5B : this.f, this.z1, Paint.Align.LEFT, rect3.width() - 76.0f);
            index = n1;
        }
    } else {
        this.S8 = null;
    }
}
