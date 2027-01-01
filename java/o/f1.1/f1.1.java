package o;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import com.stormwiwormpi.metulas.HostActivity;
import com.stormwiwormpi.metulas.PhoneVr;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Static helpers that start an installed game inside the app's own ":game" process, so that the
 * menu can be drawn over it. Suggested name: InsideGames.
 *
 * RULE FOR GAMES WITH INTEGRITY CHECKS OR ANTI-CHEAT: they are never run inside the app. They start
 * as normal, separate apps. Two tests lead to the stored or returned reason "checks":
 *  1. the package is in the fixed set b (see w), or
 *  2. one of the libraries in c is in the game's library folder or its APKs. That scan is in
 *     o/o3.1 run() (branch pswitch_e), which then calls l(context, package, "checks").
 *     It is skipped when the boolean setting "keep:" + package is true.
 * A reason from w() that is not null means: open normally.
 */
public abstract class f1 {
    /** Folder of the native libraries in an APK for this process. Suggested name: LIB_DIR. */
    public static final String a;
    /** Packages that always open as normal apps. Suggested name: ALWAYS_NORMAL. */
    public static final HashSet b;
    /** Integrity and anti-cheat libraries; a game with one opens as a normal app. Suggested name: CHECK_LIBS. */
    public static final String[] c;
    /** The game that runs in this process, or null. Suggested name: current. */
    public static d1 d;

    // Sets the library folder for 64 or 32 bit, and the two lists for games with checks.
    static {
        a = Process.is64Bit() ? "lib/arm64-v8a/" : "lib/armeabi-v7a/";
        b = new HashSet(Arrays.asList(new String[] {
            "com.AnotherAxiom.GorillaTag",
            "com.playgilla.gilla",
            "woosterGames.animalCompany",
            "com.vrchat.oculus.quest",
            "com.AgainstGravity.RecRoom"
        }));
        c = new String[] {
            "libgmw.so",
            "libeasyanticheat.so",
            "libEasyAntiCheat.so",
            "libpairipcore.so"
        };
    }

    // Reads a whole file stream into a byte array. Suggested name: readAll.
    public static byte[] a(FileInputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[0x10000];
        int count;
        while ((count = in.read(buffer)) > 0) {
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    // True when the marker file "lib/around" of the game is newer than the game's last update:
    // the game was seen to go around the menu. Suggested name: goesAround.
    public static boolean b(Context context, String pkg) {
        long marked;
        long updated;
        try {
            marked = new File(k(context, pkg), "lib/around").lastModified();
            updated = context.getPackageManager().getPackageInfo(pkg, 0).lastUpdateTime;
        } catch (Throwable t) {
            return false;
        }
        return marked > updated;
    }

    // True when the package is installed as a 32-bit app (library folder ends in "/arm").
    // Suggested name: is32Bit.
    public static boolean c(Context context, String pkg) {
        try {
            return context.getPackageManager().getApplicationInfo(pkg, 0).nativeLibraryDir.endsWith("/arm");
        } catch (Throwable t) {
            return false;
        }
    }

    // The settings file "inside", with the keys "usual:<package>" and "keep:<package>".
    // Suggested name: prefs.
    public static SharedPreferences d(Context context) {
        return context.getSharedPreferences("inside", 0);
    }

    // Deletes the files in a library folder, but keeps the marker "around". Suggested name: clearLibs.
    public static void e(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (!file.getName().equals("around")) {
                    file.delete();
                }
            }
        }
    }

    // Copies a stream to a file. Does not close the input. Suggested name: copyTo.
    public static void f(InputStream in, File target) throws IOException {
        byte[] buffer = new byte[0x40000];
        try (FileOutputStream out = new FileOutputStream(target)) {
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
        }
    }

    // All APK paths of an app: the base APK first, then the splits. Suggested name: apkPaths.
    public static ArrayList g(ApplicationInfo info) {
        ArrayList paths = new ArrayList();
        paths.add(info.sourceDir);
        String[] splits = info.splitSourceDirs;
        if (splits != null) {
            paths.addAll(Arrays.asList(splits));
        }
        return paths;
    }

    // Reads a declared field by reflection. Suggested name: getField.
    public static Object h(Class cls, Object target, String name) throws ReflectiveOperationException {
        Field field = cls.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    // True when the helper app for 32-bit games is installed with the same version code as this app.
    // Suggested name: helper32Ready.
    public static boolean i(Context context) {
        long helper;
        long own;
        try {
            helper = context.getPackageManager()
                .getPackageInfo("com.stormwiwormpi.metulas.games32", 0).getLongVersionCode();
            own = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), 0).getLongVersionCode();
        } catch (Throwable t) {
            return false;
        }
        return helper == own;
    }

    // Decides if an app opens inside. Needs s.e; then always in phone VR, otherwise only when s.g is
    // false and w() gives no reason to open normally. Suggested name: opensInside.
    // NOTE: in phone VR (PhoneVr.b) this returns true before w() is asked.
    public static boolean j(Context context, s app) {
        return app.e && (PhoneVr.b(context) || (!app.g && w(context, app.a) == null));
    }

    // Private data folder of a game run inside: files/games/<package>. Suggested name: gameDir.
    public static File k(Context context, String pkg) {
        return new File(context.getFilesDir(), o.a.m("games/", pkg));
    }

    // Stores why a game opens normally ("checks", "asks", "owner" and others) together with both
    // update times, removes "keep:", and starts the tidy thread. Suggested name: setUsual.
    public static void l(Context context, String pkg, String reason) {
        SharedPreferences.Editor editor = d(context).edit();
        String key = o.a.m("usual:", pkg);
        String stamp = x(context, pkg);
        editor.putString(key, reason + "|" + stamp).remove("keep:" + pkg).apply();
        new Thread(new b1(context, 0), "metulas-tidy").start();
    }

    // Process id of the own ":game" process, or 0. Suggested name: gamePid.
    public static int m(Context context) {
        List processes = ((ActivityManager) context.getSystemService("activity")).getRunningAppProcesses();
        if (processes != null) {
            for (Object item : processes) {
                ActivityManager.RunningAppProcessInfo process = (ActivityManager.RunningAppProcessInfo) item;
                if (process.processName.equals(context.getPackageName() + ":game")) {
                    return process.pid;
                }
            }
        }
        return 0;
    }

    // Writes bytes to a file through "<file>.new" and a rename; does nothing when the content is
    // already the same. Suggested name: writeIfChanged.
    public static void n(File file, byte[] data) throws IOException {
        if (file.length() == (long) data.length) {
            boolean same;
            try (FileInputStream in = new FileInputStream(file)) {
                same = Arrays.equals(a(in), data);
            }
            if (same) {
                return;
            }
        }
        File fresh = new File(o.a.h(file.getPath(), ".new"));
        try (FileOutputStream out = new FileOutputStream(fresh)) {
            out.write(data);
        }
        if (!fresh.renameTo(file)) {
            throw new IOException("rename ".concat(String.valueOf(file)));
        }
    }

    // Fills the library folder of a game: copies its libraries, keeps its OpenXR loader as
    // libopenxr_real19.so, and puts the menu library in its place. False without an OpenXR loader.
    // Suggested name: prepareLibs.
    public static boolean o(Context context, String pkg, File libDir)
            throws IOException, PackageManager.NameNotFoundException {
        PackageManager pm = context.getPackageManager();
        ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
        long gameUpdated = pm.getPackageInfo(pkg, 0).lastUpdateTime;
        long ownUpdated = pm.getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
        byte[] stamp = (gameUpdated + " " + ownUpdated + " " + info.nativeLibraryDir)
            .getBytes(StandardCharsets.UTF_8);
        File done = new File(libDir, "done");
        if (done.length() == (long) stamp.length) {
            boolean same;
            try (FileInputStream in = new FileInputStream(done)) {
                same = Arrays.equals(a(in), stamp);
            }
            if (same) {
                return true;
            }
        }
        e(libDir);

        // First the libraries that Android unpacked, then those still inside the APKs.
        HashSet names = new HashSet();
        File[] installed = new File(info.nativeLibraryDir).listFiles();
        if (installed != null) {
            for (File file : installed) {
                if (file.isFile() && names.add(file.getName())) {
                    try (FileInputStream in = new FileInputStream(file)) {
                        f(in, new File(libDir, file.getName()));
                    }
                }
            }
        }
        for (Object path : g(info)) {
            try (ZipFile zip = new ZipFile((String) path)) {
                Enumeration entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = (ZipEntry) entries.nextElement();
                    String name = entry.getName();
                    if (name.startsWith(f1.a) && name.endsWith(".so")) {
                        String shortName = name.substring(name.lastIndexOf('/') + 1);
                        if (names.add(shortName)) {
                            try (InputStream in = zip.getInputStream(entry)) {
                                f(in, new File(libDir, shortName));
                            }
                        }
                    }
                }
            }
        }

        if (!names.contains("libopenxr_loader.so")) {
            e(libDir);
            return false;
        }
        byte[] loader;
        try (FileInputStream in = new FileInputStream(new File(libDir,
                names.contains("libopenxr_real19.so") ? "libopenxr_real19.so" : "libopenxr_loader.so"))) {
            loader = a(in);
        }
        // Rename the loader inside its own file: every whole, zero-terminated string
        // "libopenxr_loader.so" becomes "libopenxr_real19.so" (same length).
        byte[] oldName = "libopenxr_loader.so".getBytes(StandardCharsets.US_ASCII);
        byte[] newName = "libopenxr_real19.so".getBytes(StandardCharsets.US_ASCII);
        for (int at = 0; oldName.length + at < loader.length; at++) {
            boolean match = true;
            for (int i = 0; i < oldName.length; i++) {
                if (loader[at + i] != oldName[i]) {
                    match = false;
                    break;
                }
            }
            if (match && loader[oldName.length + at] == 0 && (at == 0 || loader[at - 1] == 0)) {
                System.arraycopy(newName, 0, loader, at, newName.length);
            }
        }
        n(new File(libDir, "libopenxr_real19.so"), loader);
        if (Process.is64Bit()) {
            n(new File(libDir, "libopenxr_loader.so"), z5.K(context, "shim/libopenxr_loader.so"));
        } else {
            try (FileInputStream in = new FileInputStream(
                    new File(context.getApplicationInfo().nativeLibraryDir, "libmetulas_menu.so"))) {
                f(in, new File(libDir, "libopenxr_loader.so"));
            }
        }
        n(done, stamp);
        return true;
    }

    // Turns an intent for an activity of the running game into one for HostActivity; any other
    // intent comes back unchanged. Suggested name: redirect.
    public static Intent p(Intent intent) {
        d1 game = d;
        if (game == null || intent == null || intent.getComponent() == null) {
            return intent;
        }
        String pkg = game.c;
        if (!pkg.equals(intent.getComponent().getPackageName())) {
            return intent;
        }
        Intent changed = new Intent(intent);
        changed.setClass(game.a, HostActivity.class)
            .putExtra("metulas_game", pkg)
            .putExtra("metulas_game_cls", intent.getComponent().getClassName());
        return changed;
    }

    // True when the game marked as running inside is the one in d2.d and is a 32-bit game, so it
    // runs in the helper app. Suggested name: runsIn32.
    public static boolean q(Context context) {
        String now = context.getSharedPreferences("v40shell", 0).getString("inside_now", null);
        return now != null && now.equals(d2.d) && c(context, now);
    }

    // Class names of the MAIN activities of a package in a category. Suggested name: mainActivities.
    public static ArrayList r(Context context, String pkg, String category) {
        ArrayList names = new ArrayList();
        PackageManager pm = context.getPackageManager();
        Intent query = new Intent("android.intent.action.MAIN").addCategory(category).setPackage(pkg);
        for (ResolveInfo found : (List<ResolveInfo>) pm.queryIntentActivities(query, 0)) {
            names.add(found.activityInfo.name);
        }
        return names;
    }

    // Sets a declared field by reflection; a failure is only logged. Suggested name: setField.
    public static void s(Class cls, Object target, String name, Object value) {
        try {
            Field field = cls.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Throwable t) {
            Log.w("MetulasGame", name + ": " + String.valueOf(t));
        }
    }

    // Closes the game that runs inside. pkg null means any game. True when one was closed.
    // Suggested name: closeGame.
    public static boolean t(Context context, String pkg) {
        if (pkg == null || pkg.equals(context.getSharedPreferences("v40shell", 0).getString("inside_now", null))) {
            context.getSharedPreferences("v40shell", 0).edit().remove("inside_at").apply();
        }
        if (q(context) && (pkg == null || pkg.equals(d2.d))) {
            d2.o();
            // Wait at most 30 times 50 ms for the 32-bit helper to let go.
            try {
                for (int i = 0; i < 30 && q(context); i++) {
                    Thread.sleep(50L);
                }
            } catch (InterruptedException e) {
                // go on
            }
            ((ActivityManager) context.getSystemService("activity"))
                .killBackgroundProcesses("com.stormwiwormpi.metulas.games32");
            if (pkg != null) {
                return true;
            }
        }
        int pid = m(context);
        if (pid == 0) {
            return false;
        }
        if (pkg != null
                && !pkg.equals(context.getSharedPreferences("v40shell", 0).getString("inside_now", null))) {
            return false;
        }
        for (ActivityManager.AppTask task
                : ((ActivityManager) context.getSystemService("activity")).getAppTasks()) {
            try {
                Intent base = task.getTaskInfo().baseIntent;
                if (base != null && base.getComponent() != null
                        && base.getComponent().getClassName().equals(HostActivity.class.getName())) {
                    task.finishAndRemoveTask();
                }
            } catch (Throwable t) {
                // next task
            }
        }
        Process.killProcess(pid);
        return true;
    }

    // Says in words why a game can't run inside, or null when it can. Suggested name: whyNot.
    public static String u(Context context, String pkg) {
        try {
            if (b(context, pkg)) {
                return "It goes around the menu, whichever way it is opened.";
            }
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(pkg, 0);
            boolean has64 = false;
            boolean openXr32 = false;
            boolean openXr64 = false;
            boolean vrApi64 = false;
            boolean vrApi32 = false;
            for (Object path : g(info)) {
                try (ZipFile zip = new ZipFile((String) path)) {
                    openXr64 |= zip.getEntry("lib/arm64-v8a/libopenxr_loader.so") != null;
                    vrApi64 |= zip.getEntry("lib/arm64-v8a/libvrapi.so") != null;
                    openXr32 |= zip.getEntry("lib/armeabi-v7a/libopenxr_loader.so") != null;
                    vrApi32 |= zip.getEntry("lib/armeabi-v7a/libvrapi.so") != null;
                    Enumeration entries = zip.entries();
                    while (!has64 && entries.hasMoreElements()) {
                        has64 = ((ZipEntry) entries.nextElement()).getName().startsWith("lib/arm64-v8a/");
                    }
                }
            }
            // The original also reads the static PhoneVr.a here and does not use it.
            if (!has64 && openXr32
                    && !context.getSharedPreferences("v40shell", 0).getBoolean("vr_phone", false)
                    && Build.SUPPORTED_32_BIT_ABIS.length > 0) {
                return null;
            }
            if (!has64 && !vrApi32) {
                return "It's a 32-bit game.";
            }
            if (!has64) {
                return "It's a 32-bit game that uses Oculus' old VR system.";
            }
            if (openXr64) {
                return null;
            }
            if (vrApi64) {
                return "It uses Oculus' old VR system.";
            }
            return "It doesn't have the standard OpenXR loader.";
        } catch (Throwable t) {
            return "Its files can't be read.";
        }
    }

    // Last update time of a package, or 0 when it is not installed. Suggested name: updateTime.
    public static long v(Context context, String pkg) {
        try {
            return context.getPackageManager().getPackageInfo(pkg, 0).lastUpdateTime;
        } catch (Throwable t) {
            return 0L;
        }
    }

    // Reason why a game must open as a normal, separate app, or null when it may run inside.
    // "checks" = integrity checks or anti-cheat. Suggested name: usualReason.
    public static String w(Context context, String pkg) {
        if (pkg == null) {
            return "unfit";
        }
        if (b.contains(pkg)) {
            return "checks";
        }
        // Stored as reason|update time of the game|update time of this app.
        String[] parts = d(context).getString("usual:".concat(pkg), "").split("\\|");
        if (parts[0].isEmpty()) {
            return null;
        }
        if (parts[0].equals("owner")) {
            return "owner"; // the user's own choice, stays after updates
        }
        if (parts.length < 3) {
            return null;
        }
        if (!parts[1].equals(String.valueOf(v(context, pkg)))) {
            return null; // the game was updated, so it is judged again
        }
        // "checks" and "asks" stay after an update of this app; other reasons do not.
        if (parts[0].equals("checks") || parts[0].equals("asks")
                || parts[2].equals(String.valueOf(v(context, context.getPackageName())))) {
            return parts[0];
        }
        return null;
    }

    // "<update time of the game>|<update time of this app>". Suggested name: stamp.
    public static String x(Context context, String pkg) {
        long game = v(context, pkg);
        long own = v(context, context.getPackageName());
        return game + "|" + own;
    }
}
