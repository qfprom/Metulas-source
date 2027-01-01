package o;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.stormwiwormpi.metulas.ApkProvider;
import java.util.Collections;
import java.util.HashSet;

// System messages for the menu: 0 = J4.c6, 1 = an app was installed or removed,
// other = result of an installation or removal by this app.
public final class q4 extends BroadcastReceiver {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;

    // Stores menu and kind.
    public q4(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Handles the message. J4.e4 and J4.f4 are time limits of a running installation.
    @Override
    public final void onReceive(Context context, Intent intent) {
        J4 menu = this.b;
        switch (this.a) {
            case 0:
                menu.c6(intent);
                return;
            case 1: {
                if (intent == null) {
                    return;
                }
                String action = intent.getAction();
                String pkg = intent.getData() != null ? intent.getData().getSchemeSpecificPart() : null;
                boolean replacing = intent.getBooleanExtra("android.intent.extra.REPLACING", false);
                if (("android.intent.action.PACKAGE_ADDED".equals(action)
                        || "android.intent.action.PACKAGE_REPLACED".equals(action)) && pkg != null) {
                    if (!pkg.isEmpty() && !menu.n4()) {
                        String key = a.m("acct_apps_", menu.a8); // class o/a
                        HashSet apps = new HashSet(menu.a1.getStringSet(key, Collections.EMPTY_SET));
                        apps.add(pkg);
                        menu.a1.edit().putStringSet(key, apps).apply();
                    }
                    menu.a4 = a.m("Installed: ", menu.h0(pkg));
                    menu.Z0.p();
                    for (int n = 0; n < 3; n++) {
                        menu.R4(J4.L9[n]);
                    }
                    menu.R4(1);
                    if (System.currentTimeMillis() < menu.e4 || System.currentTimeMillis() < menu.f4) {
                        J4.aa = 0L;
                        menu.e4 = 0L;
                        menu.f4 = 0L;
                        J4.a0(menu);
                    }
                } else if ("android.intent.action.PACKAGE_REMOVED".equals(action) && !replacing && pkg != null) {
                    s app = menu.D3(pkg);
                    if (app != null && !app.g) {
                        menu.Z0.r(app.a, app.b, app.e, app.f, app.c);
                    }
                    boolean exchanging = pkg.equals(menu.r4); // the field r4, not the class o/r4
                    if (exchanging) {
                        menu.b3.postDelayed(new r4(this, 0), 1400L);
                    }
                    menu.Z0.p();
                    for (int n = 0; n < 3; n++) {
                        menu.R4(J4.L9[n]);
                    }
                    menu.R4(1);
                    if (!exchanging && System.currentTimeMillis() < menu.f4) {
                        J4.aa = 0L;
                        menu.f4 = 0L;
                        J4.a0(menu);
                    }
                }
                return;
            }
            default: {
                if (intent == null) {
                    return;
                }
                int status = intent.getIntExtra("android.content.pm.extra.STATUS", -99);
                boolean uninstall = intent.getBooleanExtra("is_uninstall", false);
                if (status == -1) { // the user has to confirm
                    Intent confirm = (Intent) intent.getParcelableExtra("android.intent.extra.INTENT");
                    if (confirm == null) {
                        return;
                    }
                    J4.H5(90000L);
                    menu.e4 = System.currentTimeMillis() + 120000L;
                    confirm.addFlags(0x10000000);
                    try {
                        menu.X0.startActivity(confirm);
                    } catch (Throwable e) {
                        Log.w("Metulas", "install confirm failed, trying APK intent", e);
                        if (menu.q4 != null && menu.q4.isFile()) {
                            try {
                                menu.X0.startActivity(new Intent("android.intent.action.VIEW")
                                        .setDataAndType(ApkProvider.a(menu.q4), "application/vnd.android.package-archive")
                                        .addFlags(0x10000001));
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    return;
                }
                if (status == 0) { // done
                    menu.a4 = uninstall ? "App uninstalled" : "App installed to your Library";
                    menu.Z0.p();
                    for (int n = 0; n < 3; n++) {
                        menu.R4(J4.L9[n]);
                    }
                    menu.R4(1);
                    J4.aa = 0L;
                    menu.e4 = 0L;
                    menu.f4 = 0L;
                    if (uninstall && menu.t4 != null) {
                        menu.b3.postDelayed(new s4(this, 0), 450L); // second half of an exchange
                        return;
                    }
                    if (!uninstall && menu.r4 != null) {
                        J4.t6(menu.r4);
                        menu.a4 = a.i("The original ", menu.s4, " is back");
                        menu.r4 = null;
                        new Thread(new s4(this, 1), "metulas-originals").start();
                    }
                    J4.a0(menu);
                    return;
                }
                if (status == 3) { // stopped by the user
                    if (menu.r4 != null) {
                        J4.t6(menu.r4);
                    }
                    menu.r4 = null;
                    menu.t4 = null;
                    J4.aa = 0L;
                    menu.e4 = 0L;
                    menu.f4 = 0L;
                    J4.a0(menu);
                    return;
                }
                String message = intent.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
                Log.w("Metulas", "installResult status=" + status + " msg=" + message);
                if (menu.r4 != null) {
                    J4.t6(menu.r4);
                }
                menu.r4 = null;
                menu.t4 = null;
                if (message != null && !message.isEmpty()) {
                    menu.a4 = (uninstall ? "Uninstall failed: " : "Install failed: ").concat(message);
                } else {
                    menu.a4 = uninstall ? "Uninstall couldn't complete" : "Install couldn't complete";
                }
                J4.aa = 0L;
                menu.e4 = 0L;
                menu.f4 = 0L;
                J4.a0(menu);
                return;
            }
        }
    }
}
