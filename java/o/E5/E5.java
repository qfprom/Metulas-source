package o;

import android.graphics.Bitmap;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

// Decompiled from o/E5. Names are the obfuscated ones.
// Runnable for game pictures of the store (I5).
public final class E5 implements Runnable {
    public final int a;
    public final I5 b;
    public final H5 c;

    // Keeps the values for run().
    public E5(I5 store, H5 game, int n) {
        this.a = n;
        this.b = store;
        this.c = game;
    }

    // 0: load a picture from the file or the network; 1: load the details; 2: download the picture file in
    // advance.
    public final void run() {
        switch (this.a) {
            case 0: {
                I5 store = this.b;
                H5 game = this.c;
                try {
                    File file = new File(store.d, "img_" + game.a + ".jpg");
                    Bitmap bitmap = null;
                    if (file.isFile() && file.length() > 512L) {
                        bitmap = I5.b(file, null, 720);
                    }
                    if (bitmap == null) {
                        byte[] data = I5.n(game.i);
                        if (data != null && data.length > 512) {
                            bitmap = I5.b(null, data, 720);
                            if (bitmap != null) {
                                try (FileOutputStream out = new FileOutputStream(file)) {
                                    out.write(data);
                                } catch (IOException failed) {
                                    file.delete();
                                }
                            }
                        }
                    }
                    if (bitmap != null) {
                        synchronized (store.j) {
                            store.j.put(game.a, bitmap);
                        }
                        game.E = bitmap;
                        store.c.run();
                    }
                } catch (Throwable ignored) {
                }
                store.k.remove(game.a);
                return;
            }
            case 1: {
                H5 game = this.c;
                I5 store = this.b;
                try {
                    I5.s(game);
                    store.c.run();
                } catch (Throwable ignored) {
                }
                return;
            }
            default: { // 2
                I5 store = this.b;
                H5 game = this.c;
                File file = new File(store.d, a.i("img_", game.a, ".jpg"));
                if (file.isFile() && file.length() > 512L) {
                    return;
                }
                if (!store.k.add(game.a)) {
                    return;
                }
                try {
                    byte[] data = I5.n(game.i);
                    if (data != null && data.length > 512) {
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(data);
                        } catch (IOException failed) {
                            file.delete();
                        }
                    }
                } finally {
                    store.k.remove(game.a);
                    store.c.run();
                }
                return;
            }
        }
    }
}
