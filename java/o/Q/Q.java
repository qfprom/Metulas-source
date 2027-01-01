package o;

import android.webkit.WebView;

// Work on a browser tab: 0 = load an address, other = run a script.
public final /* synthetic */ class Q implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ c0 b;
    public final /* synthetic */ String c;

    // Stores tab, text and action.
    public /* synthetic */ Q(c0 tab, String text, int action) {
        this.a = action;
        this.b = tab;
        this.c = text;
    }

    // Does nothing when the tab has no WebView any more.
    @Override
    public final void run() {
        WebView web = this.b.a;
        if (web == null) {
            return;
        }
        switch (this.a) {
            case 0:
                web.loadUrl(this.c);
                return;
            default:
                web.evaluateJavascript(this.c, null);
                return;
        }
    }
}
