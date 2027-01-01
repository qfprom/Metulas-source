package o;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PersistableBundle;
import android.os.Process;
import android.os.SystemClock;
import android.system.Os;
import android.util.Log;
import android.view.ContextThemeWrapper;
import com.stormwiwormpi.metulas.HostActivity;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Instrumentation of the game process: replaces HostActivity by the real activity of the game.
 * Suggested name: GameInstrumentation.
 */
public final class e1 extends Instrumentation {
    /** Context of this app. */
    public final Context a;
    /** The original instrumentation. */
    public final Instrumentation b;
    /** The app's own Application object, kept while the game's one is in place. */
    public Object c;

    // Keeps the context and the original instrumentation.
    public e1(Context context, Instrumentation original) {
        this.a = context;
        this.b = original;
    }

    // Gives a game activity its own context, resources, application, component, intent and theme,
    // before onCreate. Suggested name: dressActivity.
    public static void a(Activity activity) {
        d1 game = f1.d;
        if (game == null || activity instanceof HostActivity) {
            return;
        }
        Intent intent = new Intent(activity.getIntent());
        String pkg = game.c;
        ComponentName real = new ComponentName(pkg,
            c(game.a, pkg, intent.getStringExtra("metulas_game_cls")));
        ComponentName asked = new ComponentName(pkg, intent.getStringExtra("metulas_game_cls"));
        intent.setComponent(asked);
        if (intent.getAction() == null || intent.getAction().equals("com.stormwiwormpi.metulas.GAME")) {
            intent.setAction("android.intent.action.MAIN");
        }
        for (String extra : new String[] {
                "metulas_game", "metulas_game_cls", "metulas_game_libs", "metulas_game_walls"}) {
            intent.removeExtra(extra);
        }
        f1.s(ContextWrapper.class, activity, "mBase", new c1(activity.getBaseContext(), game));
        f1.s(ContextThemeWrapper.class, activity, "mResources", null);
        activity.setTheme((Resources.Theme) null);
        f1.s(ContextThemeWrapper.class, activity, "mInflater", null);
        f1.s(Activity.class, activity, "mApplication", game.h);
        f1.s(Activity.class, activity, "mComponent", real);
        activity.setIntent(intent);
        try {
            // 0x80 = GET_META_DATA
            ActivityInfo info = activity.getPackageManager().getActivityInfo(asked, 0x80);
            info.applicationInfo = game.d;
            f1.s(Activity.class, activity, "mActivityInfo", info);
            if (info.getThemeResource() != 0) {
                activity.setTheme(info.getThemeResource());
            }
        } catch (Throwable t) {
            Log.w("MetulasGame", "activity: ".concat(String.valueOf(t)));
        }
    }

    // Follows an activity-alias to its target class; otherwise gives the name back.
    // Suggested name: realClass.
    public static String c(Context context, String pkg, String cls) {
        try {
            String target = context.getPackageManager()
                .getActivityInfo(new ComponentName(pkg, cls), 0).targetActivity;
            if (target != null) {
                return target;
            }
        } catch (Throwable t) {
            // use the given name
        }
        return cls;
    }

    // Puts an Application in the app's own LoadedApk; null puts the app's own one back.
    // Suggested name: setOwnApplication.
    public final void b(Application application) {
        try {
            Context base = this.a;
            while (base instanceof ContextWrapper) {
                base = ((ContextWrapper) base).getBaseContext();
            }
            Object loadedApk = f1.h(Class.forName("android.app.ContextImpl"), base, "mPackageInfo");
            if (this.c == null) {
                this.c = f1.h(loadedApk.getClass(), loadedApk, "mApplication");
            }
            f1.s(loadedApk.getClass(), loadedApk, "mApplication", application != null ? application : this.c);
        } catch (Throwable t) {
            Log.w("MetulasGame", "own package: ".concat(String.valueOf(t)));
        }
    }

    // Prepares the game activity, then calls onCreate without saved state.
    @Override
    public final void callActivityOnCreate(Activity activity, Bundle state) {
        a(activity);
        if (f1.d != null) {
            b((Application) null);
        }
        super.callActivityOnCreate(activity, null);
    }

    // Same, for activities with persistent state; that state is passed on.
    @Override
    public final void callActivityOnCreate(Activity activity, Bundle state, PersistableBundle persistent) {
        a(activity);
        if (f1.d != null) {
            b((Application) null);
        }
        super.callActivityOnCreate(activity, null, persistent);
    }

    // Overrides the hidden Instrumentation.execStartActivity: notes the time in METULAS_GAME_OPENS
    // and sends activities of the game through HostActivity (f1.p).
    public Instrumentation.ActivityResult execStartActivity(Context who, IBinder contextThread, IBinder token,
            Activity target, Intent intent, int requestCode, Bundle options) {
        try {
            Os.setenv("METULAS_GAME_OPENS", String.valueOf(SystemClock.uptimeMillis()), true);
        } catch (Throwable t) {
            // go on
        }
        try {
            Method method = Instrumentation.class.getDeclaredMethod("execStartActivity", new Class[] {
                Context.class, IBinder.class, IBinder.class, Activity.class, Intent.class,
                Integer.TYPE, Bundle.class});
            method.setAccessible(true);
            // The app's own context (a) goes in place of the caller's context.
            return (Instrumentation.ActivityResult) method.invoke(this.b, new Object[] {
                this.a, contextThread, token, target, f1.p(intent), Integer.valueOf(requestCode), options});
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw new RuntimeException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    // For HostActivity with a game in its intent: loads the game (d1) when needed and returns the
    // game's own activity. On failure it returns an empty HostActivity.
    @Override
    public final Activity newActivity(ClassLoader loader, String className, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (!className.equals(HostActivity.class.getName())) {
            return (Activity) loader.loadClass(className).newInstance();
        }
        String pkg = intent.getStringExtra("metulas_game");
        String cls = intent.getStringExtra("metulas_game_cls");
        if (pkg == null || cls == null) {
            return new HostActivity();
        }
        if (f1.d != null && !f1.d.c.equals(pkg)) {
            // One process holds one game only.
            Process.killProcess(Process.myPid());
        }
        try {
            if (f1.d == null) {
                String libDir = intent.getStringExtra("metulas_game_libs");
                if ("com.stormwiwormpi.metulas.games32".equals(this.a.getPackageName())) {
                    // The 32-bit helper app prepares the libraries itself.
                    File libFolder = new File(f1.k(this.a, pkg), "lib");
                    if ((!libFolder.isDirectory() && !libFolder.mkdirs()) || !f1.o(this.a, pkg, libFolder)) {
                        throw new IllegalStateException("no libraries");
                    }
                    libDir = libFolder.getPath();
                }
                d1 game = new d1(this.a, pkg, c(this.a, pkg, cls), libDir,
                    intent.getStringExtra("metulas_game_walls"));
                f1.d = game;
                game.a(this);
            }
            Log.i("MetulasGame", "starts " + pkg + "/" + cls);
            b(f1.d.h);
            return (Activity) f1.d.e.loadClass(c(this.a, pkg, cls)).newInstance();
        } catch (Throwable t) {
            Log.e("MetulasGame", "can't start ".concat(pkg), t);
            f1.d = null;
            return new HostActivity();
        }
    }
}
