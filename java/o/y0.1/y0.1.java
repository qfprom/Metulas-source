package o;

import java.io.File;
import java.io.FilenameFilter;

/** File filters, chosen by a. Suggested name: NameFilter. */
public final class y0 implements FilenameFilter {
    public final int a;

    // Keeps the case number.
    public y0(int which) {
        this.a = which;
    }

    // 0 takes files that are not hidden; other takes still_*.net.
    @Override
    public final boolean accept(File folder, String name) {
        switch (this.a) {
            case 0:
                return !name.startsWith(".");
            default:
                return name.startsWith("still_") && name.endsWith(".net");
        }
    }
}
