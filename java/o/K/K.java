package o;

import android.webkit.WebView;

/**
 * Long press in a web page: checks for a text field. Suggested name: WebEditCheck. a=step, b=page, c=action.
 */
public final class K implements Runnable {
    public final int a;
    public final c0 b;
    public final v3 c;

    // Stores the captured values.
    public K(c0 page, v3 action, int step) {
        this.a = step;
        this.b = page;
        this.c = action;
    }

    // Step 0: runs the action when the touched element is an edit field (type 9). Other: starts step 0 after 180 ms. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                WebView.HitTestResult hitTestResult = this.b.a.getHitTestResult();
                if (hitTestResult == null) {
                    return;
                }
                if (hitTestResult.getType() != 9) {
                    return;
                }
                this.c.run();
                return;
            }
            default: {
                c0 page = this.b;
                if (page == null) {
                    return;
                }
                WebView webView = page.a;
                if (webView == null) {
                    return;
                }
                webView.postDelayed(new K(page, this.c, 0), 180L);
                return;
            }
        }
    }
}
