package o;

import android.content.AttributionSource;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Process;

// Context of the helper WindowServer: says that it is the shell app. (ShellContext)
public final class X5 extends ContextWrapper {
    // The constructor is not in the smali folder (WindowServer.r calls ContextWrapper's directly); added so that the
    // call "new X5(context)" can be written in Java.
    public X5(Context base) {
        super(base);
    }

    // Always this context. (createPackageContext)
    public final Context createPackageContext(String name, int flags) {
        return this;
    }

    // Always this context. (getApplicationContext)
    public final Context getApplicationContext() {
        return this;
    }

    // Shell as source of calls (o.r0 wraps the API 31 classes: g only loads the class, b is new
    // AttributionSource.Builder(uid), c is setPackageName("com.android.shell"), d is build()). (getAttributionSource)
    public final AttributionSource getAttributionSource() {
        r0.g();
        return r0.d(r0.c(r0.b(Process.myUid())));
    }

    // (getOpPackageName)
    public final String getOpPackageName() {
        return "com.android.shell";
    }

    // (getPackageName)
    public final String getPackageName() {
        return "com.android.shell";
    }
}
