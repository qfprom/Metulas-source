package o;

import android.webkit.CookieManager;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Two merged lambdas: answer of a user name request, and a download connection. Suggested name: NameResultOrDownload. a=name or URL, b=menu or user
 * agent, c=action or referrer.
 * Same name for a field and a method: a, b. Overloaded methods: V.
 */
public final class V implements W0, S4 {
    public final String a;
    public final Object b;
    public final Object c;

    // For the download: URL, user agent, referrer.
    public V(String url, String userAgent, String referer) {
        this.a = url;
        this.b = userAgent;
        this.c = referer;
    }

    // For the user name: menu, name, action.
    public V(J4 menu, String name, g0 action) {
        this.b = menu;
        this.a = name;
        this.c = action;
    }

    // Passes the answer to the main thread (m4). Suggested name: onResult.
    public void a(String error, boolean ok) {
        J4 menu = (J4) this.b;
        menu.getClass();
        menu.P5(new m4(menu, ok, error, this.a, (g0) this.c));
    }

    // Opens the download with cookies, referrer and a start offset. Suggested name: open.
    public HttpURLConnection b(long startOffset) throws java.io.IOException {
        String url = this.a;
        HttpURLConnection conn = (HttpURLConnection) (new URL(url)).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("User-Agent", (String) this.b);
        conn.setRequestProperty("Accept-Encoding", "identity");
        String cookie = CookieManager.getInstance().getCookie(url);
        if (cookie != null && !cookie.isEmpty()) {
            conn.setRequestProperty("Cookie", cookie);
        }
        String referer = (String) this.c;
        if (referer != null && !referer.isEmpty()) {
            conn.setRequestProperty("Referer", referer);
        }
        if (startOffset <= 0L) {
            return conn;
        }
        conn.setRequestProperty("Range", "bytes=" + startOffset + "-");
        return conn;
    }
}
