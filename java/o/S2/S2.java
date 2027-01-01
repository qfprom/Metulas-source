package o;

// Slider actions: 0 = J4.m8 with panel 5, 1 = J4.L6 with the current panel, other = seek in a video.
public final /* synthetic */ class S2 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;
    public final /* synthetic */ float c;

    // Stores target, value and action.
    public /* synthetic */ S2(Object target, float value, int action) {
        this.a = action;
        this.b = target;
        this.c = value;
    }

    // Runs the action.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 menu = (J4) this.b;
                menu.m8 = this.c;
                menu.Y0.g("sfx_release_main.ogg");
                menu.R4(5);
                return;
            }
            case 1: {
                J4 menu = (J4) this.b;
                menu.L6 = this.c;
                menu.R4(menu.N3);
                return;
            }
            default: {
                M1 video = (M1) this.b;
                if (video.b != null && video.e) {
                    video.b.seekTo((int) (Math.max(0.0f, Math.min(1.0f, this.c)) * (float) video.f));
                }
                return;
            }
        }
    }
}
