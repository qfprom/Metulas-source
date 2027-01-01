package o;

import java.io.ByteArrayOutputStream;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

// Decompiled from o/b5.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Steam pages: news, players, reviews, workshop. Suggested name: SteamInfo.
public abstract class b5 {
    public static final ExecutorService a; // 3 threads
    public static final HashMap b; // name -> X4
    public static final Set c; // UNSURE: not used in this class
    public static final Pattern d; // workshop entries in the page

    // Threads, cache and the pattern for workshop entries.
    static {
        a = Executors.newFixedThreadPool(3);
        b = new HashMap();
        c = Collections.synchronizedSet(new HashSet());
        d = Pattern.compile("publishedfileid\\\\?\"\\s*:\\s*\\\\?\"(\\d+)\\\\?\".{0,900}?preview_url\\\\?\"\\s*:\\s*\\\\?\"([^\"\\\\]+?)\\\\?\".{0,260}?title\\\\?\"\\s*:\\s*\\\\?\"((?:[^\"\\\\]|\\\\.)*?)\\\\?\"(?:.{0,120}?short_description\\\\?\"\\s*:\\s*\\\\?\"((?:[^\"\\\\]|\\\\.)*?)\\\\?\")?", 32);
    }

    // Loads the picture of a workshop entry.
    public static void a(a5 a5Obj, Runnable runnable) {
        if (a5Obj != null && a5Obj.f == null && !a5Obj.g) {
            String text = a5Obj.d;
            if (text != null && !text.isEmpty()) {
                a5Obj.g = true;
                b5.a.execute(new W3(a5Obj, runnable, 11));
            }
        }
    }

    // Loads up to 8 news entries.
    public static void b(X4 page) {
        try {
            String answer = b5.h(8000, "https://api.steampowered.com/ISteamNews/GetNewsForApp/v2/?appid=" + page.c + "&count=8&maxlength=240");
            if (answer == null) {
                return;
            }
            JSONObject news = new JSONObject(answer).optJSONObject("appnews");
            if (news == null) {
                return;
            }
            JSONArray items = news.optJSONArray("newsitems");
            if (items == null) {
                return;
            }
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                Y4 entry = new Y4();
                entry.a = b5.j(item.optString("title", "Announcement"));
                String author = item.optString("author", "Steam");
                entry.b = author;
                if (author.isEmpty()) {
                    entry.b = item.optString("feedlabel", "Steam News");
                }
                entry.c = b5.j(item.optString("contents", ""));
                entry.d = item.optString("url", "https://steamcommunity.com/app/" + page.c);
                entry.e = item.optLong("date", 0L);
                page.h.add(entry);
            }
        } catch (Throwable ignored) {
        }
    }

    // Loads the number of players.
    public static void c(X4 page) {
        try {
            String answer = b5.h(6000, "https://api.steampowered.com/ISteamUserStats/GetNumberOfCurrentPlayers/v1/?appid=" + page.c);
            if (answer == null) {
                return;
            }
            JSONObject response = new JSONObject(answer).optJSONObject("response");
            if (response != null && response.optInt("result", 0) == 1) {
                page.e = response.optInt("player_count", -1);
            }
        } catch (Throwable ignored) {
        }
    }

    // Loads the review summary and 8 reviews.
    public static void d(X4 page) {
        try {
            String answer = b5.h(8000, "https://store.steampowered.com/appreviews/" + page.c + "?json=1&filter=all&language=english&num_per_page=8");
            if (answer == null) {
                return;
            }
            JSONObject root = new JSONObject(answer);
            JSONObject summary = root.optJSONObject("query_summary");
            if (summary != null) {
                page.f = summary.optString("review_score_desc", "");
                page.g = summary.optInt("total_reviews", 0);
            }
            JSONArray reviews = root.optJSONArray("reviews");
            if (reviews == null) {
                return;
            }
            for (int i = 0; i < reviews.length(); i++) {
                JSONObject review = reviews.getJSONObject(i);
                Z4 entry = new Z4();
                entry.c = review.optBoolean("voted_up", true);
                entry.d = review.optInt("votes_up", 0);
                String text = b5.j(review.optString("review", "")).trim();
                if (text.length() > 220) {
                    text = text.substring(0, 217) + "\u2026";
                }
                entry.a = text;
                JSONObject author = review.optJSONObject("author");
                int minutes = author != null ? author.optInt("playtime_forever", 0) : 0;
                entry.b = String.format(Locale.US, "%.1f hrs on record", new Object[]{Double.valueOf((double) minutes / 60.0)});
                if (!entry.a.isEmpty()) {
                    page.i.add(entry);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Reads up to 12 workshop entries from the HTML page.
    public static void e(X4 page, C3 onImage) {
        try {
            String html = b5.h(10000, "https://steamcommunity.com/workshop/browse/?appid=" + page.c + "&browsesort=trend&section=readytouseitems&p=1");
            if (html == null || html.isEmpty()) {
                return;
            }
            Matcher matcher = b5.d.matcher(html);
            HashSet seen = new HashSet();
            while (matcher.find() && page.j.size() < 12) {
                String id = matcher.group(1);
                if (id == null || !seen.add(id)) {
                    continue;
                }
                a5 item = new a5();
                item.a = id;
                item.d = b5.k(matcher.group(2));
                item.b = b5.k(matcher.group(3));
                String description = matcher.group(4) != null ? b5.j(b5.k(matcher.group(4))) : "";
                item.c = description;
                if (description.length() > 110) {
                    item.c = item.c.substring(0, 107) + "\u2026";
                }
                item.e = "https://steamcommunity.com/sharedfiles/filedetails/?id=" + id;
                if (item.b == null || item.b.isEmpty()) {
                    continue;
                }
                page.j.add(item);
                if (page.j.size() <= 6) {
                    b5.a(item, onImage);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Page of a game from the cache, or starts loading it.
    public static X4 f(String name, C3 onImage) {
        if (name == null) {
            return null;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) {
            return null;
        }
        synchronized (b5.b) {
            X4 page = (X4) b5.b.get(key);
            if (page == null) {
                page = new X4(name.trim());
                b5.b.put(key, page);
                b5.a.execute(new W3(page, onImage, 10));
            }
            return page;
        }
    }

    // HTTP GET, stops after 650000 bytes; null on error.
    public static byte[] g(int timeout, String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36");
            connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
            if (connection.getResponseCode() == 200) {
                InputStream in = connection.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) > 0) {
                    out.write(buffer, 0, count);
                    if (out.size() > 650000) {
                        break;
                    }
                }
                in.close();
                byte[] result = out.toByteArray();
                try {
                    connection.disconnect();
                } catch (Throwable ignored) {
                }
                return result;
            }
        } catch (Throwable ignored) {
        }
        if (connection != null) {
            try {
                connection.disconnect();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    // HTTP GET as text.
    public static String h(int timeout, String address) {
        byte[] data = b5.g(timeout, address);
        if (data == null) {
            return null;
        }
        try {
            return new String(data, "UTF-8");
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Searches the Steam app id of a game; 0 if not found.
    public static int i(String name, X4 page) {
        try {
            String answer = b5.h(8000, "https://store.steampowered.com/api/storesearch/?term=" + URLEncoder.encode(name, "UTF-8") + "&l=english&cc=US");
            if (answer == null || answer.isEmpty()) {
                return 0;
            }
            JSONArray items = new JSONObject(answer).optJSONArray("items");
            if (items == null || items.length() == 0) {
                return 0;
            }
            String wanted = name.toLowerCase(Locale.ROOT);
            JSONObject best = items.getJSONObject(0);
            for (int i = 0; i < Math.min(6, items.length()); i++) {
                JSONObject item = items.getJSONObject(i);
                String title = item.optString("name", "").toLowerCase(Locale.ROOT);
                if (title.equals(wanted) || title.equals(wanted + " vr")) {
                    best = item;
                    break;
                }
            }
            page.d = best.optString("name", name);
            return best.optInt("id", 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // Removes HTML and BBCode.
    public static String j(String text) {
        if (text != null) {
            return text.replaceAll("<[^>]+>", " ").replaceAll("\\[/?[a-zA-Z0-9=*#_/\\-]+\\]", "").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "\'").replace("&lt;", "<").replace("&gt;", ">").replaceAll("\\s+", " ").trim();
        }
        return "";
    }

    // Removes JSON escapes.
    public static String k(String text) {
        if (text != null) {
            return text.replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", " ").replace("\\r", " ").replace("\\t", " ").trim();
        }
        return "";
    }
}
