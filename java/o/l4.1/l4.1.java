package o;

import java.io.File;

// Loads an update of the app and starts its installation. The smali folder is o/l4.1; the class is o.l4.
public final class l4 implements Runnable {
    public final J4 a;     // synthetic
    public final V0 b;     // synthetic: the download
    public final String c; // synthetic: address
    public final long d;   // synthetic

    public l4(J4 a, V0 b, String c, long d) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Downloads to Metulas-update.apk, then posts w3 case 17; on an error deletes the file and posts h4 case 14. (run)
    public final void run() {
        J4 shell = this.a;
        V0 download = this.b;
        File folder = shell.X0.getExternalFilesDir(null);
        if (folder == null) {
            folder = shell.X0.getCacheDir();
        }
        File file = new File(folder, "Metulas-update.apk");
        try {
            Y0.h(download, null, new n4(this.c), file, new o4(shell, download, this.d));
            Y0.f(download, file);
            shell.P5(new w3(shell, file, 17));
        } catch (Throwable error) {
            if (file.exists()) {
                file.delete();
            }
            boolean cancelled = download.n;
            if (!cancelled) {
                Y0.d(download, String.valueOf(error.getMessage()));
            }
            shell.P5(new h4(14, shell, cancelled));
        }
    }
}
