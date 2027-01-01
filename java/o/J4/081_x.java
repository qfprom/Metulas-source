// FRAGMENT
// Window size button: steps the window scale i9 through 1.0, 1.2, 1.4 and sends it to the native side through r6.
// Suggested name: cycleWindowScale
public static void x(J4 menu) {
    menu.j9 = false;
    float oldScale = menu.i9;
    float newScale = oldScale >= 1.1f ? oldScale >= 1.3f ? 1.0f : 1.4f : 1.2f;
    menu.i9 = newScale;
    menu.r6(menu.N3, newScale);
    menu.R4(menu.N3);
}
