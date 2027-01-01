// FRAGMENT
// Multiplies the alpha of an ARGB colour by a factor that is limited to 0..1.
// Suggested name: multiplyAlpha
public static int C6(int color, float factor) {
    return color & 0xFFFFFF | Math.max(0, Math.min(255, Math.round(Math.max(0.0f, Math.min(1.0f, factor)) * (float) (color >>> 24 & 255)))) << 24;
}
