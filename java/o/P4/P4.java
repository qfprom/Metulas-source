package o;

import java.util.Comparator;

/** Order of friends: seen in the last 75 seconds first, then by name. Suggested name: FriendOrder. */
public final class P4 implements Comparator {
    public final long a; // time now

    // Keeps the time.
    public P4(long now) {
        this.a = now;
    }

    // Compares two R4.
    @Override
    public final int compare(Object left, Object right) {
        R4 first = (R4) left;
        R4 second = (R4) right;
        boolean firstHere = first.g > 0L && this.a - first.g < 75000L;
        boolean secondHere = second.g > 0L && this.a - second.g < 75000L;
        if (firstHere != secondHere) {
            return firstHere ? -1 : 1;
        }
        return first.b.compareToIgnoreCase(second.b);
    }
}
