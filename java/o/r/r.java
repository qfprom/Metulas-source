package o;

import java.util.LinkedHashMap;
import java.util.Map;

// Two small caches: a = 0 keeps 48 entries (o.W4), any other 40 entries (o.t).
public final class r extends LinkedHashMap {
    public final int a; // synthetic

    public r(int size, float load, boolean byUse, int a) { // synthetic
        super(size, load, byUse);
        this.a = a;
    }

    // True when the oldest entry must go. (removeEldestEntry)
    public final boolean removeEldestEntry(Map.Entry eldest) {
        switch (this.a) {
            case 0:
                return size() > 48;
            default:
                return size() > 40;
        }
    }
}
