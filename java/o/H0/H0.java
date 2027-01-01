package o;

import java.io.File;
import java.util.Arrays;

/** Click actions of the desktop (T0) with a number, chosen by a. Suggested name: DeskAction. */
public final class H0 implements Runnable {
    public final int a;
    public final T0 b;
    public final int c;

    // Keeps the desktop, the number and the case number.
    public H0(T0 desk, int value, int which) {
        this.a = which;
        this.b = desk;
        this.c = value;
    }

    // 0 opens B(c) unless a file has unsaved changes, 1 sets the sharpness of the PC link, other: c photos
    // on (or back) in the folder.
    @Override
    public final void run() {
        T0 desk = this.b;
        switch (this.a) {
            case 0: {
                File open = desk.j0;
                if (open != null && desk.l0) {
                    desk.a.U6("Save or close " + open.getName() + " first");
                    return;
                }
                desk.a.Y0.g("sv_select.ogg");
                desk.B(this.c);
                desk.i();
                return;
            }
            case 1:
                desk.a.a1.edit().putInt("pclink_sharp", this.c).apply();
                if (desk.c.t != null) {
                    desk.c.t.f();
                }
                return;
            default: {
                desk.a.Y0.g("sv_select.ogg");
                File[] photos = desk.f0;
                if (photos.length != 0) {
                    int place = Arrays.asList(photos).indexOf(desk.d0) + this.c;
                    File photo = photos[(place % photos.length + photos.length) % photos.length];
                    desk.d0 = photo;
                    if (photo == null) {
                        desk.e0 = null;
                    } else {
                        new Thread(new F0(desk, photo, 4), "desk-photo").start();
                    }
                }
                desk.i();
            }
        }
    }
}
