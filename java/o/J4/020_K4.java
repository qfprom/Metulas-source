// FRAGMENT
// Mixes two ARGB colours, t is clamped to 0..1.
// Suggested name: lerpColor
public static int K4(float t, int from, int to) {
    float amount = Math.max(0.0f, Math.min(1.0f, t));
    int fromA = from >>> 24 & 255;
    int fromR = from >>> 16 & 255;
    int fromG = from >>> 8 & 255;
    int fromB = from & 255;
    return Math.round((float) ((to & 255) - fromB) * amount + (float) fromB) | (Math.round((float) ((to >>> 24 & 255) - fromA) * amount + (float) fromA) << 24 | Math.round((float) ((to >>> 16 & 255) - fromR) * amount + (float) fromR) << 16 | Math.round((float) ((to >>> 8 & 255) - fromG) * amount + (float) fromG) << 8);
}
