package o;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.FeatureInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.PhoneVr;
import java.util.ArrayList;

/**
 * Guardian boundary setup for each menu version. Suggested name: GuardianSetup. A-I=colours, J=clear paint, K=fill paint, z=setup already offered in this
 * run. a=menu, b=native state (1 area state, 2 area size, 4 floor height, 5 outside, 8 drawing, 10 tracked, 12 openness), c=step, d=previous step,
 * e=native mode, f=mode for step 14, g=step start, h=time outside, i=time of first tracking, j=time of the menu, k=centre again, l=settings loaded,
 * m=stationary, n=boundary on, o=app without system boundary, p=was drawing, q=video shown, r=started by first setup, s=end action, t=background sound,
 * u=drawing sound, v=effect sound, w=card rectangle, x=fade, y=stationary chosen (v1).
 * Same name for a field and a method: A, B, C, D, E, F, G, a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p, q, r, s, t, u, v, w, x, y, z. Name conflict:
 * a. without "this." is the class o.a, not the field.
 */
public final class s1 {
    public static final float[] A;
    public static final float[] B;
    public static final float[] C;
    public static final float[] D;
    public static final float[] E;
    public static final float[] F;
    public static final float[] G;
    public static final float[] H;
    public static final float[] I;
    public static final Paint J;
    public static final Paint K;
    public static boolean z;
    public final J4 a;
    public final float[] b;
    public int c;
    public int d;
    public int e;
    public int f;
    public double g;
    public double h;
    public double i;
    public double j;
    public boolean k;
    public boolean l;
    public boolean m;
    public boolean n;
    public boolean o;
    public boolean p;
    public boolean q;
    public boolean r;
    public Runnable s;
    public MediaPlayer t;
    public MediaPlayer u;
    public MediaPlayer v;
    public RectF w;
    public float x;
    public boolean y;

    // Fills the wall colours (RGB 0 to 1) and the two paints.
    static {
        s1.A = new float[]{0.114f, 0.294f, 0.98f};
        s1.B = new float[]{0.051f, 0.929f, 0.98f};
        s1.C = new float[]{0.933f, 0.071f, 0.902f};
        s1.D = new float[]{0.353f, 0.22f, 0.984f};
        s1.E = new float[]{0.23f, 0.898f, 0.827f};
        s1.F = new float[]{0.051f, 0.851f, 0.984f};
        s1.G = new float[]{0.518f, 0.012f, 0.957f};
        s1.H = new float[]{0.98f, 0.055f, 0.898f};
        s1.I = new float[]{0.455f, 0.059f, 0.98f};
        Paint paint = new Paint(1);
        s1.J = paint;
        s1.K = new Paint(1);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    // Sets the start values; the card canvas is 1200 x 1270.
    public s1(J4 menu) {
        this.b = new float[14];
        this.e = -1;
        this.f = -1;
        this.i = -1.0;
        this.w = new RectF(0.0f, 0.0f, 1200.0f, 1270.0f);
        this.x = 1.0f;
        this.a = menu;
    }

    // Action of the button "Stationary": goes to step 9. Suggested name: chooseStationary.
    public static void a(s1 self) {
        self.o(9);
    }

    // True when the app asks for no system boundary (feature com.oculus.feature.BOUNDARYLESS_APP). Suggested name: isBoundaryless.
    public static boolean i(Context context) {
        try {
            FeatureInfo[] features = context.getPackageManager().getPackageInfo(context.getPackageName(), 16384).reqFeatures;
            if (features == null) {
                return false;
            }
            int count = features.length;
            for (int n = 0; n < count; n++) {
                if ("com.oculus.feature.BOUNDARYLESS_APP".equals(features[n].name)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // Boundary settings as one text for other apps: circle flag, sensitivity, floor, colour, points. Suggested name: exportConfig.
    public static String m(Context context) {
        if (!s1.i(context)) {
            return null;
        }
        if (PhoneVr.b(context)) {
            return null;
        }
        if (s1.removed(context)) { // not in the original
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences("v40shell", 0);
        String circle = prefs.getBoolean("guard_circle", true) ? "1 " : "0 ";
        float guardSens = prefs.getFloat("guard_sens", 1.0f);
        float guardFloor = prefs.getFloat("guard_floor", 0.0f);
        String rgb = prefs.getString("guard_rgb", "0.11 0.45 1.0");
        return circle + guardSens + " " + guardFloor + " " + rgb + " " + prefs.getString("guard_pts", "");
    }

    // Not in the original: true when the user switched the boundary of Metulas off (pref no_boundary).
    public static boolean removed(Context context) {
        return context.getSharedPreferences("v40shell", 0).getBoolean("no_boundary", false);
    }

    // Not in the original: switches the boundary off or on again. The drawn boundary stays saved. Running games keep theirs until they start again.
    public final void setRemoved(boolean off) {
        J4 menu = this.a;
        menu.a1.edit().putBoolean("no_boundary", off).commit();
        if (!this.b()) {
            this.q();
        }
        menu.d6();
        menu.h6();
    }

    // Saves the finished boundary; points are rounded to 1 mm. p1 is true for stationary. Suggested name: save.
    public final void A(boolean stationary) {
        float[] points = MainActivity.nativeGuardPoints();
        StringBuilder sb = new StringBuilder();
        if (!stationary) {
            int count = points.length;
            for (int n = 0; n < count; n++) {
                float value = points[n];
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append((float) Math.round(value * 1000.0f) / 1000.0f);
            }
        }
        this.m = stationary;
        this.n = true;
        this.k = false;
        s1.z = true;
        this.a.a1.edit().putBoolean("no_boundary", false).putBoolean("guard_on", true).putBoolean("guard_circle", stationary).putFloat("guard_floor", this.b[4]).putString("guard_pts", sb.toString()).apply();
    }

    // Starts the setup at the first step of the theme: v1 step 1 or 3, others 2 or 4. Suggested name: start.
    public final void B(Runnable onDone) {
        if (onDone != null && s1.removed(this.a.X0)) { // not in the original: the setup film goes on without drawing a boundary
            onDone.run();
            return;
        }
        this.s = onDone;
        boolean fromFirstSetup = onDone != null;
        this.r = fromFirstSetup;
        J4 menu = this.a;
        int firstStep;
        if (fromFirstSetup) {
            firstStep = this.t() ? 3 : 4;
        } else {
            firstStep = !menu.v4() && !this.t() ? 2 : 1;
        }
        this.u(firstStep);
        menu.Q5(true);
        this.s(true);
    }

    // Starts a new boundary: stationary (step 9) or roomscale. Suggested name: startNew.
    public final void C(boolean stationary) {
        this.B(null);
        this.u(stationary ? 9 : this.t() ? 3 : 4);
    }

    // Stops the drawing sound. Suggested name: stopDrawSound.
    public final void D() {
        MediaPlayer player = this.u;
        if (player == null) {
            return;
        }
        player.release();
        this.u = null;
    }

    // Draws wrapped text lines and returns the y below them. Suggested name: drawLines.
    public final float E(Canvas canvas, ArrayList lines, float x, float y, float width, float textSize, float lineHeight, int color, Typeface regular, Typeface bold, boolean centered) {
        int lineCount = lines.size();
        float top = y;
        int n = 0;
        while (n < lineCount) {
            Object line = lines.get(n);
            n++;
            ArrayList words = (ArrayList) line;
            r1 lastWord = words.isEmpty() ? null : (r1) words.get(words.size() - 1);
            float indent = centered && lastWord != null ? (width - lastWord.c - lastWord.d) / 2.0f : 0.0f;
            int wordCount = words.size();
            int k = 0;
            while (k < wordCount) {
                Object wordObj = words.get(k);
                k++;
                r1 word = (r1) wordObj;
                if (!word.a.isEmpty()) {
                    float wordX = x + indent + word.c;
                    float baseline = 0.36f * textSize + (lineHeight / 2.0f + top);
                    this.a.f8(canvas, word.a, wordX, baseline, textSize, color, word.b ? bold : regular, Paint.Align.LEFT, 0.0f);
                }
            }
            top += lineHeight;
        }
        return top;
    }

    // Per-frame update: p1 time step, p2 active, p3 menu open. Reads the native state, chooses the native mode, changes steps and shows the "outside" card
    // (step 13). Returns the opacity of the normal menu. Suggested name: update.
    public final float F(float dt, boolean active, boolean menuOpen) {
        if (!this.l) {
            if (!active) {
                return 1.0f;
            }
            this.q();
        }
        MainActivity.nativeGuardState(this.b);
        if (this.b[10] > 0.5f && !this.a.s && this.i < 0.0) {
            this.i = this.a.F1;
        }
        if (this.k) {
            double tracked = this.i;
            if (tracked >= 0.0 && this.a.F1 - tracked > 0.8 && !this.b()) {
                this.k = false;
                if (this.n) {
                    MainActivity.nativeGuardDo(1, 1.0f);
                }
            }
        }
        int nextStep;
        L1: {
            nextStep = 8;
            if (this.o && this.n && !this.m && !s1.z) {
                double tracked2 = this.i;
                if (tracked2 >= 0.0 && this.a.F1 - tracked2 > 1.2 && menuOpen && !this.b() && !this.a.g5.a()) {
                    if (this.a.x4()) {
                        // LEFT OUT: Steam
                    }
                    s1.z = true;
                    if (this.a.x4()) {
                        // LEFT OUT: Steam
                    } else {
                        this.B(null);
                        this.u(!this.a.v4() && !this.t() ? 11 : 8);
                    }
                }
            }
        }
        int step = this.c;
        int mode = 3;
        if (step != 3 && step != 4) {
            if (step != 5) {
                mode = step >= 6 && step <= 12 ? 4 : step == 14 ? this.f : this.n && !this.k ? 1 : 0;
            }
        } else {
            mode = 2;
        }
        if (mode != this.e) {
            this.e = mode;
            MainActivity.nativeGuardMode(mode);
        }
        L2: {
            int step2 = this.c;
            if (step2 == 5 || step2 == 8 || step2 == 7) {
                boolean drawing = this.h();
                if (drawing != this.p) {
                    this.p = drawing;
                    if (drawing) {
                        this.D();
                        String drawSound = this.a.v4() ? "r_draw" : "draw";
                        this.u = this.x(1.0f, drawSound, true);
                    } else {
                        this.D();
                    }
                    this.g = Math.min(this.g, this.a.F1 - 0.15);
                    this.a.R4(2);
                }
                int step3 = this.c;
                String doneSound = "complete";
                if (step3 == 5 && this.b[1] > 2.5f && !drawing) {
                    if (this.a.v4()) {
                        // LEFT OUT: Rift (and Home 1.0)
                    }
                    this.y(doneSound, 1.0f);
                    float areaSize = this.b[2];
                    if (areaSize < 1.0f) {
                        nextStep = 6;
                    } else if (areaSize < 2.0f) {
                        nextStep = 7;
                    }
                } else {
                    if (drawing || step3 == 5) {
                        break L2;
                    }
                    J4 menu = this.a;
                    if (!(menu.F1 - this.g > 0.3)) {
                        break L2;
                    }
                    float areaSize2 = this.b[2];
                    nextStep = areaSize2 < 1.0f ? 6 : areaSize2 < 2.0f ? 7 : 8;
                    if (nextStep == step3) {
                        break L2;
                    }
                    if (menu.v4()) {
                        // LEFT OUT: Rift (and Home 1.0)
                    }
                    this.y(doneSound, 1.0f);
                }
                this.u(nextStep);
            }
        }
        L3: {
            double newMenuTime;
            if (!menuOpen) {
                newMenuTime = -1.0;
            } else {
                double menuTime = this.j;
                if (!(menuTime < 0.0)) {
                    if (!(menuTime > 0.0) || !(this.a.F1 - menuTime > 0.4)) {
                        break L3;
                    }
                    this.j = 0.0;
                    if (!this.n || !this.m || this.k || !this.v() || this.a.x4()) {
                        break L3;
                    }
                    MainActivity.nativeGuardDo(1, 1.0f);
                    break L3;
                }
                newMenuTime = this.a.F1;
            }
            this.j = newMenuTime;
        }
        if (this.c == 0 && this.j == 0.0 && this.n && this.v() && !this.a.v4() && !this.a.x4() && menuOpen) {
            if (this.h == 0.0) {
                this.h = this.a.F1;
            }
            if (this.a.F1 - this.h > 0.25) {
                this.u(13);
                this.a.Q5(true);
            }
        } else if (this.c == 13 && (!this.v() || !menuOpen)) {
            this.c = 0;
            this.a.c0.g();
            this.a.Q5(false);
        } else if (!this.v()) {
            this.h = 0.0;
        }
        if (this.c == 13 && this.b[12] < 0.55f) {
            J4 menu2 = this.a;
            double now = menu2.F1;
            if (now - this.g > 1.2) {
                this.g = now;
                menu2.J1 = true;
            }
        }
        if (this.b()) {
            boolean videoReady = this.a.c0.i();
            if (videoReady != this.q) {
                this.q = videoReady;
                this.a.R4(2);
            }
            J4 menu3 = this.a;
            if (menu3.F1 - this.g < 0.5) {
                menu3.R4(2);
            }
        }
        float fade;
        L4: {
            if (this.b() || this.c == 14) {
                J4 menu4 = this.a;
                if (!menu4.L1 || menu4.s) {
                    fade = Math.max(0.0f, this.x - dt / 0.3f);
                    break L4;
                }
            }
            fade = Math.min(1.0f, dt / 0.4f + this.x);
        }
        this.x = fade;
        return fade;
    }

    // Fade-in of a step in 0.25 s; 0 while drawing. Suggested name: stepAlpha.
    public final float G() {
        if (this.h()) {
            return 0.0f;
        }
        return (float) Math.max(0.0, Math.min(1.0, (this.a.F1 - this.g) / 0.25));
    }

    // True while a setup card is open (step not 0 and not 14). Suggested name: isOpen.
    public final boolean b() {
        int step = this.c;
        if (step == 0) {
            return false;
        }
        return step != 14;
    }

    // Draws the round back button, hit id "gn:back". Suggested name: drawBack.
    public final void c(Canvas canvas, float cx, float cy, float scale, int color, Runnable action) {
        float radius = scale * 24.0f;
        RectF rect = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
        O click = new O(this, action, 13);
        this.a.w0(canvas, 2, "gn:back", rect, radius, 0, 587202559, click);
        this.a.M1(canvas, "arrow_left_filled_24", cx, cy, radius, color);
    }

    // Back button of the controller. Returns true when it was used. Suggested name: onBack.
    public final boolean d() {
        if (!this.b()) {
            return false;
        }
        if (this.c == 13) {
            return false;
        }
        q1 card = this.w();
        if (card.k != null) {
            this.a.Y0.g("sfx_back.ogg");
            card.k.run();
            return true;
        }
        if (this.r) {
            return true;
        }
        this.e();
        return true;
    }

    // Cancels the setup with a sound. Suggested name: cancel.
    public final void e() {
        this.a.Y0.g("sfx_back.ogg");
        this.f(false);
    }

    // Ends the setup; loads the saved boundary again when p1 is false. Suggested name: finish.
    public final void f(boolean saved) {
        if (this.c == 0) {
            return;
        }
        this.c = 0;
        J4 menu = this.a;
        menu.c0.g();
        this.s(false);
        this.D();
        if (!saved) {
            this.q();
        }
        this.r();
        menu.Q5(false);
        Runnable onDone = this.s;
        this.s = null;
        if (onDone != null) {
            onDone.run();
        }
        menu.h6();
    }

    // Draws the current setup card. v1: 781 wide with video and links; v17: 32 padding and border; v44, v50 and v57: rounded card. Hit ids gn:1, gn:2, gn:3,
    // gn:back. Suggested name: draw.
    public final void g(Canvas canvas) {
        q1 card = this.w();
        canvas.drawRect(0.0f, 0.0f, 1200.0f, 1270.0f, s1.J);
        ArrayList lines = null;
        float mediaH = 0.0f;
        if (this.a.v4()) {
            // LEFT OUT: Rift (and Home 1.0)
            return;
        }
        if (this.t()) {
            J4 menu = this.a;
            Typeface regular = menu.z1;
            Typeface bold = Typeface.create("sans-serif", 1);
            ArrayList titleLines = this.z(card.a, 565.4f, 44.0f, bold, bold);
            ArrayList bodyLines = this.z(card.b, 737.0f, 33.0f, regular, bold);
            int titleH = titleLines.size() * 24 + 32;
            int bodyH = bodyLines.size() * 18 + titleH + 15;
            int button2H = 33;
            int withButton1 = bodyH + (card.e != null ? 33 : 0);
            if (card.f == null) {
                button2H = 0;
            }
            int withButtons = withButton1 + button2H;
            int linkH = card.g != null ? 23 : 0;
            float textH = (float) (withButtons + linkH + 15);
            String video = card.c;
            if (video != null) {
                mediaH = 229.0f;
            }
            float cardH = (textH + mediaH) * 2.2f;
            float cardTop = (1270.0f - cardH) / 2.0f;
            this.w = new RectF(209.5f, cardTop, 990.5f, cardH + cardTop);
            this.j(canvas, video, new RectF(209.5f, cardTop, 990.5f, 440.0f + cardTop), 6.6000004f);
            float panelTop = mediaH * 2.2f + cardTop;
            this.a.z6(canvas, 209.5f, panelTop, 990.5f, textH * 2.2f + panelTop, 6.6000004f, 0xff111111);
            if (card.k != null) {
                RectF backRect = new RectF(264.5f, panelTop + 46.2f, 317.3f, panelTop + 99.0f);
                O backClick = new O(this, card, 12);
                this.a.w0(canvas, 2, "gn:back", backRect, 26.400002f, 0, 587202559, backClick);
                float backX = backRect.centerX();
                float backY = backRect.centerY();
                this.a.M1(canvas, "arrow_left_filled_24", backX, backY, 52.800003f, 0xffdddddd);
            }
            float buttonsTop = this.E(canvas, bodyLines, 231.5f, this.E(canvas, titleLines, 317.3f, panelTop + 33.0f, 565.4f, 44.0f, 52.800003f, 0xffdddddd, bold, bold, true) + 37.4f, 737.0f, 33.0f, 39.600002f, 0xffdddddd, regular, bold, true) + 33.0f;
            String[] labels = new String[]{card.e, card.f};
            float y = buttonsTop;
            Runnable[] actions = new Runnable[]{card.h, card.i};
            for (int n = 0; n < 2; n++) {
                if (labels[n] != null) {
                    RectF buttonRect = new RectF(319.5f, y, 880.5f, 61.600002f + y);
                    String hitId = a.f("gn:", n + 1);
                    this.a.w0(canvas, 2, hitId, buttonRect, 8.8f, 0xff005bb7, 0xff0880fa, actions[n]);
                    String label = labels[n];
                    float labelX = buttonRect.centerX();
                    float labelY = buttonRect.centerY() + 11.88f;
                    Paint.Align center = Paint.Align.CENTER;
                    float labelMax = buttonRect.width() - 26.400002f;
                    this.a.f8(canvas, label, labelX, labelY, 33.0f, 0xffeeeeee, regular, center, labelMax);
                    y += 72.6f;
                }
            }
            String link = card.g;
            if (link == null) {
                return;
            }
            float linkHalf = menu.X4(link, 33.0f, regular) / 2.0f + 26.400002f;
            RectF linkRect = new RectF(600.0f - linkHalf, y - 4.4f, linkHalf + 600.0f, y + 44.0f);
            boolean linkHover = "gn:3".equals(menu.w2);
            this.a.w0(canvas, 2, "gn:3", linkRect, 8.8f, 0, 0, card.j);
            String linkText = card.g;
            float linkY = linkRect.centerY() + 11.88f;
            this.a.f8(canvas, linkText, 600.0f, linkY, 33.0f, linkHover ? -1 : 0xff419fff, regular, Paint.Align.CENTER, 0.0f);
            return;
        }
        boolean isV17 = this.a.r == 2;
        Typeface textFont = this.a.z1;
        Typeface boldFont = Typeface.create("sans-serif", 1);
        float pad = isV17 ? 32.0f : 24.0f;
        float videoH;
        if (card.c == null) {
            videoH = 0.0f;
        } else {
            videoH = isV17 ? 310.0f : 310.4f;
        }
        float totalH = 0.0f;
        float scale = 2.0f;
        int tries = 0;
        int buttonRadius;
        boolean twoButtons;
        L1: {
            L2: {
                while (true) {
                    buttonRadius = 20;
                    if (tries >= 2) {
                        break L2;
                    }
                    lines = this.z(card.b, (512.0f - pad * 2.0f) * scale, scale * 14.0f, textFont, boldFont);
                    int headH;
                    if (isV17) {
                        headH = 76;
                    } else {
                        headH = (videoH > 0.0f ? 12 : 24) + 60;
                    }
                    float h1 = videoH + (float) headH + (float) (lines.size() * 20);
                    int bodyGap = isV17 ? 24 : 12;
                    float h2 = h1 + (float) bodyGap;
                    int buttonRowH = card.e == null && card.f == null ? -12 : 40;
                    float h3 = h2 + (float) buttonRowH;
                    int linkRowH;
                    if (card.g != null) {
                        linkRowH = (isV17 ? 8 : 12) + 40;
                    } else {
                        linkRowH = 0;
                    }
                    totalH = h3 + (float) linkRowH + 24.0f;
                    if (totalH * scale <= 1270.0f) {
                        break;
                    }
                    scale = 1270.0f / totalH;
                    tries++;
                }
                twoButtons = true;
                break L1;
            }
            twoButtons = true;
        }
        float cardW = 512.0f * scale;
        float left = (1200.0f - cardW) / 2.0f;
        float cardHeight = totalH * scale;
        float top = (1270.0f - cardHeight) / 2.0f;
        float radius = (float) 12 * scale;
        float right = left + cardW;
        float bottom = cardHeight + top;
        this.w = new RectF(left, top, right, bottom);
        Paint fill = s1.K;
        fill.setColor(this.a.a | 0xff000000);
        canvas.drawRoundRect(this.w, radius, radius, fill);
        J4 menu2 = this.a;
        RectF border = new RectF(left + 0.5f, top + 0.5f, right - 0.5f, bottom - 0.5f);
        menu2.C5(canvas, border, radius, isV17 ? 0xff3b3b3b : 587202559, scale);
        float videoBottom = videoH * scale + top;
        this.j(canvas, card.c, new RectF(left, top, right, videoBottom), radius);
        int headTop = (isV17 || !(videoH > 0.0f)) ? 24 : 12;
        float headY = (float) headTop * scale + videoBottom;
        int headSize = isV17 ? 28 : 48;
        float headHeight = (float) headSize * scale;
        J4 menu3 = this.a;
        float headCenter = headHeight / 2.0f + headY;
        float titleSize = scale * 24.0f;
        Paint.Align centerAlign = Paint.Align.CENTER;
        menu3.f8(canvas, card.a, 600.0f, 0.36f * titleSize + headCenter, titleSize, menu3.f, boldFont, centerAlign, cardW - 168.0f * scale);
        Runnable backAction = card.k;
        if (backAction != null) {
            this.c(canvas, a.l(pad, 24.0f, scale, left), headCenter, scale, this.a.h, backAction);
        }
        int gapAboveBody = isV17 ? 24 : 12;
        float padScaled = pad * scale;
        float innerLeft = left + padScaled;
        float textSize = scale * 14.0f;
        float lineHeight = scale * 20.0f;
        float bodyBottom = this.E(canvas, lines, innerLeft, a.a((float) gapAboveBody, scale, headHeight, headY), cardW - pad * 2.0f * scale, textSize, lineHeight, this.a.f, textFont, boldFont, false);
        int gapAboveButtons = isV17 ? 24 : 12;
        float buttonTop = (float) gapAboveButtons * scale + bodyBottom;
        if (!this.a.x6()) {
            buttonRadius = 4;
        }
        float buttonRound = (float) buttonRadius * scale;
        float innerRight = right - padScaled;
        int buttonGap = isV17 ? 8 : 12;
        float gapScaled = (float) buttonGap * scale;
        if (card.e == null || card.f == null) {
            twoButtons = false;
        }
        float middle = (innerLeft + innerRight) / 2.0f;
        if (card.f != null) {
            RectF secondRect = new RectF(innerLeft, buttonTop, twoButtons ? middle - gapScaled / 2.0f : innerRight, scale * 40.0f + buttonTop);
            J4 menu4 = this.a;
            menu4.w0(canvas, 2, "gn:2", secondRect, buttonRound, menu4.e, menu4.l, card.i);
            J4 menu5 = this.a;
            String secondLabel = card.f;
            float secondX = secondRect.centerX();
            float secondY = scale * 5.0f + secondRect.centerY();
            J4 menu6 = this.a;
            menu5.f8(canvas, secondLabel, secondX, secondY, textSize, menu6.f, menu6.A1, centerAlign, secondRect.width() - titleSize);
        }
        if (card.e != null) {
            RectF mainRect = new RectF(twoButtons ? gapScaled / 2.0f + middle : innerLeft, buttonTop, innerRight, scale * 40.0f + buttonTop);
            J4 menu7 = this.a;
            menu7.w0(canvas, 2, "gn:1", mainRect, buttonRound, menu7.i, menu7.j, card.h);
            this.a.f8(canvas, card.e, mainRect.centerX(), scale * 5.0f + mainRect.centerY(), textSize, -1, this.a.A1, centerAlign, mainRect.width() - titleSize);
        }
        int rowH = card.e == null && card.f == null ? 0 : 40;
        float linkTop = a.a((float) rowH, scale, gapScaled, buttonTop);
        String thirdLabel = card.g;
        if (thirdLabel == null) {
            return;
        }
        J4 menu8 = this.a;
        float thirdHalf = menu8.X4(thirdLabel, textSize, menu8.A1) / 2.0f + lineHeight;
        RectF thirdRect = new RectF(middle - thirdHalf, linkTop, middle + thirdHalf, scale * 40.0f + linkTop);
        this.a.w0(canvas, 2, "gn:3", thirdRect, buttonRound, 0, 587202559, card.j);
        this.a.f8(canvas, card.g, middle, scale * 5.0f + thirdRect.centerY(), textSize, 0xffc1c1c1, this.a.A1, centerAlign, 0.0f);
    }

    // True while the user draws the boundary. Suggested name: isDrawing.
    public final boolean h() {
        return this.b[8] > 0.5f;
    }

    // Shows the looped video setup/guard/<name>.mp4 in a hole of the card, black until it is ready. Suggested name: drawVideo.
    public final void j(Canvas canvas, String name, RectF rect, float radius) {
        if (name == null) {
            this.a.c0.g();
            return;
        }
        String path = a.i("setup/guard/", name, ".mp4");
        if (!this.a.c0.c(path)) {
            J4 menu = this.a;
            menu.c0.f(menu.X0, path, 0.0f, true);
            this.q = false;
        }
        this.a.c0.m = true;
        float[] matrix = new float[9];
        canvas.getMatrix().getValues(matrix);
        float scaleX = matrix[0];
        float transX = matrix[2];
        float scaleY = matrix[4];
        float transY = matrix[5];
        this.a.c0.e(2, new RectF(rect.left * scaleX + transX, rect.top * scaleY + transY, scaleX * rect.right + transX, scaleY * rect.bottom + transY), (float) canvas.getWidth(), (float) canvas.getHeight());
        if (this.a.c0.i()) {
            canvas.drawRoundRect(rect, radius, radius, s1.J);
            return;
        }
        Paint fill = s1.K;
        fill.setColor(0xff000000);
        canvas.drawRoundRect(rect, radius, radius, fill);
    }

    // Saves and ends the setup. Suggested name: confirm.
    public final void k(boolean stationary) {
        this.A(stationary);
        J4 menu = this.a;
        menu.Y0.g("sv_select.ogg");
        if (menu.v4()) {
            // LEFT OUT: Rift (and Home 1.0)
        }
        this.f(true);
    }

    // Saved floor height, or 0 when the boundary is off. Suggested name: floorHeight.
    public final float l() {
        if (!this.n && !s1.removed(this.a.X0)) { // without the boundary the saved floor still counts
            return 0.0f;
        }
        if (!this.a.s) {
            return this.a.a1.getFloat("guard_floor", 0.0f);
        }
        return 0.0f;
    }

    // Deletes the saved boundary. Suggested name: clear.
    public final void n() {
        J4 menu = this.a;
        menu.a1.edit().remove("guard_on").remove("guard_circle").remove("guard_pts").remove("guard_floor").apply();
        this.q();
        menu.h6();
    }

    // Goes to step p1 with a sound. Suggested name: click.
    public final void o(int step) {
        this.a.Y0.g("sv_select.ogg");
        this.u(step);
    }

    // True while the first headset setup shows this card. Suggested name: isInFirstSetup.
    public final boolean p() {
        if (!this.r) {
            return false;
        }
        return this.b();
    }

    // Loads the boundary settings and sends them to the native part. Fewer than 6 numbers means stationary. Suggested name: load.
    public final void q() {
        this.l = true;
        J4 menu = this.a;
        SharedPreferences prefs = menu.a1;
        boolean boundaryless = s1.i(menu.X0) && !this.a.s;
        this.o = boundaryless;
        boolean enabled = (prefs.getBoolean("guard_on", false) || this.o) && !prefs.getBoolean("no_boundary", false); // no_boundary is not in the original
        this.n = enabled;
        this.m = prefs.getBoolean("guard_circle", true);
        MainActivity.nativeGuardDo(5, prefs.getFloat("guard_sens", 1.0f));
        String pointText = prefs.getString("guard_pts", "");
        float[] points = new float[0];
        if (!this.m && !pointText.isEmpty()) {
            try {
                String[] split = pointText.split(" ");
                points = new float[split.length];
                for (int n = 0; n < split.length; n++) {
                    points[n] = Float.parseFloat(split[n]);
                }
            } catch (Throwable ignored) {
                points = new float[0];
            }
        }
        if (points.length < 6) {
            points = new float[0];
            this.m = true;
        }
        MainActivity.nativeGuardSet(points, this.m, prefs.getFloat("guard_floor", 0.0f));
        this.k = this.m;
    }

    // Sends the look of the wall for the theme: fArr 0 style (v1 5, v17 6, others 0), 1 cell size, 2 line width, 3 opacity, 4 height, 5-16 four colours.
    // Saves the first colour as guard_rgb. Suggested name: applyLook.
    public final void r() {
        int step = this.c;
        float[] look = new float[17];
        boolean floorStep = step == 3 || step == 4;
        float[][] colors = null; // only the left out menus can set no colours
        if (this.a.x4()) {
            // LEFT OUT: Steam
        } else if (this.a.v4()) {
            // LEFT OUT: Rift (and Home 1.0)
        } else {
            float opacity = 0.16f;
            if (this.t()) {
                look[0] = 5.0f;
                look[1] = 0.2f;
                look[2] = 0.018f;
                if (floorStep) {
                    opacity = 0.52f;
                }
                look[3] = opacity;
                look[4] = 2.4f;
                colors = new float[4][];
                float[] v1Color = s1.E;
                colors[0] = v1Color;
                colors[1] = v1Color;
                colors[2] = v1Color;
                colors[3] = v1Color;
            } else {
                float[] purple = s1.D;
                float[] pink = s1.C;
                float[] blue = s1.A;
                float[] cyan = s1.B;
                if (this.a.r == 2) {
                    look[0] = 6.0f;
                    look[1] = 0.2f;
                    look[2] = 0.02f;
                    look[3] = 0.16f;
                    look[4] = 2.4f;
                    colors = new float[4][];
                    colors[0] = cyan;
                    colors[1] = blue;
                    colors[2] = pink;
                    colors[3] = purple;
                } else {
                    look[1] = 0.2f;
                    look[2] = 0.018f;
                    look[3] = 0.15f;
                    look[4] = 2.4f;
                    colors = new float[4][];
                    colors[0] = cyan;
                    colors[1] = blue;
                    colors[2] = purple;
                    colors[3] = pink;
                    int guardColor = this.a.a1.getInt("guard_color", 0);
                    if (guardColor == 1) {
                        colors[0] = new float[]{0.62f, 0.35f, 1.0f};
                        colors[1] = purple;
                    } else if (guardColor == 2) {
                        colors[0] = new float[]{1.0f, 0.84f, 0.2f};
                        colors[1] = new float[]{1.0f, 0.62f, 0.1f};
                    } else if (guardColor == 3) {
                        colors[0] = new float[]{0.1f, 0.95f, 0.78f};
                        colors[1] = new float[]{0.05f, 0.7f, 0.72f};
                    }
                }
            }
        }
        if (colors != null) {
            for (int n = 0; n < 4; n++) {
                System.arraycopy(floorStep && n < 2 && !this.t() ? colors[n + 2] : colors[n], 0, look, n * 3 + 5, 3);
            }
        }
        MainActivity.nativeGuardLook(look);
        if (!floorStep) {
            String rgb = look[5] + " " + look[6] + " " + look[7];
            if (!rgb.equals(this.a.a1.getString("guard_rgb", ""))) {
                this.a.a1.edit().putString("guard_rgb", rgb).apply();
            }
        }
        float fadeDistance = 0.0f; // LEFT OUT: Steam (its own value)
        float groundLine;
        L1: {
            MainActivity.nativeGuardDo(6, fadeDistance);
            if (this.a.x4()) {
                // LEFT OUT: Steam
            } else if (this.a.v4() && this.a.a1.getBoolean("r2_glance_floor", true)) {
                groundLine = 1.0f;
                break L1;
            }
            groundLine = 0.0f;
        }
        MainActivity.nativeGuardDo(8, groundLine);
    }

    // Starts or stops the background sound; v1 has none. Suggested name: backgroundSound.
    public final void s(boolean on) {
        MediaPlayer old = this.t;
        if (old != null) {
            old.release();
            this.t = null;
        }
        if (!on) {
            return;
        }
        if (this.t()) {
            return;
        }
        String name = this.a.v4() ? "r_back" : "back";
        this.t = this.x(1.0f, name, true);
    }

    // True for the v1 menu (theme 3). Suggested name: isV1.
    public final boolean t() {
        return this.a.r == 3;
    }

    // Changes to step p1 and prepares the native part. Suggested name: setStep.
    public final void u(int step) {
        if (this.c == 5 && step != 5) {
            this.D();
        }
        this.d = this.c;
        this.c = step;
        J4 menu = this.a;
        this.g = menu.F1;
        if (step == 3) {
            MainActivity.nativeGuardDo(3, 1.05f);
        }
        if (step == 5) {
            MainActivity.nativeGuardDo(2, 0.0f);
        }
        if (step == 9) {
            MainActivity.nativeGuardDo(1, 1.0f);
        }
        this.r();
        int previous = this.d;
        if (previous == 5 || previous == 13) {
            menu.J1 = true;
        }
        this.q = false;
        menu.R4(2);
    }

    // True when the headset is outside the boundary. Suggested name: isOutside.
    public final boolean v() {
        return this.b[5] > 0.5f;
    }

    // Builds the texts, video and buttons of the current step (c) for v1, v17 and the newer menus. In the card: e/h main button, f/i second button, g/j link,
    // k back. Suggested name: buildCard.
    public final q1 w() {
        String cancel = "Cancel";
        String drawTitle = "Define Play Area";
        o1 back = null;
        boolean isV17 = true;
        if (this.a.v4()) {
            // LEFT OUT: Rift (and Home 1.0)
            throw new UnsupportedOperationException("LEFT OUT");
        } else {
            String roomscale = "Roomscale";
            String stationary = "Stationary";
            if (this.t()) {
                switch (this.c) {
                    case 1: {
                        q1 oq1 = new q1("v1/Controller_1", "Welcome to the Guardian System Setup", "The Guardian System helps you stay within your cleared play area. To begin setup, pick up your controllers and press Continue.");
                        o1 oo12 = new o1(this, 21);
                        oq1.e = "Continue";
                        oq1.h = oo12;
                        boolean boundaryless = this.o;
                        if (!boundaryless) {
                            cancel = "Use the headset\'s own boundary setup";
                        }
                        o1 oo13 = boundaryless ? new o1(this, 0) : new o1(this, 7);
                        oq1.g = cancel;
                        oq1.j = oo13;
                        return oq1;
                    }
                    case 3: {
                        q1 oq12 = new q1("v1/FloorFinder", "Set Floor", "Touch your controller to the floor, then stand up and press Continue.");
                        o1 oo14 = new o1(this, 8);
                        oq12.e = "Continue";
                        oq12.h = oo14;
                        if (!this.r) {
                            back = new o1(this, 9);
                        }
                        oq12.k = back;
                        return oq12;
                    }
                    case 4: {
                        q1 oq13 = new q1("v1/ConfirmFloor", "Confirm Floor", "Check that the grid is level with your floor. If not, touch your controller to the floor, then stand up and press Continue.");
                        o1 oo15 = new o1(this, 22);
                        oq13.e = "Continue";
                        oq13.h = oo15;
                        o1 oo16 = new o1(this, 10);
                        oq13.g = "Reset";
                        oq13.j = oo16;
                        oq13.k = new o1(this, 11);
                        return oq13;
                    }
                    case 5: {
                        q1 oq14 = new q1("v1/Draw", "Define Play Area", "Using your controller, point your laser toward the floor and hold down any button to draw along the boundary of your cleared area.");
                        o1 oo17 = new o1(this, 23);
                        oq14.g = "Stationary";
                        oq14.j = oo17;
                        oq14.k = new o1(this, 12);
                        return oq14;
                    }
                    case 6: {
                        q1 oq15 = new q1("v1/Draw", "Define Play Area", "Your play area should be at least [1m x 1m]. Please clear more space and try again, or Continue with your current play area for a modified experience.");
                        o1 oo18 = new o1(this, 22);
                        oq15.e = "Redraw";
                        oq15.h = oo18;
                        o1 oo19 = new o1(this, 23);
                        oq15.g = "Continue";
                        oq15.j = oo19;
                        oq15.k = new o1(this, 24);
                        return oq15;
                    }
                    case 7: {
                        q1 oq16 = new q1("v1/Draw", "Define Play Area", "Your play area should be at least [2m x 2m]. Try clearing more space and redrawing your boundary, or select Skip for a modified experience.");
                        o1 oo110 = new o1(this, 22);
                        oq16.e = "Redraw";
                        oq16.h = oo110;
                        o1 oo111 = new o1(this, 25);
                        oq16.g = "Skip";
                        oq16.j = oo111;
                        oq16.k = new o1(this, 24);
                        return oq16;
                    }
                    case 8: {
                        q1 oq17 = new q1("v1/GuardianWallUp", "Guardian System complete", "Check that this boundary is correctly positioned from the center of your play area.\n\nYou\'ll get a warning if you get close to the edge of this area. If you leave your play area, you\'ll need to reset your Guardian System.");
                        o1 oo112 = new o1(this, 26);
                        oq17.e = "Continue";
                        oq17.h = oo112;
                        o1 oo113 = new o1(this, 22);
                        oq17.g = "Redraw";
                        oq17.j = oo113;
                        oq17.k = new o1(this, 24);
                        return oq17;
                    }
                    case 9: {
                        this.y = true;
                        q1 oq18 = new q1("v1/StationaryPlay", "Guardian System complete", "Check that this boundary is correctly positioned from a standing or seated position in the center of your play area.\n\nIf you leave your play area, you\'ll be asked to set a new boundary.");
                        o1 oo114 = new o1(this, 4);
                        oq18.e = "Continue";
                        oq18.h = oo114;
                        o1 oo115 = new o1(this, 5);
                        oq18.g = "Roomscale";
                        oq18.j = oo115;
                        oq18.k = new o1(this, 6);
                        return oq18;
                    }
                    case 10: {
                        q1 oq19 = new q1("v1/FrontWall_1", "Set Forward Direction", "Select your preferred forward-facing direction.");
                        o1 oo116 = new o1(this, 27);
                        oq19.e = "Continue";
                        oq19.h = oo116;
                        oq19.k = new o1(this, 1);
                        return oq19;
                    }
                    case 11: {
                        if (this.b[1] > 2.5f && this.y) {
                            q1 oq110 = new q1("v1/StationaryWallUp", "Stationary Play Area Set", "You\'ll use a fixed standing or seated position for all VR experiences. You can adjust this at any time in your settings.");
                            o1 oo117 = new o1(this, 2);
                            oq110.e = "Done";
                            oq110.h = oo117;
                            return oq110;
                        }
                        q1 oq111 = new q1("v1/GuardianWallUp", "Guardian System Boundary Set", "This is your Guardian System boundary. Make sure this area is clear each time you enter VR. You can adjust this at any time in your settings.");
                        o1 oo118 = new o1(this, 3);
                        oq111.e = "Done";
                        oq111.h = oo118;
                        return oq111;
                    }
                    default: {
                        boolean isStationary = this.m;
                        String outsideText;
                        if (isStationary) {
                            outsideText = "We have detected that you have moved outside of your Guardian area. Please return to the safety of Guardian or recenter your experience to your current location. You may also chose to switch to a roomscale experience at this time.";
                        } else {
                            outsideText = "We have detected that you have moved outside of your Guardian area. Please return to the safety of Guardian or create a new Guardian where you are.";
                        }
                        q1 oq112 = new q1(null, "Outside Guardian Bounds", outsideText);
                        if (!isStationary) {
                            roomscale = "Create";
                        }
                        if (isStationary) {
                            stationary = "Recenter";
                        }
                        o1 oo119 = new o1(this, 19);
                        oq112.e = roomscale;
                        oq112.h = oo119;
                        o1 oo120 = new o1(this, 20);
                        oq112.f = stationary;
                        oq112.i = oo120;
                        return oq112;
                    }
                }
            } else {
                boolean newTexts = this.a.r == 1 || this.a.r == 7;
                if (this.a.r != 2) {
                    isV17 = false;
                }
                String videoDir = isV17 ? "v17/" : "v57/";
                switch (this.c) {
                    case 2: {
                        q1 oq113;
                        if (newTexts) {
                            oq113 = new q1(null, "Draw or place your own boundary", "Draw a Roomscale boundary for experiences that require you to move around. Or, place a Stationary boundary for seated or standing experiences.");
                        } else {
                            oq113 = new q1(null, "Create Guardian Boundary", "Choose what kind of boundary you want to create.");
                        }
                        o1 oo121 = new o1(this, 8);
                        oq113.e = "Roomscale";
                        oq113.h = oo121;
                        o1 oo122 = new o1(this, 23);
                        oq113.f = "Stationary";
                        oq113.i = oo122;
                        o1 oo123;
                        if (this.o) {
                            oo123 = new o1(this, 0);
                            oq113.g = "Cancel";
                        } else {
                            oo123 = new o1(this, 7);
                            oq113.g = "Use the headset\'s own boundary setup";
                        }
                        oq113.j = oo123;
                        oq113.k = new o1(this, 0);
                        return oq113;
                    }
                    case 4: {
                        String str7 = videoDir.concat("02_SET_FLOOR");
                        String str8 = newTexts ? "Confirm floor level" : "Confirm Floor Level";
                        String str9;
                        if (newTexts) {
                            str9 = "If the grid is lined up with the floor, select <b>Confirm</b>.\n\nIf not, select <b>Redo</b>. Move the grid by moving the thumbstick or touching the floor with your controller.";
                        } else {
                            str9 = "Look down at the virtual grid. If it appears to be at floor level, select <b>Confirm</b>.\n\nIf not, select <b>Reset</b>. Move the grid down by gently touching the floor with your controller before confirming.";
                        }
                        q1 oq114 = new q1(str7, str8, str9);
                        o1 oo124 = new o1(this, 22);
                        oq114.e = "Confirm";
                        oq114.h = oo124;
                        String str10 = newTexts ? "Redo" : "Reset";
                        o1 oo125 = new o1(this, 10);
                        oq114.f = str10;
                        oq114.i = oo125;
                        if (this.r) {
                            return oq114;
                        }
                        o1 oo126 = new o1(this, 0);
                        oq114.g = "Cancel";
                        oq114.j = oo126;
                        oq114.k = new o1(this, 18);
                        return oq114;
                    }
                    case 5: {
                        String str11 = videoDir.concat("03_DRAW");
                        if (newTexts) {
                            drawTitle = "Draw a Roomscale boundary";
                        }
                        String str12;
                        if (newTexts) {
                            str12 = "Point your controller at the floor, then press and hold the trigger button to draw a boundary for your cleared space.\n\nWe recommend 2m x 2m or bigger so you can safely move around your boundary.";
                        } else {
                            str12 = "Point your controller at the floor, then press and hold the trigger to draw along the boundary of your cleared play area.\n\nWe recommend a play area size of 2m x 2m or greater for roomscale experiences.";
                        }
                        q1 oq115 = new q1(str11, drawTitle, str12);
                        String str13 = newTexts ? "Switch to Stationary boundary" : "Switch to stationary boundary";
                        o1 oo127 = new o1(this, 23);
                        oq115.f = str13;
                        oq115.i = oo127;
                        oq115.k = new o1(this, 12);
                        return oq115;
                    }
                    case 6: {
                        if (newTexts) {
                            q1 oq116 = new q1(videoDir.concat("04_DRAW_ADD"), "Boundary too small", "Your boundary is smaller than 1m x 1m.\n\nTo fix this:\n\u2022 Use a Stationary boundary, which is for when you\'re sitting or standing in one place.\n\u2022 Or, clear more space and draw a bigger boundary.");
                            o1 oo128 = new o1(this, 23);
                            oq116.e = "Use Stationary boundary";
                            oq116.h = oo128;
                            o1 oo129 = new o1(this, 22);
                            oq116.f = "Redraw";
                            oq116.i = oo129;
                            oq116.k = new o1(this, 24);
                            return oq116;
                        }
                        q1 oq117 = new q1(videoDir.concat("04_DRAW_ADD"), "Define Play Area", "Your play area is less than the minimum required size of 1m x 1m. You can clear more space and redraw your play area or continue with a boundary for sitting or standing experiences only.");
                        o1 oo130 = new o1(this, 23);
                        oq117.e = "Continue";
                        oq117.h = oo130;
                        o1 oo131 = new o1(this, 22);
                        oq117.f = "Redraw";
                        oq117.i = oo131;
                        oq117.k = new o1(this, 24);
                        return oq117;
                    }
                    case 7: {
                        String str14 = videoDir.concat("04_DRAW_ADD");
                        if (newTexts) {
                            drawTitle = "Draw a Roomscale boundary";
                        }
                        q1 oq118 = new q1(str14, drawTitle, "Your play area is less than the recommended size of 2m x 2m. You can clear more space and redraw your play area or continue with what you have.");
                        o1 oo132 = new o1(this, 4);
                        oq118.e = "Continue";
                        oq118.h = oo132;
                        o1 oo133 = new o1(this, 22);
                        oq118.f = "Redraw";
                        oq118.i = oo133;
                        oq118.k = new o1(this, 24);
                        return oq118;
                    }
                    case 8: {
                        String str15 = videoDir.concat("06_CONFIRMATION");
                        q1 oq119;
                        if (newTexts) {
                            oq119 = new q1(str15, "Confirm Roomscale boundary", "Make sure your boundary is clear to avoid bumping into anything. If your boundary looks good, select <b>Confirm</b>.");
                        } else {
                            oq119 = new q1(str15, "Confirm Play Area", "Your play area meets the recommended size of 2m x 2m or greater. You can use any roomscale, standing or seated experience in this space.");
                        }
                        G0 oG0 = new G0(this, newTexts, 2);
                        oq119.e = "Confirm";
                        oq119.h = oG0;
                        o1 oo134 = new o1(this, 22);
                        oq119.f = "Redraw";
                        oq119.i = oo134;
                        oq119.k = new o1(this, 24);
                        return oq119;
                    }
                    case 9: {
                        String str16 = isV17 ? "v17/05_STATIONARY" : "v57/STATIONARY_V2_SETUP";
                        String str17 = newTexts ? "Confirm Stationary boundary" : "Confirm Stationary Boundary";
                        String str18;
                        if (newTexts) {
                            str18 = "Look around and make sure there\'s nothing you can hit with your arms or legs. Stationary boundaries are only for when you\'re sitting or standing in one place.\n\nWhen you get close to the boundary edge, Passthrough will fade in, and you\'ll see a real-time view of your physical surroundings.";
                        } else {
                            str18 = "Look around to check that this boundary is clear of obstructions, including anything you could hit with your arms outstretched.\n\nThis stationary Guardian is for sitting or standing experiences only. When your headset gets close to the edge of your play area, Passthrough will fade in and you\'ll see a real-time view of your physical environment.";
                        }
                        q1 oq120 = new q1(str16, str17, str18);
                        o1 oo135 = new o1(this, 2);
                        oq120.e = "Confirm";
                        oq120.h = oo135;
                        String str19 = newTexts ? "Switch to Roomscale boundary" : "Switch to roomscale boundary";
                        o1 oo136 = new o1(this, 8);
                        oq120.g = str19;
                        oq120.j = oo136;
                        oq120.k = new o1(this, 17);
                        return oq120;
                    }
                    case 11: {
                        String str20 = videoDir.concat("06_CONFIRMATION");
                        String str21 = newTexts ? "Confirm Boundary" : "Confirm Guardian Boundary";
                        String str22 = isV17 ? "your" : "this";
                        String str23 = "";
                        String str24 = isV17 ? "" : "This can be used for all sitting or standing experiences. ";
                        if (!newTexts) {
                            str23 = "Guardian ";
                        }
                        StringBuilder sb = a.j("Look around to check that ", str22, " boundary is correctly positioned and clear of any obstructions, including anything you could hit with your arms outstretched.\n\n", str24, "If you get too close to the edge of your play area, your ");
                        sb.append(str23);
                        sb.append("boundary will be visible in your VR experience to alert you.");
                        q1 oq121 = new q1(str20, str21, sb.toString());
                        o1 oo137 = new o1(this, 3);
                        oq121.e = "Confirm";
                        oq121.h = oo137;
                        o1 oo138 = new o1(this, 22);
                        oq121.f = "Redraw";
                        oq121.i = oo138;
                        oq121.k = new o1(this, 24);
                        return oq121;
                    }
                    default: {
                        q1 oq122 = new q1(null, newTexts ? "Return to your boundary" : "Return to Play Area", newTexts ? "You\'ve left your boundary. Please return to it now or create a new one." : "You\'ve left your Guardian boundary. Please return or create a new boundary.");
                        String str25 = newTexts ? "Create new boundary" : "Create Guardian";
                        o1 oo139 = new o1(this, 19);
                        oq122.e = str25;
                        oq122.h = oo139;
                        o1 oo140 = new o1(this, 20);
                        oq122.f = "Use Stationary boundary";
                        oq122.i = oo140;
                        return oq122;
                    }
                }
            }
        }
    }

    // Plays setup/guard/snd/<name>.ogg, when sounds are on. Suggested name: playSound.
    public final MediaPlayer x(float volume, String name, boolean loop) {
        J4 menu = this.a;
        if (menu.a1.getBoolean("sounds", true)) {
            try {
                MediaPlayer player = new MediaPlayer();
                player.setDataSource(z5.g(menu.X0, "setup/guard/snd/" + name + ".ogg"));
                player.setLooping(loop);
                player.setVolume(volume, volume);
                player.setOnPreparedListener(new p1());
                player.prepareAsync();
                return player;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    // Plays a short effect and stops the one before. Suggested name: playEffect.
    public final void y(String name, float volume) {
        MediaPlayer old = this.v;
        if (old != null) {
            old.release();
        }
        this.v = this.x(volume, name, false);
    }

    // Wraps a text to lines of words. <b> and </b> switch bold, a line that starts with a bullet is indented. Suggested name: wrap.
    public final ArrayList z(String text, float maxWidth, float textSize, Typeface regular, Typeface bold) {
        ArrayList lines = new ArrayList();
        if (text == null) {
            return lines;
        }
        J4 menu = this.a;
        float spaceW = menu.X4(" ", textSize, regular);
        String[] paragraphs = text.split("\n", -1);
        int count = paragraphs.length;
        boolean boldOn = false;
        for (int n = 0; n < count; n++) {
            String paragraph = paragraphs[n];
            ArrayList line = new ArrayList();
            float x = 0.0f;
            float bulletIndent = paragraph.startsWith("\u2022 ") ? 1.1f * textSize : 0.0f;
            String[] words = paragraph.split(" ");
            int wordCount = words.length;
            for (int k = 0; k < wordCount; k++) {
                String raw = words[k];
                boolean isBold = raw.contains("<b>") || boldOn;
                String clean = raw.replace("<b>", "").replace("</b>", "");
                boolean boldNext = raw.contains("</b>") ? false : isBold;
                r1 word = new r1();
                word.a = clean;
                word.b = isBold;
                word.d = menu.X4(clean, textSize, isBold ? bold : regular);
                if (!line.isEmpty() && word.d + x > maxWidth) {
                    lines.add(line);
                    line = new ArrayList();
                    x = bulletIndent;
                }
                word.c = x;
                float advance = "\u2022".equals(clean) ? bulletIndent : word.d + spaceW;
                x += advance;
                line.add(word);
                boldOn = boldNext;
            }
            lines.add(line);
        }
        return lines;
    }
}
