package o;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import com.stormwiwormpi.metulas.MainActivity;

// Last step of starting a game inside the app. Suggested name: StartInsideTask.
public final class j implements Runnable {
    public final t a;
    public final boolean b;
    public final s c;
    public final Intent d;
    public final boolean e;
    public final boolean f;

    // Constructor: stores the values.
    public j(t launcher, boolean needsInstallRight, s app, Intent intent, boolean onPhone, boolean allowInside) {
        this.a = launcher;
        this.b = needsInstallRight;
        this.c = app;
        this.d = intent;
        this.e = onPhone;
        this.f = allowInside;
    }

    // Asks for the install right, or falls back to the normal start, or starts the game with the phone lens values.
    public final void run() {
        t thet = this.a;
        s thes = this.c;
        Intent intent = this.d;
        boolean flag = this.e;
        boolean flag2 = this.f;
        if (this.b) {
            Toast.makeText(thet.f, "Allow Metulas to install apps, so that " + thes.b + " can read its data files. Then open the game again.", 1).show();
            J4.H5(60000L);
            thet.t(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + thet.f.getPackageName())));
            return;
        }
        if (intent == null) {
            if (!flag) {
                f1.l(thet.f, thes.a, "unfit");
                thet.m(thes, flag2);
                return;
            }
            Toast.makeText(thet.f, thes.b + " can't run on this phone.", 1).show();
            return;
        }
        if (flag) {
            Activity activity = thet.f;
            if (activity instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) activity;
                intent.putExtra("metulas.gyro", mainActivity.j).putExtra("metulas.viewer", mainActivity.e).putExtra("metulas.pads", mainActivity.m || mainActivity.f).putExtra("metulas.lens", new float[]{mainActivity.A, mainActivity.B, mainActivity.C, mainActivity.D, mainActivity.E, mainActivity.F, mainActivity.G});
            }
        }
        thet.g.edit().putString("inside_now", thes.a).putLong("inside_at", System.currentTimeMillis()).apply();
        thet.t(intent);
    }
}
