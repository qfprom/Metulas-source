package o;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import com.stormwiwormpi.metulas.PhoneVr;
import com.stormwiwormpi.metulas.ReturnService;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import org.json.JSONArray;

// Decompiled from o/b2.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable with a text: keyboard keys, search, app end, speech, messages.
public final class b2 implements Runnable {
    public final int a;
    public final J4 b;
    public final String c;

    // Keeps the values for run().
    public b2(int n, String text, J4 shell) {
        this.a = n;
        this.b = shell;
        this.c = text;
    }

    // Runs job a with the text c.
    public final void run() {
        int n3 = 2;
        int n2 = 0;
        switch (this.a) {
            case 0: {
                J4 shell21 = this.b;
                String text22 = this.c;
                shell21.getClass();
                if (text22 != null && !text22.isEmpty()) {
                    shell21.v2 = text22;
                    shell21.k3 = text22;
                    shell21.j3 = true;
                    shell21.Y3 = false;
                    ReturnService.g(shell21.X0);
                }
                return;
            }
            case 1: {
                J4 shell20 = this.b;
                String text20 = this.c;
                shell20.G1 = true;
                shell20.I1 = true;
                shell20.i6 = false;
                shell20.e6 = 0L;
                if (text20 != null && !text20.isEmpty()) {
                    shell20.v2 = text20;
                    shell20.U2 = text20;
                    if (shell20.D3(text20) == null) {
                        shell20.Z0.q(2000L);
                    }
                    if (shell20.D3(text20) != null) {
                        shell20.z5();
                    } else {
                        shell20.p5(D4.k);
                    }
                } else {
                    String text21 = shell20.v2;
                    if (text21 != null && shell20.D3(text21) != null) {
                        shell20.U2 = shell20.v2;
                        shell20.z5();
                    }
                }
                shell20.Y0.g("ui_appear.ogg");
                int[] ints4 = J4.L9;
                while (n2 < 3) {
                    shell20.R4(ints4[n2]);
                    n2++;
                }
                shell20.R4(1);
                return;
            }
            case 2: {
                this.b.l0(this.c);
                return;
            }
            case 3: {
                this.b.E4(this.c);
                return;
            }
            case 4: { // read a text aloud
                J4 shell = this.b;
                String text = this.c;
                try {
                    if (shell.G5 == null) {
                        shell.G5 = new TextToSpeech(shell.X0.getApplicationContext(), new L3(shell, text));
                    } else if (shell.H5) {
                        float[] speeds = new float[]{0.78f, 1.0f, 1.35f};
                        shell.G5.setSpeechRate(speeds[Math.max(0, Math.min(2, shell.a1.getInt("sr_speed", 1)))]);
                        shell.G5.speak(text, 0, null, "sr");
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            case 5: {
                J4 shell18 = this.b;
                shell18.U6(this.c);
                shell18.R4(1);
                int[] ints3 = J4.L9;
                while (n2 < 3) {
                    shell18.R4(ints3[n2]);
                    n2++;
                }
                return;
            }
            case 6: { // search suggestions from Google
                J4 shell = this.b;
                String query = this.c;
                try {
                    Thread.sleep(110L);
                    if (!query.equals(shell.l9)) {
                        return;
                    }
                    HttpURLConnection connection = (HttpURLConnection) new URL("https://www.google.com/complete/search?client=chrome&q=" + URLEncoder.encode(query, "UTF-8")).openConnection();
                    connection.setConnectTimeout(3500);
                    connection.setReadTimeout(3500);
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                    if (connection.getResponseCode() != 200) {
                        return;
                    }
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    try (InputStream in = connection.getInputStream()) {
                        byte[] buffer = new byte[4096];
                        int count;
                        while ((count = in.read(buffer)) > 0) {
                            out.write(buffer, 0, count);
                        }
                    }
                    JSONArray answers = new JSONArray(out.toString("UTF-8")).optJSONArray(1);
                    ArrayList suggestions = new ArrayList();
                    if (answers != null) {
                        for (int i = 0; i < answers.length() && suggestions.size() < 6; i++) {
                            String suggestion = answers.optString(i, "").trim();
                            if (!suggestion.isEmpty() && !suggestion.equalsIgnoreCase(query)) {
                                suggestions.add(suggestion);
                            }
                        }
                    }
                    shell.n9.put(query.toLowerCase(Locale.ROOT), suggestions);
                    if (query.equals(shell.l9)) {
                        shell.m9 = suggestions;
                        shell.P5(new O3(shell, 7));
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            case 7: {
                J4 shell16 = this.b;
                shell16.Y0.g("sv_select.ogg");
                String text15 = this.c;
                if (!text15.isEmpty()) {
                    shell16.V3.E(text15);
                }
                shell16.v5("store_search", null);
                return;
            }
            case 8: {
                J4 shell15 = this.b;
                shell15.Y0.g("sv_select.ogg");
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("systemux://store")).setClassName("com.oculus.vrshell", "com.oculus.vrshell.MainActivity").putExtra("intent_data", "systemux://store").putExtra("uri", ("/item/" + this.c)).addFlags(0x10000000);
                J4.H5(20000L);
                shell15.u7(intent, "com.oculus.store", "The Meta Store isn\'t available on this device.");
                return;
            }
            case 9: {
                J4 shell14 = this.b;
                String text13 = this.c;
                s sObj = shell14.D3(text13);
                if (sObj != null) {
                    Activity activity = shell14.X0;
                    if (PhoneVr.c(activity)) {
                        shell14.Y0.g("ui_select_neg_m.ogg");
                        String text14 = sObj.b;
                        StringBuilder stringBuilder2 = new StringBuilder();
                        shell14.U6(stringBuilder2.append(text14).append(" closed itself. It probably only runs with a Meta account.").toString());
                    } else {
                        if (!"asks".equals(f1.w(activity, text13))) {
                            n3 = 3;
                        }
                        shell14.n0(sObj, n3);
                    }
                }
                return;
            }
            case 10: {
                J4 shell13 = this.b;
                shell13.U3.c();
                shell13.U6(this.c);
                shell13.R4(1);
                int[] ints2 = J4.L9;
                while (n2 < 3) {
                    shell13.R4(ints2[n2]);
                    n2++;
                }
                return;
            }
            case 11: {
                this.b.s8(this.c, false);
                return;
            }
            case 12: { // end an app
                J4 shell = this.b;
                String packageName = this.c;
                if (f1.t(shell.X0, packageName)) {
                    return;
                }
                boolean askBridge = true;
                for (int attempt = 0; attempt < 6; attempt++) {
                    Socket socket = (Socket) d2.l.get(packageName);
                    if (socket != null) {
                        try {
                            socket.getOutputStream().write(new byte[]{12, 0, 0, 0, 0}); // type 12, length 0: quit
                        } catch (Throwable ignored) {
                        }
                        askBridge = false;
                        break;
                    }
                    if (attempt > 1 && packageName.equals(d2.d)) {
                        break;
                    }
                    try {
                        Thread.sleep(300L);
                    } catch (InterruptedException stop) {
                        askBridge = false;
                        break;
                    }
                }
                if (askBridge && packageName.equals(d2.d)) {
                    d2.r(12, new byte[0]);
                }
                int[] delays = new int[]{600, 1800, 4500};
                for (int i = 0; i < 3; i++) {
                    try {
                        Thread.sleep((long) delays[i]);
                        ActivityManager manager = (ActivityManager) shell.X0.getSystemService("activity");
                        if (manager != null) {
                            manager.killBackgroundProcesses(packageName);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            case 13: {
                J4 shell11 = this.b;
                HashMap hashMap10 = shell11.S2;
                Float boxed10 = Float.valueOf(1.0f);
                String text11 = this.c;
                hashMap10.put(text11, boxed10);
                shell11.E4(" ");
                return;
            }
            case 14: {
                J4 shell10 = this.b;
                HashMap hashMap9 = shell10.S2;
                Float boxed9 = Float.valueOf(1.0f);
                String text10 = this.c;
                hashMap9.put(text10, boxed9);
                shell10.Y0.g("kb_layout.ogg");
                shell10.E0();
                return;
            }
            case 15: {
                J4 shell9 = this.b;
                HashMap hashMap8 = shell9.S2;
                Float boxed8 = Float.valueOf(1.0f);
                String text9 = this.c;
                hashMap8.put(text9, boxed8);
                shell9.E4("\u0008");
                return;
            }
            case 16: {
                J4 shell8 = this.b;
                HashMap hashMap7 = shell8.S2;
                Float boxed7 = Float.valueOf(1.0f);
                String text8 = this.c;
                hashMap7.put(text8, boxed7);
                shell8.E4("\n");
                return;
            }
            case 17: {
                J4 shell7 = this.b;
                HashMap hashMap6 = shell7.S2;
                Float boxed6 = Float.valueOf(1.0f);
                String text7 = this.c;
                hashMap6.put(text7, boxed6);
                shell7.T6();
                return;
            }
            case 18: {
                J4 shell6 = this.b;
                HashMap hashMap5 = shell6.S2;
                Float boxed5 = Float.valueOf(1.0f);
                String text6 = this.c;
                hashMap5.put(text6, boxed5);
                shell6.Y0.g("kb_layout.ogg");
                shell6.y7("keyboard");
                return;
            }
            case 19: {
                J4 shell5 = this.b;
                HashMap hashMap4 = shell5.S2;
                Float boxed4 = Float.valueOf(1.0f);
                String text5 = this.c;
                hashMap4.put(text5, boxed4);
                shell5.L6(1);
                return;
            }
            case 20: {
                J4 shell4 = this.b;
                HashMap hashMap3 = shell4.S2;
                Float boxed3 = Float.valueOf(1.0f);
                String text4 = this.c;
                hashMap3.put(text4, boxed3);
                shell4.L6(2);
                return;
            }
            case 21: {
                J4 shell3 = this.b;
                HashMap hashMap2 = shell3.S2;
                Float boxed2 = Float.valueOf(1.0f);
                String text3 = this.c;
                hashMap2.put(text3, boxed2);
                shell3.L6(0);
                return;
            }
            case 22: {
                J4 shell2 = this.b;
                HashMap hashMap = shell2.S2;
                Float boxed = Float.valueOf(1.0f);
                String text2 = this.c;
                hashMap.put(text2, boxed);
                shell2.L6(3);
                return;
            }
            default: { // 23
                J4 shell = this.b;
                shell.g0 = 1;
                String text = Uri.encode(this.c);
                StringBuilder stringBuilder = new StringBuilder("https://steamcommunity.com/search/groups/?text=");
                shell.s5(stringBuilder.append(text).toString());
                return;
            }
        }
    }
}
