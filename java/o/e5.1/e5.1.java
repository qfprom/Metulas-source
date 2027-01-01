package o;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.media.ThumbnailUtils;
import android.util.Size;
import android.webkit.WebResourceResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Screenshots and videos for the SteamVR media page. Suggested name: MediaLibrary. r=file name pattern, s=lock, a=activity, b=menu, c=Steam settings,
 * d=two worker threads, e=size cache, f=media list, g/h=busy and ready, i=last folder state, j/k/l/m/n/o/p/q=state used by other classes.
 * Same name for a field and a method: a, b, c, d, e, f.
 */
public final class e5 {
    public static final Pattern r;
    public static final Object s;
    public final Activity a;
    public final J4 b;
    public final l5 c;
    public final ExecutorService d;
    public final HashMap e;
    public volatile List f;
    public volatile boolean g;
    public volatile boolean h;
    public volatile String i;
    public long j;
    public long k;
    public final HashMap l;
    public final HashMap m;
    public final HashSet n;
    public String o;
    public boolean p;
    public int q;

    // Creates the file name pattern (package, date, time) and the lock.
    static {
        e5.r = Pattern.compile("^((?:[A-Za-z][\\w]*\\.)+[\\w]+)-(\\d{8})-(\\d{6}).*");
        e5.s = new Object();
    }

    // Creates the maps and sets the change listener.
    public e5(Activity activity, J4 menu, l5 steam) {
        this.d = Executors.newFixedThreadPool(2);
        this.e = new HashMap();
        this.f = Collections.EMPTY_LIST;
        this.h = true;
        this.i = "";
        this.l = new HashMap();
        this.m = new HashMap();
        this.n = new HashSet();
        this.o = "{}";
        this.a = activity;
        this.b = menu;
        this.c = steam;
        Objects.requireNonNull(steam);
        Y0.d = new D(steam, 14);
    }

    // Reads one number of a video file, or 0. Suggested name: metaLong.
    public static long b(MediaMetadataRetriever retriever, int key) {
        try {
            return Long.parseLong(retriever.extractMetadata(key));
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    // Readable app name for a package name. Suggested name: appLabel.
    public final String a(String packageName) {
        Activity activity = this.a;
        if (packageName.equals(activity.getPackageName())) {
            return "Metulas";
        }
        if (packageName.isEmpty()) {
            return "Other";
        }
        if (packageName.startsWith("com.oculus.vrshell")) {
            return "Quest Home";
        }
        if (packageName.startsWith("com.oculus.shell")) {
            return "Quest Home";
        }
        if (packageName.startsWith("com.oculus.systemux")) {
            return "Quest Home";
        }
        try {
            return String.valueOf(activity.getPackageManager().getApplicationLabel(activity.getPackageManager().getApplicationInfo(packageName, 0)));
        } catch (Throwable ignored) {
            return packageName.substring(packageName.lastIndexOf(46) + 1);
        }
    }

    // Runs the action of notification p1 on the main thread. Suggested name: openNotification.
    public final boolean c(int id) {
        V0 notification = Y0.e(id);
        if (notification == null) {
            return false;
        }
        if (notification.o && notification.g != null) {
            this.b.P5(new W3(this, notification, 14));
            return true;
        }
        this.b.P5(new D(notification, 15));
        return true;
    }

    // Reads the four media folders again when something changed; finds sizes, time and app, gives each file an id and sorts the list. Suggested name: scan.
    public final void d() {
        ArrayList found = new ArrayList();
        File[] dirs = N1.a();
        StringBuilder state = new StringBuilder();
        for (int d2 = 0; d2 < 4; d2++) {
            File[] files = dirs[d2].listFiles();
            if (files != null) {
                int n2 = files.length;
                for (int k = 0; k < n2; k++) {
                    File file = files[k];
                    String lowerName = file.getName().toLowerCase(Locale.ROOT);
                    if ((lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".mp4")) && !lowerName.startsWith(".") && file.length() != 0L) {
                        found.add(file);
                        state.append(file.getName());
                        state.append(file.lastModified());
                        state.append(file.length());
                    }
                }
            }
        }
        if (state.toString().equals(this.i)) {
            return;
        }
        ArrayList items = new ArrayList();
        HashSet ids = new HashSet();
        int count = found.size();
        int retry = 0;
        int pos = 0;
        while (pos < count) {
            int next = pos + 1;
            File mediaFile = (File) found.get(pos);
            d5 item = new d5();
            item.d = mediaFile;
            item.g = mediaFile.lastModified();
            item.h = mediaFile.length();
            item.f = mediaFile.getName().toLowerCase(Locale.ROOT).endsWith(".mp4");
            Matcher matcher = e5.r.matcher(mediaFile.getName());
            item.e = matcher.matches() ? matcher.group(1) : "";
            String path = mediaFile.getPath();
            String cacheKey = path + item.g + "/" + item.h;
            long[] meta = (long[]) this.e.get(cacheKey);
            if (meta == null) {
                if (item.f) {
                    MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                    long[] videoMeta;
                    try {
                        retriever.setDataSource(mediaFile.getPath());
                        long w = e5.b(retriever, 18);
                        long h = e5.b(retriever, 19);
                        boolean rotated = e5.b(retriever, 24) % 180L != 0L;
                        long shownW = rotated ? h : w;
                        if (!rotated) {
                            w = h;
                        }
                        videoMeta = new long[3];
                        long duration = e5.b(retriever, 9);
                        videoMeta[0] = shownW;
                        videoMeta[1] = w;
                        videoMeta[2] = duration;
                    } catch (Throwable ignored) {
                        try {
                            videoMeta = new long[]{0L, 0L, 0L};
                        } catch (Throwable th) {
                            try {
                                retriever.release();
                            } catch (Throwable ignored2) {
                            }
                            throw th;
                        }
                    }
                    try {
                        retriever.release();
                    } catch (Throwable ignored) {
                    }
                    meta = videoMeta;
                } else {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(mediaFile.getPath(), options);
                    meta = new long[3];
                    long imageH = (long) options.outHeight;
                    meta[0] = (long) options.outWidth;
                    meta[1] = imageH;
                    meta[2] = 0L;
                }
                if (meta[0] > 0L) {
                    this.e.put(cacheKey, meta);
                }
            }
            long width = meta[0];
            if (width <= 0L) {
                int isNew = System.currentTimeMillis() - item.g < 60000L ? 1 : 0;
                retry |= isNew;
            } else {
                item.b = (int) width;
                item.c = (int) meta[1];
                item.i = meta[2];
                int id = mediaFile.getName().hashCode() & 1073741823 | 1;
                while (true) {
                    item.a = id;
                    if (ids.add(Integer.valueOf(item.a))) {
                        break;
                    }
                    id = item.a + 2;
                }
                items.add(item);
            }
            pos = next;
        }
        Collections.sort(items, new n(18));
        this.f = items;
        this.h = true;
        if (retry == 0) {
            this.i = state.toString();
        }
        this.c.i = 0.0;
    }

    // Answers a web request: /t/ thumbnail, /p/ picture, other video with Range support. Suggested name: serve.
    public final WebResourceResponse e(Map requestHeaders, Map baseHeaders, String path) throws java.io.IOException {
        String[] parts = path.split("/");
        Matcher matcher = null;
        if (parts.length < 4) {
            return null;
        }
        String idText = parts[3];
        int index = idText.indexOf(46);
        if (index >= 0) {
            idText = idText.substring(0, index);
        }
        d5 item = this.f(Integer.parseInt(idText));
        if (item == null) {
            return null;
        }
        if (!item.d.exists()) {
            return null;
        }
        HashMap headers = new HashMap(baseHeaders);
        if ("t".equals(parts[2])) {
            File thumb = new File(this.a.getCacheDir(), "mt_" + item.a + "_" + item.g + ".jpg");
            if (!thumb.exists()) {
                Bitmap frame = ThumbnailUtils.createVideoThumbnail(item.d, new Size(854, 480), null);
                FileOutputStream out = new FileOutputStream(thumb);
                try {
                    frame.compress(Bitmap.CompressFormat.JPEG, 88, out);
                } catch (Throwable th) {
                    try {
                        out.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
                out.close();
            }
            return new WebResourceResponse("image/jpeg", null, 200, "OK", headers, new FileInputStream(thumb));
        }
        if ("p".equals(parts[2])) {
            String mime = item.d.getName().toLowerCase(Locale.ROOT).endsWith(".png") ? "image/png" : "image/jpeg";
            return new WebResourceResponse(mime, null, 200, "OK", headers, new FileInputStream(item.d));
        }
        Iterator it = requestHeaders.entrySet().iterator();
        String range = null;
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            if ("range".equalsIgnoreCase((String) entry.getKey())) {
                range = (String) entry.getValue();
            }
        }
        headers.put("Accept-Ranges", "bytes");
        if (range != null) {
            matcher = Pattern.compile("bytes=(\\d+)-(\\d*)").matcher(range);
        }
        FileInputStream in = new FileInputStream(item.d);
        if (matcher == null || !matcher.find()) {
            return new WebResourceResponse("video/mp4", null, 200, "OK", headers, in);
        }
        long from = Long.parseLong(matcher.group(1));
        long to = matcher.group(2).isEmpty() ? item.h - 1L : Math.min(item.h - 1L, Long.parseLong(matcher.group(2)));
        headers.put("Content-Range", "bytes " + from + "-" + to + "/" + item.h);
        return new WebResourceResponse("video/mp4", null, 206, "Partial Content", headers, in);
    }

    // Finds a media item by its id, or null. Suggested name: byId.
    public final d5 f(int id) {
        Iterator it = this.f.iterator();
        while (it.hasNext()) {
            d5 item = (d5) it.next();
            if (item.a == id) {
                return item;
            }
        }
        return null;
    }
}
