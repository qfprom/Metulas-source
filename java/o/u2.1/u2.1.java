package o;

import com.stormwiwormpi.metulas.MainActivity;

// On-screen stick: 0 = move, 1 = look. Suggested name: PhoneStickListener.
// The class name is o.u2; the folder has the suffix .1 because Windows ignores the letter case.
public final class u2 {
    public final int a;

    // Stores the values.
    public u2(int n) {
        this.a = n;
    }

    // Passes the stick position to the native layer. Suggested name: onStick.
    public final void a(float f, float f2) {
        switch (this.a) {
            case 0: {
                MainActivity.nativePhoneMoveStick(f, f2);
                return;
            }
            default: {
                MainActivity.nativePhoneLookStick(f, f2);
                return;
            }
        }
    }
}
