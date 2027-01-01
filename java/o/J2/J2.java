package o;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.stormwiwormpi.metulas.MainActivity;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Phone mode: all buttons, sticks and the settings panel that lie over the menu on a phone.
 * Suggested name: PhoneHud.
 *
 * Flags of MainActivity used here: e = split screen viewer, f = hand tracking, g = 6DoF, i = camera
 * preview, j = look with the gyroscope, k = gaze click, l = buttons hidden, m = touch controller,
 * n = right stick aims (otherwise looks), o = standing, p = left main hand, q = front camera,
 * r = invert dragging, H = look speed.
 * The numbers given to n2, o2, p2, q2, r2, s2, t2, v1, v2, w2, x2 choose the lambda in those classes.
 */
public final class J2 {
    public boolean A;                    // settings panel is open
    public float B;                      // button visibility 0.35..1
    public final n2 C;                   // shows the "no hands" hint
    public final n2 D;                   // hides the hint
    public final n2 E;                   // hides the viewer bar
    public boolean F;                    // the pinch hint was shown
    public final MainActivity a;
    public final FrameLayout b;          // parent of everything
    public final float c;                // screen density
    public final SharedPreferences d;    // "phone_hud"
    public final LinearLayout e;         // top left: menu, back
    public final LinearLayout f;         // top right: recenter, viewer, settings, hide
    public final LinearLayout g;         // viewer bar at the top
    public final LinearLayout h;         // hand tracking bar at the bottom
    public final B2 i;                   // "Show buttons"
    public final View j;                 // dark layer behind the panel
    public final FrameLayout k;          // left controller
    public final FrameLayout l;          // right controller
    public final FrameLayout m;          // frame of the camera preview
    public final ImageView n;            // camera preview
    public final E2 o;                   // Touch / Controller / Hands
    public final G2 p;                   // left stick
    public final G2 q;                   // right stick
    public final TextView r;             // hint
    public final TextView s;             // "Left" hand state
    public final TextView t;             // "Right" hand state
    public final TextView u;             // headset name in the viewer bar
    public final TextView v;             // value between - and +
    public final ScrollView w;           // settings panel
    public final ArrayList x;            // controller buttons (A2)
    public final ArrayList y;            // Runnables that refresh the settings
    public final C2 z;                   // which hands are seen (a = left, b = right)

    // Reads the settings into MainActivity and builds all views.
    public J2(MainActivity activity, FrameLayout parent) {
        this.x = new ArrayList();
        this.y = new ArrayList();
        this.z = new C2();
        this.A = false;
        this.B = 0.9f;
        this.C = new n2(this, 3);
        this.D = new n2(this, 5);
        this.E = new n2(this, 8);
        this.F = false;
        this.a = activity;
        this.b = parent;
        this.c = activity.getResources().getDisplayMetrics().density;
        SharedPreferences prefs = activity.getSharedPreferences("phone_hud", 0);
        this.d = prefs;
        activity.j = prefs.getBoolean("gyro", true);
        activity.k = prefs.getBoolean("gaze", true);
        activity.n = prefs.getBoolean("aim", true);
        activity.o = prefs.getBoolean("standing", true);
        activity.p = prefs.getBoolean("left", false);
        activity.r = prefs.getBoolean("invert", false);
        activity.q = prefs.getBoolean("front", false);
        activity.i = prefs.getBoolean("pip", false);
        activity.g = prefs.getBoolean("dof6", true);
        activity.H = Math.max(0.4f, Math.min(2.2f, prefs.getFloat("sens", 1.0f)));
        this.B = Math.max(0.35f, Math.min(1.0f, prefs.getFloat("opacity", 0.9f)));
        activity.e();

        // Top left.
        this.e = g(true);
        this.e.addView(o("meta_filled_24", "Menu", new v1(activity, 27)));
        this.e.addView(o("x_back", "Back", new v1(activity, 29)));
        parent.addView(this.e, a(-2, -2, 0x800033, d(16.0f), d(12.0f), 0, 0));

        // Input choice.
        this.o = new E2(this, new String[] {"Touch", "Controller", "Hands"},
            new String[] {"x_touch", "x_pad", "hand_tracking_filled_24"}, 46.0f, true, new p2(this, 5));
        parent.addView(this.o, a(-2, d(46.0f), 49, 0, d(12.0f), 0, 0));

        // Top right.
        this.f = g(true);
        this.f.addView(o("x_recenter", "Recenter", new v2(activity, 1)));
        this.f.addView(o("headset_filled_24", "Phone VR viewer", new v1(activity, 21)));
        this.f.addView(o("settings_filled_24", "Settings", new n2(this, 0)));
        this.f.addView(o("x_up", "Hide buttons", new n2(this, 1)));
        parent.addView(this.f, a(-2, -2, 0x800035, 0, d(12.0f), d(8.0f), 0));
        this.i = o("x_down", "Show buttons", new n2(this, 2));
        parent.addView(this.i, a(d(46.0f), d(46.0f), 0x800035, 0, d(12.0f), d(16.0f), 0));

        // Left controller.
        this.k = new FrameLayout(activity);
        this.k.setClipChildren(false);
        this.p = new G2(this, "Move", new u2(0));
        this.k.addView(this.p, a(d(126.0f), d(126.0f), 0x800053, 0, 0, 0, 0));
        this.k.addView(new A2(this, "Trigger", 104.0f, 50.0f, 14.0f, 0xd90a5fc4, new t2(this, 6)),
            a(d(104.0f), d(50.0f), 0x800033, 0, 0, 0, 0));
        this.k.addView(new A2(this, "Grip", 68.0f, 50.0f, 14.0f, 0xb814171c, new t2(this, 7)),
            a(d(68.0f), d(50.0f), 0x800033, d(112.0f), 0, 0, 0));
        this.k.addView(new A2(this, "Teleport", 78.0f, 46.0f, 12.5f, 0xb814171c, new t2(this, 8)),
            a(d(78.0f), d(46.0f), 0x800053, d(136.0f), 0, 0, d(6.0f)));
        parent.addView(this.k, a(d(216.0f), d(188.0f), 0x800053, d(18.0f), 0, 0, d(16.0f)));

        // Right controller.
        this.l = new FrameLayout(activity);
        this.l.setClipChildren(false);
        this.q = new G2(this, "Aim", new u2(1));
        this.l.addView(this.q, a(d(126.0f), d(126.0f), 0x800055, 0, 0, 0, 0));
        this.l.addView(new A2(this, "Trigger", 104.0f, 50.0f, 14.0f, 0xf00a78f0, new t2(this, 9)),
            a(d(104.0f), d(50.0f), 0x800035, 0, 0, 0, 0));
        this.l.addView(new A2(this, "Grip", 68.0f, 50.0f, 14.0f, 0xb814171c, new t2(this, 10)),
            a(d(68.0f), d(50.0f), 0x800035, 0, 0, d(112.0f), 0));
        this.l.addView(new A2(this, "B", 50.0f, 50.0f, 17.0f, 0xb814171c, new t2(this, 11)),
            a(d(50.0f), d(50.0f), 0x800055, 0, 0, d(136.0f), d(66.0f)));
        this.l.addView(new A2(this, "A", 50.0f, 50.0f, 17.0f, 0xb814171c, new t2(this, 12)),
            a(d(50.0f), d(50.0f), 0x800055, 0, 0, d(136.0f), d(6.0f)));
        parent.addView(this.l, a(d(216.0f), d(188.0f), 0x800055, 0, 0, d(18.0f), d(16.0f)));

        // Hand tracking bar.
        this.h = g(true);
        this.s = u("Left");
        this.t = u("Right");
        this.h.addView(this.s, i(-2, d(46.0f), 0, d(8.0f), 0));
        this.h.addView(this.t, i(-2, d(46.0f), 0, d(16.0f), 0));
        this.h.addView(o("x_flip", "Switch camera", new v2(activity, 0)));
        B2 previewButton = o("camera_filled_24", "Camera preview", new v1(activity, 24));
        B2 passthroughButton = o("passthrough_on_filled_24", "Passthrough", new v1(activity, 25));
        this.h.addView(previewButton);
        this.h.addView(passthroughButton);
        this.y.add(new i(this, previewButton, passthroughButton, 9));
        parent.addView(this.h, a(-2, -2, 81, 0, 0, 0, d(16.0f)));

        // Hint.
        this.r = w("", 14.0f, 0xfff2f4f7, true);
        this.r.setGravity(17);
        this.r.setPadding(d(18.0f), d(11.0f), d(18.0f), d(11.0f));
        this.r.setBackground(b(21.0f, 0xb814171c, 0x2effffff));
        parent.addView(this.r, a(-2, -2, 81, 0, 0, 0, d(74.0f)));

        // Camera preview.
        this.m = new FrameLayout(activity);
        this.m.setBackground(b(14.0f, 0xff0d1015, 0x2effffff));
        this.m.setPadding(d(3.0f), d(3.0f), d(3.0f), d(3.0f));
        this.n = new ImageView(activity);
        this.n.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.m.addView(this.n, a(d(168.0f), d(126.0f), 17, 0, 0, 0, 0));
        v(this.m, new v1(activity, 24));
        parent.addView(this.m, a(-2, -2, 0x800033, d(16.0f), d(70.0f), 0, 0));

        // Viewer bar.
        this.g = g(true);
        this.g.setPadding(d(6.0f), d(5.0f), d(6.0f), d(5.0f));
        this.g.setBackground(b(28.0f, 0xe014171c, 0x2effffff));
        this.g.addView(l(new v1(activity, 21), "Exit"), i(-2, d(44.0f), 0, d(6.0f), 0));
        this.u = l(new n2(this, 16), "");
        this.g.addView(this.u, i(-2, d(44.0f), 0, d(6.0f), 0));
        this.g.addView(l(new n2(this, 17), "\u2212"), i(d(40.0f), d(44.0f), 0, 0, 0));
        this.v = w("", 13.0f, 0xfff2f4f7, true);
        this.v.setGravity(17);
        this.g.addView(this.v, i(d(50.0f), d(44.0f), 0, 0, 0));
        this.g.addView(l(new n2(this, 18), "+"), i(d(40.0f), d(44.0f), 0, d(8.0f), 0));
        B2 handsButton = o("hand_tracking_filled_24", "Hand tracking", new v1(activity, 28));
        B2 viewerPassthrough = o("passthrough_on_filled_24", "Passthrough", new v1(activity, 25));
        B2 gazeButton = o("eye_tracking_on_filled_24", "Gaze click", new v1(activity, 26));
        this.g.addView(handsButton);
        this.g.addView(viewerPassthrough);
        this.g.addView(gazeButton);
        this.y.add(new q(this, handsButton, viewerPassthrough, gazeButton, 3));
        this.g.addView(o("x_recenter", "Recenter", new v2(activity, 1)));
        this.g.addView(o("settings_filled_24", "Settings", new n2(this, 0)));
        B2 menuButton = o("meta_filled_24", "Menu", new v1(activity, 27));
        ((LinearLayout.LayoutParams) menuButton.getLayoutParams()).rightMargin = 0;
        this.g.addView(menuButton);
        parent.addView(this.g, a(-2, -2, 49, 0, d(10.0f), 0, 0));
        this.y.add(new n2(this, 15));

        // Settings panel.
        this.j = new View(activity);
        this.j.setBackgroundColor(0x80060a10);
        this.j.setVisibility(8);
        this.j.setOnClickListener(new o2(this, 0));
        parent.addView(this.j, new FrameLayout.LayoutParams(-1, -1));
        this.w = new ScrollView(activity);
        this.w.setBackground(b(24.0f, 0xff181b20, 0x2effffff));
        this.w.setClipToOutline(true);
        this.w.setVerticalScrollBarEnabled(false);
        this.w.setVisibility(8);
        LinearLayout panel = g(false);
        panel.setPadding(d(18.0f), d(14.0f), d(18.0f), d(18.0f));
        this.w.addView(panel);

        LinearLayout title = g(true);
        title.addView(w("Settings", 19.0f, 0xfff2f4f7, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        B2 close = new B2(this, activity, "close_filled_24", 20.0f);
        close.setContentDescription("Close");
        close.setBackground(b(20.0f, 0xff23272e, 0));
        v(close, new n2(this, 4));
        title.addView(close, i(d(40.0f), d(40.0f), 0, 0, 0));
        panel.addView(title);

        LinearLayout tiles = g(true);
        x(tiles, "browser_filled_24", "Browser", new n2(this, 7));
        x(tiles, "camera_filled_24", "Photo", new n2(this, 9));
        x(tiles, "video_camera_filled_24", "Record", new n2(this, 11));
        x(tiles, "keyboard_filled_24", "Keyboard", new n2(this, 12));
        x(tiles, "microphone_on_filled_24", "Voice", new n2(this, 13));
        panel.addView(tiles, i(-1, -2, d(12.0f), 0, 0));

        q(panel, "Controls");
        k(panel, "Right stick", new String[] {"Aim", "Look"}, new q2(this, 3), new p2(this, 4));
        k(panel, "Main hand", new String[] {"Left", "Right"}, new q2(this, 4), new p2(this, 0));
        k(panel, "Height", new String[] {"Standing", "Seated"}, new q2(this, 0), new p2(this, 1));
        y(panel, "Look around by moving the phone", new r2(this, 0), new v1(activity, 22));
        y(panel, "Invert dragging", new r2(this, 1), new v1(activity, 23));
        t(panel, "Look speed", new s2(this, 0), new s2(this, 1), new t2(this, 0));
        t(panel, "Button visibility", new s2(this, 2), new s2(this, 3), new t2(this, 1));

        q(panel, "Apps");
        y(panel, "Open apps in Metulas windows", new r2(this, 2), new n2(this, 6));

        q(panel, "Hand tracking");
        k(panel, "Camera", new String[] {"Back", "Selfie"}, new q2(this, 1), new p2(this, 2));
        k(panel, "Movement", new String[] {"Free (6DoF)", "Steady (3DoF)"}, new q2(this, 2), new p2(this, 3));
        y(panel, "Camera preview", new r2(this, 3), new v1(activity, 24));
        y(panel, "Passthrough background", new r2(this, 4), new v1(activity, 25));

        q(panel, "Phone VR viewer");
        y(panel, "Split screen for a viewer", new r2(this, 5), new v1(activity, 21));
        y(panel, "Click by looking", new r2(this, 6), new v1(activity, 26));
        // Seven viewer models from MainActivity.X, four in a row.
        for (int first = 0; first < 7; first += 4) {
            LinearLayout row = g(true);
            for (int n = first; n < Math.min(7, first + 4); n++) {
                TextView choice = w(MainActivity.X[n], 12.0f, 0xfff2f4f7, true);
                choice.setGravity(17);
                choice.setSingleLine(true);
                choice.setEllipsize(TextUtils.TruncateAt.END);
                v(choice, new C(this, n, 4));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, d(40.0f), 1.0f);
                params.leftMargin = n == first ? 0 : d(6.0f);
                row.addView(choice, params);
                this.y.add(new h(this, choice, n, 5));
            }
            panel.addView(row, i(-1, -2, d(8.0f), 0, 0));
        }
        panel.addView(new View(activity), i(-1, d(8.0f), 0, 0, 0));
        t(panel, "Lens size", new s2(this, 4), new s2(this, 5), new t2(this, 2));
        t(panel, "Eye distance", new s2(this, 6), new s2(this, 7), new t2(this, 3));
        t(panel, "Lens distortion", new s2(this, 8), new s2(this, 9), new t2(this, 4));
        t(panel, "Vertical position", new s2(this, 10), new s2(this, 11), new t2(this, 5));
        parent.addView(this.w, a(d(392.0f), -1, 0x800005, 0, d(10.0f), d(10.0f), d(10.0f)));
        m();
    }

    // Layout params with gravity and margins (left, top, right, bottom). Suggested name: frameParams.
    public static FrameLayout.LayoutParams a(int width, int height, int gravity, int left, int top,
            int right, int bottom) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height, gravity);
        params.setMargins(left, top, right, bottom);
        return params;
    }

    // Fades a view in or out in 160 ms. Suggested name: fade.
    public static void e(View view, boolean show) {
        view.animate().cancel();
        ViewPropertyAnimator animation;
        if (show) {
            if (view.getVisibility() != 0) {
                view.setAlpha(0.0f);
                view.setVisibility(0);
            }
            animation = view.animate().alpha(1.0f).setDuration(160L);
        } else {
            if (view.getVisibility() != 0) {
                return;
            }
            animation = view.animate().alpha(0.0f).setDuration(160L).withEndAction(new D(view, 10));
        }
        animation.start();
    }

    // Layout params with top, right and bottom margin. Suggested name: rowParams.
    public static LinearLayout.LayoutParams i(int width, int height, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(0, top, right, bottom);
        return params;
    }

    // Shows a view or removes it from the layout. Suggested name: setShown.
    public static void r(View view, boolean show) {
        view.setVisibility(show ? 0 : 8);
    }

    // Gives a view a click action and the pressed effect (z2). Suggested name: onClick.
    public static void v(View view, Runnable action) {
        view.setOnClickListener(new x2(action, 0));
        view.setOnTouchListener(new z2());
    }

    // Rounded background; stroke 0 means no border. Suggested name: rounded.
    public final GradientDrawable b(float radius, int color, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius * this.c);
        if (stroke != 0) {
            shape.setStroke(Math.max(1, d(1.0f)), stroke);
        }
        return shape;
    }

    // Green or grey dot and text colour for a hand that is seen or not. Suggested name: setHandState.
    public final void c(TextView label, boolean seen) {
        GradientDrawable dot = b(5.0f, seen ? 0xff35c76f : 0xff5b6470, 0);
        dot.setSize(d(9.0f), d(9.0f));
        label.setCompoundDrawablesWithIntrinsicBounds(dot, null, null, null);
        label.setTextColor(seen ? 0xfff2f4f7 : 0xff9ba4b0);
    }

    // dp to pixels. Suggested name: dp.
    public final int d(float dp) {
        return Math.round(dp * this.c);
    }

    // Shows the viewer bar for 7 seconds; only in viewer mode. Suggested name: showViewerBar.
    public final void f() {
        this.b.removeCallbacks(this.E);
        if (!this.a.e) {
            return;
        }
        e(this.g, true);
        this.b.postDelayed(this.E, 7000L);
    }

    // New LinearLayout: a row (true) or a column. Suggested name: box.
    public final LinearLayout g(boolean row) {
        LinearLayout box = new LinearLayout(this.a);
        box.setOrientation(row ? 0 : 1);
        box.setGravity(row ? 16 : 0);
        return box;
    }

    // Background of a round button, blue when on. Suggested name: setButtonOn.
    public final void h(View view, boolean on) {
        view.setBackground(b(23.0f, on ? 0xff0a78f0 : 0xb814171c, on ? 0x55ffffff : 0x2effffff));
    }

    // Slides the settings panel in or out. Suggested name: openSettings.
    public final void j(boolean open) {
        if (this.A == open) {
            return;
        }
        this.A = open;
        if (open) {
            n();
            m();
        }
        e(this.j, open);
        float away = (float) d(410.0f);
        this.w.animate().cancel();
        if (open) {
            this.w.setTranslationX(away);
            this.w.setVisibility(0);
            this.w.animate().translationX(0.0f).setDuration(220L)
                .setInterpolator(new DecelerateInterpolator(1.8f)).withEndAction(null).start();
            return;
        }
        this.w.animate().translationX(away).setDuration(170L)
            .setInterpolator(new AccelerateInterpolator()).withEndAction(new n2(this, 10)).start();
        f();
    }

    // Settings row with a choice of texts. Suggested name: addChoice.
    public final void k(LinearLayout panel, String label, String[] choices, IntSupplier value, IntConsumer set) {
        LinearLayout row = p(panel, label);
        E2 choice = new E2(this, choices, null, 38.0f, false, set);
        row.addView(choice, i(d(214.0f), d(38.0f), 0, 0, 0));
        this.y.add(new O(choice, value, 21));
    }

    // Text button. Suggested name: textButton.
    public final TextView l(Runnable action, String text) {
        TextView button = w(text, 13.5f, 0xfff2f4f7, true);
        button.setGravity(17);
        button.setPadding(d(14.0f), 0, d(14.0f), 0);
        button.setBackground(b(22.0f, 0xff23272e, 0));
        v(button, new w2(this, action, 0));
        return button;
    }

    // Shows what fits the current mode, refreshes all settings and saves them. Suggested name: refresh.
    public final void m() {
        boolean viewer = this.a.e;
        boolean buttons = !this.a.e && !this.a.l;
        boolean controller = !viewer && this.a.m && !this.a.f;
        if (!controller && this.k.getVisibility() == 0) {
            n();
        }
        r(this.e, buttons);
        r(this.o, buttons);
        r(this.f, buttons);
        r(this.i, !viewer && this.a.l);
        r(this.k, controller);
        r(this.l, controller);
        r(this.h, buttons && this.a.f);
        r(this.m, this.a.f && this.a.i && !viewer);
        if (viewer) {
            if (this.g.getVisibility() != 0) {
                f();
            }
        } else {
            this.b.removeCallbacks(this.E);
            this.g.animate().cancel();
            this.g.setVisibility(8);
        }

        // Texts in the input choice only from 720 dp width. This is a method of E2 in the original.
        E2 choice = this.o;
        boolean wide = (float) this.a.getResources().getDisplayMetrics().widthPixels / this.c >= 720.0f;
        for (int n = 0; n < choice.a.length; n++) {
            choice.a[n].setVisibility(wide ? 0 : 8);
            ((LinearLayout.LayoutParams) choice.b[n].getLayoutParams()).rightMargin =
                wide ? choice.e.d(7.0f) : 0;
        }
        this.o.a(this.a.f ? 2 : this.a.m ? 1 : 0);

        G2 stick = this.q;
        String label = this.a.n ? "Aim" : "Look";
        if (!label.equals(stick.c)) {
            stick.c = label;
            stick.invalidate();
        }
        ArrayList refreshers = this.y;
        int count = refreshers.size();
        for (int n = 0; n < count; n++) {
            ((Runnable) refreshers.get(n)).run();
        }
        if (!this.a.f) {
            this.z.b = false;
            this.z.a = false;
        }
        s();
        this.k.setAlpha(this.B);
        this.l.setAlpha(this.B);
        this.d.edit()
            .putBoolean("gyro", this.a.j)
            .putBoolean("gaze", this.a.k)
            .putBoolean("aim", this.a.n)
            .putBoolean("standing", this.a.o)
            .putBoolean("left", this.a.p)
            .putBoolean("invert", this.a.r)
            .putBoolean("front", this.a.q)
            .putBoolean("pip", this.a.i)
            .putBoolean("dof6", this.a.g)
            .putBoolean("touch", !this.a.m && !this.a.f && !this.a.e)
            .putFloat("sens", this.a.H)
            .putFloat("opacity", this.B)
            .apply();
    }

    // Releases all controller buttons and both sticks. MainActivity.I is true meanwhile.
    // Suggested name: releaseAll.
    public final void n() {
        this.a.I = true;
        MainActivity activity = this.a;
        ArrayList buttons = this.x;
        int count = buttons.size();
        for (int n = 0; n < count; n++) {
            ((A2) buttons.get(n)).a(false);
        }
        activity.I = false;
        this.p.a();
        this.q.a();
    }

    // Round icon button with an action. Suggested name: iconButton.
    public final B2 o(String icon, String description, Runnable action) {
        B2 button = new B2(this, this.a, icon, 22.0f);
        button.setContentDescription(description);
        button.setBackground(b(23.0f, 0xb814171c, 0x2effffff));
        button.setLayoutParams(i(d(46.0f), d(46.0f), 0, d(8.0f), 0));
        v(button, action);
        return button;
    }

    // Adds a settings row with its label and returns it. Suggested name: addRow.
    public final LinearLayout p(LinearLayout panel, String label) {
        LinearLayout row = g(true);
        row.addView(w(label, 14.5f, 0xfff2f4f7, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
        panel.addView(row, i(-1, d(48.0f), 0, 0, 0));
        return row;
    }

    // Adds a section title. Suggested name: addTitle.
    public final void q(LinearLayout panel, String text) {
        panel.addView(w(text, 13.0f, 0xff6fb4ff, true), i(-1, -2, d(22.0f), 0, d(4.0f)));
    }

    // Updates the hand states and the hint: after 1.5 s without hands C runs; the first time a hand is
    // seen, the pinch hint stays for 5 s. Suggested name: refreshHands.
    public final void s() {
        c(this.s, this.z.a);
        c(this.t, this.z.b);
        this.b.removeCallbacks(this.C);
        this.b.removeCallbacks(this.D);
        if (!this.a.f || this.a.e || this.a.l) {
            this.r.setVisibility(8);
            return;
        }
        if (!this.z.a && !this.z.b) {
            this.b.postDelayed(this.C, 1500L);
            return;
        }
        if (!this.F) {
            this.F = true;
            this.r.setText("Pinch to click  \u00b7  make a fist to grab a window");
            e(this.r, true);
            this.b.postDelayed(this.D, 5000L);
            return;
        }
        e(this.r, false);
    }

    // Settings row with a slider (F2) and its value as text. Suggested name: addSlider.
    public final void t(LinearLayout panel, String label, Supplier position, Supplier text, Consumer set) {
        LinearLayout row = p(panel, label);
        TextView value = w("", 13.0f, 0xff9ba4b0, true);
        value.setGravity(0x800005);
        F2 slider = new F2(this, new y2(this, set, value, text));
        row.addView(slider, i(d(164.0f), d(44.0f), 0, 0, 0));
        row.addView(value, i(d(50.0f), -2, 0, 0, 0));
        this.y.add(new q(slider, position, value, text, 4));
    }

    // Label for the state of one hand. Suggested name: handLabel.
    public final TextView u(String text) {
        TextView label = w(text, 13.5f, 0xff9ba4b0, true);
        label.setGravity(16);
        label.setPadding(d(14.0f), 0, d(16.0f), 0);
        label.setCompoundDrawablePadding(d(8.0f));
        label.setBackground(b(23.0f, 0xb814171c, 0x2effffff));
        return label;
    }

    // New TextView; size in dp. Suggested name: text.
    public final TextView w(String text, float size, int color, boolean medium) {
        TextView view = new TextView(this.a);
        view.setText(text);
        view.setTextSize(1, size);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", 0));
        return view;
    }

    // Adds a tile with an icon above a text. Suggested name: addTile.
    public final void x(LinearLayout row, String icon, String text, Runnable action) {
        LinearLayout tile = g(false);
        tile.setGravity(17);
        tile.setBackground(b(14.0f, 0xff23272e, 0));
        tile.addView(new B2(this, this.a, icon, 22.0f), i(d(24.0f), d(24.0f), 0, 0, d(6.0f)));
        tile.addView(w(text, 11.5f, 0xffc9d0da, true), new LinearLayout.LayoutParams(-2, -2));
        tile.setContentDescription(text);
        v(tile, new w2(this, action, 1));
        int height = d(62.0f);
        int left = row.getChildCount() == 0 ? 0 : d(6.0f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, height, 1.0f);
        params.leftMargin = left;
        row.addView(tile, params);
    }

    // Settings row with an on/off switch (I2). Suggested name: addSwitch.
    public final void y(LinearLayout panel, String label, BooleanSupplier value, Runnable toggle) {
        LinearLayout row = p(panel, label);
        I2 knob = new I2(this);
        row.addView(knob, i(d(46.0f), d(26.0f), 0, 0, 0));
        row.setContentDescription(label);
        row.setOnClickListener(new x2(toggle, 0));
        this.y.add(new O(knob, value, 20));
    }
}
