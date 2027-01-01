package o;

import java.io.File;
import java.util.Comparator;

/** Orders of J4. a = case, b = J4. J4.I0 compares two files in the chosen order. */
public final class J3 implements Comparator {
    public final int a;
    public final J4 b;

    public J3(J4 app, int which) {
        this.a = which;
        this.b = app;
    }

    // Case 0: friends (E4). Case 1: files. Case 2: entries E1 by their file.
    @Override
    public final int compare(Object first, Object second) {
        switch (this.a) {
            case 0:
                return J4.e(this.b, (E4) first, (E4) second);
            case 1:
                return this.b.I0((File) first, (File) second, true);
            default:
                return this.b.I0(((E1) first).a, ((E1) second).a, false);
        }
    }
}
