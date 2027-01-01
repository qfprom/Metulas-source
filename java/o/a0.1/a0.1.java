package o;

import android.graphics.Bitmap;
import android.os.Message;
import android.view.View;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.FrameLayout;

// Decompiled from o/a0.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Browser window events of one tab.
public final class a0 extends WebChromeClient {
    public final c0 a;
    public final f0 b;

    // Keeps the values for run().
    public a0(f0 f0Obj, c0 c0Obj) {
        this.a = c0Obj;
        this.b = f0Obj;
    }

    // Opens a link in a new tab; otherwise waits with a temporary WebView for the address.
    public final boolean onCreateWindow(WebView webView, boolean flag, boolean flag2, Message message) {
        String text;
        WebView.HitTestResult hitTestResult = webView.getHitTestResult();
        if (hitTestResult != null) {
            text = hitTestResult.getExtra();
        } else {
            text = null;
        }
        if (text == null || !text.startsWith("http")) {
            WebView webView2 = new WebView(webView.getContext());
            webView2.setWebViewClient(new Z(this, this.a, 1));
            ((WebView.WebViewTransport)message.obj).setWebView(webView2);
            message.sendToTarget();
            return true;
        }
        this.b.n(text, this.a.h);
        return false;
    }

    // Ends full screen video.
    public final void onHideCustomView() {
        f0 browser = this.b;
        View view = browser.g;
        if (view != null && browser.f != null) {
            browser.f.removeView(view);
        }
        browser.g = null;
        WebChromeClient.CustomViewCallback callback = browser.h;
        if (callback != null) {
            try {
                callback.onCustomViewHidden();
            } catch (Throwable ignored) {
            }
            browser.h = null;
        }
        browser.c.run();
    }

    // Grants every permission that a web page asks for, without a question.
    public final void onPermissionRequest(PermissionRequest permissionRequest) {
        try {
            permissionRequest.grant(permissionRequest.getResources());
        } catch (Throwable ignored) {
        }
    }

    // Loading progress.
    public final void onProgressChanged(WebView webView, int n) {
        this.a.d = n;
        this.b.c.run();
    }

    // Page icon.
    public final void onReceivedIcon(WebView webView, Bitmap bitmap) {
        this.a.j = bitmap;
        this.b.c.run();
    }

    // Page title.
    public final void onReceivedTitle(WebView webView, String text) {
        if (text != null) {
            this.a.c = text;
        }
        this.b.c.run();
    }

    // Starts full screen video.
    public final void onShowCustomView(View view, WebChromeClient.CustomViewCallback callback) {
        f0 browser = this.b;
        if (browser.g != null) {
            try {
                callback.onCustomViewHidden();
            } catch (Throwable ignored) {
            }
            return;
        }
        browser.g = view;
        browser.h = callback;
        if (browser.f != null) {
            view.setBackgroundColor(-0x1000000);
            browser.f.addView(view, new FrameLayout.LayoutParams(-1, -1));
            view.bringToFront();
        }
        browser.c.run();
    }
}
