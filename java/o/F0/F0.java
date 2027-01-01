package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * File work of the desktop T0. a = case, b = T0, c = file or folder. T0.w runs something on the main thread,
 * T0.i draws the desktop again. n = comparators (cases 1, 3, 4).
 */
public final class F0 implements Runnable {
    public final int a;
    public final T0 b;
    public final File c;

    public F0(T0 desktop, File file, int which) {
        this.a = which;
        this.b = desktop;
        this.c = file;
    }

    // Runs the chosen case.
    @Override
    public final void run() {
        T0 desktop = this.b;
        switch (this.a) {
            case 0: {
                // List for the photo window: the folder of photo c, or the picture folders when c is null.
                // T0.a(folder, list, depth) collects pictures.
                ArrayList pictures = new ArrayList();
                if (this.c != null) {
                    T0.a(this.c.getParentFile(), pictures, 0);
                } else {
                    String[] folders = {"Oculus/Screenshots", "Pictures", "DCIM", "Download"};
                    for (int index = 0; index < 4; index++) {
                        T0.a(new File(T0.E0, folders[index]), pictures, 2);
                    }
                }
                pictures.sort(new n(this.c == null ? 3 : 4));
                desktop.f0 = (File[]) pictures.toArray(new File[0]);
                File selected = this.c;
                if (selected == null && desktop.f0.length > 0) {
                    selected = desktop.f0[0];
                }
                if (desktop.d0 == this.c) {
                    desktop.d0 = selected;
                    if (selected == null) {
                        desktop.e0 = null;
                    } else {
                        new Thread(new F0(desktop, selected, 4), "desk-photo").start();
                    }
                }
                desktop.i();
                return;
            }
            case 1: {
                // Opens a folder in the file window and scrolls to the top.
                desktop.a.Y0.g("sv_select.ogg");
                S0 window = desktop.r("files");
                if (window != null) {
                    window.e = 0.0f;
                }
                desktop.y(this.c);
                desktop.i();
                return;
            }
            case 2:
                desktop.A(this.c);
                return;
            case 3: {
                // Reads a folder (filter y0 case 0) and gives the sorted list to x0; last value: unreadable.
                File[] files = this.c.listFiles(new y0(0));
                boolean failed = files == null;
                if (files == null) {
                    files = new File[0];
                }
                // The original also makes an unused boolean[files.length] here.
                Arrays.sort(files, new n(1));
                desktop.w(new x0(desktop, this.c, files, failed));
                return;
            }
            case 4: {
                // Loads a photo; larger side at most 2600 after halving.
                Bitmap picture = null;
                try {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(this.c.getPath(), options);
                    options.inSampleSize = 1;
                    while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 2600) {
                        options.inSampleSize *= 2;
                    }
                    options.inJustDecodeBounds = false;
                    picture = BitmapFactory.decodeFile(this.c.getPath(), options);
                } catch (Throwable ignored) {
                }
                if (this.c.equals(desktop.d0)) {
                    desktop.e0 = picture;
                    desktop.i();
                }
                return;
            }
            default:
                // Reads a text file. K0 case 6: not UTF-8; K0 case 7: cannot be read; i case 4: shows the text.
                try {
                    byte[] bytes = Files.readAllBytes(this.c.toPath());
                    String text = new String(bytes, StandardCharsets.UTF_8);
                    if (!Arrays.equals(text.getBytes(StandardCharsets.UTF_8), bytes)) {
                        desktop.w(new K0(desktop, 6));
                    } else {
                        desktop.w(new i(desktop, this.c, text, 4));
                    }
                } catch (Exception error) {
                    desktop.w(new K0(desktop, 7));
                }
        }
    }
}
