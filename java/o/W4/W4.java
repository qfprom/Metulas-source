package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** Finds games in the Steam shop by name and loads their pictures. Suggested name: SteamArt. */
public abstract class W4 {
    public static final String[] a = {"header.jpg", "library_600x900.jpg", "library_hero.jpg"}; // kinds of picture
    public static final int[] b = {460, 400, 1000};                       // wanted width of each kind
    public static final ExecutorService c = Executors.newFixedThreadPool(3);
    public static final HashMap d = new HashMap();                        // clean name to app number
    public static final Set e = Collections.synchronizedSet(new HashSet()); // being loaded
    public static final Set f = Collections.synchronizedSet(new HashSet()); // not available
    public static final r g = new r(48, 0.75f, true, 1);                  // pictures in memory
    public static File h;                                                 // folder "steam_art"

    static {
        // The result is not used in the original either.
        Pattern.compile("\\{STEAM_CLAN_IMAGE\\}(/[^\\s\\[\\]\"'<>]+\\.(?:png|jpg|jpeg))", 2);
    }

    // Reads a stream; null above 6000000 bytes. Suggested name: readAll.
    public static byte[] a(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] block = new byte[16384];
        int count;
        while ((count = in.read(block)) > 0) {
            out.write(block, 0, count);
            if (out.size() > 6000000) {
                return null;
            }
        }
        return out.toByteArray();
    }

    // Decodes a picture, halved while it stays at least the given width. Suggested name: decode.
    public static Bitmap b(int width, byte[] data) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, options);
        if (options.outWidth <= 0) {
            return null;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (options.outWidth / (options.inSampleSize * 2) >= width) {
            options.inSampleSize = options.inSampleSize * 2;
        }
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeByteArray(data, 0, data.length, options);
    }

    // App number for a clean name from the file cache or the shop search; 0 = not found (kept for 7 days),
    // null = no answer. Suggested name: findAppId.
    public static Integer c(String name) {
        File file = new File(h, Integer.toHexString(name.hashCode()) + "_" + name.length() + ".id");
        byte[] saved = h(file);
        if (saved != null) {
            try {
                int id = Integer.parseInt(new String(saved, "UTF-8").trim());
                if (id > 0 || System.currentTimeMillis() - file.lastModified() < 604800000L) {
                    return Integer.valueOf(id);
                }
            } catch (Exception e) {
                // ask again
            }
        }
        try {
            byte[] answer = e("https://store.steampowered.com/api/storesearch/?l=english&cc=US&term="
                + URLEncoder.encode(name, "UTF-8"));
            if (answer == null) {
                return null;
            }
            JSONArray items = new JSONObject(new String(answer, "UTF-8")).optJSONArray("items");
            int id = 0;
            for (int n = 0; items != null && n < items.length() && id == 0; n++) {
                String found = g(items.getJSONObject(n).optString("name", ""));
                if (found.equals(name) || found.equals(name + " vr") || (found + " vr").equals(name)) {
                    id = items.getJSONObject(n).optInt("id", 0);
                }
            }
            i(file, String.valueOf(id).getBytes("UTF-8"));
            return Integer.valueOf(id);
        } catch (Exception e) {
            return null;
        }
    }

    // Picture of a game (kind = index in a), or null while it loads or when there is none; done runs after
    // loading. Suggested name: get.
    public static Bitmap d(String title, int kind, Runnable done) {
        String name = g(title);
        int id;
        if (name.length() < 2 || h == null) {
            id = 0;
        } else {
            Integer known;
            synchronized (d) {
                known = (Integer) d.get(name);
            }
            if (known != null) {
                id = known.intValue();
            } else {
                if (e.add("id:".concat(name))) {
                    c.execute(new W3(title, name, done));
                }
                id = -1;
            }
        }
        if (id <= 0) {
            return null;
        }
        String key = id + "_" + a[kind];
        String address = "https://cdn.cloudflare.steamstatic.com/steam/apps/" + id + "/" + a[kind];
        int width = b[kind];
        synchronized (g) {
            Bitmap picture = (Bitmap) g.get(key);
            if (picture != null) {
                return picture;
            }
        }
        if (h == null || f.contains(key) || !e.add(key)) {
            return null;
        }
        c.execute(new g0(key, address, width, done, 3));
        return null;
    }

    // Downloads an address; null on any error. Suggested name: download.
    public static byte[] e(String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            if (connection.getResponseCode() != 200) {
                return null;
            }
            try (InputStream in = connection.getInputStream()) {
                return a(in);
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Sets and creates the folder, once. Suggested name: init.
    public static synchronized void f(File parent) {
        if (h != null) {
            return;
        }
        h = new File(parent, "steam_art");
        h.mkdirs();
    }

    // Name in small letters without trade marks, brackets and signs. Suggested name: cleanName.
    public static String g(String title) {
        if (title == null) {
            return "";
        }
        return title.toLowerCase(Locale.ROOT).replaceAll("[\u2122\u00ae\u00a9]", "")
            .replaceAll("\\s*\\([^)]*\\)", "").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    // Reads a file; null if missing, empty or broken. Suggested name: readFile.
    public static byte[] h(File file) {
        if (!file.isFile() || file.length() == 0L) {
            return null;
        }
        try (FileInputStream in = new FileInputStream(file)) {
            return a(in);
        } catch (Exception e) {
            return null;
        }
    }

    // Writes a file through a temporary one. Suggested name: writeFile.
    public static void i(File file, byte[] data) {
        File temporary = new File(file.getPath() + "." + Thread.currentThread().getId() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temporary)) {
                out.write(data);
            }
            if (!temporary.renameTo(file)) {
                temporary.delete();
            }
        } catch (Exception e) {
            temporary.delete();
        }
    }
}
