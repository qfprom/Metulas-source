package o;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import java.util.HashMap;
import java.util.HashSet;

// Shared lambda class: 7 results with a success flag and a text, chosen by field a. Suggested name: ResultAction.
public final class U3 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c;
    public final String d;

    // Stores the values.
    public U3(J4 shell, boolean flag, String str, int n) {
        this.a = n;
        this.b = shell;
        this.c = flag;
        this.d = str;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                Bitmap bitmap = null;
                if (this.c) {
                    try {
                        MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
                        try {
                            mediaMetadataRetriever.setDataSource(this.d);
                            bitmap = mediaMetadataRetriever.getScaledFrameAtTime(500000L, 2, 384, 216);
                        } catch (Throwable ex) {
                            mediaMetadataRetriever.release();
                            throw ex;
                        }
                        mediaMetadataRetriever.release();
                    } catch (Throwable ignored) {
                    }
                } else {
                    try {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        BitmapFactory.decodeFile(this.d, options);
                        options.inSampleSize = Math.max(1, Math.min(options.outWidth / 384, options.outHeight / 216));
                        options.inJustDecodeBounds = false;
                        bitmap = BitmapFactory.decodeFile(this.d, options);
                    } catch (Throwable ignored) {
                    }
                }
                HashMap hashMap = this.b.b9;
                synchronized (hashMap) {
                    if (this.b.b9.size() > 96) {
                        this.b.b9.clear();
                    }
                    this.b.b9.put(this.d, bitmap);
                    this.b.c9.remove(this.d);
                }
                this.b.R4(this.b.N3);
                return;
            }
            case 1: {
                HashSet hashSet = this.b.B6;
                if (this.c) {
                    hashSet.remove(this.d);
                } else {
                    hashSet.add(this.d);
                }
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 2: {
                int i = 0;
                this.b.S7 = false;
                String str = this.d;
                V4 sounds = this.b.Y0;
                if (!this.c) {
                    this.b.R7 = true;
                    if (str == null) {
                        str = "Login failed";
                    }
                    this.b.Q7 = str;
                    sounds.g("ui_select_neg_m.ogg");
                    this.b.R4(this.b.N3);
                    return;
                }
                boolean flag = this.b.N7;
                this.b.k0();
                new Thread(new m3(this.b, 2), "metulas-profile").start();
                this.b.Z7 = false;
                this.b.p3();
                this.b.L7();
                this.b.B6();
                this.b.M7 = false;
                this.b.P7 = "";
                this.b.Q7 = "";
                this.b.R7 = false;
                this.b.S7 = false;
                this.b.K7 = null;
                this.b.E0();
                sounds.g("ui_success_01.ogg");
                this.b.U6(str);
                P2 oP2 = this.b.g5;
                SharedPreferences sharedPreferences = this.b.a1;
                if (oP2.b == 1) {
                    sharedPreferences.edit().putBoolean("guest_mode", false).apply();
                    if (oP2.b == 1 && oP2.c == 0) {
                        oP2.t(1);
                    }
                } else if (flag || this.b.w4()) {
                    sharedPreferences.edit().putBoolean("welcomed", true).putBoolean("usage_asked", true).putBoolean("guest_mode", false).apply();
                    this.b.x5(D4.a);
                    this.b.V4();
                }
                this.b.R4(1);
                int[] ints = J4.L9;
                for (; i < 3; i++) {
                    this.b.R4(ints[i]);
                }
                return;
            }
            case 3: {
                this.b.getClass();
                this.b.Y0.g(this.c ? "sv_select.ogg" : "ui_select_neg_m.ogg");
                this.b.U6(this.d);
                this.b.R4(this.b.N3);
                return;
            }
            case 4: {
                V4 sounds2 = this.b.Y0;
                String str2;
                if (this.c) {
                    this.b.K7 = null;
                    this.b.L3.setLength(0);
                    str2 = "sv_select.ogg";
                } else {
                    this.b.K7 = this.d;
                    str2 = "ui_select_neg_m.ogg";
                }
                sounds2.g(str2);
                this.b.U6(this.d);
                this.b.R4(1);
                this.b.R4(this.b.N3);
                return;
            }
            case 5: {
                if (!this.c) {
                    this.b.getClass();
                    return;
                }
                this.b.U6(this.d);
                return;
            }
            default: {
                this.b.X7 = false;
                String str3 = this.d;
                V4 sounds3 = this.b.Y0;
                if (this.c) {
                    this.b.T7 = false;
                    this.b.U7 = "";
                    this.b.V7 = "";
                    sounds3.g("ui_success_01.ogg");
                    this.b.U6(str3);
                } else {
                    this.b.W7 = true;
                    if (str3 == null) {
                        str3 = "Failed to save password";
                    }
                    this.b.V7 = str3;
                    sounds3.g("ui_select_neg_m.ogg");
                }
                this.b.R4(this.b.N3);
                return;
            }
        }
    }
}
