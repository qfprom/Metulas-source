// The phone screen of a hosted VR game: full-screen window, touch controller, gamepad, buttons for Metulas.
//
// Source: classes.dex inside libmetulas_xr.so (file offset 0x1aaf8, 0x75c0 bytes), loaded by the library with InMemoryDexClassLoader.
// Checked: compiled with d8, every method gives the same DEX instructions as the original, only key() uses
// two registers the other way round (see INDEX.md).
// Methods are in the order of the original line numbers. The names of fields, constants and methods are original;
// the names of parameters and local variables are not in the DEX and were chosen here.
// Inlined constants were written back as the names of the same values (flags, key codes, pad indices).
package com.stormwiwormpi.metulas.vr;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class GameView {
    private static final String METULAS = "com.claude.metaulas";

    // Bits of nButtons
    static final int A = 1, B = 2, X = 4, Y = 8, MENU = 16, LS = 32, RS = 64;

    private static final int GLASS = 0xB814171C, EDGE = 0x2EFFFFFF, TEXT = 0xFFF2F4F7, DIM = 0xFFB8BEC8, ACCENT = 0xFF0A78F0;

    // Registered by the library (RegisterNatives)
    static native void nSurface(Surface surface);                               // null: the surface is gone
    static native void nScreen(int width, int height, int rotation, float refreshRate);
    static native void nMode(boolean gyro, boolean viewer, float[] lens);       // lens null: keep the lens values
    static native void nPause(boolean paused);
    static native void nStick(int hand, float x, float y);                      // hand 0 = left, 1 = right; y up
    static native void nAnalog(int hand, float trigger, float grip);
    static native void nButtons(int bits);
    static native void nLook(float yaw, float pitch);                           // added to the view direction, pitch stops at +-1.45
    static native void nRecenter();
    static native void nPad(boolean gamepad);                                   // last input: true = gamepad, false = touch
    static native int nMenu(int action);                                        // passed on to the menu library; 0: no menu library. home() passes 1; 3 = open OverlayActivity
    static native void nPoint(boolean on, float x, float y);                    // -1 .. 1, y up
    static native boolean nHit(float x, float y);                               // is the in-game menu under this point
    static native void nReach(int hand, float dx, float dy, float dz, float turnA, float turnB);   // added to the offset of the hand (@0014a340)
    // UNSURE: which axis turnA and turnB turn around; GameView always passes 0 for both

    private final Activity act;
    private FrameLayout root;
    private Pad pad;
    private boolean gyro = true, viewer, pads = true, hidden;
    private float[] lens = {63f, 0.14f, 0.04f, 1f, 0f, 0.55f, 0.82f};
    private volatile boolean picture, later, ended;
    private boolean menu;                       // the in-game menu is open
    private boolean resumed = true;

    // Gamepad state
    private int padBits;
    private float padT0, padT1, padG0, padG1;
    private float lookX, lookY;                 // right stick while the menu is open: turns the view

    /** Called by the native side with the activity of the game. */
    static GameView open(Activity act) {
        GameView v = new GameView(act);
        v.screen();
        act.runOnUiThread(v::build);
        return v;
    }

    private GameView(Activity act) {
        this.act = act;
        Intent in = act.getIntent();
        if (in != null) {
            try {
                gyro = in.getBooleanExtra("metulas.gyro", true);
                viewer = in.getBooleanExtra("metulas.viewer", false);
                pads = in.getBooleanExtra("metulas.pads", true);
                float[] l = in.getFloatArrayExtra("metulas.lens");
                if (l != null && l.length >= 7) lens = l;
            } catch (Throwable ignored) {
            }
        }
        nMode(gyro, viewer, lens);
    }

    private void screen() {
        try {
            Display d = act.getWindowManager().getDefaultDisplay();
            DisplayMetrics m = new DisplayMetrics();
            d.getRealMetrics(m);
            int rotation = d.getRotation();
            // A portrait size is passed on as it is, only the rotation is then taken as 1.
            nScreen(m.widthPixels, m.heightPixels, m.widthPixels >= m.heightPixels ? rotation : 1, d.getRefreshRate());
        } catch (Throwable t) {
            nScreen(1920, 1080, 1, 60f);
        }
    }

    private void build() {
        try {
            act.setRequestedOrientation(6);                                     // SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            act.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            immersive(act.getWindow().getDecorView());
        } catch (Throwable ignored) {
        }
        act.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) {
                if (a == act) {
                    resumed = true;
                    if (pad != null) pad.invalidate();
                    nPause(false);
                    immersive(act.getWindow().getDecorView());
                }
            }
            @Override public void onActivityPaused(Activity a) {
                if (a == act) {
                    resumed = false;
                    if (pad != null) pad.releaseAll();
                    nPause(true);
                }
            }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) {
                if (a == act) {
                    act.getApplication().unregisterActivityLifecycleCallbacks(this);
                    close();
                }
            }
        });
        gamepad();
        attach(0);
    }

    /** Puts an own window over the activity; waits for its window token, at most 200 times 40 ms. */
    private void attach(int tries) {
        if (root != null || act.isFinishing() || act.isDestroyed()) return;
        View decor = act.getWindow() == null ? null : act.getWindow().getDecorView();
        if (decor == null || decor.getWindowToken() == null) {
            if (tries < 200) new Handler(Looper.getMainLooper()).postDelayed(() -> attach(tries + 1), 40);
            return;
        }
        FrameLayout f = new FrameLayout(act);
        f.setBackgroundColor(0xFF000000);
        SurfaceView s = new SurfaceView(act);
        s.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override public void surfaceCreated(SurfaceHolder h) { }
            @Override public void surfaceChanged(SurfaceHolder h, int format, int width, int height) {
                float rate = 60f;
                int rotation;
                try {
                    Display d = act.getWindowManager().getDefaultDisplay();
                    rate = d.getRefreshRate();
                    rotation = d.getRotation();
                } catch (Throwable t) {
                    rotation = 1;
                }
                if (width >= height) nScreen(width, height, rotation, rate);
                nSurface(h.getSurface());
            }
            @Override public void surfaceDestroyed(SurfaceHolder h) { nSurface(null); }
        });
        pad = new Pad();
        f.addView(s, new FrameLayout.LayoutParams(-1, -1));
        f.addView(pad, new FrameLayout.LayoutParams(-1, -1));
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, PixelFormat.TRANSLUCENT);           // 0x1000388
        lp.token = decor.getWindowToken();
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        try {
            act.getWindowManager().addView(f, lp);
            root = f;
            immersive(f);
        } catch (Throwable t) {
            Log.e("MetulasVR", "window", t);                                    // no further attempt
        }
    }

    private void close() {
        if (root != null) {
            try { act.getWindowManager().removeViewImmediate(root); } catch (Throwable ignored) { }
        }
        root = null;
    }

    private static void immersive(View v) {
        v.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);                   // 0x1706
    }

    /** Native side: the game has shown its first picture. */
    void onPicture() {
        picture = true;
        if (later) {
            later = false;
            act.runOnUiThread(this::home);
        }
        if (pad != null) pad.postInvalidate();
    }

    /** Native side: the game has ended. */
    void onEnded() {
        ended = true;
        act.runOnUiThread(this::toMetulas);
    }

    /** Native side: haptics. The hand is ignored, the phone has one motor. */
    void buzz(int hand, float amplitude, long ms) {
        try {
            Vibrator v = (Vibrator) act.getSystemService("vibrator");
            if (v != null && v.hasVibrator())
                v.vibrate(VibrationEffect.createOneShot(Math.max(8L, Math.min(ms, 400L)), Math.max(1, Math.min(255, (int) (amplitude * 160f)))));
        } catch (Throwable ignored) {
        }
    }

    /** Native side: the in-game menu was opened or closed. */
    void onMenu(boolean on) {
        act.runOnUiThread(() -> { menu = on; if (pad != null) pad.releaseAll(); });
    }

    private void home() {
        int s = ended ? 0 : nMenu(1);
        if (s == 3) {
            try {
                act.startActivity(new Intent().setClassName(METULAS, "com.stormwiwormpi.metulas.OverlayActivity")
                        .putExtra("in_game_pkg", act.getPackageName())
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
                return;
            } catch (Throwable t) {
                s = 0;
            }
        }
        if (s != 0) return;
        if (!ended && !picture && !later) { later = true; return; }             // no picture yet: wait for onPicture, or for a second press
        later = false;
        toMetulas();
    }

    /** Back inside the menu: button B for 90 ms. */
    private void back() {
        padBits |= B;
        send();
        new Handler(Looper.getMainLooper()).postDelayed(() -> { padBits &= ~B; send(); }, 90);
    }

    private void toMetulas() {
        try {
            Intent i = new Intent().setClassName(METULAS, "com.stormwiwormpi.metulas.MainActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            if (!ended) i.putExtra("metulas_in_game", act.getPackageName());
            act.startActivity(i);
        } catch (Throwable t) {
            act.moveTaskToBack(true);
        }
    }

    /** Takes keys and sticks away from the game: a proxy in front of the window callback of its activity. */
    private void gamepad() {
        Window w = act.getWindow();
        Window.Callback before = w.getCallback();
        if (before == null) return;
        InvocationHandler h = new InvocationHandler() {
            @Override public Object invoke(Object proxy, Method m, Object[] a) throws Throwable {
                if (a != null && a.length == 1) {
                    if (a[0] instanceof KeyEvent && m.getName().equals("dispatchKeyEvent") && key((KeyEvent) a[0])) return true;
                    if (a[0] instanceof MotionEvent && m.getName().equals("dispatchGenericMotionEvent") && axes((MotionEvent) a[0])) return true;
                }
                try { return m.invoke(before, a); } catch (InvocationTargetException e) { throw e.getCause(); }
            }
        };
        w.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(), new Class[]{Window.Callback.class}, h));
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                act.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY,
                        () -> { if (menu) back(); else home(); });
            } catch (Throwable ignored) {
            }
        }
    }

    private boolean key(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK && (e.getSource() & InputDevice.SOURCE_GAMEPAD) != InputDevice.SOURCE_GAMEPAD) {
            if (!down) { if (menu) back(); else home(); }
            return true;
        }
        if (!KeyEvent.isGamepadButton(k)) return false;
        nPad(true);
        int bit = 0;                                                            // stays 0 for the analog buttons
        switch (k) {
            case KeyEvent.KEYCODE_BUTTON_A: bit = A; break;
            case KeyEvent.KEYCODE_BUTTON_B: bit = B; break;
            case KeyEvent.KEYCODE_BUTTON_X: bit = X; break;
            case KeyEvent.KEYCODE_BUTTON_Y: bit = Y; break;
            case KeyEvent.KEYCODE_BUTTON_L1: padG0 = down ? 1f : 0f; break;
            case KeyEvent.KEYCODE_BUTTON_R1: padG1 = down ? 1f : 0f; break;
            case KeyEvent.KEYCODE_BUTTON_L2: padT0 = down ? 1f : 0f; break;
            case KeyEvent.KEYCODE_BUTTON_R2: padT1 = down ? 1f : 0f; break;
            case KeyEvent.KEYCODE_BUTTON_THUMBL: bit = LS; break;
            case KeyEvent.KEYCODE_BUTTON_THUMBR: bit = RS; break;
            case KeyEvent.KEYCODE_BUTTON_START: bit = MENU; break;
            case KeyEvent.KEYCODE_BUTTON_SELECT:
            case KeyEvent.KEYCODE_BUTTON_MODE: if (!down) home(); return true;
            default: return true;
        }
        padBits = down ? padBits | bit : padBits & ~bit;
        send();
        return true;
    }

    // Keeps turning the view while the right stick is held and the menu is open.
    private final Runnable looking = new Runnable() {
        @Override public void run() {
            if (lookX == 0f && lookY == 0f || pad == null) return;
            nLook(-lookX * 0.03f, lookY * 0.022f);
            pad.postOnAnimation(this);
        }
    };

    private static float dead(float v) { return Math.abs(v) < 0.14f ? 0f : (v - Math.signum(v) * 0.14f) / 0.86f; }

    private boolean axes(MotionEvent e) {
        if ((e.getSource() & InputDevice.SOURCE_JOYSTICK) != InputDevice.SOURCE_JOYSTICK) return false;
        nStick(0, dead(e.getAxisValue(MotionEvent.AXIS_X)), -dead(e.getAxisValue(MotionEvent.AXIS_Y)));
        float x = dead(e.getAxisValue(MotionEvent.AXIS_Z)), y = -dead(e.getAxisValue(MotionEvent.AXIS_RZ));
        nStick(1, menu ? 0f : x, menu ? 0f : y);
        if (menu && lookX == 0f && lookY == 0f && (x != 0f || y != 0f) && pad != null) pad.postOnAnimation(looking);
        lookX = menu ? x : 0f;
        lookY = menu ? y : 0f;
        nPad(true);
        padT0 = Math.max(e.getAxisValue(MotionEvent.AXIS_LTRIGGER), e.getAxisValue(MotionEvent.AXIS_BRAKE));
        padT1 = Math.max(e.getAxisValue(MotionEvent.AXIS_RTRIGGER), e.getAxisValue(MotionEvent.AXIS_GAS));
        send();
        return true;
    }

    /** Gamepad and touch controller together. */
    private void send() {
        float t0 = padT0, t1 = padT1, g0 = padG0, g1 = padG1;
        int bits = padBits;
        if (pad != null) {
            t0 = Math.max(t0, pad.held(Pad.TRIG_L));
            t1 = Math.max(t1, Math.max(pad.held(Pad.TRIG_R), pad.tapping ? 1f : 0f));
            g0 = Math.max(g0, pad.held(Pad.GRIP_L));
            g1 = Math.max(g1, pad.held(Pad.GRIP_R));
            bits |= pad.bits();
        }
        nAnalog(0, t0, g0);
        nAnalog(1, t1, g1);
        nButtons(bits);
    }

    /** The touch controller and the row of buttons at the top. */
    private final class Pad extends View {
        static final int HOME = 0, BMENU = 1, TOUCH = 2, CTRL = 3, CENTER = 4, VIEWER = 5, HIDE = 6, GYRO = 7,
                TRIG_L = 8, GRIP_L = 9, TRIG_R = 10, GRIP_R = 11, BX = 12, BY = 13, BA = 14, BB = 15,
                STICK_L = 16, STICK_R = 17, HAND_L = 18, HAND_R = 19, N = 20;
        final RectF[] r = new RectF[N];
        final int[] by = new int[N];                                            // finger that holds the button, -1 none
        final float[][] knob = new float[2][2];
        final long[] stickUp = new long[2];                                     // time of the last short tap on a stick
        final boolean[] click = new boolean[2];                                 // stick pressed in (second tap within 260 ms)
        final float[][] stickAt = new float[2][2];                              // start of the finger on stick or hand, hand: last place
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        int look = -1;                                                          // finger that turns the view or points
        int handDrag = -1;                                                      // never used
        float lx, ly, downX, downY;
        long downAt;                                                            // written, never read
        long lastTouch;
        boolean moved, onMenu, tapping;                                         // tapping: right trigger through a tap
        final float dp;

        Pad() {
            super(act);
            dp = Math.min(act.getResources().getDisplayMetrics().density, 4f);
            for (int i = 0; i < N; i++) { r[i] = new RectF(); by[i] = -1; }
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        float held(int i) { return by[i] >= 0 ? 1f : 0f; }

        int bits() {
            return (by[BA] >= 0 ? A : 0) | (by[BB] >= 0 ? B : 0) | (by[BX] >= 0 ? GameView.X : 0) | (by[BY] >= 0 ? GameView.Y : 0)
                    | (by[BMENU] >= 0 ? (menu ? B : MENU) : 0) | (click[0] ? LS : 0) | (click[1] ? RS : 0);
        }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            float m = 16 * dp, b = 46 * dp, gap = 8 * dp, scale = Math.min(1f, h / (360 * dp));
            float left = Math.max(m, 0f);
            if (getRootWindowInsets() != null && getRootWindowInsets().getDisplayCutout() != null)
                left = Math.max(left, Math.max(getRootWindowInsets().getDisplayCutout().getSafeInsetLeft(),
                        getRootWindowInsets().getDisplayCutout().getSafeInsetRight()) + 4 * dp);
            r[HOME].set(left, 12 * dp, left + b, 12 * dp + b);
            r[BMENU].set(r[HOME].right + gap, 12 * dp, r[HOME].right + gap + b, 12 * dp + b);
            float mid = w / 2f, half = 118 * dp;
            r[TOUCH].set(mid - half, 12 * dp, mid, 12 * dp + b);
            r[CTRL].set(mid, 12 * dp, mid + half, 12 * dp + b);
            float right = w - left, x = right;
            for (int i : new int[]{HIDE, VIEWER, GYRO, CENTER}) { r[i].set(x - b, 12 * dp, x, 12 * dp + b); x -= b + gap; }

            float d = 126 * dp * scale, bottom = h - m;
            r[STICK_L].set(left, bottom - d, left + d, bottom);
            r[STICK_R].set(right - d, bottom - d, right, bottom);
            float y = bottom - d - gap - 50 * dp;
            r[TRIG_L].set(left, y, left + 104 * dp, y + 50 * dp);
            r[GRIP_L].set(left + 112 * dp, y, left + 180 * dp, y + 50 * dp);
            r[TRIG_R].set(right - 104 * dp, y, right, y + 50 * dp);
            r[GRIP_R].set(right - 180 * dp, y, right - 112 * dp, y + 50 * dp);
            float a = left + d + 10 * dp, k = 50 * dp;
            r[BY].set(a, bottom - k * 2 - gap, a + k, bottom - k - gap);
            r[BX].set(a, bottom - k, a + k, bottom);
            float c = right - d - 10 * dp - k;
            r[BB].set(c, bottom - k * 2 - gap, c + k, bottom - k - gap);
            r[BA].set(c, bottom - k, c + k, bottom);
            float e = left + d + 10 * dp + k + 10 * dp;
            r[HAND_L].set(e, bottom - k, e + 74 * dp, bottom);
            r[HAND_R].set(w - e - 74 * dp, bottom - k, w - e, bottom);
        }

        boolean shown(int i) {
            if (!resumed) return false;
            if (hidden || viewer) return i == HIDE && !viewer || i == VIEWER && viewer && SystemClock.uptimeMillis() - lastTouch < 3000
                    || i == HOME && viewer && SystemClock.uptimeMillis() - lastTouch < 3000;
            if (menu) return i == HOME || i == BMENU || i >= CENTER && i <= GYRO && i != HIDE;
            return i <= GYRO || pads;
        }

        private void glass(Canvas c, RectF q, float radius, int color) {
            p.setStyle(Paint.Style.FILL); p.setColor(color); c.drawRoundRect(q, radius, radius, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.2f * dp); p.setColor(EDGE); c.drawRoundRect(q, radius, radius, p); p.setStyle(Paint.Style.FILL);
        }

        private void word(Canvas c, String s, RectF q, float size, int color) {
            p.setTextSize(size * dp); p.setTextAlign(Paint.Align.CENTER); p.setColor(color);
            c.drawText(s, q.centerX(), q.centerY() - (p.ascent() + p.descent()) / 2f, p);
        }

        private void line(float w) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w * dp); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(TEXT); }

        private void icon(Canvas c, int i, RectF q) {
            float x = q.centerX(), y = q.centerY(), d = dp;
            line(2f);
            path.reset();
            switch (i) {
                case HOME:   // infinity sign
                    path.moveTo(x, y);
                    path.cubicTo(x - 4 * d, y - 7 * d, x - 11 * d, y - 7 * d, x - 11 * d, y + 1 * d);
                    path.cubicTo(x - 11 * d, y + 8 * d, x - 5 * d, y + 7 * d, x, y);
                    path.cubicTo(x + 5 * d, y - 7 * d, x + 11 * d, y - 7 * d, x + 11 * d, y + 1 * d);
                    path.cubicTo(x + 11 * d, y + 8 * d, x + 4 * d, y + 7 * d, x, y);
                    c.drawPath(path, p);
                    break;
                case BMENU:
                    if (menu) {                                                     // arrow back
                        c.drawLine(x + 3 * d, y - 7 * d, x - 4 * d, y, p);
                        c.drawLine(x - 4 * d, y, x + 3 * d, y + 7 * d, p);
                    } else for (int k = -1; k <= 1; k++) c.drawLine(x - 8 * d, y + k * 6 * d, x + 8 * d, y + k * 6 * d, p);
                    break;
                case CENTER:   // cross hairs
                    c.drawCircle(x, y, 7 * d, p);
                    for (int k = 0; k < 4; k++) {
                        float a = k == 0 ? 1 : k == 1 ? -1 : 0, b = k == 2 ? 1 : k == 3 ? -1 : 0;
                        c.drawLine(x + a * 7 * d, y + b * 7 * d, x + a * 11 * d, y + b * 11 * d, p);
                    }
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(x, y, 2 * d, p);
                    break;
                case VIEWER:   // headset
                    path.addRoundRect(x - 11 * d, y - 6 * d, x + 11 * d, y + 7 * d, 4 * d, 4 * d, Path.Direction.CW);
                    c.drawPath(path, p);
                    c.drawCircle(x - 5 * d, y, 2.4f * d, p);
                    c.drawCircle(x + 5 * d, y, 2.4f * d, p);
                    break;
                case HIDE:   // arrow up, down while hidden
                    float s = hidden ? -1 : 1;
                    c.drawLine(x - 7 * d, y + 3.5f * d * s, x, y - 3.5f * d * s, p);
                    c.drawLine(x, y - 3.5f * d * s, x + 7 * d, y + 3.5f * d * s, p);
                    break;
                case GYRO:   // tilted phone with two arcs
                    c.save();
                    c.rotate(-24, x, y);
                    c.drawRoundRect(x - 5 * d, y - 9 * d, x + 5 * d, y + 9 * d, 2 * d, 2 * d, p);
                    c.restore();
                    c.drawArc(x - 12 * d, y - 12 * d, x + 12 * d, y + 12 * d, -40, 50, false, p);
                    c.drawArc(x - 12 * d, y - 12 * d, x + 12 * d, y + 12 * d, 140, 50, false, p);
                    break;
            }
            p.setStyle(Paint.Style.FILL);
        }

        @Override protected void onDraw(Canvas c) {
            if (!picture) {                                                     // three pulsing dots until the first picture
                long t = SystemClock.uptimeMillis();
                for (int i = 0; i < 3; i++) {
                    float a = (float) (0.5 + 0.5 * Math.sin(t / 260.0 - i * 0.9));
                    p.setColor((int) (70 + 185 * a) << 24 | 0xFFFFFF);
                    c.drawCircle(getWidth() / 2f + (i - 1) * 22 * dp, getHeight() / 2f, (4 + 2 * a) * dp, p);
                }
                postInvalidateDelayed(16);
            }
            for (int i = 0; i < N; i++) {
                if (!shown(i)) continue;
                RectF q = r[i];
                boolean on = by[i] >= 0;
                if (i == TOUCH) {                                               // switch "Touch | Controller", both halves
                    glass(c, new RectF(r[TOUCH].left, q.top, r[CTRL].right, q.bottom), 23 * dp, GLASS);
                    RectF s = new RectF(pads ? r[CTRL] : r[TOUCH]);
                    s.inset(3 * dp, 3 * dp);
                    p.setColor(ACCENT);
                    c.drawRoundRect(s, 20 * dp, 20 * dp, p);
                    word(c, "Touch", r[TOUCH], 14, pads ? DIM : 0xFFFFFFFF);
                    word(c, "Controller", r[CTRL], 14, pads ? 0xFFFFFFFF : DIM);
                } else if (i == CTRL) {
                    continue;
                } else if (i == STICK_L || i == STICK_R) {
                    int s = i - STICK_L;
                    float rad = q.width() / 2f;
                    glass(c, q, rad, 0x5014171C);
                    float x = q.centerX() + knob[s][0] * rad * 0.58f, y = q.centerY() - knob[s][1] * rad * 0.58f;
                    p.setColor(click[s] ? ACCENT : on ? TEXT : 0xE0C9CDD6);
                    c.drawCircle(x, y, rad * 0.42f, p);
                    p.setTextSize(13 * dp);
                    p.setTextAlign(Paint.Align.CENTER);
                    p.setColor(click[s] ? 0xFFFFFFFF : 0xFF22262E);
                    c.drawText(s == 0 ? "Move" : "Turn", x, y - (p.ascent() + p.descent()) / 2f, p);
                } else if (i <= GYRO) {
                    glass(c, q, q.height() / 2f, i == GYRO && gyro || i == VIEWER && viewer ? ACCENT : on ? 0xE0383E48 : GLASS);
                    icon(c, i, q);
                } else {
                    String s = i == TRIG_L || i == TRIG_R ? "Trigger" : i == GRIP_L || i == GRIP_R ? "Grip"
                            : i == BX ? "X" : i == BY ? "Y" : i == BA ? "A" : i == BB ? "B" : "Hand";
                    boolean trigger = i == TRIG_L || i == TRIG_R;
                    glass(c, q, q.height() / 2f, on ? ACCENT : trigger ? 0xD00A5FC4 : GLASS);
                    word(c, s, q, 14, TEXT);
                }
            }
        }

        private int at(float x, float y) {
            float m = 6 * dp;
            for (int i = 0; i < N; i++)
                if (shown(i) && x >= r[i].left - m && x <= r[i].right + m && y >= r[i].top - m && y <= r[i].bottom + m) return i;
            return -1;
        }

        void releaseAll() {
            for (int i = 0; i < N; i++) by[i] = -1;
            look = -1;
            tapping = false;
            for (int s = 0; s < 2; s++) { knob[s][0] = knob[s][1] = 0f; click[s] = false; nStick(s, 0f, 0f); }
            nPoint(false, 0f, 0f);
            send();
            invalidate();
        }

        private void stick(int s, float x, float y) {
            RectF q = r[STICK_L + s];
            float rad = q.width() / 2f * 0.62f, a = (x - q.centerX()) / rad, b = -(y - q.centerY()) / rad, len = (float) Math.hypot(a, b);
            if (len > 1f) { a /= len; b /= len; }
            knob[s][0] = a;
            knob[s][1] = b;
            nStick(s, dead(a), dead(b));
        }

        private void point(float x, float y) { nPoint(true, x / getWidth() * 2f - 1f, 1f - y / getHeight() * 2f); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            int act = e.getActionMasked(), n = e.getActionIndex(), id = e.getPointerId(n);
            long now = SystemClock.uptimeMillis();
            lastTouch = now;
            nPad(false);
            if (viewer) postInvalidateDelayed(3050);                            // hides HOME and VIEWER again
            if (act == MotionEvent.ACTION_CANCEL) { releaseAll(); return true; }
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_POINTER_DOWN) {
                float x = e.getX(n), y = e.getY(n);
                int k = at(x, y);
                if (viewer && k < 0) { by[TRIG_R] = id; send(); invalidate(); return true; }   // viewer: the whole screen is the trigger
                if (k >= 0) {
                    by[k] = id;
                    if (k >= BMENU && k != STICK_L && k != STICK_R) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (k == STICK_L || k == STICK_R) {
                        int s = k - STICK_L;
                        click[s] = now - stickUp[s] < 260;
                        stickAt[s][0] = x;
                        stickAt[s][1] = y;
                        stick(s, x, y);
                    }
                    if (k == HAND_L || k == HAND_R) { stickAt[k - HAND_L][0] = x; stickAt[k - HAND_L][1] = y; }
                    send();
                } else if (look < 0) {
                    look = id;
                    lx = downX = x;
                    ly = downY = y;
                    downAt = now;
                    moved = false;
                    onMenu = menu && nHit(x / getWidth() * 2f - 1f, 1f - y / getHeight() * 2f);
                    if (onMenu) { point(x, y); tapping = false; postDelayed(grab, 60); }
                    else if (!pads && !menu) { point(x, y); tapping = false; postDelayed(hold, 160); }
                }
                invalidate();
            } else if (act == MotionEvent.ACTION_MOVE) {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    int f = e.getPointerId(i);
                    float x = e.getX(i), y = e.getY(i);
                    for (int s = 0; s < 2; s++) {
                        if (by[STICK_L + s] == f) stick(s, x, y);
                        if (by[HAND_L + s] == f) {
                            float[] l = stickAt[s];
                            float a = (x - l[0]) / (260 * dp), b = -(y - l[1]) / (260 * dp);
                            l[0] = x;
                            l[1] = y;
                            nReach(s, a * 0.8f, b * 0.8f, b * 0.5f, 0f, 0f);
                        }
                    }
                    if (f == look) {
                        if (onMenu) { point(x, y); continue; }
                        if (!moved && Math.hypot(x - downX, y - downY) > 9 * dp) {
                            moved = true;
                            lx = x;
                            ly = y;
                            if (!tapping && !pads) { removeCallbacks(hold); nPoint(false, 0f, 0f); }
                        }
                        if (tapping) point(x, y);
                        else if (moved) { float k = 1.35f / getHeight(); nLook((x - lx) * k, (y - ly) * k); }
                        lx = x;
                        ly = y;
                    }
                }
                invalidate();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_POINTER_UP) {
                float x = e.getX(n), y = e.getY(n);
                for (int i = 0; i < N; i++) {
                    if (by[i] == id) {
                        by[i] = -1;
                        if (i == STICK_L || i == STICK_R) {
                            int s = i - STICK_L;
                            knob[s][0] = knob[s][1] = 0f;
                            nStick(s, 0f, 0f);
                            if (!click[s] && Math.hypot(x - stickAt[s][0], y - stickAt[s][1]) < 12 * dp) stickUp[s] = now;
                            click[s] = false;
                        } else if (i <= GYRO && i != BMENU && at(x, y) == i) press(i);
                    }
                }
                if (id == look) {
                    look = -1;
                    removeCallbacks(hold);
                    removeCallbacks(grab);
                    if (tapping) {
                        tapping = false;
                        postDelayed(() -> { if (look < 0) nPoint(false, 0f, 0f); }, 120);
                    } else if (onMenu || !moved && !pads && !menu) {            // short tap: trigger for 110 ms
                        tapping = true;
                        send();
                        postDelayed(() -> { tapping = false; send(); postDelayed(() -> { if (look < 0) nPoint(false, 0f, 0f); }, 120); }, 110);
                    }
                }
                send();
                invalidate();
            }
            return true;
        }

        private final Runnable grab = () -> { if (look >= 0 && onMenu) { tapping = true; send(); } };
        private final Runnable hold = () -> { if (look >= 0 && !moved && !pads) { tapping = true; send(); } };

        private void press(int i) {
            switch (i) {
                case HOME: home(); break;
                case TOUCH: pads = false; releaseAll(); break;
                case CTRL: pads = true; releaseAll(); break;
                case CENTER: nRecenter(); break;
                case VIEWER: viewer = !viewer; releaseAll(); nMode(gyro, viewer, lens); nRecenter(); break;
                case HIDE: hidden = !hidden; releaseAll(); break;
                case GYRO: gyro = !gyro; nMode(gyro, viewer, null); nRecenter(); break;
            }
            invalidate();
        }
    }
}
