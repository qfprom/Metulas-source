package o;

import android.view.Surface;
import android.webkit.JavascriptInterface;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

// Java object that the web pages of the browser can call (WebXR and the new tab page). (WebBridge)
// The smali folder is o/e0.1; the class is o.e0.
public final class e0 {
    public final c0 a; // the tab
    public final f0 b; // synthetic: the browser

    public e0(f0 b, c0 a) {
        this.b = b;
        this.a = a;
    }

    // Opens a VR page: an http address is loaded, without one o.P case 1 runs for the tab in front. (enterVr)
    @JavascriptInterface
    public void enterVr(String address) {
        if (address != null && address.startsWith("http")) {
            this.b.a.f(new O(this, address, 1));
            return;
        }
        f0 web = this.b;
        c0 tab = web.y();
        if (tab != null && tab.a != null && !f0.k(tab.b)) {
            web.a.f(new P(web, tab, 1));
        }
    }

    // Data of the new tab page as JSON: theme, v57, history, bookmarks, saved (always empty). (getNtpState)
    @JavascriptInterface
    public String getNtpState() {
        f0 web = this.b;
        try {
            JSONObject state = new JSONObject();
            state.put("theme", web.e.getInt("theme", 0));
            state.put("v57", web.z());
            JSONArray history = new JSONArray();
            ArrayList visited = f0.m(web.e, "browser_history");
            int count = visited.size();
            for (int n = 0; n < count; n++) {
                String[] entry = (String[]) visited.get(n);
                JSONArray pair = new JSONArray();
                pair.put(entry[0]);
                pair.put(entry[1]);
                history.put(pair);
            }
            state.put("history", history);
            JSONArray bookmarks = new JSONArray();
            ArrayList marked = f0.m(web.e, "browser_bookmarks");
            count = marked.size();
            for (int n = 0; n < count; n++) {
                String[] entry = (String[]) marked.get(n);
                JSONArray pair = new JSONArray();
                pair.put(entry[0]);
                pair.put(entry[1]);
                bookmarks.put(pair);
            }
            state.put("bookmarks", bookmarks);
            state.put("saved", new JSONArray());
            return state.toString();
        } catch (Throwable ignored) {
            return "{\"theme\":0,\"history\":[],\"bookmarks\":[],\"saved\":[]}";
        }
    }

    // The page can do WebXR: shows the VR button. (markXr)
    @JavascriptInterface
    public void markXr() {
        if (!this.a.i) {
            this.a.i = true;
            this.b.c.run();
        }
    }

    // A WebXR frame is done; not used. (onFrameDone)
    @JavascriptInterface
    public void onFrameDone(int frame) {
        if (frame > 0) {
            this.b.getClass();
        }
    }

    // WebXR ended: the page goes back to its panel. (onSessionEnd)
    @JavascriptInterface
    public void onSessionEnd() {
        this.b.m = false;
        U1 screen = this.b.a;
        if (!screen.o && !screen.q) {
            screen.r = null;
            screen.c.runOnUiThread(new S1(screen, 2));
        }
        this.b.a.f(new d0(this, 0));
        w4 listener = this.b.d;
        if (listener != null) {
            listener.a(false);
        }
        this.b.c.run();
    }

    // WebXR starts: the page draws into the texture of J4 (2048 x 1024). The mode is not used. (onSessionStart)
    @JavascriptInterface
    public void onSessionStart(String mode) {
        this.b.getClass();
        this.b.m = true;
        this.a.i = true;
        w4 listener = this.b.d;
        Surface surface = null;
        if (listener != null) {
            J4 shell = listener.a;
            shell.C4 = true; // fields C4 and D4 of J4
            shell.D4 = 10;
            if (shell.A4 != null) {
                try {
                    shell.A4.setDefaultBufferSize(2048, 1024);
                } catch (Throwable ignored) {
                }
            }
            surface = shell.B4;
        }
        if (surface != null) {
            this.b.a.b(surface);
            this.b.a.f(new d0(this, 1));
        }
        listener = this.b.d;
        if (listener != null) {
            listener.a(true);
        }
        this.b.c.run();
    }

    // Newest head and controller values as text, made by MainActivity.onWebXrTick. (pollPose)
    @JavascriptInterface
    public String pollPose() {
        return this.b.u;
    }
}
