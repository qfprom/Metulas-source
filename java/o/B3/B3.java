package o;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

/** Orders of the app list. a = case, b = map or list with places; s: a = package, b = label, e = VR. */
public final class B3 implements Comparator {
    public final int a;
    public final Object b;

    public B3(Object places, int which) {
        this.a = which;
        this.b = places;
    }

    // Case 0: J4.z. Case 1: apps without J4.N7 number first, then flat apps first, then place in the map, then
    // label. Case 2: place in the list, then label.
    @Override
    public final int compare(Object first, Object second) {
        s one = (s) first;
        s two = (s) second;
        switch (this.a) {
            case 0:
                return J4.z((HashMap) this.b, one, two);
            case 1: {
                boolean oneSpecial = J4.N7(one) >= 0;
                boolean twoSpecial = J4.N7(two) >= 0;
                if (oneSpecial != twoSpecial) {
                    return oneSpecial ? 1 : -1;
                }
                if (one.e != two.e) {
                    return one.e ? 1 : -1;
                }
                HashMap places = (HashMap) this.b;
                Integer onePlace = (Integer) places.get(one.a);
                Integer twoPlace = (Integer) places.get(two.a);
                int oneValue = onePlace == null ? Integer.MAX_VALUE : onePlace;
                int twoValue = twoPlace == null ? Integer.MAX_VALUE : twoPlace;
                if (oneValue != twoValue) {
                    return Integer.compare(oneValue, twoValue);
                }
                return one.b.compareToIgnoreCase(two.b);
            }
            default: {
                ArrayList places = (ArrayList) this.b;
                int onePlace = places.indexOf(one.a);
                int twoPlace = places.indexOf(two.a);
                if (onePlace < 0) {
                    onePlace = Integer.MAX_VALUE;
                }
                if (twoPlace < 0) {
                    twoPlace = Integer.MAX_VALUE;
                }
                if (onePlace != twoPlace) {
                    return Integer.compare(onePlace, twoPlace);
                }
                return one.b.compareToIgnoreCase(two.b);
            }
        }
    }
}
