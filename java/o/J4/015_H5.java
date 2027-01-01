// FRAGMENT
// Holds back the app closer for the given time in milliseconds (aa = end, ba = start) and forgets the app to close.
// Suggested name: suppressAppCloser
public static void H5(long durationMs) {
    long now = System.currentTimeMillis();
    J4.ba = now;
    J4.aa = now + durationMs;
    J4 menu = J4.Z9;
    if (menu == null) {
        return;
    }
    menu.V2 = null;
}
