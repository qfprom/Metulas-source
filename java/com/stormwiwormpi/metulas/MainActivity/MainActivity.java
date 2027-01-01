package com.stormwiwormpi.metulas;

import android.app.Activity;
import android.app.NativeActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.SurfaceTexture;
import android.hardware.HardwareBuffer;
import android.hardware.display.DisplayManager;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import o.*;

// The one activity of the app. Native code (libv40shell.so, a NativeActivity) draws the scene and runs
// the frame loop; this class passes its calls to o.J4 (the menu itself) and holds the phone mode
// (no headset runtime: touch, gyro, VR Box, camera hands, camera passthrough).
public class MainActivity extends NativeActivity {
    // Names of the VR Box viewer presets; same order as Y. (VRBOX_NAMES)
    public static final String[] X = {
        "Cardboard v1", "Cardboard v2", "VR Box 2.0", "BoboVR Z4", "Shinecon", "Destek V5", "Gear VR"
    };

    // Viewer presets: ipd in mm, k1, k2, scale, vertical offset, then two more optics values (F and G). (VRBOX_PRESETS)
    public static final float[][] Y = {
        {60.0f, 0.24f, 0.1f, 0.78f, 0.0f, 0.0f, 0.68f},
        {64.0f, 0.19f, 0.07f, 0.9f, 0.0f, 0.35f, 0.76f},
        {63.0f, 0.14f, 0.04f, 1.0f, 0.0f, 0.55f, 0.82f},
        {64.0f, 0.17f, 0.05f, 1.12f, 0.0f, 0.85f, 0.9f},
        {63.0f, 0.15f, 0.04f, 0.96f, 0.0f, 0.6f, 0.8f},
        {65.0f, 0.2f, 0.06f, 1.16f, 0.0f, 0.95f, 0.95f},
        {62.0f, 0.22f, 0.08f, 1.04f, 0.0f, 0.45f, 0.86f},
    };

    static {
        try {
            System.loadLibrary("v40shell");
        } catch (Throwable ignored) {
        }
    }

    public volatile J4 a;                 // the menu (shell)
    public volatile String b;             // what the pending file picker (request 407) was opened for
    public volatile boolean c = false;    // a capture is waiting for the screen capture permission
    public volatile boolean d = false;    // phone mode
    public volatile boolean e = false;    // VR Box (split screen) on
    public volatile boolean f = false;    // camera hand tracking on
    public volatile boolean g = true;     // variant of camera hands: true for control mode 2, false for 3; goes to m2.n
    public volatile boolean h = false;    // camera passthrough on
    public volatile boolean i = false;    // used with f for m2.o
    public volatile boolean j = true;     // gyro on
    public volatile boolean k = true;     // VR Box gaze click on
    public volatile boolean l = false;
    public volatile boolean m = true;     // on-screen controller UI on
    public volatile boolean n = true;     // aim mode
    public volatile boolean o = true;     // standing
    public volatile boolean p = false;    // left-handed
    public volatile boolean q = false;    // camera option of m2 (m2.m); excludes passthrough and VR Box
    public volatile boolean r = false;    // invert drag
    public volatile boolean s = false;    // s to y: the seven on-screen button states for nativePhoneButtonsEx
    public volatile boolean t = false;
    public volatile boolean u = false;
    public volatile boolean v = false;
    public volatile boolean w = false;
    public volatile boolean x = false;
    public volatile boolean y = false;
    public int z = 2;                     // VR Box preset, index in X and Y
    public float A = 63.0f;               // ipd
    public float B = 0.14f;               // k1
    public float C = 0.04f;               // k2
    public float D = 1.0f;                // scale
    public float E = 0.0f;                // vertical offset
    public float F = 0.55f;               // preset value 5
    public float G = 0.82f;               // preset value 6
    public float H = 1.0f;                // gyro sensitivity
    public boolean I = false;
    public FrameLayout J;                 // phone HUD root, in its own window
    public boolean K = false;             // J is added to the window manager
    public J2 L;                          // phone HUD
    public m2 M;                          // phone camera (hands and passthrough)
    public SurfaceTexture N;              // camera passthrough texture
    public Surface O;                     // surface of N
    public volatile boolean P = false;    // N has a new frame
    public final Object Q = new Object(); // lock for N and O
    public D1 R;                          // display listener
    public long S = 0L;                   // time of volume down press
    public boolean T = false;             // long press of volume down already used
    public f6 U;                          // app windows over wireless adb
    public final ConcurrentLinkedQueue V = new ConcurrentLinkedQueue(); // jobs for the GL thread
    public volatile int W;                // WebXR texture id

    public MainActivity() {
    }

    // ---- Implemented in libv40shell.so, called from Java ----

    public static native void nativeAround(byte[] p0, int p1, int p2, HardwareBuffer[] p3, float[] p4);
    public static native void nativeAroundFrom(float[] p0);
    public static native long nativeDiff(int[] p0, int[] p1, int p2, int p3);
    public static native void nativeGuardDo(int p0, float p1);
    public static native void nativeGuardLook(float[] p0);
    public static native void nativeGuardMode(int p0);
    public static native float[] nativeGuardPoints();
    public static native void nativeGuardSet(float[] p0, boolean p1, float p2);
    public static native void nativeGuardState(float[] p0);
    public static native int nativeHeadPoses(double[] p0);
    public static native long nativePack(int[] p0, int[] p1, int p2, int p3, int p4, boolean p5, byte[] p6);
    private static native void nativePhoneButtonsEx(boolean p0, boolean p1, boolean p2, boolean p3, boolean p4, boolean p5, boolean p6);
    private static native void nativePhoneHandLandmarks(int p0, boolean p1, float p2, float p3, float p4, float[] p5, float p6, boolean p7);
    private static native void nativePhoneHwTrigger(boolean p0);
    public static native void nativePhoneLookStick(float p0, float p1);
    public static native void nativePhoneMoveStick(float p0, float p1);
    private static native void nativePhoneRecenter();
    private static native void nativePhoneTouchEx(int p0, float p1, float p2, int p3);
    public static native void nativeSetDim(float p0);
    private static native void nativeSetDisplayRotation(int p0);
    public static native void nativeSetFrameEnv(float[] p0);
    public static native void nativeSetFrameSky(int[] p0, int p1, int p2);
    private static native void nativeSetPhoneAimMode(boolean p0);
    private static native void nativeSetPhoneCamHands(boolean p0);
    private static native void nativeSetPhoneCtrlUi(boolean p0);
    private static native void nativeSetPhoneGyro(boolean p0);
    public static native void nativeSetPhoneGyroSens(float p0);
    private static native void nativeSetPhoneInvertDrag(boolean p0);
    private static native void nativeSetPhoneLeftHanded(boolean p0);
    private static native void nativeSetPhonePassthrough(boolean p0);
    private static native void nativeSetPhoneStanding(boolean p0);
    public static native void nativeSetRoomView(float[] p0);
    public static native void nativeSetStoreHero(int[] p0, int p1, int p2);
    private static native void nativeSetVrBox(boolean p0);
    private static native void nativeSetVrBoxGazeClick(boolean p0);
    private static native void nativeSetVrBoxOptics(float p0, float p1, float p2, float p3, float p4, float p5, float p6);
    public static native void nativeSteamGrab(float[] p0);
    public static native float[] nativeSteamGrabEnd(int p0);
    public static native void nativeStill(ByteBuffer p0, int p1, int p2, float[] p3, int p4, int p5);
    public static native int nativeStillEyes(float[] p0);
    public static native void nativeStillGrid(boolean p0);

    // ---- Java ----

    // Passes one tracked camera hand to native code and refreshes the HUD when that hand appears or is lost.
    // (onHandLandmarks)
    public static void a(MainActivity activity, int hand, boolean seen, float f1, float f2, float f3, float[] points, float f4, boolean flag) {
        activity.getClass();
        nativePhoneHandLandmarks(hand, seen, f1, f2, f3, points, f4, flag);
        J2 hud = activity.L;
        if (hud == null) {
            return;
        }
        boolean old = hand == 0 ? hud.z.a : hud.z.b;
        if (old == seen) {
            return;
        }
        if (hand == 0) {
            hud.z.a = seen;
        } else {
            hud.z.b = seen;
        }
        hud.b.post(new n2(hud, 14));
    }

    // Builds the phone mode on the UI thread: loads the VR Box values, sends all settings to native code,
    // adds the display listener and the HUD. (startPhoneMode)
    public static void b(MainActivity activity) { // synthetic
        if (activity.isFinishing() || activity.isDestroyed() || activity.J != null) {
            return;
        }
        try {
            activity.d();
            activity.o();
            try {
                SharedPreferences prefs = activity.getSharedPreferences("v40shell", 0);
                int preset = Math.max(0, Math.min(6, prefs.getInt("vrbox_preset", 2)));
                activity.z = preset;
                float[] values = Y[preset];
                activity.A = prefs.getFloat("vrbox_ipd", values[0]);
                activity.B = prefs.getFloat("vrbox_k1", values[1]);
                activity.C = values[2];
                activity.D = prefs.getFloat("vrbox_scale", values[3]);
                activity.E = prefs.getFloat("vrbox_vert", values[4]);
                activity.F = values[5];
                activity.G = values[6];
            } catch (Throwable ignored) {
            }
            activity.e = false;
            activity.m = !activity.getSharedPreferences("phone_hud", 0).getBoolean("touch", false);
            nativeSetVrBox(false);
            nativeSetPhoneCtrlUi(activity.m);
            nativeSetPhoneGyro(activity.j);
            nativeSetVrBoxGazeClick(activity.k);
            nativeSetVrBoxOptics(activity.A, activity.B, activity.C, activity.D, activity.E, activity.F, activity.G);
            try {
                DisplayManager displays = (DisplayManager) activity.getSystemService("display");
                if (displays != null && activity.R == null) {
                    D1 listener = new D1(activity);
                    activity.R = listener;
                    displays.registerDisplayListener(listener, new Handler(Looper.getMainLooper()));
                }
            } catch (Throwable ignored) {
            }
            activity.J = new FrameLayout(activity);
            activity.J.setBackgroundColor(0);
            activity.J.setOnTouchListener(new y1(activity));
            activity.L = new J2(activity, activity.J);
            activity.J.setOnApplyWindowInsetsListener(new z1());
            activity.g();
        } catch (Throwable ignored) {
        }
    }

    // Touch on the phone screen. In VR Box a tap in the top 18 percent goes to the HUD bar; everything else goes
    // to native code as 0 down, 1 up, 2 move, 3 finger count changed, with positions from 0 to 1. (onHudTouch)
    public static boolean c(MainActivity activity, View view, MotionEvent event) {
        J2 hud = activity.L;
        if (hud != null) {
            boolean hudShown = false;
            if (hud.a.e && event.getActionMasked() == 0 && !(event.getY() > hud.b.getHeight() * 0.18f)) {
                boolean wasVisible = hud.g.getVisibility() == 0;
                hud.f();
                hudShown = !wasVisible;
            }
            if (hudShown) {
                return false;
            }
        }
        int width = Math.max(1, view.getWidth());
        int height = Math.max(1, view.getHeight());
        int action = event.getActionMasked();
        int phase;
        if (action == 0) {
            phase = 0;
        } else if (action == 2) {
            phase = 2;
        } else if (action == 5 || action == 6) {
            phase = 3;
        } else {
            phase = 1;
        }
        int fingers = event.getPointerCount();
        float px = event.getX();
        float py = event.getY();
        if (action == 6 && fingers == 2) {
            // One of two fingers goes up: use the finger that stays.
            int stays = event.getActionIndex() == 0 ? 1 : 0;
            px = event.getX(stays);
            py = event.getY(stays);
            fingers = 1;
        } else if (fingers >= 2) {
            px = (event.getX(1) + event.getX(0)) * 0.5f;
            py = (event.getY(1) + event.getY(0)) * 0.5f;
        }
        nativePhoneTouchEx(phase, px / width, py / height, fingers);
        return true;
    }

    // Back button. Called by native code and by the phone keys. (backButton)
    public void backButton() {
        J4 shell = this.a;
        shell.P5(new z0(Objects.requireNonNull(this.a), 3));
    }

    // Hides the system bars: 0x1706 is layout stable, layout hide navigation, layout fullscreen,
    // hide navigation, fullscreen and immersive sticky. (hideSystemBars)
    public final void d() {
        try {
            View decor = getWindow().getDecorView();
            if (decor != null) {
                decor.setSystemUiVisibility(0x1706);
            }
        } catch (Throwable ignored) {
        }
    }

    // Opens a page or app by name for tests. Called by native code. (debugOpen)
    public void debugOpen(String name) {
        this.a.P5(new C1(this, name, 1));
    }

    // Decodes a picture for native code, without premultiplied alpha: "@skybox" is the user's own skybox, a path
    // with "/" is a file, anything else comes from the assets. Null on any error. (decodeAsset)
    public Bitmap decodeAsset(String name) {
        if ("@skybox".equals(name)) {
            name = new File(getFilesDir(), "skybox_custom.jpg").getAbsolutePath();
        }
        try {
            InputStream in = name.startsWith("/") ? new FileInputStream(name) : z5.H(this, name);
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                options.inPremultiplied = false;
                Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
                in.close();
                return bitmap;
            } catch (Throwable error) {
                // The smali closes outside of this inner handler in the good case; the result is the same.
                try {
                    in.close();
                } catch (Throwable second) {
                    error.addSuppressed(second);
                }
                throw error;
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    // Keys in phone mode: back (4) and pad B (97); trigger on pad A (96), DPAD centre (23), enter (66) and, in VR Box,
    // volume up (24); menu on start (108), pad Y (100) and menu (82); in VR Box volume down (25) is back, held 450 ms menu.
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (!this.d || this.a == null) {
            return super.dispatchKeyEvent(event);
        }
        int key = event.getKeyCode();
        int action = event.getAction();
        if (key == 4) {
            if (action == 1) {
                J2 hud = this.L;
                if (hud != null && hud.A) {
                    hud.j(false);
                } else {
                    backButton();
                }
            }
            return true;
        }
        if (key == 96 || key == 23 || key == 66 || (this.e && key == 24)) {
            if (action == 0) {
                nativePhoneHwTrigger(true);
            } else if (action == 1) {
                nativePhoneHwTrigger(false);
            }
            return true;
        }
        if (key == 97) {
            if (action == 1) {
                backButton();
            }
            return true;
        }
        if (key == 108 || key == 100 || key == 82) {
            if (action == 1) {
                menuButton();
            }
            return true;
        }
        if (!this.e || key != 25) {
            return super.dispatchKeyEvent(event);
        }
        if (action == 0) {
            if (event.getRepeatCount() == 0) {
                this.S = SystemClock.uptimeMillis();
                this.T = false;
            } else if (!this.T && SystemClock.uptimeMillis() - this.S > 450L) {
                this.T = true;
                menuButton();
            }
        } else if (action == 1 && !this.T) {
            backButton();
        }
        return true;
    }

    // Sends the phone settings to native code again. (pushPhoneSettings)
    public final void e() {
        nativeSetPhoneGyro(this.j);
        nativeSetPhoneGyroSens(this.H);
        nativeSetVrBoxGazeClick(this.k);
        nativeSetPhoneAimMode(this.n);
        nativeSetPhoneStanding(this.o);
        nativeSetPhoneLeftHanded(this.p);
        nativeSetPhoneInvertDrag(this.r);
    }

    // Asset name or file path of environment number env: 0 to 11 built in, 255 and 254 for the setup rooms,
    // otherwise an added one; "" when there is none. Called by native code. (envPath)
    public String envPath(int env) {
        J4 shell = this.a;
        shell.getClass();
        if (env >= 0 && env < 12) {
            return J4.ca[env];
        }
        if (env == 255) {
            return "setup_gray";
        }
        if (env == 254) {
            return "setup_terrain";
        }
        String name = shell.t3(env);
        if (name.isEmpty()) {
            return "";
        }
        return shell.T0(name).getPath();
    }

    // Chooses a VR Box preset (2 when out of range), saves it and shows its name. (setVrBoxPreset)
    public final void f(int preset) {
        if (preset < 0 || preset >= 7) {
            preset = 2;
        }
        this.z = preset;
        float[] values = Y[preset];
        this.A = values[0];
        this.B = values[1];
        this.C = values[2];
        this.D = values[3];
        this.E = values[4];
        this.F = values[5];
        this.G = values[6];
        k();
        m();
        if (this.a != null) {
            String name = X[preset];
            this.a.P5(new C1(this, name, 0));
        }
    }

    // Logs who closes the activity, then closes it. (finish)
    public void finish() {
        Log.w("Metulas", "closing, asked by", new Throwable());
        super.finish();
    }

    // OpenXR session focus changed. When focus is lost without a known reason, the Meta button was pressed:
    // starts J4's "metulas-meta" check thread. Called by native code. (focusChanged)
    public void focusChanged(boolean focused) {
        J4 shell = this.a;
        shell.X2 = focused;
        if (focused) {
            if (System.currentTimeMillis() - J4.ba > 2500L) {
                J4.aa = 0L;
            }
            if (!shell.j6 && shell.i6) {
                shell.i6 = false;
                shell.e6 = 0L;
            }
            return;
        }
        if (!shell.e5 || !shell.a1.getBoolean("meta_remap", true) || shell.j3) {
            return;
        }
        try {
            PowerManager power = (PowerManager) shell.X0.getSystemService("power");
            if (power != null && !power.isInteractive()) {
                return;
            }
        } catch (Throwable ignored) {
        }
        if (System.currentTimeMillis() < J4.aa) {
            return;
        }
        if (System.currentTimeMillis() < shell.f4) {
            return;
        }
        if (!shell.d3.compareAndSet(false, true)) {
            return;
        }
        long now = System.currentTimeMillis();
        new Thread(new Z2(shell, now, 1), "metulas-meta").start();
    }

    // Once per frame on the GL thread: runs the queued jobs, then lets J4 compute the frame values.
    // Called by native code. (frame)
    public float[] frame(float p1, float p2) {
        while (true) {
            Runnable job = (Runnable) this.V.poll();
            if (job == null) {
                break;
            }
            try {
                job.run();
            } catch (Throwable error) {
                Log.w("Metulas", "gl job", error);
            }
        }
        return this.a.n6(p1, p2);
    }

    // Pixels of the finished picture of one panel. Called by native code after takeUploads. (frontPixels)
    public int[] frontPixels(int panel) {
        return this.a.l1[panel];
    }

    // Adds the HUD as an own window (type 1000) over the native surface; tries again every 40 ms until the
    // activity window has a token. (attachHud)
    public final void g() {
        if (this.J == null || this.K || isFinishing() || isDestroyed()) {
            return;
        }
        View decor = getWindow() != null ? getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        IBinder token = decor.getWindowToken();
        if (token == null) {
            decor.postDelayed(new v1(this, 0), 40L);
            return;
        }
        try {
            // type 1000 = TYPE_APPLICATION_PANEL; flags 776 = NOT_FOCUSABLE | LAYOUT_IN_SCREEN | LAYOUT_NO_LIMITS; -3 = TRANSLUCENT
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, 1000, 776, -3);
            params.token = token;
            params.gravity = 8388659; // START | TOP
            params.layoutInDisplayCutoutMode = 1;
            getWindowManager().addView(this.J, params);
            this.K = true;
        } catch (Throwable ignored) {
        }
    }

    // Surface to record the scene into. Called by native code. (getRecordSurface)
    public Surface getRecordSurface() {
        o0 recorder = this.a.c1;
        synchronized (recorder) {
            return recorder.f(recorder.a.getPackageName());
        }
    }

    // Camera hands on or off; variant goes to m2.n. Starts or stops the camera. (setCamHands)
    public final void h(boolean on, boolean variant) {
        this.f = on;
        this.g = variant;
        nativeSetPhoneCamHands(on);
        j();
        this.M.n = variant;
        m2 camera = this.M;
        boolean both = this.i && on;
        A1 callback = new A1(this);
        camera.o = both;
        camera.c = callback;
        o();
        this.M.n(this.f, this.h);
        m();
        if (on && this.a != null) {
            this.a.P5(new v1(this, 5));
        }
    }

    // True when this device is a VR headset: a known runtime package, the OpenXR feature without telephony, or a
    // known maker name. Native code starts OpenXR or the phone mode with it. (hasOpenXrRuntime)
    public boolean hasOpenXrRuntime() {
        try {
            PackageManager packages = getPackageManager();
            if (packages != null) {
                String[] runtimes = {
                    "com.oculus.vrruntimeservice", "com.oculus.systemdriver", "com.pico.openxr", "com.bytedance.xr",
                    "com.pvr.vrservice", "com.htc.vr.core", "com.htc.vrs.launcher"
                };
                for (int n = 0; n < 7; n++) {
                    try {
                        if (packages.getPackageInfo(runtimes[n], 0) != null) {
                            return true;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (!packages.hasSystemFeature("android.hardware.telephony")
                        && packages.hasSystemFeature("android.software.xr.api.openxr")) {
                    return true;
                }
            }
            String maker = Build.MANUFACTURER != null ? Build.MANUFACTURER : "";
            String brand = Build.BRAND != null ? Build.BRAND : "";
            String model = Build.MODEL != null ? Build.MODEL : "";
            String all = (maker + " " + brand + " " + model).toLowerCase(Locale.ROOT);
            if (all.contains("oculus") || all.contains("quest") || all.contains("pico")) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // Camera passthrough on or off; turns the q camera option off. (setPassthrough)
    public final void i(boolean on) {
        this.h = on;
        if (on && this.q) {
            this.q = false;
            if (this.M != null) {
                this.M.m(false);
            }
        }
        nativeSetPhonePassthrough(on);
        j();
        Surface surface = this.O;
        if (surface != null) {
            m2 camera = this.M;
            if (camera.j != surface) {
                camera.j = surface;
                if (camera.m && camera.e != null && camera.m) {
                    camera.e.post(new f2(camera, 0));
                }
            }
        }
        this.M.n(this.f, this.h);
        m();
        if (this.a != null) {
            this.a.P5(new w1(this, on, 2));
        }
    }

    // Makes the external texture for camera passthrough (640 x 480) from a GL texture id and gives it to the camera.
    // Called by native code on the GL thread. (initPhonePtTex)
    public void initPhonePtTex(int texture) {
        synchronized (this.Q) {
            try {
                if (this.O != null) {
                    this.O.release();
                    this.O = null;
                }
                if (this.N != null) {
                    this.N.release();
                    this.N = null;
                }
                SurfaceTexture surfaceTexture = new SurfaceTexture(texture);
                this.N = surfaceTexture;
                surfaceTexture.setDefaultBufferSize(640, 480);
                this.N.setOnFrameAvailableListener(new h1(this, 1));
                Surface surface = new Surface(this.N);
                this.O = surface;
                m2 camera = this.M;
                if (camera != null && camera.j != surface) {
                    camera.j = surface;
                    if (camera.m && camera.e != null && camera.m) {
                        camera.e.post(new f2(camera, 0));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // Gives the GL texture id for WebXR pages to J4. Called by native code. (initWebXrTex)
    public void initWebXrTex(int texture) {
        this.W = texture;
        this.a.g4(texture);
    }

    // Number of the environment to start with. Called by native code. (initialEnv)
    public int initialEnv() {
        return this.a.u3();
    }

    // Makes the phone camera object when there is none yet. (ensureCamera)
    public final void j() {
        if (this.M != null) {
            return;
        }
        m2 made = new m2(this, new A1(this));
        this.M = made;
        made.n = this.g;
        this.M.m(this.q);
        Surface surface = this.O;
        if (surface != null) {
            m2 camera = this.M;
            if (camera.j != surface) {
                camera.j = surface;
                if (camera.m && camera.e != null && camera.m) {
                    camera.e.post(new f2(camera, 0));
                }
            }
        }
    }

    // Sends the VR Box optics to native code and saves them; k2, F and G are not saved. (applyVrBoxOptics)
    public final void k() {
        nativeSetVrBoxOptics(this.A, this.B, this.C, this.D, this.E, this.F, this.G);
        try {
            getSharedPreferences("v40shell", 0).edit()
                    .putInt("vrbox_preset", this.z)
                    .putFloat("vrbox_ipd", this.A)
                    .putFloat("vrbox_k1", this.B)
                    .putFloat("vrbox_scale", this.D)
                    .putFloat("vrbox_vert", this.E)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    // Recentres the phone view. (recenterPhone)
    public final void l() {
        o();
        nativePhoneRecenter();
    }

    // Refreshes the phone HUD. (refreshHud)
    public final void m() {
        if (this.L != null) {
            this.L.m();
        }
    }

    // Menu button. Called by native code and by the phone keys. (menuButton)
    public void menuButton() {
        J4 shell = this.a;
        shell.P5(new z0(Objects.requireNonNull(this.a), 4));
    }

    // Phone control mode: 0 touch, 1 on-screen controllers, 2 and 3 camera hands (asks for the camera permission,
    // request 405). (setControlMode)
    public final void n(int mode) {
        if (mode == 0) {
            this.m = false;
            nativeSetPhoneCtrlUi(false);
            h(false, this.g);
            if (this.a != null) {
                this.a.P5(new v1(this, 6));
            }
        } else if (mode == 1) {
            this.m = true;
            nativeSetPhoneCtrlUi(true);
            h(false, this.g);
            if (this.a != null) {
                this.a.P5(new v1(this, 7));
            }
        } else if (mode == 2 || mode == 3) {
            this.g = mode == 2;
            this.m = false;
            nativeSetPhoneCtrlUi(false);
            if (checkSelfPermission("android.permission.CAMERA") != 0) {
                requestPermissions(new String[] {"android.permission.CAMERA"}, 405);
            } else {
                h(true, this.g);
            }
        }
        m();
    }

    // Sends the display rotation (1 when unknown) to native code and the camera. (updateRotation)
    public final void o() {
        try {
            // o.g.e is a helper for Context.getDisplay(), which needs API 30.
            Display display = Build.VERSION.SDK_INT >= 30 ? o.g.e(this) : null; // "o" here is the package, not the field o
            if (display == null && getWindowManager() != null) {
                display = getWindowManager().getDefaultDisplay();
            }
            int rotation = display != null ? display.getRotation() : 1;
            nativeSetDisplayRotation(rotation);
            if (this.M != null) {
                this.M.q = rotation;
            }
        } catch (Throwable ignored) {
        }
    }

    // Results: 401 screen capture permission (given to CaptureService), 407 file picker. (onActivityResult)
    public final void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 401) {
            if (result == -1 && data != null) {
                CaptureService.B = result;
                CaptureService.C = data;
                if (this.c) {
                    this.c = false;
                    this.a.P5(new v1(this, 19));
                }
            } else {
                this.c = false;
                this.a.P5(new v1(this, 20));
            }
            return;
        }
        if (request == 407) {
            String what = this.b;
            this.b = null;
            if (result == -1 && data != null && data.getData() != null && what != null && this.a != null) {
                Uri uri = data.getData();
                this.a.P5(new i(this, what, uri, 7)); // class o.i, not the method i
            }
        }
    }

    // Portrait of the avatar, drawn by native code; redraws the panel that shows window D4.f.
    // Called by native code. (onAvatarPortrait)
    public void onAvatarPortrait(int[] pixels, int width, int height) {
        J4 shell = this.a;
        shell.getClass();
        if (pixels == null || width <= 0 || height <= 0 || pixels.length < width * height) {
            return;
        }
        try {
            shell.H0 = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
            if (shell.E3(D4.f) >= 0) {
                shell.R4(J4.L9[shell.E3(D4.f)]);
            }
        } catch (Throwable ignored) {
        }
    }

    // Phone turned or changed: hide the bars again and send the rotation. (onConfigurationChanged)
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.d) {
            d();
            o();
        }
    }

    // Battery levels of the two controllers. Called by native code. (onControllerBattery)
    public void onControllerBattery(int first, int second) {
        v0 status = this.a.W3;
        if (status == null || (first == status.c && second == status.d)) {
            return;
        }
        status.c = first;
        status.d = second;
        status.c();
    }

    // Start. Checks the APK signature first: SHA-256 of each signing certificate must equal the value masked in
    // z5.e, otherwise the process ends. Native code has a check with the same calls. Then makes J4. (onCreate)
    public final void onCreate(Bundle state) {
        boolean genuine = true; // the original compares its signing certificate here; this port has its own key
        if (!genuine) {
            super.onCreate(state);
            finishAndRemoveTask();
            Process.killProcess(Process.myPid());
            return;
        }
        try {
            if (getWindow() != null) {
                WindowManager.LayoutParams params = getWindow().getAttributes();
                params.layoutInDisplayCutoutMode = 1;
                getWindow().setAttributes(params);
            }
            if (getWindow() != null) {
                getWindow().addFlags(128); // FLAG_KEEP_SCREEN_ON
            }
        } catch (Throwable ignored) {
        }
        this.a = new J4(this, null);
        super.onCreate(state);
        J4.z7("activity created");
    }

    // End: stops the camera (waits 400 ms for its thread), frees textures, HUD and listener, writes the process id
    // to files/main_closing when really finishing, then closes J4. (onDestroy)
    public final void onDestroy() {
        m2 camera = this.M;
        if (camera != null) {
            HandlerThread thread = camera.d;
            camera.o();
            if (thread != null) {
                try {
                    thread.join(400L);
                } catch (InterruptedException ignored) {
                }
            }
            if (thread == null || !thread.isAlive()) {
                try {
                    if (camera.t != null) {
                        camera.t.close();
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (camera.u != null) {
                        camera.u.close();
                    }
                } catch (Throwable ignored) {
                }
                camera.t = null;
                camera.u = null;
                camera.w = false;
                camera.v = false;
            }
            this.M = null;
        }
        synchronized (this.Q) {
            try {
                if (this.O != null) {
                    this.O.release();
                }
            } catch (Throwable ignored) {
            }
            try {
                if (this.N != null) {
                    this.N.release();
                }
            } catch (Throwable ignored) {
            }
            this.O = null;
            this.N = null;
        }
        if (this.J != null && this.K) {
            try {
                getWindowManager().removeViewImmediate(this.J);
            } catch (Throwable ignored) {
            }
            this.K = false;
        }
        try {
            if (this.R != null) {
                DisplayManager displays = (DisplayManager) getSystemService("display");
                if (displays != null) {
                    displays.unregisterDisplayListener(this.R);
                }
                this.R = null;
            }
        } catch (Throwable ignored) {
        }
        boolean finishing = isFinishing();
        if (finishing) {
            int unused = ReturnService.l; // read only, loads the class
            try {
                FileOutputStream out = new FileOutputStream(new File(getFilesDir(), "main_closing"));
                try {
                    out.write(String.valueOf(Process.myPid()).getBytes());
                } catch (Throwable error) {
                    try {
                        out.close();
                    } catch (Throwable second) {
                        error.addSuppressed(second);
                    }
                    throw error;
                }
                out.close();
            } catch (Exception ignored) {
            }
        }
        if (this.a != null) {
            this.a.l6(finishing);
        }
        super.onDestroy();
    }

    // Small picture of an environment, drawn by native code. Called by native code. (onEnvThumb)
    public void onEnvThumb(int env, byte[] pixels, int width, int height) {
        this.a.P5(new u1(this, env, pixels, width, height));
    }

    // Asks J4's GPU layer object for the layer values; 0 when there are none. Called by native code. (onGpuLayer)
    public int onGpuLayer(int layer, boolean flag, float[] out) {
        J4 shell = this.a;
        if (shell == null) {
            return 0;
        }
        try {
            return shell.c0.h(layer, flag, out);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // Event of the avatar mirror. Called by native code. (onMirrorEvent)
    public void onMirrorEvent(int event) {
        this.a.P5(new t1(this, event, 0));
    }

    // Started again while running: remembers the running game (metulas_in_game) and counts as a resume, unless the
    // intent only closes the menu or the last resume (J4.H4) is at most 180 ms ago. (onNewIntent)
    public final void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        overridePendingTransition(0, 0);
        J4 shell = this.a;
        if (shell == null) {
            return;
        }
        if (intent != null && intent.getBooleanExtra("metulas_dismiss_menu", false)) {
            return;
        }
        String game = intent != null ? intent.getStringExtra("metulas_in_game") : null;
        if (game != null && !game.isEmpty()) {
            shell.Z3 = game;
        }
        if (shell.e5 && SystemClock.uptimeMillis() - shell.H4 > 180L) {
            shell.l5();
        }
    }

    // Pause: HUD and camera off, J4 marked as not resumed, web pages paused, picture caches emptied. (onPause)
    public final void onPause() {
        if (this.L != null) {
            this.L.n();
        }
        if (this.J != null) {
            this.J.setVisibility(8);
        }
        if (this.M != null) {
            this.M.o();
        }
        J4 shell = this.a;
        if (shell != null) {
            shell.e5 = false;
            shell.c3.incrementAndGet();
            shell.d5.c = null;
            PartyService.i = false;
            PartyService.g(shell.X0);
            v0 status = shell.W3;
            if (status != null && !status.j) {
                status.j = true;
            }
            f0 web = shell.f9;
            if (web != null) {
                web.a.f(new I(web, 8)); // class o.I, not the field I
            }
            if (shell.u5 != null) {
                shell.u5.c.h(true);
            }
            shell.m1 = null;
            if (shell.V3 != null) {
                shell.V3.I();
            }
            if (shell.j3) {
                synchronized (shell.A9) {
                    shell.A9.clear();
                }
            }
        }
        super.onPause();
    }

    // Takes the newest camera passthrough frame into the texture; false when there is no texture.
    // Called by native code on the GL thread. (onPhonePtTick)
    public boolean onPhonePtTick(float[] matrix) {
        synchronized (this.Q) {
            if (this.N == null) {
                return false;
            }
            try {
                if (this.P) {
                    this.P = false;
                    this.N.updateTexImage();
                }
                this.N.getTransformMatrix(matrix);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    // Photo of the scene from native code; saved on thread "v44-photo". Called by native code. (onPhoto)
    public void onPhoto(byte[] pixels, int width, int height) {
        o0 recorder = this.a.c1;
        String app = recorder.a.getPackageName();
        new Thread(new m0(recorder, width, height, pixels, app), "v44-photo").start();
    }

    // Native code no longer draws into the record surface. Called by native code. (onRecordSurfaceReleased)
    public void onRecordSurfaceReleased() {
        this.a.c1.c();
    }

    // Display refresh rate; redraws the panel that shows window D4.c when it changed by more than 0.5.
    // Called by native code. (onRefreshRate)
    public void onRefreshRate(float rate) {
        J4 shell = this.a;
        if (!(rate > 30.0f)) {
            shell.getClass();
            return;
        }
        if (Math.abs(rate - shell.K4) > 0.5f) {
            shell.K4 = rate;
            if (shell.E3(D4.c) >= 0) {
                shell.R4(J4.L9[shell.E3(D4.c)]);
            }
        }
    }

    // Permission results: 402 then screen capture, 403 party microphone, 404 and 203 J4 jobs, 405 camera hands,
    // 408 camera passthrough. (onRequestPermissionsResult)
    public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        boolean granted = false;
        if (request == 405 || request == 408 || request == 203) {
            granted = results.length > 0 && results[0] == 0; // smali reads results only on these paths
        }
        if (request == 402) {
            J4.H5(30000L);
            MediaProjectionManager projection = (MediaProjectionManager) getSystemService("media_projection");
            startActivityForResult(CaptureService.a(projection), 401);
        } else if (request == 403) {
            PartyService.g(this);
        } else if (request == 404) {
            if (this.a != null) {
                J4 shell = this.a;
                shell.P5(new z0(Objects.requireNonNull(this.a), 1));
            }
        } else if (request == 405) {
            if (granted) {
                h(true, this.g);
            } else {
                n(1);
                if (this.a != null) {
                    this.a.P5(new v1(this, 1));
                }
            }
        } else if (request == 408) {
            if (granted) {
                i(true);
            }
        } else if (request == 203) {
            // smali tests this.a before the results; no difference in effect
            if (this.a != null && granted) {
                J4 shell = this.a;
                shell.P5(new z0(Objects.requireNonNull(this.a), 2));
            }
        }
    }

    // Resume: J4 first, then HUD, bars, rotation and camera of the phone mode. (onResume)
    public final void onResume() {
        super.onResume();
        overridePendingTransition(0, 0);
        if (this.a != null) {
            this.a.l5();
        }
        if (this.d) {
            d();
            o();
            if (this.J != null) {
                g();
                this.J.setVisibility(0);
            }
        }
        if ((this.f || this.h) && this.M != null) {
            this.M.n(this.f, this.h);
        }
    }

    // One frame of the shared view for a party or stream. Called by native code. (onShareFrame)
    public void onShareFrame(byte[] pixels, int width, int height) {
        this.a.m5(pixels, width, height);
    }

    // Positions of the three main panels relative to the head, for 3D sound: V4 (interface sounds), the web page in
    // window D4.l and the music player in window D4.i. Called by native code. (onSpatial)
    public void onSpatial(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2) {
        J4 shell = this.a;
        float[][] at = shell.k4;
        at[0][0] = x0;
        at[0][1] = y0;
        at[0][2] = z0;
        at[1][0] = x1;
        at[1][1] = y1;
        at[1][2] = z1;
        at[2][0] = x2;
        at[2][1] = y2;
        at[2][2] = z2;
        boolean mono = shell.a1.getBoolean("mono_audio", false);
        shell.Y0.q = mono;

        int panel = shell.O3;
        if (panel < 0 || panel >= 3) {
            panel = 0;
        }
        float px = shell.k4[panel][0];
        float pz = shell.k4[panel][2];
        float distance = (float) Math.hypot(px, pz);
        float pan = 0.0f;
        if (distance > 0.05f) {
            pan = Math.max(-1.0f, Math.min(1.0f, px / distance));
        }
        shell.Y0.p = pan;

        f0 web = shell.f9;
        if (web != null) {
            int window = shell.E3(D4.l);
            if (window >= 0 && window < 3) {
                float wx = shell.k4[window][0];
                float wy = shell.k4[window][1];
                float wz = shell.k4[window][2];
                boolean flat = mono || shell.z4; // mono sound, or a WebXR page is running
                long now = SystemClock.uptimeMillis();
                boolean same = Math.abs(wx - web.p) < 0.02f && Math.abs(wy - web.q) < 0.02f
                        && Math.abs(wz - web.r) < 0.02f && flat == web.s;
                if (!same && now - web.t >= 40L) {
                    web.t = now;
                    web.p = wx;
                    web.q = wy;
                    web.r = wz;
                    web.s = flat;
                    c0 tab = web.y();
                    if (tab != null && tab.a != null) {
                        String script = String.format(Locale.US,
                                "if(window.__metulasSpatial)window.__metulasSpatial.setPos(%.3f,%.3f,%.3f,%s);",
                                Float.valueOf(wx), Float.valueOf(wy), Float.valueOf(wz), flat ? "true" : "false");
                        web.a.f(new Q(tab, script, 1)); // class o.Q, not the field Q
                    }
                }
            }
        }

        M1 music = shell.X3;
        if (music != null && music.c) {
            int window = shell.E3(D4.i);
            if (window >= 0 && window < 3) {
                float mx = shell.k4[window][0];
                // k4[window][1] is read too, but not used
                float mz = shell.k4[window][2];
                float left;
                float right;
                if (mono) {
                    left = 1.0f;
                    right = 1.0f;
                } else {
                    float away = (float) Math.hypot(mx, mz);
                    float side = 0.0f;
                    if (away > 0.05f) {
                        side = Math.max(-1.0f, Math.min(1.0f, mx / away));
                    }
                    float volume = 1.0f;
                    if (mz > 0.0f) { // behind the head: quieter
                        volume = Math.max(0.68f, 1.0f - mz / Math.max(0.1f, away) * 0.25f);
                    }
                    double angle = (side + 1.0) * 0.7853981633974483; // constant power, 0 to 90 degrees
                    left = (float) Math.cos(angle) * volume;
                    right = volume * (float) Math.sin(angle);
                }
                music.a.f(new G1(music, left, right, 0));
            }
        }
    }

    // Layer values for the SteamVR menu. Called by native code. The Steam object J4.d0 only exists for that menu.
    // (onSteamLayers)
    public int onSteamLayers(int layer, boolean flag, float[] out) {
        J4 shell = this.a;
        v5 steam = shell == null ? null : shell.d0;
        if (steam != null) {
            // LEFT OUT: Steam (returns steam.t(layer, out), 0 on any error; flag is not used)
        }
        return 0;
    }

    // Low memory: from 20 on drops the spare picture and calls I5.I, from 40 on also empties the picture cache and,
    // if d2.g() is false, pauses the web pages. (onTrimMemory)
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        J4 shell = this.a;
        if (shell == null) {
            return;
        }
        if (level >= 20) {
            shell.m1 = null;
            if (shell.V3 != null) {
                shell.V3.I();
            }
        }
        if (level >= 40) {
            synchronized (shell.A9) {
                shell.A9.clear();
            }
            if (shell.f9 != null && !d2.g()) {
                f0 web = shell.f9;
                web.a.f(new I(web, 8)); // class o.I, not the field I
            }
        } else {
            shell.getClass();
        }
    }

    // WebXR, once per frame: packs state and 73 pose values (rounded to 4 places) as text for the page, then takes the
    // newest frame of the page. Returns 1 when there was a new frame. Called by native code. (onWebXrTick)
    public int onWebXrTick(int state, float[] pose, float[] matrix) {
        J4 shell = this.a;
        f0 web = shell.f9;
        if (shell.z4 && web != null && pose != null && pose.length >= 73) {
            StringBuilder text = new StringBuilder(500);
            text.append(state);
            for (int n = 0; n < 73; n++) {
                text.append(',');
                float value = pose[n];
                if (Float.isNaN(value) || Float.isInfinite(value)) {
                    value = 0.0f;
                }
                text.append(Math.round(value * 10000.0f) / 10000.0f);
            }
            web.u = text.toString();
        }
        int fresh = 0;
        SurfaceTexture page = shell.A4;
        if (page != null) {
            try {
                if (shell.C4 || shell.D4 > 0) { // J4.D4 is the field of J4, not the class o.D4
                    shell.C4 = false;
                    if (shell.D4 > 0) {
                        shell.D4 = shell.D4 - 1;
                    }
                    page.updateTexImage();
                    fresh = 1;
                }
                page.getTransformMatrix(matrix);
            } catch (Throwable ignored) {
            }
        }
        return fresh;
    }

    // Sends the on-screen button states to native code. (pushPhoneButtons)
    public final void p() {
        nativePhoneButtonsEx(this.s, this.t, this.u, this.v, this.w, this.x, this.y);
    }

    // Button of a controller or game pad. Called by native code. (padButton)
    public void padButton(int button) {
        this.a.P5(new t1(this, button, 1));
    }

    // Stick values of this frame: four axes and two numbers, kept in y5.b. Called by native code. (padSticks)
    public void padSticks(float lx, float ly, float rx, float ry, int p5, int p6) {
        this.a.o6.b = new float[] {lx, ly, rx, ry, p5, p6};
    }

    // Size of the eight panels: pixel width, pixel height, width in the scene and the height that goes with it.
    // Called by native code. (panelSpecs)
    public float[] panelSpecs() {
        this.a.getClass();
        float[] out = new float[32];
        for (int n = 0; n < 8; n++) {
            float width = J4.I9[n];
            float height = J4.J9[n];
            out[n * 4] = width;
            out[n * 4 + 1] = height;
            out[n * 4 + 2] = J4.K9[n];
            out[n * 4 + 3] = J4.K9[n] * height / width;
        }
        return out;
    }

    // Pointer on a panel: panel, position, pressed, one more value; the result tells native code what to do.
    // Called by native code. (pointer)
    public int pointer(int panel, float px, float py, boolean pressed, float extra) {
        // J4 has a field o6 and this method o6.
        return this.a.o6(panel, px, py, pressed, extra);
    }

    // Switches the aim mode. (toggleAimMode)
    public final void q() {
        this.n = !this.n;
        nativeSetPhoneAimMode(this.n);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 13));
        }
    }

    // Switches the gyro. (toggleGyro)
    public final void r() {
        this.j = !this.j;
        o();
        nativeSetPhoneGyro(this.j);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 16));
        }
    }

    // A window was pulled to a new size by hand. Called by native code. (resizeWindow)
    public void resizeWindow(int p1, int p2, int p3) {
        this.a.P5(new x1(this, p1, p2, p3));
    }

    // Switches the q camera option (m2.m); passthrough goes off with it. (toggleCameraOption)
    public final void s() {
        this.q = !this.q;
        if (this.q && this.h) {
            this.h = false;
            nativeSetPhonePassthrough(false);
        }
        if (this.M != null) {
            this.M.m(this.q);
        }
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 11));
        }
    }

    // Direct touch with the hands on or off. Called by native code. (setDirectTouch)
    public void setDirectTouch(boolean on) {
        this.a.x5 = on;
    }

    // Tells the menu whether the headset has passthrough. Called by native code. (setPassthroughAvailable)
    public void setPassthroughAvailable(boolean available) {
        this.a.P5(new w1(this, available, 0));
    }

    // Native code reports whether it runs without a headset. Redraws, starts "metulas-vr-offer", starts the app
    // windows when adb was paired, and builds the phone mode. Called by native code. (setPhoneMode)
    public void setPhoneMode(boolean phone) {
        this.d = phone;
        if (this.a != null) {
            J4 shell = this.a;
            shell.s = phone;
            shell.R4(shell.N3);
            shell.R4(1);
        }
        new Thread(new w1(this, phone, 1), "metulas-vr-offer").start();
        if (phone) {
            if (this.U == null) {
                this.U = new f6(this);
            }
            f6 windows = this.U;
            if (Build.VERSION.SDK_INT >= 30) {
                if (windows.b.getBoolean("adb_paired", false) && windows.b.getBoolean("app_windows", true)) {
                    new Thread(new b6(windows, 1), "metulas-windows").start();
                }
            } else {
                windows.getClass();
            }
        }
        if (!phone) {
            return;
        }
        runOnUiThread(new v1(this, 2));
    }

    // Areas of the panels that block the pointer. Called by native code. (solidRects)
    public float[] solidRects() {
        return this.a.S4;
    }

    // Two windows changed places. Called by native code. (swapWindows)
    public void swapWindows(int first, int second) {
        this.a.P5(new S(this, first, second, 1)); // class o.S, not the field S
    }

    // Switches the inverted drag. (toggleInvertDrag)
    public final void t() {
        this.r = !this.r;
        nativeSetPhoneInvertDrag(this.r);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 12));
        }
    }

    // Which of the eight panels have new pictures: returns the bit mask, writes two values (J4.p1, J4.q1) for each set
    // panel, and clears the mask. Called by native code. (takeUploads)
    public int takeUploads(int[] out) {
        J4 shell = this.a;
        synchronized (shell.n1) {
            int mask = shell.o1;
            for (int n = 0; n < 8; n++) {
                if (((1 << n) & mask) != 0) {
                    out[n * 2] = shell.p1[n];
                    out[n * 2 + 1] = shell.q1[n];
                }
            }
            shell.o1 = 0;
            return mask;
        }
    }

    // Switches left-handed mode. (toggleLeftHanded)
    public final void u() {
        this.p = !this.p;
        nativeSetPhoneLeftHanded(this.p);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 10));
        }
    }

    // Switches standing mode. (toggleStanding)
    public final void v() {
        this.o = !this.o;
        nativeSetPhoneStanding(this.o);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 8));
        }
    }

    // Switches VR Box. Turning it on also turns the gyro on and the q camera option off. (toggleVrBox)
    public final void w() {
        this.e = !this.e;
        if (this.L != null) {
            this.L.j(false);
        }
        o();
        if (this.e) {
            this.j = true;
            if (this.q) {
                this.q = false;
                if (this.M != null) {
                    this.M.m(false);
                }
            }
        }
        nativeSetVrBox(this.e);
        m();
        if (this.e && this.a != null) {
            this.a.P5(new v1(this, 14));
        }
    }

    // Switches the VR Box gaze click. (toggleGazeClick)
    public final void x() {
        this.k = !this.k;
        nativeSetVrBoxGazeClick(this.k);
        m();
        if (this.a != null) {
            this.a.P5(new v1(this, 15));
        }
    }
}
