package o;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.media.MediaScannerConnection;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

// Tasks with four objects, merged by R8. Suggested name: FourValueTask.
public final class q implements Runnable {
    public final int a;
    public final Object b;
    public final Object c;
    public final Object d;
    public final Object e;

    // Constructor: stores the values.
    public q(Object first, Object second, Object third, Object fourth, int kind) {
        this.a = kind;
        this.b = first;
        this.c = second;
        this.d = third;
        this.e = fourth;
    }

    // a selects the task.
    public final void run() {
        switch (this.a) {
            case 0: { // start an activity on the main thread and wake the waiting thread
                Intent intent = (Intent) this.c;
                boolean[] array = (boolean[]) this.d;
                CountDownLatch countDownLatch = (CountDownLatch) this.e;
                Activity activity = ((t) this.b).f;
                try {
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                    array[0] = true;
                } catch (Throwable e) {
                    try {
                        Log.w("Metulas", "startActivity failed for ".concat(String.valueOf(intent)), e);
                    } catch (Throwable e2) {
                        countDownLatch.countDown();
                        throw e2;
                    }
                }
                countDownLatch.countDown();
                break;
            }
            case 1: { // browser: save an image to Downloads
                String text = (String) this.c;
                X1 x1 = (X1) this.d;
                f0 thef0 = (f0) this.b;
                thef0.getClass();
                L425: {
                    try {
                        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        if (!externalStoragePublicDirectory.exists()) {
                            externalStoragePublicDirectory.mkdirs();
                        }
                        String text2 = "image_" + System.currentTimeMillis();
                        boolean startsWithValue = text.startsWith("data:");
                        String text3;
                        L254: {
                            StringBuilder stringBuilder;
                            L395: {
                                String text4;
                                byte[] decode;
                                if (!startsWithValue) {
                                    HttpURLConnection openConnection = (HttpURLConnection) new URL(text).openConnection();
                                    openConnection.setConnectTimeout(10000);
                                    openConnection.setReadTimeout(20000);
                                    openConnection.setInstanceFollowRedirects(true);
                                    openConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) OculusBrowser/23.0.0.1.33 Chrome/104.0.5112.97 Safari/537.36");
                                    String cookie = CookieManager.getInstance().getCookie(text);
                                    if (cookie != null && !cookie.isEmpty()) {
                                        openConnection.setRequestProperty("Cookie", cookie);
                                    }
                                    // in the smali this line lies outside the try range
                                String text5 = (String) this.e;
                                    if (text5 != null) {
                                        try {
                                            if (text5.startsWith("http")) {
                                                openConnection.setRequestProperty("Referer", text5);
                                            }
                                        } catch (Throwable caught) {
                                            break L425;
                                        }
                                    }
                                    try {
                                        int responseCode = openConnection.getResponseCode();
                                        if (responseCode < 200 || responseCode >= 300) {
                                            stringBuilder = new StringBuilder("Couldn't download image (HTTP ").append(responseCode).append(")");
                                            break L395;
                                        }
                                        String contentType = openConnection.getContentType();
                                        if (contentType == null) {
                                            text4 = "jpg";
                                        } else {
                                            String toLowerCaseValue2 = contentType.toLowerCase(Locale.ROOT);
                                            text4 = toLowerCaseValue2.contains("png") ? "png" : toLowerCaseValue2.contains("webp") ? "webp" : toLowerCaseValue2.contains("gif") ? "gif" : "jpg";
                                        }
                                        String guessFileNameValue = URLUtil.guessFileName(text, openConnection.getHeaderField("Content-Disposition"), contentType);
                                        if (guessFileNameValue != null && !guessFileNameValue.isEmpty() && !guessFileNameValue.equals("downloadfile.bin")) {
                                            text2 = guessFileNameValue.replaceAll("[^a-zA-Z0-9._-]", "_");
                                            if (!text2.toLowerCase(Locale.ROOT).matches(".*\\.(jpg|jpeg|png|webp|gif)$")) {
                                                text2 = text2 + "." + text4;
                                            }
                                            text4 = null;
                                        }
                                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                        InputStream inputStream = openConnection.getInputStream();
                                        try {
                                            byte[] bytes = new byte[16384];
                                            while (true) {
                                                int read = inputStream.read(bytes);
                                                if (read == -1) {
                                                    break;
                                                }
                                                byteArrayOutputStream.write(bytes, 0, read);
                                            }
                                        } catch (Throwable e3) {
                                            if (inputStream != null) {
                                                try {
                                                    inputStream.close();
                                                } catch (Throwable e4) {
                                                    e3.addSuppressed(e4);
                                                }
                                            }
                                            throw e3;
                                        }
                                        inputStream.close();
                                        decode = byteArrayOutputStream.toByteArray();
                                    } catch (Throwable caught) {
                                        break L425;
                                    }
                                } else {
                                    int indexOf = text.indexOf(44);
                                    if (indexOf < 0) {
                                        text3 = "Couldn't decode image";
                                        break L254;
                                    }
                                    String toLowerCaseValue = text.substring(5, indexOf).toLowerCase(Locale.ROOT);
                                    text4 = toLowerCaseValue.contains("png") ? "png" : toLowerCaseValue.contains("webp") ? "webp" : toLowerCaseValue.contains("gif") ? "gif" : "jpg";
                                    decode = Base64.decode(text.substring(indexOf + 1), 0);
                                }
                                if (text4 != null) {
                                    text2 = text2 + "." + text4;
                                }
                                File file = new File(externalStoragePublicDirectory, text2);
                                int n = 1;
                                while (file.exists()) {
                                    if (n >= 500) {
                                        break;
                                    }
                                    int lastIndexOf = text2.lastIndexOf(46);
                                    file = new File(externalStoragePublicDirectory, lastIndexOf <= 0 ? text2 + "_" + n : text2.substring(0, lastIndexOf) + "_" + n + text2.substring(lastIndexOf));
                                    n++;
                                }
                                FileOutputStream fileOutputStream = new FileOutputStream(file);
                                try {
                                    fileOutputStream.write(decode);
                                } catch (Throwable e5) {
                                    try {
                                        fileOutputStream.close();
                                    } catch (Throwable e6) {
                                        e5.addSuppressed(e6);
                                    }
                                    throw e5;
                                }
                                fileOutputStream.close();
                                MediaScannerConnection.scanFile(thef0.b, new String[]{file.getAbsolutePath()}, null, null);
                                file.getName();
                                thef0.c.run();
                                String name = file.getName();
                                stringBuilder = new StringBuilder().append("Saved ").append(name).append(" to Downloads");
                            }
                            text3 = stringBuilder.toString();
                        }
                        x1.accept(text3);
                        return;
                    } catch (Throwable caught) {
                    }
                }
                x1.accept("Couldn't download image");
                break;
            }
            case 2: { // pairing task with result for T0
                R0 r0 = (R0) this.c;
                T0 t0 = (T0) this.b;
                t0.getClass();
                boolean flag;
                L236: {
                    try {
                        r0.run();
                    } catch (Exception caught) {
                        flag = false;
                        break L236;
                    }
                    flag = true;
                }
                t0.w(new x0(t0, flag, (String) this.d, (String) this.e, 2));
                break;
            }
            case 3: { // three button actions of the phone pad
                J2 j2 = (J2) this.b;
                Object object = this.d;
                Object object2 = this.e;
                j2.h((B2) this.c, j2.a.f);
                j2.h((B2) object, j2.a.h);
                j2.h((B2) object2, j2.a.k);
                break;
            }
            case 4: { // slider value and its text
                float floatValue = ((Float) ((Supplier) this.c).get()).floatValue();
                F2 f2 = (F2) this.b;
                if (!f2.d) {
                    f2.c = Math.max(0.0f, Math.min(1.0f, floatValue));
                    f2.invalidate();
                }
                Object object3 = ((Supplier) this.e).get();
                ((TextView) this.d).setText((CharSequence) object3);
                break;
            }
            case 5: { // start a settings page, or keep an error text
                J4 j4 = (J4) this.b;
                Intent intent2 = (Intent) this.c;
                String text6 = (String) this.d;
                String text7 = (String) this.e;
                j4.getClass();
                try {
                    j4.X0.startActivity(intent2);
                    j4.P5(new b2(11, text6, j4));
                } catch (Exception caught) {
                    j4.a4 = text7;
                }
                break;
            }
            case 6: // J4.y (friend entry)
                J4.y((J4) this.b, (R4) this.c, (B4) this.d, (String) this.e);
                break;
            case 7: { // joined a friend's game: note it and start the app
                J4 j42 = (J4) this.b;
                String text8 = (String) this.c;
                String text9 = (String) this.d;
                s thes = (s) this.e;
                j42.d1.J = null;
                j42.d1.K = null;
                R4 r4 = text8 == null ? null : (R4) j42.d1.f.get(text8);
                if (r4 != null) {
                    j42.d1.i0(r4, "joined", text9);
                }
                j42.F4(thes, false);
                break;
            }
            case 8: { // send a message again after 0.35, 1.2 and 3 s
                T4 t4 = (T4) this.b;
                ArrayList arrayList = (ArrayList) this.c;
                String text10 = (String) this.d;
                String text11 = (String) this.e;
                t4.getClass();
                long[] array2 = new long[]{350L, 1200L, 3000L};
                for (int i = 0; i < 3; i++) {
                    long time = array2[i];
                    try {
                        Thread.sleep(time);
                    } catch (InterruptedException caught) {
                        break;
                    }
                    if (!t4.L) {
                        break;
                    }
                    int size = arrayList.size();
                    int n2 = 0;
                    while (n2 < size) {
                        Object object4 = arrayList.get(n2);
                        n2++;
                        t4.n0((R4) object4, text10, text11);
                    }
                }
                break;
            }
            case 9: { // T4.S with decoded data
                String text12 = (String) this.c;
                String text13 = (String) this.d;
                byte[] bytes2 = (byte[]) this.e;
                T4 t42 = (T4) this.b;
                t42.getClass();
                try {
                    t42.S(text13, bytes2, Base64.decode(text12, 0));
                } catch (Throwable caught) {
                }
                break;
            }
            case 10: { // send a message again after 4, 8 and 15 s
                T4 t43 = (T4) this.b;
                R4 r42 = (R4) this.c;
                String text14 = (String) this.d;
                String text15 = (String) this.e;
                t43.getClass();
                long[] array3 = new long[]{4000L, 8000L, 15000L};
                for (int i2 = 0; i2 < 3; i2++) {
                    long time2 = array3[i2];
                    try {
                        Thread.sleep(time2);
                    } catch (InterruptedException caught) {
                        break;
                    }
                    if (!t43.L) {
                        break;
                    }
                    t43.n0(r42, text14, text15);
                }
                break;
            }
            case 11: { // check if a username is free
                String text16 = (String) this.c;
                T4 t44 = (T4) this.b;
                t44.p0(text16);
                P1 p1 = t44.D0;
                if (p1 != null && p1.c()) {
                    p1.f("metulas/v7/vault/" + T4.D0(text16));
                }
                try {
                    Thread.sleep(380L);
                } catch (InterruptedException caught) {
                }
                int n3 = !t44.m.containsKey(text16) && !t44.n.containsKey(T4.D0(text16)) && !text16.equals(t44.P().toLowerCase(Locale.ROOT)) ? 0 : 1;
                if (n3 == 0) {
                    Iterator iterator = t44.f.values().iterator();
                    while (iterator.hasNext()) {
                        R4 r43 = (R4) iterator.next();
                        if (!r43.c()) {
                            String text17 = r43.b;
                            if (text17 != null && text17.toLowerCase(Locale.ROOT).equals(text16)) {
                                n3 = 1;
                                break;
                            }
                        }
                    }
                }
                ((V) this.d).a(n3 == 0 ? "OK" : "Username @" + (String) this.e + " is already taken", (n3 ^ 1) != 0);
                break;
            }
            default: { // game store: find, download and install an APK
                I5 i5 = (I5) this.b;
                H5 h5 = (H5) this.c;
                V0 v0 = (V0) this.d;
                w4 thew4 = (w4) this.e;
                i5.getClass();
                Throwable e7;
                L7: {
                    File file2;
                    L102: {
                        File file4;
                        L101: {
                            try {
                                String text18 = h5.a;
                                boolean flag2 = text18 != null && text18.startsWith("itch_");
                                String text19;
                                if (!flag2) {
                                    if (!h5.x) {
                                        I5.s(h5);
                                    }
                                    text19 = h5.l;
                                } else {
                                    h5.A = "Finding APK\u2026";
                                    i5.c.run();
                                    text19 = I5.C(h5);
                                    if (text19 != null) {
                                        h5.w = true;
                                    }
                                }
                                if (text19 == null || text19.isEmpty()) {
                                    Y0.b(v0);
                                    h5.y = false;
                                    h5.A = null;
                                    i5.c.run();
                                    String text20 = h5.m;
                                    String text21 = text20 == null || text20.isEmpty() ? "https://sidequestvr.com/app/" + h5.a : h5.m;
                                    thew4.a.P5(new y4(thew4, h5, text21, 1));
                                    return;
                                }
                                HttpURLConnection httpURLConnection = I5.w(text19, 0L);
                                if (httpURLConnection == null) {
                                    Y0.d(v0, "Couldn't reach the download server");
                                    h5.y = false;
                                    h5.A = null;
                                    i5.c.run();
                                    thew4.a.P5(new y4(thew4, h5, "Couldn't reach download server", 0));
                                    return;
                                }
                                String contentType2 = httpURLConnection.getContentType();
                                J4 j43;
                                y4 they4;
                                if (contentType2 == null || !contentType2.toLowerCase(Locale.ROOT).contains("text/html")) {
                                    file2 = new File(i5.e, "sq_" + h5.a + ".apk");
                                    File file3 = new File(i5.e, "sq_" + h5.a + ".apk.part");
                                    h5.A = "Downloading\u2026";
                                    i5.c.run();
                                    Y0.h(v0, httpURLConnection, new A5(i5, flag2, h5, text19), file3, new i(i5, h5, v0, 23));
                                    if (file2.exists()) {
                                        file2.delete();
                                    }
                                    file3.renameTo(file2);
                                    if (!flag2) {
                                        break L102;
                                    }
                                    file4 = i5.d(file2, h5.a);
                                    if (file4 != null) {
                                        break L101;
                                    }
                                    file2.delete();
                                    Y0.b(v0);
                                    h5.y = false;
                                    h5.A = null;
                                    i5.c.run();
                                    String text22 = h5.m;
                                    if (text22 != null) {
                                        text19 = text22;
                                    }
                                    they4 = new y4(thew4, h5, text19, 1);
                                    j43 = thew4.a;
                                } else {
                                    httpURLConnection.disconnect();
                                    Y0.b(v0);
                                    h5.y = false;
                                    h5.A = null;
                                    i5.c.run();
                                    if (flag2) {
                                        String text23 = h5.m;
                                        if (text23 != null) {
                                            text19 = text23;
                                        }
                                    }
                                    they4 = new y4(thew4, h5, text19, 1);
                                    j43 = thew4.a;
                                }
                                j43.P5(they4);
                                return;
                            } catch (Throwable caught) {
                                e7 = caught;
                                break L7;
                            }
                        }
                        file2 = file4;
                    }
                    try {
                        PackageInfo packageArchiveInfo = i5.a.getPackageManager().getPackageArchiveInfo(file2.getAbsolutePath(), 0);
                        if (packageArchiveInfo != null) {
                            String text24 = packageArchiveInfo.packageName;
                            if (text24 != null && !text24.isEmpty()) {
                                String text25 = packageArchiveInfo.packageName;
                                v0.e = text25;
                                h5.c = text25;
                            }
                        }
                    } catch (Throwable caught) {
                    }
                    try {
                        h5.z = 100;
                        h5.y = false;
                        h5.A = "Installing\u2026";
                        v0.f = h5.E;
                        Y0.f(v0, file2);
                        i5.c.run();
                        thew4.a.P5(new i(thew4, file2, h5, 17));
                        return;
                    } catch (Throwable caught) {
                        e7 = caught;
                    }
                }
                h5.y = false;
                h5.A = null;
                h5.z = 0;
                i5.c.run();
                if (v0.n) {
                    return;
                }
                Y0.d(v0, String.valueOf(e7.getMessage()));
                thew4.a.P5(new y4(thew4, h5, "Download failed", 0));
                break;
            }
        }
    }
}
