package o;

import android.graphics.RectF;
import android.text.StaticLayout;

// Click into the text of a note: places the caret and opens the keyboard. Suggested name: PlaceNoteCaret.
public final /* synthetic */ class I0 implements Runnable {
    public final /* synthetic */ T0 a;
    public final /* synthetic */ RectF b;
    public final /* synthetic */ float c;
    public final /* synthetic */ StaticLayout d;

    // Stores desktop, text area, top of the text and its layout.
    public /* synthetic */ I0(T0 desktop, RectF area, float textTop, StaticLayout layout) {
        this.a = desktop;
        this.b = area;
        this.c = textTop;
        this.d = layout;
    }

    // Turns the hit point (J4.s5, J4.t5) into a text offset (T0.i0).
    @Override
    public final void run() {
        T0 desktop = this.a;
        J4 menu = desktop.a;
        float x = menu.s5 - this.b.left;
        int y = (int) Math.max(0.0f, menu.t5 - this.c);
        desktop.i0 = this.d.getOffsetForHorizontal(this.d.getLineForVertical(y), x);
        menu.Y0.g("sv_select.ogg");
        menu.v5("desk_note", null);
        desktop.i();
    }
}
