package o;

import android.webkit.WebView;

// Two web browser tab tasks. Suggested name: BrowserTabTask.
public final class P implements Runnable {
    public final int a;
    public final f0 b;
    public final c0 c;

    // Constructor: stores the values.
    public P(f0 browser, c0 tab, int kind) {
        this.a = kind;
        this.b = browser;
        this.c = tab;
    }

    // 0: destroys the tab. 1: runs the WebXR helper script and asks the page to enter VR.
    public final void run() {
        switch (this.a) {
            case 0: { // destroy the tab
                f0 thef0 = this.b;
                thef0.getClass();
                c0 thec0 = this.c;
                WebView webView = thec0.a;
                if (webView == null) {
                    return;
                }
                thef0.f.removeView(webView);
                thec0.a.destroy();
                break;
            }
            default: { // enter VR
                f0 thef02 = this.b;
                thef02.getClass();
                c0 thec02 = this.c;
                WebView webView2 = thec02.a;
                if (webView2 == null) {
                    return;
                }
                webView2.evaluateJavascript(thef02.v, null);
                thec02.a.evaluateJavascript("window.__metulasTryEnterVr ? window.__metulasTryEnterVr() : 'none'", new X());
                break;
            }
        }
    }
}
