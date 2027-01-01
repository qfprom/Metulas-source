// FRAGMENT
// Posts the delayed job F3(..., 7) after 0, 120, 320 and 620 ms on the main thread.
// Suggested name: postDelayedRefreshes (lambda body)
public static void a0(J4 self) {
    Handler handler = new Handler(Looper.getMainLooper());
    int[] delays = new int[]{0, 120, 320, 620};
    for (int index = 0; index < 4; index++) {
        int delay = delays[index];
        handler.postDelayed(new F3(self, delay, 7), (long) delay);
    }
}
