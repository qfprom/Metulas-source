package o;

import java.io.File;
import java.util.Comparator;

// Sorting of apps and of media files. Suggested name: LibraryComparator.
public final class i4 implements Comparator {
    public final int a; // kind
    public final int b; // sort order

    // Constructor: stores the values.
    public i4(int order, int kind) {
        this.a = kind;
        this.b = order;
    }

    // a 0: media files, otherwise apps. b is the sort order.
    public final int compare(Object first, Object second) {
        switch (this.a) {
            case 0: { // media files E1: size, size reversed, name, newest
                E1 e1 = (E1) first;
                E1 e12 = (E1) second;
                File file = e1.a;
                long time = file == null ? 0L : file.length();
                File file2 = e12.a;
                long time2 = file2 == null ? 0L : file2.length();
                int n = this.b;
                if (n == 0) {
                    return Long.compare(time2, time);
                }
                if (n == 1) {
                    return Long.compare(time, time2);
                }
                if (n != 2) {
                    return Long.compare(e12.c, e1.c);
                }
                File file3 = e1.a;
                String text = file3 == null ? "" : file3.getName();
                File file4 = e12.a;
                return text.compareToIgnoreCase(file4 == null ? "" : file4.getName());
            }
            default: { // apps s: by i, i reversed, name, by j
                s thes = (s) first;
                s thes2 = (s) second;
                int n2 = this.b;
                long time4;
                long time3;
                if (n2 == 0) {
                    time3 = thes2.i;
                    time4 = thes.i;
                } else {
                    if (n2 == 1) {
                        return Long.compare(thes.i, thes2.i);
                    }
                    if (n2 == 2) {
                        return thes.b.compareToIgnoreCase(thes2.b);
                    }
                    time3 = thes2.j;
                    time4 = thes.j;
                }
                return Long.compare(time3, time4);
            }
        }
    }
}
