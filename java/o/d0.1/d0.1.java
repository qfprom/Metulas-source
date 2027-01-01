package o;

import android.webkit.WebView;
import android.widget.FrameLayout;

/** Size of the browser page. a = case, b = e0 (a = tab c0, b = browser f0). */
public final class d0 implements Runnable {
    public final int a;
    public final e0 b;

    public d0(e0 client, int which) {
        this.a = which;
        this.b = client;
    }

    // Case 0: current page size f0.n x f0.o. Case 1: 2048 x 1024.
    @Override
    public final void run() {
        WebView view = this.b.a.a;
        if (view == null) {
            return;
        }
        if (this.a == 0) {
            view.setLayoutParams(new FrameLayout.LayoutParams(this.b.b.n, this.b.b.o));
        } else {
            view.setLayoutParams(new FrameLayout.LayoutParams(2048, 1024));
        }
    }
}
