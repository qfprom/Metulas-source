package o;

import android.graphics.Bitmap;
import java.io.File;
import java.net.HttpURLConnection;

/** One entry of the download list in Y0. Suggested name: DownloadEntry. */
public final class V0 {
    public final int a;                          // number made from "download." + key by l5.e, used as hit id
    public final String b;                       // key, for example "store." + id or "web." + address
    public final long c;                         // time of creation
    public volatile String d;                    // title
    public volatile String e;                    // package name
    public volatile Bitmap f;                    // icon
    public volatile File g;                      // finished file
    public volatile long h;                      // bytes done
    public volatile long i;                      // bytes total, -1 unknown
    public volatile long j;                      // set to 0 on finish and on error; UNSURE: speed (set elsewhere)
    public volatile long k;
    public volatile long l;                      // time of finish
    public volatile boolean m;                   // paused
    public volatile boolean n;                   // cancelled
    public volatile boolean o;                   // finished
    public volatile String p;                    // error text
    public volatile Runnable q;                  // retry action
    public volatile HttpURLConnection r;         // open connection
    public long s;

    // Constructor: key and title.
    public V0(String key, String title) {
        this.c = System.currentTimeMillis();
        this.i = -1L;
        this.b = key;
        this.d = title;
        this.a = l5.e("download." + key);
    }

    // True when finished, cancelled or failed. Suggested name: isOver.
    public final boolean a() {
        return this.o || this.n || this.p != null;
    }

    // Progress 0..100. Suggested name: percent.
    public final int b() {
        if (this.i > 0L) {
            return (int) Math.min(100L, this.h * 100L / this.i);
        }
        return this.o ? 100 : 0;
    }
}
