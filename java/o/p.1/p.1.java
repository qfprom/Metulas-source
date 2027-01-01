package o;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Environment;
import android.util.Log;
import com.stormwiwormpi.metulas.HostActivity;
import com.stormwiwormpi.metulas.PhoneVr;
import java.io.File;
import java.util.ArrayList;

// Jobs with a flag and two objects; a selects the job.
public final /* synthetic */ class p implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ boolean b;
    public final /* synthetic */ Object c;
    public final /* synthetic */ Object d;

    // Stores two objects, flag and job.
    public /* synthetic */ p(Object first, Object second, boolean flag, int action) {
        this.a = action;
        this.c = first;
        this.d = second;
        this.b = flag;
    }

    // The same with another order of the parameters.
    public /* synthetic */ p(Object first, boolean flag, Object second, int action) {
        this.a = action;
        this.c = first;
        this.b = flag;
        this.d = second;
    }

    // Runs the job.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: { // prepare the start of a game inside this app, then j shows the result
                t starter = (t) this.c;
                Activity activity = starter.f;
                boolean phone = PhoneVr.c(activity);
                s game = (s) this.d;
                String pkg = game.a;
                ComponentName component = game.d;
                // A flat start page is replaced by the first VR start page that is not flat.
                ArrayList flat = f1.r(activity, component.getPackageName(), "com.oculus.intent.category.2D");
                if (flat.contains(component.getClassName())) {
                    ArrayList vr = f1.r(activity, component.getPackageName(), "com.oculus.intent.category.VR");
                    for (int n = 0; n < vr.size(); n++) {
                        String name = (String) vr.get(n);
                        if (!flat.contains(name)) {
                            component = new ComponentName(component.getPackageName(), name);
                            break;
                        }
                    }
                }
                Intent intent = null;
                if (!phone && f1.c(activity, pkg)) { // c: 32 bit game
                    f1.t(activity, null);
                }
                if (!phone && f1.c(activity, pkg)) {
                    if (f1.i(activity)) { // i: the helper app for 32 bit games is there
                        intent = new Intent("com.stormwiwormpi.metulas.GAME")
                                .setClassName("com.stormwiwormpi.metulas.games32", HostActivity.class.getName())
                                .addCategory("com.oculus.intent.category.VR")
                                .putExtra("metulas_game", pkg)
                                .putExtra("metulas_game_cls", component.getClassName())
                                .putExtra("metulas_game_walls", s1.m(activity))
                                .addFlags(0x10008000);
                    }
                } else {
                    try {
                        File libraries = new File(f1.k(activity, pkg), "lib");
                        boolean ready = libraries.isDirectory() || libraries.mkdirs();
                        if (ready && !phone) {
                            ready = !f1.b(activity, pkg) && f1.o(activity, pkg, libraries);
                        }
                        if (ready) {
                            if (f1.t(activity, null)) {
                                for (int n = 0; n < 60 && f1.m(activity) != 0; n++) {
                                    Thread.sleep(50L);
                                }
                            }
                            intent = new Intent("com.stormwiwormpi.metulas.GAME")
                                    .setClass(activity, HostActivity.class)
                                    .addCategory("com.oculus.intent.category.VR")
                                    .putExtra("metulas_game", pkg)
                                    .putExtra("metulas_game_cls", component.getClassName())
                                    .putExtra("metulas_game_libs", phone ? null : libraries.getPath())
                                    .addFlags(0x10008000);
                        }
                    } catch (Throwable e) {
                        Log.w("MetulasGame", "can't open " + pkg, e);
                    }
                }
                File data = new File(Environment.getExternalStorageDirectory(), a.m("Android/obb/", game.a)); // class o/a
                boolean dataLocked = data.isDirectory() && data.list() == null;
                activity.runOnUiThread(new j(starter, dataLocked, game, intent, phone, this.b));
                return;
            }
            case 1: { // desktop notes: result of saving
                T0 desktop = (T0) this.c;
                File file = (File) this.d;
                if (this.b && file.equals(desktop.j0)) {
                    desktop.l0 = false;
                }
                desktop.a.U6(a.m(this.b ? "Saved " : "Couldn't save ", file.getName())); // class o/a
                return;
            }
            case 2: { // click on a friend in the party page; b = already in the party
                J4 menu = (J4) this.c;
                if (this.b) {
                    return;
                }
                menu.i7 = false;
                R4 friend = (R4) this.d;
                if (menu.A7 != null && !menu.A7.equals("Open Party") && menu.d1 != null) {
                    menu.d1.G(friend);
                    menu.Y0.g("sv_select.ogg");
                    menu.U6("Invited @" + friend.b + " to the party");
                    menu.R4(menu.N3);
                } else {
                    menu.v7(friend.b);
                }
                return;
            }
            case 3: { // download: pause button
                J4 menu = (J4) this.c;
                V0 download = (V0) this.d;
                if (download != null) {
                    if (this.b) {
                        Y0.j(download); // class o/Y0, not the sound field of J4
                    } else {
                        download.m = true;
                        download.j = 0L;
                        Y0.c();
                    }
                }
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            }
            case 4: // switch in a list row: d[3] is the setting
                ((J4) this.c).P6(((String[]) this.d)[3], !this.b);
                return;
            case 5:
                J4.k((J4) this.c, this.b, (E4) this.d);
                return;
            default: { // switch with its own action; the sounds exist only in the Steam, Rift and Home 1.0 sets
                J4 menu = (J4) this.c;
                menu.Y0.g(this.b ? "steam_toggle_off" : "steam_toggle_on");
                ((Runnable) this.d).run();
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            }
        }
    }
}
