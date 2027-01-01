package o;

import android.app.Activity;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/** Battery level of the controllers. Suggested name: ControllerBattery. The work is done in s0 (thread) and t0. */
public final class v0 {
    public static final UUID n = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");   // battery service
    public static final UUID o = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");   // battery level
    public static final Pattern p = Pattern.compile(
            "Type:\\s*(Left|Right|LeftController|RightController|Primary|Secondary)", 2);
    public static final Pattern q = Pattern.compile("(?:Battery|BatteryLevel)\\s*[:=]\\s*(\\d{1,3})\\s*%?", 2);
    public static final Pattern r = Pattern.compile("\\bbattery\\s*=\\s*(\\d{1,3})\\b", 2);
    public static Boolean s = null;

    // UNSURE: a to d start at -1 (unknown) and are filled outside this class; probably levels left and right.
    public volatile int a;
    public volatile int b;
    public volatile int c;
    public volatile int d;
    public final Context e;
    public final z0 f;
    public final Object g;                       // lock that wakes the thread
    public volatile boolean h;                   // running
    public volatile boolean i;                   // refresh was requested
    public volatile boolean j;
    public final ConcurrentHashMap k;
    public final ConcurrentHashMap l;
    public final t0 m;                           // receiver of BATTERY_LEVEL_CHANGED

    // Constructor: unknown levels; g starts the work.
    public v0(Activity activity, z0 listener) {
        this.a = -1;
        this.b = -1;
        this.c = -1;
        this.d = -1;
        this.g = new Object();
        this.h = true;
        this.j = false;
        this.k = new ConcurrentHashMap();
        this.l = new ConcurrentHashMap();
        this.m = new t0(this, 0);
        this.e = activity.getApplicationContext();
        this.f = listener;
    }

    // True when Bluetooth may be used (always before Android 12). Suggested name: hasBluetoothPermission.
    public static boolean a(Context context) {
        return Build.VERSION.SDK_INT < 31
                || context.checkSelfPermission("android.permission.BLUETOOTH_CONNECT") == 0;
    }

    // True when a device name looks like a headset controller. Suggested name: isControllerName.
    public static boolean b(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        name = name.toLowerCase(Locale.ROOT);
        return name.contains("touch") || name.contains("oculus") || name.contains("meta") || name.contains("quest")
                || name.contains("controller") || name.contains("starlet") || name.contains("eureka")
                || name.contains("hollywood") || name.contains("monterey");
    }

    // First 16 lines of a file, trimmed and joined with spaces; "" when it cannot be read.
    // Suggested name: readLines.
    public static String d(File file) {
        if (file.isFile() && file.canRead()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder text = new StringBuilder();
                int count = 0;
                String line;
                while ((line = reader.readLine()) != null && count++ < 16) {
                    if (text.length() > 0) {
                        text.append(' ');
                    }
                    text.append(line.trim());
                }
                return text.toString();
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    // Hand from a device name: 0 left, 1 right, -1 unknown. Suggested name: handOf.
    public static int f(String name) {
        if (name == null || name.isEmpty()) {
            return -1;
        }
        name = name.toLowerCase(Locale.ROOT).trim();
        if (name.contains("left") || name.contains("secondary") || name.endsWith(" l") || name.endsWith("_l")
                || name.endsWith("-l") || name.contains("(l)") || name.contains("_l_")) {
            return 0;
        }
        if (name.contains("right") || name.contains("primary") || name.endsWith(" r") || name.endsWith("_r")
                || name.endsWith("-r") || name.contains("(r)") || name.contains("_r_")) {
            return 1;
        }
        return -1;
    }

    // Asks the thread to read the levels now. Suggested name: refresh.
    public final void c() {
        synchronized (this.g) {
            this.i = true;
            this.g.notifyAll();
        }
    }

    // Stops the receiver and the thread. Suggested name: stop.
    public final void e() {
        this.h = false;
        try {
            this.e.unregisterReceiver(this.m);
        } catch (Throwable ignored) {
        }
        synchronized (this.g) {
            this.g.notifyAll();
        }
    }

    // Starts the receiver and the daemon thread "v44-controllers". Suggested name: start.
    public final void g() {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                this.e.registerReceiver(this.m,
                        new IntentFilter("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"), 2);
            } else {
                this.e.registerReceiver(this.m,
                        new IntentFilter("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"));
            }
        } catch (Throwable ignored) {
        }
        Thread thread = new Thread(new s0(this, 0), "v44-controllers");
        thread.setDaemon(true);
        thread.start();
    }
}
