package o;

import android.graphics.RectF;

// State of one menu window. Suggested name: PanelState.
public final class I4 {
    public D4 a; // page
    public boolean b; // open
    public boolean c;
    public float d;
    public float e;
    public float f;
    public float g;
    public float h;
    public double i; // UNSURE: a time, starts at -10
    public int j;
    public int k;
    public int l;
    public int m;
    public int n; // width in pixels
    public int o; // height in pixels
    public z4 p;
    public String q;
    public RectF r;

    // Default: home page (D4.a), 1536 x 960.
    public I4() {
        this.a = D4.a;
        this.i = -10.0;
        this.j = -1;
        this.m = -1;
        this.n = 1536;
        this.o = 960;
    }
}
