package o;

import java.io.File;
import java.io.IOException;

/**
 * Moves or copies a file. Suggested name: FileMoveJob. a=move, b=source, c=target.
 */
public final class M0 implements R0 {
    public final boolean a;
    public final File b;
    public final File c;

    // Stores the captured values.
    public M0(File source, File target, boolean move) {
        this.a = move;
        this.b = source;
        this.c = target;
    }

    // Tries a rename first, then copies and, for a move, deletes the source. Suggested name: run.
    public final void run() throws java.io.IOException {
        File target = this.c;
        boolean move = this.a;
        File source = this.b;
        if (move && source.renameTo(target)) {
            return;
        }
        try {
            T0.g(source, target);
            if (!move) {
                return;
            }
        } catch (Exception exception) {
            T0.h(target);
            throw exception;
        }
        if (T0.h(source)) {
            return;
        }
        throw new IOException();
    }
}
