package com.stormwiwormpi.metulas;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SharedMemory;
import android.os.SystemClock;
import android.system.OsConstants;
import android.util.Log;
import android.view.InputEvent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import o.*;

// Helper that runs outside the app with shell rights (app_process, started over adb by WindowLink.b). It opens other
// apps on virtual displays, sends them touch and keys, takes screen pictures, collects pictures around the user while
// a chosen game runs, and compares head poses with the motion sensor. Only the app's own uid may send orders.
@SuppressLint({"PrivateApi", "DiscouragedPrivateApi", "SoonBlockedPrivateApi"})
public final class WindowServer extends Binder {
    public static X5 F;       // system context as com.android.shell
    public static Object G;   // IActivityManager
    public static Object H;   // IWindowManager
    public static Method I;   // IWindowManager.captureDisplay
    public static Method J;   // ScreenCapture.createSyncCaptureListener
    public static Class K;    // builder class of the capture arguments
    public static boolean L;  // direct capture failed once; do not try again
    public static String M;   // last app in front that was logged

    public final z4 A = new z4();               // orientation history of the motion sensor
    public final ArrayList B = new ArrayList(); // head poses {time ns, x, y, z, w}, at most 35 s
    public Object C;                            // InputManager or InputManagerGlobal
    public Method D;                            // injectInputEvent
    public Method E;                            // InputEvent.setDisplayId
    public int a = -1;                          // uid of the app
    public IBinder b;                           // binder that shows whether the app is alive
    public final ConcurrentHashMap c = new ConcurrentHashMap(); // display id to VirtualDisplay
    public final ConcurrentHashMap d = new ConcurrentHashMap(); // display id to time of finger down
    public volatile byte[] e;                   // last screen picture with a header of 16 bytes
    public volatile long f;                     // time of e
    public volatile boolean g;                  // a picture is being taken
    public volatile String h;                   // app that is watched
    public volatile java.lang.Process i;                  // running process of the "button" thread
    public volatile u j;
    public y k;                                 // pictures around the user
    public float[] l;                           // the three arrays of order 11 (l, m; the third goes to o.w)
    public float[] m;
    public String n;                            // app that k belongs to
    public volatile float[] o;                  // value sent first with the pictures of order 14
    public volatile Thread p;                   // "around" thread
    public volatile long q;                     // time at which looking around was switched off
    public volatile String r;                   // app to look around in
    public int s;                               // number of small pictures
    public int t;                               // number of big pictures
    public long u;                              // time used for the small ones, microseconds
    public long v;                              // time used for the big ones, microseconds
    public HandlerThread w;                     // "feel" thread
    public Y5 x;                                // motion sensor listener
    public volatile long y = -1000000L;         // time of the last head poses
    public boolean z;                           // "no motion sensor" was logged

    public WindowServer() {
    }

    // Captures display 0 with the hidden window manager call, scaled when scale is below 1. Null after any error, and
    // then it is never tried again. (capture)
    public static synchronized HardwareBuffer d(float scale) {
        if (L) {
            return null;
        }
        try {
            if (I == null) {
                H = q("window", "android.view.IWindowManager$Stub");
                Method capture = null;
                for (Method method : H.getClass().getMethods()) {
                    if (method.getName().equals("captureDisplay") && method.getParameterCount() == 3) {
                        capture = method; // the last one wins
                    }
                }
                if (capture == null) {
                    throw new NoSuchMethodException("captureDisplay");
                }
                String argsName = capture.getParameterTypes()[1].getName();
                K = Class.forName(argsName + "$Builder");
                J = Class.forName(argsName.substring(0, argsName.indexOf('$'))).getMethod("createSyncCaptureListener");
                I = capture;
            }
            Constructor constructor = K.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object builder = constructor.newInstance();
            if (scale < 1.0f) {
                Method setScale = null;
                for (Class type = K; type != null && setScale == null; type = type.getSuperclass()) {
                    for (Method method : type.getDeclaredMethods()) {
                        if (method.getName().equals("setFrameScale") && method.getParameterCount() == 1) {
                            setScale = method;
                            break;
                        }
                    }
                }
                setScale.setAccessible(true);
                setScale.invoke(builder, Float.valueOf(scale));
            }
            Object listener = J.invoke(null);
            I.invoke(H, Integer.valueOf(0), K.getMethod("build").invoke(builder), listener);
            Method getBuffer = listener.getClass().getMethod("getBuffer");
            getBuffer.setAccessible(true);
            Object shot = getBuffer.invoke(listener);
            if (shot == null) {
                return null;
            }
            return (HardwareBuffer) shot.getClass().getMethod("getHardwareBuffer").invoke(shot);
        } catch (Throwable error) {
            L = true;
            j("frame", error);
            return null;
        }
    }

    // True when app is in front; also when that cannot be found out. Logs another app once. (isInFront)
    public static boolean e(String app) {
        try {
            List tasks = ((ActivityManager) F.getSystemService("activity")).getRunningTasks(1);
            ComponentName top = tasks == null || tasks.isEmpty() ? null
                    : ((ActivityManager.RunningTaskInfo) tasks.get(0)).topActivity;
            if (top == null || app.equals(top.getPackageName())) {
                return true;
            }
            if (!top.getPackageName().equals(M)) {
                M = top.getPackageName();
                j("not looking around: " + M + " is in front of " + app, null);
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    // Picture of the screen: 16 bytes little endian (width, height, 1, 0), then RGBA. Direct capture first, then the
    // screencap program, whose header has the same size. (takePicture)
    public static byte[] f() {
        try {
            try (HardwareBuffer buffer = d(1.0f)) {
                if (buffer != null) {
                    Bitmap bitmap = Bitmap.wrapHardwareBuffer(buffer, null).copy(Bitmap.Config.ARGB_8888, false);
                    int width = bitmap.getWidth();
                    int height = bitmap.getHeight();
                    byte[] out = new byte[width * height * 4 + 16];
                    ByteBuffer bytes = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
                    bytes.putInt(width).putInt(height).putInt(1).putInt(0);
                    bitmap.copyPixelsToBuffer(bytes);
                    bitmap.recycle();
                    return out;
                }
            }
        } catch (Throwable error) {
            j("picture", error);
        }
        try {
            // "Process" is java.lang.Process in this class.
            java.lang.Process program = new ProcessBuilder("screencap").start();
            byte[] out;
            int size;
            int got = 0;
            try (InputStream in = program.getInputStream()) {
                byte[] header = new byte[16];
                while (got < 16) {
                    int read = in.read(header, got, 16 - got);
                    if (read < 0) {
                        return null;
                    }
                    got += read;
                }
                ByteBuffer fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
                long total = (long) fields.getInt(0) * (long) fields.getInt(4) * 4L + 16L;
                if (fields.getInt(8) != 1 || total < 16L || total > 120000000L) {
                    return null;
                }
                size = (int) total;
                out = new byte[size];
                System.arraycopy(header, 0, out, 0, 16);
                while (got < size) {
                    int read = in.read(out, got, size - got);
                    if (read <= 0) {
                        break;
                    }
                    got += read;
                }
            }
            program.waitFor();
            return got == size ? out : null;
        } catch (Throwable error) {
            j("picture", error);
            return null;
        }
    }

    // Log line of the helper. (log)
    public static void j(String text, Throwable error) {
        Log.w("MetulasWindows", text, error);
    }

    // Start of the helper process: finds the uid of the app, opens the "bell" port 37653 on this device (which also
    // keeps a second helper from starting), says hello to the app and runs the looper. (main)
    public static void main(String[] args) {
        try {
            Looper.prepareMainLooper();
            F = r();
            G = q("activity", "android.app.IActivityManager$Stub");
            WindowServer server = new WindowServer();
            server.a = F.getPackageManager().getPackageUid("com.stormwiwormpi.metulas", 0);
            ServerSocket bell = new ServerSocket(37653, 4, InetAddress.getByName("127.0.0.1"));
            server.h();
            new Thread(new W3(bell, server, 20), "bell").start();
            System.out.println("Metulas windows are ready");
            Looper.loop();
        } catch (Throwable error) {
            j("start", error);
            System.out.println("failed: ".concat(String.valueOf(error)));
            System.exit(1);
        }
    }

    // A system service by its name and stub class. (service)
    public static Object q(String name, String stub) throws Exception {
        IBinder binder = (IBinder) Class.forName("android.os.ServiceManager")
                .getMethod("getService", String.class).invoke(null, name);
        return Class.forName(stub).getMethod("asInterface", IBinder.class).invoke(null, binder);
    }

    // Makes a context without an app: a hand-made ActivityThread marked as system thread. (systemContext)
    public static X5 r() throws Exception {
        Class type = Class.forName("android.app.ActivityThread");
        Constructor constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object thread = constructor.newInstance();
        Field current = type.getDeclaredField("sCurrentActivityThread");
        current.setAccessible(true);
        current.set(null, thread);
        Field system = type.getDeclaredField("mSystemThread");
        system.setAccessible(true);
        system.setBoolean(thread, true);
        return new X5((Context) type.getDeclaredMethod("getSystemContext").invoke(thread));
    }

    // Answer to order 14: number of pictures, the array o, then for each picture two float arrays, age in ms, bytes and
    // hardware buffer, and a line with statistics; -1 when there is nothing. (writeAround)
    public final void a(Parcel reply) {
        y around = this.k;
        float[] first = this.o;
        long now = SystemClock.uptimeMillis();
        if (around == null || first == null) {
            reply.writeInt(-1);
            return;
        }
        synchronized (around) {
            reply.writeInt(around.b.size());
            reply.writeFloatArray(first);
            int count = around.b.size();
            for (int at = 0; at < count; at++) {
                v picture = (v) around.b.get(at);
                reply.writeFloatArray(picture.b);
                reply.writeFloatArray(picture.a.f);
                reply.writeInt((int) (now - picture.c));
                reply.writeByteArray(picture.a.a);
                picture.d.writeToParcel(reply, 0);
            }
            int small = this.s;
            float smallMs = small == 0 ? 0.0f : (float) (this.u / small) / 1000.0f;
            int big = this.t;
            float bigMs = big == 0 ? 0.0f : (float) (this.v / big) / 1000.0f;
            reply.writeString(small + " small pictures, " + smallMs + " ms each, " + big + " big, " + bigMs + " ms, "
                    + around.g + " turns by stick, " + around.h + " new places");
        }
    }

    // Closes one window. (closeDisplay)
    public final void b(int display) {
        VirtualDisplay window = (VirtualDisplay) this.c.remove(Integer.valueOf(display));
        this.d.remove(Integer.valueOf(display));
        if (window != null) {
            window.release();
        }
    }

    // Stops looking around and frees the pictures. (stopAround)
    public final synchronized void c() {
        this.p = null;
        if (this.k != null) {
            synchronized (this.k) {
                this.k.a();
            }
        }
        this.k = null;
        this.n = null;
        n();
    }

    // Sends one input event to a display that this helper opened. (inject)
    public final void g(InputEvent event, int display) throws Exception {
        if (!this.c.containsKey(Integer.valueOf(display))) {
            return;
        }
        if (this.D == null) {
            Class type;
            try {
                type = Class.forName("android.hardware.input.InputManagerGlobal");
            } catch (ClassNotFoundException ignored) {
                type = Class.forName("android.hardware.input.InputManager");
            }
            Method getInstance = type.getDeclaredMethod("getInstance");
            getInstance.setAccessible(true);
            this.C = getInstance.invoke(null);
            this.D = type.getMethod("injectInputEvent", InputEvent.class, Integer.TYPE);
            this.E = InputEvent.class.getMethod("setDisplayId", Integer.TYPE);
        }
        this.E.invoke(event, Integer.valueOf(display));
        this.D.invoke(this.C, event, Integer.valueOf(0));
    }

    // Says hello to the app through its provider and gives it this binder; the app answers with its own binder.
    // The form of "call" depends on the Android version. (sayHello)
    public final void h() throws Exception {
        Binder token = new Binder();
        Object holder = G.getClass()
                .getMethod("getContentProviderExternal", String.class, Integer.TYPE, IBinder.class, String.class)
                .invoke(G, "com.stormwiwormpi.metulas.windows", Integer.valueOf(0), token, null);
        if (holder == null) {
            j("Metulas does not answer", null);
            return;
        }
        try {
            Field field = holder.getClass().getDeclaredField("provider");
            field.setAccessible(true);
            Object provider = field.get(holder);
            Bundle extras = new Bundle();
            extras.putBinder("server", this);
            extras.putInt("version", 4);
            Bundle answer;
            if (Build.VERSION.SDK_INT >= 31) {
                // r0.f() is the class AttributionSource
                answer = (Bundle) provider.getClass()
                        .getMethod("call", r0.f(), String.class, String.class, String.class, Bundle.class)
                        .invoke(provider, F.getAttributionSource(), "com.stormwiwormpi.metulas.windows", "hello", null, extras);
            } else if (Build.VERSION.SDK_INT == 30) {
                answer = (Bundle) provider.getClass()
                        .getMethod("call", String.class, String.class, String.class, String.class, String.class, Bundle.class)
                        .invoke(provider, "com.android.shell", null, "com.stormwiwormpi.metulas.windows", "hello", null, extras);
            } else {
                answer = (Bundle) provider.getClass()
                        .getMethod("call", String.class, String.class, String.class, String.class, Bundle.class)
                        .invoke(provider, "com.android.shell", "com.stormwiwormpi.metulas.windows", "hello", null, extras);
            }
            IBinder alive = answer == null ? null : answer.getBinder("alive");
            if (alive != null) {
                this.b = alive;
                alive.linkToDeath(new L5(this, 1), 0);
            }
        } finally {
            G.getClass().getMethod("removeContentProviderExternal", String.class, IBinder.class)
                    .invoke(G, "com.stormwiwormpi.metulas.windows", token);
        }
    }

    // Value 8 of array l in nanoseconds, 0 when it is missing: the time shift found by m. (shiftNanos)
    public final long i() {
        float[] values = this.l;
        if (values != null && values.length > 8) {
            return (long) (values[8] * 1.0E9);
        }
        return 0L;
    }

    // Opens an app in a new virtual display that draws into surface. Trusted display first, then with plain flags.
    // Returns the display id or -1. (openWindow)
    public final int k(Surface surface, int width, int height, int dpi, String component) throws Exception {
        int flags = Build.VERSION.SDK_INT >= 33 ? 15691 : 331;
        if (Build.VERSION.SDK_INT >= 34) {
            flags |= 16384;
        }
        Constructor constructor = DisplayManager.class.getDeclaredConstructor(Context.class);
        constructor.setAccessible(true);
        DisplayManager displays = (DisplayManager) constructor.newInstance(F);
        VirtualDisplay window;
        try {
            window = displays.createVirtualDisplay("Metulas window", width, height, dpi, surface, flags);
        } catch (SecurityException error) {
            j("trusted display", error);
            window = null;
        }
        if (window == null) {
            window = displays.createVirtualDisplay("Metulas window", width, height, dpi, surface, 331);
        }
        if (window == null) {
            return -1;
        }
        int display = window.getDisplay().getDisplayId();
        this.c.put(Integer.valueOf(display), window);
        try {
            // The keyboard shows on that display.
            Object manager = q("window", "android.view.IWindowManager$Stub");
            if (Build.VERSION.SDK_INT >= 31) {
                manager.getClass().getMethod("setDisplayImePolicy", Integer.TYPE, Integer.TYPE)
                        .invoke(manager, Integer.valueOf(display), Integer.valueOf(0));
            } else {
                manager.getClass().getMethod("setShouldShowIme", Integer.TYPE, Boolean.TYPE)
                        .invoke(manager, Integer.valueOf(display), Boolean.TRUE);
            }
        } catch (Throwable error) {
            j("keyboard", error);
        }
        try {
            Intent intent = new Intent("android.intent.action.MAIN")
                    .addCategory("android.intent.category.LAUNCHER")
                    .setComponent(ComponentName.unflattenFromString(component))
                    .addFlags(268435456); // FLAG_ACTIVITY_NEW_TASK
            Bundle options = ActivityOptions.makeBasic().setLaunchDisplayId(display).toBundle();
            int result = ((Integer) G.getClass().getMethod("startActivityAsUser",
                    Class.forName("android.app.IApplicationThread"), String.class, Intent.class, String.class,
                    IBinder.class, String.class, Integer.TYPE, Integer.TYPE, Class.forName("android.app.ProfilerInfo"),
                    Bundle.class, Integer.TYPE)
                    .invoke(G, null, "com.android.shell", intent, null, null, null, Integer.valueOf(0),
                            Integer.valueOf(0), null, options, Integer.valueOf(-2))).intValue(); // -2 = USER_CURRENT
            if (result >= 0) {
                return display;
            }
            j("start " + component + " = " + result, null);
        } catch (Throwable error) {
            j("start", error);
        }
        try {
            int code = new ProcessBuilder("am", "start", "--display", String.valueOf(display), "-n", component)
                    .start().waitFor();
            if (code == 0) {
                return display;
            }
        } catch (Throwable error) {
            j("am start", error);
        }
        b(display);
        return -1;
    }

    // Sets where to look around: app, and three arrays (calibration and view). New values start afresh. No app means
    // off; a missing array only stops the setup. Starts the "around" thread. (setAround)
    public final void l(String app, float[] p2, float[] p3, float[] p4) {
        if (app == null) {
            if (this.r != null) {
                this.q = SystemClock.uptimeMillis();
            }
            this.r = null;
            return;
        }
        synchronized (this) {
            this.o = null;
            this.r = app;
            if (!app.equals(this.n)) {
                if (this.k != null) {
                    synchronized (this.k) {
                        this.k.a();
                    }
                }
                this.k = null;
                this.n = null;
            }
            if (p2 == null || p3 == null || p4 == null || L) {
                return;
            }
            if (!app.equals(this.n) || this.k == null || !Arrays.equals(p3, this.m) || !Arrays.equals(p2, this.l)) {
                if (this.k != null) {
                    synchronized (this.k) {
                        this.k.a();
                    }
                }
                this.n = app;
                this.m = p3;
                this.l = p2;
                this.j = new u(p2);
                this.k = new y(new w(p3, p4), new W5());
            }
            p(true);
            if (this.p == null) {
                this.p = new Thread(new V5(this, 1), "around");
                this.p.start();
            }
        }
    }

    // Fits the motion sensor to the head poses of the headset. poses: groups of five {time ns, x, y, z, w}; null clears.
    // For each time shift from -40 to 80 ms it pairs turns of 140 to 250 ms, finds the fixed rotation between both
    // (largest eigenvector of Horn's matrix, 400 power steps) and the drift of the sensor, in 12 rounds.
    // Returns {x, y, z, w, drift x, y, z, error, shift in s} of the best shift, null when the error is over 0.08.
    public final float[] m(double[] poses) {
        if (poses == null) {
            this.B.clear();
            this.y = 0L;
            n();
            return null;
        }
        this.y = SystemClock.uptimeMillis();
        p(true);
        for (int at = 0; at + 4 < poses.length; at += 5) {
            double[] last = this.B.isEmpty() ? null : (double[]) this.B.get(this.B.size() - 1);
            if (last == null || poses[at] - last[0] > 3.0E7) {
                this.B.add(new double[] {poses[at], poses[at + 1], poses[at + 2], poses[at + 3], poses[at + 4]});
            }
        }
        while (!this.B.isEmpty()
                && ((double[]) this.B.get(this.B.size() - 1))[0] - ((double[]) this.B.get(0))[0] > 3.5E10) {
            this.B.remove(0);
        }

        float bestShift = 0.0f;
        float[] best = null;
        for (int shift = -40; shift <= 80; shift += 10) {
            // Pairs: {turn of the head (3), turn of the sensor (3), seconds}
            ArrayList pairs = new ArrayList();
            int at = 0;
            while (at < this.B.size()) {
                double[] from = (double[]) this.B.get(at);
                at++;
                int next = at;
                while (next < this.B.size() && ((double[]) this.B.get(next))[0] - from[0] < 1.4E8) {
                    next++;
                }
                if (next >= this.B.size()) {
                    break;
                }
                double[] to = (double[]) this.B.get(next);
                if (!(to[0] - from[0] > 2.5E8)) {
                    float[] fromTurn = {(float) from[1], (float) from[2], (float) from[3], (float) from[4]};
                    float[] back = z5.x(fromTurn);
                    float[] toTurn = {(float) to[1], (float) to[2], (float) to[3], (float) to[4]};
                    float[] head = z5.C(z5.E(back, toTurn));
                    float square = head[2] * head[2] + (head[1] * head[1] + head[0] * head[0]);
                    if (!((double) square < 4.0E-4)) {
                        float[] a1 = this.A.a((long) from[0] + shift * 1000000L);
                        float[] a2 = this.A.a((long) to[0] + shift * 1000000L);
                        if (a1 != null && a2 != null) {
                            float[] sensor = z5.C(z5.E(z5.x(a1), a2));
                            pairs.add(new float[] {head[0], head[1], head[2], sensor[0], sensor[1], sensor[2],
                                    (float) ((to[0] - from[0]) / 1.0E9)});
                        }
                    }
                }
                at = Math.max(at, next - 1);
            }

            float[] found = null;
            if (pairs.size() >= 40) {
                found = fit(pairs);
            }
            if (found != null && (best == null || found[7] < best[7])) {
                bestShift = shift / 1000.0f;
                best = found;
            }
        }
        if (best == null || best[7] > 0.08f) {
            return null;
        }
        float[] out = Arrays.copyOf(best, 9);
        out[8] = bestShift;
        return out;
    }

    // Not a method in the app: the inner part of m, split off only to avoid jumps. Returns {x, y, z, w, drift (3), error},
    // null when the turns are all around nearly one axis.
    private static float[] fit(ArrayList pairs) {
        double[] drift = new double[3];
        float[] turn = null;
        double error = 1.0;
        for (int round = 0; round < 12; round++) {
            double[][] s = new double[3][3];
            double[][] t = new double[3][3];
            int count = pairs.size();
            for (int n = 0; n < count; n++) {
                float[] pair = (float[]) pairs.get(n);
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        s[row][column] += ((double) pair[row + 3] - drift[row] * (double) pair[6]) * (double) pair[column];
                        t[row][column] += (double) (pair[row] * pair[column]); // product as float
                    }
                }
            }
            double trace = t[0][0] + t[1][1] + t[2][2];
            double spread = t[1][1] * t[2][2]
                    + (t[0][0] * t[2][2] + (t[0][0] * t[1][1] - t[0][1] * t[1][0]) - t[0][2] * t[2][0])
                    - t[1][2] * t[2][1];
            if (spread < 0.012 * trace * trace) {
                return null;
            }
            double[][] m = {
                {s[0][0] + s[1][1] + s[2][2], s[1][2] - s[2][1], s[2][0] - s[0][2], s[0][1] - s[1][0]},
                {0.0, s[0][0] - s[1][1] - s[2][2], s[0][1] + s[1][0], s[2][0] + s[0][2]},
                {0.0, 0.0, -s[0][0] + s[1][1] - s[2][2], s[1][2] + s[2][1]},
                {0.0, 0.0, 0.0, -s[0][0] - s[1][1] + s[2][2]},
            };
            double sum = 0.0;
            for (int row = 0; row < 4; row++) {
                for (int column = 0; column < 4; column++) {
                    if (column < row) {
                        m[row][column] = m[column][row];
                    }
                    sum += Math.abs(m[row][column]);
                }
            }
            double[] vector = {1.0, 0.3, 0.2, 0.1};
            for (int step = 0; step < 400; step++) {
                double[] next = new double[4];
                double square = 0.0;
                for (int row = 0; row < 4; row++) {
                    next[row] = vector[row] * sum;
                    for (int column = 0; column < 4; column++) {
                        next[row] += m[row][column] * vector[column];
                    }
                    square += next[row] * next[row];
                }
                double length = Math.sqrt(square);
                for (int row = 0; row < 4; row++) {
                    vector[row] = next[row] / length;
                }
            }
            turn = new float[] {(float) vector[1], (float) vector[2], (float) vector[3], (float) vector[0]};
            double[] rest = new double[3];
            double seconds = 0.0;
            double wrong = 0.0;
            double all = 0.0;
            for (int n = 0; n < count; n++) {
                float[] pair = (float[]) pairs.get(n);
                float[] turned = z5.Q(z5.x(turn), pair[0], pair[1], pair[2]);
                for (int axis = 0; axis < 3; axis++) {
                    rest[axis] += (double) (pair[axis + 3] - turned[axis]); // difference as float
                    wrong += Math.pow((double) pair[axis + 3] - drift[axis] * (double) pair[6] - (double) turned[axis], 2.0);
                    all += (double) (pair[axis] * pair[axis]); // product as float
                }
                seconds += (double) pair[6];
            }
            for (int axis = 0; axis < 3; axis++) {
                drift[axis] = rest[axis] / seconds;
            }
            error = Math.sqrt(wrong / all);
        }
        return new float[] {turn[0], turn[1], turn[2], turn[3], (float) drift[0], (float) drift[1], (float) drift[2], (float) error};
    }

    // Switches the motion sensor off when nobody looks around and the last poses are over 5 s old. (restSensor)
    public final synchronized void n() {
        if (this.p == null && SystemClock.uptimeMillis() - this.y > 5000L) {
            p(false);
        }
    }

    // Scrolls at a place: mouse event, action 8 (ACTION_SCROLL), vertical axis 9 with the sign turned. (scroll)
    public final void o(int display, float px, float py, float amount) throws Exception {
        long now = SystemClock.uptimeMillis();
        MotionEvent.PointerProperties finger = new MotionEvent.PointerProperties();
        finger.id = 0;
        finger.toolType = 3; // TOOL_TYPE_MOUSE
        MotionEvent.PointerCoords place = new MotionEvent.PointerCoords();
        place.x = px;
        place.y = py;
        place.setAxisValue(9, -amount);
        MotionEvent event = MotionEvent.obtain(now, now, 8, 1, new MotionEvent.PointerProperties[] {finger},
                new MotionEvent.PointerCoords[] {place}, 0, 0, 1.0f, 1.0f, 0, 0, 8194, 0); // SOURCE_MOUSE
        g(event, display);
        event.recycle();
    }

    // Orders of the app (only its uid):
    // 1 open window, 2 touch, 3 scroll, 4 key, 5 new surface, 6 close window, 7 version, 8 close all and end,
    // 9 take picture, 10 part of the picture, 11 watch an app and look around, 12 kept picture of an app,
    // 13 picture as shared memory, 14 pictures around, 15 head poses.
    public final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
        if (code < 1 || code > 15) {
            return super.onTransact(code, data, reply, flags);
        }
        if (Binder.getCallingUid() != this.a) {
            throw new SecurityException("only Metulas");
        }
        long identity = Binder.clearCallingIdentity();
        try {
            try {
                int result = 0;
                switch (code) {
                    case 1: {
                        Surface surface = (Surface) Surface.CREATOR.createFromParcel(data);
                        int width = data.readInt();
                        int height = data.readInt();
                        int dpi = data.readInt();
                        result = k(surface, width, height, dpi, data.readString());
                        break;
                    }
                    case 2: {
                        int display = data.readInt();
                        int action = data.readInt();
                        float px = data.readFloat();
                        float py = data.readFloat();
                        s(display, px, py, action);
                        break;
                    }
                    case 3: {
                        int display = data.readInt();
                        float px = data.readFloat();
                        float py = data.readFloat();
                        o(display, px, py, data.readFloat());
                        break;
                    }
                    case 4: {
                        int display = data.readInt();
                        g((InputEvent) KeyEvent.CREATOR.createFromParcel(data), display);
                        break;
                    }
                    case 5: {
                        VirtualDisplay window = (VirtualDisplay) this.c.get(Integer.valueOf(data.readInt()));
                        Surface surface = null;
                        if (data.readInt() != 0) {
                            surface = (Surface) Surface.CREATOR.createFromParcel(data);
                        }
                        if (window != null) {
                            window.setSurface(surface);
                        }
                        break;
                    }
                    case 6:
                        b(data.readInt());
                        break;
                    case 7:
                        result = 4;
                        break;
                    case 8:
                        for (Object display : this.c.keySet()) {
                            b(((Integer) display).intValue());
                        }
                        new Thread(new Z1(5)).start();
                        break;
                    case 9:
                        this.e = f();
                        this.f = SystemClock.uptimeMillis();
                        result = this.e == null ? -1 : this.e.length;
                        break;
                    case 10: {
                        byte[] picture = this.e;
                        int from = data.readInt();
                        int count = data.readInt();
                        if (reply == null) {
                            break;
                        }
                        reply.writeNoException();
                        if (picture == null || from < 0 || count < 0 || from + count > picture.length) {
                            reply.writeInt(-1);
                            return true;
                        }
                        reply.writeInt(count);
                        reply.writeByteArray(picture, from, count);
                        if (from + count == picture.length) {
                            this.e = null; // last part sent
                        }
                        return true;
                    }
                    case 11: {
                        String app = data.readString();
                        float[] first = data.createFloatArray();
                        float[] second = data.createFloatArray();
                        float[] third = data.createFloatArray();
                        t(app);
                        l(this.h, first, second, third);
                        break;
                    }
                    case 12: {
                        String app = data.readString();
                        for (int n = 0; n < 60 && this.g; n++) {
                            Thread.sleep(20L);
                        }
                        byte[] picture = this.e;
                        result = picture != null && app != null && app.equals(this.h)
                                && SystemClock.uptimeMillis() - this.f < 15000L ? picture.length : -1;
                        break;
                    }
                    case 13: {
                        byte[] picture = this.e;
                        if (reply == null) {
                            break;
                        }
                        if (picture == null) {
                            reply.writeNoException();
                            reply.writeInt(-1);
                            return true;
                        }
                        SharedMemory memory = SharedMemory.create("metulas", picture.length);
                        try {
                            ByteBuffer bytes = memory.mapReadWrite();
                            bytes.put(picture);
                            SharedMemory.unmap(bytes);
                            memory.setProtect(OsConstants.PROT_READ);
                            reply.writeNoException();
                            reply.writeInt(picture.length);
                            memory.writeToParcel(reply, 0);
                        } finally {
                            memory.close();
                        }
                        return true;
                    }
                    case 14:
                        if (reply != null) {
                            reply.writeNoException();
                            a(reply);
                        }
                        return true;
                    case 15:
                        if (reply != null) {
                            float[] fitted = m(data.createDoubleArray());
                            reply.writeNoException();
                            reply.writeFloatArray(fitted);
                        }
                        return true;
                }
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeInt(result);
                }
                return true;
            } catch (Throwable error) {
                j("order " + code, error);
                if (reply != null) {
                    reply.setDataPosition(0);
                    reply.writeNoException();
                    reply.writeInt(-1);
                }
                return true;
            }
        } finally {
            Binder.restoreCallingIdentity(identity);
        }
    }

    // Motion sensor on or off. Uses the last sensor whose type contains "hmd_imu", every 10 ms, on thread "feel". (setSensor)
    public final synchronized void p(boolean on) {
        SensorManager sensors = (SensorManager) F.getSystemService("sensor");
        if (!on) {
            if (this.x != null) {
                sensors.unregisterListener(this.x);
                this.x = null;
                this.w.quit();
                this.w = null;
            }
            return;
        }
        if (this.x != null) {
            return;
        }
        Sensor motion = null;
        for (Object item : sensors.getSensorList(-1)) {
            Sensor sensor = (Sensor) item;
            if (String.valueOf(sensor.getStringType()).contains("hmd_imu")) {
                motion = sensor;
            }
        }
        if (motion == null) {
            if (!this.z) {
                j("no motion sensor", null);
            }
            this.z = true;
            return;
        }
        this.w = new HandlerThread("feel", -4);
        this.w.start();
        this.x = new Y5(this);
        if (!sensors.registerListener(this.x, motion, 10000, new Handler(this.w.getLooper()))) {
            j("motion sensor refused", null);
            this.x = null;
            this.w.quit();
            this.w = null;
        }
    }

    // Finger on a display: action 0 down, 1 up, 2 move; pressure 0 on up. (touch)
    public final void s(int display, float px, float py, int action) throws Exception {
        long now = SystemClock.uptimeMillis();
        if (action == 0) {
            this.d.put(Integer.valueOf(display), Long.valueOf(now));
        }
        Long down = (Long) this.d.get(Integer.valueOf(display));
        MotionEvent.PointerProperties finger = new MotionEvent.PointerProperties();
        finger.id = 0;
        finger.toolType = 1; // TOOL_TYPE_FINGER
        MotionEvent.PointerCoords place = new MotionEvent.PointerCoords();
        place.x = px;
        place.y = py;
        place.pressure = action == 1 ? 0.0f : 1.0f;
        place.size = 1.0f;
        long downTime = down == null ? now : down.longValue();
        MotionEvent event = MotionEvent.obtain(downTime, now, action, 1, new MotionEvent.PointerProperties[] {finger},
                new MotionEvent.PointerCoords[] {place}, 0, 0, 1.0f, 1.0f, 0, 0, 4098, 0); // SOURCE_TOUCHSCREEN
        g(event, display);
        event.recycle();
    }

    // Sets the app to watch. Starts the "button" thread when none runs; without an app its process is ended. (watch)
    public final synchronized void t(String app) {
        if (app == null || app.isEmpty()) {
            app = null;
        }
        this.h = app;
        if (this.h == null) {
            java.lang.Process old = this.i;
            this.i = null;
            if (old != null) {
                old.destroy();
            }
            return;
        }
        if (this.i != null && this.i.isAlive()) {
            return;
        }
        new Thread(new V5(this, 0), "button").start();
    }
}
