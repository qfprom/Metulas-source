package o;

import java.util.function.BiFunction;

/**
 * Adds two Integer values, for Map.merge. Suggested name: SumIntegers.
 */
public final class K4 implements BiFunction {

    // Returns p1 + p2.
    public final Object apply(Object left, Object right) {
        return Integer.valueOf(Integer.sum(((Integer) left).intValue(), ((Integer) right).intValue()));
    }
}
