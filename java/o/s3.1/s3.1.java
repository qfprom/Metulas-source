package o;

import java.util.function.IntBinaryOperator;

/** Lambda: bitwise or. */
public final class s3 implements IntBinaryOperator {
    // left | right
    @Override
    public final int applyAsInt(int left, int right) {
        return left | right;
    }
}
