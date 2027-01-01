// FRAGMENT
// Ease-out cubic of a value that is limited to 0..1.
// Suggested name: easeOutCubic.
public static float h3(float value) {
    float rest = 1.0f - Math.max(0.0f, Math.min(1.0f, value));
    return 1.0f - rest * rest * rest;
}
