// FRAGMENT
// SteamVR only: runs the Steam Frame startup video and spinner; returns true when the boot animation is finished.
// The whole method belongs to the left-out Steam theme. It is kept complete because it is a listed method, not a branch.
// Suggested name: updateSteamBoot
public final boolean A7(long now, long startAt) {
    long time = SystemClock.uptimeMillis();
    if (now >= startAt) {
        int[] ints = J4.J9;
        int[] ints2 = J4.I9;
        if (!this.f0) {
            this.f0 = true;
            this.e0 = 0L;
            this.c0.f(this.X0, "steamvr/steamframe_startup.webm", this.a1.getBoolean("boot_sound", true) ? 1.0f : 0.0f, false);
            n1 objn1 = this.c0;
            Activity activity = this.X0;
            if (!"steamvr/steam_spinner_sheet.png".equals(objn1.E) || objn1.F) {
                objn1.E = "steamvr/steam_spinner_sheet.png";
                objn1.F = false;
                objn1.a.post(new O(objn1, activity, 11));
            }
            this.c0.e(0, new RectF(152.0f, 152.0f, 872.0f, 872.0f), (float) ints2[0], (float) ints[0]);
            R4(0);
        }
        boolean flag = true;
        long time2 = now - startAt;
        long time3 = this.c0.g;
        if (!this.c0.d && !this.c0.e) {
            if (time3 == 0L) {
                if (time2 < 4000L) {
                    flag = false;
                }
            } else if (time - time3 < (long) Math.max(3000, this.c0.k) + 700L) {
                flag = false;
            }
        }
        if (flag && this.e0 == 0L) {
            this.e0 = time;
            this.c0.e(0, new RectF(344.0f, 344.0f, 680.0f, 680.0f), (float) ints2[0], (float) ints[0]);
            this.c0.s = time;
        }
        v5 objv5 = this.d0;
        boolean flag2 = this.u0 && (objv5 == null || objv5.h) || time2 >= (objv5 == null ? 25000L : 60000L);
        if (flag && time - this.e0 >= 2000L && flag2) {
            this.c0.g();
            this.e0 = 0L;
            this.f0 = false;
            return true;
        }
        return false;
    }
    return false;
}
