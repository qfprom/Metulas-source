package o;

import android.content.SharedPreferences;
import android.os.Process;
import android.os.SystemClock;
import android.util.Base64;
import java.io.File;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONObject;

// Shared lambda class: 0 = frame loop that sends the menu to a running game, other = log in with the encrypted account backup. Suggested name: GameLinkOrLoginAction.
// The class name is o.a2; the folder has the suffix .1 because Windows ignores the letter case.
public final class a2 implements Runnable {
    public final int a;
    public final Object b;
    public final Object c;
    public final Object d;
    public final Serializable e;
    public final Serializable f;
    public final Serializable g;

    // Stores the values of the lambda.
    public a2(Object obj, Object obj2, Object obj3, Serializable serializable, Serializable serializable2, Serializable serializable3, int n) {
        this.a = n;
        this.b = obj;
        this.c = obj2;
        this.d = obj3;
        this.e = serializable;
        this.f = serializable2;
        this.g = serializable3;
    }

    // Loop that sends the menu panels and state to a running game (o.d2), about every 8 ms when the menu
    // is open. Suggested name: runGameMenuLoop.
    // Rewritten by hand: the smali splits one try block into many parts. The state is set at the same points.
    private final void a() {
        boolean[] running = (boolean[]) this.b;
        Socket socket = (Socket) this.c;
        int[] sentPanels = (int[]) this.d;
        int[] lastQ0 = (int[]) this.e;
        int[] lastTheme = (int[]) this.f;
        int[][] panelBuffers = (int[][]) this.g;
        Process.setThreadPriority(-4);
        long lastTick = SystemClock.uptimeMillis();
        byte[] lastPcState = new byte[0];
        byte[] sendBuffer = new byte[J4.I9[2] * J4.J9[2] * 4 + 9];
        int[] work = new int[16];
        int lastVisible = -1;
        long lastStateTime = 0L;
        while (running[0] && d2.b && !socket.isClosed()) {
            try {
                J4 shell = J4.Z9;
                if (shell == null) {
                    Thread.sleep(16L);
                    continue;
                }
                long now = SystemClock.uptimeMillis();
                boolean menuOpen = d2.e;
                boolean animating = shell.Q3 != 0;
                int visible = shell.R0();
                float seconds = (float) (now - lastTick) * 0.001f;
                lastTick = now;
                if (menuOpen || animating) {
                    shell.n6(Math.max(0.004f, Math.min(0.05f, seconds)), 0.0f);
                }
                v5 ov5 = shell.B7();
                if (ov5 == null) {
                    d2.n = 0L;
                } else {
                    if (d2.n == 0L) {
                        d2.a(shell);
                    }
                    if (menuOpen) {
                        d2.o = now + 600L;
                    }
                    byte[] data = now < d2.o ? ov5.h(d2.g) : null;
                    if (data != null) {
                        d2.r(30, data);
                    }
                }
                if (d2.p != 0L) {
                    byte[] pcState = d2.i();
                    if (!Arrays.equals(pcState, lastPcState)) {
                        lastPcState = pcState;
                        d2.r(33, pcState);
                    }
                }
                if (menuOpen && (visible & 3) != 0 && (ov5 != null || d2.u >= 0) && now - d2.x >= 80L && d2.w.compareAndSet(0, 1)) {
                    d2.x = now;
                    d2.l(3, new Z1(1), shell);
                }
                if (shell.E4.getAndSet(false)) {
                    d2.r(17, new byte[0]);
                }
                if (!menuOpen) {
                    if (visible != lastVisible || now - lastStateTime >= 160L) {
                        lastVisible = visible;
                        lastStateTime = now;
                        d2.t(shell, false);
                    }
                    Thread.sleep(animating ? 16L : 30L);
                    continue;
                }
                boolean sendAll = d2.g;
                if (sendAll) {
                    d2.g = false;
                    for (int i = 0; i < 8; i++) {
                        sentPanels[i] = 0;
                    }
                }
                int q0 = shell.Q0();
                if (q0 != lastQ0[0]) {
                    d2.p(shell.X0, q0);
                    lastQ0[0] = q0;
                }
                int theme = shell.B4() ? 0 : shell.r;
                if (theme != lastTheme[0]) {
                    lastTheme[0] = theme;
                    sendAll = true;
                }
                if (sendAll || visible != lastVisible || now - lastStateTime >= 14L) {
                    lastVisible = visible;
                    lastStateTime = now;
                    d2.t(shell, true);
                }
                sendBuffer = d2.m(shell, panelBuffers, sentPanels, sendBuffer, work, sendAll);
                long rest = 8L - (SystemClock.uptimeMillis() - now);
                if (rest > 0L) {
                    Thread.sleep(rest);
                }
                continue;
            } catch (InterruptedException ignored) {
                return;
            } catch (Throwable ignored) {
            }
            try {
                Thread.sleep(16L);
            } catch (InterruptedException ignored) {
                return;
            }
        }
    }

    // 0 = game menu loop. Other = log in: waits for the server, gets the encrypted backup of the account,
    // decrypts it with a key from the password and stores profile, friends, blocks and chats. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.a();
                return;
            }
            default: {
                T4 social = (T4) this.b;
                String str = (String) this.c;
                p3 op3 = (p3) this.d;
                String str2 = (String) this.e;
                String str3 = (String) this.f;
                String str4 = (String) this.g;
                social.getClass();
                int n = 0;
                String str13;
                block1: {
                    block2: {
                        block3: {
                            while (n < 22) {
                                try {
                                    P1 mqtt = social.D0;
                                    if (mqtt != null && mqtt.c()) {
                                        break;
                                    }
                                    try {
                                        Thread.sleep(150L);
                                        n++;
                                    } catch (InterruptedException ignored) {
                                        break;
                                    }
                                } catch (Throwable ignored) {
                                    break block2;
                                }
                            }
                            try {
                                P1 mqtt2 = social.D0;
                                if (mqtt2 != null && mqtt2.c() && !social.n.containsKey(str)) {
                                    mqtt2.f("metulas/v7/vault/" + str);
                                    long time = System.currentTimeMillis() + 1800L;
                                    Object obj = social.o;
                                    synchronized (obj) {
                                        while (!social.n.containsKey(str)) {
                                            long time2 = time - System.currentTimeMillis();
                                            if (time2 <= 0L) {
                                                break;
                                            }
                                            try {
                                                social.o.wait(time2);
                                            } catch (InterruptedException ignored) {
                                                break;
                                            }
                                        }
                                    }
                                }
                                String str5 = (String) social.n.get(str);
                                String str12;
                                if (str5 != null && !str5.isEmpty()) {
                                    JSONObject jSONObject = new JSONObject(str5);
                                    byte[] decode = Base64.decode(jSONObject.getString("s"), 0);
                                    byte[] decode2 = Base64.decode(jSONObject.getString("iv"), 0);
                                    byte[] decode3 = Base64.decode(jSONObject.getString("ct"), 0);
                                    byte[] bytes = T4.m(str3, str4, decode);
                                    Cipher instance = Cipher.getInstance("AES/GCM/NoPadding");
                                    instance.init(2, new SecretKeySpec(bytes, "AES"), new GCMParameterSpec(128, decode2));
                                    String str6 = "metulas-v7:" + str3;
                                    Charset charset = StandardCharsets.UTF_8;
                                    instance.updateAAD(str6.getBytes(charset));
                                    JSONObject jSONObject2 = new JSONObject(new String(instance.doFinal(decode3), charset));
                                    String trim = jSONObject2.optString("uid", "").trim();
                                    String trim2 = jSONObject2.optString("u", str2).trim();
                                    if (!trim.isEmpty() && !trim2.isEmpty()) {
                                        synchronized (social) {
                                            if (social.M || social.q != null || social.s != null) {
                                                social.p();
                                            }
                                            String str7 = social.d;
                                            if (mqtt2 != null && mqtt2.c() && str7 != null && !str7.equals(trim)) {
                                                mqtt2.g("metulas/v5/inbox/" + str7);
                                            }
                                            String str8 = social.e;
                                            String str9 = str8.isEmpty() ? "social_uid" : "social_uid" + str8;
                                            social.d = trim;
                                            social.b.edit().putString(str9, trim).putString("profile_name", trim2).putBoolean("guest_mode", false).putString("display_name", jSONObject2.optString("dn", trim2)).putString("profile_bio", jSONObject2.optString("bio", "")).putInt("av_id", Math.max(0, Math.min(31, jSONObject2.optInt("avId", 0)))).putInt("avatar", jSONObject2.optInt("col", -1)).putString("av_cfg_blob", jSONObject2.optString("avCfg", "")).putBoolean("show_home_mirror", jSONObject2.optBoolean("mir", false)).putInt("env", jSONObject2.optInt("env", 1)).putInt("theme", jSONObject2.optInt("theme", 0)).putString(str8.isEmpty() ? "history" : "history" + str8, jSONObject2.optString("hist", "")).putString(str8.isEmpty() ? "pinned" : "pinned" + str8, jSONObject2.optString("pin", "")).apply();
                                            SharedPreferences.Editor edit = social.b.edit();
                                            T4.e(edit, jSONObject2.optString("avCfg", ""));
                                            edit.apply();
                                            String optString = jSONObject2.optString("pfp", "");
                                            File file = new File(social.a.getFilesDir(), "profile.png");
                                            SharedPreferences.Editor putBoolean;
                                            if (optString.isEmpty()) {
                                                if (file.exists()) {
                                                    file.delete();
                                                }
                                                putBoolean = social.b.edit().putBoolean("use_default_pfp", jSONObject2.optInt("col", -1) < 0);
                                            } else {
                                                byte[] decode4 = Base64.decode(optString, 0);
                                                FileOutputStream fileOutputStream = new FileOutputStream(file);
                                                try {
                                                    fileOutputStream.write(decode4);
                                                } catch (Throwable ex) {
                                                    try {
                                                        fileOutputStream.close();
                                                    } catch (Throwable ex2) {
                                                        ex.addSuppressed(ex2);
                                                    }
                                                    throw ex;
                                                }
                                                fileOutputStream.close();
                                                putBoolean = social.b.edit().putBoolean("use_default_pfp", false);
                                            }
                                            putBoolean.apply();
                                            Iterator iterator = social.f.values().iterator();
                                            while (iterator.hasNext()) {
                                                R4 next = (R4) iterator.next();
                                                next.i = false;
                                                next.j = false;
                                                next.k = false;
                                            }
                                            JSONArray optJSONArray = jSONObject2.optJSONArray("friends");
                                            if (optJSONArray != null) {
                                                for (int i = 0; i < optJSONArray.length(); i++) {
                                                    JSONObject optJSONObject = optJSONArray.optJSONObject(i);
                                                    if (optJSONObject != null) {
                                                        String optString2 = optJSONObject.optString("uid");
                                                        String optString3 = optJSONObject.optString("u");
                                                        if (!optString2.isEmpty() && !optString3.isEmpty() && !trim.equals(optString2)) {
                                                            R4 friend = (R4) social.f.get(optString2);
                                                            if (friend == null) {
                                                                friend = new R4();
                                                                friend.a = optString2;
                                                                social.f.put(optString2, friend);
                                                            }
                                                            friend.b = optString3;
                                                            friend.c = optJSONObject.optString("ip", "");
                                                            friend.f = optJSONObject.optInt("av", 0);
                                                            friend.i = optJSONObject.optBoolean("f", false);
                                                            friend.j = optJSONObject.optBoolean("in", false);
                                                            friend.k = optJSONObject.optBoolean("out", false);
                                                            social.m.put(optString3.toLowerCase(Locale.ROOT), optString2);
                                                        }
                                                    }
                                                }
                                            }
                                            social.k.clear();
                                            social.l.clear();
                                            JSONArray optJSONArray2 = jSONObject2.optJSONArray("blocked");
                                            if (optJSONArray2 != null) {
                                                for (int i2 = 0; i2 < optJSONArray2.length(); i2++) {
                                                    JSONObject optJSONObject2 = optJSONArray2.optJSONObject(i2);
                                                    if (optJSONObject2 != null) {
                                                        String optString4 = optJSONObject2.optString("uid");
                                                        if (!optString4.isEmpty()) {
                                                            social.k.add(optString4);
                                                            social.l.put(optString4, optJSONObject2.optString("name", optString4));
                                                        }
                                                    }
                                                }
                                            }
                                            social.i.clear();
                                            JSONArray optJSONArray3 = jSONObject2.optJSONArray("muted");
                                            if (optJSONArray3 != null) {
                                                for (int i3 = 0; i3 < optJSONArray3.length(); i3++) {
                                                    String optString5 = optJSONArray3.optString(i3, "");
                                                    if (!optString5.isEmpty()) {
                                                        social.i.add(optString5);
                                                    }
                                                }
                                            }
                                            social.b.edit().putStringSet("social_muted_threads" + str8, new HashSet(social.i)).apply();
                                            social.g.clear();
                                            JSONObject optJSONObject3 = jSONObject2.optJSONObject("chats");
                                            if (optJSONObject3 != null) {
                                                Iterator keys = optJSONObject3.keys();
                                                while (keys.hasNext()) {
                                                    String next2 = (String) keys.next();
                                                    JSONArray optJSONArray4 = optJSONObject3.optJSONArray(next2);
                                                    if (optJSONArray4 != null) {
                                                        List synchronizedList = Collections.synchronizedList(new ArrayList());
                                                        for (int j = 0; j < optJSONArray4.length(); j++) {
                                                            JSONObject optJSONObject4 = optJSONArray4.optJSONObject(j);
                                                            if (optJSONObject4 != null) {
                                                                synchronizedList.add(new Q4(optJSONObject4.optString("id", ""), optJSONObject4.optBoolean("me"), optJSONObject4.optString("t"), optJSONObject4.optLong("ts"), optJSONObject4.optString("rx", ""), optJSONObject4.optBoolean("un", false)));
                                                            }
                                                        }
                                                        social.g.put(next2, synchronizedList);
                                                    }
                                                }
                                            }
                                            social.p = bytes;
                                            social.v0(bytes, decode);
                                            social.f0();
                                            social.d0();
                                            social.m.put(trim2.toLowerCase(Locale.ROOT), trim);
                                            if (mqtt2 != null && mqtt2.c()) {
                                                String str10 = social.d;
                                                mqtt2.f("metulas/v5/inbox/" + str10);
                                                social.U();
                                                social.T();
                                                String str11 = social.d;
                                                mqtt2.d("metulas/v5/ping", "WHO|" + str11, false);
                                            }
                                            social.i();
                                            social.c.g();
                                        }
                                        op3.d("Welcome back, @" + trim2 + "!", true);
                                        return;
                                    }
                                    str12 = "Backup data is invalid";
                                } else {
                                    str12 = "No backed-up account found for @" + str2;
                                }
                                op3.d(str12, false);
                                return;
                            } catch (AEADBadTagException ignored) {
                            } catch (Throwable ignored) {
                                break block2;
                            }
                        }
                        str13 = "Incorrect password";
                        break block1;
                    }
                    str13 = "Couldn't log in \u2014 check connection";
                }
                op3.d(str13, false);
                return;
            }
        }
    }
}
