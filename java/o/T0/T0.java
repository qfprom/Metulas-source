package o;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Environment;
import android.os.SystemClock;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.webkit.MimeTypeMap;
import com.stormwiwormpi.metulas.ApkProvider;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONObject;

// Desktop page: a small desktop on the headset (windows, files, notes, browser, calculator, terminal) and the PC screen shared by the PC browser. Suggested name: DesktopPage.
public final class T0 {
    public static final O0 A0; // empty drag handler
    public static final Object[][] B0; // key list: label, modifier bits (1 ctrl, 2 shift, 4 alt, 8 win), Windows key code
    public static final String[] C0; // desktop app ids
    public static final String[] D0; // desktop app names
    public static final File E0; // shared storage folder
    public static final Paint z0; // paint that clears to transparent
    public long A;
    public long B;
    public long C;
    public int D;
    public long E; // time of the last hint about mouse and keyboard
    public long F; // last time that the PC share was in use
    public long G; // last Bluetooth permission check
    public boolean H; // spinner was drawn, so draw again
    public final ArrayList I; // open windows (o.S0), the front one is last
    public float J; // desktop width
    public float K; // desktop height
    public S0 L; // window that is being dragged or resized
    public float M;
    public float N;
    public RectF O;
    public RectF P; // snap preview area
    public final StringBuilder Q; // start menu search text
    public float R; // start menu scroll
    public float S; // start menu scroll limit
    public File T; // current folder
    public File U; // selected file
    public File V; // file on the clipboard
    public boolean W; // clipboard is a move (Cut), false = copy
    public boolean X; // delete question is open
    public boolean Y; // name field is open
    public boolean Z; // name field is for a new folder
    public final J4 a; // shell
    public volatile File[] a0; // files in the folder
    public final k0 b; // Bluetooth keyboard and mouse (o.k0)
    public volatile boolean b0; // no permission for the folder
    public final K5 c; // PC share server
    public final StringBuilder c0; // name field text
    public int d; // mode (desk_mode): 0 = this headset, 1 = PC screen
    public volatile File d0; // open picture
    public int e; // open popup: 0 none, 2 keys, 3 picture options, 4 start menu, 5 Bluetooth help
    public volatile Bitmap e0; // bitmap of the open picture
    public boolean f; // PC screen was visible in the last frame
    public volatile File[] f0; // list of pictures
    public boolean g; // theme is SteamVR (o.J4.r == 6)
    public final ArrayList g0; // notes (StringBuilder)
    public int h; // colour: bar
    public int h0; // open note index
    public int i; // colour: surface
    public int i0; // text cursor
    public int j; // colour: button
    public File j0; // open text file, null = notes
    public int k; // colour: button hover
    public StringBuilder k0; // text of the open file
    public int l; // colour: accent
    public boolean l0; // text file has changes
    public int m; // colour: text
    public final TextPaint m0; // note text paint
    public int n; // colour: dim text
    public boolean n0; // scroll to the cursor
    public int o; // colour: window
    public StringBuilder o0; // deleted note for undo
    public int p; // colour: title bar of the front window
    public String p0; // calculator input
    public float q; // corner radius
    public String q0; // calculator result
    public Typeface r; // normal font
    public int r0; // frames until the next redraw
    public Typeface s; // bold font
    public final ArrayList s0; // terminal lines
    public long t; // last save time of webshare_live
    public final StringBuilder t0; // terminal input
    public boolean u; // next click is a right-click
    public final ArrayList u0; // terminal history
    public RectF v; // area of the PC picture
    public int v0; // terminal history position
    public float w;
    public String w0; // terminal folder
    public float x;
    public volatile java.lang.Process x0; // running terminal process
    public float y;
    public final Paint y0; // icon paint
    public float z;

    // Key list for the PC, app ids and names, clear paint. Suggested name: static init.
    static {
        Paint paint = new Paint();
        T0.z0 = paint;
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        T0.A0 = new O0();
        T0.B0 = new Object[][]{new Object[]{"Esc", 0, 27}, new Object[]{"Tab", 0, 9}, new Object[]{"Enter", 0, 13}, new Object[]{"Backspace", 0, 8}, new Object[]{"Delete", 0, 46}, new Object[]{"Home", 0, 36}, new Object[]{"End", 0, 35}, new Object[]{"\u2190", 0, 37}, new Object[]{"\u2191", 0, 38}, new Object[]{"\u2193", 0, 40}, new Object[]{"\u2192", 0, 39}, new Object[]{"Copy", 1, 67}, new Object[]{"Cut", 1, 88}, new Object[]{"Paste", 1, 86}, new Object[]{"Undo", 1, 90}, new Object[]{"Redo", 1, 89}, new Object[]{"Select all", 1, 65}, new Object[]{"Find", 1, 70}, new Object[]{"Save", 1, 83}, new Object[]{"Refresh", 0, 116}, new Object[]{"Full screen", 0, 122}, new Object[]{"Start menu", 0, 91}, new Object[]{"Next window", 4, 9}, new Object[]{"All windows", 8, 9}, new Object[]{"Show desktop", 8, 68}, new Object[]{"File Explorer", 8, 69}, new Object[]{"Close window", 4, 115}, new Object[]{"Task Manager", 3, 27}, new Object[]{"Play / pause", 0, 179}, new Object[]{"Previous", 0, 177}, new Object[]{"Next", 0, 176}, new Object[]{"Volume \u2212", 0, 174}, new Object[]{"Volume +", 0, 175}, new Object[]{"Mute", 0, 173}};
        T0.C0 = new String[]{"web", "files", "photos", "notes", "calc", "term"};
        T0.D0 = new String[]{"Browser", "Files", "Photos", "Notes", "Calculator", "Terminal"};
        T0.E0 = Environment.getExternalStorageDirectory();
    }

    // Loads the mode, notes and windows from the settings and opens the start folder.
    public T0(J4 shell) {
        this.y = -9.0f;
        this.z = -9.0f;
        this.E = -9999L;
        this.I = new ArrayList();
        this.J = 1480.0f;
        this.K = 690.0f;
        this.Q = new StringBuilder();
        File file = T0.E0;
        this.T = file;
        int i = 0;
        this.a0 = new File[0];
        this.c0 = new StringBuilder();
        this.f0 = new File[0];
        ArrayList arrayList = new ArrayList();
        this.g0 = arrayList;
        this.m0 = new TextPaint(1);
        this.p0 = "";
        this.q0 = "";
        this.s0 = new ArrayList(Arrays.asList(new String[]{"Android shell. Try: ls, df -h, getprop ro.product.model, ping -c 3 1.1.1.1"}));
        this.t0 = new StringBuilder();
        this.u0 = new ArrayList();
        this.w0 = file.getPath();
        this.y0 = new Paint(1);
        this.a = shell;
        this.c = new K5(shell.X0, shell.a1, shell.c0, new w0(this, 20));
        this.b = new k0(shell.X0, shell.a1, new w0(this, 20));
        this.d = shell.a1.getInt("desk_mode", 1);
        try {
            JSONArray jSONArray = new JSONArray(shell.a1.getString("desk_notes", "[]"));
            for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                arrayList.add(new StringBuilder(jSONArray.getString(i2)));
            }
        } catch (Exception ignored) {
        }
        if (arrayList.isEmpty()) {
            arrayList.add(new StringBuilder());
        }
        this.i0 = ((StringBuilder) arrayList.get(0)).length();
        try {
            JSONArray jSONArray2 = new JSONArray(this.a.a1.getString("desk_wins", "[]"));
            for (; i < jSONArray2.length(); i++) {
                JSONObject jSONObject = jSONArray2.getJSONObject(i);
                if (Arrays.asList(T0.C0).contains(jSONObject.getString("a"))) {
                    String str = jSONObject.getString("a");
                    S0 win = new S0(new RectF((float) jSONObject.getInt("x"), (float) jSONObject.getInt("y"), (float) (jSONObject.getInt("x") + Math.max(300, jSONObject.getInt("w"))), (float) (jSONObject.getInt("y") + Math.max(220, jSONObject.getInt("h")))), str);
                    win.c = jSONObject.getBoolean("max");
                    win.d = jSONObject.getBoolean("min");
                    this.I.add(win);
                }
            }
        } catch (Exception ignored) {
        }
        this.y(this.T);
    }

    // Collects pictures from a folder and its subfolders, at most 2000, to the given depth. Suggested name: collectPictures.
    public static void a(File folder, ArrayList result, int depth) {
        File[] files = folder == null ? null : folder.listFiles();
        if (files == null) {
            return;
        }
        int count = files.length;
        for (int i = 0; i < count; i++) {
            File file = files[i];
            if (result.size() < 2000 && !file.getName().startsWith(".")) {
                if (file.isDirectory()) {
                    if (depth > 0) {
                        T0.a(file, result, depth - 1);
                    }
                } else if (J4.r4(file.getName().toLowerCase(Locale.ROOT))) {
                    result.add(file);
                }
            }
        }
    }

    // Copies a file or a folder with all its contents and checks the size. Suggested name: copyRecursive.
    public static void g(File source, File target) throws java.io.IOException {
        int i = 0;
        if (source.isDirectory()) {
            if (!target.mkdir()) {
                throw new IOException();
            }
            File[] files = source.listFiles();
            if (files == null) {
                throw new IOException();
            }
            int count = files.length;
            for (; i < count; i++) {
                File file = files[i];
                T0.g(file, new File(target, file.getName()));
            }
            return;
        }
        try (FileInputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(target)) {
            byte[] bytes = new byte[131072];
            int read;
            while ((read = in.read(bytes)) > 0) {
                out.write(bytes, 0, read);
            }
        }
        if (target.length() != source.length()) {
            throw new IOException();
        }
    }

    // Deletes a file or a folder with all its contents; does not follow symbolic links. Suggested name: deleteRecursive.
    public static boolean h(File file) {
        if (file.isDirectory() && !Files.isSymbolicLink(file.toPath())) {
            File[] files = file.listFiles();
            if (files != null) {
                int count = files.length;
                for (int i = 0; i < count; i++) {
                    T0.h(files[i]);
                }
            }
        }
        return file.delete();
    }

    // Calculates an expression for the calculator; null when it is not valid. Suggested name: calculate.
    public static String q(String str) {
        String replace = str.replace('\u2212', '-').replace('\u00d7', '*').replace('\u00f7', '/');
        try {
            Q0 oQ0 = new Q0(replace);
            double d = oQ0.b();
            if (oQ0.a < replace.length() && replace.charAt(oQ0.a) == ')') {
                throw new IllegalArgumentException();
            }
            if (oQ0.a < replace.length()) {
                throw new IllegalArgumentException();
            }
            if (!Double.isNaN(d) && !Double.isInfinite(d)) {
                return new BigDecimal(d).round(new MathContext(12)).stripTrailingZeros().toPlainString().replaceFirst("^-?0$", "0");
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    // Opens a file: folder, picture, APK, video, small text file, or another Android app. Suggested name: openFile.
    public final void A(File file) {
        String lowerCase = file.getName().toLowerCase(Locale.ROOT);
        if (file.isDirectory()) {
            S0 win = this.r("files");
            if (win != null) {
                win.e = 0.0f;
            }
            this.y(file);
            return;
        }
        if (J4.r4(lowerCase)) {
            this.d0 = file;
            this.e0 = null;
            new Thread(new F0(this, file, 0), "desk-photos").start();
            this.z("photos");
            return;
        }
        if (lowerCase.endsWith(".apk")) {
            this.a.j4(file);
            return;
        }
        if (J4.D4(lowerCase)) {
            this.a.p5(D4.i);
            this.a.u5(file, null, 0);
            return;
        }
        if (file.length() < 400000L && lowerCase.matches(".*\\.(txt|md|log|json|xml|csv|ini|cfg|html|css|js|java|py|sh|yml|yaml)")) {
            new Thread(new F0(this, file, 5), "desk-text").start();
            return;
        }
        try {
            J4.H5(20000L);
            String substring = lowerCase.substring(lowerCase.lastIndexOf(46) + 1);
            String mimeTypeFromExtension = MimeTypeMap.getSingleton().getMimeTypeFromExtension(substring);
            Activity activity = this.a.X0;
            Intent intent = new Intent("android.intent.action.VIEW");
            Uri uri = ApkProvider.a(file);
            if (mimeTypeFromExtension == null) {
                mimeTypeFromExtension = "*/*";
            }
            activity.startActivity(Intent.createChooser(intent.setDataAndType(uri, mimeTypeFromExtension).addFlags(1), "Open " + file.getName()).addFlags(0x10000000));
            return;
        } catch (Exception ignored) {
            this.a.U6("No app on this headset opens that");
            return;
        }
    }

    // Opens note n. Suggested name: openNote.
    public final void B(int n) {
        this.j0 = null;
        this.k0 = null;
        this.h0 = n;
        this.i0 = ((StringBuilder) this.g0.get(n)).length();
        S0 win = this.r("notes");
        if (win == null) {
            return;
        }
        win.e = 0.0f;
    }

    // Brings a window to the front. Suggested name: bringToFront.
    public final void C(S0 win) {
        if (this.t() == win) {
            return;
        }
        this.I.remove(win);
        this.I.add(win);
        if (!this.a.D3) {
            return;
        }
        this.a.E0();
    }

    // Runs a terminal command with sh; "clear" empties the terminal. Suggested name: runCommand.
    public final void D(String str) {
        if (this.x0 != null) {
            this.a.U6("Still running. Stop it first");
            return;
        }
        this.t0.setLength(0);
        this.b(this.w0 + " $ " + str);
        if (str.trim().isEmpty()) {
            return;
        }
        this.u0.remove(str);
        this.u0.add(str);
        this.v0 = this.u0.size();
        if (str.trim().equals("clear")) {
            synchronized (this.s0) {
                this.s0.clear();
                return;
            }
        }
        try {
            java.lang.Process start = new ProcessBuilder(new String[]{"sh", "-c", str.concat("\necho; echo __metulas_dir__$PWD")}).directory(new File(this.w0)).redirectErrorStream(true).start();
            this.x0 = start;
            start.getOutputStream().close();
            new Thread(new O(this, start, 8), "desk-term").start();
            return;
        } catch (Exception ex) {
            String message = ex.getMessage();
            this.b("Couldn't start: " + message);
            return;
        }
    }

    // Saves the notes in the setting desk_notes. Suggested name: saveNotes.
    public final void E() {
        JSONArray jSONArray = new JSONArray();
        int size = this.g0.size();
        int n = 0;
        while (n < size) {
            Object obj = this.g0.get(n);
            n++;
            jSONArray.put(((StringBuilder) obj).toString());
        }
        this.a.a1.edit().putString("desk_notes", jSONArray.toString()).apply();
    }

    // Saves the windows in the setting desk_wins. Suggested name: saveWindows.
    public final void F() {
        try {
            JSONArray jSONArray = new JSONArray();
            int size = this.I.size();
            int n = 0;
            while (n < size) {
                Object obj = this.I.get(n);
                n++;
                S0 win = (S0) obj;
                JSONObject jSONObject = new JSONObject();
                String str = win.a;
                RectF rectF = win.b;
                jSONArray.put(jSONObject.put("a", str).put("x", (int) rectF.left).put("y", (int) rectF.top).put("w", (int) rectF.width()).put("h", (int) rectF.height()).put("max", win.c).put("min", win.d));
            }
            this.a.a1.edit().putString("desk_wins", jSONArray.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    // Draws the scroll bar of a window. Suggested name: drawScrollBar.
    public final void G(Canvas canvas, RectF rectF, S0 win) {
        if (win.f <= 0.0f) {
            return;
        }
        float f = Math.max(40.0f, rectF.height() * rectF.height() / (rectF.height() + win.f));
        float top = (rectF.height() - f) * win.e / win.f + rectF.top;
        float f2 = rectF.right;
        this.a.z6(canvas, f2 - 7.0f, top, f2 - 2.0f, top + f, 2.5f, 0x70ffffff);
    }

    // Sets the mode: 0 = this headset, 1 = PC screen. Suggested name: setMode.
    public final void H(int n) {
        this.d = n;
        this.e = 0;
        this.a.a1.edit().putInt("desk_mode", n).apply();
        if (this.a.D3) {
            this.a.E0();
        }
        this.i();
    }

    // Draws the background of a popup. Suggested name: drawSheet.
    public final void I(Canvas canvas, RectF rectF) {
        this.a.i6(this.a.N3, "dsk:sheet", rectF, null).i = T0.A0;
        this.a.z6(canvas, rectF.left, rectF.top, rectF.right, rectF.bottom, this.q * 2.0f, this.g ? 0 /* LEFT OUT: Steam */ : 0xfa1e1e1e);
        this.a.C5(canvas, rectF, 2.0f * this.q, 0x30ffffff, 1.4f);
    }

    // Draws the spinner with 8 dots and asks for a new frame. Suggested name: drawSpinner.
    public final void J(Canvas canvas, float cx, float cy) {
        this.a.w1.setShader(null);
        for (int i = 0; i < 8; i++) {
            double d = (double) i * 3.141592653589793 / 4.0;
            Paint paint = this.a.w1;
            paint.setColor((int) ((double) (((i - (int) (this.a.F1 * 10.0)) % 8 + 8) % 8 * 195) / 7.0) + 60 << 24 | this.l & 0xffffff);
            canvas.drawCircle((float) Math.cos(d) * 9.0f + cx, (float) Math.sin(d) * 9.0f + cy, 2.6f, paint);
        }
        this.H = true;
    }

    // Tells once whether the spinner was drawn. Suggested name: takeSpinning.
    public final boolean K() {
        boolean flag = this.H;
        this.H = false;
        return flag;
    }

    // Draws text in the normal or bold font. Suggested name: drawText.
    public final void L(Canvas canvas, String text, float x, float y, float textSize, int color, boolean bold, Paint.Align align, float maxWidth) {
        this.a.f8(canvas, text, x, y, textSize, color, bold ? this.s : this.r, align, maxWidth);
    }

    // Frame update: starts, pauses and stops the PC share and Bluetooth; delayed redraw. Suggested name: update.
    public final void M(boolean visible, boolean awake) {
        boolean flag = d2.f();
        long uptimeMillis = SystemClock.uptimeMillis();
        boolean flag2 = false;
        if (!visible || this.d != 1) {
            this.c.h(true);
            if (this.a.c0.c("live:pc")) {
                this.a.c0.g();
            }
            if (this.f) {
                d2.v = null;
                d2.u = -1;
            }
            if (this.c.b) {
                this.F = uptimeMillis;
            }
            if (uptimeMillis - this.F > 600000L) {
                this.c.k();
            }
            if (!this.c.a && this.b.a > 2) {
                this.b.i();
            }
        } else {
            this.c.j();
            this.c.h(!awake || !flag && (this.a.i5.b() || this.a.h5.a()));
            if (!awake && this.a.c0.c("live:pc")) {
                this.a.c0.r = null;
            }
            this.F = uptimeMillis;
            if (this.c.a && this.a.a1.contains("bt_pc") && this.b.a == 0) {
                this.b.f(false);
            }
            if (this.e == 5 && this.b.a == 1 && uptimeMillis - this.G > 700L) {
                this.G = uptimeMillis;
                this.b.f(false);
            }
        }
        if (this.c.b && uptimeMillis - this.t > 60000L) {
            this.t = uptimeMillis;
            this.a.a1.edit().putLong("webshare_live", System.currentTimeMillis()).apply();
        }
        if (visible && this.d == 1) {
            flag2 = true;
        }
        this.f = flag2;
        int n = this.r0;
        if (n <= 0) {
            return;
        }
        int n2 = n - 1;
        this.r0 = n2;
        if (n2 != 0) {
            return;
        }
        this.i();
    }

    // Handles typed text for the PC, start menu search, file name, note and terminal. Suggested name: onText.
    public final void N(String field, String text) {
        boolean equals = text.equals("\u0008");
        boolean equals2 = text.equals("\n");
        field.getClass();
        block2: {
            StringBuilder sb;
            block3: {
                switch (field) {
                    case "desk_pc": {
                        if (equals) {
                            this.b.b(0, 8);
                            break block2;
                        }
                        if (equals2) {
                            this.b.b(0, 13);
                            break block2;
                        }
                        this.b.getClass();
                        for (int i = 0; i < text.length(); i++) {
                            int n;
                            block4: {
                                char charAt = text.charAt(i);
                                if (charAt < 'a' || charAt > 'z') {
                                    int n2;
                                    block5: {
                                        if (charAt < 'A' || charAt > 'Z') {
                                            if (charAt == '\u2019' || charAt == '\u2018') {
                                                charAt = '\'';
                                            }
                                            if (charAt != '\u0000') {
                                                int indexOf = "1234567890\n\u001b\u0008\t -=[]\\\u0000;'`,./".indexOf(charAt);
                                                if (indexOf >= 0) {
                                                    n = indexOf + 30;
                                                    break block4;
                                                }
                                                int indexOf2 = "!@#$%^&*()\u0000\u0000\u0000\u0000\u0000_+{}|\u0000:\"~<>?".indexOf(charAt);
                                                if (indexOf2 >= 0) {
                                                    n2 = indexOf2 + 30;
                                                    break block5;
                                                }
                                            }
                                            n = 0;
                                            break block4;
                                        }
                                        n2 = charAt - 61;
                                    }
                                    n = n2 | 0x200;
                                } else {
                                    n = charAt - 93;
                                }
                            }
                            if (n != 0) {
                                this.b.d(n >> 8, n & 0xff);
                            }
                        }
                        break block2;
                    }
                    case "desk_apps": {
                        sb = this.Q;
                        if (equals) {
                            if (sb.length() <= 0) {
                                break block2;
                            }
                            break block3;
                        }
                        if (equals2) {
                            ArrayList arrayList = this.d();
                            if (arrayList.isEmpty()) {
                                break block2;
                            }
                            this.e = 0;
                            if (this.a.D3) {
                                this.a.E0();
                            }
                            this.a.F4((s) arrayList.get(0), false);
                            break block2;
                        }
                        break;
                    }
                    case "desk_name": {
                        sb = this.c0;
                        if (equals) {
                            if (sb.length() <= 0) {
                                break block2;
                            }
                            break block3;
                        }
                        if (equals2) {
                            this.s();
                            break block2;
                        }
                        break;
                    }
                    case "desk_note": {
                        block6: {
                            StringBuilder sb2 = this.j0 == null ? (StringBuilder) this.g0.get(this.h0) : this.k0;
                            this.i0 = Math.max(0, Math.min(sb2.length(), this.i0));
                            int offsetByCodePoints;
                            if (text.equals("\u0008")) {
                                int n3 = this.i0;
                                if (n3 <= 0) {
                                    break block6;
                                }
                                offsetByCodePoints = sb2.offsetByCodePoints(n3, -1);
                                sb2.delete(offsetByCodePoints, this.i0);
                            } else {
                                sb2.insert(this.i0, text);
                                offsetByCodePoints = text.length() + this.i0;
                            }
                            this.i0 = offsetByCodePoints;
                        }
                        if (this.j0 == null) {
                            this.E();
                        } else {
                            this.l0 = true;
                        }
                        this.n0 = true;
                        break block2;
                    }
                    case "desk_term": {
                        if (equals2) {
                            this.D(this.t0.toString());
                            break block2;
                        }
                        if (!equals) {
                            this.t0.append(text);
                            break block2;
                        }
                        if (this.t0.length() <= 0) {
                            break block2;
                        }
                        this.t0.setLength(this.t0.length() - 1);
                        break block2;
                    }
                    default: {
                        break block2;
                    }
                }
                sb.append(text);
                break block2;
            }
            sb.setLength(sb.length() - 1);
        }
        this.i();
    }

    // Runs file work on a thread with a text for success and for failure. Suggested name: runFileWork.
    public final void O(R0 work, String okText, String failText) {
        new Thread(new q(this, work, okText, failText, 2), "desk-work").start();
    }

    // Adds a terminal line (at most 500 stay) and scrolls to the end. Suggested name: addTerminalLine.
    public final void b(String str) {
        synchronized (this.s0) {
            this.s0.add(str);
            while (this.s0.size() > 500) {
                this.s0.remove(0);
            }
        }
        S0 win = this.r("term");
        if (win == null) {
            return;
        }
        win.e = 3.4028235e+38f;
    }

    // Draws the icon of a desktop app with its colour gradient. Suggested name: drawAppIcon.
    public final void c(Canvas canvas, RectF rect, String appId) {
        int[] ints = new int[][]{new int[]{0xff3f8cff, 0xff1557d6}, new int[]{0xffffc34d, 0xffe8901b}, new int[]{0xff9b6bff, 0xff6236cf}, new int[]{0xffffe27a, 0xfff2b72c}, new int[]{0xff4cc38a, 0xff1f8f5c}, new int[]{0xff46505e, 0xff232a34}}[Arrays.asList(T0.C0).indexOf(appId)];
        this.a.z3(canvas, rect.left, rect.top, rect.right, rect.bottom, rect.width() * 0.22f, ints[0], ints[1]);
        this.u(canvas, appId, rect.centerX(), rect.centerY(), rect.width() * 0.6f, appId.equals("notes") ? 0xff5a4210 : -1);
    }

    // Gives the apps that match the start menu search, sorted. Suggested name: filteredApps.
    public final ArrayList d() {
        String lowerCase = this.Q.toString().trim().toLowerCase(Locale.ROOT);
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.a.Z0.l.iterator();
        while (iterator.hasNext()) {
            s next = (s) iterator.next();
            if (!next.h && (lowerCase.isEmpty() || next.b.toLowerCase(Locale.ROOT).contains(lowerCase))) {
                arrayList.add(next);
            }
        }
        arrayList.sort(new n(2));
        return arrayList;
    }

    // Draws a button with a width that fits the text and returns its right side. Suggested name: drawAutoButton.
    public final float e(Canvas canvas, String hitId, float left, float top, float height, String label, boolean active, Runnable action) {
        float right = this.a.X4(label, 17.0f, this.s) + 32.0f + left;
        this.f(canvas, hitId, new RectF(left, top, right, height + top), label, active, action);
        return right;
    }

    // Draws a text button. Suggested name: drawButton.
    public final void f(Canvas canvas, String hitId, RectF rect, String label, boolean active, Runnable action) {
        this.a.w0(canvas, this.a.N3, hitId, rect, this.q, active ? this.l : this.j, active ? 0x33ffffff : this.k, new C0(this, action, 0));
        this.L(canvas, label, rect.centerX(), rect.centerY() + 6.0f, 17.0f, this.m, true, Paint.Align.CENTER, rect.width() - 12.0f);
    }

    // Asks for a redraw of the panels that show the pages D4.l, D4.b or D4.s (this desktop). Suggested name: invalidate.
    public final void i() {
        D4[] pages = new D4[]{D4.l, D4.b, D4.s};
        for (int i = 0; i < 3; i++) {
            int n = this.a.E3(pages[i]);
            if (n >= 0) {
                this.a.R4(J4.L9[n]);
            }
        }
    }

    // Draws the whole page: PC picture, connect page or the headset desktop, then the bar and popups. Suggested name: draw.
    public final void j(Canvas canvas, float width, float height) {
        SystemClock.uptimeMillis();
        boolean flag = this.a.x4();
        this.g = flag;
        this.r = this.a.z1;
        this.s = this.a.A1;
        if (!flag) {
            this.h = 0xff161616;
            this.i = 0xff242424;
            this.j = 0xff333333;
            this.k = 0xff5a5a5a;
            this.l = 0xff0880fa;
            this.m = 0xffeeeeee;
            this.n = 0xffa3a3a3;
            this.o = 0xff1c1c1c;
            this.p = 0xff2b2b2b;
            this.q = 4.0f;
        } else {
            // LEFT OUT: Steam
        }
        this.a.w1.setShader(null);
        this.a.w1.setStyle(Paint.Style.FILL);
        RectF rectF = new RectF(0.0f, 60.0f, width, height);
        D4 page = D4.s;
        if (this.a.R1 != page && this.a.E3(page) >= 0) {
            return;
        }
        block7: {
            if (this.d != 1 || !this.c.a) {
                if (this.d == 1) {
                    boolean flag2 = this.g;
                    this.a.z3(canvas, rectF.left, rectF.top, rectF.right, rectF.bottom, 0.0f, flag2 ? 0 /* LEFT OUT: Steam */ : 0xff262626, flag2 ? 0 /* LEFT OUT: Steam */ : 0xff121212);
                    float x = rectF.left + 56.0f;
                    float y = rectF.top + 66.0f;
                    float maxWidth = rectF.width() - 112.0f;
                    Paint.Align align = Paint.Align.LEFT;
                    this.L(canvas, "Your PC, in VR", x, y, 38.0f, this.m, true, align, maxWidth);
                    this.L(canvas, "No program needed. Your PC\u2019s own browser sends its screen and sound over your Wi-Fi.", x, y + 36.0f, 21.0f, this.n, false, align, maxWidth);
                    this.c.getClass();
                    String str2;
                    block8: {
                        try {
                            ArrayList list = Collections.list(NetworkInterface.getNetworkInterfaces());
                            int size = list.size();
                            int n = 0;
                            String str = null;
                            InetAddress inetAddress;
                            block9: {
                                while (n < size) {
                                    Object obj = list.get(n);
                                    n++;
                                    NetworkInterface networkInterface = (NetworkInterface) obj;
                                    if (networkInterface.isUp() && !networkInterface.isLoopback()) {
                                        ArrayList list2 = Collections.list(networkInterface.getInetAddresses());
                                        int size2 = list2.size();
                                        int n2 = 0;
                                        while (n2 < size2) {
                                            Object obj2 = list2.get(n2);
                                            n2++;
                                            inetAddress = (InetAddress) obj2;
                                            if (inetAddress instanceof Inet4Address && !inetAddress.isLinkLocalAddress()) {
                                                if (networkInterface.getName().startsWith("wlan")) {
                                                    break block9;
                                                }
                                                str = inetAddress.getHostAddress();
                                            }
                                        }
                                        continue;
                                    }
                                }
                                str2 = str;
                                break block8;
                            }
                            str2 = inetAddress.getHostAddress();
                        } catch (Exception ignored) {
                            str2 = null;
                        }
                    }
                    String str3;
                    if (str2 == null) {
                        str3 = null;
                    } else {
                        int n3 = this.c.s == 0 ? K5.y[0] : this.c.s;
                        str3 = "https://" + str2 + ":" + n3;
                    }
                    RectF rectF2 = new RectF(x, y + 66.0f, rectF.right - 56.0f, 226.0f + y);
                    this.a.z6(canvas, rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, this.q * 2.0f, this.i);
                    float f = rectF2.width() * 0.68f + rectF2.left;
                    float f2 = rectF2.left;
                    Paint.Align align2 = Paint.Align.LEFT;
                    this.L(canvas, "On your PC, open this in Chrome or Edge", f2 + 30.0f, rectF2.top + 46.0f, 19.0f, this.n, false, align2, f - f2 - 40.0f);
                    float f3 = rectF2.left;
                    this.L(canvas, str3 == null ? "Connect the headset to Wi-Fi first" : str3, f3 + 30.0f, rectF2.top + 104.0f, str3 == null ? 30.0f : 44.0f, this.m, true, align2, f - f3 - 40.0f);
                    this.a.w1.setColor(0x26ffffff);
                    canvas.drawRect(f, rectF2.top + 26.0f, f + 1.5f, rectF2.bottom - 26.0f, this.a.w1);
                    float x2 = f + 34.0f;
                    this.L(canvas, "Code", x2, rectF2.top + 46.0f, 19.0f, this.n, false, align2, 200.0f);
                    this.L(canvas, this.c.c(), x2, rectF2.top + 106.0f, 50.0f, this.m, true, align2, 300.0f);
                    this.J(canvas, rectF2.left + 40.0f, rectF2.bottom - 24.0f);
                    this.L(canvas, this.c.i == null ? (this.c.b ? "Your PC is connected. Choose Share my screen there." : this.c.c ? "The page is open on your PC. Type the code there." : "Waiting for your PC\u2026") : this.c.i, rectF2.left + 64.0f, rectF2.bottom - 18.0f, 17.0f, this.c.i == null ? this.n : 0xffff8080, false, align2, f - rectF2.left - 80.0f);
                    String[][] strs = new String[][]{new String[]{"Your browser warns you once", "The page comes from this headset, not from the internet. Choose Advanced, then Continue."}, new String[]{"Type the code, then choose Share my screen", "Allow the local network if it asks. Pick Entire screen, with sound if you want to hear it."}, new String[]{"Put the headset back on", "Your screen pops up by itself, also while a game is paused. Next time the PC remembers the code."}};
                    float f4 = rectF2.bottom + 30.0f;
                    int n4 = 0;
                    while (n4 < 3) {
                        this.a.w1.setColor(this.l);
                        float x3 = x + 20.0f;
                        canvas.drawCircle(x3, f4 + 20.0f, 20.0f, this.a.w1);
                        int n5 = n4 + 1;
                        this.L(canvas, String.valueOf(n5), x3, 27.0f + f4, 20.0f, -1, true, Paint.Align.CENTER, 0.0f);
                        float x4 = x + 58.0f;
                        Paint.Align align3 = Paint.Align.LEFT;
                        float maxWidth2 = maxWidth - 60.0f;
                        this.L(canvas, strs[n4][0], x4, f4 + 18.0f, 21.0f, this.m, true, align3, maxWidth2);
                        this.L(canvas, strs[n4][1], x4, f4 + 45.0f, 17.0f, this.n, false, align3, maxWidth2);
                        f4 += 72.0f;
                        n4 = n5;
                    }
                    this.L(canvas, "Mouse and keyboard can go over Bluetooth once your screen is here.", x, rectF.bottom - 28.0f, 17.0f, this.n, false, Paint.Align.LEFT, maxWidth);
                } else {
                    this.J = rectF.width();
                    this.K = rectF.height() - 56.0f;
                    RectF backRect = new RectF(rectF.left, rectF.top, rectF.right, rectF.bottom - 56.0f);
                    if (this.g) {
                        // LEFT OUT: Steam
                    } else {
                        this.a.z3(canvas, rectF.left, rectF.top, rectF.right, rectF.bottom, 0.0f, 0xff0b5b86, 0xff04172b);
                        this.a.w1.setColor(0x143fc1ff);
                        canvas.drawCircle(rectF.right - 260.0f, rectF.top + 230.0f, 330.0f, this.a.w1);
                        canvas.drawCircle(rectF.right - 260.0f, rectF.top + 230.0f, 210.0f, this.a.w1);
                    }
                    this.a.i6(this.a.N3, "dsk:back", backRect, null).i = new N0(this, 1);
                    ArrayList arrayList = new ArrayList(Arrays.asList(T0.C0));
                    ArrayList arrayList2 = this.a.N5();
                    int size3 = arrayList2.size();
                    int n6 = 0;
                    while (n6 < size3) {
                        Object obj3 = arrayList2.get(n6);
                        n6++;
                        s app = this.a.D3((String) obj3);
                        if (app != null) {
                            arrayList.add(app);
                        }
                    }
                    Iterator iterator = this.a.Z0.l.iterator();
                    while (iterator.hasNext()) {
                        s next = (s) iterator.next();
                        if (arrayList.size() < 18 && !next.g && !arrayList.contains(next)) {
                            arrayList.add(next);
                        }
                    }
                    int n7 = Math.max(1, (int) (backRect.height() / 112.0f));
                    for (int i2 = 0; i2 < arrayList.size(); i2++) {
                        float left = (float) (i2 / n7) * 112.0f + (backRect.left + 16.0f);
                        float top = (float) (i2 % n7) * 112.0f + (backRect.top + 10.0f);
                        RectF rectF3 = new RectF(left, top, left + 104.0f, top + 106.0f);
                        RectF rectF4 = new RectF(left + 24.0f, top + 10.0f, left + 80.0f, top + 66.0f);
                        Object obj4 = arrayList.get(i2);
                        boolean flag3 = obj4 instanceof String;
                        String str4 = flag3 ? "dsk:i:".concat(String.valueOf(obj4)) : a.m("dsk:a:", ((s) obj4).a);
                        this.a.w0(canvas, this.a.N3, str4, rectF3, this.q, 0, 0x30ffffff, new O(this, obj4, 6));
                        String str5;
                        if (!flag3) {
                            s app2 = (s) obj4;
                            this.a.f0(canvas, rectF4, app2, 10.0f, false);
                            str5 = app2.b;
                        } else {
                            str5 = (String) obj4;
                            this.c(canvas, rectF4, str5);
                            int indexOf = Arrays.asList(T0.C0).indexOf(str5);
                            if (indexOf >= 0) {
                                str5 = T0.D0[indexOf];
                            }
                        }
                        this.a.y1.setShadowLayer(4.0f, 0.0f, 1.0f, 0xc0000000);
                        this.L(canvas, str5, rectF3.centerX(), rectF3.bottom - 14.0f, 16.0f, -1, true, Paint.Align.CENTER, 100.0f);
                        this.a.y1.clearShadowLayer();
                    }
                    canvas.save();
                    canvas.clipRect(backRect);
                    for (int i3 = 0; i3 < this.I.size(); i3++) {
                        if (!((S0) this.I.get(i3)).d) {
                            this.p(canvas, backRect, (S0) this.I.get(i3), this.I.get(i3) == this.t());
                        }
                    }
                    if (this.L != null && this.P != null) {
                        RectF rectF5 = new RectF(this.P);
                        rectF5.offset(backRect.left, backRect.top);
                        rectF5.inset(6.0f, 6.0f);
                        this.a.z6(canvas, rectF5.left, rectF5.top, rectF5.right, rectF5.bottom, this.q, 0x401a9fff);
                        this.a.C5(canvas, rectF5, this.q, 0xaa8fd0ff, 2.0f);
                    }
                    canvas.restore();
                    float bottom = rectF.bottom;
                    float top2 = bottom - 56.0f;
                    this.a.z6(canvas, rectF.left, top2, rectF.right, bottom, 0.0f, this.g ? 0 /* LEFT OUT: Steam */ : 0xf2121417);
                    this.a.i6(this.a.N3, "dsk:task", new RectF(rectF.left, top2, rectF.right, rectF.bottom), null).i = T0.A0;
                    float f6 = rectF.left;
                    float top3 = top2 + 6.0f;
                    RectF startRect = new RectF(f6 + 8.0f, top3, f6 + 60.0f, rectF.bottom - 6.0f);
                    this.a.w0(canvas, this.a.N3, "dsk:start", startRect, this.q, this.e == 4 ? this.l : 0, 0x30ffffff, new w0(this, 4));
                    float centerX = startRect.centerX();
                    float centerY = startRect.centerY();
                    if (this.g) {
                        // LEFT OUT: Steam
                    } else {
                        this.a.z2(canvas, "oculus", centerX, centerY, 28.0f, -1);
                    }
                    String[] strs2 = T0.C0;
                    int count = strs2.length;
                    float left2 = startRect.right + 10.0f;
                    for (int i4 = 0; i4 < count; i4++) {
                        String str6 = strs2[i4];
                        S0 win = this.r(str6);
                        boolean flag4 = win != null && win == this.t();
                        RectF tRect = new RectF(left2, top3, left2 + 56.0f, rectF.bottom - 6.0f);
                        this.a.w0(canvas, this.a.N3, a.m("dsk:t:", str6), tRect, this.q, flag4 ? 0x38ffffff : 0, 0x30ffffff, new x0(this, flag4, win, str6, 0));
                        this.c(canvas, new RectF(tRect.centerX() - 16.0f, tRect.centerY() - 17.0f, tRect.centerX() + 16.0f, tRect.centerY() + 15.0f), str6);
                        if (win != null) {
                            float f7 = 13.0f;
                            float left3 = tRect.centerX() - (flag4 ? 13.0f : 6.0f);
                            float top4 = tRect.bottom - 4.0f;
                            float centerX2 = tRect.centerX();
                            if (!flag4) {
                                f7 = 6.0f;
                            }
                            this.a.z6(canvas, left3, top4, centerX2 + f7, tRect.bottom - 1.0f, 1.5f, this.l);
                        }
                        left2 += 62.0f;
                    }
                    float x5 = rectF.right - 16.0f;
                    float f8 = (top2 + rectF.bottom) / 2.0f;
                    String str7 = this.a.G3(this.a.m4() ? "H:mm" : "h:mm a", Locale.getDefault());
                    Paint.Align align4 = Paint.Align.RIGHT;
                    this.L(canvas, str7, x5, f8 - 2.0f, 17.0f, this.m, true, align4, 0.0f);
                    this.L(canvas, this.a.G3("EEE d MMM", Locale.getDefault()), x5, f8 + 18.0f, 14.0f, this.n, false, align4, 0.0f);
                    this.a.M1(canvas, this.a.t0(), x5 - 120.0f, f8, 26.0f, this.m);
                    this.a.M1(canvas, this.a.q8() ? "wifi_on_filled_24" : "wifi_off_filled_24", x5 - 156.0f, f8, 24.0f, this.m);
                    RectF tkbRect = new RectF(x5 - 230.0f, top3, x5 - 178.0f, rectF.bottom - 6.0f);
                    this.a.w0(canvas, this.a.N3, "dsk:tkb", tkbRect, this.q, this.a.D3 ? this.l : 0, 0x30ffffff, new w0(this, 5));
                    this.u(canvas, "keyboard", tkbRect.centerX(), tkbRect.centerY(), 26.0f, this.m);
                    if (this.e == 4) {
                        RectF rectF6 = new RectF(rectF.left + 8.0f, Math.max(rectF.top + 6.0f, rectF.bottom - 56.0f - 580.0f), rectF.left + 688.0f, rectF.bottom - 56.0f - 8.0f);
                        this.I(canvas, rectF6);
                        float f9 = rectF6.top;
                        RectF asearchRect = new RectF(rectF6.left + 16.0f, f9 + 14.0f, rectF6.right - 16.0f, f9 + 58.0f);
                        this.a.z6(canvas, asearchRect.left, asearchRect.top, asearchRect.right, asearchRect.bottom, this.q, this.o);
                        this.a.C5(canvas, asearchRect, this.q, this.a.D3 ? this.l : 0x30ffffff, 1.6f);
                        this.a.M1(canvas, "search_filled_24", asearchRect.left + 24.0f, asearchRect.centerY(), 22.0f, this.n);
                        this.L(canvas, this.Q.length() == 0 ? "Search apps" : String.valueOf(this.Q).concat("|"), asearchRect.left + 46.0f, asearchRect.centerY() + 6.0f, 18.0f, this.Q.length() == 0 ? this.n : this.m, false, Paint.Align.LEFT, asearchRect.width() - 60.0f);
                        this.a.i6(this.a.N3, "dsk:asearch", asearchRect, new w0(this, 0));
                        ArrayList arrayList3 = this.d();
                        RectF startlistRect = new RectF(rectF6.left + 16.0f, asearchRect.bottom + 10.0f, rectF6.right - 16.0f, rectF6.bottom - 12.0f);
                        this.a.i6(this.a.N3, "dsk:startlist", startlistRect, null).j = true;
                        int size4 = this.a.i1[this.a.N3].size();
                        float f10 = startlistRect.width() / (float) 5;
                        float f11 = Math.max(0.0f, (float) ((arrayList3.size() + 4) / 5) * 118.0f - startlistRect.height());
                        this.S = f11;
                        this.R = Math.min(this.R, f11);
                        canvas.save();
                        canvas.clipRect(startlistRect);
                        for (int i5 = 0; i5 < arrayList3.size(); i5++) {
                            float f12 = (float) (i5 % 5) * f10 + startlistRect.left;
                            float f13 = startlistRect.top;
                            float f14 = (float) (i5 / 5) * 118.0f + f13 - this.R;
                            if (!(f14 > startlistRect.bottom)) {
                                float f15 = f14 + 118.0f;
                                if (!(f15 < f13)) {
                                    s app3 = (s) arrayList3.get(i5);
                                    RectF saRect = new RectF(f12 + 4.0f, f14 + 4.0f, f12 + f10 - 4.0f, f15 - 4.0f);
                                    this.a.w0(canvas, this.a.N3, a.m("dsk:sa:", app3.a), saRect, this.q, 0, 0x26ffffff, new O(this, app3, 4));
                                    this.a.g0(canvas, new RectF(saRect.centerX() - 29.0f, saRect.top + 10.0f, saRect.centerX() + 29.0f, saRect.top + 68.0f), app3, 10.0f, false, 1.0f);
                                    this.L(canvas, app3.b, saRect.centerX(), saRect.bottom - 14.0f, 15.0f, this.m, false, Paint.Align.CENTER, saRect.width() - 8.0f);
                                }
                            }
                        }
                        if (arrayList3.isEmpty()) {
                            this.L(canvas, "No app with that name", startlistRect.centerX(), startlistRect.top + 60.0f, 18.0f, this.n, false, Paint.Align.CENTER, 0.0f);
                        }
                        canvas.restore();
                        this.a.D0(this.a.N3, size4, startlistRect);
                    }
                }
            } else {
                this.a.w1.setColor(0xff000000);
                canvas.drawRect(rectF, this.a.w1);
                int n8 = this.c.d;
                int n9 = this.c.e;
                if (n8 <= 0 || n9 <= 0 || !this.c.i()) {
                    this.L(canvas, this.c.i == null ? (!d2.f() || d2.p == 0L || d2.r != null || SystemClock.uptimeMillis() - d2.q <= 5000L ? a.i("Getting the picture from ", this.c.h, "\u2026") : "This game can't show your PC. Open the desktop in Metulas itself.") : this.c.i, rectF.centerX(), rectF.centerY(), 24.0f, this.n, false, Paint.Align.CENTER, rectF.width() - 60.0f);
                    this.J(canvas, rectF.centerX(), rectF.centerY() + 40.0f);
                    if (n8 <= 0 || n9 <= 0) {
                        break block7;
                    }
                }
                float f16 = (float) n8;
                float f17 = (float) n9;
                float f18 = Math.min(rectF.width() / f16, rectF.height() / f17);
                float f19 = f16 * f18 / 2.0f;
                float f20 = f17 * f18 / 2.0f;
                RectF screenRect = new RectF(rectF.centerX() - f19, rectF.centerY() - f20, rectF.centerX() + f19, rectF.centerY() + f20);
                float[] floats = new float[9];
                canvas.getMatrix().getValues(floats);
                float f21 = floats[0];
                float f22 = floats[2];
                float f23 = floats[4];
                float f24 = floats[5];
                RectF rectF7 = new RectF(screenRect.left * f21 + f22, screenRect.top * f23 + f24, f21 * screenRect.right + f22, f23 * screenRect.bottom + f24);
                if (d2.f()) {
                    int n10 = this.a.N3;
                    d2.v = new RectF(rectF7.left / (float) canvas.getWidth(), rectF7.top / (float) canvas.getHeight(), rectF7.right / (float) canvas.getWidth(), rectF7.bottom / (float) canvas.getHeight());
                    d2.u = n10;
                } else {
                    this.a.c0.m = true;
                    this.a.c0.e(this.a.N3, rectF7, (float) canvas.getWidth(), (float) canvas.getHeight());
                }
                if (this.c.i()) {
                    canvas.drawRect(screenRect, T0.z0);
                }
                this.v = screenRect;
                this.a.i6(this.a.N3, "dsk:screen", screenRect, null).i = new N0(this, 0);
                if (SystemClock.uptimeMillis() - this.E < 3500L) {
                    RectF rectF8 = new RectF(rectF.centerX() - 330.0f, rectF.bottom - 58.0f, rectF.centerX() + 330.0f, rectF.bottom - 14.0f);
                    this.a.z6(canvas, rectF8.left, rectF8.top, rectF8.right, rectF8.bottom, 22.0f, 0xe8181c22);
                    this.L(canvas, "This only shows the PC. Choose Mouse and keyboard above to use it.", rectF8.centerX(), rectF8.centerY() + 6.0f, 18.0f, this.m, false, Paint.Align.CENTER, 640.0f);
                }
            }
        }
        this.k(canvas, width);
        int n11 = this.e;
        if (n11 != 2) {
            if (n11 == 3) {
                this.n(canvas, rectF);
                return;
            }
            if (n11 != 5) {
                return;
            }
            this.l(canvas, rectF);
            return;
        }
        float f25 = rectF.right;
        float f26 = rectF.top;
        RectF rectF9 = new RectF(f25 - 900.0f, f26 + 8.0f, f25 - 10.0f, f26 + 262.0f);
        this.I(canvas, rectF9);
        float f27 = rectF9.left + 16.0f;
        float f28 = rectF9.top + 16.0f;
        int n12 = 0;
        while (true) {
            Object[][] objs = T0.B0;
            if (n12 >= objs.length) {
                return;
            }
            Object[] objs2 = objs[n12];
            float f29 = this.a.X4((String) objs2[0], 17.0f, this.s) + 32.0f;
            if (f27 + f29 > rectF9.right - 16.0f) {
                f27 = rectF9.left + 16.0f;
                f28 += 46.0f;
            }
            this.e(canvas, a.f("dsk:key:", n12), f27, f28, 40.0f, (String) objs2[0], false, new O(this, objs2, 5));
            f27 = f29 + 8.0f + f27;
            n12++;
        }
    }

    // Draws the top bar with the mode switch and the PC buttons. Suggested name: drawTopBar.
    public final void k(Canvas canvas, float width) {
        this.a.z6(canvas, 0.0f, 0.0f, width, 60.0f, 0.0f, this.h);
        float right = width - 10.0f;
        if (this.a.R1 == D4.s) {
            this.L(canvas, this.c.h, 16.0f, 37.0f, 20.0f, this.m, true, Paint.Align.LEFT, 420.0f);
            this.v(canvas, "close", new RectF(right - 52.0f, 8.0f, right, 52.0f), "close", false, new w0(this, 6));
            float right2 = right - 60.0f;
            RectF frontRect = new RectF(right2 - 150.0f, 8.0f, right2, 52.0f);
            Objects.requireNonNull(this.a);
            this.f(canvas, "dsk:front", frontRect, "Open in menu", false, new z0(this.a, 0));
            right = right2 - 158.0f;
        } else {
            this.e(canvas, "dsk:pc", this.e(canvas, "dsk:local", 10.0f, 8.0f, 44.0f, "This headset", this.d == 0, new w0(this, 7)) + 8.0f, 8.0f, 44.0f, this.c.a ? this.c.h : "PC screen", this.d == 1, new w0(this, 8));
        }
        if (this.d != 1 || !this.c.a) {
            return;
        }
        RectF optRect = new RectF(right - 52.0f, 8.0f, right, 52.0f);
        this.v(canvas, "dsk:opt", optRect, "gear", this.e == 3, new w0(this, 9));
        float f = optRect.left;
        RectF byeRect = new RectF(f - 98.0f, 8.0f, f - 8.0f, 52.0f);
        this.f(canvas, "dsk:bye", byeRect, "Stop", false, new K0(this, 5));
        RectF rectF;
        boolean flag;
        w0 ow0;
        String str;
        String str2;
        if (this.b.a == 6) {
            float f2 = byeRect.left;
            RectF kbRect = new RectF(f2 - 60.0f, 8.0f, f2 - 8.0f, 52.0f);
            this.v(canvas, "dsk:kb", kbRect, "keyboard", this.a.D3, new w0(this, 10));
            float f3 = kbRect.left;
            RectF keysRect = new RectF(f3 - 86.0f, 8.0f, f3 - 8.0f, 52.0f);
            this.f(canvas, "dsk:keys", keysRect, "Keys", this.e == 2, new w0(this, 11));
            float f4 = keysRect.left;
            rectF = new RectF(f4 - 126.0f, 8.0f, f4 - 8.0f, 52.0f);
            flag = this.u;
            ow0 = new w0(this, 12);
            str = "dsk:rclick";
            str2 = "Right-click";
        } else {
            float f5 = byeRect.left;
            rectF = new RectF(f5 - 218.0f, 8.0f, f5 - 8.0f, 52.0f);
            flag = this.e == 5;
            ow0 = new w0(this, 13);
            str = "dsk:bt";
            str2 = "Mouse and keyboard";
        }
        this.f(canvas, str, rectF, str2, flag, ow0);
    }

    // Draws the Bluetooth mouse and keyboard help popup for each Bluetooth state. Suggested name: drawBluetoothSheet.
    public final void l(Canvas canvas, RectF area) {
        float f = area.right;
        float f2 = area.top;
        RectF rectF = new RectF(f - 640.0f, 8.0f + f2, f - 10.0f, f2 + 312.0f);
        this.I(canvas, rectF);
        float x = rectF.left + 24.0f;
        float y = 44.0f + rectF.top;
        float maxWidth = rectF.width() - 48.0f;
        int n = this.b.a;
        Paint.Align align = Paint.Align.LEFT;
        this.L(canvas, "Mouse and keyboard over Bluetooth", x, y, 24.0f, this.m, true, align, maxWidth);
        this.L(canvas, "Your PC sees the headset as a Bluetooth keyboard with a mouse.", x, y + 32.0f, 18.0f, this.n, false, align, maxWidth);
        float y2 = y + 80.0f;
        if (n == 2) {
            this.L(canvas, "This headset doesn\u2019t let an app be a Bluetooth keyboard.", x, y2, 20.0f, 0xffff8080, true, align, maxWidth);
            this.L(canvas, "Use your PC\u2019s own mouse and keyboard; the picture here follows along.", x, y2 + 32.0f, 18.0f, this.n, false, align, maxWidth);
            return;
        }
        if (n == 1 || n == 0) {
            this.L(canvas, "Metulas needs your OK to use Bluetooth.", x, y2, 20.0f, this.m, true, align, maxWidth);
            this.f(canvas, "dsk:btask", new RectF(x, y2 + 26.0f, 190.0f + x, y2 + 74.0f), "Ask again", true, new w0(this, 1));
            return;
        }
        if (n == 3) {
            this.L(canvas, "Bluetooth is off.", x, y2, 20.0f, this.m, true, align, maxWidth);
            this.f(canvas, "dsk:bton", new RectF(x, y2 + 26.0f, 230.0f + x, y2 + 74.0f), "Bluetooth settings", true, new w0(this, 2));
            return;
        }
        String str = null;
        if (this.b.m == null) {
            this.L(canvas, "1.  Make the headset visible.", x, y2, 20.0f, this.m, true, align, maxWidth - 200.0f);
            float right = rectF.right - 24.0f;
            this.f(canvas, "dsk:btsee", new RectF(right - 170.0f, y2 - 28.0f, right, y2 + 14.0f), "Make visible", true, new w0(this, 3));
            this.b.getClass();
            String str2;
            block10: {
                try {
                    BluetoothAdapter bluetoothAdapter = this.b.f;
                    if (bluetoothAdapter != null) {
                        str = bluetoothAdapter.getName();
                    }
                    if (str != null) {
                        str2 = str;
                        break block10;
                    }
                } catch (Throwable ignored) {
                }
                str2 = "this headset";
            }
            this.L(canvas, a.i("2.  On your PC, add \u201c", str2, "\u201d."), x, y2 + 46.0f, 20.0f, this.m, true, align, maxWidth);
            this.L(canvas, "In Windows: Settings, Bluetooth & devices, Add device, Bluetooth.", x + 28.0f, y2 + 74.0f, 17.0f, this.n, false, align, maxWidth - 28.0f);
        } else {
            this.b.getClass();
            String str3;
            block11: {
                try {
                    BluetoothAdapter bluetoothAdapter2 = this.b.f;
                    if (bluetoothAdapter2 != null) {
                        str = bluetoothAdapter2.getName();
                    }
                    if (str != null) {
                        str3 = str;
                        break block11;
                    }
                } catch (Throwable ignored) {
                }
                str3 = "this headset";
            }
            this.L(canvas, a.i("1.  On your PC, add \u201c", str3, "\u201d."), x, y2, 20.0f, this.m, true, align, maxWidth);
            this.L(canvas, "In Windows: Settings, Bluetooth & devices, Add device, Bluetooth.", x + 28.0f, y2 + 28.0f, 17.0f, this.n, false, align, maxWidth - 28.0f);
            this.L(canvas, "2.  If the headset asks whether to pair, choose Pair.", x, y2 + 70.0f, 20.0f, this.m, true, align, maxWidth);
        }
        this.L(canvas, "3.  Share your main screen: the pointer follows that one.", x, y2 + 114.0f, 20.0f, this.m, true, align, maxWidth);
        this.J(canvas, 12.0f + x, rectF.bottom - 32.0f);
        this.L(canvas, n == 4 ? "Getting ready\u2026" : "Waiting for your PC\u2026", x + 36.0f, rectF.bottom - 26.0f, 17.0f, this.n, false, align, maxWidth);
    }

    // Draws the file window: places, tools, name field, delete question, file rows. Suggested name: drawFiles.
    public final void m(Canvas canvas, RectF area, S0 win) {
        float f = Math.min(190.0f, area.width() * 0.26f);
        float left = area.left;
        this.a.z6(canvas, left, area.top, left + f, area.bottom, 0.0f, this.h);
        String[][] strs = new String[][]{new String[]{"Headset", ""}, new String[]{"Downloads", "Download"}, new String[]{"Pictures", "Pictures"}, new String[]{"Camera", "DCIM"}, new String[]{"Movies", "Movies"}, new String[]{"Music", "Music"}, new String[]{"Documents", "Documents"}, new String[]{"Oculus", "Oculus"}};
        float top = area.top + 10.0f;
        int n = 0;
        boolean flag;
        while (true) {
            flag = true;
            if (n >= 8) {
                break;
            }
            File file = strs[n][1].isEmpty() ? T0.E0 : new File(T0.E0, strs[n][1]);
            if (n <= 0 || file.isDirectory()) {
                float f2 = area.left;
                RectF plRect = new RectF(f2 + 6.0f, top, f2 + f - 6.0f, 38.0f + top);
                this.a.w0(canvas, this.a.N3, a.f("dsk:pl:", n), plRect, this.q, this.T.equals(file) ? this.l : 0, 0x26ffffff, new F0(this, file, 1));
                this.L(canvas, strs[n][0], 14.0f + plRect.left, plRect.centerY() + 6.0f, 17.0f, this.m, this.T.equals(file), Paint.Align.LEFT, plRect.width() - 20.0f);
                top = 41.0f + top;
            }
            n++;
        }
        float left2 = area.left + f + 10.0f;
        float top2 = area.top + 8.0f;
        if (this.T.equals(T0.E0) || this.T.getParentFile() == null) {
            flag = false;
        }
        block12: {
            RectF rectF;
            w0 ow0;
            String str;
            String str2;
            block13: {
                float bottom = top2 + 38.0f;
                this.v(canvas, "dsk:up", new RectF(left2, top2, 44.0f + left2, bottom), "up", false, new G0(this, flag, 1));
                float left3 = left2 + 52.0f;
                if (!this.Y) {
                    if (this.X) {
                        File file2 = this.U;
                        if (file2 != null) {
                            this.L(canvas, a.i("Delete \"", file2.getName(), "\" for good?"), 4.0f + left3, 26.0f + top2, 17.0f, 0xffff9a90, true, Paint.Align.LEFT, area.right - left3 - 200.0f);
                            float f3 = area.right;
                            this.f(canvas, "dsk:dyes", new RectF(f3 - 182.0f, top2, f3 - 96.0f, bottom), "Delete", true, new w0(this, 26));
                            float f4 = area.right;
                            rectF = new RectF(f4 - 90.0f, top2, f4 - 10.0f, bottom);
                            ow0 = new w0(this, 27);
                            str = "Keep";
                            str2 = "dsk:dno";
                            break block13;
                        }
                    }
                    float f5 = this.e(canvas, "dsk:fnew", left3, top2, 38.0f, "New folder", false, new w0(this, 28)) + 6.0f;
                    if (this.U != null) {
                        f5 = this.e(canvas, "dsk:fdel", this.e(canvas, "dsk:fren", this.e(canvas, "dsk:fcut", this.e(canvas, "dsk:fcopy", f5, top2, 38.0f, "Copy", false, new w0(this, 29)) + 6.0f, top2, 38.0f, "Move", false, new K0(this, 0)) + 6.0f, top2, 38.0f, "Rename", false, new K0(this, 1)) + 6.0f, top2, 38.0f, "Delete", false, new w0(this, 21)) + 6.0f;
                    }
                    if (this.V == null) {
                        break block12;
                    }
                    this.e(canvas, "dsk:fpaste", f5, top2, 38.0f, "Paste", true, new w0(this, 22));
                    break block12;
                }
                RectF rectF2 = new RectF(left3, top2, area.right - 190.0f, bottom);
                this.a.z6(canvas, rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, this.q, this.i);
                this.a.C5(canvas, rectF2, this.q, this.l, 1.6f);
                this.L(canvas, String.valueOf(this.c0).concat("|"), rectF2.left + 12.0f, rectF2.centerY() + 6.0f, 17.0f, this.m, false, Paint.Align.LEFT, rectF2.width() - 20.0f);
                float f6 = area.right;
                this.f(canvas, "dsk:nok", new RectF(f6 - 182.0f, top2, f6 - 96.0f, bottom), this.Z ? "Create" : "Rename", true, new w0(this, 24));
                float f7 = area.right;
                rectF = new RectF(f7 - 90.0f, top2, f7 - 10.0f, bottom);
                ow0 = new w0(this, 25);
                str = "Cancel";
                str2 = "dsk:nno";
            }
            this.f(canvas, str2, rectF, str, false, ow0);
        }
        RectF rectF3 = new RectF(area.left + f + 10.0f, area.top + 54.0f, area.right - 10.0f, area.bottom - 6.0f);
        File[] files = this.a0;
        this.x(rectF3, (float) files.length * 48.0f + 8.0f, win);
        int n2 = a.c(this.a.i1[this.a.N3], canvas, rectF3);
        for (int i = 0; i < files.length; i++) {
            float f8 = rectF3.top;
            float top3 = (float) i * 48.0f + f8 - win.e;
            if (!(top3 > rectF3.bottom) && !(top3 + 48.0f < f8)) {
                File file3 = files[i];
                boolean isDirectory = file3.isDirectory();
                boolean equals = file3.equals(this.U);
                RectF fRect = new RectF(rectF3.left, top3, rectF3.right - 12.0f, 45.0f + top3);
                this.a.w0(canvas, this.a.N3, a.m("dsk:f:", file3.getName()), fRect, this.q, equals ? 0x401a9fff : 0, 0x20ffffff, new J0(this, isDirectory, equals, file3));
                String name = file3.getName();
                Locale locale = Locale.ROOT;
                String lowerCase = name.toLowerCase(locale);
                this.u(canvas, isDirectory ? "files" : J4.r4(lowerCase) ? "photos" : J4.D4(lowerCase) ? "play" : lowerCase.endsWith(".apk") ? "window" : "file", 24.0f + fRect.left, fRect.centerY(), 24.0f, isDirectory ? 0xffffc34d : this.n);
                this.L(canvas, name, fRect.left + 50.0f, fRect.centerY() + 6.0f, 18.0f, this.m, isDirectory, Paint.Align.LEFT, fRect.width() - 170.0f);
                if (!equals) {
                    if (!isDirectory) {
                        String str3;
                        block14: {
                            long length = file3.length();
                            StringBuilder sb;
                            String str4;
                            if (length >= 1024L) {
                                if (length >= 1048576L) {
                                    float f9 = (float) length;
                                    str3 = length >= 1073741824L ? String.format(locale, "%.2f GB", new Object[]{f9 / 1073741824.0f}) : String.format(locale, "%.1f MB", new Object[]{f9 / 1048576.0f});
                                    break block14;
                                }
                                sb = new StringBuilder().append(length >> 10);
                                str4 = " KB";
                            } else {
                                sb = new StringBuilder().append(length);
                                str4 = " B";
                            }
                            sb.append(str4);
                            str3 = sb.toString();
                        }
                        this.L(canvas, str3, fRect.right - 12.0f, fRect.centerY() + 6.0f, 15.0f, this.n, false, Paint.Align.RIGHT, 0.0f);
                    }
                } else {
                    float f10 = fRect.right;
                    this.f(canvas, "dsk:fopen", new RectF(f10 - 92.0f, fRect.top + 5.0f, f10 - 6.0f, fRect.bottom - 5.0f), "Open", true, new F0(this, file3, 2));
                }
            }
        }
        if (files.length == 0) {
            this.L(canvas, this.b0 ? "Metulas isn't allowed to see these files yet" : "This folder is empty", rectF3.centerX(), rectF3.top + 90.0f, 20.0f, this.n, false, Paint.Align.CENTER, rectF3.width() - 40.0f);
            if (this.b0) {
                this.f(canvas, "dsk:perm", new RectF(rectF3.centerX() - 110.0f, rectF3.top + 116.0f, rectF3.centerX() + 110.0f, rectF3.top + 160.0f), "Allow file access", true, new w0(this, 23));
            }
        }
        this.G(canvas, rectF3, win);
        canvas.restore();
        this.a.D0(this.a.N3, n2, rectF3);
    }

    // Draws the PC picture options: quality, sound, disconnect, new code. Suggested name: drawPictureOptions.
    public final void n(Canvas canvas, RectF area) {
        float f = area.right;
        float f2 = area.top;
        RectF rectF = new RectF(f - 520.0f, 8.0f + f2, f - 10.0f, f2 + 238.0f);
        this.I(canvas, rectF);
        float x = rectF.left + 22.0f;
        float f3 = rectF.top + 22.0f;
        J5 session = this.c.t;
        float f4 = session != null && SystemClock.uptimeMillis() - session.p <= 2500L ? this.c.g : 0.0f;
        String str = this.c.h + "  \u00b7  " + Math.round(f4) + " pictures per second";
        Paint.Align align = Paint.Align.LEFT;
        this.L(canvas, str, x, 14.0f + f3, 18.0f, this.n, false, align, 470.0f);
        float f5 = f3 + 36.0f;
        this.L(canvas, "Picture", x, f5 + 27.0f, 19.0f, this.m, true, align, 120.0f);
        String[] strs = new String[]{"Fast", "Balanced", "Sharp"};
        float f6 = rectF.left + 200.0f;
        for (int i = 0; i < 3; i++) {
            f6 = this.e(canvas, a.f("dsk:q:", i), f6, f5, 40.0f, strs[i], a.b(this.c.k, "pclink_sharp", 1, 2, 0) == i, new H0(this, i, 1)) + 6.0f;
        }
        float top = f5 + 56.0f;
        boolean flag = this.a.a1.getBoolean("pclink_sound", true);
        this.L(canvas, "PC sound in the headset", rectF.left + 22.0f, top + 27.0f, 19.0f, this.m, true, Paint.Align.LEFT, 330.0f);
        float f7 = rectF.right;
        this.f(canvas, "dsk:pclink_sound", new RectF(f7 - 112.0f, top, f7 - 22.0f, 40.0f + top), flag ? "On" : "Off", flag, new G0(this, flag, 0));
        float f8 = top + 54.0f;
        float top2 = f8 + 6.0f;
        float bottom = f8 + 50.0f;
        this.f(canvas, "dsk:other2", new RectF(x, top2, 224.0f + x, bottom), "Disconnect", false, new K0(this, 5));
        this.f(canvas, "dsk:newcode", new RectF(236.0f + x, top2, rectF.right - 22.0f, bottom), "New code", false, new K0(this, 8));
    }

    // Draws the browser window: tabs, navigation, address field, page or start tiles. Suggested name: drawBrowser.
    public final void o(Canvas canvas, RectF area, S0 win) {
        f0 browser = this.a.f9;
        if (browser == null || browser.y() == null) {
            this.L(canvas, "Starting the browser\u2026", area.centerX(), area.centerY(), 20.0f, this.n, false, Paint.Align.CENTER, 0.0f);
            return;
        }
        c0 tab = browser.y();
        boolean flag = f0.k(tab.b);
        boolean flag2 = this.a.D3 && this.a.s2.equals("url");
        float left = area.left + 8.0f;
        float top = area.top + 6.0f;
        int size = browser.i.size();
        float f = Math.min(230.0f, (area.width() - 70.0f) / (float) Math.max(1, size));
        int n = 0;
        while (n < size) {
            c0 tab2 = (c0) browser.i.get(n);
            float f2 = left + f;
            RectF tabRect = new RectF(left, top, f2 - 4.0f, 34.0f + top);
            this.a.w0(canvas, this.a.N3, a.f("dsk:tab:", n), tabRect, this.q, tab2 == tab ? this.j : 0, 0x26ffffff, new A0(this, browser, n, 0));
            this.L(canvas, tab2.c, tabRect.left + 12.0f, tabRect.centerY() + 6.0f, 15.0f, tab2 == tab ? this.m : this.n, false, Paint.Align.LEFT, tabRect.width() - 50.0f);
            if (size > 1) {
                float right = tabRect.right;
                RectF tabxRect = new RectF(right - 32.0f, tabRect.top, right, tabRect.bottom);
                this.a.w0(canvas, this.a.N3, a.f("dsk:tabx:", n), tabxRect, this.q, 0, 0x40ffffff, new A0(this, browser, n, 1));
                this.u(canvas, "close", tabxRect.centerX(), tabxRect.centerY(), 11.0f, this.n);
            }
            n++;
            left = f2;
        }
        this.v(canvas, "dsk:tabnew", new RectF(left + 2.0f, top, left + 38.0f, top + 34.0f), "plus", false, new I(browser, 9));
        float top2 = top + 40.0f;
        float left2 = area.left + 8.0f;
        String[] strs = new String[]{"left", "right", tab.g ? "close" : "reload"};
        for (int i = 0; i < 3; i++) {
            RectF navRect = new RectF(left2, top2, 42.0f + left2, top2 + 38.0f);
            boolean flag3 = i == 0 ? tab.e : i == 1 ? tab.f : true;
            this.a.w0(canvas, this.a.N3, a.f("dsk:nav:", i), navRect, this.q, 0, flag3 ? 0x30ffffff : 0, new B0(this, flag3, i, browser));
            this.u(canvas, strs[i], navRect.centerX(), navRect.centerY(), 20.0f, flag3 ? this.m : 0x55ffffff);
            left2 += 46.0f;
        }
        RectF urlRect = new RectF(left2 + 4.0f, top2, area.right - 10.0f, top2 + 38.0f);
        this.a.z6(canvas, urlRect.left, urlRect.top, urlRect.right, urlRect.bottom, 19.0f, this.i);
        this.a.C5(canvas, urlRect, 19.0f, flag2 ? this.l : 0x20ffffff, 1.6f);
        this.L(canvas, flag2 ? String.valueOf(this.a.L3).concat("|") : flag ? "Search or type an address" : tab.b.replaceFirst("^https?://(www\\.)?", ""), 18.0f + urlRect.left, urlRect.centerY() + 6.0f, 17.0f, !flag2 && flag ? this.n : this.m, false, Paint.Align.LEFT, urlRect.width() - 36.0f);
        this.a.i6(this.a.N3, "dsk:url", urlRect, new w0(this, 14));
        if (tab.g && tab.d < 100) {
            float left3 = area.left;
            this.a.z6(canvas, left3, top2 + 43.0f, area.width() * (float) Math.max(5, tab.d) / 100.0f + left3, top2 + 46.0f, 0.0f, this.l);
        }
        RectF rectF = new RectF(area.left, top2 + 46.0f, area.right, area.bottom);
        if (rectF.height() < 60.0f) {
            return;
        }
        int n2 = Math.min((int) rectF.width(), browser.a.a);
        int n3 = Math.min((int) rectF.height(), browser.a.b);
        if (!flag) {
            if (this.L != win) {
                browser.v(n2, n3);
            }
            Bitmap bitmap = browser.a.a();
            if (bitmap == null) {
                this.a.w1.setColor(-1);
                canvas.drawRect(rectF, this.a.w1);
            } else {
                float left4 = rectF.left;
                float top3 = rectF.top;
                canvas.drawBitmap(bitmap, new Rect(0, 0, n2, n3), new RectF(left4, top3, (float) n2 + left4, (float) n3 + top3), null);
            }
            browser.a.e(bitmap);
            float left5 = rectF.left;
            float top4 = rectF.top;
            this.a.i6(this.a.N3, "web", new RectF(left5, top4, (float) n2 + left5, (float) n3 + top4), null).l = true;
            return;
        }
        this.a.w1.setColor(this.o);
        canvas.drawRect(rectF, this.a.w1);
        String[][] strs2 = new String[][]{new String[]{"YouTube", "https://www.youtube.com"}, new String[]{"Google", "https://www.google.com"}, new String[]{"Wikipedia", "https://www.wikipedia.org"}, new String[]{"Reddit", "https://www.reddit.com"}, new String[]{"Twitch", "https://www.twitch.tv"}, new String[]{"GitHub", "https://github.com"}, new String[]{"SideQuest", "https://sidequestvr.com"}, new String[]{"Steam", "https://store.steampowered.com"}};
        float f3 = Math.min(210.0f, (rectF.width() - 80.0f) / 4.0f);
        float f4 = rectF.centerX() - 2.0f * f3;
        this.L(canvas, "Where to?", rectF.centerX(), rectF.top + 60.0f, 28.0f, this.m, true, Paint.Align.CENTER, 0.0f);
        for (int i2 = 0; i2 < 8; i2++) {
            String str = strs2[i2][1];
            int n4 = i2 % 4;
            float left6 = a.a((float) n4, f3, f4, 6.0f);
            float f5 = rectF.top;
            float f6 = (float) (i2 / 4) * 66.0f;
            RectF goRect = new RectF(left6, 90.0f + f5 + f6, (float) (n4 + 1) * f3 + f4 - 6.0f, f5 + 146.0f + f6);
            this.f(canvas, a.f("dsk:go:", i2), goRect, strs2[i2][0], false, new O(browser, str, 7));
        }
    }

    // Draws one window with its title bar and its content (photos, web, calc, files, notes, terminal). Suggested name: drawWindow.
    public final void p(Canvas canvas, RectF desk, S0 win, boolean front) {
        RectF rectF = win.c ? new RectF(0.0f, 0.0f, desk.width(), desk.height()) : win.b;
        if (!win.c) {
            float f = Math.min(rectF.width(), desk.width());
            float f2 = Math.max(120.0f - f, Math.min(desk.width() - 120.0f, rectF.left));
            float f3 = Math.max(0.0f, Math.min(desk.height() - 40.0f, rectF.top));
            rectF.set(f2, f3, f + f2, Math.min(rectF.height(), desk.height()) + f3);
        }
        RectF rectF2 = new RectF(rectF);
        rectF2.offset(desk.left, desk.top);
        String str = a.m("dsk:w:", win.a);
        boolean flag = win.c;
        float radius = flag ? 0.0f : this.q * 1.4f;
        if (!flag) {
            this.a.z6(canvas, rectF2.left - 5.0f, rectF2.top - 3.0f, rectF2.right + 5.0f, rectF2.bottom + 8.0f, radius + 5.0f, 0x38000000);
        }
        String concat;
        block15: {
            this.a.i6(this.a.N3, str, rectF2, null).i = T0.A0;
            this.a.z6(canvas, rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, radius, this.o);
            float top = rectF2.top;
            this.a.z6(canvas, rectF2.left, top, rectF2.right, top + 40.0f, radius, front ? this.p : this.o);
            float f4 = rectF2.left;
            float f5 = rectF2.top;
            this.c(canvas, new RectF(f4 + 10.0f, f5 + 9.0f, f4 + 32.0f, f5 + 31.0f), win.a);
            if (win.a.equals("web")) {
                f0 browser = this.a.f9;
                if (browser != null && browser.y() != null) {
                    concat = this.a.f9.y().c.concat("  -  Browser");
                    break block15;
                }
            }
            File file;
            if (win.a.equals("files")) {
                if (this.T.equals(T0.E0)) {
                    concat = "Files";
                    break block15;
                }
                file = this.T;
            } else if (!win.a.equals("photos") || this.d0 == null) {
                if (!win.a.equals("notes")) {
                    concat = win.a;
                    int indexOf = Arrays.asList(T0.C0).indexOf(concat);
                    if (indexOf < 0) {
                        break block15;
                    }
                    concat = T0.D0[indexOf];
                    break block15;
                }
                file = this.j0;
                if (file == null) {
                    concat = "Notes";
                    break block15;
                }
            } else {
                file = this.d0;
            }
            concat = file.getName();
        }
        this.L(canvas, concat, rectF2.left + 42.0f, rectF2.top + 27.0f, 17.0f, front ? this.m : this.n, true, Paint.Align.LEFT, rectF2.width() - 220.0f);
        int n = this.a.N3;
        String str2 = a.h(str, ":title");
        float top2 = rectF2.top;
        this.a.i6(n, str2, new RectF(rectF2.left, top2, rectF2.right - 150.0f, top2 + 40.0f), null).i = new P0(this, win, 0);
        String[] strs = new String[]{"close", win.c ? "restore" : "max", "min"};
        int n2 = 0;
        while (true) {
            int n3 = 0x30ffffff;
            if (n2 >= 3) {
                break;
            }
            float f6 = rectF2.right;
            int n4 = n2 + 1;
            float top3 = rectF2.top;
            RectF rectF3 = new RectF(f6 - (float) n4 * 48.0f, top3, f6 - (float) n2 * 48.0f, top3 + 40.0f);
            int n5 = this.a.N3;
            String str3 = a.n(str, ":", strs[n2]);
            float f7 = n2 != 0 || win.c ? 0.0f : radius;
            if (n2 == 0) {
                n3 = 0xffd03a30;
            }
            this.a.w0(canvas, n5, str3, rectF3, f7, 0, n3, new h(this, n2, win, 3));
            this.u(canvas, strs[n2], rectF3.centerX(), rectF3.centerY(), 16.0f, this.m);
            n2 = n4;
        }
        float f8 = 1.0f;
        float left = rectF2.left + 1.0f;
        float top4 = rectF2.top + 40.0f;
        float right = rectF2.right - 1.0f;
        float f9 = rectF2.bottom;
        if (win.c) {
            f8 = 0.0f;
        }
        RectF rectF4 = new RectF(left, top4, right, f9 - f8);
        int n6 = a.c(this.a.i1[this.a.N3], canvas, rectF4);
        String str4 = win.a;
        str4.getClass();
        switch (str4) {
            case "photos": {
                this.a.w1.setColor(0xff000000);
                canvas.drawRect(rectF4, this.a.w1);
                Bitmap bitmap = this.e0;
                if (bitmap == null) {
                    this.L(canvas, this.d0 == null ? "No pictures yet. Screenshots you take show up here." : "Opening\u2026", rectF4.centerX(), rectF4.centerY(), 20.0f, this.n, false, Paint.Align.CENTER, rectF4.width() - 60.0f);
                    if (this.d0 == null) {
                        break;
                    }
                } else {
                    float f10 = Math.min(rectF4.width() / (float) bitmap.getWidth(), rectF4.height() / (float) bitmap.getHeight());
                    float f11 = (float) bitmap.getWidth() * f10 / 2.0f;
                    float f12 = (float) bitmap.getHeight() * f10 / 2.0f;
                    canvas.drawBitmap(bitmap, null, new RectF(rectF4.centerX() - f11, rectF4.centerY() - f12, rectF4.centerX() + f11, rectF4.centerY() + f12), this.a.x1);
                }
                File[] files = this.f0;
                if (files.length >= 2) {
                    for (int i = 0; i < 2; i++) {
                        RectF phRect = i == 0 ? new RectF(rectF4.left + 14.0f, rectF4.centerY() - 32.0f, rectF4.left + 70.0f, rectF4.centerY() + 32.0f) : new RectF(rectF4.right - 70.0f, rectF4.centerY() - 32.0f, rectF4.right - 14.0f, rectF4.centerY() + 32.0f);
                        this.a.w0(canvas, this.a.N3, a.f("dsk:ph:", i), phRect, this.q * 2.0f, 0x90000000, 0x60ffffff, new H0(this, i == 0 ? -1 : 1, 2));
                        this.u(canvas, i == 0 ? "left" : "right", phRect.centerX(), phRect.centerY(), 26.0f, -1);
                    }
                    int n7 = Arrays.asList(files).indexOf(this.d0) + 1;
                    if (n7 > 0) {
                        this.a.z6(canvas, rectF4.centerX() - 60.0f, rectF4.bottom - 40.0f, rectF4.centerX() + 60.0f, rectF4.bottom - 10.0f, 15.0f, 0x90000000);
                        this.L(canvas, n7 + " of " + files.length, rectF4.centerX(), rectF4.bottom - 19.0f, 16.0f, -1, false, Paint.Align.CENTER, 0.0f);
                    }
                }
                break;
            }
            case "web": {
                this.o(canvas, rectF4, win);
                break;
            }
            case "calc": {
                float f13 = rectF4.top;
                RectF rectF5 = new RectF(rectF4.left + 10.0f, f13 + 6.0f, rectF4.right - 10.0f, f13 + 100.0f);
                Paint.Align align = Paint.Align.RIGHT;
                this.L(canvas, this.p0.isEmpty() ? "0" : this.p0, rectF5.right, rectF5.top + 34.0f, 24.0f, this.n, false, align, rectF5.width());
                String str5 = !this.q0.isEmpty() || this.p0.isEmpty() ? this.q0 : T0.q(this.p0);
                if (str5 == null) {
                    str5 = "";
                }
                this.L(canvas, str5, rectF5.right, rectF5.top + 84.0f, 40.0f, this.m, true, align, rectF5.width());
                String[] strs2 = new String[]{"C", "( )", "%", "\u00f7", "7", "8", "9", "\u00d7", "4", "5", "6", "\u2212", "1", "2", "3", "+", "0", ".", "\u232b", "="};
                float f14 = (rectF5.width() - 18.0f) / 4.0f;
                float f15 = (rectF4.bottom - rectF5.bottom - 10.0f - 24.0f) / 5.0f;
                for (int i2 = 0; i2 < 20; i2++) {
                    String str6 = strs2[i2];
                    int n8 = i2 % 4;
                    RectF cRect = new RectF(a.l(f14, 6.0f, (float) n8, rectF5.left), a.l(f15, 6.0f, (float) (i2 / 4), rectF5.bottom), 0.0f, 0.0f);
                    cRect.right = cRect.left + f14;
                    cRect.bottom = cRect.top + f15;
                    boolean flag2 = n8 == 3 || i2 < 4;
                    this.a.w0(canvas, this.a.N3, a.f("dsk:c:", i2), cRect, this.q, str6.equals("=") ? this.l : flag2 ? this.j : this.i, 0x38ffffff, new L0(this, str6, 0));
                    this.L(canvas, str6, cRect.centerX(), cRect.centerY() + 9.0f, 25.0f, this.m, flag2, Paint.Align.CENTER, 0.0f);
                }
                break;
            }
            case "files": {
                this.m(canvas, rectF4, win);
                break;
            }
            case "notes": {
                float f16 = Math.min(180.0f, rectF4.width() * 0.28f);
                float left2 = rectF4.left;
                this.a.z6(canvas, left2, rectF4.top, left2 + f16, rectF4.bottom, 0.0f, this.h);
                float top5 = rectF4.top + 10.0f;
                float f17 = rectF4.left;
                this.f(canvas, "dsk:nnew", new RectF(f17 + 8.0f, top5, f17 + f16 - 8.0f, top5 + 38.0f), "New note", false, new w0(this, 15));
                float top6 = top5 + 46.0f;
                for (int i3 = 0; i3 < this.g0.size() && top6 + 40.0f < rectF4.bottom; i3++) {
                    String trim;
                    boolean flag3;
                    RectF noteRect;
                    String str8;
                    block16: {
                        trim = ((StringBuilder) this.g0.get(i3)).toString().trim();
                        int indexOf2 = trim.indexOf(10);
                        flag3 = this.j0 == null && this.h0 == i3;
                        float f18 = rectF4.left;
                        noteRect = new RectF(f18 + 8.0f, top6, f18 + f16 - 8.0f, top6 + 38.0f);
                        this.a.w0(canvas, this.a.N3, a.f("dsk:note:", i3), noteRect, this.q, flag3 ? 0x38ffffff : 0, 0x20ffffff, new H0(this, i3, 0));
                        String str7;
                        if (trim.isEmpty()) {
                            str7 = "Empty note";
                        } else {
                            if (indexOf2 <= 0) {
                                str8 = trim;
                                break block16;
                            }
                            str7 = trim.substring(0, indexOf2);
                        }
                        str8 = str7;
                    }
                    this.L(canvas, str8, noteRect.left + 12.0f, noteRect.centerY() + 6.0f, 16.0f, trim.isEmpty() ? this.n : this.m, flag3, Paint.Align.LEFT, noteRect.width() - 20.0f);
                    top6 += 41.0f;
                }
                float f19 = rectF4.left + f16 + 10.0f;
                File file2 = this.j0;
                RectF rectF6;
                String str10;
                w0 ow0;
                String str9;
                if (file2 == null) {
                    float f20 = rectF4.right;
                    float f21 = rectF4.top;
                    rectF6 = new RectF(f20 - 134.0f, f21 + 8.0f, f20 - 10.0f, f21 + 46.0f);
                    ow0 = new w0(this, 18);
                    str9 = "dsk:ndel";
                    str10 = "Delete note";
                } else {
                    this.L(canvas, a.h(file2.getName(), this.l0 ? "  (not saved)" : ""), f19 + 4.0f, rectF4.top + 34.0f, 17.0f, this.n, false, Paint.Align.LEFT, rectF4.right - f19 - 200.0f);
                    float f22 = rectF4.right;
                    float f23 = rectF4.top;
                    this.f(canvas, "dsk:fsave", new RectF(f22 - 182.0f, f23 + 8.0f, f22 - 100.0f, f23 + 46.0f), "Save", this.l0, new w0(this, 16));
                    float f24 = rectF4.right;
                    float f25 = rectF4.top;
                    rectF6 = new RectF(f24 - 94.0f, f25 + 8.0f, f24 - 10.0f, f25 + 46.0f);
                    str10 = this.l0 ? "Discard" : "Close";
                    ow0 = new w0(this, 17);
                    str9 = "dsk:fclose";
                }
                this.f(canvas, str9, rectF6, str10, false, ow0);
                if (this.j0 == null) {
                    StringBuilder sb = this.o0;
                    if (sb != null && sb.length() > 0) {
                        float f26 = rectF4.right;
                        float f27 = rectF4.top;
                        this.f(canvas, "dsk:nundo", new RectF(f26 - 288.0f, f27 + 8.0f, f26 - 142.0f, f27 + 46.0f), "Undo delete", false, new w0(this, 19));
                    }
                }
                RectF listNotesRect = new RectF(f19 + 4.0f, rectF4.top + 56.0f, rectF4.right - 14.0f, rectF4.bottom - 8.0f);
                this.m0.setTypeface(this.r);
                this.m0.setTextSize(21.0f);
                this.m0.setColor(this.m);
                StringBuilder sb2 = this.j0 == null ? (StringBuilder) this.g0.get(this.h0) : this.k0;
                this.i0 = Math.max(0, Math.min(sb2.length(), this.i0));
                StaticLayout build = StaticLayout.Builder.obtain(sb2, 0, sb2.length(), this.m0, Math.max(60, (int) listNotesRect.width() - 12)).setLineSpacing(0.0f, 1.25f).setIncludePad(false).build();
                this.a.i6(this.a.N3, "dsk:list:notes", listNotesRect, null).j = true;
                win.f = Math.max(0.0f, (float) build.getHeight() + 30.0f - listNotesRect.height());
                int lineForOffset = build.getLineForOffset(this.i0);
                if (this.n0) {
                    this.n0 = false;
                    if ((float) build.getLineBottom(lineForOffset) - win.e > listNotesRect.height() - 6.0f) {
                        win.e = (float) build.getLineBottom(lineForOffset) - listNotesRect.height() + 6.0f;
                    }
                    if ((float) build.getLineTop(lineForOffset) < win.e) {
                        win.e = (float) build.getLineTop(lineForOffset);
                    }
                }
                float f28 = Math.max(0.0f, Math.min(win.e, win.f));
                win.e = f28;
                float f29 = listNotesRect.top - f28;
                this.a.i6(this.a.N3, "dsk:notearea", listNotesRect, new I0(this, listNotesRect, f29, build));
                canvas.save();
                canvas.clipRect(listNotesRect);
                canvas.translate(listNotesRect.left, f29);
                build.draw(canvas);
                boolean flag4 = this.a.D3 && this.a.s2.equals("desk_note");
                if (sb2.length() == 0 && !flag4) {
                    this.L(canvas, "Tap here and type", 0.0f, 22.0f, 21.0f, this.n, false, Paint.Align.LEFT, 0.0f);
                }
                if (flag4) {
                    float primaryHorizontal = build.getPrimaryHorizontal(this.i0);
                    this.a.w1.setColor(this.l);
                    canvas.drawRect(primaryHorizontal, (float) build.getLineTop(lineForOffset), primaryHorizontal + 2.5f, 26.0f + (float) build.getLineTop(lineForOffset), this.a.w1);
                }
                canvas.restore();
                this.G(canvas, listNotesRect, win);
                break;
            }
            default: {
                this.a.w1.setColor(0xff0a0d12);
                canvas.drawRect(rectF4, this.a.w1);
                float left3 = rectF4.left + 10.0f;
                float top7 = rectF4.bottom - 46.0f;
                RectF rectF7 = new RectF(rectF4.left + 12.0f, rectF4.top + 8.0f, rectF4.right - 6.0f, top7 - 8.0f);
                ArrayList arrayList;
                synchronized (this.s0) {
                    arrayList = new ArrayList(this.s0);
                }
                ArrayList arrayList2 = new ArrayList();
                int n9 = Math.max(20, (int) ((rectF7.width() - 14.0f) / this.a.X4("MMMMMMMMMM", 17.0f, Typeface.MONOSPACE) * 10.0f));
                int size = arrayList.size();
                int n10 = 0;
                while (n10 < size) {
                    Object obj = arrayList.get(n10);
                    n10++;
                    String str11 = (String) obj;
                    int n11 = 0;
                    while (n11 == 0 || n11 < str11.length()) {
                        int n12 = n11 + n9;
                        arrayList2.add(str11.substring(n11, Math.min(str11.length(), n12)));
                        n11 = n12;
                    }
                    continue;
                }
                this.x(rectF7, (float) arrayList2.size() * 23.0f + 6.0f, win);
                canvas.save();
                canvas.clipRect(rectF7);
                int n13 = 0;
                while (n13 < arrayList2.size()) {
                    float f30 = rectF7.top;
                    int n14 = n13 + 1;
                    float f31 = (float) n14 * 23.0f + f30 - win.e;
                    if (!(f31 < f30) && !(f31 > rectF7.bottom + 23.0f)) {
                        this.a.f8(canvas, (String) arrayList2.get(n13), rectF7.left, f31 - 5.0f, 17.0f, ((String) arrayList2.get(n13)).startsWith(this.w0 + " $") ? 0xff7fd18a : 0xffd6dce4, Typeface.MONOSPACE, Paint.Align.LEFT, 0.0f);
                    }
                    n13 = n14;
                }
                this.G(canvas, rectF7, win);
                canvas.restore();
                boolean flag5 = this.a.D3 && this.a.s2.equals("desk_term");
                float right2 = rectF4.right - 10.0f;
                float bottom = top7 + 38.0f;
                RectF trunRect = new RectF(right2 - 84.0f, top7, right2, bottom);
                this.f(canvas, "dsk:trun", trunRect, this.x0 != null ? "Stop" : "Run", true, new K0(this, 2));
                float f32 = trunRect.left;
                this.v(canvas, "dsk:tup", new RectF(f32 - 50.0f, top7, f32 - 6.0f, bottom), "up", false, new K0(this, 3));
                RectF tlineRect = new RectF(left3, top7, trunRect.left - 56.0f, bottom);
                this.a.z6(canvas, tlineRect.left, tlineRect.top, tlineRect.right, tlineRect.bottom, this.q, 0xff161c24);
                this.a.C5(canvas, tlineRect, this.q, flag5 ? this.l : 0x30ffffff, 1.6f);
                this.a.f8(canvas, a.i("$ ", String.valueOf(this.t0), flag5 ? "|" : ""), tlineRect.left + 12.0f, tlineRect.centerY() + 6.0f, 17.0f, -1, Typeface.MONOSPACE, Paint.Align.LEFT, tlineRect.width() - 20.0f);
                this.a.i6(this.a.N3, "dsk:tline", tlineRect, new K0(this, 4));
                break;
            }
        }
        canvas.restore();
        this.a.D0(this.a.N3, n6, rectF4);
        if (!win.c) {
            this.a.C5(canvas, rectF2, radius, front ? 0x55ffffff : 0x28ffffff, 1.4f);
            float f33 = rectF2.right;
            float f34 = rectF2.bottom;
            RectF rectF8 = new RectF(f33 - 34.0f, f34 - 34.0f, f33 + 10.0f, f34 + 10.0f);
            this.a.i6(this.a.N3, a.h(str, ":size"), rectF8, null).i = new P0(this, win, 1);
            this.a.w1.setColor(this.a.a4(str + ":size") ? -1 : 0x80ffffff);
            for (int i4 = 0; i4 < 3; i4++) {
                for (int j = 0; j <= i4; j++) {
                    canvas.drawCircle(rectF2.right - 7.0f - (float) j * 6.0f, rectF2.bottom - 7.0f - (float) (2 - i4) * 6.0f, 1.6f, this.a.w1);
                }
            }
        }
        if (front) {
            return;
        }
        this.a.i6(this.a.N3, a.h(str, ":raise"), rectF2, new O(this, win, 3));
    }

    // Finds the window of an app id. Suggested name: findWindow.
    public final S0 r(String str) {
        int size = this.I.size();
        int n = 0;
        while (n < size) {
            Object obj = this.I.get(n);
            n++;
            S0 win = (S0) obj;
            if (win.a.equals(str)) {
                return win;
            }
        }
        return null;
    }

    // Accepts the name field: makes a folder or renames the selected file. Suggested name: acceptName.
    public final void s() {
        String trim = this.c0.toString().trim();
        this.a.E0();
        this.Y = false;
        if (trim.isEmpty() || trim.contains("/") || trim.equals(".") || trim.equals("..")) {
            this.a.U6("That name can't be used");
            return;
        }
        File file = new File(this.T, trim);
        File file2 = this.U;
        if (file.exists()) {
            this.a.U6("There is already a \"" + trim + "\" here");
            return;
        }
        if (this.Z) {
            this.O(new D0(file, 0), "Created ".concat(trim), "Couldn't create that folder");
            return;
        }
        if (file2 == null) {
            return;
        }
        this.O(new E0(file2, file), "Renamed to ".concat(trim), "Couldn't rename that");
    }

    // Gives the front window that is not minimized. Suggested name: frontWindow.
    public final S0 t() {
        for (int i = this.I.size() - 1; i >= 0; i--) {
            if (!((S0) this.I.get(i)).d) {
                return (S0) this.I.get(i);
            }
        }
        return null;
    }

    // Draws a small icon by name, from a picture or as a line drawing. Suggested name: drawGlyph.
    public final void u(Canvas canvas, String icon, float cx, float cy, float size, int color) {
        float f = cy;
        icon.getClass();
        int i = -1;
        switch (icon) {
            case "photos": {
                this.a.M1(canvas, "view_gallery_filled_24", cx, cy, size, color);
                return;
            }
            case "pc": {
                this.a.M1(canvas, "desktop_filled_24", cx, cy, size, color);
                return;
            }
            case "web": {
                this.a.M1(canvas, "internet_filled_24", cx, cy, size, color);
                return;
            }
            case "file": {
                this.a.M1(canvas, "file_filled_24", cx, cy, size, color);
                return;
            }
            case "gear": {
                this.a.M1(canvas, "settings_filled_24", cx, cy, size, color);
                return;
            }
            case "keyboard": {
                this.a.K2(canvas, cx, f, size, color);
                return;
            }
            default: {
                float f2 = size / 2.0f;
                this.y0.setColor(color);
                this.y0.setStyle(Paint.Style.STROKE);
                this.y0.setStrokeWidth(Math.max(1.6f, size * 0.1f));
                this.y0.setStrokeCap(Paint.Cap.ROUND);
                this.y0.setStrokeJoin(Paint.Join.ROUND);
                Path path = new Path();
                block17: {
                    float f9;
                    float f10;
                    block18: {
                        float f32;
                        block19: {
                            float f33;
                            block20: {
                                block21: {
                                    float f15;
                                    switch (icon) {
                                        case "reload": {
                                            float f3 = 0.7f * f2;
                                            path.addArc(cx - f3, f - f3, cx + f3, f + f3, -40.0f, 290.0f);
                                            path.moveTo(0.75f * f2 + cx, f - 0.85f * f2);
                                            path.lineTo(0.6f * f2 + cx, f - 0.35f * f2);
                                            path.lineTo(0.1f * f2 + cx, f - f2 * 0.4f);
                                            break block17;
                                        }
                                        case "window": {
                                            float f4 = 0.85f * f2;
                                            float f5 = cx - f4;
                                            float f6 = 0.7f * f2;
                                            float f7 = cx + f4;
                                            float f8 = f2 * 0.15f;
                                            path.addRoundRect(f5, f - f6, f7, f + f6, f8, f8, Path.Direction.CW);
                                            f9 = f7;
                                            f10 = f - f2 * 0.3f;
                                            path.moveTo(f5, f10);
                                            break block18;
                                        }
                                        case "up": {
                                            float f11 = 0.55f * f2;
                                            float f12 = f - 0.05f * f2;
                                            path.moveTo(cx - f11, f12);
                                            path.lineTo(cx, f - 0.65f * f2);
                                            path.lineTo(cx + f11, f12);
                                            path.moveTo(cx, f - 0.6f * f2);
                                            path.lineTo(cx, f2 * 0.7f + f);
                                            break block17;
                                        }
                                        case "max": {
                                            float f13 = f2 * 0.7f;
                                            path.addRect(cx - f13, f - f13, cx + f13, f + f13, Path.Direction.CW);
                                            break block17;
                                        }
                                        case "min": {
                                            float f14 = f2 * 0.7f;
                                            path.moveTo(cx - f14, f);
                                            f15 = cx + f14;
                                            break;
                                        }
                                        case "calc": {
                                            float f16 = 0.8f * f2;
                                            float f17 = 0.45f * f2;
                                            float f18 = f - f17;
                                            path.moveTo(cx - f16, f18);
                                            float f19 = 0.1f * f2;
                                            path.lineTo(cx - f19, f18);
                                            float f20 = cx - f17;
                                            path.moveTo(f20, f - f16);
                                            path.lineTo(f20, f - f19);
                                            float f21 = 0.2f * f2;
                                            float f22 = cx + f21;
                                            path.moveTo(f22, f18);
                                            float f23 = cx + f16;
                                            path.lineTo(f23, f18);
                                            float f24 = 0.7f * f2;
                                            float f25 = cx - f24;
                                            float f26 = f + f21;
                                            path.moveTo(f25, f26);
                                            float f27 = cx - f21;
                                            float f28 = f + f24;
                                            path.lineTo(f27, f28);
                                            path.moveTo(f27, f26);
                                            path.lineTo(f25, f28);
                                            float f29 = 0.3f * f2 + f;
                                            path.moveTo(f22, f29);
                                            path.lineTo(f23, f29);
                                            float f30 = f2 * 0.6f + f;
                                            path.moveTo(f22, f30);
                                            path.lineTo(f23, f30);
                                            break block17;
                                        }
                                        case "left": {
                                            float f31 = 0.35f * f2;
                                            f9 = cx + f31;
                                            f32 = f2 * 0.7f;
                                            path.moveTo(f9, f - f32);
                                            f33 = cx - f31;
                                            break block20;
                                        }
                                        case "play": {
                                            float f34 = cx - 0.45f * f2;
                                            float f35 = f2 * 0.7f;
                                            path.moveTo(f34, f - f35);
                                            path.lineTo(cx + f35, f);
                                            path.lineTo(f34, f + f35);
                                            break block21;
                                        }
                                        case "plus": {
                                            float f36 = f2 * 0.7f;
                                            path.moveTo(cx - f36, f);
                                            path.lineTo(cx + f36, f);
                                            path.moveTo(cx, f - f36);
                                            path.lineTo(cx, f + f36);
                                            break block17;
                                        }
                                        case "term": {
                                            float f37 = 0.75f * f2;
                                            float f38 = cx - f37;
                                            float f39 = 0.55f * f2;
                                            path.moveTo(f38, f - f39);
                                            path.lineTo(cx - 0.15f * f2, f);
                                            f10 = f + f39;
                                            path.lineTo(f38, f10);
                                            path.moveTo(f2 * 0.05f + cx, f10);
                                            f9 = cx + f37;
                                            break block18;
                                        }
                                        case "close": {
                                            float f40 = f2 * 0.7f;
                                            f15 = cx - f40;
                                            float f41 = f - f40;
                                            path.moveTo(f15, f41);
                                            float f42 = cx + f40;
                                            f += f40;
                                            path.lineTo(f42, f);
                                            path.moveTo(f42, f41);
                                            break;
                                        }
                                        case "files": {
                                            float f43 = 0.85f * f2;
                                            float f44 = cx - f43;
                                            float f45 = 0.65f * f2;
                                            float f46 = f + f45;
                                            path.moveTo(f44, f46);
                                            float f47 = f - f45;
                                            path.lineTo(f44, f47);
                                            path.lineTo(cx - 0.25f * f2, f47);
                                            float f48 = f - f2 * 0.35f;
                                            path.lineTo(cx, f48);
                                            float f49 = cx + f43;
                                            path.lineTo(f49, f48);
                                            path.lineTo(f49, f46);
                                            break block21;
                                        }
                                        case "notes": {
                                            float f50 = 0.65f * f2;
                                            float f51 = 0.85f * f2;
                                            float f52 = f2 * 0.12f;
                                            path.addRoundRect(cx - f50, f - f51, cx + f50, f + f51, f52, f52, Path.Direction.CW);
                                            for (; i < 2; i++) {
                                                float f53 = (float) i * f2 * 0.4f + f;
                                                path.moveTo(cx - f2 * 0.3f, f53);
                                                path.lineTo((i == 1 ? 0.0f : 0.3f) * f2 + cx, f53);
                                            }
                                            break block17;
                                        }
                                        case "right": {
                                            float f54 = 0.35f * f2;
                                            f9 = cx - f54;
                                            f32 = f2 * 0.7f;
                                            path.moveTo(f9, f - f32);
                                            f33 = cx + f54;
                                            break block20;
                                        }
                                        case "restore": {
                                            float f55 = f2 * 0.8f;
                                            f32 = f2 * 0.4f;
                                            path.addRect(cx - f55, f - f32, cx + f32, f + f55, Path.Direction.CW);
                                            float f56 = f - f55;
                                            path.moveTo(cx - f32, f56);
                                            f9 = f55 + cx;
                                            path.lineTo(f9, f56);
                                            break block19;
                                        }
                                        default: {
                                            path.addCircle(cx, f, f2 * 0.5f, Path.Direction.CW);
                                            break block17;
                                        }
                                    }
                                    path.lineTo(f15, f);
                                    break block17;
                                }
                                path.close();
                                break block17;
                            }
                            path.lineTo(f33, f);
                        }
                        f10 = f + f32;
                    }
                    path.lineTo(f9, f10);
                }
                canvas.drawPath(path, this.y0);
                return;
            }
        }
    }

    // Draws an icon button. Suggested name: drawIconButton.
    public final void v(Canvas canvas, String hitId, RectF rect, String icon, boolean active, Runnable action) {
        this.a.w0(canvas, this.a.N3, hitId, rect, this.q, active ? this.l : this.j, active ? 0x33ffffff : this.k, new C0(this, action, 0));
        this.u(canvas, icon, rect.centerX(), rect.centerY(), 24.0f, this.m);
    }

    // Runs something on the main thread. Suggested name: post.
    public final void w(Runnable runnable) {
        this.a.P5(new C0(this, runnable, 1));
    }

    // Makes a list area scrollable and limits the scroll position. Suggested name: setScrollArea.
    public final void x(RectF rect, float contentHeight, S0 win) {
        this.a.i6(this.a.N3, a.m("dsk:list:", win.a), rect, null).j = true;
        float f = Math.max(0.0f, contentHeight - rect.height());
        win.f = f;
        win.e = Math.max(0.0f, Math.min(win.e, f));
    }

    // Opens a folder in the file window; the list loads on a thread. Suggested name: openFolder.
    public final void y(File file) {
        this.T = file;
        this.U = null;
        this.X = false;
        this.Y = false;
        new Thread(new F0(this, file, 3), "desk-files").start();
    }

    // Opens the window of an app id, or shows it again. Suggested name: openWindow.
    public final void z(String str) {
        this.e = 0;
        S0 win = this.r(str);
        if (win == null) {
            float f = str.equals("calc") ? 330.0f : !str.equals("notes") && !str.equals("term") ? 980.0f : 760.0f;
            float f2 = str.equals("calc") ? 480.0f : 540.0f;
            float f3 = (float) (this.I.size() % 5) * 34.0f;
            float left = Math.min(140.0f + f3, Math.max(0.0f, this.J - f));
            float top = Math.min(f3 + 24.0f, Math.max(0.0f, this.K - f2));
            S0 win2 = new S0(new RectF(left, top, f + left, Math.min(f2, this.K) + top), str);
            this.I.add(win2);
            win = win2;
        }
        win.d = false;
        this.C(win);
        if (str.equals("files")) {
            this.y(this.T);
        }
        if (str.equals("photos") && this.d0 == null) {
            this.d0 = null;
            this.e0 = null;
            new Thread(new F0(this, null, 0), "desk-photos").start();
        }
        this.F();
        this.i();
    }
}
