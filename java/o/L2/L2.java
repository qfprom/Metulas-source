package o;

import android.graphics.Path;
import android.media.MediaPlayer;
import com.stormwiwormpi.metulas.AppCloserService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Power-off and restart screen, with the low battery warning. Suggested name: PowerScreen. a=menu, b=state (0 hidden, 2 shutting down), c=state start,
 * d=last redraw, e=restart, f=power action pending, g=low battery warning, h=warning dismissed, i=opacity of the rest, j=sound, k/l=logo paths, m=helper.
 * Same name for a field and a method: a, b, c, d, e, f, g. Name conflict: m. without "this." is the class o.m, not the field.
 */
public final class L2 {
    public final J4 a;
    public int b;
    public double c;
    public double d;
    public boolean e;
    public boolean f;
    public boolean g;
    public boolean h;
    public float i;
    public MediaPlayer j;
    public Path k;
    public Path l;
    public final t0 m;

    // Stores the menu.
    public L2(J4 menu) {
        this.i = 1.0f;
        this.m = new t0(this, 1);
        this.a = menu;
    }

    // Turns SVG path data with absolute M, L, C and z into a Path with even-odd fill. Suggested name: parseSvgPath.
    public static Path e(String data) {
        Path path = new Path();
        Matcher m = Pattern.compile("([MLC])([^MLCz]*)|z").matcher(data);
        while (m.find()) {
            if (m.group(1) == null) {
                path.close();
            } else {
                String[] parts = m.group(2).trim().split("[ ,]+");
                int count = parts.length;
                float[] v = new float[count];
                int linePos = 0;
                for (int k = 0; k < parts.length; k++) {
                    v[k] = Float.parseFloat(parts[k]);
                }
                char cmd = m.group(1).charAt(0);
                if (cmd == 'M') {
                    if (!path.isEmpty()) {
                        path.close();
                    }
                    path.moveTo(v[0], v[1]);
                } else if (cmd == 'L') {
                    while (true) {
                        int lineEnd = linePos + 1;
                        if (lineEnd >= count) {
                            break;
                        }
                        path.lineTo(v[linePos], v[lineEnd]);
                        linePos += 2;
                    }
                } else {
                    int curvePos = 0;
                    while (true) {
                        int curveEnd = curvePos + 5;
                        if (curveEnd >= count) {
                            break;
                        }
                        path.cubicTo(v[curvePos], v[curvePos + 1], v[curvePos + 2], v[curvePos + 3], v[curvePos + 4], v[curveEnd]);
                        curvePos += 6;
                    }
                }
            }
        }
        path.setFillType(Path.FillType.EVEN_ODD);
        return path;
    }

    // True while the screen is shown. Suggested name: isOpen.
    public final boolean a() {
        return this.b != 0;
    }

    // Back button: closes the screen with a sound. Returns false when it was not open. Suggested name: onBack.
    public final boolean b() {
        if (this.b == 0) {
            return false;
        }
        this.a.Y0.g("sfx_back.ogg");
        this.d();
        return true;
    }

    // Opens the shutdown or restart screen and plays setup/shutdown.ogg. Suggested name: start.
    public final void c(boolean restart, boolean doPowerAction) {
        this.e = restart;
        this.f = doPowerAction;
        boolean wasHidden = false;
        this.g = false;
        if (this.b == 0) {
            wasHidden = true;
        }
        this.b = 2;
        J4 menu = this.a;
        this.c = menu.F1;
        if (menu.a1.getBoolean("sounds", true)) {
            try {
                MediaPlayer old = this.j;
                if (old != null) {
                    old.release();
                }
                MediaPlayer player = new MediaPlayer();
                this.j = player;
                player.setDataSource(z5.g(menu.X0, "setup/shutdown.ogg"));
                this.j.setOnPreparedListener(new p1());
                this.j.prepareAsync();
            } catch (Throwable ignored) {
            }
        }
        if (wasHidden) {
            menu.Q5(true);
            return;
        }
        menu.R4(2);
    }

    // Closes the screen. Suggested name: close.
    public final void d() {
        if (this.b == 0) {
            return;
        }
        if (this.g) {
            this.h = true;
        }
        this.b = 0;
        this.f = false;
        this.g = false;
        MediaPlayer mediaPlayer = this.j;
        if (mediaPlayer != null) {
            mediaPlayer.release();
            this.j = null;
        }
        this.a.Q5(false);
    }

    // Per-frame update with the time step p1: low battery, power dialog after 2.6 s, close after 14 s. Returns the opacity of the normal menu. Suggested
    // name: update.
    public final float f(float dt) {
        if (this.a.b4 > 3 || this.a.c4) {
            this.h = false;
        }
        if (this.b == 0 && !this.h && this.a.b4 >= 0 && this.a.b4 <= 1 && !this.a.c4) {
            this.c(false, false);
            this.g = true;
        } else if (this.g && this.a.c4) {
            this.d();
        }
        double elapsed = this.a.F1 - this.c;
        if (this.b == 2 && !this.g) {
            L1: {
                if (this.f && elapsed > 2.6) {
                    this.f = false;
                    AppCloserService service = AppCloserService.a;
                    if (service != null) {
                        try {
                            if (service.performGlobalAction(6)) {
                                break L1;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    J4 menu = this.a;
                    menu.U6(this.e ? "Hold the headset\'s power button, then choose Restart" : "Hold the headset\'s power button to turn it off");
                    this.c = this.a.F1 - 10.0;
                }
            }
            if (elapsed > 14.0) {
                this.d();
            }
        }
        if (this.b != 0) {
            J4 menu2 = this.a;
            if (menu2.F1 - this.d > 0.03) {
                menu2.R4(2);
            }
        }
        float alpha = this.b == 0 ? Math.min(1.0f, dt / 0.5f + this.i) : Math.max(0.0f, this.i - dt / 0.3f);
        this.i = alpha;
        return alpha;
    }

    // Fade-in value from 0 to 1. Suggested name: fadeIn.
    public final float g() {
        int state = this.b;
        if (state == 0) {
            return 0.0f;
        }
        double t = (this.a.F1 - this.c) / 0.25;
        double head = state == 2 ? 0.4 : 0.0;
        return (float) Math.max(0.0, Math.min(1.0, t + head));
    }
}
