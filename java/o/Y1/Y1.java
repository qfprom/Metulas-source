package o;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.stormwiwormpi.metulas.OverlayActivity;

/**
 * Flat view that draws menu panels in the overlay activity. Suggested name: OverlayView. a=paint, b/f=main panel target and source, c/g=dock target and
 * source, d/h=keyboard target and source, e/i=panel 6 target and source, j/k/l=opacity of main panel, keyboard and panel 6, m=pressed, n=unused here,
 * o=bitmap copies, p=copy paint, q=activity.
 * Same name for a field and a method: a, b, c.
 */
public final class Y1 extends View {
    public final Paint a;
    public final RectF b;
    public final RectF c;
    public final RectF d;
    public final RectF e;
    public final Rect f;
    public final Rect g;
    public final Rect h;
    public final Rect i;
    public float j;
    public float k;
    public float l;
    public boolean m;
    public boolean n;
    public final Bitmap[] o;
    public final Paint p;
    public final OverlayActivity q;

    // Creates the paints and rectangles. In the original the field q is set before super().
    public Y1(OverlayActivity owner, OverlayActivity context) {
        super(context);
        this.q = owner;
        this.a = new Paint(3);
        this.b = new RectF();
        this.c = new RectF();
        this.d = new RectF();
        this.e = new RectF();
        this.f = new Rect();
        this.g = new Rect();
        this.h = new Rect();
        this.i = new Rect();
        this.j = 0.0f;
        this.k = 0.0f;
        this.l = 0.0f;
        this.m = false;
        this.o = new Bitmap[8];
        Paint copyPaint = new Paint();
        this.p = copyPaint;
        copyPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC));
        this.setBackgroundColor(0);
        this.setFocusable(true);
        this.setFocusableInTouchMode(true);
    }

    // Calculates the places of the panels for the view size. Suggested name: layoutPanels.
    public final void a(int width, int height) {
        float[] alphas = this.q.a.R4;
        this.j = alphas != null && alphas.length > 4 ? alphas[4] : 1.0f;
        float panel6Alpha = 0.0f;
        this.k = alphas != null && alphas.length > 7 ? alphas[7] : 0.0f;
        if (alphas != null && alphas.length > 25) {
            panel6Alpha = alphas[25];
        }
        this.l = panel6Alpha;
        float mainW = this.q.a.Z6(0);
        float mainH = this.q.a.Y6(0);
        this.f.set(0, 0, Math.max(1, (int) mainW), Math.max(1, (int) mainH));
        int[] panelH = J4.J9;
        int[] panelW = J4.I9;
        this.g.set(0, 44, panelW[1], panelH[1]);
        float w = (float) width;
        float innerW = w - 0.025f * w * 2.0f;
        float h = (float) height;
        float dockScale = Math.min(innerW / (float) this.g.width(), 0.23f * h / (float) this.g.height());
        float dockW = (float) this.g.width() * dockScale;
        float dockH = (float) this.g.height() * dockScale;
        float gap = 0.015f * h;
        this.c.set((w - dockW) / 2.0f, h - dockH - gap, (dockW + w) / 2.0f, h - gap);
        float margin = 0.02f * h;
        float mainBottom = this.c.top - 0.01f * h;
        float mainScale = Math.min(innerW / mainW, Math.max(120.0f, mainBottom - margin) / mainH);
        float drawW = mainW * mainScale;
        float drawH = mainH * mainScale;
        float mainTop = mainBottom - drawH;
        this.b.set((w - drawW) / 2.0f, mainTop, (drawW + w) / 2.0f, drawH + mainTop);
        this.h.set(0, 0, panelW[3], panelH[3]);
        float keyboardW = Math.min(innerW * 0.72f, 0.72f * w);
        this.d.set((w - keyboardW) / 2.0f, h - (float) panelH[3] / (float) panelW[3] * keyboardW - margin, (keyboardW + w) / 2.0f, h - margin);
        this.i.set(0, 0, panelW[6], panelH[6]);
        float panel6W = Math.min(innerW * 0.44f, 520.0f);
        this.e.set((w - panel6W) / 2.0f, gap, (w + panel6W) / 2.0f, (float) panelH[6] / (float) panelW[6] * panel6W + gap);
    }

    // Copies one menu panel under its lock and draws it with an opacity. Suggested name: drawPanel.
    public final void b(Canvas canvas, int panel, Rect src, RectF dst, float alpha) {
        J4 menu = this.q.a;
        menu.getClass();
        Bitmap panelBitmap = panel >= 0 && panel < 8 ? menu.g1[panel] : null;
        if (panelBitmap == null) {
            return;
        }
        Bitmap copy = this.o[panel];
        if (copy == null || copy.getWidth() != panelBitmap.getWidth() || copy.getHeight() != panelBitmap.getHeight()) {
            Bitmap[] copies = this.o;
            Bitmap created = Bitmap.createBitmap(panelBitmap.getWidth(), panelBitmap.getHeight(), Bitmap.Config.ARGB_8888);
            copies[panel] = created;
            copy = created;
        }
        synchronized (panelBitmap) {
            (new Canvas(copy)).drawBitmap(panelBitmap, src, src, this.p);
        }
        this.a.setAlpha(Math.max(0, Math.min(255, (int) (alpha * 255.0f))));
        canvas.drawBitmap(copy, src, dst, this.a);
    }

    // Changes a view position to a panel position and sends it to the menu (panel 3 keyboard, 1 dock, 2 main, -1 none). Suggested name: sendPointer.
    public final void c(float x, float y, boolean pressed, float scroll) {
        int panel;
        float outX;
        float outY;
        L1: {
            float px;
            float py;
            L2: {
                this.a(this.getWidth(), this.getHeight());
                if (this.k > 0.5f) {
                    RectF keyboardDst = this.d;
                    if (keyboardDst.contains(x, y)) {
                        Rect keyboardSrc = this.h;
                        float keyboardLeft = (float) keyboardSrc.left;
                        px = (x - keyboardDst.left) / keyboardDst.width() * (float) keyboardSrc.width() + keyboardLeft;
                        float keyboardTop = (float) keyboardSrc.top;
                        py = (y - keyboardDst.top) / keyboardDst.height() * (float) keyboardSrc.height() + keyboardTop;
                        panel = 3;
                        break L2;
                    }
                }
                RectF dockDst = this.c;
                if (!dockDst.contains(x, y)) {
                    if (this.j > 0.5f) {
                        RectF mainDst = this.b;
                        if (mainDst.contains(x, y)) {
                            Rect mainSrc = this.f;
                            float mainLeft = (float) mainSrc.left;
                            px = (x - mainDst.left) / mainDst.width() * (float) mainSrc.width() + mainLeft;
                            float mainTop = (float) mainSrc.top;
                            py = (y - mainDst.top) / mainDst.height() * (float) mainSrc.height() + mainTop;
                            panel = 2;
                            break L2;
                        }
                    }
                    panel = -1;
                    outX = 0.0f;
                    outY = 0.0f;
                    break L1;
                }
                Rect dockSrc = this.g;
                float dockLeft = (float) dockSrc.left;
                px = (x - dockDst.left) / dockDst.width() * (float) dockSrc.width() + dockLeft;
                float dockTop = (float) dockSrc.top;
                py = (y - dockDst.top) / dockDst.height() * (float) dockSrc.height() + dockTop;
                panel = 1;
            }
            outX = px;
            outY = py;
        }
        this.q.a.o6(panel, outX, outY, pressed, scroll);
    }

    // Draws main panel, dock, keyboard and panel 6, in this order. Suggested name: onDraw.
    public final void onDraw(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        OverlayActivity activity = this.q;
        J4 menu = activity.a;
        if (menu == null) {
            return;
        }
        if (menu.x4()) {
            // LEFT OUT: Steam
        }
        this.a(this.getWidth(), this.getHeight());
        float mainAlpha = this.j;
        if (mainAlpha > 0.01f) {
            this.b(canvas, 2, this.f, this.b, mainAlpha);
        }
        this.b(canvas, 1, this.g, this.c, 1.0f);
        float keyboardAlpha = this.k;
        if (keyboardAlpha > 0.01f) {
            this.b(canvas, 3, this.h, this.d, keyboardAlpha);
        }
        float panel6Alpha = this.l;
        if (!(panel6Alpha > 0.01f)) {
            return;
        }
        this.b(canvas, 6, this.i, this.e, panel6Alpha);
    }

    // Mouse wheel. Suggested name: onGenericMotionEvent.
    public final boolean onGenericMotionEvent(MotionEvent event) {
        if (event.getActionMasked() != 8) {
            return super.onGenericMotionEvent(event);
        }
        float scroll = event.getAxisValue(9);
        this.c(event.getX(), event.getY(), this.m, scroll);
        return true;
    }

    // Hover moves the pointer; hover exit removes it when nothing is pressed. Suggested name: onHoverEvent.
    public final boolean onHoverEvent(MotionEvent event) {
        int actionMasked = event.getActionMasked();
        if (actionMasked == 10) {
            if (this.m) {
                return true;
            }
            this.q.a.o6(-1, 0.0f, 0.0f, false, 0.0f);
            return true;
        }
        if (actionMasked != 7 && actionMasked != 9) {
            return super.onHoverEvent(event);
        }
        this.c(event.getX(), event.getY(), this.m, 0.0f);
        return true;
    }

    // Touch down, move and up. Suggested name: onTouchEvent.
    public final boolean onTouchEvent(MotionEvent event) {
        int actionMasked = event.getActionMasked();
        if (actionMasked == 0) {
            this.m = true;
            this.c(event.getX(), event.getY(), true, 0.0f);
            return true;
        }
        if (actionMasked == 2) {
            this.c(event.getX(), event.getY(), this.m, 0.0f);
            return true;
        }
        if (actionMasked != 1 && actionMasked != 3) {
            return super.onTouchEvent(event);
        }
        this.m = false;
        this.c(event.getX(), event.getY(), false, 0.0f);
        return true;
    }
}
