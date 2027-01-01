package o;

import android.app.Activity;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import com.stormwiwormpi.metulas.WindowLink;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Shared lambda class: 0 = save a screenshot, 1 = open an app in a window, 2 = capture actions. Suggested name: CaptureAction.
// The class name is o.m0; the folder has the suffix .1 because Windows ignores the letter case.
public final class m0 implements Runnable {
    public final int a;
    public final int b;
    public final int c;
    public final Object d;
    public final Object e;
    public final Object f;

    // Stores the values.
    public m0(J4 shell, int n, List list, int n2, E1 oE1) {
        this.a = 2;
        this.e = shell;
        this.b = n;
        this.f = list;
        this.c = n2;
        this.d = oE1;
    }

    // Stores the values.
    public m0(U1 oU1, int n, int n2, String str, o3 oo3) {
        this.a = 1;
        this.e = oU1;
        this.b = n;
        this.c = n2;
        this.d = str;
        this.f = oo3;
    }

    // Stores the values.
    public m0(o0 oo0, int n, int n2, byte[] bytes, String str) {
        this.a = 0;
        this.e = oo0;
        this.b = n;
        this.c = n2;
        this.f = bytes;
        this.d = str;
    }

    // 0 = crops and saves a screenshot; 1 = opens an app in a window; 2 = gallery, video or delete for a capture.
    public final void run() {
        switch (this.a) {
            case 0: {
                byte[] bytes = (byte[]) this.f;
                String str = (String) this.d;
                o0 oo0 = (o0) this.e;
                p3 op3 = oo0.b;
                Activity activity = oo0.a;
                String str2 = "Pictures/Oculus";
                block1: {
                    block2: {
                        Bitmap bitmap2;
                        OutputStream outputStream;
                        block3: {
                            File file2;
                            FileOutputStream fileOutputStream;
                            try {
                                Bitmap bitmap = Bitmap.createBitmap(this.b, this.c, Bitmap.Config.ARGB_8888);
                                bitmap.copyPixelsFromBuffer(ByteBuffer.wrap(bytes));
                                int n = activity.getSharedPreferences("v40shell", 0).getInt("cap_aspect", 0);
                                float f = n == 1 ? 1.0f : n == 2 ? 0.5625f : 1.7777778f;
                                float f2 = (float) this.b;
                                float f3 = (float) this.c;
                                int n2;
                                int round;
                                if (f2 / f3 > f) {
                                    n2 = this.c;
                                    round = Math.round(f3 * f);
                                } else {
                                    round = this.b;
                                    n2 = Math.round(f2 / f);
                                }
                                Matrix matrix = new Matrix();
                                matrix.preScale(1.0f, -1.0f);
                                bitmap2 = Bitmap.createBitmap(bitmap, (this.b - round) / 2, (this.c - n2) / 2, round, n2, matrix, false);
                                String str3 = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                                String str4 = str + "-" + str3 + ".jpg";
                                if (!o0.a()) {
                                    ContentValues contentValues = new ContentValues();
                                    contentValues.put("_display_name", str4);
                                    contentValues.put("mime_type", "image/jpeg");
                                    contentValues.put("relative_path", "Pictures/Oculus");
                                    Uri insert = activity.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                                    outputStream = activity.getContentResolver().openOutputStream(insert);
                                    break block3;
                                }
                                File file = new File(Environment.getExternalStorageDirectory(), "Oculus/Screenshots");
                                file.mkdirs();
                                file2 = new File(file, str4);
                                fileOutputStream = new FileOutputStream(file2);
                            } catch (Exception ignored) {
                                break block1;
                            }
                            try {
                                bitmap2.compress(Bitmap.CompressFormat.JPEG, 92, fileOutputStream);
                            } catch (Throwable ex) {
                                try {
                                    fileOutputStream.close();
                                } catch (Throwable ex2) {
                                    try {
                                        ex.addSuppressed(ex2);
                                    } catch (Exception ignored) {
                                        break block1;
                                    }
                                }
                                try {
                                    throw ex;
                                } catch (Exception ignored) {
                                    break block1;
                                }
                            }
                            try {
                                fileOutputStream.close();
                                MediaScannerConnection.scanFile(activity, new String[]{file2.getPath()}, new String[]{"image/jpeg"}, null);
                                str2 = "Oculus/Screenshots";
                                break block2;
                            } catch (Exception ignored) {
                                break block1;
                            }
                        }
                        try {
                            bitmap2.compress(Bitmap.CompressFormat.JPEG, 92, outputStream);
                            if (outputStream == null) {
                                break block2;
                            }
                        } catch (Throwable ex3) {
                            if (outputStream != null) {
                                try {
                                    outputStream.close();
                                } catch (Throwable ex4) {
                                    try {
                                        ex3.addSuppressed(ex4);
                                    } catch (Exception ignored) {
                                        break block1;
                                    }
                                }
                            }
                            try {
                                throw ex3;
                            } catch (Exception ignored) {
                                break block1;
                            }
                        }
                        try {
                            outputStream.close();
                        } catch (Exception ignored) {
                            break block1;
                        }
                    }
                    try {
                        op3.c("Photo saved to ".concat(str2));
                        return;
                    } catch (Exception ignored) {
                    }
                }
                op3.c("The photo couldn't be saved.");
                return;
            }
            case 1: {
                U1 oU1 = (U1) this.e;
                o3 oo3 = (o3) this.f;
                int n3 = WindowLink.c(1, new Q5(oU1.f.getSurface(), this.b, this.c, (String) this.d), true);
                if (oU1.o) {
                    if (n3 < 0) {
                        return;
                    }
                    WindowLink.c(6, new M5(n3), false);
                    return;
                }
                if (n3 >= 0) {
                    oU1.p = n3;
                    return;
                }
                oo3.run();
                return;
            }
            default: {
                J4 shell = (J4) this.e;
                shell.J7 = -1;
                D4 page = D4.i;
                if (this.b == 0) {
                    shell.L8 = 1;
                    shell.p5(page);
                    shell.X8 = (List) this.f;
                    shell.P3 = this.c;
                } else if (this.b == 1) {
                    shell.L8 = 1;
                    shell.p5(page);
                } else if (this.b == 2) {
                    File file3 = ((E1) this.d).a;
                    if (file3 != null) {
                        String str5;
                        if (file3.delete()) {
                            shell.U3.c();
                            str5 = "Deleted capture";
                        } else {
                            str5 = "Could not delete file";
                        }
                        shell.U6(str5);
                    }
                }
                shell.R4(shell.N3);
                return;
            }
        }
    }
}
