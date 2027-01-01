package o;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Environment;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import com.stormwiwormpi.metulas.PhoneVr;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * List of installed apps with icons and cover art. Suggested name: AppLibrary.
 * Class s is one app entry: a=package, b=label, c=store id, d=launch component, e=is VR,
 * f=unknown source, g=system app, h=not installed any more, i=size in bytes, j=install/update time,
 * k=icon 192x192, l=blurred icon 48x27, m=landscape banner, n=dark average colour of the icon.
 * NAME COLLISION: field o hides package o and field a hides class a, so o.a.h(x, y) (string x + y) and
 * o.g.d / o.g.g do not compile as written. They mean the static methods of classes o/a and o/g.
 */
public final class t {
    /** Art file suffixes. Index 0 = landscape, 1 = tall (portrait), 2 = square. */
    public static final String[] n = {".jpg", ".tall", ".square"};
    /** Target decode widths for the same three art kinds. */
    public static final int[] o = {720, 520, 520};
    /** Installers that count as a known source (this app included). */
    public static final String[] p = {
        "com.oculus.ocms", "com.oculus.store", "com.oculus.horizon", "com.android.vending",
        "com.meta.store", "com.oculus.updater", "com.stormwiwormpi.metulas"
    };
    /** Per thread: HTTP status of the last download, 0 when it failed. Supplier is class l. */
    public static final ThreadLocal q = ThreadLocal.withInitial(new l());

    public final r a;                    // art bitmap LRU cache, also the lock for a and b
    public final HashSet b;              // art keys being loaded
    public final ExecutorService c;      // 4 art worker threads
    public final AtomicInteger d;        // counter, used outside this class
    public volatile boolean e;           // art download round is running
    public final Activity f;
    public final SharedPreferences g;    // "v40shell"
    public final x3 h;                   // run() after the list changed
    public final HashMap i;              // package -> last launch Intent
    public final AtomicBoolean j;        // app scan is running
    public volatile long k;              // time of the last scan (ms)
    public volatile List l;              // sorted list of s
    public volatile boolean m;           // true while the first scan is still to come

    // Constructor: caches, 4 worker threads and the "v40shell" preferences.
    public t(Activity activity, x3 onChanged) {
        this.a = new r(32, 0.75f, true, 0);
        this.b = new HashSet();
        this.c = Executors.newFixedThreadPool(4);
        this.d = new AtomicInteger();
        this.i = new HashMap();
        this.j = new AtomicBoolean(false);
        this.k = 0L;
        this.l = Collections.EMPTY_LIST;
        this.m = true;
        this.f = activity;
        this.g = activity.getSharedPreferences("v40shell", 0);
        this.h = onChanged;
    }

    // True when the last download of this thread gave a definite answer: 200, or 4xx except 408 and 429.
    // Suggested name: lastAnswerWasDefinite.
    public static boolean b() {
        int status = ((int[]) q.get())[0];
        if (status == 200) {
            return true;
        }
        return status >= 400 && status < 500 && status != 408 && status != 429;
    }

    // Decodes an art file as RGB_565, subsampled near the target width of its kind. Null on failure.
    // Suggested name: decodeArt.
    public static Bitmap e(File file, int kind) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), bounds);
            if (bounds.outWidth <= 0) {
                return null;
            }
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= o[kind]) {
                sample = sample * 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Total size in bytes of a file or folder, at most 4 levels below the start.
    // Suggested name: sizeOf.
    public static long f(File file, int depth) {
        long total = 0L;
        if (file == null || depth > 4) {
            return total;
        }
        if (file.isFile()) {
            return file.length();
        }
        File[] children = file.listFiles();
        if (children == null) {
            return total;
        }
        for (File child : children) {
            total += f(child, depth + 1);
        }
        return total;
    }

    // Downloads cover art for one app from several sources and saves it in artDir.
    // Returns 0 = landscape art found, 1 = there is none (definite), 2 = a source failed, try later.
    // Suggested name: fetchArt.
    public static int g(s app, File artDir) throws Exception {
        String storeId = "";
        if (app.c != null && app.c.matches("\\d{6,}")) {
            storeId = app.c;
        }
        boolean allDefinite;
        if (storeId.isEmpty()) {
            String text = j("https://oculusdb.rui2015.me/api/v1/packagename/" + app.a);
            allDefinite = b();
            if (text != null && text.startsWith("{")) {
                storeId = new JSONObject(text).optString("id", "");
            }
        } else {
            allDefinite = true;
        }

        // Source 1: the store page on meta.com.
        if (!storeId.isEmpty()) {
            int result;
            String html = j("https://www.meta.com/experiences/" + storeId + "/");
            if (html == null) {
                result = b() ? 1 : 2;
            } else {
                Matcher og = Pattern.compile(
                        "(?:name|property)=[\"']og:image[\"'][^>]*content=[\"'](https://[^\"']+)[\"']").matcher(html);
                String ogImage = og.find() ? og.group(1).replace("&amp;", "&") : "";
                boolean landscape = s(ogImage, app, artDir, 0);
                String page = html.replace("\\/", "/").replace("\\u0026", "&").replace("&amp;", "&");
                HashSet seen = new HashSet();
                seen.add(ogImage.split("\\?")[0]);
                Matcher images = Pattern.compile("\"@id\":\"(https://scontent[^\"\\s\\\\<>)]+)").matcher(page);
                int tried = 0;
                boolean tall = false;
                boolean square = false;
                while (images.find() && tried < 4 && (!tall || !square)) {
                    String url = images.group(1);
                    if (url.contains(".mp4")) {
                        continue;
                    }
                    if (!seen.add(url.split("\\?")[0])) {
                        continue;
                    }
                    tried++;
                    byte[] bytes = i(url);
                    int[] size = bytes == null ? null : k(bytes);
                    if (size == null) {
                        continue;
                    }
                    float ratio = (float) size[0] / (float) size[1];
                    if (!square && ratio > 0.95f && ratio < 1.05f) {
                        square = x(bytes, app, artDir, 2);
                    } else if (!tall && ratio < 0.85f) {
                        tall = x(bytes, app, artDir, 1);
                    } else if (!landscape && ratio > 1.5f) {
                        landscape = x(bytes, app, artDir, 0);
                    }
                }
                result = landscape ? 0 : 1;
            }
            if (result == 0) {
                return 0;
            }
            if (result == 2) {
                allDefinite = false;
            }
        }

        // Source 2: the MetaMetadata repository.
        String meta = j("https://raw.githubusercontent.com/threethan/MetaMetadata/main/data/common/" + app.a + ".json");
        if (!b()) {
            allDefinite = false;
        }
        if (meta != null && meta.startsWith("{")) {
            JSONObject json = new JSONObject(meta);
            boolean landscape = s(json.optString("landscape"), app, artDir, 0)
                    || s(json.optString("hero"), app, artDir, 0);
            s(json.optString("portrait"), app, artDir, 1);
            s(json.optString("square"), app, artDir, 2);
            if (landscape) {
                return 0;
            }
        }

        // Source 3: SideQuest, by equal name first, then by equal package name.
        String wanted = app.b == null ? "" : app.b.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "");
        String wantedShort = wanted.replaceAll("(vr|quest|edition|demo|beta)$", "");
        if (wantedShort.length() >= 4) {
            wanted = wantedShort;
        }
        String found = null;
        if (wanted.length() >= 3) {
            String spaced = app.b.replaceAll("(?<=[a-z])(?=[A-Z])", " ");
            try {
                found = findSideQuestImage(app, wanted, spaced);
            } catch (Throwable ignored) {
                found = null;
            }
        }
        if (!b()) {
            allDefinite = false;
        }
        if (found != null && s(found, app, artDir, 0)) {
            return 0;
        }

        // Source 4: the OculusDB image, set on a blurred 640x360 card when it is not landscape.
        if (!storeId.isEmpty()) {
            byte[] bytes = i("https://oculusdb.rui2015.me/cdn/images/".concat(storeId));
            Bitmap image = null;
            if (bytes != null && bytes.length >= 1024) {
                image = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            }
            if (image != null) {
                boolean fits = (float) image.getWidth() >= (float) image.getHeight() * 1.5f
                        && (float) image.getWidth() <= (float) image.getHeight() * 2.2f;
                if (!fits) {
                    Bitmap card = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(card);
                    Paint paint = new Paint(3);
                    canvas.drawColor(v(image));
                    Bitmap blurred = Bitmap.createScaledBitmap(
                            Bitmap.createScaledBitmap(image, 9, 9, true), 80, 80, true);
                    paint.setAlpha(190);
                    canvas.drawBitmap(blurred, new Rect(0, 17, 80, 62), new RectF(0.0f, 0.0f, 640.0f, 360.0f), paint);
                    paint.setAlpha(255);
                    canvas.drawColor(0x30000000);
                    BitmapShader shader = new BitmapShader(image, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                    Matrix matrix = new Matrix();
                    float scale = 264.0f / (float) Math.min(image.getWidth(), image.getHeight());
                    matrix.setScale(scale, scale);
                    matrix.postTranslate(
                            320.0f - (float) image.getWidth() * scale / 2.0f,
                            180.0f - (float) image.getHeight() * scale / 2.0f);
                    shader.setLocalMatrix(matrix);
                    paint.setShader(shader);
                    canvas.drawRoundRect(new RectF(188.0f, 48.0f, 452.0f, 312.0f), 30.0f, 30.0f, paint);
                    image = card;
                }
                try (FileOutputStream out = new FileOutputStream(new File(artDir, o.a.h(app.a, ".jpg")))) {
                    image.compress(Bitmap.CompressFormat.JPEG, 90, out);
                }
                app.m = image;
                return 0;
            }
        }
        return allDefinite ? 1 : 2;
    }

    // NOT A SEPARATE METHOD IN THE ORIGINAL: this is the inlined SideQuest search of g(), moved out only
    // to avoid labelled jumps. Returns the image address or null; g() catches every Throwable.
    private static String findSideQuestImage(s app, String wanted, String spaced) throws Exception {
        String[] names = spaced.equals(app.b) ? new String[] {app.b} : new String[] {app.b, spaced};
        for (String name : names) {
            String query = URLEncoder.encode(name, "UTF-8").replace("+", "%20");
            String text = j("https://api.sidequestvr.com/v2/apps?limit=8&sortOn=downloads&descending=true&search=" + query);
            if (text == null || !text.startsWith("[")) {
                continue;
            }
            JSONArray results = new JSONArray(text);
            for (int index = 0; index < results.length(); index++) {
                JSONObject item = results.optJSONObject(index);
                if (item == null) {
                    continue;
                }
                String title = item.optString("name", "");
                title = title == null ? "" : title.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "");
                String titleShort = title.replaceAll("(vr|quest|edition|demo|beta)$", "");
                if (titleShort.length() >= 4) {
                    title = titleShort;
                }
                if (title.equals(wanted)) {
                    String image = item.optString("image_url", "");
                    if (image.startsWith("http")) {
                        return image;
                    }
                }
            }
            for (int index = 0; index < Math.min(4, results.length()); index++) {
                JSONObject item = results.optJSONObject(index);
                String appsId = item == null ? "" : item.optString("apps_id", "");
                String detailText = appsId.isEmpty() ? null : j("https://api.sidequestvr.com/v2/apps/" + appsId);
                if (detailText == null || !detailText.startsWith("{")) {
                    continue;
                }
                JSONObject detail = new JSONObject(detailText);
                String image = detail.optString("image_url", item.optString("image_url", ""));
                if (app.a.equalsIgnoreCase(detail.optString("packagename")) && image.startsWith("http")) {
                    return image;
                }
            }
        }
        return null;
    }

    // HTTP GET, at most 12000000 bytes. Null unless the status is 200. Stores the status in q.
    // Suggested name: download.
    public static byte[] i(String address) {
        int[] status = (int[]) q.get();
        status[0] = 0;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(9000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12; Quest 2) AppleWebKit/537.36");
            int code = connection.getResponseCode();
            status[0] = code;
            if (code != 200) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                    if (out.size() > 12000000) {
                        return null;
                    }
                }
            }
            return out.toByteArray();
        } catch (Throwable ignored) {
            status[0] = 0;
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // HTTP GET as UTF-8 text, or null. Suggested name: downloadText.
    public static String j(String address) {
        byte[] bytes = i(address);
        if (bytes == null) {
            return null;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // Width and height of an encoded image, or null below 120x80. Suggested name: imageSize.
    public static int[] k(byte[] bytes) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        int width = options.outWidth;
        if (width < 120) {
            return null;
        }
        int height = options.outHeight;
        if (height < 80) {
            return null;
        }
        return new int[] {width, height};
    }

    // Downloads an image (more than 1024 bytes, at least 120x80) and saves it as art of this kind.
    // Suggested name: downloadArt.
    public static boolean s(String address, s app, File artDir, int kind) {
        if (address == null || !address.startsWith("http")) {
            return false;
        }
        byte[] bytes = i(address);
        return bytes != null && bytes.length > 1024 && k(bytes) != null && x(bytes, app, artDir, kind);
    }

    // Makes a 400x600 portrait cover from a landscape image: blurred fill, dark layer, the image in the
    // middle and a 46 px shadow above and below it. Suggested name: makeTallCover.
    public static Bitmap u(Bitmap source) {
        Bitmap cover = Bitmap.createBitmap(400, 600, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(cover);
        Paint paint = new Paint(3);
        int width = source.getWidth();
        int height = source.getHeight();
        Bitmap blurred = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(source, 12, 7, true), 96, 56, true);
        float drawnHeight = (float) height * 400.0f / (float) width;
        float top = 300.0f - drawnHeight / 2.0f;
        canvas.drawBitmap(blurred, new Rect(29, 0, 67, 56), new RectF(0.0f, 0.0f, 400.0f, 600.0f), paint);
        canvas.drawColor(0x46000000);
        float bottom = top + drawnHeight;
        canvas.drawBitmap(source, (Rect) null, new RectF(0.0f, top, 400.0f, bottom), paint);
        paint.setShader(new LinearGradient(0.0f, top - 46.0f, 0.0f, top, 0, 0x59000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, top - 46.0f, 400.0f, top, paint);
        paint.setShader(new LinearGradient(0.0f, bottom, 0.0f, bottom + 46.0f, 0x59000000, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, bottom, 400.0f, bottom + 46.0f, paint);
        return cover;
    }

    // Average colour of every 6th pixel with alpha >= 200, darkened to 55 %. 0xff3b3b3b when there is none.
    // Suggested name: darkAverageColor.
    public static int v(Bitmap bitmap) {
        long count = 0L;
        long red = 0L;
        long green = 0L;
        long blue = 0L;
        for (int y = 0; y < bitmap.getHeight(); y += 6) {
            for (int x = 0; x < bitmap.getWidth(); x += 6) {
                int pixel = bitmap.getPixel(x, y);
                if ((pixel >>> 24) >= 200) {
                    red += (pixel >> 16) & 0xff;
                    green += (pixel >> 8) & 0xff;
                    blue += pixel & 0xff;
                    count++;
                }
            }
        }
        if (count == 0L) {
            return 0xff3b3b3b;
        }
        return 0xff000000
                | ((int) ((float) (red / count) * 0.55f) << 16)
                | ((int) ((float) (green / count) * 0.55f) << 8)
                | (int) ((float) (blue / count) * 0.55f);
    }

    // Draws a drawable into a new square ARGB_8888 bitmap. Suggested name: drawableToBitmap.
    public static Bitmap w(Drawable drawable, int size) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, size, size);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }

    // Saves art bytes through a .tmp file. Kind 0 is also decoded into app.m; a bad file is deleted.
    // Suggested name: saveArt.
    public static boolean x(byte[] bytes, s app, File artDir, int kind) {
        File target = new File(artDir, o.a.h(app.a, n[kind]));
        File temp = new File(o.a.h(target.getPath(), ".tmp"));
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(bytes);
            }
        } catch (Exception ignored) {
            temp.delete();
            return false;
        }
        if (!temp.renameTo(target)) {
            return false;
        }
        if (kind == 0) {
            Bitmap bitmap = e(target, 0);
            if (bitmap == null) {
                target.delete();
                return false;
            }
            app.m = bitmap;
        }
        return true;
    }

    // Adds one launcher activity to the map (package -> s) with label, flags, size, time, icon and banner.
    // Skips this app, com.android.* except settings, and the chat apps. Suggested name: addApp.
    public final void a(PackageManager pm, HashMap apps, ResolveInfo info, boolean isVr) {
        String packageName = info.activityInfo.packageName;
        if (apps.containsKey(packageName) || packageName.equals(this.f.getPackageName())) {
            return;
        }
        if (packageName.startsWith("com.android.") && !packageName.equals("com.android.settings")) {
            return;
        }
        if (packageName.equals("com.oculus.chats") || packageName.equals("com.oculus.messenger")
                || packageName.equals("com.facebook.orca")) {
            return;
        }
        CharSequence labelText = info.loadLabel(pm);
        String label = labelText == null ? packageName : labelText.toString();
        if (label.equalsIgnoreCase("Chats") && packageName.startsWith("com.oculus.")) {
            return;
        }
        s app = new s();
        app.a = packageName;
        app.d = new ComponentName(packageName, info.activityInfo.name);
        app.e = isVr;
        app.b = label;
        try {
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            boolean system = (appInfo.flags & 1) != 0;
            String installer;
            try {
                // o.g.d = getInstallSourceInfo, o.g.g = getInstallingPackageName
                installer = o.g.g(o.g.d(pm, packageName));
            } catch (Exception ignored) {
                installer = null;
            }
            boolean knownSource = false;
            if (installer != null) {
                for (int index = 0; index < 7; index++) {
                    if (p[index].equals(installer)) {
                        knownSource = true;
                    }
                }
            }
            app.f = !system && !knownSource;
            app.g = system;
            long size = 0L;
            if (appInfo.publicSourceDir != null) {
                File apk = new File(appInfo.publicSourceDir);
                if (apk.isFile()) {
                    size = apk.length();
                }
            } else if (appInfo.sourceDir != null) {
                File apk = new File(appInfo.sourceDir);
                if (apk.isFile()) {
                    size = apk.length();
                }
            }
            if (appInfo.splitPublicSourceDirs != null) {
                for (String split : appInfo.splitPublicSourceDirs) {
                    if (split != null) {
                        File splitFile = new File(split);
                        if (splitFile.isFile()) {
                            size += splitFile.length();
                        }
                    }
                }
            }
            File obb = new File(Environment.getExternalStorageDirectory(), "Android/obb/" + packageName);
            if (obb.isDirectory()) {
                size += f(obb, 0);
            }
            File data = new File(Environment.getExternalStorageDirectory(), "Android/data/" + packageName);
            if (data.isDirectory()) {
                size += f(data, 0);
            }
            app.i = size;
            try {
                PackageInfo packageInfo = pm.getPackageInfo(packageName, 0);
                app.j = packageInfo.lastUpdateTime > 0L ? packageInfo.lastUpdateTime : packageInfo.firstInstallTime;
            } catch (Throwable ignored) {
            }
        } catch (Exception ignored) {
        }
        try {
            app.k = w(info.loadIcon(pm), 192);
            app.n = v(app.k);
            app.l = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(app.k, 6, 4, true), 48, 27, true);
        } catch (Exception ignored) {
        }
        try {
            File art = new File(this.d(), packageName + ".jpg");
            if (art.isFile()) {
                app.m = e(art, 0);
            }
            Drawable banner = null;
            if (app.m == null) {
                banner = info.activityInfo.loadBanner(pm);
            }
            if (banner == null && app.m == null) {
                banner = info.activityInfo.applicationInfo.loadBanner(pm);
            }
            if (banner != null) {
                Bitmap bitmap = Bitmap.createBitmap(512, 288, Bitmap.Config.ARGB_8888);
                banner.setBounds(0, 0, 512, 288);
                banner.draw(new Canvas(bitmap));
                app.m = bitmap;
            }
        } catch (Throwable ignored) {
        }
        apps.put(packageName, app);
    }

    // Returns art of a kind from memory, or null and starts loading it; k runs onLoaded when done.
    // A cached null means "no such art". Suggested name: getArt.
    public final Bitmap c(s app, int kind, Runnable onLoaded) {
        if (app == null || app.a == null) {
            return null;
        }
        if (kind == 0 && app.m != null && !app.m.isRecycled()) {
            return app.m;
        }
        String key = o.a.h(app.a, n[kind]);
        synchronized (this.a) {
            Bitmap cached = (Bitmap) this.a.get(key);
            if (cached != null) {
                return cached;
            }
            if (this.a.containsKey(key) || !this.b.add(key)) {
                return null;
            }
        }
        this.c.execute(new k(this, key, kind, app, onLoaded));
        return null;
    }

    // Art folder files/art_v4. When it is new, icons (*.ico.png) move over from banners_v2 and the rest
    // of banners_v2 is deleted. Suggested name: artDir.
    public final File d() {
        File dir = new File(this.f.getFilesDir(), "art_v4");
        if (!dir.isDirectory() && dir.mkdirs()) {
            File oldDir = new File(this.f.getFilesDir(), "banners_v2");
            File[] files = oldDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getName().endsWith(".ico.png")) {
                        file.renameTo(new File(dir, file.getName()));
                    } else {
                        file.delete();
                    }
                }
            }
            oldDir.delete();
        }
        return dir;
    }

    // Starts art downloads for every non-system app without a .jpg, unless a .none file is younger than
    // 48 hours. One round at a time. Suggested name: fetchMissingArt.
    public final void h(List apps) {
        if (this.e) {
            return;
        }
        ArrayList missing = new ArrayList();
        File artDir = this.d();
        for (Object item : apps) {
            s app = (s) item;
            if (app.g) {
                continue;
            }
            if (new File(artDir, o.a.h(app.a, ".jpg")).isFile()) {
                continue;
            }
            File none = new File(artDir, o.a.h(app.a, ".none"));
            if (none.isFile() && System.currentTimeMillis() - none.lastModified() < 172800000L) {
                continue;
            }
            missing.add(app);
        }
        if (missing.isEmpty()) {
            return;
        }
        this.e = true;
        AtomicInteger remaining = new AtomicInteger(missing.size());
        AtomicInteger counter = new AtomicInteger();
        int count = missing.size();
        for (int index = 0; index < count; index++) {
            this.c.execute(new o(this, (s) missing.get(index), artDir, counter, remaining, 0));
        }
    }

    // True when the package is installed. Suggested name: isInstalled.
    public final boolean l(String packageName) {
        try {
            this.f.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        }
    }

    // Starts an app. clearTask uses FLAG_ACTIVITY_CLEAR_TASK (0x8000), otherwise
    // FLAG_ACTIVITY_RESET_TASK_IF_NEEDED (0x200000). Suggested name: launch.
    public final boolean m(s app, boolean clearTask) {
        if (app == null || app.h) {
            return false;
        }
        if (app.d != null && f1.j(this.f, app)) {
            new Thread(new p(this, app, clearTask, 0), "metulas-inside").start();
            return true;
        }
        if (app.d != null) {
            Intent intent = new Intent("android.intent.action.MAIN").setComponent(app.d);
            intent.addCategory(app.e ? "com.oculus.intent.category.VR" : "android.intent.category.LAUNCHER");
            intent.addFlags(clearTask ? 0x8000 : 0x200000);
            this.i.put(app.a, new Intent(intent));
            if (this.t(intent)) {
                return true;
            }
            intent = new Intent("android.intent.action.MAIN").setComponent(app.d);
            intent.addFlags(clearTask ? 0x8000 : 0x200000);
            this.i.put(app.a, new Intent(intent));
            if (this.t(intent)) {
                return true;
            }
        }
        return this.n(app.a);
    }

    // Starts a package by name. Tries VR, OpenXR, LAUNCHER and INFO, then the launch intent, then every
    // exported MAIN activity, then every exported activity. Suggested name: launchPackage.
    public final boolean n(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return false;
        }
        PackageManager pm = this.f.getPackageManager();
        String[] categories = {
            "com.oculus.intent.category.VR", "org.khronos.openxr.intent.category.IMMERSIVE_HMD",
            "android.intent.category.LAUNCHER", "android.intent.category.INFO"
        };
        for (int index = 0; index < 4; index++) {
            String category = categories[index];
            try {
                List found = pm.queryIntentActivities(
                        new Intent("android.intent.action.MAIN").addCategory(category).setPackage(packageName), 0);
                if (found != null && !found.isEmpty()) {
                    ResolveInfo info = (ResolveInfo) found.get(0);
                    Intent intent = new Intent("android.intent.action.MAIN").addCategory(category)
                            .setComponent(new ComponentName(packageName, info.activityInfo.name))
                            .addFlags(0x10200000);
                    this.i.put(packageName, new Intent(intent));
                    if (this.t(intent)) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Intent intent = pm.getLaunchIntentForPackage(packageName);
            if (intent != null) {
                intent.addFlags(0x10200000);
                this.i.put(packageName, new Intent(intent));
                if (this.t(intent)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            List found = pm.queryIntentActivities(
                    new Intent("android.intent.action.MAIN").setPackage(packageName), 0);
            if (found != null) {
                for (Object item : found) {
                    ResolveInfo info = (ResolveInfo) item;
                    if (info.activityInfo == null || !info.activityInfo.exported) {
                        continue;
                    }
                    Intent intent = new Intent("android.intent.action.MAIN")
                            .setComponent(new ComponentName(packageName, info.activityInfo.name))
                            .addFlags(0x10200000);
                    this.i.put(packageName, new Intent(intent));
                    if (this.t(intent)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            PackageInfo packageInfo = pm.getPackageInfo(packageName, 1);
            if (packageInfo != null && packageInfo.activities != null) {
                for (ActivityInfo activity : packageInfo.activities) {
                    if (!activity.exported || !activity.enabled) {
                        continue;
                    }
                    Intent intent = new Intent("android.intent.action.MAIN")
                            .setComponent(new ComponentName(packageName, activity.name))
                            .addFlags(0x10200000);
                    if (this.t(intent)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // Scans all installed apps, adds the 7 system entries, merges "known_apps_v1" (also apps that are gone),
    // sorts, publishes the list in l and starts missing art. Suggested name: scan.
    public final void o() {
        PackageManager pm = this.f.getPackageManager();
        HashMap apps = new HashMap();
        HashSet vrPackages = new HashSet();
        try {
            // INFO apps are marked as VR too, exactly as in the original.
            String[] vrCategories = {
                "com.oculus.intent.category.VR", "org.khronos.openxr.intent.category.IMMERSIVE_HMD",
                "android.intent.category.INFO"
            };
            for (String category : vrCategories) {
                Intent query = new Intent("android.intent.action.MAIN").addCategory(category);
                for (Object item : pm.queryIntentActivities(query, 0)) {
                    ResolveInfo info = (ResolveInfo) item;
                    vrPackages.add(info.activityInfo.packageName);
                    this.a(pm, apps, info, true);
                }
            }
            Intent query = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
            for (Object item : pm.queryIntentActivities(query, 0)) {
                ResolveInfo info = (ResolveInfo) item;
                this.a(pm, apps, info, vrPackages.contains(info.activityInfo.packageName));
            }
        } catch (Exception ignored) {
        }

        String[][] systemApps = {
            {"com.oculus.browser", "Browser"},
            {"com.oculus.files", "Files"},
            {"com.oculus.camera", "Camera"},
            {"com.oculus.explore", "Explore"},
            {"com.oculus.store", "Store"},
            {"com.oculus.socialplatform", "People"},
            {"com.oculus.settings", "Settings"}
        };
        for (int index = 0; index < 7; index++) {
            String[] entry = systemApps[index];
            boolean present = apps.containsKey(entry[0]);
            if (!present) {
                for (Object item : apps.values()) {
                    s app = (s) item;
                    if (app.g && app.b != null && app.b.equalsIgnoreCase(entry[1])) {
                        present = true;
                        break;
                    }
                }
            }
            if (!present) {
                s app = new s();
                app.a = entry[0];
                app.b = entry[1];
                app.e = true;
                app.g = true;
                app.f = false;
                apps.put(entry[0], app);
            }
        }

        File artDir = this.d();
        try {
            JSONObject known = new JSONObject(this.g.getString("known_apps_v1", "{}"));
            boolean changed = false;
            for (Object item : apps.values()) {
                s app = (s) item;
                if (app.g) {
                    continue;
                }
                JSONObject json = known.optJSONObject(app.a);
                if (json == null) {
                    json = new JSONObject();
                    changed = true;
                }
                if (!app.b.equals(json.optString("label"))) {
                    json.put("label", app.b);
                    changed = true;
                }
                if (!app.f && json.optBoolean("unk", false)) {
                    json.put("unk", false);
                    changed = true;
                } else if (json.has("sid") && !json.optString("sid", "").isEmpty()) {
                    app.f = false;
                }
                json.put("vr", app.e);
                json.put("unk", app.f);
                if (app.c != null && !app.c.isEmpty()) {
                    json.put("sid", app.c);
                } else {
                    app.c = json.optString("sid", "");
                }
                known.put(app.a, json);
                File icon = new File(artDir, app.a + ".ico.png");
                if (app.k != null && !icon.isFile()) {
                    try (FileOutputStream out = new FileOutputStream(icon)) {
                        app.k.compress(Bitmap.CompressFormat.PNG, 90, out);
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (changed) {
                this.g.edit().putString("known_apps_v1", known.toString()).apply();
            }
            // Known apps that are not installed any more stay in the list with h = true.
            Iterator keys = known.keys();
            while (keys.hasNext()) {
                String packageName = (String) keys.next();
                if (apps.containsKey(packageName) || packageName.equals(this.f.getPackageName())
                        || this.l(packageName)) {
                    continue;
                }
                JSONObject json = known.optJSONObject(packageName);
                if (json == null) {
                    continue;
                }
                s app = new s();
                app.a = packageName;
                app.b = json.optString("label", packageName);
                app.e = json.optBoolean("vr", true);
                app.f = json.optBoolean("unk", false);
                app.c = json.optString("sid", "");
                app.h = true;
                File art = new File(artDir, packageName + ".jpg");
                if (art.isFile()) {
                    app.m = e(art, 0);
                }
                File icon = new File(artDir, packageName + ".ico.png");
                if (icon.isFile()) {
                    app.k = BitmapFactory.decodeFile(icon.getPath());
                    if (app.k != null) {
                        app.n = v(app.k);
                        app.l = Bitmap.createScaledBitmap(
                                Bitmap.createScaledBitmap(app.k, 6, 4, true), 48, 27, true);
                    }
                }
                apps.put(packageName, app);
            }
        } catch (Throwable ignored) {
        }

        ArrayList sorted = new ArrayList(apps.values());
        Collections.sort(sorted, new n(0));
        this.l = sorted;
        this.m = false;
        this.h.run();
        this.h(sorted);
    }

    // Starts a scan on thread "v44-apps" unless one is running. Suggested name: refresh.
    public final void p() {
        if (!this.j.compareAndSet(false, true)) {
            return;
        }
        this.m = this.l.isEmpty();
        new Thread(new m(this, 0), "v44-apps").start();
    }

    // Scans when the list is empty or older than maxAge ms. Suggested name: refreshIfOlderThan.
    public final void q(long maxAge) {
        if (this.l.isEmpty() || System.currentTimeMillis() - this.k >= maxAge) {
            this.p();
        }
    }

    // Stores an app in "known_apps_v1" (label, vr, unknown source, store id). Suggested name: rememberApp.
    public final void r(String packageName, String label, boolean isVr, boolean unknownSource, String storeId) {
        if (packageName == null || packageName.isEmpty()) {
            return;
        }
        try {
            JSONObject known = new JSONObject(this.g.getString("known_apps_v1", "{}"));
            JSONObject json = known.optJSONObject(packageName);
            if (json == null) {
                json = new JSONObject();
            }
            if (label == null || label.isEmpty()) {
                label = json.optString("label", packageName);
            }
            json.put("label", label);
            json.put("vr", isVr);
            json.put("unk", unknownSource);
            if (storeId != null && !storeId.isEmpty()) {
                json.put("sid", storeId);
            }
            known.put(packageName, json);
            this.g.edit().putString("known_apps_v1", known.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // Starts an intent with NEW_TASK. In phone VR mode without the overlay permission it is sent to the
    // phone as message 22. Off the main thread it waits at most 450 ms. Suggested name: startIntent.
    public final boolean t(Intent intent) {
        intent.addFlags(0x10000000);
        if (this.f.getPackageManager().resolveActivity(intent, 0) == null) {
            return false;
        }
        if (intent.getComponent() != null && PhoneVr.b(this.f) && d2.c && !Settings.canDrawOverlays(this.f)) {
            d2.r(22, intent.toUri(1).getBytes(StandardCharsets.UTF_8));
            return true;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try {
                this.f.startActivity(intent);
                this.f.overridePendingTransition(0, 0);
                return true;
            } catch (Throwable error) {
                Log.w("Metulas", "startActivity failed for ".concat(String.valueOf(intent)), error);
                return false;
            }
        }
        boolean[] started = {false};
        CountDownLatch done = new CountDownLatch(1);
        this.f.runOnUiThread(new q(this, intent, started, done, 0));
        try {
            done.await(450L, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
        }
        return started[0];
    }
}
