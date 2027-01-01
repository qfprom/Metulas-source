package o;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Xml;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

/**
 * Store data from SideQuest and itch.io: catalogue, search, filters, covers, wishlist, downloads.
 * Suggested name: SideloadStore. There is no Steam code in this class.
 *
 * Class H5 is one store item: a=id ("itch_" + hex for itch.io), b=name, c=package, d=publisher, e=price text,
 * f=description, g=release date, h=size text, i=image address, j=category, k=comfort, l=APK address,
 * m=web page, n=version, o=price, p=rating, q=downloads, r=multiplayer, s=co-op, t=sitting, u=standing,
 * v=roomscale, w=has a direct APK, x=details loaded, y=downloading, z=percent, A=status text,
 * B=download entry (V0), C=genres, D=screenshot addresses, E=cover bitmap.
 *
 * NAME COLLISION: field o hides package o and field a hides class a, so o.a.h(x, y) and o.a.m(x, y)
 * (both x + y) and o.a.n(x, y, z) (x + y + z) do not compile as written. They mean static methods of class o/a.
 */
public final class I5 {
    /** Filter titles. */
    public static final String[] E = {"Genre", "Rating", "Play Mode", "Player Mode", "Deals & Sales"};
    /** Genre filter. */
    public static final String[] F = {
        "All", "Action", "Adventure", "Arcade", "Shooter", "Simulation", "Puzzle", "Rhythm", "Social",
        "Sports", "Survival", "Media", "Utilities"
    };
    /** Rating filter. */
    public static final String[] G = {"All", "Top Rated", "Most Downloaded", "Direct APK"};
    /** Play mode filter. */
    public static final String[] H = {"All", "Sitting", "Standing", "Roomscale"};
    /** Player mode filter. */
    public static final String[] I = {"All", "Single User", "Multiplayer", "Co-op"};
    /** Deals filter. */
    public static final String[] J = {"All", "Direct Install", "Free", "External Link"};

    public volatile String A;            // search text
    public volatile String B;            // itch.io search text
    public volatile boolean C;           // SideQuest catalogue was requested
    public volatile boolean D;           // itch.io catalogue was requested
    public final Context a;
    public final SharedPreferences b;
    public final a4 c;                   // run() when the screen must be drawn again
    public final File d;                 // files/store_sq_cache
    public final File e;                 // external files/apks
    public final ExecutorService f;      // 4 threads: search and details
    public final ThreadPoolExecutor g;   // 4 threads: covers; the queue F5 is a LinkedBlockingDeque
    public final ExecutorService h;      // 2 threads: cover preload
    public final ConcurrentHashMap i;    // id -> H5
    public final G5 j;                   // cover cache, id -> Bitmap
    public final Set k;                  // ids of covers being loaded
    public final LinkedHashMap l;        // wishlist, id -> H5
    public volatile List m;              // SideQuest catalogue
    public volatile List n;              // itch.io catalogue
    public volatile List o;              // SideQuest search results
    public volatile List p;              // itch.io search results
    public volatile boolean q;           // SideQuest catalogue is loading
    public volatile boolean r;           // itch.io catalogue is loading
    public volatile boolean s;           // next SideQuest page is loading
    public volatile boolean t;           // next itch.io page is loading
    public volatile boolean u;           // SideQuest may have more
    public volatile boolean v;           // itch.io may have more
    public volatile int w;               // next SideQuest offset
    public volatile int x;               // last itch.io page
    public volatile boolean y;           // search is running
    public volatile boolean z;           // itch.io search is running

    // Constructor: thread pools, folders, cached catalog.json and the wishlist from "store_sq_wishlist".
    public I5(Activity activity, SharedPreferences preferences, a4 onChanged) {
        this.f = Executors.newFixedThreadPool(4);
        this.g = new ThreadPoolExecutor(4, 4, 0L, TimeUnit.SECONDS, new F5());
        this.h = Executors.newFixedThreadPool(2);
        this.i = new ConcurrentHashMap();
        this.j = new G5(this);
        this.k = Collections.newSetFromMap(new ConcurrentHashMap());
        this.l = new LinkedHashMap();
        this.m = Collections.EMPTY_LIST;
        this.n = Collections.EMPTY_LIST;
        this.o = Collections.EMPTY_LIST;
        this.p = Collections.EMPTY_LIST;
        this.q = false;
        this.r = false;
        this.s = false;
        this.t = false;
        this.u = true;
        this.v = true;
        this.w = 64;
        this.x = 1;
        this.y = false;
        this.z = false;
        this.A = "";
        this.B = "";
        this.C = false;
        this.D = false;
        this.a = activity.getApplicationContext();
        this.b = preferences;
        this.c = onChanged;
        this.d = new File(this.a.getFilesDir(), "store_sq_cache");
        this.d.mkdirs();
        File apkDir = this.a.getExternalFilesDir("apks");
        if (apkDir == null) {
            apkDir = new File(this.a.getFilesDir(), "apks");
        }
        this.e = apkDir;
        apkDir.mkdirs();
        try {
            File catalog = new File(this.d, "catalog.json");
            if (catalog.isFile()) {
                JSONArray array = new JSONArray(new String(B(catalog), StandardCharsets.UTF_8));
                ArrayList items = new ArrayList();
                for (int index = 0; index < array.length(); index++) {
                    H5 item = k(array.optJSONObject(index));
                    if (item != null) {
                        this.i.put(item.a, item);
                        items.add(item);
                    }
                }
                this.m = items;
            }
        } catch (Throwable ignored) {
        }
        try {
            String saved = this.b.getString("store_sq_wishlist", "");
            if (!saved.isEmpty()) {
                JSONArray array = new JSONArray(saved);
                synchronized (this.l) {
                    for (int index = 0; index < array.length(); index++) {
                        H5 item = k(array.optJSONObject(index));
                        if (item != null) {
                            this.l.put(item.a, item);
                            this.i.putIfAbsent(item.a, item);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Reads a whole file. Suggested name: readFile.
    public static byte[] B(File file) throws Exception {
        try (FileInputStream in = new FileInputStream(file);
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
            return out.toByteArray();
        }
    }

    // Gets the download address of an itch.io item from its page, as the site's own download button does.
    // Null when there is none. Suggested name: resolveItchDownload.
    public static String C(H5 item) {
        if (item == null || item.m == null || !item.m.startsWith("http")) {
            return null;
        }
        String page = item.m.replaceAll("/+$", "");
        String[] response = p(page, null);
        if (response == null || response[0] == null) {
            return null;
        }
        String cookies = response[1];
        String csrf = h(response[0]);
        String uploadId = j(response[0]);
        String referer = page;
        if (uploadId == null) {
            String downloadPage = q(page + "/download_url", csrf, page, cookies);
            if (downloadPage != null) {
                String[] second = p(downloadPage, cookies);
                if (second != null && second[0] != null) {
                    cookies = second[1];
                    String secondCsrf = h(second[0]);
                    if (secondCsrf != null) {
                        csrf = secondCsrf;
                    }
                    uploadId = j(second[0]);
                    referer = downloadPage;
                }
            }
        }
        if (uploadId == null) {
            return null;
        }
        return q(page + "/file/" + uploadId + "?source=game_download&as_props=1", csrf, referer, cookies);
    }

    // Store item to JSON for catalog.json and the wishlist. Counterpart of k. Suggested name: toJson.
    public static JSONObject G(H5 item) throws Exception {
        JSONObject json = new JSONObject();
        json.put("id", item.a);
        json.put("name", item.b);
        json.put("pkg", item.c);
        json.put("pub", item.d);
        json.put("pf", item.e);
        json.put("pn", item.o);
        json.put("desc", item.f);
        json.put("rd", item.g);
        json.put("sz", item.h);
        json.put("img", item.i);
        json.put("cat", item.j);
        json.put("apk", item.l);
        json.put("web", item.m);
        json.put("dapk", item.w);
        json.put("dl", item.q);
        json.put("mp", item.r);
        json.put("coop", item.s);
        json.put("sit", item.t);
        json.put("std", item.u);
        json.put("rm", item.v);
        json.put("cmf", item.k == null ? "Comfortable" : item.k);
        json.put("rat", (double) item.p);
        JSONArray genres = new JSONArray();
        for (Object genre : item.C) {
            genres.put((String) genre);
        }
        json.put("g", genres);
        return json;
    }

    // Replaces the basic HTML entities and trims; null becomes "". Suggested name: unescapeHtml.
    public static String J(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&#x27;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").trim();
    }

    // Removes Markdown images, links, headings and bold marks. Suggested name: stripMarkdown.
    public static String a(String text) {
        if (text == null || text.isEmpty() || "null".equals(text)) {
            return "";
        }
        return text.replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", "")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]*\\)", "$1")
                .replaceAll("(?m)^#+\\s*", "")
                .replace("**", "")
                .replace("__", "")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    // Decodes an image from a file (or from bytes when file is null) as RGB_565, subsampled while it is
    // wider than 2 * width. Suggested name: decodeScaled.
    public static Bitmap b(File file, byte[] bytes, int width) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            if (file != null) {
                BitmapFactory.decodeFile(file.getPath(), bounds);
            } else {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            }
            int sample = 1;
            while (bounds.outWidth / sample > width * 2) {
                sample <<= 1;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            if (file != null) {
                return BitmapFactory.decodeFile(file.getPath(), options);
            }
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // link_url of SideQuest is an address or a JSON object of addresses. Prefers one with ".apk", else the
    // first one. Suggested name: pickLink.
    public static String g(String link) {
        if (link.isEmpty()) {
            return null;
        }
        if (link.startsWith("{")) {
            try {
                JSONObject json = new JSONObject(link);
                String first = null;
                Iterator keys = json.keys();
                while (keys.hasNext()) {
                    String value = json.optString((String) keys.next(), "").trim();
                    if (value.startsWith("http")) {
                        if (value.toLowerCase(Locale.ROOT).contains(".apk")) {
                            return value;
                        }
                        if (first == null) {
                            first = value;
                        }
                    }
                }
                return first;
            } catch (Throwable ignored) {
            }
        }
        return link.startsWith("http") ? link : null;
    }

    // Reads the form token from an itch.io page. Suggested name: findCsrfToken.
    public static String h(String html) {
        if (html == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("name=\"csrf_token\"\\s+(?:value|content)=\"([^\"]+)\"").matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }
        matcher = Pattern.compile("(?:value|content)=\"([^\"]+)\"\\s+name=\"csrf_token\"").matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    // Picks the upload id on an itch.io page: first with ".apk" near it, else Android/Quest, else ".zip".
    // Suggested name: findUploadId.
    public static String j(String html) {
        if (html == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("data-upload_id=\"(\\d+)\"").matcher(html);
        String android = null;
        String zip = null;
        while (matcher.find()) {
            String id = matcher.group(1);
            String around = html.substring(Math.max(0, matcher.start() - 160),
                    Math.min(html.length(), matcher.end() + 480)).toLowerCase(Locale.ROOT);
            if (around.contains(".apk")) {
                return id;
            }
            if (android == null && (around.contains("icon-android") || around.contains("android")
                    || around.contains("quest"))) {
                android = id;
            }
            if (zip == null && around.contains(".zip")) {
                zip = id;
            }
        }
        return android != null ? android : zip;
    }

    // JSON from G back to a store item; null without id or name. Suggested name: fromJson.
    public static H5 k(JSONObject json) {
        if (json == null) {
            return null;
        }
        String id = json.optString("id");
        String name = json.optString("name");
        if (id.isEmpty() || name.isEmpty()) {
            return null;
        }
        H5 item = new H5();
        item.a = id;
        item.b = name;
        item.c = json.optString("pkg");
        item.d = json.optString("pub", "SideQuest");
        item.e = json.optString("pf", "Free");
        item.o = json.optDouble("pn", 0.0);
        item.f = json.optString("desc");
        item.g = json.optString("rd");
        item.h = json.optString("sz");
        item.i = json.optString("img");
        item.j = json.optString("cat", "Games");
        item.l = json.optString("apk", "");
        item.m = json.optString("web", "");
        item.w = json.optBoolean("dapk", true);
        item.q = json.optInt("dl", 0);
        item.r = json.optBoolean("mp");
        item.s = json.optBoolean("coop");
        item.t = json.optBoolean("sit", true);
        item.u = json.optBoolean("std", true);
        item.v = json.optBoolean("rm", true);
        item.k = json.optString("cmf", "Comfortable");
        item.p = (float) json.optDouble("rat", 4.5);
        JSONArray genres = json.optJSONArray("g");
        if (genres != null) {
            for (int index = 0; index < genres.length(); index++) {
                item.C.add(genres.optString(index));
            }
        }
        return item;
    }

    // HTTP GET; null unless the status is 200. Suggested name: download.
    public static byte[] n(String address) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; Quest 2) AppleWebKit/537.36");
            if (connection.getResponseCode() != 200) {
                return null;
            }
            try (InputStream in = connection.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                }
                return out.toByteArray();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    // HTTP GET as UTF-8 text, or null. Suggested name: downloadText.
    public static String o(String address) {
        byte[] bytes = n(address);
        if (bytes == null) {
            return null;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // HTTP GET with cookies. Returns {page text, old and new cookies} or null unless the status is 2xx.
    // Suggested name: getWithCookies.
    public static String[] p(String address, String cookies) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(9000);
            connection.setReadTimeout(12000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; Quest 2) AppleWebKit/537.36");
            if (cookies != null && !cookies.isEmpty()) {
                connection.setRequestProperty("Cookie", cookies);
            }
            int code = connection.getResponseCode();
            StringBuilder jar = new StringBuilder();
            if (cookies != null && !cookies.isEmpty()) {
                jar.append(cookies);
            }
            Map headers = connection.getHeaderFields();
            if (headers != null) {
                for (Object item : headers.entrySet()) {
                    Map.Entry entry = (Map.Entry) item;
                    if (entry.getKey() == null || !((String) entry.getKey()).equalsIgnoreCase("Set-Cookie")
                            || entry.getValue() == null) {
                        continue;
                    }
                    for (Object value : (List) entry.getValue()) {
                        String cookie = (String) value;
                        int end = cookie.indexOf(';');
                        if (end > 0) {
                            cookie = cookie.substring(0, end);
                        }
                        if (jar.length() > 0) {
                            jar.append("; ");
                        }
                        jar.append(cookie);
                    }
                }
            }
            if (code < 200 || code >= 300) {
                connection.disconnect();
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                }
            }
            return new String[] {out.toString("UTF-8"), jar.toString()};
        } catch (Throwable ignored) {
            return null;
        }
    }

    // POST of the csrf_token form; returns "url" from the JSON answer, or null. Suggested name: postForUrl.
    public static String q(String address, String csrf, String referer, String cookies) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(9000);
            connection.setReadTimeout(12000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; Quest 2) AppleWebKit/537.36");
            connection.setRequestProperty("X-Requested-With", "XMLHttpRequest");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            if (referer != null) {
                connection.setRequestProperty("Referer", referer);
            }
            if (cookies != null && !cookies.isEmpty()) {
                connection.setRequestProperty("Cookie", cookies);
            }
            byte[] body;
            if (csrf != null && !csrf.isEmpty()) {
                body = ("csrf_token=" + URLEncoder.encode(csrf, "UTF-8")).getBytes(StandardCharsets.UTF_8);
            } else {
                body = new byte[0];
            }
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }
            if (connection.getResponseCode() < 200 || connection.getResponseCode() >= 300) {
                connection.disconnect();
                return null;
            }
            ByteArrayOutputStream answer = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    answer.write(buffer, 0, count);
                }
            }
            String url = new JSONObject(answer.toString("UTF-8")).optString("url", "").trim();
            return url.startsWith("http") ? url : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Loads the details of an item: screenshots for itch.io; package, version, text, size, screenshots and
    // links for SideQuest. Sets item.x. Suggested name: loadDetails.
    public static void s(H5 item) {
        if (item.a != null && item.a.startsWith("itch_")) {
            if (item.m != null && item.m.startsWith("http")) {
                String html = o(item.m);
                if (html != null && !html.isEmpty()) {
                    LinkedHashSet images = new LinkedHashSet();
                    if (item.i != null && !item.i.isEmpty()) {
                        images.add(item.i);
                    }
                    Matcher matcher = Pattern.compile(
                            "https://img\\.itch\\.zone/[^\"'\\s<>]+\\.(?:png|jpg|jpeg|webp)").matcher(html);
                    while (matcher.find() && images.size() < 6) {
                        String image = matcher.group(0);
                        if (!image.contains("32x32") && !image.contains("16x16") && !image.contains("50x50")) {
                            images.add(image);
                        }
                    }
                    synchronized (item.D) {
                        item.D.clear();
                        item.D.addAll(images);
                    }
                }
            }
            item.x = true;
            return;
        }

        String text = o("https://api.sidequestvr.com/v2/apps/" + item.a);
        if (text == null || !text.startsWith("{")) {
            return;
        }
        try {
            JSONObject json = new JSONObject(text);
            String packageName = json.optString("packagename", "").trim();
            if (!packageName.isEmpty() && !"null".equals(packageName)) {
                item.c = packageName;
            }
            String version = json.optString("versionname", "").trim();
            if (!version.isEmpty() && !"null".equals(version)) {
                item.n = version;
            }
            String description = a(json.optString("description", ""));
            if (!description.isEmpty()) {
                item.f = description;
            }
            String developer = json.optString("developer_name", "").trim();
            if (developer.isEmpty() || "null".equals(developer)) {
                developer = json.optString("author_name", "").trim();
            }
            if (!developer.isEmpty() && !"null".equals(developer)) {
                item.d = developer;
            }
            long size = json.optLong("apk_size", 0L);
            if (size <= 0L) {
                size = json.optLong("size", 0L);
            }
            if (size > 0L) {
                double megabytes = (double) size / 1048576.0;
                if (megabytes >= 1024.0) {
                    item.h = String.format(Locale.US, "%.2f GB", megabytes / 1024.0);
                } else {
                    item.h = String.format(Locale.US, "%.0f MB", megabytes);
                }
            }
            JSONArray screenshots = json.optJSONArray("screenshots");
            if (screenshots != null) {
                synchronized (item.D) {
                    item.D.clear();
                    for (int index = 0; index < screenshots.length() && index < 6; index++) {
                        String image = screenshots.optString(index, "").trim();
                        if (!image.startsWith("http")) {
                            JSONObject entry = screenshots.optJSONObject(index);
                            if (entry != null) {
                                image = entry.optString("url", entry.optString("image_url", "")).trim();
                            }
                        }
                        if (image.startsWith("http")) {
                            item.D.add(image);
                        }
                    }
                }
            }
            JSONArray urls = json.optJSONArray("urls");
            String apk = null;
            String page = null;
            if (urls != null) {
                for (int index = 0; index < urls.length(); index++) {
                    JSONObject entry = urls.optJSONObject(index);
                    if (entry == null) {
                        continue;
                    }
                    String provider = entry.optString("provider", "");
                    String link = entry.optString("link_url", "").trim();
                    if (link.isEmpty() || "null".equals(link)) {
                        continue;
                    }
                    String address = g(link);
                    if (address != null && (provider.equalsIgnoreCase("APK")
                            || address.toLowerCase(Locale.ROOT).contains(".apk"))) {
                        apk = address;
                        break;
                    }
                    if (page == null && link.startsWith("http")) {
                        page = link;
                    }
                }
            }
            if (apk != null) {
                item.l = apk;
                item.w = true;
            }
            if (item.m == null || item.m.isEmpty()) {
                item.m = page != null ? page : "https://sidequestvr.com/app/" + item.a;
            }
            item.x = true;
        } catch (Throwable ignored) {
        }
    }

    // Opens a download from a byte offset and follows at most 6 redirects by hand. Null unless 2xx.
    // Suggested name: openDownload.
    public static HttpURLConnection w(String address, long offset) throws java.io.IOException {
        if (address == null) {
            return null;
        }
        for (int hop = 0; hop < 6; hop++) {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept-Encoding", "identity");
            if (offset > 0L) {
                connection.setRequestProperty("Range", "bytes=" + offset + "-");
            }
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; Quest 2) AppleWebKit/537.36");
            int code = connection.getResponseCode();
            if (code != 301 && code != 302 && code != 307 && code != 308) {
                if (code >= 200 && code < 300) {
                    return connection;
                }
                connection.disconnect();
                return null;
            }
            String location = connection.getHeaderField("Location");
            connection.disconnect();
            if (location == null || location.isEmpty()) {
                return null;
            }
            address = new URL(new URL(address), location).toString();
        }
        return null;
    }

    // Reads an itch.io RSS feed into the map (id -> H5). item.w stays false here. Suggested name: parseItchFeed.
    public static void x(String xml, LinkedHashMap result) throws Exception {
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(new StringReader(xml));
        int event = parser.getEventType();
        String link = "";
        String plainTitle = "";
        String title = "";
        String imageUrl = "";
        String price = "";
        String description = "";
        String pubDate = "";
        boolean inItem = false;
        String tag = null;
        while (event != 1) {
            if (event == 2) {
                tag = parser.getName();
                if ("item".equalsIgnoreCase(tag)) {
                    link = "";
                    plainTitle = "";
                    title = "";
                    imageUrl = "";
                    price = "";
                    description = "";
                    pubDate = "";
                    inItem = true;
                }
            } else if (event == 4 && inItem && tag != null) {
                String text = parser.getText();
                if (text != null) {
                    if ("title".equalsIgnoreCase(tag)) {
                        title = o.a.h(title, text);
                    } else if ("plainTitle".equalsIgnoreCase(tag)) {
                        plainTitle = o.a.h(plainTitle, text);
                    } else if ("link".equalsIgnoreCase(tag)) {
                        link = o.a.h(link, text);
                    } else if ("imageurl".equalsIgnoreCase(tag)) {
                        imageUrl = o.a.h(imageUrl, text);
                    } else if ("price".equalsIgnoreCase(tag)) {
                        price = o.a.h(price, text);
                    } else if ("description".equalsIgnoreCase(tag)) {
                        description = o.a.h(description, text);
                    } else if ("pubDate".equalsIgnoreCase(tag)) {
                        pubDate = o.a.h(pubDate, text);
                    }
                }
            } else if (event == 3) {
                if ("item".equalsIgnoreCase(parser.getName()) && inItem) {
                    String page = link.trim();
                    String name = plainTitle.trim().isEmpty()
                            ? title.replaceAll("\\s*\\[[^\\]]*\\]", "").trim() : plainTitle.trim();
                    if (!page.isEmpty() && !name.isEmpty()) {
                        String id = o.a.m("itch_", Integer.toHexString(page.hashCode()));
                        if (!result.containsKey(id)) {
                            H5 item = new H5();
                            item.a = id;
                            item.b = name;
                            item.j = "itch.io";
                            item.m = page;
                            item.i = imageUrl.trim();
                            if (item.i.isEmpty()) {
                                Matcher image = Pattern.compile("src=\"(https://img\\.itch\\.zone/[^\"]+)\"")
                                        .matcher(description);
                                if (image.find()) {
                                    item.i = image.group(1);
                                }
                            }
                            Matcher creator = Pattern.compile("https?://([^./]+)\\.itch\\.io").matcher(page);
                            item.d = creator.find() ? creator.group(1) : "itch.io Creator";
                            String priceText = price.trim();
                            if (!priceText.isEmpty() && !priceText.equals("$0.00") && !priceText.equals("0.00")) {
                                item.e = priceText;
                                try {
                                    item.o = Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
                                } catch (Throwable ignored) {
                                    item.o = 0.0;
                                }
                            } else {
                                item.o = 0.0;
                                item.e = "Free";
                            }
                            item.f = description.replaceAll("<[^>]+>", " ").replace("&amp;", "&")
                                    .replace("&quot;", "\"").replace("&#39;", "'").replaceAll("\\s+", " ").trim();
                            if (item.f.isEmpty()) {
                                item.f = "VR experience hosted on itch.io.";
                            }
                            String date = pubDate.trim();
                            if (date.length() > 16) {
                                date = date.substring(5, 16).trim();
                            }
                            item.g = date.isEmpty() ? "itch.io" : date;
                            item.h = "itch.io";
                            item.p = 4.6f;
                            item.u = true;
                            item.t = true;
                            item.k = "Comfortable";
                            Matcher tags = Pattern.compile("\\[([^\\]]+)\\]").matcher(title);
                            while (tags.find()) {
                                String genre = tags.group(1).trim();
                                if (!genre.equalsIgnoreCase("Free") && !genre.equalsIgnoreCase("Windows")
                                        && !genre.equalsIgnoreCase("macOS") && !genre.equalsIgnoreCase("Linux")
                                        && !genre.equalsIgnoreCase("Android") && !genre.equalsIgnoreCase("Web")
                                        && !genre.startsWith("$") && item.C.size() < 3) {
                                    item.C.add(genre);
                                }
                            }
                            if (item.C.isEmpty()) {
                                item.C.add("VR");
                            }
                            result.put(id, item);
                        }
                    }
                    inItem = false;
                }
                tag = null;
            }
            event = parser.next();
        }
    }

    // Reads the game cells of an itch.io browse or search page into the map, at most 45 entries in it.
    // Suggested name: parseItchPage.
    public static void y(String html, LinkedHashMap result) {
        String[] cells = html.split("class=\"game_cell[\\s\"]");
        Pattern linkPattern = Pattern.compile("href=\"(https://[^\"]+\\.itch\\.io/[^\"]+)\"");
        Pattern imagePattern = Pattern.compile("(?:data-lazy_src|src)=\"(https://img\\.itch\\.zone/[^\"]+)\"");
        Pattern titlePattern = Pattern.compile("class=\"title game_link\"[^>]*>([^<]+)<");
        Pattern authorPattern = Pattern.compile("class=\"game_author\"[^>]*>.*?<a[^>]*>([^<]+)<", 32);
        Pattern pricePattern = Pattern.compile("class=\"price_value\"[^>]*>([^<]+)<");
        Pattern textPattern = Pattern.compile("class=\"game_text\"[^>]*>([^<]+)<");
        for (int index = 1; index < cells.length && result.size() < 45; index++) {
            String cell = cells[index];
            if (cell.length() > 4500) {
                cell = cell.substring(0, 4500);
            }
            Matcher link = linkPattern.matcher(cell);
            Matcher title = titlePattern.matcher(cell);
            if (!link.find() || !title.find()) {
                continue;
            }
            String page = link.group(1).trim();
            String name = J(title.group(1));
            if (page.isEmpty() || name.isEmpty()) {
                continue;
            }
            String id = o.a.m("itch_", Integer.toHexString(page.hashCode()));
            if (result.containsKey(id)) {
                continue;
            }
            H5 item = new H5();
            item.a = id;
            item.b = name;
            item.j = "itch.io";
            item.m = page;
            Matcher image = imagePattern.matcher(cell);
            if (image.find()) {
                item.i = image.group(1).trim();
            }
            Matcher author = authorPattern.matcher(cell);
            if (author.find()) {
                item.d = J(author.group(1));
            } else {
                Matcher creator = Pattern.compile("https?://([^./]+)\\.itch\\.io").matcher(page);
                item.d = creator.find() ? creator.group(1) : "itch.io Creator";
            }
            Matcher price = pricePattern.matcher(cell);
            if (price.find()) {
                item.e = J(price.group(1));
                try {
                    item.o = Double.parseDouble(item.e.replaceAll("[^0-9.]", ""));
                } catch (Throwable ignored) {
                    item.o = 0.0;
                }
            } else {
                item.o = 0.0;
                item.e = "Free";
            }
            Matcher text = textPattern.matcher(cell);
            item.f = text.find() ? J(text.group(1)) : "Game hosted on itch.io.";
            item.g = "itch.io";
            item.h = "itch.io";
            item.p = 4.6f;
            item.u = true;
            item.t = true;
            item.w = item.o <= 0.001;
            item.k = "Comfortable";
            item.C.add("VR");
            result.put(id, item);
        }
    }

    // SideQuest API object to a store item. Genres, modes and comfort are guessed from words in the name and
    // summary. forcedCategory replaces the guessed category. Suggested name: parseSideQuestApp.
    public static H5 z(JSONObject json, String forcedCategory) {
        if (json == null) {
            return null;
        }
        String id = json.optString("apps_id", "").trim();
        String name = json.optString("name", "").trim();
        if (id.isEmpty() || name.isEmpty()) {
            return null;
        }
        H5 item = new H5();
        item.a = id;
        item.b = name;
        String packageName = json.optString("packagename", "");
        item.c = "null".equals(packageName) ? "" : packageName;
        item.d = "SideQuest";
        item.e = "Free";
        item.o = 0.0;
        item.w = json.optBoolean("has_apk", true);
        item.q = json.optInt("downloads", 0);
        item.p = (float) json.optDouble("rating", 4.5);
        if (item.p <= 0.0f) {
            item.p = 4.5f;
        }
        item.i = json.optString("image_url", "");
        String summary = json.optString("summary", "").trim();
        item.f = a(summary);
        String externalUrl = json.optString("external_listing_url", "");
        String oculusUrl = json.optString("oculus_url", "");
        if (!oculusUrl.isEmpty() && !"null".equals(oculusUrl)) {
            item.m = oculusUrl;
        } else if (!externalUrl.isEmpty() && !"null".equals(externalUrl)) {
            item.m = externalUrl;
        } else {
            item.m = "https://sidequestvr.com/app/".concat(id);
        }
        String created = json.optString("created_at", "");
        item.g = created.length() >= 10 ? created.substring(0, 10) : "Available Now";

        String words = o.a.n(name, " ", summary).toLowerCase(Locale.ROOT);
        // First entry is the genre, the others are its search words.
        String[][] genres = {
            {"Action", "action", "fight", "combat", "slash", "sword"},
            {"Shooter", "shoot", "gun", "fps", "sniper", "zombie"},
            {"Arcade", "arcade", "retro", "classic", "score"},
            {"Adventure", "adventure", "quest", "explore", "story"},
            {"Simulation", "sim", "flight", "driving", "racing"},
            {"Puzzle", "puzzle", "escape", "logic", "physics"},
            {"Rhythm", "rhythm", "music", "beat", "dance"},
            {"Social", "social", "chat", "hangout", "multiplayer"},
            {"Sports", "sport", "golf", "boxing", "tennis"},
            {"Survival", "surviv", "horror", "craft", "scary"},
            {"Media", "video", "movie", "player", "cinema"},
            {"Utilities", "utility", "tool", "launcher", "file"}
        };
        for (int index = 0; index < 12; index++) {
            String[] genre = genres[index];
            for (int word = 1; word < genre.length; word++) {
                if (words.contains(genre[word])) {
                    item.C.add(genre[0]);
                    break;
                }
            }
            if (item.C.size() >= 2) {
                break;
            }
        }
        if (item.C.isEmpty()) {
            item.C.add("VR");
        }
        item.s = words.contains("co-op") || words.contains("coop") || words.contains("team");
        item.r = item.s || words.contains("multiplayer") || words.contains("pvp") || words.contains("online")
                || words.contains("friends");
        item.t = true;
        item.u = true;
        item.v = words.contains("roomscale") || words.contains("shooter") || words.contains("action")
                || words.contains("rhythm");
        item.k = words.contains("racing") || words.contains("flight") || words.contains("intense")
                || words.contains("roller") ? "Moderate" : "Comfortable";
        int category = json.optInt("app_categories_id", 1);
        if (forcedCategory != null) {
            item.j = forcedCategory;
        } else if (category == 2 || words.contains("utility") || words.contains("launcher")
                || words.contains("browser") || words.contains("tool")) {
            item.j = "Apps";
        } else if (category == 3 || words.contains("video") || words.contains("cinema") || words.contains("media")
                || words.contains("relax")) {
            item.j = "Entertainment";
        } else {
            item.j = "Games";
        }
        return item;
    }

    // Loads a cover ahead of time on pool h (E5 case 0). Suggested name: preloadCover.
    public final void A(H5 item) {
        if (item == null || item.a == null || item.i == null || item.i.isEmpty()) {
            return;
        }
        this.h.submit(new E5(this, item, 0));
    }

    // Saves the wishlist to "store_sq_wishlist". Suggested name: saveWishlist.
    public final void D() {
        try {
            JSONArray array = new JSONArray();
            synchronized (this.l) {
                for (Object item : this.l.values()) {
                    array.put(G((H5) item));
                }
            }
            this.b.edit().putString("store_sq_wishlist", array.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // Starts a search on SideQuest and itch.io; an empty text clears the results. Suggested name: search.
    public final void E(String text) {
        text = text == null ? "" : text.trim();
        this.A = text;
        if (text.isEmpty()) {
            this.o = Collections.EMPTY_LIST;
            this.y = false;
            this.p = Collections.EMPTY_LIST;
            this.z = false;
            this.B = "";
            this.c.run();
            return;
        }
        this.y = true;
        this.e();
        this.F(text);
        this.c.run();
        this.f.submit(new C5(this, text, 0));
    }

    // Starts a search on itch.io only. Suggested name: searchItch.
    public final void F(String text) {
        text = text == null ? "" : text.trim();
        this.B = text;
        if (text.isEmpty()) {
            this.p = Collections.EMPTY_LIST;
            this.z = false;
            this.c.run();
            return;
        }
        this.z = true;
        this.c.run();
        this.f.submit(new C5(this, text, 1));
    }

    // Adds or removes an item on the wishlist. True when it was added. Suggested name: toggleWishlist.
    public final boolean H(H5 item) {
        if (item == null || item.a == null) {
            return false;
        }
        boolean added = false;
        synchronized (this.l) {
            if (this.l.containsKey(item.a)) {
                this.l.remove(item.a);
            } else {
                this.l.put(item.a, item);
                added = true;
            }
        }
        this.D();
        this.c.run();
        return added;
    }

    // Drops all cover bitmaps from memory. Suggested name: trimMemory.
    public final void I() {
        synchronized (this.j) {
            this.j.clear();
        }
        for (Object item : this.i.values()) {
            ((H5) item).E = null;
        }
        synchronized (this.l) {
            for (Object item : this.l.values()) {
                ((H5) item).E = null;
            }
        }
    }

    // Number of wishlist items. Suggested name: wishlistSize.
    public final int K() {
        synchronized (this.l) {
            return this.l.size();
        }
    }

    // Starts download and install of an item: new download entry "store." + id in Y0, retry action i(25),
    // work in q(12) on thread "metulas-sq-dl". Suggested name: startDownload.
    public final void c(H5 item, w4 callback) {
        if (item == null || item.y) {
            return;
        }
        item.y = true;
        item.z = 0;
        item.A = "Fetching package\u2026";
        V0 download = Y0.a(o.a.m("store.", item.a), item.b);
        item.B = download;
        download.e = item.c;
        download.f = item.E;
        download.q = new i(this, item, callback, 25);
        this.c.run();
        new Thread(new q(this, item, download, callback, 12), "metulas-sq-dl").start();
    }

    // Returns the file when it is an APK. Otherwise unpacks the first .apk of the zip to apks/sq_<id>_inner.apk
    // and deletes the zip. Null on failure. Suggested name: extractApk.
    public final File d(File file, String id) {
        try (ZipFile zip = new ZipFile(file)) {
            if (zip.getEntry("AndroidManifest.xml") != null) {
                return file;
            }
            Enumeration entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry) entries.nextElement();
                if (entry.isDirectory() || !entry.getName().toLowerCase(Locale.ROOT).endsWith(".apk")) {
                    continue;
                }
                File apk = new File(this.e, "sq_" + id + "_inner.apk");
                try (InputStream in = zip.getInputStream(entry); FileOutputStream out = new FileOutputStream(apk)) {
                    byte[] buffer = new byte[32768];
                    int count;
                    while ((count = in.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                    }
                }
                file.delete();
                return apk;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // Loads the itch.io catalogue once (Z3 case 2). Suggested name: loadItchCatalog.
    public final void e() {
        if (this.D) {
            return;
        }
        this.D = true;
        this.r = true;
        this.c.run();
        new Thread(new Z3(this, 2), "metulas-itch-cat").start();
    }

    // Loads the SideQuest catalogue once (Z3 case 1), then the itch.io one. Suggested name: loadCatalogs.
    public final void f() {
        if (!this.C) {
            this.C = true;
            this.q = true;
            this.c.run();
            new Thread(new Z3(this, 1), "metulas-sq-cat").start();
        }
        this.e();
    }

    // Loads the details of an item in the background (E5 case 1). Suggested name: requestDetails.
    public final void i(H5 item) {
        if (item == null || item.x) {
            return;
        }
        this.f.submit(new E5(this, item, 1));
    }

    // Cover from memory, or null and starts loading it (E5 case 2). A cached null means "no cover".
    // Suggested name: getCover.
    public final Bitmap l(H5 item) {
        if (item == null) {
            return null;
        }
        Bitmap cached;
        synchronized (this.j) {
            cached = (Bitmap) this.j.get(item.a);
        }
        if (cached == null && item.E != null && !item.E.isRecycled()) {
            return item.E;
        }
        if (cached != null && !cached.isRecycled()) {
            item.E = cached;
            return cached;
        }
        if (item.a == null) {
            return null;
        }
        synchronized (this.j) {
            if (this.j.containsKey(item.a)) {
                return null;
            }
        }
        if (item.i == null || item.i.isEmpty() || !this.k.add(item.a)) {
            return null;
        }
        this.g.submit(new E5(this, item, 2));
        return null;
    }

    // Items to show for a tab, search text and the five filters. Tabs: 1 Apps, 2 Entertainment, 3 wishlist,
    // 5 Homes, 6 itch.io, all others Games. Filter values are indexes in F, G, H, I and J.
    // Suggested name: filteredItems.
    public final ArrayList m(int tab, String search, int genre, int rating, int playMode, int playerMode, int deals) {
        List source;
        if (search != null && !search.trim().isEmpty()) {
            String wanted = search.trim().toLowerCase(Locale.ROOT);
            LinkedHashMap found = new LinkedHashMap();
            if (tab == 6) {
                for (Object entry : this.p) {
                    H5 item = (H5) entry;
                    found.put(item.a, item);
                }
                for (Object entry : this.n) {
                    H5 item = (H5) entry;
                    if (!found.containsKey(item.a) && matchesText(item, wanted)) {
                        found.put(item.a, item);
                    }
                }
            } else {
                // Two SideQuest results, then one itch.io result, and so on.
                List sideQuest = this.o;
                List itch = this.p;
                int sideQuestIndex = 0;
                int itchIndex = 0;
                while (sideQuestIndex < sideQuest.size() || itchIndex < itch.size()) {
                    for (int count = 0; count < 2 && sideQuestIndex < sideQuest.size(); count++) {
                        H5 item = (H5) sideQuest.get(sideQuestIndex);
                        found.put(item.a, item);
                        sideQuestIndex++;
                    }
                    if (itchIndex < itch.size()) {
                        H5 item = (H5) itch.get(itchIndex);
                        itchIndex++;
                        found.put(item.a, item);
                    }
                }
                for (Object entry : this.m) {
                    H5 item = (H5) entry;
                    if (!found.containsKey(item.a) && (matchesText(item, wanted) || matchesGenre(item, wanted))) {
                        found.put(item.a, item);
                    }
                }
                for (Object entry : this.n) {
                    H5 item = (H5) entry;
                    if (!found.containsKey(item.a) && (matchesText(item, wanted) || matchesGenre(item, wanted))) {
                        found.put(item.a, item);
                    }
                }
            }
            source = new ArrayList(found.values());
        } else if (tab == 3) {
            synchronized (this.l) {
                source = new ArrayList(this.l.values());
            }
        } else if (tab == 6) {
            source = this.n;
        } else {
            String category;
            if (tab == 1) {
                category = "Apps";
            } else if (tab == 2) {
                category = "Entertainment";
            } else if (tab == 5) {
                category = "Homes";
            } else {
                category = "Games";
            }
            source = new ArrayList();
            for (Object entry : this.m) {
                H5 item = (H5) entry;
                if (category.equals(item.j)) {
                    source.add(item);
                }
            }
        }

        ArrayList result = new ArrayList();
        for (Object entry : source) {
            H5 item = (H5) entry;
            if (genre > 0) {
                String genreName = F[genre].toLowerCase(Locale.ROOT);
                boolean hasGenre = false;
                for (Object value : item.C) {
                    if (((String) value).toLowerCase(Locale.ROOT).contains(genreName)) {
                        hasGenre = true;
                        break;
                    }
                }
                if (!hasGenre && !item.f.toLowerCase(Locale.ROOT).contains(genreName)) {
                    continue;
                }
            }
            if (rating == 1 && item.p < 4.0f) {
                continue;
            }
            if (rating == 2 && item.q < 1000) {
                continue;
            }
            if (rating == 3 && !item.w) {
                continue;
            }
            if (playMode == 1 && !item.t) {
                continue;
            }
            if (playMode == 2 && !item.u) {
                continue;
            }
            if (playMode == 3 && !item.v) {
                continue;
            }
            if (playerMode == 1 && item.r && !item.f.toLowerCase(Locale.ROOT).contains("single")) {
                continue;
            }
            if (playerMode == 2 && !item.r) {
                continue;
            }
            if (playerMode == 3 && !item.s) {
                continue;
            }
            if (deals == 1 && !item.w) {
                continue;
            }
            if (deals == 2 && item.o > 0.001) {
                continue;
            }
            if (deals == 3 && item.w) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    // NOT A SEPARATE METHOD IN THE ORIGINAL: inlined three times in m(). Name, description or publisher
    // contains the lower case text.
    private static boolean matchesText(H5 item, String wanted) {
        return item.b != null && item.b.toLowerCase(Locale.ROOT).contains(wanted)
                || item.f != null && item.f.toLowerCase(Locale.ROOT).contains(wanted)
                || item.d != null && item.d.toLowerCase(Locale.ROOT).contains(wanted);
    }

    // NOT A SEPARATE METHOD IN THE ORIGINAL: inlined twice in m(). One of the genres contains the text.
    private static boolean matchesGenre(H5 item, String wanted) {
        if (item.C != null) {
            for (Object value : item.C) {
                String genre = (String) value;
                if (genre != null && genre.toLowerCase(Locale.ROOT).contains(wanted)) {
                    return true;
                }
            }
        }
        return false;
    }

    // True when the id is on the wishlist. Suggested name: isWishlisted.
    public final boolean r(String id) {
        synchronized (this.l) {
            return id != null && this.l.containsKey(id);
        }
    }

    // Loads the next 36 SideQuest items, up to offset 900 (B5 case 1). Suggested name: loadMoreSideQuest.
    public final void t() {
        if (this.q || this.s || !this.u || this.w > 900) {
            return;
        }
        this.s = true;
        this.c.run();
        int offset = this.w;
        this.w = this.w + 36;
        new Thread(new B5(this, offset, 1), "metulas-cat-more").start();
    }

    // Loads the next itch.io page, up to page 12 (B5 case 0). Suggested name: loadMoreItch.
    public final void u() {
        if (this.r || this.t || !this.v || this.x >= 12) {
            return;
        }
        this.t = true;
        this.c.run();
        int page = this.x + 1;
        this.x = page;
        new Thread(new B5(this, page, 0), "metulas-itch-more").start();
    }

    // Joins several lists of H5 by id, keeps loaded covers and details of older copies, updates i and the
    // wishlist, and adds the items of old that are not in them. Suggested name: merge.
    public final ArrayList v(ArrayList lists, List old) {
        LinkedHashMap merged = new LinkedHashMap();
        int count = lists.size();
        for (int index = 0; index < count; index++) {
            List list = (List) lists.get(index);
            if (list == null) {
                continue;
            }
            for (Object entry : list) {
                H5 item = (H5) entry;
                H5 previous = (H5) merged.get(item.a);
                if (previous == null) {
                    previous = (H5) this.i.get(item.a);
                }
                if (previous != null && previous != item) {
                    if (previous.E != null) {
                        item.E = previous.E;
                    }
                    if (previous.x) {
                        item.l = previous.l;
                        item.c = previous.c;
                        item.f = previous.f;
                        item.x = true;
                    }
                }
                merged.put(item.a, item);
                this.i.put(item.a, item);
                synchronized (this.l) {
                    if (this.l.containsKey(item.a)) {
                        this.l.put(item.a, item);
                    }
                }
            }
        }
        for (Object entry : old) {
            H5 item = (H5) entry;
            merged.putIfAbsent(item.a, item);
        }
        return new ArrayList(merged.values());
    }
}
