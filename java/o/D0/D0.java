package o;

import java.io.File;
import java.io.IOException;

/** Lambdas: run deletes (a = other) or makes (a = 0) a folder; b sets a value in M1. Suggested name: FolderTask. */
public final class D0 implements R0, H4 {
    public final int a;
    public final Object b;

    // Keeps the file or M1 and the case number.
    public D0(Object target, int which) {
        this.a = which;
        this.b = target;
    }

    // Hands the value of a slider to M1 through S2 case 2. Suggested name: set.
    @Override
    public void b(float value) {
        M1 player = (M1) this.b;
        player.a.f(new S2(player, value, 2));
    }

    // 0 makes the folder, other calls T0.h; an error if it does not work.
    @Override
    public void run() throws IOException {
        switch (this.a) {
            case 0:
                if (!((File) this.b).mkdir()) {
                    throw new IOException();
                }
                return;
            default:
                if (!T0.h((File) this.b)) {
                    throw new IOException();
                }
        }
    }
}
