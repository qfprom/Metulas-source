package com.stormwiwormpi.metulas;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

// Accessibility service: opens this app when the system menu appears over a started app or when a menu key
// is released there. The work with the app in front is set with a(pkg, enabled).
public final class AppCloserService extends AccessibilityService {
    public static volatile AppCloserService a;   // the running service
    public static volatile String b;             // package of the started app, null = none
    public static volatile boolean c = true;     // react to the Meta/Menu button
    public static volatile long d;               // time of the start
    public static volatile long e;               // time of the last reaction

    // The original makes a Handler here and does not keep it.
    public AppCloserService() {
        new Handler(Looper.getMainLooper());
    }

    // Sets the app to watch. Suggested name: watch.
    public static void a(String pkg, boolean enabled) {
        b = pkg;
        c = enabled;
        d = pkg != null ? SystemClock.uptimeMillis() : 0L;
    }

    // Opens this app over the app pkg. Suggested name: openMetulas.
    public final void b(String pkg, String reason) {
        Log.w("Metulas", "a11y: opening Metulas (" + reason + ") from " + pkg);
        ReturnService.e(this, pkg);
        try {
            Intent intent = new Intent(this, MainActivity.class).addFlags(0x30030000);
            if (pkg != null) {
                intent.putExtra("metulas_in_game", pkg);
            }
            startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    // A window opened (type 32): if it is the system menu, this app opens, at most every 1100 ms and not in
    // the first 1400 ms of an app. J4.Z9 is the menu, e5 = visible in front, W2 = running game.
    @Override
    public final void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != 32) {
            return;
        }
        String pkg = event.getPackageName() != null ? event.getPackageName().toString() : "";
        String window = event.getClassName() != null ? event.getClassName().toString() : "";
        String watched = b;
        if (watched == null || !c || !ReturnService.d(pkg, window)) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        J4 menu = J4.Z9;
        if (now - d <= 1400L || now - e <= 1100L || (menu != null && menu.e5 && menu.W2 == null)) {
            return;
        }
        e = now;
        b(watched, "a11y_menu");
    }

    // Forgets the running service.
    @Override
    public final void onDestroy() {
        if (a == this) {
            a = null;
        }
        super.onDestroy();
    }

    // Does nothing.
    @Override
    public final void onInterrupt() {
    }

    // Menu keys 82, 117, 118, 108 and 109 on release: opens this app. Never takes the key away.
    @Override
    public final boolean onKeyEvent(KeyEvent event) {
        if (event == null) {
            return false;
        }
        int key = event.getKeyCode();
        if ((key != 82 && key != 117 && key != 118 && key != 108 && key != 109)
                || event.getAction() != 1 || !c || d2.c) {
            return false;
        }
        String watched = b;
        long now = SystemClock.uptimeMillis();
        if (watched == null || watched.isEmpty() || now - d <= 1200L || now - e <= 700L) {
            return false;
        }
        J4 menu = J4.Z9;
        if (menu != null && menu.e5 && menu.W2 == null) {
            return false;
        }
        e = now;
        b(watched, "key_" + key);
        return false;
    }

    // Keeps the running service.
    @Override
    public final void onServiceConnected() {
        super.onServiceConnected();
        a = this;
    }
}
