package o;

import java.io.File;
import java.io.IOException;

/** Renames file a to b; R0 = action that may fail with an exception. */
public final class E0 implements R0 {
    public final File a;
    public final File b;

    public E0(File from, File to) {
        this.a = from;
        this.b = to;
    }

    // IOException without text when it fails.
    @Override
    public final void run() throws IOException {
        if (!this.a.renameTo(this.b)) {
            throw new IOException();
        }
    }
}
