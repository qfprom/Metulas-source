package o;

import android.graphics.RectF;

// Dragging of a desktop window: by its title (a = 0) or by its corner. Phase 0 down, 1 move, 2 up.
// T0: L window being dragged, M and N start of the pointer, O start rectangle, P snap rectangle, J and K desktop size.
public final class P0 implements C4 {
    public final int a; // synthetic: which lambda
    public final S0 b;  // synthetic: the window
    public final T0 c;  // synthetic: the desktop

    public P0(T0 c, S0 b, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Empty. (none)
    private final void c(float p1, float p2, float p3) {
    }

    // Empty. (none)
    private final void d(float p1, float p2, float p3) {
    }

    // Second call of the interface C4; does nothing for both kinds. (none)
    public final void a(float p1, float p2, float p3) {
        int unused = this.a;
    }

    // One step of the drag. (onDrag)
    public final void b(int phase, float px, float py) {
        T0 desk = this.c;
        S0 window = this.b;
        switch (this.a) {
            case 0:
                move(desk, window, phase, px, py);
                return;
            default:
                resize(desk, window, phase, px, py);
                return;
        }
    }

    // Not a method in the app: case 0 of b. Moves the window; at the top edge it fills the desktop, at the left and
    // right edge it takes one half.
    private static void move(T0 desk, S0 window, int phase, float px, float py) {
        if (phase == 0) {
            desk.C(window);
            desk.L = window;
            desk.M = px;
            desk.N = py;
            desk.P = null;
            desk.O = window.c ? null : new RectF(window.b);
            desk.i();
            return;
        }
        if (phase == 1 && desk.L == window) {
            float dx = px - desk.M;
            float dy = py - desk.N;
            RectF frame = window.b;
            if (window.c) { // full size: free it after 24 pixels, centred on the pointer
                if (Math.hypot(dx, dy) < 24.0) {
                    return;
                }
                window.c = false;
                float half = frame.width() / 2.0f;
                float height = frame.height();
                frame.set(px - half, 0.0f, half + px, height);
                desk.O = new RectF(frame);
                desk.M = px;
                desk.N = py;
                desk.i();
                return;
            }
            if (desk.O == null) {
                return;
            }
            frame.set(desk.O);
            frame.offset(dx, Math.max(-desk.O.top, dy));
            float atX = desk.O.left + px; // positions are relative to the window
            float atY = desk.O.top + py;
            RectF snap = null;
            if (atY < 4.0f && dy < -10.0f) {
                snap = new RectF(0.0f, 0.0f, desk.J, desk.K);
            } else if (atX < 24.0f) {
                snap = new RectF(0.0f, 0.0f, desk.J / 2.0f, desk.K);
            } else if (atX > desk.J - 24.0f) {
                snap = new RectF(desk.J / 2.0f, 0.0f, desk.J, desk.K);
            }
            desk.P = snap;
            desk.i();
            return;
        }
        if (phase != 2) {
            desk.getClass();
            return;
        }
        if (desk.L != window) {
            return;
        }
        if (desk.P != null) {
            if (desk.P.width() > desk.J - 1.0f) {
                window.b.set(desk.O); // keeps the old place for later
                window.c = true;
            } else {
                window.b.set(desk.P);
            }
            desk.a.Y0.g("sv_select.ogg");
        }
        desk.L = null;
        desk.P = null;
        desk.F();
        desk.i();
    }

    // Not a method in the app: the other case of b. Smallest size 420 x 260, for the calculator 280 x 400.
    private static void resize(T0 desk, S0 window, int phase, float px, float py) {
        if (phase == 0) {
            desk.C(window);
            desk.L = window;
            desk.M = px;
            desk.N = py;
            desk.O = new RectF(window.b);
        } else if (phase == 1 && desk.L == window) {
            float minWidth = window.a.equals("calc") ? 280.0f : 420.0f;
            float minHeight = window.a.equals("calc") ? 400.0f : 260.0f;
            RectF frame = window.b;
            frame.right = Math.max(frame.left + minWidth, Math.min(desk.J, desk.O.right + px - desk.M));
            frame.bottom = Math.max(frame.top + minHeight, Math.min(desk.K, desk.O.bottom + py - desk.N));
            desk.i();
        } else if (phase == 2) {
            desk.L = null;
            desk.F();
            desk.i();
        } else {
            desk.getClass();
        }
    }
}
