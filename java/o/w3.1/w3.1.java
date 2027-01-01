package o;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Collections;
import java.util.HashSet;

// Click handlers and tasks for one file, merged by R8. Suggested name: FileClick.
public final class w3 implements Runnable {
    public final int a;
    public final J4 b;
    public final File c;

    // Constructor: stores the values.
    public w3(J4 shell, File file, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = file;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: // J4.H
                J4.H(this.b, this.c);
                break;
            case 1: { // file menu: open or install (J4.j4)
                J4 j4 = this.b;
                j4.S8 = null;
                j4.j4(this.c);
                j4.R4(j4.N3);
                break;
            }
            case 2: // open in the viewer
                this.b.u5(this.c, null, -1);
                break;
            case 3: { // file menu: sync mark on or off
                J4 j42 = this.b;
                j42.S8 = null;
                File file = this.c;
                if (file != null) {
                    SharedPreferences sharedPreferences = j42.a1;
                    HashSet hashSet = new HashSet(sharedPreferences.getStringSet("synced_media", Collections.EMPTY_SET));
                    String absolutePath = file.getAbsolutePath();
                    if (!hashSet.contains(absolutePath)) {
                        hashSet.add(absolutePath);
                    } else {
                        hashSet.remove(absolutePath);
                    }
                    sharedPreferences.edit().putStringSet("synced_media", hashSet).apply();
                    j42.R4(j42.N3);
                }
                j42.R4(j42.N3);
                break;
            }
            case 4: { // file menu: share (J4.S6)
                J4 j43 = this.b;
                j43.S8 = null;
                j43.S6(this.c);
                j43.R4(j43.N3);
                break;
            }
            case 5: { // file menu: rename
                J4 j44 = this.b;
                j44.S8 = null;
                File file2 = this.c;
                j44.T8 = file2;
                j44.v5("file_rename", file2.getName());
                j44.R4(j44.N3);
                break;
            }
            case 6: { // file menu: details (V8)
                J4 j45 = this.b;
                j45.S8 = null;
                j45.V8 = this.c;
                j45.Y0.g("sv_select.ogg");
                j45.R4(j45.N3);
                break;
            }
            case 7: { // file menu: ask before deleting (U8)
                J4 j46 = this.b;
                j46.S8 = null;
                j46.U8 = this.c;
                j46.Y0.g("sv_select.ogg");
                j46.R4(j46.N3);
                break;
            }
            case 8: { // details: J4.j4
                J4 j47 = this.b;
                j47.V8 = null;
                j47.j4(this.c);
                j47.R4(j47.N3);
                break;
            }
            case 9: { // choose a profile picture
                J4 j48 = this.b;
                j48.j8 = false;
                j48.Y0.g("sv_select.ogg");
                new Thread(new w3(j48, this.c, 13), "metulas-profile").start();
                j48.R4(j48.N3);
                break;
            }
            case 10: { // delete a media file
                J4 j49 = this.b;
                j49.getClass();
                SharedPreferences sharedPreferences2 = j49.a1;
                HashSet hashSet2 = new HashSet(sharedPreferences2.getStringSet("synced_media", Collections.EMPTY_SET));
                File file3 = this.c;
                if (hashSet2.remove(file3.getAbsolutePath())) {
                    sharedPreferences2.edit().putStringSet("synced_media", hashSet2).apply();
                }
                J4.X0(file3);
                j49.U8 = null;
                j49.b9.remove(file3.getAbsolutePath());
                j49.U3.c();
                j49.Y0.g("ui_disappear2");
                a.k("Deleted ", file3.getName(), j49);
                j49.R4(j49.N3);
                break;
            }
            case 11: // open in the viewer
                this.b.u5(this.c, null, -1);
                break;
            case 12: // J4.j4
                this.b.j4(this.c);
                break;
            case 13: { // make the 320 x 320 profile picture
                J4 j410 = this.b;
                File file4 = this.c;
                j410.getClass();
                try {
                    Bitmap bitmap = N1.b(file4, 1024);
                    if (bitmap == null) {
                        return;
                    }
                    int n = Math.min(bitmap.getWidth(), bitmap.getHeight());
                    Bitmap createScaledBitmap = Bitmap.createScaledBitmap(Bitmap.createBitmap(bitmap, (bitmap.getWidth() - n) / 2, (bitmap.getHeight() - n) / 2, n, n), 320, 320, true);
                    FileOutputStream fileOutputStream = new FileOutputStream(j410.V5());
                    try {
                        createScaledBitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                    } catch (Throwable e) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable e2) {
                            e.addSuppressed(e2);
                        }
                        throw e;
                    }
                    fileOutputStream.close();
                    j410.a1.edit().putBoolean("use_default_pfp", false).apply();
                    j410.p6 = createScaledBitmap;
                    T4 t4 = j410.d1;
                    if (t4 != null) {
                        t4.T();
                        j410.d1.U();
                    }
                    j410.R4(1);
                    int[] ints = J4.L9;
                    for (int i = 0; i < 3; i++) {
                        j410.R4(ints[i]);
                    }
                } catch (Exception caught) {
                }
                break;
            }
            case 14: { // delete a file, toast
                J4 j411 = this.b;
                j411.getClass();
                File file5 = this.c;
                if (!file5.delete()) {
                    j411.U6("Couldn't delete file");
                } else {
                    j411.U3.c();
                    a.k("Deleted ", file5.getName(), j411);
                }
                j411.R4(j411.N3);
                break;
            }
            case 15: { // use the custom skybox (index 7)
                J4 j412 = this.b;
                j412.getClass();
                if (!this.c.isFile()) {
                    j412.e4();
                    return;
                }
                j412.a1.edit().putInt("skybox_idx", 7).apply();
                j412.Y0.g("sv_select.ogg");
                j412.U6("Applied Custom Skybox");
                j412.R4(j412.N3);
                break;
            }
            case 16: { // import a skybox, at most 2048 x 1024
                File file6 = this.c;
                J4 j413 = this.b;
                j413.getClass();
                try {
                    File file7 = new File(j413.X0.getFilesDir(), "skybox_custom.jpg");
                    Bitmap decodeFile = BitmapFactory.decodeFile(file6.getPath());
                    if (decodeFile == null) {
                        throw new IllegalStateException("Decode failed");
                    }
                    if (decodeFile.getWidth() > 2048 || decodeFile.getHeight() > 1024) {
                        Bitmap createScaledBitmap2 = Bitmap.createScaledBitmap(decodeFile, Math.min(2048, decodeFile.getWidth()), Math.min(1024, decodeFile.getHeight()), true);
                        decodeFile.recycle();
                        decodeFile = createScaledBitmap2;
                    }
                    FileOutputStream fileOutputStream2 = new FileOutputStream(file7);
                    try {
                        decodeFile.compress(Bitmap.CompressFormat.JPEG, 90, fileOutputStream2);
                    } catch (Throwable e3) {
                        try {
                            fileOutputStream2.close();
                        } catch (Throwable e4) {
                            e3.addSuppressed(e4);
                        }
                        throw e3;
                    }
                    fileOutputStream2.close();
                    decodeFile.recycle();
                    j413.P5(new w3(j413, file6, 19));
                } catch (Throwable caught) {
                    j413.P5(new k4(j413, 11));
                }
                break;
            }
            case 17: { // update downloaded: open the installer
                J4 j414 = this.b;
                File file8 = this.c;
                j414.D6 = false;
                j414.L6 = 1.0f;
                j414.J6 = "Downloaded! Opening Android installer\u2026";
                j414.R4(j414.N3);
                j414.j4(file8);
                break;
            }
            case 18: { // import an environment
                J4 j415 = this.b;
                File file9 = this.c;
                j415.getClass();
                try {
                    j415.P5(new h3(j415, z5.v(j415.X0, file9), 0));
                } catch (Throwable caught) {
                    Throwable e5 = caught;
                    Log.w("Metulas", "environment import: ".concat(String.valueOf(e5)));
                    j415.T6 = e5.getMessage() == null || e5.getMessage().isEmpty() ? "This environment couldn't be added." : e5.getMessage();
                    j415.S6 = null;
                    j415.R4(j415.N3);
                }
                break;
            }
            case 19: { // skybox imported
                J4 j416 = this.b;
                j416.a1.edit().putInt("skybox_idx", 7).apply();
                j416.O6 = null;
                j416.Y0.g("sv_select.ogg");
                a.k("Imported Skybox: ", this.c.getName(), j416);
                j416.R4(j416.N3);
                break;
            }
            default: // import an environment file (J4.f4)
                this.b.f4(this.c);
                break;
        }
    }
}
