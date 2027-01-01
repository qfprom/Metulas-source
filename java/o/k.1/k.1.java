package o;

import android.graphics.Bitmap;
import android.graphics.RectF;
import java.io.File;
import java.io.Serializable;

/** Two lambdas: a = 0 loads art from files (t), a = 1 opens or closes a drop-down list (J4). Suggested name: LoadOrDropdown. */
public final class k implements Runnable {
    public final int a;
    public final int b;
    public final Object c;
    public final Serializable d;
    public final Object e;
    public final Object f;

    // Drop-down list: row data, its choices, its number and place.
    public k(J4 menu, String[] row, String[] choices, int index, RectF place) {
        this.a = 1;
        this.c = menu;
        this.d = row;
        this.e = choices;
        this.b = index;
        this.f = place;
    }

    // Art: file name, size number (0, 1, ...), the item and what to run when it is loaded.
    public k(t art, String name, int size, s item, Runnable done) {
        this.a = 0;
        this.c = art;
        this.d = name;
        this.b = size;
        this.e = item;
        this.f = done;
    }

    // Runs the chosen lambda.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                t art = (t) this.c;
                String name = (String) this.d;
                Runnable done = (Runnable) this.f;
                int size = this.b;
                s item = (s) this.e;
                File file = new File(art.d(), name);
                Bitmap picture = file.isFile() ? t.e(file, size) : null;
                if (picture == null && size == 1) {
                    File main = new File(art.d(), o.a.h(item.a, t.n[0]));
                    Bitmap source = main.isFile() ? t.e(main, 0) : null;
                    if (source != null) {
                        try {
                            picture = t.u(source);
                        } catch (Throwable e) {
                            // stays null
                        }
                    }
                }
                if (size == 0 && picture != null) {
                    item.m = picture;
                }
                synchronized (art.a) {
                    if (size != 0 || picture != null) {
                        art.a.put(name, picture);
                    }
                    art.b.remove(name);
                }
                if (picture != null) {
                    done.run();
                }
                return;
            }
            default: {
                J4 menu = (J4) this.c;
                String[] row = (String[]) this.d;
                if (row[3].equals(menu.e2)) {
                    menu.e2 = null;
                } else {
                    menu.e2 = row[3];
                    menu.f2 = (String[]) this.e;
                    menu.d2 = this.b;
                    menu.g2 = new RectF((RectF) this.f);
                }
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
            }
        }
    }
}
