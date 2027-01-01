package o;

import android.graphics.RectF;

/**
 * One entry of a home panel. Suggested name: PanelItem. a=id, b=rectangle, c/d=flags, e/f=values set by other classes.
 */
public final class S0 {
    public final String a;
    public final RectF b;
    public boolean c;
    public boolean d;
    public float e;
    public float f;

    // Stores rectangle and id.
    public S0(RectF rect, String id) {
        this.a = id;
        this.b = rect;
    }
}
