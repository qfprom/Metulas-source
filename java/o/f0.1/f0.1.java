package o;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.graphics.SurfaceTexture;
import android.net.Uri;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/**
 * Browser with tabs, drawn off screen by U1 (virtual display). Suggested name: BrowserTabs.
 *
 * Class c0 is one tab: a=WebView, b=address, c=title, e=can go back, f=can go forward, g=loading, h=private tab.
 * Class b0 is one download: a=file name, c=bytes done, d=bytes total (-1 unknown), a()=progress 0..1 or -1.
 *
 * NAME COLLISION: field o hides package o and field a hides class a, so o.a.h and o.a.m (x + y) and o.a.i(x, y, z) (x + y + z) mean the static
 * methods of class o/a.
 */
public final class f0 {
    /** Newest downloads first, at most 12 (class b0). */
    public static final CopyOnWriteArrayList w = new CopyOnWriteArrayList();
    /** Message callback (text, is error); set from outside. */
    public static volatile V2 x;

    public final U1 a;                                   // off-screen surface, runs code on the UI thread
    public final Activity b;
    public final m3 c;                                   // run() when the browser must be drawn again
    public final w4 d;                                   // gives access to J4 (immersive WebXR surface)
    public final SharedPreferences e;                    // "v40shell"
    public FrameLayout f;                                // holds all WebViews
    public View g;                                       // full-screen video view
    public WebChromeClient.CustomViewCallback h;
    public final CopyOnWriteArrayList i;                 // tabs (c0)
    public volatile int j;                               // index of the current tab
    public volatile int k;                               // text zoom in percent, 50..200
    public volatile boolean l;                           // desktop site
    public volatile boolean m;                           // WebXR session is running
    public volatile int n;                               // page width
    public volatile int o;                               // page height
    public volatile float p;
    public volatile float q;
    public volatile float r;
    public volatile boolean s;
    public volatile long t;
    public volatile String u;
    public final String v;                               // text of browser/webxr_runtime.js

    // Constructor: reads the settings, makes the off-screen surface and opens the first tab.
    public f0(Activity activity, int width, int height, m3 onChanged, w4 shell, String address) {
        this.i = new CopyOnWriteArrayList();
        this.k = 100;
        this.l = true;
        this.m = false;
        this.p = 0.0f;
        this.q = 0.0f;
        this.r = -1.2f;
        this.s = false;
        this.t = 0L;
        this.u = "";
        this.b = activity;
        this.c = onChanged;
        this.d = shell;
        String runtime = "";
        try {
            runtime = new String(z5.K(activity, "browser/webxr_runtime.js"), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
        }
        this.v = runtime;
        this.e = activity.getSharedPreferences("v40shell", 0);
        this.k = this.e.getInt("browser_zoom", 100);
        this.l = this.e.getBoolean("browser_desktop", true);
        this.a = new U1(activity, width, height, onChanged);
        // The width is always 1536 here; the width parameter only goes to U1.
        this.n = 1536;
        this.o = height;
        activity.runOnUiThread(new O(this.a, new T(this), 16));
        this.n(address, false);
    }

    // First free file name: "name (1).ext" up to (199). Suggested name: uniqueFile.
    public static File C(File dir, String name) {
        File file = new File(dir, name);
        if (file.exists()) {
            int dot = name.lastIndexOf('.');
            String base = dot > 0 ? name.substring(0, dot) : name;
            String extension = dot > 0 ? name.substring(dot) : "";
            for (int number = 1; number < 200 && file.exists(); number++) {
                file = new File(dir, base + " (" + number + ")" + extension);
            }
        }
        return file;
    }

    // Updates address, history flags and title of a tab after the WebView changed. Suggested name: updateTab.
    public static void a(f0 browser, c0 tab, WebView view, String address) {
        if (address != null) {
            tab.b = address;
        }
        tab.e = view.canGoBack();
        tab.f = view.canGoForward();
        String title = view.getTitle();
        if (address != null && address.startsWith("https://metulas.local/browser/newtab_private.html")) {
            tab.c = "Private Mode";
        } else if (address != null && address.startsWith("https://metulas.local/browser/newtab.html")) {
            tab.c = "New Tab";
        } else if (title != null && !title.isEmpty()) {
            tab.c = title;
        }
        browser.c.run();
    }

    // File name from a Content-Disposition header (filename* first, then filename), or null.
    // Suggested name: nameFromDisposition.
    public static String f(String header) {
        if (header == null || header.isEmpty()) {
            return null;
        }
        try {
            Matcher extended = Pattern.compile(
                    "filename\\*\\s*=\\s*(?:[A-Za-z0-9_\\-]+)?'(?:[A-Za-z0-9_\\-]*)?'([^;\\r\\n]+)", 2).matcher(header);
            if (extended.find()) {
                String name = URLDecoder.decode(extended.group(1).trim().replace("\"", ""), "UTF-8");
                if (!name.isEmpty()) {
                    return name;
                }
            }
            Matcher simple = Pattern.compile(
                    "filename\\s*=\\s*\"([^\"]+)\"|filename\\s*=\\s*([^;\\r\\n]+)", 2).matcher(header);
            if (simple.find()) {
                String name = simple.group(1) != null ? simple.group(1) : simple.group(2);
                if (name != null) {
                    name = name.trim();
                    if (name.contains("%")) {
                        try {
                            name = URLDecoder.decode(name, "UTF-8");
                        } catch (Throwable ignored) {
                        }
                    }
                    if (!name.isEmpty()) {
                        return name;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // True when the file is a zip (PK 3 4, at least 100 bytes) with AndroidManifest.xml. Suggested name: isApk.
    public static boolean i(File file) {
        if (!file.isFile() || file.length() < 100L) {
            return false;
        }
        try {
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] head = new byte[4];
                if (in.read(head) != 4 || head[0] != 80 || head[1] != 75 || head[2] != 3 || head[3] != 4) {
                    return false;
                }
            }
            try (ZipFile zip = new ZipFile(file)) {
                return zip.getEntry("AndroidManifest.xml") != null;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    // True for null and for the two built-in new tab pages. Suggested name: isNewTab.
    public static boolean k(String address) {
        return address == null || address.startsWith("https://metulas.local/browser/newtab.html")
                || address.startsWith("https://metulas.local/browser/newtab_private.html");
    }

    // Reads a list of {title, address}; one line each, split by a tab. Suggested name: readLinks.
    public static ArrayList m(SharedPreferences preferences, String key) {
        ArrayList links = new ArrayList();
        for (String line : preferences.getString(key, "").split("\n")) {
            int split = line.indexOf('\t');
            if (split > 0) {
                links.add(new String[] {line.substring(0, split), line.substring(split + 1)});
            }
        }
        return links;
    }

    // Picks a safe file name for a download from header, address and type; repairs .apk endings.
    // Suggested name: downloadName.
    public static String r(String address, String disposition, String mimeType) {
        String name = s(f(disposition));
        if (name == null && address != null) {
            try {
                Uri uri = Uri.parse(address);
                String fromQuery = uri.getQueryParameter("response-content-disposition");
                if (fromQuery != null) {
                    name = s(f(fromQuery));
                }
                if (name == null) {
                    String fileName = uri.getQueryParameter("filename");
                    if (fileName != null) {
                        name = s(fileName);
                    }
                }
                if (name == null) {
                    String segment = uri.getLastPathSegment();
                    if (segment != null && segment.contains(".") && !segment.endsWith(".")) {
                        String safe = s(segment);
                        if (safe != null && !safe.toLowerCase(Locale.ROOT).endsWith(".php")
                                && !safe.toLowerCase(Locale.ROOT).endsWith(".html")
                                && !safe.toLowerCase(Locale.ROOT).endsWith(".htm")) {
                            name = safe;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String guessed;
        try {
            guessed = s(URLUtil.guessFileName(address, disposition, mimeType));
        } catch (Throwable ignored) {
            guessed = null;
        }
        if (name == null || name.isEmpty()) {
            name = guessed;
        }
        if (name == null || name.isEmpty()) {
            name = "download_" + System.currentTimeMillis() + ".bin";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".apk.bin") || lower.endsWith(".zip.bin") || lower.endsWith(".obb.bin")
                || lower.endsWith(".xapk.bin")) {
            name = name.substring(0, name.length() - 4);
        }
        lower = name.toLowerCase(Locale.ROOT);
        boolean apkType = mimeType != null
                && mimeType.toLowerCase(Locale.ROOT).contains("android.package-archive");
        boolean apkAddress = address != null && address.toLowerCase(Locale.ROOT).contains(".apk");
        if ((apkType || apkAddress) && !lower.endsWith(".apk")) {
            if (lower.endsWith(".bin")) {
                name = o.a.h(name.substring(0, name.length() - 4), ".apk");
            } else {
                name = name.concat(".apk");
            }
        }
        return name;
    }

    // Removes folders, forbidden characters and leading dots; null when nothing is left.
    // Suggested name: safeFileName.
    public static String s(String name) {
        if (name == null) {
            return null;
        }
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.replaceAll("[\\x00-\\x1F\\\\/:*?\"<>|]", "_").trim();
        while (name.startsWith(".")) {
            name = name.substring(1).trim();
        }
        return name.isEmpty() ? null : name;
    }

    // Stores a list of {title, address}; counterpart of m. Suggested name: writeLinks.
    public static void t(SharedPreferences preferences, String key, ArrayList links) {
        StringBuilder text = new StringBuilder();
        int count = links.size();
        for (int index = 0; index < count; index++) {
            String[] link = (String[]) links.get(index);
            text.append(link[0].replace('\n', ' ').replace('\t', ' '));
            text.append('\t');
            text.append(link[1]);
            text.append('\n');
        }
        preferences.edit().putString(key, text.toString()).apply();
    }

    // Switches between desktop and mobile site (I case 2 applies it). Suggested name: toggleDesktop.
    public final void A() {
        this.l = !this.l;
        this.e.edit().putBoolean("browser_desktop", this.l).apply();
        this.a.f(new I(this, 2));
        this.c.run();
    }

    // Types text into the page with key events, or with execCommand when there are no keys for it.
    // Suggested name: typeText.
    public final void B(String text) {
        KeyEvent[] events = KeyCharacterMap.load(-1).getEvents(text.toCharArray());
        if (events == null) {
            StringBuilder script = new StringBuilder("document.execCommand('insertText', false, '");
            for (char character : text.toCharArray()) {
                if (character == '\'' || character == '\\') {
                    script.append('\\');
                }
                script.append(character);
            }
            script.append("')");
            this.a.f(new O(this.y(), script, 0));
            return;
        }
        for (KeyEvent event : events) {
            this.a.c(event);
        }
    }

    // While WebXR runs: draws the page to the 2048x1024 surface of the shell (I case 0 does the rest).
    // Suggested name: attachXrSurface.
    public final void D() {
        if (!this.m) {
            return;
        }
        Surface surface = null;
        if (this.d != null) {
            J4 shell = this.d.a;
            shell.C4 = true;
            shell.D4 = 10;
            SurfaceTexture texture = shell.A4;
            if (texture != null) {
                try {
                    texture.setDefaultBufferSize(2048, 1024);
                } catch (Throwable ignored) {
                }
            }
            surface = shell.B4;
        }
        if (surface != null) {
            this.a.b(surface);
        } else {
            this.a.i();
        }
        this.a.f(new I(this, 0));
    }

    // Goes back in the current tab (N case 2). Suggested name: goBack.
    public final void b() {
        this.a.f(new N(this.y(), 2));
    }

    // Closes a tab. False when no tab is left. Suggested name: closeTab.
    public final boolean c(int index) {
        if (index < 0 || index >= this.i.size()) {
            return true;
        }
        c0 tab = (c0) this.i.remove(index);
        this.a.f(new P(this, tab, 0));
        if (this.i.isEmpty()) {
            return false;
        }
        this.j = Math.max(0, Math.min(this.i.size() - 1, this.j >= index ? this.j - 1 : this.j));
        this.a.f(new I(this, 1));
        this.c.run();
        return true;
    }

    // Makes the WebView of a tab with all its settings and loads the address. Needs f. Suggested name: createView.
    // Background by "theme" (1 = light): v57 and v50 (z) 0xffd9e0e7 / 0xff1c2b33, others 0xffc7c7c7 / 0xff232323.
    public final void d(c0 tab, String address) {
        if (this.f == null) {
            return;
        }
        WebView view = new WebView(this.f.getContext());
        int background;
        if (this.z()) {
            background = this.e.getInt("theme", 0) == 1 ? 0xffd9e0e7 : 0xff1c2b33;
        } else {
            background = this.e.getInt("theme", 0) == 1 ? 0xffc7c7c7 : 0xff232323;
        }
        view.setBackgroundColor(background);
        try {
            view.setRendererPriorityPolicy(2, false);
        } catch (Throwable ignored) {
        }
        view.setLayerType(2, (Paint) null);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setMixedContentMode(2);
        settings.setTextZoom(this.k);
        settings.setUserAgentString(this.l
                ? "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.38.396523192 SamsungBrowser/4.0 Chrome/104.0.5112.111 VR Safari/537.36"
                : "Mozilla/5.0 (Linux; Android 10; Quest 2) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.38.396523192 SamsungBrowser/4.0 Chrome/104.0.5112.111 Mobile VR Safari/537.36");
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(!tab.h);
        cookies.setAcceptThirdPartyCookies(view, !tab.h);
        view.addJavascriptInterface(new e0(this, tab), "MetulasXR");
        view.setWebViewClient(new Z(this, tab, 0));
        view.setWebChromeClient(new a0(this, tab));
        view.setDownloadListener(new L(this));
        tab.a = view;
        this.f.addView(view, new FrameLayout.LayoutParams(this.n, this.o));
        view.loadUrl(address);
        this.x();
    }

    // Starts a file download: entry in w and in Y0 ("web." + address), message, thread "metulas-br-dl" (U).
    // Suggested name: startDownload.
    public final void e(String address, String userAgent, String disposition, String mimeType) {
        String agent = userAgent != null && !userAgent.isEmpty() ? userAgent
                : "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.33 Chrome/104.0.5112.97 Safari/537.36";
        String name = r(address, disposition, mimeType);
        String cookies = CookieManager.getInstance().getCookie(address);
        c0 tab = this.y();
        String referer = tab != null ? tab.b : null;
        b0 download = new b0();
        System.currentTimeMillis(); // result is not used in the original either
        download.d = -1L;
        download.a = name;
        V0 entry = Y0.a("web." + address, name);
        entry.q = new o(this, address, userAgent, disposition, mimeType, 1);
        w.add(0, download);
        while (w.size() > 12) {
            w.remove(w.size() - 1);
        }
        this.c.run();
        V2 message = x;
        if (message != null) {
            message.accept(o.a.i("Downloading ", name, "\u2026"), Boolean.FALSE);
        }
        new Thread(new U(this, name, address, agent, cookies, referer, download, disposition, mimeType, entry),
                "metulas-br-dl").start();
    }

    // Goes forward in the current tab (N case 1). Suggested name: goForward.
    public final void g() {
        this.a.f(new N(this.y(), 1));
    }

    // Opens what was typed in the address bar: address, host name or search text. Suggested name: navigate.
    public final void h(String text) {
        text = text.trim();
        if (text.isEmpty()) {
            return;
        }
        if (!text.contains("://")) {
            if (!text.contains(" ") && text.contains(".") && !text.endsWith(".")) {
                text = "https://".concat(text);
            } else {
                text = o.a.m("https://www.google.com/search?q=", Uri.encode(text));
            }
        }
        c0 tab = this.y();
        if (tab == null) {
            this.n(text, false);
            return;
        }
        this.a.f(new Q(tab, text, 0));
    }

    // True when the address is in "browser_bookmarks". Suggested name: isBookmarked.
    public final boolean j(String address) {
        ArrayList links = m(this.e, "browser_bookmarks");
        int count = links.size();
        for (int index = 0; index < count; index++) {
            if (((String[]) links.get(index))[1].equals(address)) {
                return true;
            }
        }
        return false;
    }

    // Sends key down and key up to the page. Suggested name: pressKey.
    public final void l(int keyCode) {
        this.a.c(new KeyEvent(0, keyCode));
        this.a.c(new KeyEvent(1, keyCode));
    }

    // Opens a new tab and makes it current; an empty address opens the new tab page. J case 1 makes the view.
    // Suggested name: openTab.
    public final void n(String address, boolean isPrivate) {
        c0 tab = new c0();
        tab.b = "https://metulas.local/browser/newtab.html";
        tab.c = "New Tab";
        tab.h = isPrivate;
        if (address == null || address.isEmpty()) {
            address = isPrivate ? "https://metulas.local/browser/newtab_private.html"
                    : "https://metulas.local/browser/newtab.html";
        }
        tab.b = address;
        if (isPrivate && k(tab.b)) {
            tab.c = "Private Mode";
        }
        this.i.add(tab);
        this.j = this.i.size() - 1;
        this.a.f(new J(this, tab, tab.b, 1));
        this.c.run();
    }

    // Applies the theme background colour to the views (C case 2). Same colours as in d.
    // Suggested name: applyTheme.
    public final void o() {
        int background;
        if (this.z()) {
            background = this.e.getInt("theme", 0) == 1 ? 0xffd9e0e7 : 0xff1c2b33;
        } else {
            background = this.e.getInt("theme", 0) == 1 ? 0xffc7c7c7 : 0xff232323;
        }
        this.a.f(new C(this, background, 2));
        this.c.run();
    }

    // Runs I case 7 and then U1.d(). Suggested name: destroy.
    public final void p() {
        this.a.f(new I(this, 7));
        this.a.d();
    }

    // Reloads the current tab, or stops it while it is loading (N case 0). Suggested name: reloadOrStop.
    public final void q() {
        this.a.f(new N(this.y(), 0));
    }

    // Makes a tab current. Suggested name: selectTab.
    public final void u(int index) {
        this.j = Math.max(0, Math.min(this.i.size() - 1, index));
        this.a.f(new I(this, 1));
        this.c.run();
    }

    // Changes the page size; during WebXR it is only stored. Suggested name: resize.
    public final void v(int width, int height) {
        if (width == this.n && height == this.o) {
            return;
        }
        this.n = width;
        this.o = height;
        if (this.m) {
            return;
        }
        this.a.f(new S(this, width, height, 0));
    }

    // Sets the text zoom, 50..200 percent (I case 5 applies it). Suggested name: setZoom.
    public final void w(int percent) {
        this.k = Math.max(50, Math.min(200, percent));
        this.e.edit().putInt("browser_zoom", this.k).apply();
        this.a.f(new I(this, 5));
        this.c.run();
    }

    // Shows the WebView of the current tab, hides the others and gives it the focus. Suggested name: showCurrent.
    public final void x() {
        c0 current = this.y();
        for (Object item : this.i) {
            c0 tab = (c0) item;
            if (tab.a != null) {
                tab.a.setVisibility(tab == current ? 0 : 8);
            }
        }
        if (current != null && current.a != null) {
            current.a.requestFocus();
        }
    }

    // Current tab, or null without tabs. Suggested name: currentTab.
    public final c0 y() {
        if (this.i.isEmpty()) {
            return null;
        }
        return (c0) this.i.get(Math.max(0, Math.min(this.i.size() - 1, this.j)));
    }

    // True for the menus v57 (1) and v50 (7). Suggested name: isV57OrV50.
    public final boolean z() {
        int version = this.e.getInt("menu_ver", 0);
        return version == 1 || version == 7;
    }
}
