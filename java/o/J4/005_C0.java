// FRAGMENT
// Clamps a value to 0..1.
// Suggested name: clamp01
public static float C0(float value) {
    return Math.max(0.0f, Math.min(1.0f, value));
}
