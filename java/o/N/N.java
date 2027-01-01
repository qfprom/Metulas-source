package o;

import android.webkit.WebView;

// Decompiled from o/N. Names are the obfuscated ones.
// Runnable for browser buttons.
public final class N implements Runnable {
    public final int a;
    public final c0 b;

    // Keeps the values for run().
    public N(c0 c0Obj, int n) {
        this.a = n;
        this.b = c0Obj;
    }

    // 0: reload or stop; 1: back; 2: forward.
    public final void run() {
        switch (this.a) {
            case 0: {
                c0 c0Obj3 = this.b;
                if (c0Obj3 != null && c0Obj3.a != null) {
                    boolean flag = c0Obj3.g;
                    WebView webView3 = c0Obj3.a;
                    if (flag) {
                        webView3.stopLoading();
                    } else {
                        webView3.reload();
                    }
                }
                return;
            }
            case 1: {
                c0 c0Obj2 = this.b;
                if (c0Obj2 != null) {
                    WebView webView2 = c0Obj2.a;
                    if (webView2 != null && webView2.canGoForward()) {
                        c0Obj2.a.goForward();
                    }
                }
                return;
            }
            default: { // 2
                c0 c0Obj = this.b;
                if (c0Obj != null) {
                    WebView webView = c0Obj.a;
                    if (webView != null && webView.canGoBack()) {
                        c0Obj.a.goBack();
                    }
                }
                return;
            }
        }
    }
}
