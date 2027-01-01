package o;

import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Web client of the Steam web menu (v5). Used only by the SteamVR menu; kept because it is complete. Suggested name: SteamWebClient.
public final class t5 extends WebViewClient {
    public final v5 a;

    // Constructor: stores the owner.
    public t5(v5 owner) {
        super();
        this.a = owner;
    }

    // Page process gone: removes the web view and starts again after 0.5 s.
    public final boolean onRenderProcessGone(WebView webView, RenderProcessGoneDetail detail) {
        Log.e("SteamUi", "page process gone, crashed=" + detail.didCrash());
        v5 thev5 = this.a;
        thev5.getClass();
        thev5.h = false;
        this.a.o = new float[0];
        v5 thev52 = this.a;
        if (webView != thev52.s) {
            return true;
        }
        thev52.s = null;
        try {
            ((ViewGroup) webView.getParent()).removeView(webView);
            webView.destroy();
        } catch (Throwable caught) {
        }
        if (this.a.e) {
            return true;
        }
        this.a.b.X0.getWindow().getDecorView().postDelayed(new D(this, 16), 500L);
        return true;
    }

    // Answers every request from local files: media, pictures, fonts, page files; all other hosts are blocked with 404.
    public final WebResourceResponse shouldInterceptRequest(WebView webView, WebResourceRequest request) {
        v5 thev5 = this.a;
        Uri url = request.getUrl();
        Map requestHeaders = request.getRequestHeaders();
        thev5.getClass();
        try {
            if ("data".equals(url.getScheme()) || "blob".equals(url.getScheme())) {
                return null;
            }
            String text;
            if (!"steamloopback.host".equals(url.getHost())) {
                text = "blocked " + url.getHost();
            } else {
                String text2 = url.getPath() != null && !url.getPath().isEmpty() && !"/".equals(url.getPath()) ? url.getPath() : "/index.html";
                if (text2.startsWith("/__media/")) {
                    WebResourceResponse webResourceResponse = thev5.c.d.e(requestHeaders, v5.V, text2);
                    if (webResourceResponse != null) {
                        return webResourceResponse;
                    }
                }
                Bitmap bitmap = thev5.c.h(url, text2);
                if (bitmap != null) {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(65536);
                    boolean flag = bitmap.hasAlpha();
                    synchronized (bitmap) {
                        bitmap.compress(flag ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, 92, byteArrayOutputStream);
                    }
                    return v5.q(flag ? "image/png" : "image/jpeg", new ByteArrayInputStream(byteArrayOutputStream.toByteArray()), v5.V);
                }
                if ("/__blocked".equals(text2)) {
                    return v5.q("application/json", new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)), v5.V);
                }
                if ("/fonts/get_font".equals(text2) || "/custom_fonts/clientui.uifont".equals(text2)) {
                    String toLowerCaseValue = String.valueOf(url.getQuery()).toLowerCase(Locale.ROOT);
                    text2 = "/fonts/MotivaSans-" + (toLowerCaseValue.contains("bold") || toLowerCaseValue.contains("black") ? "Bold" : toLowerCaseValue.contains("medium") ? "Medium" : !toLowerCaseValue.contains("light") && !toLowerCaseValue.contains("thin") ? "Regular" : "Light") + ".ttf";
                }
                if (text2.startsWith("/__m/")) {
                    File file = new File(thev5.a.getFilesDir(), text2.substring(1));
                    if (file.exists() && (thev5.a.getApplicationInfo().flags & 2) != 0) {
                        return v5.q("text/javascript", new FileInputStream(file), v5.V);
                    }
                }
                b theb = v5.o(thev5.a);
                if (theb != null && ((HashMap) theb.a).containsKey(text2)) {
                    String text3 = (String) v5.U.get(text2.substring(text2.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT));
                    if (text3 == null) {
                        text3 = "application/octet-stream";
                    }
                    return v5.q(text3, v5.m(thev5.a, text2), v5.W);
                }
                text = "missing ".concat(text2);
            }
            Log.d("SteamUi", text);
        } catch (Throwable e) {
            Log.w("SteamUi", "answer " + url.getPath() + " " + String.valueOf(e));
        }
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", v5.V, new ByteArrayInputStream(new byte[0]));
    }

    // Blocks navigation away from steamloopback.host.
    public final boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest request) {
        return !"steamloopback.host".equals(request.getUrl().getHost());
    }
}
