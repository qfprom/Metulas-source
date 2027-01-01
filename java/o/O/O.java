package o;

import android.animation.ValueAnimator;
import android.app.PendingIntent;
import android.app.Presentation;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInstaller;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import com.stormwiwormpi.metulas.ApkProvider;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.OverlayActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;

// Collected lambdas with two objects, from many parts of the app.
public final class O implements Runnable {
    public final int a;    // synthetic: which lambda
    public final Object b; // synthetic
    public final Object c; // synthetic

    public O(Object b, Object c, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Runs lambda a. (run)
    public final void run() {
        switch (this.a) {
            case 0: { // browser: run a script in a page
                c0 tab = (c0) this.b;
                if (tab != null && tab.a != null) {
                    tab.a.evaluateJavascript(((StringBuilder) this.c).toString(), null);
                }
                return;
            }
            case 1: { // browser: load an address
                e0 client = (e0) this.b;
                if (client.a.a != null) {
                    client.a.a.loadUrl((String) this.c);
                }
                return;
            }
            case 2: { // Bluetooth input: no LE object yet in state 4, so remember "bt_le" and start LE
                k0 bluetooth = (k0) this.b;
                BluetoothManager manager = (BluetoothManager) this.c;
                if (bluetooth.a == 4 && bluetooth.m == null) {
                    bluetooth.i();
                    bluetooth.d.edit().putBoolean("bt_le", true).apply();
                    bluetooth.h(4);
                    bluetooth.g(manager);
                }
                return;
            }
            case 3: { // desktop: bring a window to the front
                T0 desk = (T0) this.b;
                desk.a.Y0.g("sv_select.ogg");
                desk.C((S0) this.c);
                desk.F();
                desk.i();
                return;
            }
            case 4: { // desktop: start an app from the start menu
                T0 desk = (T0) this.b;
                desk.e = 0;
                J4 shell = desk.a;
                if (shell.D3) { // field D3
                    shell.E0();
                }
                shell.Y0.g("v57_app_launch");
                shell.F4((s) this.c, false);
                return;
            }
            case 5: { // desktop: one key of the Bluetooth keyboard, values 1 and 2 of its row
                T0 desk = (T0) this.b;
                Object[] key = (Object[]) this.c;
                desk.b.b(((Integer) key[1]).intValue(), ((Integer) key[2]).intValue());
                return;
            }
            case 6: { // desktop icon: a text is a built-in window, otherwise an app
                T0 desk = (T0) this.b;
                J4 shell = desk.a;
                if (this.c instanceof String) {
                    shell.Y0.g("sv_select.ogg");
                    desk.z((String) this.c);
                } else {
                    shell.Y0.g("v57_app_launch");
                    shell.F4((s) this.c, false);
                }
                return;
            }
            case 7:
                ((f0) this.b).h((String) this.c);
                return;
            case 8: { // terminal: reads the output of a command line by line
                T0 desk = (T0) this.b;
                java.lang.Process process = (java.lang.Process) this.c;
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String held = null; // an empty line is held back; the one before "__metulas_dir__" is not shown
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("__metulas_dir__")) {
                            desk.w(new L0(desk, line, 1));
                            held = null;
                            continue;
                        }
                        if (held != null) {
                            desk.w(new L0(desk, held, 2));
                        }
                        held = line.isEmpty() ? "" : null;
                        if (!line.isEmpty()) {
                            desk.w(new L0(desk, line, 3));
                        }
                    }
                } catch (Exception ignored) {
                }
                desk.x0 = null;
                desk.i();
                return;
            }
            case 9: { // GPU layers: PC picture starts
                n1 layers = (n1) this.b;
                D ready = (D) this.c;
                layers.a();
                if ("live:pc".equals(layers.l)) {
                    layers.J = ready;
                    layers.K = true;
                }
                return;
            }
            case 10: { // GPU layers: end
                n1 layers = (n1) this.b;
                layers.a();
                Surface surface = (Surface) this.c;
                if (surface != null) {
                    surface.release();
                }
                layers.a.getLooper().quitSafely();
                return;
            }
            case 11: { // GPU layers: loads the spinner sheet (C 15 columns or rows, D 12)
                n1 layers = (n1) this.b;
                Context context = (Context) this.c;
                layers.getClass();
                try {
                    byte[] file = z5.K(context, "steamvr/steam_spinner_sheet.png");
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inScaled = false;
                    Bitmap sheet = BitmapFactory.decodeByteArray(file, 0, file.length, options);
                    ByteBuffer pixels = ByteBuffer.allocateDirect(sheet.getWidth() * sheet.getHeight() * 4)
                            .order(ByteOrder.nativeOrder());
                    sheet.copyPixelsToBuffer(pixels);
                    layers.A = sheet.getWidth();
                    layers.B = sheet.getHeight();
                    layers.C = 15;
                    layers.D = 12;
                    sheet.recycle();
                    if (!layers.F) {
                        layers.z = pixels;
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            case 12: // dialog: back sound, then the action k of the dialog
                ((s1) this.b).a.Y0.g("sfx_back.ogg");
                ((q1) this.c).k.run();
                return;
            case 13: // dialog: back sound, then an action
                ((s1) this.b).a.Y0.g("sfx_back.ogg");
                ((Runnable) this.c).run();
                return;
            case 14: { // phone: camera picture in the HUD
                MainActivity activity = (MainActivity) this.b;
                if (activity.L != null && activity.i && activity.f) {
                    activity.L.n.setImageBitmap((Bitmap) this.c); // J2 field n, an ImageView
                    activity.L.n.invalidate();
                }
                return;
            }
            case 15: { // web window: key
                U1 screen = (U1) this.b;
                if (screen.h != null) {
                    screen.h.getWindow().getDecorView().dispatchKeyEvent((KeyEvent) this.c);
                }
                return;
            }
            case 16: { // web window: makes the presentation on the virtual display; the function makes its view
                U1 screen = (U1) this.b;
                Function makeView = (Function) this.c;
                if (screen.o || screen.g == null || screen.g.getDisplay() == null) {
                    return;
                }
                try {
                    Presentation made = new Presentation(screen.c, screen.g.getDisplay());
                    screen.h = made;
                    View view = (View) makeView.apply(made.getContext());
                    if (screen.h.getWindow() != null && screen.h.getWindow().getDecorView() != null) {
                        screen.h.getWindow().getDecorView().setBackgroundColor(-16777216);
                    }
                    screen.h.setContentView(view, new ViewGroup.LayoutParams(-1, -1));
                    screen.h.show();
                } catch (Throwable ignored) {
                    screen.h = null;
                }
                return;
            }
            case 17: { // web window: WebXR surface, 2048 x 1024 at 160 dpi
                U1 screen = (U1) this.b;
                Surface surface = (Surface) this.c;
                if (screen.o) {
                    return;
                }
                try {
                    screen.g.resize(2048, 1024, 160);
                    screen.g.setSurface(surface);
                    if (screen.h != null && screen.h.getWindow() != null) {
                        screen.h.getWindow().setLayout(2048, 1024);
                        screen.h.getWindow().getDecorView().invalidate();
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            case 18: {
                OverlayActivity overlay = (OverlayActivity) this.b;
                overlay.a.p0(overlay, (String) this.c);
                return;
            }
            case 19: // runs the action only the first time
                if (((AtomicBoolean) this.b).compareAndSet(false, true)) {
                    ((I3) this.c).run();
                }
                return;
            case 20: { // phone HUD switch: slides to its new state in 140 ms
                boolean on = ((BooleanSupplier) this.c).getAsBoolean();
                I2 view = (I2) this.b;
                if (view.b == on && view.c == (on ? 1.0f : 0.0f)) {
                    return;
                }
                view.b = on;
                ValueAnimator animator = ValueAnimator.ofFloat(new float[] {view.c, on ? 1.0f : 0.0f});
                animator.setDuration(140L);
                animator.addUpdateListener(new H2(view));
                animator.start();
                return;
            }
            case 21: { // phone HUD choice: shows the new number
                int value = ((IntSupplier) this.c).getAsInt();
                ((E2) this.b).a(value);
                return;
            }
            case 22: { // receiver of o.L2: shutdown or restart seen
                L2 owner = (L2) ((t0) this.b).b;
                if (owner.b != 2) {
                    owner.c("android.intent.action.REBOOT".equals(((Intent) this.c).getAction()), false);
                }
                return;
            }
            case 23: { // setup: button of a page; kind 5 success sound, kind 4 through i5.B, otherwise the next step
                P2 setup = (P2) this.b;
                J4 shell = setup.a;
                int kind = ((O2) this.c).a;
                shell.Y0.g(kind == 5 ? "ui_success_01.ogg" : "sv_select.ogg");
                if (kind == 4) {
                    N2 next = new N2(setup, 12);
                    if (shell.x4()) {
                        next.run();
                    } else {
                        shell.i5.B(next);
                    }
                } else {
                    setup.N(setup.f + 1);
                }
                return;
            }
            case 24: { // setup: choose a menu version
                P2 setup = (P2) this.b;
                setup.getClass();
                setup.d = ((z4) this.c).a;
                setup.a.Y0.g("sv_select.ogg");
                setup.a.R4(2);
                return;
            }
            case 25: { // install an app from one or more APK files (o.d4 and others start this)
                J4 shell = (J4) this.b;
                File[] files = (File[]) this.c;
                shell.getClass();
                install(shell, files);
                return;
            }
            case 26: { // music: F1 case 0 on the player's thread
                J4 shell = (J4) this.b;
                shell.getClass();
                M1 music = (M1) this.c;
                music.a.f(new F1(music, 0));
                shell.R4(shell.N3);
                return;
            }
            case 27: // list row: value 5 is its action
                ((J4) this.b).Y0.g("sv_select.ogg");
                ((Runnable) ((Object[]) this.c)[5]).run();
                return;
            case 28: { // takes over a new map Y and redraws
                J4 shell = (J4) this.b;
                shell.Y.clear();
                shell.Y.putAll((HashMap) this.c);
                shell.R4(shell.N3);
                return;
            }
            default:
                try {
                    ((AudioManager) this.b).abandonAudioFocusRequest((AudioFocusRequest) this.c);
                } catch (Throwable ignored) {
                }
                return;
        }
    }

    // Not a method in the app: body of case 25. Writes the files into an installer session. On any error one single
    // file is given to the system installer instead; several files give a message.
    private static void install(J4 shell, File[] files) {
        PackageInstaller.Session session = null;
        try {
            PackageInstaller installer = shell.X0.getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(1); // MODE_FULL_INSTALL
            if (Build.VERSION.SDK_INT >= 31) {
                r0.h(params);
            }
            int id = installer.createSession(params);
            session = installer.openSession(id);
            byte[] buffer = new byte[65536];
            for (int n = 0; n < files.length; n++) {
                File file = files[n];
                if (file == null || !file.isFile()) {
                    continue;
                }
                try (FileInputStream in = new FileInputStream(file);
                        OutputStream out = session.openWrite("apk_" + n + ".apk", 0L, file.length())) {
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    session.fsync(out);
                }
            }
            Intent status = new Intent("com.stormwiwormpi.metulas.INSTALL_STATUS").setPackage(shell.X0.getPackageName());
            int flags = (Build.VERSION.SDK_INT >= 31 ? 33554432 : 0) | 134217728; // MUTABLE, UPDATE_CURRENT
            IntentSender sender = PendingIntent.getBroadcast(shell.X0, id, status, flags).getIntentSender();
            session.commit(sender);
            session.close();
        } catch (Throwable error) {
            if (session != null) {
                try {
                    session.abandon();
                } catch (Throwable ignored) {
                }
            }
            if (files.length == 1) {
                try {
                    shell.X0.startActivity(new Intent("android.intent.action.VIEW")
                            .setDataAndType(ApkProvider.a(files[0]), "application/vnd.android.package-archive")
                            .addFlags(268435457)); // NEW_TASK, GRANT_READ_URI_PERMISSION
                } catch (Throwable second) {
                    shell.a4 = o.a.m("Couldn't start installer: ", second.getMessage());
                }
            } else {
                shell.a4 = o.a.m("Split APK install failed: ", error.getMessage());
            }
        }
    }
}
