package o;

import android.app.Activity;
import android.bluetooth.BluetoothManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.net.wifi.ScanResult;
import android.opengl.GLES20;
import android.util.Log;
import android.view.Surface;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.OverlayActivity;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

// Many jobs with three objects; a selects the job.
public final /* synthetic */ class i implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;
    public final /* synthetic */ Object c;
    public final /* synthetic */ Object d;

    // Stores three objects and the job.
    public /* synthetic */ i(Object first, Object second, Object third, int action) {
        this.a = action;
        this.b = first;
        this.c = second;
        this.d = third;
    }

    // Loads a store picture: b = store, c = file name without ending, d = address. Uses the saved file when
    // it has more than 512 bytes, else downloads and saves it. Suggested name: loadStoreImage.
    private final void a() {
        I5 store = (I5) this.b;
        String name = (String) this.c;
        String address = (String) this.d;
        try {
            File file = new File(store.d, name + ".jpg");
            Bitmap image = null;
            if (file.isFile() && file.length() > 512L) {
                image = I5.b(file, null, 960);
            }
            if (image == null) {
                byte[] data = I5.n(address);
                if (data != null && data.length > 512) {
                    image = I5.b(null, data, 960);
                    if (image != null) {
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(data);
                        }
                    }
                }
            }
            if (image != null) {
                synchronized (store.j) {
                    store.j.put(name, image);
                }
                store.c.run();
            }
        } catch (Throwable ignored) {
        }
        store.k.remove(name);
    }

    // Runs the job.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: { // send the app to the back; tells a waiting thread if that worked
                boolean[] moved = (boolean[]) this.c;
                Activity activity = ((t) this.b).f;
                try {
                    moved[0] = activity.moveTaskToBack(true);
                    activity.overridePendingTransition(0, 0);
                } catch (Throwable ignored) {
                }
                ((CountDownLatch) this.d).countDown();
                return;
            }
            case 1: { // browser download: progress
                f0 browser = (f0) this.b;
                ((b0) this.c).c = ((V0) this.d).h;
                browser.c.run();
                return;
            }
            case 2: { // start Bluetooth remote with a device
                k0 remotes = (k0) this.b;
                H remote = (H) this.c;
                if (remotes.m != remote) {
                    return;
                }
                try {
                    remote.h((BluetoothManager) this.d);
                } catch (Throwable e) {
                    Log.w("BtRemote", "low energy: ".concat(String.valueOf(e)));
                    remotes.i();
                    remotes.h(2);
                }
                return;
            }
            case 3: { // desktop notes: save a file through a ".saving" copy
                byte[] data = (byte[]) this.d;
                T0 desktop = (T0) this.b;
                File target = (File) this.c;
                File copy = new File(a.h(target.getPath(), ".saving")); // class o/a
                boolean saved = false;
                try {
                    try (FileOutputStream out = new FileOutputStream(copy)) {
                        out.write(data);
                    }
                    saved = copy.renameTo(target);
                } catch (Exception ignored) {
                }
                if (!saved) {
                    copy.delete();
                }
                desktop.w(new p(desktop, saved, target, 1));
                return;
            }
            case 4: { // desktop notes: show an opened file unless another one has unsaved changes
                T0 desktop = (T0) this.b;
                File current = desktop.j0;
                if (current != null && desktop.l0) {
                    desktop.a.U6(a.i("Save or close ", current.getName(), " first")); // class o/a
                } else {
                    desktop.j0 = (File) this.c;
                    desktop.k0 = new StringBuilder((String) this.d);
                    desktop.l0 = false;
                    desktop.i0 = 0;
                }
                desktop.z("notes");
                return;
            }
            case 5: { // video player: new surface, free the old one
                Surface surface = (Surface) this.c;
                n1 media = (n1) this.b;
                try {
                    if (media.b != null) {
                        media.b.setSurface(surface);
                    }
                } catch (Throwable ignored) {
                }
                Surface old = (Surface) this.d;
                if (old != null) {
                    old.release();
                }
                return;
            }
            case 6: { // the activity changed to another menu object: free what the old one (c) had on the GL thread
                MainActivity activity = (MainActivity) this.b;
                J4 old = (J4) this.c;
                J4 menu = (J4) this.d;
                n1 media = old.c0;
                if (media.G != 0) {
                    GLES20.glDeleteTextures(1, new int[]{media.G}, 0);
                }
                media.G = 0;
                if (media.u != null) {
                    media.u.release();
                }
                media.a.post(new O(media, media.t, 10));
                v5 page = old.d0;
                if (page != null) {
                    // LEFT OUT: Steam (releases the surfaces v5.l and v5.k of the page; errors are ignored)
                }
                try {
                    if (old.B4 != null) {
                        old.B4.release();
                    }
                    if (old.A4 != null) {
                        old.A4.release();
                    }
                } catch (Throwable ignored) {
                }
                menu.g4(activity.W);
                return;
            }
            case 7: { // a picture was chosen as the cover of app c
                String app = (String) this.c;
                J4 menu = ((MainActivity) this.b).a;
                Uri picture = (Uri) this.d;
                if (app != null && !app.isEmpty() && picture != null) {
                    menu.U6("Updating thumbnail\u2026");
                    new Thread(new i(menu, picture, app, 11), "metulas-thumb-pick").start();
                }
                return;
            }
            case 8:
                ((J4) this.c).p0((OverlayActivity) this.b, (String) this.d);
                return;
            case 9: { // icons for two switches of class J2
                J2 owner = (J2) this.b;
                owner.h((B2) this.c, owner.a.i);
                owner.h((B2) this.d, owner.a.h);
                return;
            }
            case 10:
                J4.L((J4) this.b, (R4) this.c, (E4) this.d);
                return;
            case 11: { // make a 512 x 288 cover for app d from picture c
                J4 menu = (J4) this.b;
                String app = (String) this.d;
                try {
                    byte[] data;
                    try (InputStream in = menu.X0.getContentResolver().openInputStream((Uri) this.c)) {
                        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                            if (in == null) {
                                throw new IllegalStateException("Cannot read image");
                            }
                            byte[] block = new byte[16384];
                            int count;
                            while ((count = in.read(block)) != -1) {
                                bytes.write(block, 0, count);
                            }
                            data = bytes.toByteArray();
                        }
                    }
                    BitmapFactory.Options size = new BitmapFactory.Options();
                    size.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(data, 0, data.length, size);
                    int sample = 1;
                    while (size.outWidth / sample > 1024 || size.outHeight / sample > 1024) {
                        sample = sample << 1;
                    }
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = sample;
                    Bitmap source = BitmapFactory.decodeByteArray(data, 0, data.length, options);
                    if (source == null) {
                        throw new IllegalStateException("Unsupported image");
                    }
                    Bitmap cover = Bitmap.createBitmap(512, 288, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(cover);
                    float width = (float) 512;
                    float height = (float) 288;
                    float ratio = width / height;
                    boolean wide = (float) source.getWidth() / (float) source.getHeight() > ratio;
                    int cropWidth = wide ? Math.round((float) source.getHeight() * ratio) : source.getWidth();
                    int cropHeight = wide ? source.getHeight() : Math.round((float) source.getWidth() / ratio);
                    int left = (source.getWidth() - cropWidth) / 2;
                    int top = (source.getHeight() - cropHeight) / 2;
                    canvas.drawBitmap(source, new Rect(left, top, cropWidth + left, cropHeight + top),
                            new RectF(0.0f, 0.0f, width, height), menu.x1);
                    if (source != cover) {
                        source.recycle();
                    }
                    try (FileOutputStream out = new FileOutputStream(menu.U0(app))) {
                        cover.compress(Bitmap.CompressFormat.PNG, 92, out);
                    }
                    synchronized (menu.r6) {
                        menu.r6.put(app, cover);
                    }
                    menu.P5(new I3(menu, 5));
                } catch (Throwable e) {
                    menu.P5(new I3(menu, 9));
                }
                return;
            }
            case 12:
                J4.G((J4) this.b, (R4) this.c, (B4) this.d);
                return;
            case 13:
                J4.v((J4) this.b, (File) this.c, (RectF) this.d);
                return;
            case 14: { // click on a wireless network; d is its security text
                J4 menu = (J4) this.b;
                ScanResult network = (ScanResult) this.c;
                menu.A6 = network.SSID;
                if (((String) this.d).equals("Open")) {
                    menu.L0(network.SSID, "");
                } else {
                    menu.v5("wifi_pass", null);
                }
                return;
            }
            case 15: { // result of a test if an app can open inside this app; c is the problem or null
                s app = (s) this.d;
                J4 menu = (J4) this.b;
                String problem = (String) this.c;
                if (problem != null) {
                    menu.Y0.g("ui_select_neg_m.ogg");
                    menu.U6(app.b + " can't open inside Metulas. " + problem);
                } else {
                    f1.d(menu.X0).edit().remove("usual:" + app.a).putBoolean("keep:" + app.a, true).apply();
                    menu.U6(app.b + " opens inside Metulas again.");
                    menu.R4(menu.N3);
                }
                return;
            }
            case 16: { // a chat message arrived: c = sender, d = text
                w4 owner = (w4) this.b;
                R4 sender = (R4) this.c;
                String text = (String) this.d;
                J4 menu = owner.a;
                boolean chatOpen = menu.E3(D4.n) >= 0 && !menu.g7 && menu.a7 == 1 && sender.a.equals(menu.z7);
                if (chatOpen && menu.d1 != null) {
                    menu.d1.N(sender.a); // mark as read
                }
                if (menu.d1 == null || !menu.d1.J(sender.a)) { // J: muted
                    if (!menu.C7()) { // C7 is true only for Steam in a game
                        menu.Y0.f(0.72f, "oc_notif_toast.wav", true);
                    }
                    if (!chatOpen) {
                        menu.a4 = "@" + sender.b + ": " + text;
                    }
                }
                menu.R4(1);
                int[] panels = J4.L9;
                for (int n = 0; n < 3; n++) {
                    menu.R4(panels[n]);
                }
                return;
            }
            case 17: { // a store download is complete: install the app or import the Home
                J4 menu = ((w4) this.b).a;
                File file = (File) this.c;
                H5 item = (H5) this.d;
                if (z5.y(file) || "Homes".equals(item.j)) {
                    menu.U6("Importing Home: " + item.b + "\u2026");
                    menu.f4(file);
                } else {
                    if (item.c != null && !item.c.isEmpty()) {
                        menu.Z0.r(item.c, item.b, true, false, item.a);
                        Bitmap image = menu.V3.l(item);
                        if (image != null && item.c != null && !item.c.isEmpty()) {
                            try {
                                try (FileOutputStream out = new FileOutputStream(new File(menu.Z0.d(), item.c.concat(".jpg")))) {
                                    image.compress(Bitmap.CompressFormat.JPEG, 92, out);
                                }
                                new File(menu.Z0.d(), item.c.concat(".none")).delete();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    menu.U6("Installing " + item.b + "\u2026");
                    menu.j4(file);
                }
                menu.R4(menu.N3);
                return;
            }
            case 18: { // send a friend request to user name c; d gets text and success
                String name = (String) this.c;
                T4 network = (T4) this.b;
                R4 account = network.q(name);
                if (account == null || account.c()) {
                    network.p0(name.toLowerCase(Locale.ROOT));
                    try {
                        Thread.sleep(600L);
                    } catch (InterruptedException ignored) {
                    }
                    account = network.q(name);
                }
                p3 result = (p3) this.d;
                if (account == null || account.c()) {
                    result.a("No account found for @".concat(name), false);
                } else if (network.H(account.a)) {
                    result.a("Unblock @" + account.b + " in Settings first", false);
                } else if (account.i) {
                    result.a("Already friends with @" + account.b, true);
                } else if (account.j) {
                    network.b(account);
                    result.a("You and @" + account.b + " are now friends", true);
                } else {
                    network.h0(account);
                    result.a("Friend request sent to @" + account.b, true);
                }
                return;
            }
            case 19: { // change the own user name to c; d gets text and success
                T4 network = (T4) this.b;
                String name = (String) this.c;
                p3 result = (p3) this.d;
                network.p0(name.toLowerCase(Locale.ROOT));
                try {
                    Thread.sleep(320L);
                } catch (InterruptedException ignored) {
                }
                String problem = network.C0(name);
                if (problem != null) {
                    result.a(problem, false);
                    return;
                }
                String oldName = network.P().toLowerCase(Locale.ROOT);
                if (!oldName.isEmpty() && network.d.equals(network.m.get(oldName))) {
                    network.m.remove(oldName);
                }
                network.m.put(name.toLowerCase(Locale.ROOT), network.d);
                network.b.edit().putString("profile_name", name).putBoolean("guest_mode", false).apply();
                network.i();
                network.U();
                network.w0();
                result.a("Username set to @".concat(name), true);
                return;
            }
            case 20:
                // LEFT OUT: Steam (loads the picture "/bg/<name>.jpg" or ".png" as sky, MainActivity.nativeSetFrameSky)
                return;
            case 21:
                // LEFT OUT: Steam (applies one changed setting of the SteamVR settings page, class l5)
                return;
            case 22:
                // LEFT OUT: Steam (runs script c in the page v5.s with callback w5 d)
                return;
            case 23: { // store download: text and percent
                I5 store = (I5) this.b;
                H5 item = (H5) this.c;
                V0 download = (V0) this.d;
                item.z = Math.min(99, download.b());
                item.A = download.i > 0L
                        ? a.g("Downloading\u2026 ", item.z, "%") // class o/a
                        : String.format(Locale.US, "Downloading\u2026 %.1f MB", new Object[]{Float.valueOf((float) download.h / 1048576.0f)});
                store.c.run();
                return;
            }
            case 24:
                a();
                return;
            default:
                ((I5) this.b).c((H5) this.c, (w4) this.d);
                return;
        }
    }
}
