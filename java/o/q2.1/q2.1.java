package o;

import java.util.function.IntSupplier;

// Decompiled from o/q2.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Reads a switch of the quick settings as 0 or 1.
public final class q2 implements IntSupplier {
    public final int a;
    public final J2 b;

    // Keeps the values for run().
    public q2(J2 j2Obj, int n) {
        this.a = n;
        this.b = j2Obj;
    }

    // Returns the value of switch a.
    public final int getAsInt() {
        int n = this.a;
        J2 j2Obj = this.b;
        switch (n) {
            case 0: {
                return j2Obj.a.o ? 0 : 1;
            }
            case 1: {
                return j2Obj.a.q ? 1 : 0;
            }
            case 2: {
                return j2Obj.a.g ? 0 : 1;
            }
            case 3: {
                return j2Obj.a.n ? 0 : 1;
            }
            default: { // 4
                return j2Obj.a.p ? 0 : 1;
            }
        }
    }
}
