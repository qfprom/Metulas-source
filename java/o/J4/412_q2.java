// FRAGMENT
// Draws the page to choose a profile photo: cancel and a grid with 4 columns of pictures.
// Suggested name: drawPhotoPicker
public final void q2(Canvas canvas, float left, float top, float right) {
    this.f8(canvas, "Choose a profile photo", left, top + 40.0f, 26.0f, this.f, this.A1, Paint.Align.LEFT, 0.0f);
    this.R7(canvas, "pick:cancel", new RectF(right - 180.0f, top + 4.0f, right, top + 60.0f), "Cancel", false, new M3(this, 1));
    List photos = this.k8;
    float gridTop = top + 88.0f;
    if (photos.isEmpty()) {
        this.v8(canvas, o0.a() ? "No photos found in Download, Pictures or your captures. Save your Meta profile picture to Download first." : "Allow \"All files access\" in Settings \u203a Security to choose a photo.", left, gridTop + 30.0f, right - left, 22.0f, this.h, 32.0f);
        return;
    }
    float cellSize = (right - left - (float) 3 * 16.0f) / (float) 4;
    int i = 0;
    while (true) {
        if (i >= photos.size()) {
            return;
        }
        File file = (File) photos.get(i);
        float step = cellSize + 16.0f;
        float x = (float) (i % 4) * step + left;
        float y = (float) (i / 4) * step + gridTop;
        RectF cell = new RectF(x, y, x + cellSize, y + cellSize);
        HashMap thumbCache = this.l8;
        Object thumb;
        synchronized (thumbCache) {
            thumb = this.l8.get(file.getPath());
        }
        this.t1(canvas, cell, (Bitmap) thumb, 8.0f);
        String hitId = a.f("pick:", i);
        if (this.a4(hitId)) {
            this.C5(canvas, cell, 8.0f, this.j, 4.0f);
        }
        this.i6(this.N3, hitId, new RectF(cell), new w3(this, file, 9));
        i += 1;
    }
}
