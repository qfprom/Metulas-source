package o;

import com.stormwiwormpi.metulas.MainActivity;

// Calls from the native layer on the main thread: 0 = drag sounds, 1 = button press. Suggested name: NativeEventAction.
// The class name is o.t1; the folder has the suffix .1 because Windows ignores the letter case.
public final class t1 implements Runnable {
    public final int a;
    public final MainActivity b;
    public final int c;

    // Stores the values.
    public t1(MainActivity mainActivity, int n, int n2) {
        this.a = n2;
        this.b = mainActivity;
        this.c = n;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                J4 shell = this.b.a;
                V4 sounds = shell.Y0;
                if (this.c == 0) {
                    sounds.g("sfx_release_main.ogg");
                    shell.r5();
                    return;
                }
                String str2;
                float f;
                block1: {
                    if (this.c != 1) {
                        String str;
                        if (this.c == 2) {
                            str = "sfx_grab.ogg";
                        } else {
                            if (this.c != 3) {
                                if (this.c != 4) {
                                    return;
                                }
                                str2 = "sv_swipe.ogg";
                                f = 0.9f;
                                break block1;
                            }
                            str = "sfx_drop.ogg";
                        }
                        sounds.g(str);
                        return;
                    }
                    str2 = "sfx_hover.ogg";
                    f = 0.45f;
                }
                sounds.f(f, str2, true);
                return;
            }
            default: {
                J4 shell2 = this.b.a;
                if (shell2.I1 && shell2.D7() && shell2.J0 <= 100 && !shell2.h5.a() && !shell2.i5.b()) {
                    shell2.d0.e("window.__press", new Object[]{this.c});
                    return;
                }
                if (this.c != 4) {
                    return;
                }
                shell2.s0();
                return;
            }
        }
    }
}
