package com.stormwiwormpi.metulas;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.KeyEvent;
import android.widget.FrameLayout;
import java.util.ArrayList;
import o.J4;
import o.O;
import o.W1;
import o.Y1;
import o.f5;
import o.g5;
import o.v5;

/** The menu as a flat window over a running game. */
public class OverlayActivity extends Activity implements Choreographer.FrameCallback {
    public static final int i = 0; // no value in the original (synthetic)
    public J4 a;                   // the menu
    public boolean b;              // the menu was made here and must be ended here
    public Y1 c;                   // view that draws the menu
    public FrameLayout d;
    public g5 e;                   // view for the SteamVR menu
    public boolean f;              // in front
    public long g;                 // time of the last picture
    public volatile boolean h;     // W1 case 1 must run after the capture permission

    // Start values.
    public OverlayActivity() {
        this.b = false;
        this.f = false;
        this.g = 0L;
        this.h = false;
    }

    // Closes the window. Suggested name: close.
    public final void a() {
        runOnUiThread(new W1(this, 0));
    }

    // Tells the menu which game is running (in_game_pkg or ReturnService.h). A second call while in front
    // closes the window. Suggested name: open.
    public final void b(Intent intent, boolean again) {
        String pkg = intent == null ? null : intent.getStringExtra("in_game_pkg");
        if (pkg == null || pkg.isEmpty()) {
            pkg = ReturnService.h(this);
        } else {
            ReturnService.h(this); // the result is not used
        }
        if (again && this.f) {
            a();
            return;
        }
        this.a.P5(new O(this, pkg, 18));
    }

    // Every picture: moves the menu on and redraws what changed.
    @Override
    public final void doFrame(long time) {
        if (!this.f || this.a == null) {
            return;
        }
        float step = this.g == 0L ? 0.016f : (float) ((double) (time - this.g) * 1.0E-9);
        this.g = time;
        if (step <= 0.0f || step > 0.1f) {
            step = 0.016f;
        }
        this.a.n6(step, 0.0f);
        boolean steam = this.a.D7();
        boolean changed = this.a.u4;
        if (changed) {
            this.a.u4 = false;
        }
        if (steam && this.e == null) {
            this.e = new g5(this, this.a, this.a.d0);
            this.d.addView(this.e);
        }
        if (this.e != null) {
            if (changed) {
                this.e.h = true;
            }
            float[] panels = this.e.b.h ? this.e.b.o : v5.R;
            if (panels != this.e.q) {
                layOut(this.e, panels);
                this.e.requestRender();
            } else if (this.e.f || changed) {
                this.e.requestRender();
            }
        }
        if (this.c != null && (changed || this.c.n != this.a.x4())) {
            this.c.n = this.a.x4();
            this.c.invalidate();
        }
        Choreographer.getInstance().postFrameCallback(this);
    }

    // Inline in doFrame in the original. Shows the panels of the SteamVR menu (29 numbers each) as seen from
    // the eye, zoomed so that the main panel fills the window. Suggested name: layOut.
    private static void layOut(g5 view, float[] s) {
        view.q = s;
        int count = s.length / 29;
        int main = -1;
        float largest = 0.0f;
        for (int n = 0; n < count; n++) {
            int p = n * 29;
            if (((Math.round(s[p + 1]) >> 4) & 3) != 0 || s[p + 2] < 0.05f) {
                continue;
            }
            float scale = (float) Math.sqrt((double) (s[p + 18] * s[p + 18]
                + (s[p + 17] * s[p + 17] + s[p + 16] * s[p + 16])));
            float area = (s[p + 11] - s[p + 10]) * (s[p + 9] - s[p + 8]) * scale * scale;
            if (area > largest) {
                main = n;
                largest = area;
            }
        }
        if (main < 0) {
            view.p = new f5[0];
            return;
        }
        int m = main * 29;
        float[] centre = g5.b(s, m, (s[m + 8] + s[m + 9]) / 2.0f, (s[m + 10] + s[m + 11]) / 2.0f);
        float[] eye;
        synchronized (view.b.p) {
            eye = new float[] {view.b.p[0], view.b.p[1], view.b.p[2]};
        }
        float dx = centre[0] - eye[0];
        float dy = centre[1] - eye[1];
        float dz = centre[2] - eye[2];
        float distance = (float) Math.sqrt((double) (dz * dz + (dy * dy + dx * dx)));
        if (distance < 0.3f) {
            view.p = new f5[0];
            return;
        }
        // Forward, right and up of a camera that looks at the main panel.
        float nx = dx / distance;
        float ny = dy / distance;
        float nz = dz / distance;
        float flat = Math.max(0.001f, (float) Math.hypot((double) nx, (double) nz));
        float rightX = -nz / flat;
        float rightZ = nx / flat;
        float upX = -rightZ * ny;
        float upY = rightZ * nx - rightX * nz;
        float upZ = rightX * ny;
        ArrayList shown = new ArrayList();
        float minX = 9.0f;
        float maxX = -9.0f;
        float minY = 9.0f;
        float maxY = -9.0f;
        for (int n = 0; n < count; n++) {
            int p = n * 29;
            int flags = Math.round(s[p + 1]);
            if (((flags >> 4) & 3) != 0 || (flags & 4) != 0 || (flags & 2) != 0 || s[p + 2] < 0.02f) {
                continue;
            }
            f5 panel = new f5();
            panel.b = (flags & 1) != 0;
            panel.a = (flags >> 6) & 15;
            panel.c = s[p + 2];
            panel.d = s[p + 3];
            panel.e = s[p + 4];
            panel.f = s[p + 5];
            panel.g = s[p + 12];
            panel.h = s[p + 13];
            panel.i = s[p + 14];
            panel.j = s[p + 15];
            float[] point = g5.b(s, p, (s[p + 8] + s[p + 9]) / 2.0f, (s[p + 10] + s[p + 11]) / 2.0f);
            float px = point[0] - eye[0];
            float py = point[1] - eye[1];
            float pz = point[2] - eye[2];
            float forward = pz * nz + (py * ny + px * nx);
            double right = (double) (pz * rightZ + px * rightX);
            float up = pz * upZ + (py * upY + px * upX);
            float away = (float) Math.hypot(right, (double) forward);
            if (forward < 0.1f) {
                continue;
            }
            float scale = (float) Math.sqrt((double) (s[p + 18] * s[p + 18]
                + (s[p + 17] * s[p + 17] + s[p + 16] * s[p + 16]))) / away;
            float halfWidth = (s[p + 9] - s[p + 8]) * scale / 2.0f;
            float halfHeight = (s[p + 11] - s[p + 10]) * scale / 2.0f;
            float angle = (float) Math.atan2(right, (double) forward);
            panel.k = angle - halfWidth;
            panel.l = angle + halfWidth;
            panel.m = up / away - halfHeight;
            panel.n = up / away + halfHeight;
            if (panel.b) {
                minX = Math.min(minX, panel.k);
                maxX = Math.max(maxX, panel.l);
                minY = Math.min(minY, panel.m - 0.035f);
                maxY = Math.max(maxY, panel.n);
            }
            shown.add(panel);
        }
        if (shown.isEmpty() || maxX < minX) {
            view.p = new f5[0];
            return;
        }
        float aspect = (float) view.m / (float) view.n;
        float zoom = Math.min(aspect * 1.96f / (maxX - minX), 1.96f / (maxY - minY));
        float middleX = (minX + maxX) / 2.0f;
        float middleY = (minY + maxY) / 2.0f;
        float part = view.t == 0.0f ? 1.0f : 0.25f;
        view.r = o.a.o(middleX, view.r, part, view.r);
        view.s = o.a.o(middleY, view.s, part, view.s);
        view.t = o.a.o(zoom, view.t, part, view.t);
        if (Math.abs(middleY - view.s) + (Math.abs(middleX - view.r) + Math.abs(zoom - view.t)) > 0.004f) {
            view.q = null; // not there yet: again with the next picture
        }
        int total = shown.size();
        for (int n = 0; n < total; n++) {
            f5 panel = (f5) shown.get(n);
            panel.k = (panel.k - view.r) * view.t / aspect;
            panel.l = (panel.l - view.r) * view.t / aspect;
            panel.m = (panel.m - view.s) * view.t;
            panel.n = (panel.n - view.s) * view.t;
        }
        view.p = (f5[]) shown.toArray(new f5[0]);
    }

    // Answer to the capture question (411).
    @Override
    public final void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 411) {
            return;
        }
        if (result == -1 && data != null) {
            CaptureService.B = result;
            CaptureService.C = data;
            if (this.h) {
                this.h = false;
                this.a.P5(new W1(this, 1));
            }
        } else {
            this.h = false;
            this.a.P5(new W1(this, 2));
        }
    }

    // Back closes the window.
    @Override
    public final void onBackPressed() {
        a();
    }

    // Uses the running menu (J4.Z9) or makes one, and builds the views.
    @Override
    public final void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(1);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }
        if (J4.Z9 != null) {
            this.a = J4.Z9;
            this.b = false;
        } else {
            this.a = new J4(this, null);
            this.b = true;
        }
        this.c = new Y1(this, this);
        this.d = new FrameLayout(this);
        this.d.addView(this.c);
        setContentView(this.d);
        if (getSharedPreferences("v40shell", 0).getBoolean("vr_phone", false)) {
            this.d.setSystemUiVisibility(5894);
        }
        b(getIntent(), false);
    }

    // Lets go of the menu and ends it if it was made here.
    @Override
    public final void onDestroy() {
        this.f = false;
        Choreographer.getInstance().removeFrameCallback(this);
        if (this.e != null) {
            this.e.b.f(null);
            this.e = null;
        }
        if (this.a != null) {
            this.a.P5(new W1(this, 3));
            if (this.b) {
                this.a.l6(true);
            }
        }
        super.onDestroy();
    }

    // Menu (82), back (4) and the two Meta keys (117, 118) close the window.
    @Override
    public final boolean onKeyDown(int key, KeyEvent event) {
        if (key == 82 || key == 4 || key == 117 || key == 118) {
            a();
            return true;
        }
        return super.onKeyDown(key, event);
    }

    // Opened again.
    @Override
    public final void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        b(intent, true);
    }

    // Stops drawing.
    @Override
    public final void onPause() {
        this.f = false;
        Choreographer.getInstance().removeFrameCallback(this);
        PartyService.i = false;
        super.onPause();
    }

    // Microphone question: 412 goes on with the capture question, 413 starts the party.
    @Override
    public final void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == 412) {
            startActivityForResult(CaptureService.a(
                (MediaProjectionManager) getSystemService("media_projection")), 411);
        } else if (request == 413) {
            PartyService.g(this);
        }
    }

    // Starts drawing.
    @Override
    public final void onResume() {
        super.onResume();
        this.f = true;
        this.g = 0L;
        PartyService.i = true;
        Choreographer.getInstance().postFrameCallback(this);
    }
}
