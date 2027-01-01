package o;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.SystemClock;
import android.provider.Settings;
import com.stormwiwormpi.metulas.NotifListener;
import com.stormwiwormpi.metulas.ReturnService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Random;

// First setup ("new user experience"). Suggested name: FirstSetup.
// b: 0 = off, 1 = Metulas setup (account, permissions, menu choice), 2 = setup film of the chosen menu version.
// Steps (O2.a): 1 Meta logo, 2 headset update film, 3 health and safety film, 4 create boundary, 6 avatar and mirror, 10 charging film,
// 11 controller batteries, 12 controller orientation, 13 clarity and lens spacing, 14 and 16 film with side text, 15 stay seated, 17 controller navigation,
// 18 no Wi-Fi, 20 to 25 mostly v17 (20 fit film, 21 language, 22 welcome, 23 text card, 24 update carousel, 25 lens distance), 30 to 35 v1
// (30 language, 31 phone app, 32 updating, 33 fit film, 34 safety warning, 35 Guardian card).
// Menu versions (J4.r): 0 v44, 1 v57, 2 v17, 3 v1, 4 Home 1.0, 5 Rift Core 2.0, 6 SteamVR 2.0, 7 v50.
public final class P2 {
    public static final String[] A; // v17 update carousel: films
    public static final String[][] B; // v17 update carousel: title and text
    public static final String[] C; // language names
    public static final Object[][] y; // v17 safety film captions: text, start s, end s
    public static final Object[][] z; // safety film captions of the other versions: text, start s, end s
    public final J4 a; // main shell
    public int b; // mode: 0 off, 1 Metulas setup, 2 setup film
    public int c; // page of the Metulas setup: 0 account, 1 permissions, 2 menu
    public int d; // chosen menu version, -1 = none
    public O2[] e; // steps of the setup film
    public int f; // index of the current step
    public double g; // start time of the step (J4.F1, seconds)
    public String h; // asset path of the film that plays, "" = none
    public boolean i; // update sound already played
    public MediaPlayer j; // sound player
    public int k; // last environment index from r()
    public float l; // environment brightness, see G
    public double m; // time of the last drawing
    public boolean n; // update check of steps 2, 24 and 32 (J4.B0) already started
    public final Typeface o; // light font
    public final Typeface p; // regular font
    public final Typeface q; // medium font
    public final HashMap r; // picture cache
    public double s; // start time of the fade, -1 = not started
    public int t; // step the fade belongs to
    public boolean u; // not read in this class
    public int v; // carousel page (v17)
    public int w; // previous carousel page
    public double x; // time of the carousel page change

    // Tables: safety captions, carousel films and texts, language names.
    static {
        Float float2 = Float.valueOf(1.0f);
        Float float3 = Float.valueOf(9.0f);
        Float float4 = Float.valueOf(22.0f);
        Float float5 = Float.valueOf(34.0f);
        Float float6 = Float.valueOf(39.0f);
        P2.y = new Object[][]{new Object[]{"Oculus Quest Safety", float2, float3}, new Object[]{"Clear a Safe Play Area", float3, float4}, new Object[]{"Set a Guardian Boundary", float4, float5}, new Object[]{"Designed for Ages 13 and Up", float5, float6}, new Object[]{"Choose Appropriate Content", float6, Float.valueOf(52.0f)}};
        P2.z = new Object[][]{new Object[]{"Review safety guide and online resources", float2, Float.valueOf(5.0f)}, new Object[]{"Designed for ages 13 and up", Float.valueOf(6.0f), float3}, new Object[]{"Choose safe surroundings and clear your play area", Float.valueOf(12.0f), Float.valueOf(16.0f)}, new Object[]{"Use only indoors", Float.valueOf(17.0f), Float.valueOf(21.0f)}, new Object[]{"Set a Guardian boundary", float4, Float.valueOf(26.0f)}, new Object[]{"Choose appropriate content", Float.valueOf(28.0f), Float.valueOf(33.0f)}};
        P2.A = new String[]{"headset_update.mp4", "twilight_upsell.mp4", "clear_space.mp4", "charge.mp4"};
        P2.B = new String[][]{new String[]{"Your Headset is Updating", "It will restart and play a sound when the update is complete."}, new String[]{"Download the Oculus App", "Discover games and experiences to try with friends."}, new String[]{"Clear a Play Area", "Some experiences require a 2 x 2 meter space."}, new String[]{"You Can Remove Your Headset", "The update may take a few minutes. Keep the headset plugged in and charging."}};
        P2.C = new String[]{"English", "\u010ce\u0161tina", "Dansk", "Deutsch", "\u0395\u03bb\u03bb\u03b7\u03bd\u03b9\u03ba\u03ac", "English (UK)", "Espa\u00f1ol", "Suomi", "Fran\u00e7ais", "Italiano", "\u65e5\u672c\u8a9e", "\ud55c\uad6d\uc5b4", "Norsk", "Nederlands", "Polski", "Portugu\u00eas (Brasil)", "Portugu\u00eas (Portugal)", "Rom\u00e2n\u0103", "\u0420\u0443\u0441\u0441\u043a\u0438\u0439", "Svenska", "T\u00fcrk\u00e7e", "Ti\u1ebfng Vi\u1ec7t", "\u4e2d\u6587(\u9999\u6e2f)", "\u4e2d\u6587(\u53f0\u7063)"};
    }

    // Creates the setup for the shell. Keeps the three fonts.
    public P2(J4 shell) {
        this.d = -1;
        this.e = new O2[0];
        this.h = "";
        this.k = -1;
        this.l = 1.0f;
        this.o = Typeface.create("sans-serif-light", 0);
        this.p = Typeface.create("sans-serif", 0);
        this.q = Typeface.create("sans-serif-medium", 0);
        this.r = new HashMap();
        this.s = -1.0;
        this.t = -1;
        this.u = true;
        this.x = -9.0;
        this.a = shell;
    }

    // Fills a rectangle with a linear gradient. Suggested name: fillGradient.
    public static void J(Canvas canvas, RectF rect, float x0, float y0, float x1, float y1, int color0, int color1) {
        Paint paint = new Paint();
        paint.setShader(new LinearGradient(x0, y0, x1, y1, color0, color1, Shader.TileMode.CLAMP));
        canvas.drawRect(rect, paint);
    }

    // True for the steps that wait for the headset update (2, 24, 32). Suggested name: isUpdateStep.
    public static boolean O(O2 step) {
        int n = step.a;
        if (n == 2 || n == 24) {
            return true;
        }
        return n == 32;
    }

    // Writes "setup finished" to the preferences. Suggested name: markFinished.
    public static void j(SharedPreferences prefs) {
        prefs.edit().putBoolean("welcomed", true).putBoolean("usage_asked", true).putBoolean("setup_again", false).putInt("setup_ver", -1).putInt("setup_step", 0).putInt("setup_page", 0).commit();
    }

    // LEFT OUT: Rift and Home 1.0. Method k(Canvas, float, float, float, float) draws a dashed pointer line; only q and x call it.

    // True if the Metulas setup must still run: no menu chosen and not welcomed, or no name and no guest mode. Suggested name: isNeeded.
    public static boolean w(SharedPreferences prefs) {
        if (prefs.getInt("setup_ver", -1) >= 0) {
            return false;
        }
        if (!prefs.getBoolean("welcomed", false)) {
            return true;
        }
        return prefs.getString("profile_name", "").trim().isEmpty() && !prefs.getBoolean("guest_mode", false);
    }

    // Makes a step of type 0 with a layout number in O2.g; only the Rift and Home 1.0 steps use it. Suggested name: riftStep.
    public static O2 z(int layout, String title, String text, String media, String nextLabel, String otherLabel) {
        O2 o2 = new O2(0, title, text, media, nextLabel, otherLabel);
        o2.g = layout;
        return o2;
    }

    // Loads a picture from assets setup/ (path with "/") or setup/quest/ and caches it, also a failed load. Suggested name: loadPicture.
    public final Bitmap A(String name) {
        HashMap hashMap = this.r;
        Bitmap bitmap = (Bitmap) hashMap.get(name);
        if (bitmap != null || hashMap.containsKey(name)) {
            return bitmap;
        }
        try {
            byte[] bytes = z5.K(this.a.X0, name.indexOf(47) >= 0 ? "setup/".concat(name) : "setup/quest/".concat(name));
            bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Throwable caught) {
        }
        hashMap.put(name, bitmap);
        return bitmap;
    }

    // Draws a rounded button of the Metulas setup: white (primary), dark with an outline, or greyed out. Suggested name: drawSetupButton.
    public final void B(Canvas canvas, String hitId, RectF rect, String label, boolean primary, boolean enabled, Runnable onClick) {
        float radius = rect.height() / 2.0f;
        int color = enabled ? (primary ? 0xfff2f3f5 : 0xff17191d) : 0xff1c1e22;
        int hoverColor = enabled ? (primary ? -1 : 0xff23262c) : 0xff1c1e22;
        if (!enabled) {
            onClick = null;
        }
        this.a.w0(canvas, 2, hitId, rect, radius, color, hoverColor, onClick);
        if (!primary && enabled) {
            this.a.C5(canvas, rect, rect.height() / 2.0f, 0xff2b2f36, 1.5f);
        }
        this.a.f8(canvas, label, rect.centerX(), rect.centerY() + 7.5f, 21.0f, enabled ? (primary ? 0xff0b0c0e : 0xfff2f3f5) : 0xff5b6068, this.q, Paint.Align.CENTER, rect.width() - 24.0f);
    }

    // Draws a picture centred at a point with a given width. Suggested name: drawPictureCentered.
    public final void C(Canvas canvas, String name, float centerX, float centerY, float width) {
        Bitmap bitmap = this.A(name);
        if (bitmap == null) {
            return;
        }
        float f = width / 2.0f;
        float f2 = (float) bitmap.getHeight() * width / (float) bitmap.getWidth() / 2.0f;
        canvas.drawBitmap(bitmap, null, new RectF(centerX - f, centerY - f2, centerX + f, centerY + f2), new Paint(2));
    }

    // Draws the blue button "su:next" with a label, or with an arrow when the label is null. Suggested name: drawNextButton.
    public final void D(Canvas canvas, RectF rect, String label, boolean enabled, Runnable onClick) {
        J4 j4 = this.a;
        float radius = j4.x6() ? 40.0f : 8.0f;
        int color = j4.i;
        int hoverColor = j4.j;
        if (!enabled) {
            onClick = null;
        }
        j4.w0(canvas, 2, "su:next", rect, radius, color, hoverColor, onClick);
        if (label != null) {
            this.a.f8(canvas, label, rect.centerX(), rect.centerY() + 10.0f, 28.0f, -1, j4.A1, Paint.Align.CENTER, rect.width() - 48.0f);
            return;
        }
        Paint paint = new Paint(1);
        paint.setColor(-1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4.0f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        float centerX = rect.centerX();
        float centerY = rect.centerY();
        float x2 = centerX + 16.0f;
        canvas.drawLine(centerX - 16.0f, centerY, x2, centerY, paint);
        Path path = new Path();
        float startX = centerX + 4.0f;
        path.moveTo(startX, centerY - 12.0f);
        path.lineTo(x2, centerY);
        path.lineTo(startX, centerY + 12.0f);
        canvas.drawPath(path, paint);
    }

    // LEFT OUT: Rift and Home 1.0. Method E(String) loads a picture from assets setup/rift/; only q calls it.

    // Plays a sound from the assets with its own MediaPlayer. Suggested name: playSound.
    public final void F(String assetPath) {
        try {
            MediaPlayer mediaPlayer = this.j;
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            MediaPlayer mediaPlayer2 = new MediaPlayer();
            this.j = mediaPlayer2;
            mediaPlayer2.setDataSource(z5.g(this.a.X0, assetPath));
            this.j.setOnPreparedListener(new p1());
            this.j.prepareAsync();
        } catch (Throwable caught) {
        }
    }

    // Moves the environment brightness l towards its target: up in 0.8 s, down in 0.4 s; always 0 in mode 1. Suggested name: stepBrightness.
    public final float G(float deltaSeconds) {
        float f = this.b == 0 ? 1.0f : this.r() >= 0 ? 1.0f : 0.0f;
        if (this.b == 1) {
            this.l = 0.0f;
        } else {
            float f2 = this.l;
            this.l = f > f2 ? Math.min(f, deltaSeconds / 0.8f + f2) : Math.max(f, f2 - deltaSeconds / 0.4f);
        }
        return this.l;
    }

    // Environment index to show: the last one from r(), otherwise the given one. Suggested name: environmentIndex.
    public final int H(int fallback) {
        int n = this.r();
        if (n >= 0) {
            this.k = n;
        }
        int n2 = this.k;
        if (n2 < 0) {
            return fallback;
        }
        return n2;
    }

    // Breaks a text into lines at spaces for a maximum width. Suggested name: wrapText.
    public final ArrayList I(float maxWidth, float textSize, Typeface font, String text) {
        ArrayList arrayList = new ArrayList();
        String[] split = text.split(" ");
        int count = split.length;
        String text2 = "";
        int n = 0;
        while (n < count) {
            String text3 = split[n];
            String text4 = text2.isEmpty() ? text3 : a.n(text2, " ", text3);
            if (!text2.isEmpty() && this.a.X4(text4, textSize, font) > maxWidth) {
                arrayList.add(text2);
                text4 = text3;
            }
            n++;
            text2 = text4;
        }
        if (text2.isEmpty()) {
            return arrayList;
        }
        arrayList.add(text2);
        return arrayList;
    }

    // Fade-in value 0 to 1 of the current step; starts when the argument is true and takes 0.5 s. Suggested name: fadeIn.
    public final float K(boolean start) {
        int n = this.f;
        if (this.t != n) {
            this.t = n;
            this.s = -1.0;
        }
        J4 j4 = this.a;
        if (start && this.s < 0.0) {
            this.s = j4.F1;
        }
        double d = this.s;
        if (!(d < 0.0)) {
            return (float) Math.max(0.0, Math.min(1.0, (j4.F1 - d) / 0.5));
        }
        return 0.0f;
    }

    // Draws text lines below each other and returns the bottom. Suggested name: drawLines.
    public final float L(Canvas canvas, ArrayList lines, float x, float top, float textSize, float lineHeight, int color, Typeface font, Paint.Align align) {
        int size = lines.size();
        int n = 0;
        while (n < size) {
            Object object = lines.get(n);
            n++;
            this.a.f8(canvas, (String) object, x, 0.36f * textSize + (0.5f * lineHeight + top), textSize, color, font, align, 0.0f);
            top += lineHeight;
        }
        return top;
    }

    // Called each frame: moves on to the next step when its film or its time is over, otherwise redraws the window every 0.1 s. Suggested name: update.
    public final void M() {
        int n = this.b;
        if (n == 0) {
            return;
        }
        L66: {
            if (n == 2) {
                L17: {
                    O2 o2;
                    double elapsed;
                    L18: {
                        o2 = this.e[this.f];
                        J4 j4 = this.a;
                        elapsed = j4.F1 - this.g;
                        if (o2.a == 18) {
                            try {
                                ConnectivityManager connectivity = (ConnectivityManager) j4.X0.getSystemService("connectivity");
                                NetworkCapabilities networkCapabilities = connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());
                                if (networkCapabilities == null || !networkCapabilities.hasCapability(12)) {
                                    break L18;
                                }
                            } catch (Throwable caught) {
                                break L17;
                            }
                            break L17;
                        }
                    }
                    if (P2.O(o2) && !this.n) {
                        this.n = true;
                        this.a.B0();
                    }
                    int n2 = o2.a;
                    if ((n2 != 1 || !(elapsed > 5.6)) && (n2 != 10 || this.a.b4 >= 0 && this.a.b4 < 35 && !this.a.c4 && !this.a.s)) {
                        if (o2.a == 2 && elapsed > 8.0 && !this.a.C6) {
                            if (!this.i) {
                                this.i = true;
                                this.F("setup/quest/update_complete.ogg");
                            }
                            if (elapsed > 9.5) {
                                break L17;
                            }
                        }
                        int n3 = o2.a;
                        if (n3 != 20 && n3 != 33 || (!this.a.c0.c("setup/" + o2.d) || !this.a.c0.d && !this.a.c0.e || !(elapsed > 1.0)) && !(elapsed > 60.0)) {
                            if (o2.a == 24 && (this.a.c0.c("setup/v17/" + P2.A[this.v]) && (this.a.c0.e || this.a.c0.k > 0 && this.a.c0.k - this.a.c0.n < 1000) || this.a.F1 - this.x > 45.0) && this.a.F1 - this.x > 2.0) {
                                this.g(1);
                            }
                            int n4 = o2.a;
                            if ((n4 != 31 || !(elapsed > 14.0)) && (n4 != 32 || !(elapsed > 9.0) || this.a.C6)) {
                                break L66;
                            }
                        }
                    }
                }
                this.N(this.f + 1);
                return;
            }
        }
        J4 j42 = this.a;
        if (!(j42.F1 - this.m > 0.1)) {
            return;
        }
        j42.R4(2);
    }

    // Goes to a step; after the last one it ends the setup and opens the home menu. Suggested name: goToStep.
    public final void N(int step) {
        if (step < this.e.length) {
            this.f = Math.max(0, step);
            J4 j4 = this.a;
            this.g = j4.F1;
            this.i = false;
            this.w = 0;
            this.v = 0;
            this.x = -9.0;
            j4.a1.edit().putInt("setup_step", this.f).apply();
            this.a.R4(2);
            return;
        }
        this.b = 0;
        if (this.a.r == 3) {
            this.F("setup/v1/sfx_nux_ending.ogg");
        }
        this.h = "";
        this.a.c0.g();
        P2.j(this.a.a1);
        J4 j42 = this.a;
        I4 i4 = j42.M3[0];
        D4 d4 = D4.a;
        j42.R1 = d4;
        i4.a = d4;
        j42.d0();
        if (!j42.C4() && !j42.x4()) {
            j42.x5(d4);
        }
        j42.V4();
        int[] ints = J4.L9;
        for (int i = 0; i < 3; i++) {
            j42.R4(ints[i]);
        }
        j42.R4(1);
    }

    // 1 when the surroundings must be hidden (r() below 0), otherwise 0. Suggested name: blackout.
    public final float P() {
        if (this.b == 0 || this.r() >= 0) {
            return 0.0f;
        }
        return 1.0f;
    }

    // Width of the setup window in pixels. Suggested name: windowWidth.
    public final int Q() {
        if (this.b == 1) {
            return 1400;
        }
        if (this.a.v4()) {
            return 1536;
        }
        if (!this.b()) {
            return 1760;
        }
        return 1280;
    }

    // Opacity of the setup window: 0.35 s fade per step, and the slow logo fade of step 1. Suggested name: windowOpacity.
    public final float R() {
        if (this.b != 2) {
            return 1.0f;
        }
        O2[] o2s = this.e;
        if (o2s.length == 0) {
            return 1.0f;
        }
        double elapsed = this.a.F1 - this.g;
        return (float) Math.max(0.0, o2s[this.f].a != 1 ? Math.min(1.0, elapsed / 0.35) : Math.min(1.0, Math.min((elapsed - 1.2) / 0.8, (5.4 - elapsed) / 0.8)));
    }

    // Draws a text column with a title and a button on the right side of a film. r == 2 (v17) has a narrower gradient. Suggested name: drawSideText.
    public final void S(Canvas canvas, String title, String[] paragraphs, String buttonLabel, float columnWidth, boolean enabled, Runnable onClick) {
        RectF rectF = new RectF(0.0f, 0.0f, 1760.0f, 990.0f);
        float f;
        float f2;
        if (this.a.r == 2) {
            f = 1760.0f;
            f2 = 264.0f;
        } else {
            f = 1531.2f;
            f2 = 440.0f;
        }
        P2.J(canvas, rectF, f2, 0.0f, f, 0.0f, 0x00111111, 0xff111111);
        float maxWidth = columnWidth * 2.0f;
        float textX = 1696.0f - maxWidth;
        J4 j4 = this.a;
        Typeface fontMedium = j4.A1;
        Typeface fontRegular = j4.z1;
        ArrayList lines = this.I(maxWidth, 48.0f, fontMedium, title);
        ArrayList arrayList = new ArrayList();
        int count = paragraphs.length;
        for (int i = 0; i < count; i++) {
            String text = paragraphs[i];
            if (!arrayList.isEmpty()) {
                arrayList.add("");
            }
            arrayList.addAll(this.I(maxWidth, 28.0f, fontRegular, text));
        }
        int size = lines.size();
        float textBottom = this.L(canvas, arrayList, textX, this.L(canvas, lines, textX, (990.0f - ((float) (arrayList.size() * 20) * 2.0f + ((float) (size * 28) * 2.0f + 24.0f) + (buttonLabel == null ? 200.0f : 144.0f))) / 2.0f, 48.0f, 56.0f, -1, fontMedium, Paint.Align.LEFT) + 24.0f, 28.0f, 40.0f, 0x99ffffff, fontRegular, Paint.Align.LEFT);
        if (buttonLabel != null) {
            this.D(canvas, new RectF(textX, 64.0f + textBottom, textX + maxWidth, textBottom + 144.0f), buttonLabel, enabled, onClick);
            return;
        }
        RectF rectF2 = new RectF(textX - 12.0f, 16.0f + textBottom, textX + maxWidth, 88.0f + textBottom);
        J4 j42 = this.a;
        if (!enabled) {
            onClick = null;
        }
        j42.w0(canvas, 2, "su:next", rectF2, 12.0f, 0, 0x22ffffff, onClick);
        Bitmap bitmap = this.A("oculus_button.png");
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, new RectF(textX, textBottom + 24.0f, 56.0f + textX, 80.0f + textBottom), new Paint(2));
        }
        this.a.f8(canvas, this.e[this.f].e, textX + 72.0f, textBottom + 62.0f, 28.0f, -1, fontMedium, Paint.Align.LEFT, maxWidth - 72.0f);
    }

    // True while the setup is open. Suggested name: isOpen.
    public final boolean a() {
        return this.b != 0;
    }

    // True at the avatar and mirror step (6). Suggested name: isAvatarStep.
    public final boolean b() {
        return this.b == 2 && this.e[this.f].a == 6;
    }

    // Back: previous page of the Metulas setup, or previous step that is not automatic. Suggested name: goBack.
    public final void c() {
        int n = this.b;
        J4 j4 = this.a;
        if (n == 1) {
            if (j4.a1.getBoolean("setup_again", false)) {
                this.f();
                return;
            }
            if (this.c <= 0) {
                return;
            }
            j4.Y0.g("sfx_back.ogg");
            this.t(this.c - 1);
            return;
        }
        if (n != 2) {
            return;
        }
        int n2 = this.f;
        if (n2 <= 0 || P2.O(this.e[n2])) {
            return;
        }
        int i;
        for (i = this.f - 1; i > 0; i--) {
            int n3 = this.e[i].a;
            if (n3 != 1 && n3 != 10 && n3 != 18 && n3 != 20 && n3 != 33) {
                break;
            }
        }
        if (P2.O(this.e[i])) {
            return;
        }
        int n4 = this.e[i].a;
        if (n4 == 20 || n4 == 33) {
            return;
        }
        j4.Y0.g("sfx_back.ogg");
        this.N(i);
    }

    // Draws the round back button "su:back". Suggested name: drawBackButton.
    public final void d(Canvas canvas, float left, float top, int iconColor) {
        RectF rectF = new RectF(left, top, left + 48.0f, 48.0f + top);
        this.a.w0(canvas, 2, "su:back", rectF, 24.0f, 0, 0x22ffffff, new N2(this, 9));
        this.a.M1(canvas, "arrow_left_filled_24", rectF.centerX(), rectF.centerY(), 48.0f, iconColor);
    }

    // Draws the v1 button "su:next" (blue, radius 8). Suggested name: drawV1Button.
    public final void e(Canvas canvas, RectF rect, String label, float textSize, boolean enabled, Runnable onClick) {
        if (!enabled) {
            onClick = null;
        }
        this.a.w0(canvas, 2, "su:next", rect, 8.0f, 0xff005bb7, 0xff0880fa, onClick);
        this.a.f8(canvas, label, rect.centerX(), 0.36f * textSize + rect.centerY(), textSize, 0xffeeeeee, this.a.z1, Paint.Align.CENTER, rect.width() - 16.0f);
    }

    // Cancels "set up again" and returns to the menu that was used before. Suggested name: cancelSetupAgain.
    public final void f() {
        this.a.Y0.g("sfx_back.ogg");
        J4 j4 = this.a;
        int setupWas = j4.a1.getInt("setup_was", j4.r);
        P2.j(this.a.a1);
        this.a.s6(setupWas);
    }

    // Moves the v17 update carousel; after page 4 it plays the end sound and goes to the next step. Suggested name: moveCarousel.
    public final void g(int delta) {
        int n = this.v;
        int n2 = delta + n;
        if (n2 < 0) {
            return;
        }
        if (n2 < 4) {
            this.w = n;
            this.v = n2;
            J4 j4 = this.a;
            this.x = j4.F1;
            j4.R4(2);
            return;
        }
        if (this.a.C6 && this.a.F1 - this.g < 90.0) {
            return;
        }
        this.F("setup/v17/sfx_notif_updateComplete.ogg");
        this.N(this.f + 1);
    }

    // Starts or stops the setup film and tells the player its place on the window. Suggested name: showFilm.
    public final void h(Canvas canvas, RectF rect, String assetPath, boolean loop) {
        if (assetPath == null) {
            if (this.h.isEmpty()) {
                return;
            }
            this.h = "";
            this.a.c0.g();
            return;
        }
        if (!assetPath.equals(this.h)) {
            this.h = assetPath;
            J4 j4 = this.a;
            j4.c0.f(j4.X0, assetPath, 1.0f, loop);
        }
        float[] floats = new float[9];
        canvas.getMatrix().getValues(floats);
        float f = floats[0];
        float f2 = floats[2];
        float f3 = floats[4];
        float f4 = floats[5];
        RectF rectF = new RectF(rect.left * f + f2, rect.top * f3 + f4, f * rect.right + f2, f3 * rect.bottom + f4);
        this.a.c0.m = this.b == 2;
        this.a.c0.e(2, rectF, (float) canvas.getWidth(), (float) canvas.getHeight());
    }

    // Window value used by J4.J3: 0 when closed or at the avatar step, otherwise 2. UNSURE: meaning (distance or curve).
    public final float i() {
        if (this.b == 0) {
            return 0.0f;
        }
        if (!this.b()) {
            return 2.0f;
        }
        return 0.0f;
    }

    // Draws the setup window. Mode 1: account page, permissions page and menu choice. Mode 2: the setup film (p). Suggested name: draw.
    public final void l(Canvas canvas, float width, float height) {
        J4 j4 = this.a;
        this.m = j4.F1;
        int n = this.b;
        if (n != 1) {
            if (n != 2 || !j4.v4()) {
                if (this.b != 2) {
                    return;
                }
                this.p(canvas, width, height);
                return;
            }
            // LEFT OUT: Rift and Home 1.0 (method q draws the whole window)
            return;
        }
        this.h(canvas, null, null, false);
        this.a.z6(canvas, 0.0f, 0.0f, width, height, 26.0f, 0xff0b0c0e);
        this.a.C5(canvas, new RectF(1.0f, 1.0f, width - 1.0f, height - 1.0f), 26.0f, 0xff2b2f36, 1.5f);
        float right = width - 72.0f;
        this.a.f8(canvas, "metulas", 72.0f, 76.0f, 30.0f, 0xfff2f3f5, this.o, Paint.Align.LEFT, 0.0f);
        String[] texts = new String[]{"Account", "Permissions", "Menu"};
        int i = 2;
        float textX = right;
        for (; i >= 0; i--) {
            if (this.a.a1.getBoolean("setup_again", false)) {
                break;
            }
            float textWidth = this.a.X4(texts[i], 18.0f, i != this.c ? this.p : this.q);
            int n2 = this.c;
            this.a.f8(canvas, texts[i], textX, 74.0f, 18.0f, i == n2 ? 0xfff2f3f5 : i >= n2 ? 0xff5b6068 : 0xff62d394, i != n2 ? this.p : this.q, Paint.Align.RIGHT, 0.0f);
            float right2 = textX - (textWidth + 14.0f);
            int n3 = this.c;
            this.a.z6(canvas, right2 - 9.0f, 63.0f, right2, 72.0f, 4.5f, i == n3 ? 0xfff2f3f5 : i >= n3 ? 0xff33373e : 0xff62d394);
            textX = right2 - 36.0f;
        }
        int n4 = this.c;
        if (n4 == 0) {
            J4 j46 = this.a;
            String trimValue = j46.a1.getString("profile_name", "").trim();
            boolean flag3 = trimValue.isEmpty();
            this.u(canvas, right, flag3 || !j46.a1.contains("setup_was") ? "Make your Metulas account" : "Hello again", "Friends, chats and parties use this name. It has nothing to do with your Meta account.");
            float maxWidth2 = Math.min(620.0f, right - 72.0f);
            boolean flag4 = j46.D3 && "setup_name".equals(j46.s2);
            boolean flag5 = j46.D3 && "setup_pass".equals(j46.s2);
            float right4;
            RectF rectF3;
            String text;
            L42: {
                right4 = 72.0f + maxWidth2;
                rectF3 = new RectF(72.0f, 306.0f, right4, 376.0f);
                if (!flag4) {
                    if (flag3) {
                        text = "";
                        break L42;
                    }
                } else {
                    trimValue = String.valueOf(j46.L3);
                }
                text = "@".concat(trimValue);
            }
            this.s(canvas, "su:name", rectF3, "Username", text, "Choose a name", flag4, j46.K7 != null ? 0xffff6b6b : flag3 ? 0xff2b2f36 : 0xff62d394, new N2(this, 13));
            J4 j47 = this.a;
            String text2 = j47.K7;
            if (text2 != null) {
                j47.f8(canvas, text2, 72.0f, 404.0f, 17.0f, 0xffff6b6b, this.p, Paint.Align.LEFT, maxWidth2);
            }
            StringBuilder stringBuilder;
            if (!flag5) {
                int length = j46.L7.length();
                stringBuilder = new StringBuilder();
                for (int i3 = 0; i3 < length; i3++) {
                    stringBuilder.append('\u2022');
                }
            } else {
                int length2 = j46.L3.length();
                stringBuilder = new StringBuilder();
                for (int i4 = 0; i4 < length2; i4++) {
                    stringBuilder.append('\u2022');
                }
            }
            this.s(canvas, "su:pass", new RectF(72.0f, 460.0f, right4, 530.0f), "Password (optional)", stringBuilder.toString(), "Brings your account back on another headset", flag5, j46.L7.length() < 4 ? 0xff2b2f36 : 0xff62d394, new N2(this, 14));
            float left2 = right4 + 56.0f;
            float f6 = right - left2;
            if (f6 > 260.0f) {
                this.a.z6(canvas, left2, 292.0f, right, 530.0f, 18.0f, 0xff17191d);
                float textX2 = left2 + 28.0f;
                float maxWidth3 = f6 - 56.0f;
                this.a.f8(canvas, "Already have one?", textX2, 338.0f, 23.0f, 0xfff2f3f5, this.q, Paint.Align.LEFT, maxWidth3);
                this.a.t8(canvas, "Log in to get your name, friends, chats and avatar back.", textX2, 370.0f, maxWidth3, 18.0f, this.p, 25.0f);
                this.B(canvas, "su:login", new RectF(textX2, 450.0f, right - 28.0f, 506.0f), "Log In", false, true, new N2(this, 15));
            }
            float top6 = height - 104.0f;
            float bottom5 = top6 + 62.0f;
            this.B(canvas, "su:guest", new RectF(72.0f, top6, 362.0f, bottom5), "Continue without", false, true, new N2(this, 16));
            this.B(canvas, "su:make", new RectF(right - 290.0f, top6, right, bottom5), flag3 ? "Create Account" : "Continue", true, true, new N2(this, 17));
        } else if (n4 == 1) {
            this.u(canvas, right, "What Metulas may do", this.a.s ? "All of this is optional on a phone." : "A home menu needs a few things from the headset. You can take them back at any time.");
            String[][] texts2 = new String[][]{new String[]{"Usage access", "Shows which app is open and brings you back here when you close it"}, new String[]{"All files", "Screenshots, recordings, videos and apps in Files"}, new String[]{"Show over other apps", "Lets Metulas open by itself when the headset starts"}, new String[]{"Change system settings", "The brightness slider and the sleep timer"}, new String[]{"Notifications (optional)", "Shows the headset's notifications in Metulas"}};
            boolean[] array = new boolean[]{ReturnService.b(this.a.X0), o0.a(), Settings.canDrawOverlays(this.a.X0), Settings.System.canWrite(this.a.X0), NotifListener.a(this.a.X0)};
            J4 j43 = this.a;
            Objects.requireNonNull(j43);
            J4 j44 = this.a;
            Objects.requireNonNull(j44);
            Runnable[] runnables = new Runnable[]{new z0(j43, 7), new N2(this, 4), new N2(this, 5), new N2(this, 6), new z0(j44, 8)};
            float f3 = Math.min(92.0f, (height - 262.0f - 132.0f) / 5.0f);
            int n8 = 0;
            float top3 = 262.0f;
            while (n8 < 5) {
                float f4 = top3 + f3;
                this.a.z6(canvas, 72.0f, top3, right, f4 - 10.0f, 16.0f, 0xff17191d);
                float f5 = (f3 - 10.0f) / 2.0f + top3;
                float maxWidth = right - 72.0f - 330.0f;
                this.a.f8(canvas, texts2[n8][0], 100.0f, f5 - 4.0f, 22.0f, 0xfff2f3f5, this.q, Paint.Align.LEFT, maxWidth);
                this.a.f8(canvas, texts2[n8][1], 100.0f, f5 + 23.0f, 17.0f, 0xff9aa0a8, this.p, Paint.Align.LEFT, maxWidth);
                if (!array[n8]) {
                    float top4 = f5 - 25.0f;
                    float bottom3 = f5 + 25.0f;
                    this.B(canvas, a.f("su:p", n8), new RectF(right - 170.0f, top4, right - 20.0f, bottom3), "Allow", n8 < 4, true, runnables[n8]);
                    if (n8 == 4) {
                        J4 j45 = this.a;
                        Objects.requireNonNull(j45);
                        this.B(canvas, "su:unlock", new RectF(right - 336.0f, top4, right - 184.0f, bottom3), "Unlock", false, true, new z0(j45, 9));
                    }
                } else {
                    this.a.f8(canvas, "Allowed", right - 34.0f, f5 + 7.0f, 19.0f, 0xff62d394, this.q, Paint.Align.RIGHT, 0.0f);
                }
                n8++;
                top3 = f4;
            }
            float top5;
            boolean flag2;
            L95: {
                top5 = height - 104.0f;
                if (!this.a.s) {
                    Activity activity = this.a.X0;
                    if (!ReturnService.b(activity) || !o0.a() || !Settings.canDrawOverlays(activity) || !Settings.System.canWrite(activity)) {
                        flag2 = false;
                        break L95;
                    }
                }
                flag2 = true;
            }
            float bottom4 = top5 + 62.0f;
            this.B(canvas, "su:back", new RectF(72.0f, top5, 242.0f, bottom4), "Back", false, true, new N2(this, 7));
            if (!flag2) {
                this.a.f8(canvas, "Allow the first four to go on", right - 262.0f, top5 + 39.0f, 18.0f, 0xff9aa0a8, this.p, Paint.Align.RIGHT, 0.0f);
            }
            this.B(canvas, "su:permok", new RectF(right - 230.0f, top5, right, bottom4), "Continue", true, flag2, new N2(this, 8));
        } else {
            J4 j42 = this.a;
            j42.q3();
            boolean skipSetup = j42.a1.getBoolean("skip_setup", false); // not in the original
            this.u(canvas, right, "Which menu do you want?", skipSetup ? "Pick one. Nothing changes until you press Use Menu, and you can switch later." : "Pick one. Nothing changes until you press Start Setup, and you can switch later.");
            float f = (right - 72.0f - 3.0f * 20.0f) / 4.0f;
            float f2 = (height - 130.0f - 248.0f - 1.0f * 20.0f) / 2.0f;
            Bitmap bitmap;
            int n6;
            RectF rectF2;
            for (int i2 = 0; i2 < J4.N9.length; i2++) {
                z4 thez4 = J4.M9[J4.N9[i2]];
                float left = a.l(f, 20.0f, (float) (i2 % 4), 72.0f);
                float top = a.l(f2, 20.0f, (float) (i2 / 4), 248.0f);
                float right3 = left + f;
                float bottom = top + f2;
                RectF rectF = new RectF(left, top, right3, bottom);
                int n5 = thez4.a;
                boolean flag = this.d == n5;
                L107: {
                    this.a.w0(canvas, 2, a.f("su:m", n5), rectF, 18.0f, 0xff17191d, 0xff23262c, new O(this, thez4, 24));
                    rectF2 = new RectF(left + 10.0f, top + 10.0f, right3 - 10.0f, bottom - 62.0f);
                    n6 = thez4.a;
                    if (n6 >= 0) {
                        Bitmap[] bitmaps = j42.z0;
                        if (n6 < bitmaps.length) {
                            bitmap = bitmaps[n6];
                            break L107;
                        }
                    }
                    bitmap = null;
                }
                if (bitmap == null || bitmap.isRecycled()) {
                    bitmap = null;
                }
                if (bitmap != null) {
                    j42.t1(canvas, rectF2, bitmap, 12.0f);
                } else if (n6 == 7) {
                    j42.e3(canvas, rectF2, 12.0f);
                } else {
                    this.a.z6(canvas, rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, 12.0f, 0xff0b0c0e);
                }
                this.a.f8(canvas, (String) thez4.b, left + 18.0f, bottom - 24.0f, 19.0f, 0xfff2f3f5, flag ? this.q : this.p, Paint.Align.LEFT, f - 66.0f);
                if (flag) {
                    this.a.C5(canvas, rectF, 18.0f, 0xfff2f3f5, 3.0f);
                    this.a.z6(canvas, right3 - 42.0f, bottom - 44.0f, right3 - 16.0f, bottom - 18.0f, 13.0f, 0xfff2f3f5);
                    this.a.M1(canvas, "check_alt_filled_24", right3 - 29.0f, bottom - 31.0f, 17.0f, 0xff0b0c0e);
                }
            }
            float top2 = height - 104.0f;
            float bottom2 = top2 + 62.0f;
            this.B(canvas, "su:back2", new RectF(72.0f, top2, 242.0f, bottom2), this.a.a1.getBoolean("setup_again", false) ? "Cancel" : "Back", false, true, new N2(this, 18));
            // Not in the original: "Skip setup" goes straight to the menu without the setup film, "No boundary" switches the boundary of Metulas off.
            boolean noBoundary = j42.a1.getBoolean("no_boundary", false);
            this.drawSwitch(canvas, "su:skipsetup", new RectF(262.0f, top2, 472.0f, bottom2), "Skip setup", skipSetup, new N2(this, 31));
            this.drawSwitch(canvas, "su:nobound", new RectF(492.0f, top2, 722.0f, bottom2), "No boundary", noBoundary, new N2(this, 32));
            if (noBoundary) {
                this.a.f8(canvas, "Nothing warns you about walls. The", 742.0f, top2 + 26.0f, 18.0f, 0xffffb74d, this.p, Paint.Align.LEFT, 0.0f);
                this.a.f8(canvas, "headset\u2019s own boundary is off in Metulas too.", 742.0f, top2 + 50.0f, 18.0f, 0xffffb74d, this.p, Paint.Align.LEFT, 0.0f);
            }
            int n7 = this.d;
            if (n7 >= 0) {
                this.a.f8(canvas, (String) J4.M9[n7].b, right - 290.0f, top2 + 39.0f, 19.0f, 0xff9aa0a8, this.p, Paint.Align.RIGHT, 0.42f * width);
            }
            this.B(canvas, "su:start", new RectF(right - 258.0f, top2, right, bottom2), skipSetup ? "Use Menu" : "Start Setup", true, this.d >= 0, new N2(this, 19));
        }
        J4 j48 = this.a;
        if (!j48.a1.getBoolean("re_credit_seen", false)) {
            this.drawCredit(canvas, width, height);
            return;
        }
        if (!j48.M7) {
            return;
        }
        j48.h1(canvas, width, height);
    }

    // Not in the original: a button with a tick box for a setting.
    private void drawSwitch(Canvas canvas, String hitId, RectF rect, String text, boolean on, Runnable click) {
        this.a.w0(canvas, 2, hitId, rect, 31.0f, 0xff17191d, 0xff23262c, click);
        RectF box = new RectF(rect.left + 22.0f, rect.centerY() - 13.0f, rect.left + 48.0f, rect.centerY() + 13.0f);
        if (on) {
            this.a.z6(canvas, box.left, box.top, box.right, box.bottom, 7.0f, 0xff62d394);
            this.a.M1(canvas, "check_alt_filled_24", box.centerX(), box.centerY(), 17.0f, 0xff0b0c0e);
        } else {
            this.a.C5(canvas, box, 7.0f, 0xff9aa0a8, 2.0f);
        }
        this.a.f8(canvas, text, box.right + 14.0f, rect.centerY() + 7.0f, 20.0f, 0xfff2f3f5, this.p, Paint.Align.LEFT, 0.0f);
    }

    // Not in the original: credit popup over the Metulas setup, shown until OK is pressed once. Same look as the login form (J4.h1).
    private void drawCredit(Canvas canvas, float width, float height) {
        this.a.i1[2].clear(); // nothing behind the popup can be clicked
        this.a.z6(canvas, 0.0f, 0.0f, width, height, 26.0f, 0xc4000000);
        RectF box = new RectF((width - 600.0f) / 2.0f, (height - 240.0f) / 2.0f, (width + 600.0f) / 2.0f, (height + 240.0f) / 2.0f);
        this.a.z6(canvas, box.left, box.top, box.right, box.bottom, 20.0f, 0xff17191d);
        this.a.C5(canvas, box, 20.0f, 0x2affffff, 1.5f);
        this.a.f8(canvas, "RE by 0x11xera + claude", box.centerX(), box.top + 96.0f, 34.0f, 0xfff2f3f5, this.q, Paint.Align.CENTER, 536.0f);
        this.B(canvas, "su:credit", new RectF(box.centerX() - 100.0f, box.bottom - 90.0f, box.centerX() + 100.0f, box.bottom - 34.0f), "OK", true, true, new N2(this, 30));
    }

    // Draws the v1 steps 30 to 35: language, phone app, updating, fit film, safety warning, Guardian card. Suggested name: drawV1Step.
    public final void m(Canvas canvas, O2 step, float width, float height, N2 onNext) {
        J4 j4 = this.a;
        double elapsed = j4.F1 - this.g;
        int n = step.a;
        if (n == 33) {
            float f = Math.min(height, 1280.0f);
            this.h(canvas, new RectF((width - f) / 2.0f, (height - f) / 2.0f, (width + f) / 2.0f, (f + height) / 2.0f), "setup/" + step.d, false);
            return;
        }
        this.h(canvas, null, null, false);
        float fade = this.K(true);
        boolean flag = fade > 0.9f;
        int layer;
        L37: {
            layer = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(fade * 255.0f));
            Typeface fontRegular = j4.z1;
            Typeface create = Typeface.create("sans-serif", 1);
            String text = step.c;
            float textSize;
            String text3;
            RectF rectF2;
            switch (n) {
                case 30: {
                    float left = (width - 1408.0f) / 2.0f;
                    float top = (height - 1168.0f) / 2.0f;
                    float right = 1408.0f + left;
                    this.a.z6(canvas, left, top, right, top + 1168.0f, 0.0f, 0xff111111);
                    for (int i = 0; i < 24; i++) {
                        float left2 = (float) (i % 3 * 208) * 2.0f + (left + 88.0f);
                        float top2 = (float) (i / 3 * 56) * 2.0f + (top + 88.0f);
                        RectF rectF = new RectF(left2, top2, 400.0f + left2, 96.0f + top2);
                        if (i == 0) {
                            this.a.w0(canvas, 2, "su:en", rectF, 8.0f, 0xff222222, 0xff999999, new N2(this, 10));
                        } else {
                            this.a.z6(canvas, rectF.left, rectF.top, rectF.right, rectF.bottom, 8.0f, 0xff333333);
                        }
                        if (i == 0) {
                            this.a.C5(canvas, rectF, 8.0f, 0xff0880fa, 3.0f);
                        }
                        this.a.f8(canvas, P2.C[i], rectF.centerX(), rectF.centerY() + 13.0f, 36.0f, i != 0 ? 0x66ffffff : -1, fontRegular, Paint.Align.CENTER, 0.0f);
                    }
                    this.e(canvas, new RectF(left + 88.0f, top + 984.0f, right - 88.0f, top + 1080.0f), step.e, 36.0f, flag, onNext);
                    break L37;
                }
                case 31: {
                    float left3 = (width - 1712.0f) / 2.0f;
                    float top3 = (height - 766.0f) / 2.0f;
                    float textX = 612.0f + left3 + 550.0f;
                    float right2 = left3 + 1712.0f;
                    float bottom = top3 + 766.0f;
                    this.a.z6(canvas, left3, top3, right2, bottom, 20.0f, 0xff111111);
                    this.C(canvas, "v1/img_ota_blocking_phone_screenshot.png", left3 + 306.0f, top3 + 80.0f + 343.0f, 612.0f);
                    float f2 = top3 + 383.0f - 132.0f;
                    this.a.f8(canvas, step.b, textX, f2 + 48.0f, 56.0f, -1, fontRegular, Paint.Align.CENTER, 0.0f);
                    float centerY = f2 + 144.0f;
                    this.C(canvas, "v1/img_ota_appstore_en.png", textX - 155.0f, centerY, 290.0f);
                    this.C(canvas, "v1/img_ota_googleplay_en.png", textX + 155.0f, centerY, 290.0f);
                    this.a.f8(canvas, step.c, textX, f2 + 248.0f, 28.0f, -1, fontRegular, Paint.Align.CENTER, 0.0f);
                    SharedPreferences sharedPreferences = j4.a1;
                    int v1Code = sharedPreferences.getInt("v1_code", 0);
                    if (v1Code == 0) {
                        v1Code = new Random().nextInt(90000) + 10000;
                        sharedPreferences.edit().putInt("v1_code", v1Code).apply();
                    }
                    String text2 = String.valueOf(v1Code);
                    float textWidth = j4.X4(text2, 56.0f, create);
                    float textX2 = right2 - 80.0f;
                    this.a.f8(canvas, text2, textX2, bottom - 44.0f, 56.0f, -1, create, Paint.Align.RIGHT, 0.0f);
                    this.C(canvas, "v1/ic_system_dialog_pair_headset_icon.png", textX2 - textWidth - 52.0f, bottom - 64.0f, 56.0f);
                    break L37;
                }
                case 32: {
                    float left4 = (width - 1200.0f) / 2.0f;
                    float top4 = (height - 468.0f) / 2.0f + 36.0f;
                    this.a.z6(canvas, left4, top4, left4 + 1200.0f, top4 + 468.0f, 20.0f, 0xff111111);
                    float centerX = width / 2.0f;
                    float bottom2 = top4 + 72.0f;
                    this.a.z6(canvas, centerX - 72.0f, top4 - 72.0f, centerX + 72.0f, bottom2, 72.0f, 0xffdddddd);
                    this.a.z6(canvas, centerX - 68.0f, top4 - 68.0f, centerX + 68.0f, top4 + 68.0f, 68.0f, 0xff111111);
                    this.C(canvas, "v1/ic_system_dialog_pair_headset_icon.png", centerX, top4, 84.0f);
                    this.a.f8(canvas, step.b, centerX, bottom2 + 56.0f, 56.0f, 0xffdddddd, create, Paint.Align.CENTER, 0.0f);
                    float f3 = bottom2 + 108.0f;
                    this.a.f8(canvas, step.c, centerX, f3 + 36.0f, 40.0f, 0xffdddddd, fontRegular, Paint.Align.CENTER, 0.0f);
                    float top5 = f3 + 144.0f;
                    float f4 = (float) Math.max(0.0, Math.min(1.0, elapsed / 8.5));
                    float left5 = centerX - 332.0f;
                    float bottom3 = top5 + 20.0f;
                    this.a.z6(canvas, left5, top5, centerX + 332.0f, bottom3, 10.0f, 0xff444444);
                    if (f4 > 0.03f) {
                        this.a.z6(canvas, left5, top5, f4 * 664.0f + left5, bottom3, 10.0f, 0xff0880fa);
                    }
                    this.a.f8(canvas, "Downloading\u2026", centerX, top5 + 76.0f, 36.0f, 0xffdddddd, fontRegular, Paint.Align.CENTER, 0.0f);
                    break L37;
                }
                case 33:
                    break L37;
                case 34: {
                    float left6 = (width - 1280.0f) / 2.0f;
                    float top6 = (height - 720.0f) / 2.0f;
                    float textX3 = left6 + 252.0f;
                    float right3 = 1280.0f + left6;
                    float bottom4 = top6 + 720.0f;
                    this.a.z6(canvas, left6, top6, right3, bottom4, 0.0f, 0xff111111);
                    this.C(canvas, "v1/ic_warning_sign.png", left6 + 120.0f, top6 + 162.0f, 144.0f);
                    this.a.f8(canvas, step.b, textX3, top6 + 72.0f + 46.0f, 48.0f, -1, fontRegular, Paint.Align.LEFT, 0.0f);
                    this.L(canvas, this.I(948.0f, 28.0f, fontRegular, text), textX3, top6 + 168.0f, 28.0f, 34.0f, -1, fontRegular, Paint.Align.LEFT);
                    float right4 = right3 - 80.0f;
                    rectF2 = new RectF(right4 - (j4.X4(step.e, 28.0f, fontRegular) + 64.0f), bottom4 - 132.0f, right4, bottom4 - 60.0f);
                    text3 = step.e;
                    textSize = 28.0f;
                    break;
                }
                case 35: {
                    ArrayList lines = this.I(514.0f, 40.0f, create, step.b);
                    ArrayList lines2 = this.I(670.0f, 30.0f, fontRegular, text);
                    int size = lines.size();
                    float f5 = (float) (lines2.size() * 18) * 2.0f + ((float) (size * 24) * 2.0f + 30.0f + 24.0f + 10.0f) + 30.0f + 56.0f + 40.0f;
                    float left7 = (width - 710.0f) / 2.0f;
                    float top7 = (height - f5) / 2.0f + 80.0f;
                    float centerX2 = width / 2.0f;
                    this.C(canvas, "v1/guardian_setup_logo.png", centerX2, top7 - 170.0f, 456.0f);
                    float right5 = left7 + 710.0f;
                    this.a.z6(canvas, left7, top7, right5, top7 + f5, 6.0f, 0xff111111);
                    if (step.h == 0) {
                        this.d(canvas, left7 + 50.0f, 42.0f + top7, 0xffdddddd);
                    }
                    float top8 = this.L(canvas, lines2, centerX2, this.L(canvas, lines, centerX2, top7 + 30.0f, 40.0f, 48.0f, 0xffdddddd, create, Paint.Align.CENTER) + 34.0f, 30.0f, 36.0f, 0xffdddddd, fontRegular, Paint.Align.CENTER) + 30.0f;
                    rectF2 = new RectF(left7 + 100.0f, top8, right5 - 100.0f, top8 + 56.0f);
                    if (step.h == 0) {
                        onNext = new N2(this, 11);
                    }
                    text3 = step.e;
                    textSize = 30.0f;
                    break;
                }
                default:
                    break L37;
            }
            this.e(canvas, rectF2, text3, textSize, flag, onNext);
        }
        canvas.restoreToCount(layer);
    }

    // Draws the v17 update carousel (step 24): progress, four films with a sliding animation, arrows and dots. Suggested name: drawUpdateCarousel.
    public final void n(Canvas canvas, float width, float height) {
        float left = (width - 1588.0f) / 2.0f;
        float top = (height - 1056.0f) / 2.0f;
        float textX = width / 2.0f;
        J4 j4 = this.a;
        double d = (j4.F1 - this.x) / 0.5;
        boolean flag = d < 1.0;
        j4.z6(canvas, left, top, 1588.0f + left, top + 1056.0f, 16.0f, j4.a);
        float f = top + 40.0f + 14.0f;
        float f2 = left + 64.0f;
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(6.0f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(this.a.i);
        canvas.drawArc(new RectF(f2 + 4.0f, f + 4.0f, f2 + 44.0f, f + 44.0f), (float) (this.a.F1 * 300.0 % 360.0), 260.0f, false, paint);
        J4 j42 = this.a;
        this.a.f8(canvas, a.g("Updating headset\u2026 (", Math.min(99, Math.round(((float) this.v + (this.a.c0.k <= 0 ? 0.0f : Math.min(1.0f, (float) this.a.c0.n / (float) this.a.c0.k))) * 25.0f)), "%)"), f2 + 72.0f, f + 34.0f, 28.0f, j42.f, j42.A1, Paint.Align.LEFT, 0.0f);
        RectF rectF = new RectF(textX - 730.0f, f + 88.0f, 730.0f + textX, f + 920.0f);
        canvas.save();
        canvas.clipRect(rectF);
        String[] texts = P2.A;
        String text = a.m("setup/v17/", texts[this.v]);
        boolean flag2 = !flag && this.a.c0.c(text) && this.a.c0.i();
        float f3;
        if (!flag) {
            f3 = (float) this.v;
        } else {
            int n = this.w;
            float f4 = (float) n;
            float f5 = (float) (this.v - n);
            float f6 = (float) d;
            float f7;
            if (f6 <= 0.0f) {
                f7 = 0.0f;
            } else if (f6 >= 1.0f) {
                f7 = 1.0f;
            } else {
                float f8 = 1.0f;
                float f9 = f6;
                float f10 = 0.0f;
                for (int i = 0; i < 14; i++) {
                    f9 = (f10 + f8) / 2.0f;
                    float f11 = 1.0f - f9;
                    float f12 = 3.0f * f11;
                    if (f9 * f9 * f9 + (f12 * f9 * f9 * 0.355f + f11 * f12 * f9 * 0.215f) < f6) {
                        f10 = f9;
                    } else {
                        f8 = f9;
                    }
                }
                float f13 = 1.0f - f9;
                float f14 = 3.0f * f13;
                f7 = f9 * f9 * f9 + (f14 * f9 * f9 + f13 * f14 * f9 * 0.61f);
            }
            f3 = f5 * f7 + f4;
        }
        for (int i2 = 0; i2 < 4; i2++) {
            float f15 = (float) i2 - f3;
            float f16 = 676.0f * f15 * 2.0f;
            float f17 = Math.max(0.0f, 1.0f - Math.abs(f15));
            float f18 = (70.0f * f17 + 660.0f) * 2.0f;
            float f19 = (39.0f * f17 + 377.0f) * 2.0f;
            if (!(Math.abs(f16) > 1440.0f) && (i2 != this.v || !flag2)) {
                Bitmap bitmap = this.A("v17/ota_" + texts[i2].replace(".mp4", "_743x418.png"));
                if (bitmap != null) {
                    Paint paint2 = new Paint(2);
                    paint2.setAlpha(Math.round((f17 * 0.6f + 0.4f) * 255.0f));
                    float f20 = f16 + textX;
                    float f21 = f18 / 2.0f;
                    float f22 = f19 / 2.0f;
                    canvas.drawBitmap(bitmap, null, new RectF(f20 - f21, rectF.centerY() - f22, f20 + f21, rectF.centerY() + f22), paint2);
                }
            }
        }
        if (!flag) {
            this.h(canvas, rectF, text, true);
            if (flag2) {
                Paint paint3 = new Paint();
                paint3.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
                canvas.drawRect(rectF, paint3);
            }
            float top2 = rectF.bottom - 20.0f - 200.0f;
            this.a.z6(canvas, rectF.left, top2, rectF.right, 200.0f + top2, 0.0f, 0x99111111);
            J4 j43 = this.a;
            String[][] texts2 = P2.B;
            float f23 = top2 + 48.0f;
            j43.f8(canvas, texts2[this.v][0], textX, f23 + 44.0f, 48.0f, -1, j43.A1, Paint.Align.CENTER, 0.0f);
            J4 j44 = this.a;
            j44.f8(canvas, texts2[this.v][1], textX, f23 + 92.0f, 28.0f, -1, j44.z1, Paint.Align.CENTER, 0.0f);
        } else {
            this.h(canvas, null, null, false);
        }
        canvas.restore();
        for (int i3 = -1; i3 <= 1; i3 += 2) {
            if (!flag && (i3 >= 0 || this.v != 0)) {
                RectF rectF2;
                if (i3 >= 0) {
                    float right = rectF.right;
                    float f24 = rectF.top;
                    rectF2 = new RectF(right - 64.0f, 384.0f + f24, right, f24 + 448.0f);
                } else {
                    float left2 = rectF.left;
                    float f25 = rectF.top;
                    rectF2 = new RectF(left2, 384.0f + f25, left2 + 64.0f, f25 + 448.0f);
                }
                this.a.w0(canvas, 2, i3 >= 0 ? "su:right" : "su:left", rectF2, 0.0f, 0x99111111, 0xcc333333, new C(this, i3, 5));
                float centerX = rectF2.centerX();
                float centerY = rectF2.centerY();
                Paint paint4 = new Paint(1);
                paint4.setColor(-1);
                paint4.setStyle(Paint.Style.STROKE);
                paint4.setStrokeWidth(4.0f);
                paint4.setStrokeCap(Paint.Cap.ROUND);
                paint4.setStrokeJoin(Paint.Join.ROUND);
                Path path = new Path();
                float f26 = (float) i3 * 10.0f * 0.5f;
                float startX = centerX - f26;
                path.moveTo(startX, centerY - 10.0f);
                path.lineTo(centerX + f26, centerY);
                path.lineTo(startX, centerY + 10.0f);
                canvas.drawPath(path, paint4);
            }
        }
        for (int i4 = 0; i4 < 4; i4++) {
            float f27 = ((float) i4 - 1.5f) * 12.0f * 2.0f + textX;
            float f28 = rectF.bottom + 40.0f;
            J4 j45 = this.a;
            j45.z6(canvas, f27 - 8.0f, f28 - 8.0f, f27 + 8.0f, f28 + 8.0f, 8.0f, i4 != this.v ? j45.e : j45.i);
        }
    }

    // Draws the v17 cards: 21 language, 22 welcome with the Wi-Fi and account icons, 23 title with text. Suggested name: drawV17Card.
    public final void o(Canvas canvas, O2 step, float width, float height, N2 onNext) {
        float fade = this.K(true);
        int layer = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade));
        J4 j4 = this.a;
        Typeface fontRegular = j4.z1;
        Typeface fontMedium = j4.A1;
        int n = step.a;
        RectF rectF;
        String text2;
        boolean flag;
        if (n == 21) {
            float left3 = (width - 624.0f) / 2.0f;
            float top4 = (height - 652.0f) / 2.0f;
            float right = 624.0f + left3;
            j4.z6(canvas, left3, top4, right, top4 + 652.0f, 16.0f, j4.a);
            float top5 = top4 + 48.0f;
            RectF rectF2 = new RectF(left3 + 48.0f, top5, right - 48.0f, 436.0f + top5);
            j4.z6(canvas, rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, 8.0f, j4.e);
            canvas.save();
            canvas.clipRect(rectF2);
            for (int i2 = 0; i2 < 7; i2++) {
                float top6 = rectF2.top + (float) (i2 * 32) * 2.0f;
                if (i2 == 0) {
                    j4.z6(canvas, rectF2.left, top6, rectF2.right, top6 + 64.0f, 8.0f, j4.i);
                }
                this.a.f8(canvas, P2.C[i2], rectF2.left + 32.0f, 42.0f + top6, 28.0f, i2 != 0 ? 0x55ffffff : -1, fontRegular, Paint.Align.LEFT, 0.0f);
            }
            canvas.restore();
            float f5 = rectF2.bottom;
            rectF = new RectF(rectF2.left, f5 + 40.0f, rectF2.right, f5 + 120.0f);
            flag = fade > 0.9f;
            text2 = null;
        } else {
            if (n == 22) {
                float left2 = (width - 688.0f) / 2.0f;
                float top2 = (height - 536.0f) / 2.0f;
                j4.z6(canvas, left2, top2, left2 + 688.0f, top2 + 536.0f, 16.0f, j4.a);
                float f3 = top2 + 48.0f;
                float textX2 = width / 2.0f;
                j4.f8(canvas, step.b, textX2, f3 + 44.0f, 48.0f, j4.f, fontMedium, Paint.Align.CENTER, 0.0f);
                float top3 = f3 + 96.0f;
                String[] texts = new String[]{"Wi-Fi", "Account"};
                for (int i = 0; i < 2; i++) {
                    float iconX = (float) ((i * 2 - 1) * 50) * 2.0f + textX2;
                    j4.z6(canvas, iconX - 36.0f, top3, iconX + 36.0f, top3 + 72.0f, 36.0f, j4.e);
                    int iconColor;
                    String text;
                    float iconY;
                    if (i == 0) {
                        iconY = top3 + 36.0f;
                        iconColor = j4.f;
                        text = "wifi_on_filled_24";
                    } else {
                        iconY = top3 + 36.0f;
                        iconColor = j4.f;
                        text = "profile_filled_48";
                    }
                    j4.M1(canvas, text, iconX, iconY, 48.0f, iconColor);
                    j4.f8(canvas, texts[i], iconX, top3 + 116.0f, 28.0f, j4.f, fontRegular, Paint.Align.CENTER, 0.0f);
                }
                float f4 = top3 + 168.0f;
                j4.f8(canvas, step.c, textX2, f4 + 30.0f, 28.0f, j4.h, fontRegular, Paint.Align.CENTER, 0.0f);
                rectF = new RectF((width - 560.0f) / 2.0f, 80.0f + f4, (width + 560.0f) / 2.0f, f4 + 160.0f);
                flag = fade > 0.9f;
            } else {
                ArrayList lines = this.I(672.0f, 28.0f, fontRegular, step.c);
                float f = step.g != 4 ? 672.0f : 480.0f;
                float f2 = (float) (lines.size() * 20) * 2.0f + 160.0f + 40.0f + 80.0f + 64.0f;
                float left = (width - 800.0f) / 2.0f;
                float top = (height - f2) / 2.0f;
                j4.z6(canvas, left, top, 800.0f + left, top + f2, 16.0f, j4.a);
                float textX = width / 2.0f;
                j4.f8(canvas, step.b, textX, top + 64.0f + 44.0f, 48.0f, j4.f, fontMedium, Paint.Align.CENTER, 0.0f);
                float textBottom = this.L(canvas, lines, textX, top + 160.0f, 28.0f, 40.0f, j4.h, fontRegular, Paint.Align.CENTER);
                rectF = new RectF((width - f) / 2.0f, textBottom + 40.0f, (width + f) / 2.0f, textBottom + 120.0f);
                flag = fade > 0.9f;
            }
            text2 = step.e;
        }
        this.D(canvas, rectF, text2, flag, onNext);
        canvas.restoreToCount(layer);
    }

    // Draws the current step of the setup film for v1, v17, v44, v50 and v57. Suggested name: drawStep.
    public final void p(Canvas canvas, float width, float height) {
        O2 o2 = this.e[this.f];
        double elapsed = this.a.F1 - this.g;
        if (o2.a == 6) {
            this.h(canvas, null, null, false);
            J4 j4 = this.a;
            j4.z6(canvas, 0.0f, 0.0f, width, height, j4.x6() ? 32.0f : 16.0f, this.a.a);
            J4 j42 = this.a;
            float radius = (float) (j42.C4() ? 10 : 4) * 2.0f;
            if (!j42.y8 && !j42.x8) {
                j42.M4();
            }
            float textX = width / 2.0f;
            j42.f8(canvas, "Personalize Your Meta Avatar", textX, 160.0f, 32.0f, j42.f, j42.A1, Paint.Align.CENTER, 0.0f);
            j42.f8(canvas, "Turn on your 3D Avatar & Home Mirror or keep it disabled.", textX, 192.0f, 19.0f, j42.h, j42.z1, Paint.Align.CENTER, width - 120.0f);
            float right = width - 96.0f;
            boolean showHomeMirror = j42.a1.getBoolean("show_home_mirror", false);
            RectF rectF = new RectF(96.0f, 212.0f, right, 286.0f);
            j42.z6(canvas, rectF.left, rectF.top, rectF.right, rectF.bottom, radius, j42.e);
            j42.f8(canvas, "Enable 3D Avatar & Home Mirror", rectF.left + 24.0f, rectF.top + 34.0f, 21.0f, j42.f, j42.A1, Paint.Align.LEFT, rectF.width() - 160.0f);
            j42.f8(canvas, showHomeMirror ? "Enabled \u2014 appears on your body and in your Home Mirror" : "Disabled \u2014 enable or customize anytime in Settings", rectF.left + 24.0f, rectF.top + 60.0f, 16.0f, j42.h, j42.z1, Paint.Align.LEFT, rectF.width() - 160.0f);
            RectF rectF2 = new RectF(rectF.right - 98.0f, rectF.centerY() - 19.0f, rectF.right - 24.0f, rectF.centerY() + 19.0f);
            j42.w0(canvas, j42.N3, "wel:mirTog", rectF2, 19.0f, showHomeMirror ? j42.i : 0x33ffffff, j42.l, new T2(11, j42, showHomeMirror));
            j42.w1.setColor(-1);
            canvas.drawCircle(showHomeMirror ? rectF2.right - 19.0f : rectF2.left + 19.0f, rectF2.centerY(), 14.0f, j42.w1);
            int value = a.b(j42.a1, "av_id", 0, 31, 0);
            j42.k5 = Math.max(0, Math.min(1, j42.k5));
            float f = (right - 96.0f - 7.0f * 12.0f) / 8.0f;
            for (int i = 0; i < 16; i++) {
                int n = j42.k5 * 16 + i;
                if (n >= 32) {
                    break;
                }
                float left = a.l(f, 12.0f, (float) (i % 8), 96.0f);
                float top = (float) (i / 8) * 156.0f + 304.0f;
                RectF rectF3 = new RectF(left, top, left + f, 144.0f + top);
                boolean flag = n == value;
                j42.z6(canvas, rectF3.left, rectF3.top, rectF3.right, rectF3.bottom, radius, flag ? 0xff1d3558 : j42.e);
                if (j42.w8[n] == null) {
                    j42.f8(canvas, a.f("#", n + 1), rectF3.centerX(), rectF3.centerY() + 8.0f, 20.0f, j42.h, j42.A1, Paint.Align.CENTER, 0.0f);
                } else {
                    Path path = a.d(canvas);
                    path.addRoundRect(rectF3, radius, radius, Path.Direction.CW);
                    canvas.clipPath(path);
                    canvas.drawBitmap(j42.w8[n], null, new RectF(rectF3.left - 4.0f, rectF3.top + 4.0f, rectF3.right + 4.0f, rectF3.bottom + 18.0f), j42.x1);
                    canvas.restore();
                }
                if (flag) {
                    j42.C5(canvas, rectF3, radius, j42.i, 3.0f);
                }
                j42.i6(j42.N3, a.f("wel:av:", n), rectF3, new F3(j42, n, 10));
            }
            float top2 = height - 92.0f;
            float top3 = top2 + 4.0f;
            float bottom = top2 + 58.0f;
            RectF rectF4 = new RectF(96.0f, top3, 224.0f, bottom);
            j42.R7(canvas, "wel:avPrev", rectF4, "< Prev", false, new I3(j42, 27));
            j42.f8(canvas, a.g("Page ", j42.k5 + 1, " / 2"), 76.0f + rectF4.right, top2 + 38.0f, 18.0f, j42.h, j42.A1, Paint.Align.CENTER, 0.0f);
            float f2 = rectF4.right;
            j42.R7(canvas, "wel:avNext", new RectF(f2 + 152.0f, top3, f2 + 280.0f, bottom), "Next >", false, new I3(j42, 28));
            float bottom2 = top2 + 64.0f;
            RectF rectF5 = new RectF(right - 230.0f, top2, right, bottom2);
            j42.R7(canvas, "wel:finish", rectF5, "Continue", true, new I3(j42, 29));
            float f3 = rectF5.left;
            j42.R7(canvas, "wel:back", new RectF(f3 - 148.0f, top2, f3 - 14.0f, bottom2), "Back", false, new M3(j42, 0));
            return;
        }
        String text = o2.d;
        String text2 = text != null ? "setup/".concat(text) : null;
        RectF rectF6 = new RectF(0.0f, 0.0f, 1760.0f, 990.0f);
        boolean flag2 = text2 != null && this.a.c0.c(text2);
        boolean flag3 = flag2 && this.a.c0.e;
        boolean flag4 = flag2 && (this.a.c0.d || flag3);
        N2 n2 = new N2(this, 0);
        J4 j43 = this.a;
        Typeface fontRegular = j43.z1;
        Typeface fontMedium = j43.A1;
        int n3 = o2.a;
        if (n3 == 2) {
            float f4 = height / 1192.0f;
            float f5 = f4 * 1878.0f;
            float left2 = (width - f5) / 2.0f;
            float bottom3 = height - f4 * 148.0f;
            float f6 = Math.min(f5, bottom3 * 16.0f / 9.0f);
            J4 j44 = this.a;
            j44.z6(canvas, left2, 0.0f, left2 + f5, height, j44.x6() ? 32.0f : 16.0f, this.a.a);
            RectF rectF7 = new RectF((width - f6) / 2.0f, 0.0f, (width + f6) / 2.0f, bottom3);
            Paint paint = new Paint();
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            if (flag2 && this.a.c0.i()) {
                canvas.drawRect(rectF7, paint);
            }
            this.h(canvas, rectF7, text2, true);
            float textSize = f4 * 48.0f;
            this.L(canvas, this.I(f5 - 80.0f, textSize, fontMedium, o2.b), width / 2.0f, f4 * 40.0f + bottom3, textSize, f4 * 56.0f, this.a.f, fontMedium, Paint.Align.CENTER);
            return;
        }
        if (n3 == 3) {
            boolean flag5 = flag4 || this.t == this.f && this.s >= 0.0;
            float fade = this.K(flag5);
            if (flag5) {
                boolean flag6 = this.a.r == 2;
                if (!(fade >= 1.0f) || flag6) {
                    this.h(canvas, rectF6, text2, false);
                } else {
                    this.h(canvas, null, null, false);
                }
                int layer = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade));
                if (flag6) {
                    this.S(canvas, "Safety", new String[]{"Your health and safety are important in VR. By tapping Acknowledge, you understand the Oculus health and safety warnings in the video and in online resources, and you agree to show them to other people using your device.", "You can find this video again in your Oculus settings. Read the complete health and safety warnings at oculus.com/warnings."}, o2.e, 340.0f, fade > 0.9f, n2);
                    canvas.restoreToCount(layer);
                    return;
                }
                Bitmap bitmap = this.A("health_and_safety_ack.png");
                if (bitmap == null) {
                    this.a.z6(canvas, 0.0f, 0.0f, 1760.0f, 990.0f, 0.0f, 0xff111111);
                } else {
                    canvas.drawBitmap(bitmap, null, rectF6, new Paint(2));
                }
                this.S(canvas, "Quest Safety", new String[]{"Your health and safety are important in VR. By tapping Acknowledge, you understand the Quest health and safety warnings in the video and in online resources, and you agree to show them to other people using your device.", "You can find this video again in your Quest settings. Read the complete health and safety warnings at oculus.com/warnings."}, o2.e, 280.0f, fade > 0.9f, n2);
                canvas.restoreToCount(layer);
                return;
            }
            this.h(canvas, rectF6, text2, false);
            float f7 = (float) this.a.c0.n / 1000.0f;
            Object[][] objects = this.a.r != 2 ? P2.z : P2.y;
            int count = objects.length;
            for (int i2 = 0; i2 < count; i2++) {
                Object[] objects2 = objects[i2];
                float floatValue = ((Float) objects2[1]).floatValue();
                float floatValue2 = ((Float) objects2[2]).floatValue();
                if (!(f7 < floatValue) && !(f7 >= floatValue2)) {
                    float f8 = Math.max(0.0f, Math.min(1.0f, Math.min((f7 - floatValue) / 0.3f, (floatValue2 - f7) / 0.3f)));
                    P2.J(canvas, new RectF(0.0f, 693.0f, 1760.0f, 990.0f), 0.0f, 693.0f, 0.0f, 990.0f, 0, Color.argb(Math.round(f8 * 230.0f), 0, 0, 0));
                    this.L(canvas, this.I(976.0f, 48.0f, this.a.A1, this.a.r != 1 ? (String) objects2[0] : ((String) objects2[0]).replace("Guardian ", "")), 128.0f, 806.0f, 48.0f, 56.0f, Color.argb(Math.round(f8 * 255.0f), 255, 255, 255), this.a.A1, Paint.Align.LEFT);
                }
            }
            if (!this.a.a1.getBoolean("setup_again", false)) {
                return;
            }
            RectF rectF8 = new RectF(1232.0f, 782.0f, 1632.0f, 862.0f);
            J4 j45 = this.a;
            j45.w0(canvas, 2, "su:skip", rectF8, j45.x6() ? 40.0f : 8.0f, 0x33ffffff, 0x55ffffff, new N2(this, 2));
            this.a.f8(canvas, "Skip", rectF8.centerX(), rectF8.centerY() + 10.0f, 28.0f, -1, fontMedium, Paint.Align.CENTER, 0.0f);
            return;
        }
        if (n3 != 4) {
            switch (n3) {
                case 10:
                    this.h(canvas, rectF6, text2, true);
                    return;
                case 11: {
                    this.h(canvas, rectF6, text2, true);
                    float fade2 = this.K(elapsed > 20.0);
                    if (!(fade2 > 0.0f)) {
                        return;
                    }
                    int argb = Color.argb(Math.round(fade2 * 255.0f), 20, 24, 28);
                    String text3 = o2.b;
                    float textX2 = width / 2.0f - (text3 != null ? this.a.X4(text3, 48.0f, fontMedium) : 40.0f) / 2.0f + 44.0f;
                    this.a.C5(canvas, new RectF(textX2 - 88.0f, 1018.0f, textX2 - 40.0f, 1066.0f), 24.0f, argb, 4.0f);
                    this.a.f8(canvas, "?", textX2 - 64.0f, 1054.0f, 34.0f, argb, fontMedium, Paint.Align.CENTER, 0.0f);
                    String text4 = o2.b;
                    if (text4 == null) {
                        return;
                    }
                    this.a.f8(canvas, text4, textX2, 1060.0f, 48.0f, argb, fontMedium, Paint.Align.LEFT, 0.0f);
                    return;
                }
                case 12: {
                    this.h(canvas, rectF6, text2, true);
                    float fade3 = this.K(elapsed > 3.5);
                    if (!(fade3 > 0.0f)) {
                        return;
                    }
                    int layer2 = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade3));
                    float f9 = width / 2.0f;
                    this.D(canvas, new RectF(f9 - 232.0f, height - 82.0f, f9 + 232.0f, height - 2.0f), null, fade3 > 0.9f, n2);
                    canvas.restoreToCount(layer2);
                    return;
                }
                case 13:
                case 17: {
                    this.h(canvas, rectF6, text2, o2.i == 0);
                    if (o2.i > 0 && this.a.c0.c(text2)) {
                        n1 then1 = this.a.c0;
                        int n4 = o2.i;
                        then1.p = o2.h;
                        then1.q = n4;
                    }
                    float fade4 = this.K(o2.a != 17 ? (this.a.c0.o || flag3 ? true : flag4) : elapsed > 0.5);
                    if (fade4 <= 0.0f) {
                        return;
                    }
                    int layer3 = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade4));
                    boolean flag7 = this.f > 0 && o2.a == 13;
                    float f10 = flag7 ? 96.0f : 64.0f;
                    float f11;
                    ArrayList arrayList;
                    ArrayList arrayList2;
                    if (o2.a == 13) {
                        arrayList = this.I(528.0f, 48.0f, fontMedium, o2.b);
                        arrayList2 = this.I(528.0f, 28.0f, fontRegular, o2.c);
                        int size = arrayList.size();
                        f11 = (float) (arrayList2.size() * 20) * 2.0f + a.a((float) (size * 28), 2.0f, f10, 24.0f) + 48.0f + 80.0f + 64.0f;
                    } else {
                        arrayList = null;
                        arrayList2 = null;
                        f11 = 336.0f;
                    }
                    float f12 = Math.max(400.0f, f11);
                    float top4 = (height - f12) / 2.0f;
                    J4 j46 = this.a;
                    float bottom4 = top4 + f12;
                    j46.z6(canvas, 1064.0f, top4, 1720.0f, bottom4, j46.x6() ? 32.0f : 16.0f, this.a.a);
                    if (flag7) {
                        this.d(canvas, 1088.0f, top4 + 24.0f, this.a.f);
                    }
                    if (o2.a == 13) {
                        this.L(canvas, arrayList2, 1128.0f, this.L(canvas, arrayList, 1128.0f, top4 + f10, 48.0f, 56.0f, this.a.f, fontMedium, Paint.Align.LEFT) + 24.0f, 28.0f, 40.0f, this.a.h, fontRegular, Paint.Align.LEFT);
                    } else {
                        J4 j47 = this.a;
                        float f13 = top4 + 64.0f;
                        float textY = f13 + 50.0f;
                        j47.f8(canvas, "English", 1128.0f, textY, 28.0f, j47.f, fontMedium, Paint.Align.LEFT, 0.0f);
                        this.a.C5(canvas, new RectF(1616.0f, 20.0f + f13, 1656.0f, f13 + 60.0f), 20.0f, this.a.i, 4.0f);
                        J4 j48 = this.a;
                        j48.z6(canvas, 1626.0f, f13 + 30.0f, 1646.0f, textY, 10.0f, j48.i);
                    }
                    float bottom5 = bottom4 - 64.0f;
                    this.D(canvas, new RectF(1128.0f, bottom5 - 80.0f, 1656.0f, bottom5), o2.e, fade4 > 0.9f, n2);
                    canvas.restoreToCount(layer3);
                    return;
                }
                case 14:
                case 16:
                    break;
                case 15: {
                    this.h(canvas, null, null, false);
                    float left3 = (width - 1024.0f) / 2.0f;
                    ArrayList lines = this.I(896.0f, 48.0f, fontMedium, o2.b);
                    ArrayList lines2 = this.I(896.0f, 28.0f, fontRegular, o2.c);
                    int size2 = lines.size();
                    float f14 = (float) (lines2.size() * 20) * 2.0f + a.a((float) (size2 * 28), 2.0f, 500.80417f, 24.0f) + 60.0f + 80.0f + 64.0f;
                    float top5 = (height - f14) / 2.0f;
                    float radius2 = this.a.x6() ? 32.0f : 16.0f;
                    float fade5 = this.K(true);
                    int layer4 = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade5));
                    J4 j49 = this.a;
                    float right2 = left3 + 1024.0f;
                    j49.z6(canvas, left3, top5, right2, top5 + f14, radius2, j49.a);
                    Bitmap bitmap2 = this.A("stay_seated.png");
                    if (bitmap2 != null) {
                        Path path2 = a.d(canvas);
                        float bottom6 = top5 + 436.80417f;
                        path2.addRoundRect(new RectF(left3, top5, right2, bottom6), new float[]{radius2, radius2, radius2, radius2, 0.0f, 0.0f, 0.0f, 0.0f}, Path.Direction.CW);
                        canvas.clipPath(path2);
                        canvas.drawBitmap(bitmap2, null, new RectF(left3, top5, right2, bottom6), new Paint(2));
                        canvas.restore();
                    }
                    float textX3 = width / 2.0f;
                    float textBottom = this.L(canvas, lines2, textX3, this.L(canvas, lines, textX3, top5 + 436.80417f + 64.0f, 48.0f, 56.0f, this.a.f, fontMedium, Paint.Align.CENTER) + 24.0f, 28.0f, 40.0f, this.a.h, fontRegular, Paint.Align.CENTER);
                    this.D(canvas, new RectF(left3 + 64.0f, textBottom + 60.0f, right2 - 64.0f, textBottom + 140.0f), o2.e, fade5 > 0.9f, n2);
                    canvas.restoreToCount(layer4);
                    return;
                }
                case 18: {
                    this.h(canvas, null, null, false);
                    float left4 = (width - 1024.0f) / 2.0f;
                    float top6 = (height - 388.0f) / 2.0f;
                    float radius3 = this.a.x6() ? 32.0f : 16.0f;
                    J4 j410 = this.a;
                    float right3 = left4 + 1024.0f;
                    j410.z6(canvas, left4, top6, right3, top6 + 388.0f, radius3, j410.a);
                    float textX4 = width / 2.0f;
                    float textBottom2 = this.L(canvas, this.I(896.0f, 48.0f, fontMedium, o2.b), textX4, top6 + 64.0f, 48.0f, 56.0f, this.a.f, fontMedium, Paint.Align.CENTER);
                    float top7 = this.L(canvas, this.I(896.0f, 28.0f, fontRegular, o2.c), textX4, textBottom2 + 24.0f, 28.0f, 40.0f, this.a.h, fontRegular, Paint.Align.CENTER) + 60.0f;
                    float bottom7 = top7 + 80.0f;
                    RectF rectF9 = new RectF(left4 + 64.0f, top7, textX4 - 12.0f, bottom7);
                    J4 j411 = this.a;
                    float radius4 = j411.x6() ? 40.0f : 8.0f;
                    J4 j412 = this.a;
                    j411.w0(canvas, 2, "su:other", rectF9, radius4, j412.e, j412.l, n2);
                    this.a.f8(canvas, o2.f, rectF9.centerX(), rectF9.centerY() + 10.0f, 28.0f, this.a.f, fontMedium, Paint.Align.CENTER, 0.0f);
                    this.D(canvas, new RectF(textX4 + 12.0f, top7, right3 - 64.0f, bottom7), o2.e, true, new N2(this, 1));
                    return;
                }
                default:
                    switch (n3) {
                        case 20:
                            this.h(canvas, rectF6, text2, false);
                            return;
                        case 21:
                        case 22:
                        case 23:
                            this.h(canvas, null, null, false);
                            this.o(canvas, o2, width, height, n2);
                            return;
                        case 24:
                            this.n(canvas, width, height);
                            return;
                        case 25: {
                            boolean flag8 = o2.h == 0;
                            this.h(canvas, null, null, false);
                            int layer5 = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(this.K(true) * 255.0f));
                            float textX5 = width / 2.0f;
                            float f15 = height / 2.0f;
                            float f16 = f15 - 174.0f;
                            J4 j413 = this.a;
                            Typeface fontRegular2 = j413.z1;
                            j413.w0(canvas, 2, "su:next", new RectF(0.0f, 0.0f, width, height), 0.0f, 0, 0, null);
                            ArrayList lines3 = this.I(1000.0f, 40.0f, fontRegular2, flag8 ? "Move the headset up and down until the horizontal lines are clear and level." : "Move the slider left or right until the vertical lines are clear.");
                            this.L(canvas, lines3, textX5, f16 - 40.0f - (float) (lines3.size() * 24) * 2.0f, 40.0f, 48.0f, 0xffdddddd, fontRegular2, Paint.Align.CENTER);
                            this.C(canvas, "v1/img_ipd_headset.png", textX5, f16 + 162.0f, 534.0f);
                            this.C(canvas, flag8 ? "v1/img_ipd_horizontal.png" : "v1/img_ipd_vertical.png", textX5 + 2.0f, f15 + 2.0f, flag8 ? 386.0f : 38.0f);
                            float f17 = f15 + 174.0f;
                            float centerX;
                            J4 j414;
                            String text5;
                            float textY2;
                            if (!flag8) {
                                centerX = textX5 - 150.0f;
                                this.C(canvas, "v1/img_ipd_arrow_left_right.png", centerX, f17 + 89.0f, 154.0f);
                                textY2 = f17 + 152.0f;
                                j414 = this.a;
                                text5 = "Adjust";
                            } else {
                                centerX = textX5 + 150.0f;
                                this.C(canvas, "v1/img_ipd_arrow_up.png", centerX, f17 + 88.0f, 58.0f);
                                textY2 = f17 + 154.0f;
                                j414 = this.a;
                                text5 = "Continue";
                            }
                            j414.f8(canvas, text5, centerX, textY2, 40.0f, 0xffdddddd, fontRegular2, Paint.Align.CENTER, 0.0f);
                            canvas.restoreToCount(layer5);
                            return;
                        }
                        default:
                            this.m(canvas, o2, width, height, n2);
                            return;
                    }
            }
        }
        boolean flag9 = n3 == 4;
        int n5 = !flag9 || j43.r == 2 ? 0 : 1;
        boolean flag10;
        L192: {
            this.h(canvas, rectF6, text2, (n5 ^ 1) != 0);
            if (n5 == 0) {
                if (elapsed > 0.5) {
                    if (flag2 && this.a.c0.i()) {
                        flag10 = true;
                        break L192;
                    }
                    if (flag3) {
                        flag10 = true;
                        break L192;
                    }
                }
                flag10 = false;
            } else {
                flag10 = flag4 && this.a.c0.h > 0L && SystemClock.uptimeMillis() - this.a.c0.h > 500L;
            }
        }
        float fade6 = this.K(flag10);
        if (fade6 <= 0.0f) {
            return;
        }
        int layer6 = canvas.saveLayerAlpha(0.0f, 0.0f, width, height, Math.round(255.0f * fade6));
        String text6 = o2.b;
        String[] texts = new String[]{o2.c};
        String text7 = o2.a != 16 ? o2.e : null;
        float f18 = this.a.r != 2 ? 280.0f : 244.0f;
        boolean flag11 = fade6 > 0.9f;
        if (flag9) {
            n2 = new N2(this, 3);
        }
        this.S(canvas, text6, texts, text7, f18, flag11, n2);
        canvas.restoreToCount(layer6);
    }

    // LEFT OUT: Rift and Home 1.0. Method q(Canvas, float, float) draws the whole Rift setup (38 KB of smali).

    // Environment of the step: -1 none (black), 8 Rift, 255, 254, 4 or 2 by O2.g. Suggested name: stepEnvironment.
    // UNSURE: names of the special values 254 and 255.
    public final int r() {
        if (this.b == 1) {
            return -1;
        }
        if (this.a.v4()) {
            return 8;
        }
        int n = this.e[this.f].g;
        if (n == 0) {
            return 255;
        }
        if (n == 3) {
            return 254;
        }
        if (n == 4) {
            return 4;
        }
        if (n == 5) {
            return -1;
        }
        return 2;
    }

    // Draws a labelled text field of the account page. Suggested name: drawTextField.
    public final void s(Canvas canvas, String hitId, RectF rect, String label, String value, String placeholder, boolean focused, int borderColor, Runnable onClick) {
        this.a.f8(canvas, label, rect.left, rect.top - 14.0f, 18.0f, 0xff9aa0a8, this.p, Paint.Align.LEFT, rect.width());
        this.a.w0(canvas, 2, hitId, rect, 14.0f, 0xff17191d, 0xff23262c, onClick);
        if (focused) {
            borderColor = 0xfff2f3f5;
        }
        this.a.C5(canvas, rect, 14.0f, borderColor, focused ? 2.0f : 1.5f);
        boolean flag = value.isEmpty();
        if (!flag) {
            if (focused) {
                value = value.concat("|");
            }
        } else {
            value = focused ? "|" : placeholder;
        }
        this.a.f8(canvas, value, rect.left + 22.0f, rect.centerY() + 8.0f, 23.0f, flag ? (focused ? 0xfff2f3f5 : 0xff5b6068) : 0xfff2f3f5, this.p, Paint.Align.LEFT, rect.width() - 44.0f);
    }

    // Opens a page of the Metulas setup and saves it in "setup_page". Suggested name: goToPage.
    public final void t(int page) {
        this.c = page;
        J4 j4 = this.a;
        j4.a1.edit().putInt("setup_page", page).apply();
        j4.E0();
        this.g = j4.F1;
        j4.R4(2);
    }

    // Draws the title and the subtitle of a Metulas setup page. Suggested name: drawPageHeader.
    public final void u(Canvas canvas, float right, String title, String subtitle) {
        float maxWidth = right - 72.0f;
        this.a.f8(canvas, title, 72.0f, 168.0f, 42.0f, 0xfff2f3f5, this.o, Paint.Align.LEFT, maxWidth);
        this.a.t8(canvas, subtitle, 72.0f, 208.0f, maxWidth, 20.0f, this.p, 28.0f);
    }

    // Height of the setup window in pixels. Suggested name: windowHeight.
    public final int v() {
        if (this.b == 1) {
            return 880;
        }
        if (this.a.v4()) {
            return 1152;
        }
        if (this.b()) {
            return 860;
        }
        if (this.a.r != 3) {
            return 1102;
        }
        return 1240;
    }

    // LEFT OUT: Rift and Home 1.0. Method x(Canvas, float, float, float, float, int, int, String, Typeface) draws a label with a dashed pointer; only q calls it.

    // Background music of the step, or null. Suggested name: stepMusic.
    public final String y() {
        if (this.b != 2 || this.a.v4()) {
            return null;
        }
        int n = this.e[this.f].g;
        if (this.a.r == 3) {
            return null;
        }
        if (this.a.r != 2) {
            if (n == 0) {
                return null;
            }
            if (n != 1) {
                return "setup/quest/post_ota_env.ogg";
            }
            return "setup/quest/pre_ota_env.ogg";
        }
        if (n != 4) {
            if (n != 0) {
                return "setup/v17/music_first_time_nux_light_loop.ogg";
            }
            return "setup/v17/music_first_time_nux_dark_loop.ogg";
        }
        if (!(this.a.F1 - this.g < 13.699999809265137)) {
            return "setup/v17/music_first_time_nux_home_loop.ogg";
        }
        return "setup/v17/music_first_time_nux_home_intro.ogg";
    }
}
