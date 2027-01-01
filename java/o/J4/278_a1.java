// FRAGMENT
// Tick of a running app, at most every 250 ms: stores the time in Z2 and Y2 and posts the job R2(..., 2).
// Suggested name: tickRunningApp
public final void a1(int token) {
    long now = SystemClock.uptimeMillis();
    if (e5 && !j3 && c3.get() == token && now - Z2 >= 250L) {
        Z2 = now;
        Y2 = now;
        b3.post(new R2(this, token, 2));
    }
}
