package o;

import android.net.wifi.ScanResult;
import android.service.notification.StatusBarNotification;
import java.io.File;
import java.util.Comparator;

// Decompiled from o/n.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Comparator for 21 lists.
public final class n implements Comparator {
    public final int a;

    // Keeps the values for run().
    public n(int n) {
        this.a = n;
    }

    // Compares two entries; the order depends on a.
    public final int compare(Object left, Object right) {
        int n;
        int n2 = 1;
        switch (this.a) {
            case 0: {
                return ((s)left).b.compareToIgnoreCase(((s)right).b);
            }
            case 1: {
                File leftFile = (File)left;
                File rightFile = (File)right;
                if (leftFile.isDirectory() != rightFile.isDirectory()) {
                    if (leftFile.isDirectory()) {
                        n2 = -1;
                    }
                } else {
                    n2 = leftFile.getName().compareToIgnoreCase(rightFile.getName());
                }
                return n2;
            }
            case 2: {
                return ((s)left).b.compareToIgnoreCase(((s)right).b);
            }
            case 3: {
                return Long.compare(((File)right).lastModified(), ((File)left).lastModified());
            }
            case 4: {
                return ((File)left).getName().compareToIgnoreCase(((File)right).getName());
            }
            case 5: {
                return Long.compare(((E1)right).c, ((E1)left).c);
            }
            case 6: {
                return Long.compare(((StatusBarNotification)right).getPostTime(), ((StatusBarNotification)left).getPostTime());
            }
            case 7: {
                return Float.compare(((l2)right).a, ((l2)left).a);
            }
            case 8: {
                return Long.compare(((File)right).lastModified(), ((File)left).lastModified());
            }
            case 9: {
                return ((File)left).getName().compareTo(((File)right).getName());
            }
            case 10: {
                return ((E4)left).b.compareToIgnoreCase(((E4)right).b);
            }
            case 11: {
                return Long.compare(((Long)((Object[])right)[0]).longValue(), ((Long)((Object[])left)[0]).longValue());
            }
            case 12: {
                return ((s)left).b.compareToIgnoreCase(((s)right).b);
            }
            case 13: {
                return Integer.compare(((ScanResult)right).level, ((ScanResult)left).level);
            }
            case 14: {
                return ((String)((Object[])left)[1]).compareTo(((String)((Object[])right)[1]));
            }
            case 15: {
                return ((String[])left)[1].compareToIgnoreCase(((String[])right)[1]);
            }
            case 16: {
                return ((R4)left).b.compareToIgnoreCase(((R4)right).b);
            }
            case 17: {
                return Long.compare(((s)right).j, ((s)left).j);
            }
            case 18: {
                return Long.compare(((d5)right).g, ((d5)left).g);
            }
            case 19: {
                return Double.compare(((double[])right)[2], ((double[])left)[2]);
            }
            default: { // 20
                double[] doubles = (double[])left;
                double[] doubles2 = (double[])right;
                double d = doubles[0];
                double d2 = doubles2[0];
                if (d != d2) {
                    n = Double.compare(d, d2);
                } else {
                    n = Double.compare(doubles[1], doubles2[1]);
                }
                return n;
            }
        }
    }
}
