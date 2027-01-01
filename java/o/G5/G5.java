package o;

import java.util.LinkedHashMap;
import java.util.Map;

// Decompiled from o/G5. Names are the obfuscated ones.
// Picture cache of the store: at most 40 entries, oldest use goes first.
public final class G5 extends LinkedHashMap {
    public final I5 a;

    // 48 entries, load factor 0.75, access order.
    public G5(I5 store) {
        super(48, 0.75f, true);
        this.a = store;
    }

    // Removes the oldest picture and clears it in the game.
    public final boolean removeEldestEntry(Map.Entry entry) {
        if (this.size() <= 40) {
            return false;
        }
        H5 game = (H5)this.a.i.get(entry.getKey());
        if (game != null) {
            game.E = null;
        }
        return true;
    }
}
