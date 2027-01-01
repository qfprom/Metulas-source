package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import java.io.File;
import java.util.Collections;
import java.util.List;

// Decompiled from o/N1. Names are the obfuscated ones.
// Gallery: screenshots and videos. Suggested name: MediaLibrary.
public final class N1 {
    public final O3 a; // called after each change
    public volatile List b; // list of E1
    public volatile boolean c; // scan is running

    // Empty list.
    public N1(O3 o3Obj) {
        this.b = Collections.EMPTY_LIST;
        this.a = o3Obj;
    }

    // Folders with screenshots and videos.
    public static File[] a() {
        File file = Environment.getExternalStorageDirectory();
        return new File[]{new File(file, "Oculus/Screenshots"), new File(file, "Oculus/VideoShots"), new File(file, "Pictures/Oculus"), new File(file, "Movies/Oculus")};
    }

    // Loads a picture that is at most about p1 pixels wide or high.
    public static Bitmap b(File file, int maxSize) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        int n = 1;
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        while ((Math.max(options.outWidth, options.outHeight) / n) > maxSize) {
            n = n * 2;
        }
        BitmapFactory.Options options2 = new BitmapFactory.Options();
        options2.inSampleSize = n;
        return BitmapFactory.decodeFile(file.getPath(), options2);
    }

    // Starts a scan in a thread (D, job 5).
    public final void c() {
        if (!this.c) {
            this.c = true;
            new Thread(new D(this, 5), "v44-media").start();
            return;
        }
    }
}
