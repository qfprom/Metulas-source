package com.stormwiwormpi.metulas;

import android.app.ActivityManager;
import android.app.Instrumentation;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebView;
import java.lang.reflect.Proxy;

// Provider that starts with the game host process and hooks the activity manager. Suggested name: GameHostStartProvider.
public class HostStart extends ContentProvider {

    // Stores the values.
    public HostStart() {
        super();
    }

    // Implements the interface or base class.
    public final int delete(Uri uri, String str, String[] strs) {
        return 0;
    }

    // Implements the interface or base class.
    public final String getType(Uri uri) {
        return null;
    }

    // Implements the interface or base class.
    public final Uri insert(Uri uri, ContentValues contentValues) {
        return null;
    }

    // Replaces the instrumentation and the activity manager of this process. Suggested name: onCreate.
    public final boolean onCreate() {
        Context context = this.getContext();
        try {
            Object invoke = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", null).invoke(null, null);
            f1.s(invoke.getClass(), invoke, "mInstrumentation", new e1(context, (Instrumentation) f1.h(invoke.getClass(), invoke, "mInstrumentation")));
        } catch (Throwable ex) {
            Log.e("MetulasGame", "no way in", ex);
        }
        try {
            WebView.setDataDirectorySuffix("game");
        } catch (Throwable ex2) {
            Log.w("MetulasGame", "web folder: ".concat(String.valueOf(ex2)));
        }
        String packageName = context.getPackageName();
        try {
            Object obj = f1.h(ActivityManager.class, null, "IActivityManagerSingleton");
            Object invoke2 = Class.forName("android.util.Singleton").getMethod("get", null).invoke(obj, null);
            f1.s(Class.forName("android.util.Singleton"), obj, "mInstance", Proxy.newProxyInstance(f1.class.getClassLoader(), new Class[]{Class.forName("android.app.IActivityManager")}, new a1(packageName, invoke2)));
            return true;
        } catch (Throwable ex3) {
            Log.w("MetulasGame", "senders: ".concat(String.valueOf(ex3)));
            return true;
        }
    }

    // Implements the interface or base class.
    public final Cursor query(Uri uri, String[] strs, String str, String[] strs2, String str2) {
        return null;
    }

    // Implements the interface or base class.
    public final int update(Uri uri, ContentValues contentValues, String str, String[] strs) {
        return 0;
    }
}
