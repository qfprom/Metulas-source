package o;

import android.content.Context;
import android.content.pm.PackageInfo;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipFile;
import org.json.JSONArray;
import org.json.JSONObject;

/** List of patched apps in files/plugins/plugins.json. Suggested name: PluginList. */
public abstract class V1 {
    /** Package name to {update time, 1 if patched}. */
    public static final ConcurrentHashMap a = new ConcurrentHashMap();

    // True if an APK of the installed app holds assets/metulas_xr_patched.txt; the answer is kept until the
    // app is updated. Suggested name: isPatched.
    public static boolean a(Context context, String pkg) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(pkg, 0);
            long[] known = (long[]) a.get(pkg);
            if (known != null && known[0] == info.lastUpdateTime) {
                return known[1] != 0L;
            }
            ArrayList apks = new ArrayList();
            apks.add(info.applicationInfo.sourceDir);
            String[] splits = info.applicationInfo.splitSourceDirs;
            if (splits != null) {
                apks.addAll(Arrays.asList(splits));
            }
            boolean patched = false;
            int count = apks.size();
            for (int n = 0; n < count; n++) {
                try (ZipFile zip = new ZipFile((String) apks.get(n))) {
                    patched |= zip.getEntry("assets/metulas_xr_patched.txt") != null;
                }
            }
            a.put(pkg, new long[] {info.lastUpdateTime, patched ? 1L : 0L});
            return patched;
        } catch (Throwable t) {
            return false;
        }
    }

    // The saved original APKs of an app, or null if one is missing. Suggested name: originalApks.
    public static synchronized File[] b(Context context, String pkg) {
        JSONArray list = c(context);
        for (int n = 0; n < list.length(); n++) {
            JSONObject entry = list.optJSONObject(n);
            JSONArray paths = entry == null ? null : entry.optJSONArray("origApkPaths");
            if (paths == null || paths.length() == 0 || !pkg.equals(entry.optString("pkg"))) {
                continue;
            }
            int count = paths.length();
            File[] files = new File[count];
            boolean all = true;
            for (int k = 0; k < count; k++) {
                files[k] = new File(paths.optString(k));
                all &= files[k].isFile();
            }
            if (all) {
                return files;
            }
        }
        return null;
    }

    // Reads plugins.json; an empty list on any error. Suggested name: read.
    public static JSONArray c(Context context) {
        try {
            File file = new File(context.getFilesDir(), "plugins/plugins.json");
            return new JSONArray(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    // Removes entries whose app is installed unpatched, or is gone without saved originals, and deletes
    // their files. Suggested name: cleanUp.
    public static synchronized void d(Context context) {
        JSONArray list = c(context);
        JSONArray kept = new JSONArray();
        for (int n = 0; n < list.length(); n++) {
            JSONObject entry = list.optJSONObject(n);
            if (entry == null) {
                continue;
            }
            String pkg = entry.optString("pkg");
            boolean installed;
            try {
                context.getPackageManager().getPackageInfo(pkg, 0);
                installed = true;
            } catch (Throwable t) {
                installed = false;
            }
            if (installed ? a(context, pkg) : b(context, pkg) != null) {
                kept.put(entry);
                continue;
            }
            for (String key : new String[] {"apkPath", "iconPath"}) {
                if (!entry.optString(key).isEmpty()) {
                    new File(entry.optString(key)).delete();
                }
            }
            for (String key : new String[] {"patchedApkPaths", "origApkPaths"}) {
                JSONArray paths = entry.optJSONArray(key);
                for (int k = 0; paths != null && k < paths.length(); k++) {
                    new File(paths.optString(k)).delete();
                }
            }
        }
        if (kept.length() != list.length()) {
            try {
                Files.write(new File(context.getFilesDir(), "plugins/plugins.json").toPath(),
                    kept.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            } catch (Throwable t) {
                // The old list stays.
            }
        }
    }
}
