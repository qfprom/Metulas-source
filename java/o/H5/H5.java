package o;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.Locale;

// One game of the store with its texts, price and download state. (StoreApp)
// Field meanings known from the methods here: e price text, j first part of the category line, o price as number,
// r multiplayer, s co-op, t sitting, u standing, v roomscale, y download runs, z percent, C more categories.
public final class H5 {
    public volatile String A;
    public volatile V0 B;
    public final ArrayList C = new ArrayList();
    public final ArrayList D = new ArrayList();
    public volatile Bitmap E;
    public String a;
    public String b;
    public String c;
    public String d;
    public String e;
    public String f;
    public String g;
    public String h;
    public String i;
    public String j;
    public String k;
    public String l;
    public String m;
    public String n;
    public double o;
    public float p;
    public int q;
    public boolean r;
    public boolean s;
    public boolean t;
    public boolean u;
    public boolean v;
    public boolean w;
    public boolean x;
    public volatile boolean y;
    public volatile int z;

    public H5() {
    }

    // Play positions as text. (playModes)
    public final String a() {
        StringBuilder text = new StringBuilder();
        if (this.t) {
            text.append("Sitting");
        }
        if (this.u) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append("Standing");
        }
        if (this.v) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append("Roomscale");
        }
        return text.length() == 0 ? "Sitting, Standing" : text.toString();
    }

    // Numbers of players as text. (players)
    public final String b() {
        if (this.r && this.s) {
            return "Single User, Multiplayer, Co-op";
        }
        if (this.r) {
            return "Single User, Multiplayer";
        }
        return "Single User";
    }

    // Text of the price button: percent during a download, "Free", or the price. (priceLabel)
    public final String c() {
        if (this.y) {
            return o.a.e(this.z, "%"); // class o.a; "o" is also a field of this class
        }
        if (this.o <= 0.001) {
            return "Free";
        }
        String price = this.e;
        if (price != null && !price.isEmpty() && !price.equals("0.00") && !price.equals("\u20ac0.00") && !price.equals("$0.00")) {
            return price;
        }
        return String.format(Locale.US, "$%.2f", Double.valueOf(this.o));
    }

    // Category line: j, then " | " and the first entry of C. (categoryLine)
    public final String d() {
        String first = this.C.isEmpty() ? "" : (String) this.C.get(0);
        if (first.isEmpty()) {
            return this.j;
        }
        return o.a.n(this.j, " | ", first); // class o.a
    }
}
