package com.stormwiwormpi.metulas;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.system.Os;
import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import o.a;

// Offers the app itself as the OpenXR runtime on a phone. Class name PhoneVr is original.
public final class PhoneVr extends ContentProvider {
    public static final int a = 0;

    // Empty constructor.
    public PhoneVr() {
        super();
    }

    // Installs this provider by reflection for the two OpenXR runtime broker authorities. Suggested name: install.
    public static void a(Context context) throws Exception {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.name = PhoneVr.class.getName();
        providerInfo.packageName = context.getPackageName();
        ApplicationInfo applicationInfo = context.getApplicationInfo();
        providerInfo.applicationInfo = applicationInfo;
        providerInfo.processName = applicationInfo.processName;
        providerInfo.authority = "org.khronos.openxr.runtime_broker;org.khronos.openxr.system_runtime_broker";
        providerInfo.grantUriPermissions = true;
        providerInfo.enabled = true;
        Object object = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", null).invoke(null, null);
        Method[] declaredMethods = object.getClass().getDeclaredMethods();
        int count = declaredMethods.length;
        int i = 0;
        Method method;
        L4: {
            for (; i < count; i++) {
                method = declaredMethods[i];
                if (method.getName().equals("installProvider") && method.getParameterTypes().length == 6) {
                    break L4;
                }
            }
            Method installContentProviders = object.getClass().getDeclaredMethod("installContentProviders", new Class[]{Context.class, List.class});
            installContentProviders.setAccessible(true);
            installContentProviders.invoke(object, new Object[]{context, new ArrayList(Collections.singletonList(providerInfo))});
            return;
        }
        method.setAccessible(true);
        method.invoke(object, new Object[]{context, null, providerInfo, Boolean.FALSE, Boolean.TRUE, Boolean.TRUE});
    }

    // Preference "vr_phone": phone VR mode is on. Suggested name: isPhoneMode.
    public static boolean b(Context context) {
        return context.getSharedPreferences("v40shell", 0).getBoolean("vr_phone", false);
    }

    // True if the context is the main activity and its field d is set. UNSURE: meaning of MainActivity.d.
    public static boolean c(Context context) {
        return context instanceof MainActivity && ((MainActivity) context).d;
    }

    // Not used, returns 0.
    public final int delete(Uri uri, String where, String[] args) {
        return 0;
    }

    // Not used, returns null.
    public final String getType(Uri uri) {
        return null;
    }

    // Not used, returns null.
    public final Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    // Nothing to start.
    public final boolean onCreate() {
        return true;
    }

    // Answers the OpenXR loader: /openxr/1/abi/arm64-v8a/runtimes/active gives libmetulas_menu.so, all others an empty function table.
    public final Cursor query(Uri uri, String[] columns, String where, String[] args, String order) {
        List pathSegments = uri.getPathSegments();
        if (pathSegments.size() < 6 || !((String) pathSegments.get(0)).equals("openxr") || !((String) pathSegments.get(1)).equals("1") || !((String) pathSegments.get(3)).equals("arm64-v8a")) {
            return null;
        }
        L11: {
            if (Os.getenv("METULAS_GAME_XR") == null) {
                if (PhoneVr.b(this.getContext())) {
                    break L11;
                }
                return null;
            }
            if (Os.getenv("METULAS_GAME_ASKS") != null) {
                return null;
            }
        }
        if (!((String) pathSegments.get(5)).equals("active")) {
            return new MatrixCursor(new String[]{"function_name", "symbol_name"});
        }
        ApplicationInfo applicationInfo = this.getContext().getApplicationInfo();
        String text = new File(applicationInfo.nativeLibraryDir, "libmetulas_menu.so").isFile() ? applicationInfo.nativeLibraryDir : a.h(applicationInfo.sourceDir, "!/lib/arm64-v8a");
        MatrixCursor matrixCursor = new MatrixCursor(new String[]{"package_name", "native_lib_dir", "so_filename", "has_functions"});
        matrixCursor.addRow(new Object[]{applicationInfo.packageName, text, "libmetulas_menu.so", Integer.valueOf(0)});
        return matrixCursor;
    }

    // Not used, returns 0.
    public final int update(Uri uri, ContentValues values, String where, String[] args) {
        return 0;
    }
}
