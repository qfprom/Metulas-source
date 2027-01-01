package o;

import android.graphics.RectF;
import android.os.SystemClock;

/**
 * Touch pad and text area handlers of the home panel. Suggested name: PanelPointer. a=kind (0 touch pad), b=panel.
 * Same name for a field and a method: b.
 */
public final class N0 implements C4 {
    public final int a;
    public final T0 b;

    // Stores the captured values.
    public N0(T0 panel, int kind) {
        this.a = kind;
        this.b = panel;
    }

    // Empty method; no smali file calls it. Suggested name: none.
    private final void c(float x, float y, float amount) {
    }

    // Scroll on the touch pad: one wheel step per 120 units. Suggested name: onScroll.
    public final void a(float x, float y, float amount) {
        switch (this.a) {
            case 0: {
                if (this.b.b.a != 6) {
                    return;
                }
                k0 mouse = this.b.b;
                int delta = Math.round(amount * 26.0f);
                float nx = x / this.b.v.width();
                float ny = y / this.b.v.height();
                mouse.n = nx;
                mouse.o = ny;
                int sum = mouse.l + delta;
                mouse.l = sum;
                int steps = sum / 120;
                if (steps == 0) {
                    return;
                }
                mouse.l = sum - steps * 120;
                mouse.c(Math.max(-127, Math.min(127, steps)));
                return;
            }
            default:
                return;
        }
    }

    // Touch pad: tap is a click, two taps within 500 ms use the same place, 550 ms hold is a right click, a move over 14 px drags. The other kind only
    // removes the focus. Suggested name: onPointer.
    public final void b(int action, float x, float y) {
        switch (this.a) {
            case 0: {
                if (this.b.b.a == 6) {
                    T0 panel = this.b;
                    RectF pad = panel.v;
                    if (pad == null) {
                        return;
                    }
                    k0 mouse;
                    L1: {
                        float width = pad.width();
                        float height = panel.v.height();
                        long now = SystemClock.uptimeMillis();
                        mouse = panel.b;
                        if (action == 3) {
                            if (now - panel.C < 16L) {
                                return;
                            }
                        } else {
                            if (action == 0) {
                                panel.e = 0;
                                float startX;
                                float startY;
                                if (now - panel.B < 500L && Math.hypot((double) (x - panel.y), (double) (y - panel.z)) < 26.0) {
                                    startX = panel.y;
                                    startY = panel.z;
                                } else {
                                    startX = x;
                                    startY = y;
                                }
                                panel.w = startX;
                                panel.x = startY;
                                panel.A = now;
                                panel.D = 1;
                                mouse.n = startX / width;
                                mouse.o = startY / height;
                                break L1;
                            }
                            int dragState = panel.D;
                            if (action != 1) {
                                if (dragState == 2) {
                                    mouse.a(x / width, y / height, (panel.u ? 1 : 0), false);
                                    panel.u = false;
                                } else if (dragState == 1) {
                                    boolean rightButton = panel.u;
                                    float clickX = panel.w / width;
                                    float clickY = panel.x / height;
                                    mouse.a(clickX, clickY, (rightButton ? 1 : 0), true);
                                    mouse.a(clickX, clickY, (rightButton ? 1 : 0), false);
                                    panel.u = false;
                                    panel.y = panel.w;
                                    panel.z = panel.x;
                                    panel.B = now;
                                }
                                panel.D = 0;
                                panel.i();
                                return;
                            }
                            if (dragState == 1 && Math.hypot((double) (x - panel.w), (double) (y - panel.x)) > 14.0) {
                                panel.D = 2;
                                mouse.a(panel.w / width, panel.x / height, (panel.u ? 1 : 0), true);
                            } else if (panel.D == 1 && now - panel.A > 550L) {
                                panel.D = 3;
                                float holdX = panel.w / width;
                                float holdY = panel.x / height;
                                k0 mouse2 = panel.b;
                                mouse2.a(holdX, holdY, 1, true);
                                mouse2.a(holdX, holdY, 1, false);
                                panel.a.Y0.g("sv_select.ogg");
                            }
                            if (panel.D != 2) {
                                return;
                            }
                            if (now - panel.C < 12L) {
                                return;
                            }
                        }
                        panel.C = now;
                        mouse.n = x / width;
                        mouse.o = y / height;
                    }
                    mouse.c(0);
                    return;
                }
                if (action != 0) {
                    return;
                }
                T0 panel2 = this.b;
                panel2.e = 0;
                panel2.E = SystemClock.uptimeMillis();
                this.b.i();
                return;
            }
            default: {
                if (action != 0) {
                    return;
                }
                T0 panel3 = this.b;
                if (panel3.e == 0) {
                    return;
                }
                panel3.e = 0;
                panel3.i();
                return;
            }
        }
    }
}
