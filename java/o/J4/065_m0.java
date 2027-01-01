// FRAGMENT
// Moves a value towards a target by at most one step. Suggested name: approach
public static float m0(float value, float target, float step) {
    if (value < target) {
        return Math.min(target, value + step);
    }
    return Math.max(target, value - step);
}
