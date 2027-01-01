package o;

import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.widget.FrameLayout;

// Collected lambdas of the web browser o.f0; they run on the browser's thread.
public final class I implements Runnable {
    public final int a; // synthetic: which lambda
    public final f0 b;  // synthetic

    public I(f0 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        f0 web = this.b;
        switch (this.a) {
            case 0: { // WebXR starts: page to 2048 x 1024 and wake it
                c0 tab = web.y();
                if (tab != null && tab.a != null) {
                    try {
                        tab.a.resumeTimers();
                        tab.a.onResume();
                        tab.a.setLayoutParams(new FrameLayout.LayoutParams(2048, 1024));
                        tab.a.evaluateJavascript("if(window.__metulasXrWake)window.__metulasXrWake();", null);
                        tab.a.invalidate();
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            case 1:
                web.x();
                return;
            case 2: { // desktop site on or off (f0.l): new user agent, then reload
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a == null) {
                        continue;
                    }
                    android.webkit.WebSettings settings = tab.a.getSettings();
                    tab.a.getSettings(); // called a second time, result not used
                    settings.setUserAgentString(web.l
                            ? "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.38.396523192 SamsungBrowser/4.0 Chrome/104.0.5112.111 VR Safari/537.36"
                            : "Mozilla/5.0 (Linux; Android 10; Quest 2) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.38.396523192 SamsungBrowser/4.0 Chrome/104.0.5112.111 Mobile VR Safari/537.36");
                }
                c0 front = web.y();
                if (front != null && front.a != null && !f0.k(front.b)) {
                    front.a.reload();
                }
                return;
            }
            case 3: { // WebXR ended: pages back to the normal size n x o
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a != null) {
                        tab.a.setLayoutParams(new FrameLayout.LayoutParams(web.n, web.o));
                    }
                }
                c0 front = web.y();
                if (front != null && front.a != null) {
                    front.a.evaluateJavascript("if(window.__metulasXrEnd)window.__metulasXrEnd();", null);
                }
                return;
            }
            case 4: // clear browsing data
                web.getClass();
                CookieManager.getInstance().removeAllCookies(null);
                WebStorage.getInstance().deleteAllData();
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a != null) {
                        tab.a.clearCache(true);
                        tab.a.clearHistory();
                    }
                }
                return;
            case 5: // text size k in percent
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a != null) {
                        tab.a.getSettings().setTextZoom(web.k);
                    }
                }
                return;
            case 6: // resume all pages
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a == null) {
                        continue;
                    }
                    try {
                        tab.a.resumeTimers();
                        tab.a.onResume();
                        tab.a.invalidate();
                    } catch (Throwable ignored) {
                    }
                }
                return;
            case 7: // close all pages
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a != null) {
                        tab.a.resumeTimers();
                        tab.a.stopLoading();
                        tab.a.destroy();
                    }
                }
                web.i.clear();
                return;
            case 8: // pause all pages; timers keep running when v5.P is set
                for (Object item : web.i) {
                    c0 tab = (c0) item;
                    if (tab.a == null) {
                        continue;
                    }
                    try {
                        tab.a.onPause();
                        if (v5.P == null) {
                            tab.a.pauseTimers();
                        }
                    } catch (Throwable ignored) {
                    }
                }
                return;
            case 9:
                web.n("https://www.google.com", false);
                return;
            case 10:
                web.b();
                return;
            case 11:
                web.g();
                return;
            default:
                web.q();
                return;
        }
    }
}
