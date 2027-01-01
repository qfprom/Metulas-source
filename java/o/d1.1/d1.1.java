package o;

import android.app.Application;
import android.app.Instrumentation;
import android.content.ContentProvider;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.os.Process;
import android.system.Os;
import android.util.Log;
import com.stormwiwormpi.metulas.HostActivity;
import com.stormwiwormpi.metulas.PhoneVr;
import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** One installed game that runs inside this process. Suggested name: InsideGame. */
public final class d1 {
    /** Context of this app. */
    public final Context a;
    /** Package context of the game (with its code). */
    public final Context b;
    /** Package name of the game. */
    public final String c;
    /** Copy of the game's ApplicationInfo with the own uid and data folders. */
    public final ApplicationInfo d;
    /** Class loader of the game. */
    public final ClassLoader e;
    /** Private data folder: files/games/<package>. */
    public final File f;
    /** External data folder: <external files>/games/<package>. */
    public final File g;
    /** Application object of the game, set in a(e1). */
    public Application h;

    // Loads the game's code, sets its folders and the METULAS_GAME_* environment variables, and loads
    // the menu library before the game's own. libDir null: phone VR without own libraries.
    public d1(Context context, String pkg, String cls, String libDir, String walls) throws Exception {
        this.a = context;
        this.c = pkg;
        // 3 = CONTEXT_INCLUDE_CODE | CONTEXT_IGNORE_SECURITY
        Context gameContext = context.createPackageContext(pkg, 3);
        this.b = gameContext;
        ClassLoader loader = gameContext.getClassLoader();
        this.e = loader;
        loader.loadClass(cls);
        Proxy.getProxyClass(loader, new Class[] {Runnable.class});
        File privateDir = f1.k(context, pkg);
        this.f = privateDir;
        File externalDir = new File(context.getExternalFilesDir(null), "games/".concat(pkg));
        this.g = externalDir;
        ApplicationInfo info = new ApplicationInfo(gameContext.getApplicationInfo());
        this.d = info;
        info.uid = Process.myUid();
        info.dataDir = privateDir.getPath();
        // Hidden field of ApplicationInfo; written directly in the original.
        info.deviceProtectedDataDir = privateDir.getPath();
        for (File dir : new File[] {privateDir, externalDir}) {
            if (!dir.isDirectory()) {
                dir.mkdirs();
            }
        }
        Os.setenv("METULAS_GAME_PKG", pkg, true);
        Os.setenv("METULAS_GAME_SELF",
            new Intent("android.intent.action.MAIN")
                .setClass(context, HostActivity.class)
                .addFlags(0x30030000)
                .toUri(1),
            true);
        if (libDir == null) {
            PhoneVr.a(context);
            return;
        }
        Os.setenv("METULAS_GAME_XR", libDir.concat("/libopenxr_real19.so"), true);
        if (walls == null) {
            walls = s1.m(context);
        }
        if (walls != null) {
            Os.setenv("METULAS_GAME_WALLS", walls, true);
        }
        this.d.nativeLibraryDir = libDir;

        // Put libDir first in the library search path of the game's class loader.
        File libFolder = new File(libDir);
        try {
            Object pathList = f1.h(Class.forName("dalvik.system.BaseDexClassLoader"), this.e, "pathList");
            Field elementsField = pathList.getClass().getDeclaredField("nativeLibraryPathElements");
            elementsField.setAccessible(true);
            Object[] elements = (Object[]) elementsField.get(pathList);
            Constructor make = elements.getClass().getComponentType()
                .getDeclaredConstructor(new Class[] {File.class});
            make.setAccessible(true);
            Object[] longer = (Object[]) Array.newInstance(
                elements.getClass().getComponentType(), elements.length + 1);
            longer[0] = make.newInstance(new Object[] {libFolder});
            System.arraycopy(elements, 0, longer, 1, elements.length);
            elementsField.set(pathList, longer);
        } catch (Throwable t) {
            Log.w("MetulasGame", "library path: ".concat(String.valueOf(t)));
        }

        // Load the menu library under the loader's name for the game's class loader.
        String menuLibrary = libDir.concat("/libopenxr_loader.so");
        Method nativeLoad = Runtime.class.getDeclaredMethod("nativeLoad",
            new Class[] {String.class, ClassLoader.class});
        nativeLoad.setAccessible(true);
        Object error = nativeLoad.invoke(null, new Object[] {menuLibrary, this.e});
        if (error != null) {
            throw new UnsatisfiedLinkError(String.valueOf(error));
        }
        Log.i("MetulasGame", "menu library in place");
        if (Process.is64Bit()) {
            try {
                PhoneVr.a(context);
            } catch (Exception e) {
                Log.w("MetulasGame", "no answer for the game's own loader", e);
            }
        }
    }

    // Makes the game's Application, puts it in the Android process objects, starts the game's
    // content providers and calls Application.onCreate. Suggested name: startApplication.
    public final void a(e1 instrumentation) throws Exception {
        c1 wrapped = new c1(this.b, this);
        ApplicationInfo info = this.d;
        String appClass = info.className;
        if (appClass == null) {
            appClass = "android.app.Application";
        }
        this.h = Instrumentation.newApplication(this.e.loadClass(appClass), wrapped);
        try {
            Object thread = Class.forName("android.app.ActivityThread")
                .getMethod("currentActivityThread", (Class[]) null)
                .invoke(null, (Object[]) null);
            f1.s(thread.getClass(), thread, "mInitialApplication", this.h);
        } catch (Throwable t) {
            Log.w("MetulasGame", "application: ".concat(String.valueOf(t)));
        }
        try {
            Object loadedApk = f1.h(Class.forName("android.app.ContextImpl"), this.b, "mPackageInfo");
            f1.s(loadedApk.getClass(), loadedApk, "mApplication", this.h);
        } catch (Throwable t) {
            Log.w("MetulasGame", "package: ".concat(String.valueOf(t)));
        }
        // 8 = GET_PROVIDERS
        ProviderInfo[] providers = this.a.getPackageManager().getPackageInfo(this.c, 8).providers;
        if (providers != null) {
            for (ProviderInfo provider : providers) {
                if (!provider.enabled) {
                    continue;
                }
                if (provider.processName != null && !provider.processName.equals(info.processName)) {
                    continue;
                }
                try {
                    provider.applicationInfo = info;
                    ContentProvider made = (ContentProvider) this.e.loadClass(provider.name)
                        .getDeclaredConstructor((Class[]) null)
                        .newInstance((Object[]) null);
                    made.attachInfo(this.h, provider);
                } catch (Throwable t) {
                    Log.w("MetulasGame", "without " + provider.name + ": " + String.valueOf(t));
                }
            }
        }
        instrumentation.callApplicationOnCreate(this.h);
    }
}
