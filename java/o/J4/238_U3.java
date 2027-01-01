// FRAGMENT
// Handles a fast second press of home: starts the app again or checks the return to home after 240 ms.
// Suggested name: handleQuickReturn.
public final void U3() {
    long now = SystemClock.uptimeMillis();
    if (now - this.f3 <= 1200L && now - this.g3 >= 1200L) {
        this.g3 = now;
        String packageName = this.h3;
        if (packageName == null || now - this.i3 >= 1500L) {
            if (this.e5 && !this.j3) {
                int launch = this.c3.get();
                this.a1(launch);
                this.b3.postDelayed(new F3(this, launch, 5), 240L);
            }
        } else {
            this.h3 = null;
            if (!this.j3 && !this.j6) {
                s app = this.D3(packageName);
                if (app != null) {
                    this.P5(new o3(this, app, 16));
                }
            }
        }
    }
}
