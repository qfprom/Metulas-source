package o;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Page events of the browser. a = 0: a tab (b) of the browser f0 (c). Other: a pop-up window of a0 (c)
 * that only passes its address on. f0.v is the script for WebXR pages. Suggested name: PageClient.
 */
public final class Z extends WebViewClient {
    public final int a;
    public final c0 b;
    public final Object c;

    // Keeps the owner, the tab and the case number.
    public Z(Object owner, c0 tab, int which) {
        this.a = which;
        this.b = tab;
        this.c = owner;
    }

    // Updates address and title of the tab (f0.a).
    @Override
    public void doUpdateVisitedHistory(WebView view, String url, boolean reload) {
        if (this.a != 0) {
            super.doUpdateVisitedHistory(view, url, reload);
            return;
        }
        f0.a((f0) this.c, this.b, view, url);
    }

    // White background and the WebXR script for web pages; f0.k tells the own pages.
    @Override
    public void onPageCommitVisible(WebView view, String url) {
        if (this.a != 0) {
            super.onPageCommitVisible(view, url);
            return;
        }
        if (url != null && url.startsWith("http") && !f0.k(url)) {
            view.setBackgroundColor(-1);
        }
        if (url != null && url.startsWith("http") && !f0.k(url)) {
            f0 browser = (f0) this.c;
            if (!browser.v.isEmpty()) {
                view.evaluateJavascript(browser.v, null);
            }
        }
    }

    // Saves the page in the history (100 entries, not for private tabs) and adds the scripts for WebXR and
    // for sound from the place of the window.
    @Override
    public void onPageFinished(WebView view, String url) {
        if (this.a != 0) {
            super.onPageFinished(view, url);
            return;
        }
        f0 browser = (f0) this.c;
        this.b.g = false;
        f0.a(browser, this.b, view, url);
        if (url == null || !url.startsWith("http") || f0.k(url)) {
            return;
        }
        if (!this.b.h) {
            ArrayList history = f0.m(browser.e, "browser_history");
            history.removeIf(new W(url, 1));
            String title = this.b.c;
            history.add(0, new String[] {title.isEmpty() ? url : title, url});
            while (history.size() > 100) {
                history.remove(history.size() + -1);
            }
            f0.t(browser.e, "browser_history", history);
        }
        if (!browser.v.isEmpty()) {
            view.evaluateJavascript(browser.v, null);
        }
        view.evaluateJavascript(
            "(function(){if(window.__metulasSpatial)return;var S={ctx:null,panner:null,x:0,y:0,z:-1.2,mono:false,wired:new WeakSet()}"
            + ";function ensure(){  if(S.ctx)return S.ctx;  var AC=window.AudioContext||window.webkitAudioContext;"
            + "if(!AC)return null;  S.ctx=new AC();  S.panner=S.ctx.createPanner();  S.panner.panningModel='HRTF';"
            + "  S.panner.distanceModel='inverse';  S.panner.refDistance=0.8;  S.panner.maxDistance=12;"
            + "  S.panner.rolloffFactor=0.65;  S.panner.coneInnerAngle=360;  S.panner.connect(S.ctx.destination);"
            + "  applyPos();  return S.ctx;}function applyPos(){  if(!S.panner||!S.ctx)return;  var t=S.ctx.currentTime;"
            + "  var px=S.mono?0:S.x, py=S.mono?0:S.y, pz=S.mono?-1.0:S.z;  try{    S.panner.positionX.setTargetAtTime(px,t,0.03);"
            + "    S.panner.positionY.setTargetAtTime(py,t,0.03);    S.panner.positionZ.setTargetAtTime(pz,t,0.03);"
            + "  }catch(e){try{S.panner.setPosition(px,py,pz);}catch(e2){}}}function canSpatialize(el){"
            + "  var src=el.currentSrc||el.src||'';  if(!src)return false;  if(src.indexOf('blob:')===0||src.indexOf('data:')===0)return true;"
            + "  if(el.crossOrigin)return true;  try{return new URL(src,location.href).origin===location.origin;"
            + "}catch(e){return false;}}function wire(el){  if(!el||S.wired.has(el)||!canSpatialize(el))return;"
            + "  try{    var c=ensure();if(!c)return;    var src=c.createMediaElementSource(el);    src.connect(S.panner);"
            + "    S.wired.add(el);    if(c.state==='suspended')c.resume();  }catch(e){}}function scan(){"
            + "document.querySelectorAll('video,audio').forEach(wire);}document.addEventListener('play',function(e){"
            + "wire(e.target);if(S.ctx&&S.ctx.state==='suspended')S.ctx.resume();},true);document.addEventListener('loadeddata',function(e){"
            + "wire(e.target);},true);new MutationObserver(scan).observe(document.documentElement||document,{"
            + "childList:true,subtree:true});scan();S.setPos=function(x,y,z,m){S.x=x;S.y=y;S.z=z;S.mono=!!m;"
            + "applyPos();};window.__metulasSpatial=S;})();", null);
        view.evaluateJavascript(String.format(Locale.US,
            "if(window.__metulasSpatial)window.__metulasSpatial.setPos(%.3f,%.3f,%.3f,%s);",
            new Object[] {Float.valueOf(browser.p), Float.valueOf(browser.q), Float.valueOf(browser.r),
                browser.s ? "true" : "false"}), null);
    }

    // New page: ends a WebXR session, resets the tab and adds the WebXR script early.
    @Override
    public void onPageStarted(WebView view, String url, Bitmap icon) {
        if (this.a != 0) {
            super.onPageStarted(view, url, icon);
            return;
        }
        f0 browser = (f0) this.c;
        if (browser.m) {
            browser.m = false;
            if (browser.d != null) {
                browser.d.a(false);
            }
        }
        this.b.g = true;
        this.b.j = null;
        this.b.i = false;
        f0.a(browser, this.b, view, url);
        if (url != null && url.startsWith("http") && !f0.k(url) && !browser.v.isEmpty()) {
            view.evaluateJavascript(browser.v, null);
        }
    }

    // Goes back when the page itself is a link to the Oculus store app.
    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        if (this.a != 0) {
            super.onReceivedError(view, request, error);
            return;
        }
        if (request == null || !request.isForMainFrame() || request.getUrl() == null) {
            return;
        }
        String url = request.getUrl().toString();
        if (url.startsWith("oculusstore://") || url.startsWith("oculus.store://")) {
            view.stopLoading();
            if (view.canGoBack()) {
                view.goBack();
            }
        }
    }

    // Serves files of the app, and adds the WebXR script to frames of known game sites.
    @Override
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        if (this.a != 0) {
            return super.shouldInterceptRequest(view, request);
        }
        f0 browser = (f0) this.c;
        try {
            WebResourceResponse own = ownFile(browser, request);
            if (own != null) {
                return own;
            }
        } catch (Throwable t) {
            // goes on below
        }
        try {
            WebResourceResponse page = pageWithScript(browser, request);
            if (page != null) {
                return page;
            }
        } catch (Throwable t) {
            // loaded the normal way
        }
        return super.shouldInterceptRequest(view, request);
    }

    // First part of shouldInterceptRequest (inline in the original): a file from the assets, or null.
    private static WebResourceResponse ownFile(f0 browser, WebResourceRequest request) throws Throwable {
        if (request == null || request.getUrl() == null) {
            return null;
        }
        String url = request.getUrl().toString();
        if (!url.startsWith("https://metulas.local/") && !url.startsWith("file:///android_asset/")) {
            return null;
        }
        String name = url.substring(22);
        int end = name.indexOf(63);
        if (end >= 0) {
            name = name.substring(0, end);
        }
        end = name.indexOf(35);
        if (end >= 0) {
            name = name.substring(0, end);
        }
        byte[] data = z5.K(browser.b, name);
        name = name.toLowerCase(Locale.ROOT);
        String type;
        if (name.endsWith(".html")) {
            type = "text/html";
        } else if (name.endsWith(".js")) {
            type = "application/javascript";
        } else if (name.endsWith(".css")) {
            type = "text/css";
        } else if (name.endsWith(".png")) {
            type = "image/png";
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            type = "image/jpeg";
        } else if (name.endsWith(".svg")) {
            type = "image/svg+xml";
        } else {
            type = "application/octet-stream";
        }
        String encoding = type.startsWith("text/") || type.contains("javascript") ? "UTF-8" : null;
        HashMap headers = new HashMap();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "no-store");
        return new WebResourceResponse(type, encoding, 200, "OK", headers, new ByteArrayInputStream(data));
    }

    // Second part of shouldInterceptRequest (inline in the original): loads the HTML of a frame, with the
    // headers and cookies of the page, and puts the script after the head tag; null = not for us.
    private static WebResourceResponse pageWithScript(f0 browser, WebResourceRequest request) throws Throwable {
        if (request == null || request.isForMainFrame() || !"GET".equalsIgnoreCase(request.getMethod())
                || browser.v.isEmpty()) {
            return null;
        }
        String url = request.getUrl() != null ? request.getUrl().toString() : "";
        String lower = url.toLowerCase(Locale.ROOT);
        Map<String, String> sent = request.getRequestHeaders();
        String accept = sent != null ? sent.get("Accept") : null;
        boolean wantsHtml = accept != null && accept.contains("text/html");
        boolean gameSite = false;
        for (String site : new String[] {"itch.zone", "hwcdn.net", "heyvr.io", "constructarcade", "playcanvas",
                "simmer.io", "crazygames", "poki", "webxr", "sketchfab", "viverse", "github.io"}) {
            if (lower.contains(site)) {
                gameSite = true;
                break;
            }
        }
        if (!url.startsWith("http") || !gameSite) {
            return null;
        }
        if (!wantsHtml && !lower.endsWith(".html") && !lower.endsWith("/") && !lower.contains("/html/")) {
            return null;
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(8000);
        connection.setInstanceFollowRedirects(true);
        if (sent != null) {
            for (Map.Entry<String, String> header : sent.entrySet()) {
                if (!"Accept-Encoding".equalsIgnoreCase(header.getKey())) {
                    connection.setRequestProperty(header.getKey(), header.getValue());
                }
            }
        }
        String cookies = CookieManager.getInstance().getCookie(url);
        if (cookies != null && !cookies.isEmpty()) {
            connection.setRequestProperty("Cookie", cookies);
        }
        int code = connection.getResponseCode();
        String type = connection.getContentType();
        if (code < 200 || code >= 300 || type == null || !type.toLowerCase(Locale.ROOT).contains("text/html")) {
            connection.disconnect();
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = connection.getInputStream()) {
            byte[] block = new byte[8192];
            int count;
            while ((count = in.read(block)) != -1) {
                out.write(block, 0, count);
            }
        }
        String html = out.toString("UTF-8");
        String script = "<script>" + browser.v + "</script>";
        int head = html.toLowerCase(Locale.ROOT).indexOf("<head");
        int end = head >= 0 ? html.indexOf(62, head) : -1;
        if (end > 0) {
            html = html.substring(0, end + 1) + script + html.substring(end + 1);
        } else {
            html = script + html;
        }
        HashMap headers = new HashMap();
        headers.put("Access-Control-Allow-Origin", "*");
        return new WebResourceResponse("text/html", "UTF-8", 200, "OK", headers,
            new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
    }

    // Links with other schemes: webxr and oculusbrowser become https; intents and store links open the app
    // that handles them; all others are blocked. J4.H5 announces that another app comes to the front.
    @Override
    public final boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        if (this.a != 0) {
            if (request != null && request.getUrl() != null) {
                ((a0) this.c).b.n(request.getUrl().toString(), this.b.h);
            }
            view.destroy();
            return true;
        }
        Uri uri = request.getUrl();
        String scheme = uri == null ? null : uri.getScheme();
        if (scheme == null || scheme.startsWith("http") || scheme.equals("about") || scheme.equals("data")
                || scheme.equals("file") || scheme.equals("blob")) {
            return false;
        }
        f0 browser = (f0) this.c;
        if (scheme.equals("webxr") || scheme.equals("oculusbrowser")) {
            view.loadUrl(uri.toString().replaceFirst("^(webxr|oculusbrowser)://", "https://"));
        } else if (scheme.equals("intent")) {
            try {
                Intent intent = Intent.parseUri(uri.toString(), 1);
                String fallback = intent.getStringExtra("browser_fallback_url");
                if (fallback != null && fallback.startsWith("http")) {
                    view.loadUrl(fallback);
                } else if (browser.b.getPackageManager().resolveActivity(intent, 0) != null) {
                    intent.addFlags(0x10000000);
                    J4.H5(30000L);
                    browser.b.startActivity(intent);
                }
            } catch (Throwable t) {
                // nothing opens
            }
        } else if (scheme.equals("oculusstore") || scheme.equals("oculus.store") || scheme.equals("oculus")) {
            try {
                Intent intent = new Intent("android.intent.action.VIEW", uri).addFlags(0x10000000);
                if (browser.b.getPackageManager().resolveActivity(intent, 0) != null) {
                    J4.H5(15000L);
                    browser.b.startActivity(intent);
                }
            } catch (Throwable t) {
                // nothing opens
            }
        }
        return true;
    }
}
