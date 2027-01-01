package o;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import com.stormwiwormpi.metulas.MainActivity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

// Shared lambda class: 30 shell actions without a value, chosen by field a. Suggested name: ShellAction.
public final class V3 implements Runnable {
    public final int a;
    public final J4 b;

    // Stores the values.
    public V3(J4 shell, int n) {
        this.a = n;
        this.b = shell;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.E0();
                String str = this.b.h8;
                int n = this.b.i8;
                this.b.p3();
                ArrayList arrayList = this.b.Y7;
                V4 sounds = this.b.Y0;
                String str3;
                if (arrayList.size() < 4) {
                    String str2 = str == null ? "" : str.trim();
                    if (str2.isEmpty()) {
                        sounds.g("ui_select_neg_m.ogg");
                        str3 = "Enter a name for the new account";
                    } else {
                        String replaceAll = str2.toLowerCase(Locale.US).replaceAll("[^a-z0-9._-]", "");
                        if (replaceAll.length() < 3) {
                            sounds.g("ui_select_neg_m.ogg");
                            this.b.U6("Username must be at least 3 characters");
                            return;
                        }
                        int size = arrayList.size();
                        int n2 = 0;
                        block1: {
                            while (n2 < size) {
                                Object obj = arrayList.get(n2);
                                n2++;
                                A4 account = (A4) obj;
                                String str4 = account.c;
                                if (str4 != null && str4.equalsIgnoreCase(replaceAll)) {
                                    break block1;
                                }
                                String str5 = account.b;
                                if (str5 != null && str5.equalsIgnoreCase(str2)) {
                                    break block1;
                                }
                            }
                            g0 og0 = new g0(this.b, replaceAll, str2, Math.max(0, Math.min(31, n)));
                            T4 social = this.b.d1;
                            if (social == null) {
                                og0.run();
                                return;
                            }
                            V oV = new V(this.b, replaceAll, og0);
                            String replaceFirst = replaceAll.trim().replaceFirst("^@", "");
                            if (replaceFirst.length() < 3) {
                                oV.a("Username must be at least 3 characters", false);
                                return;
                            }
                            String str7;
                            if (replaceFirst.length() <= 20) {
                                if (replaceFirst.matches("[A-Za-z0-9._-]+")) {
                                    Locale locale = Locale.ROOT;
                                    String lowerCase = replaceFirst.toLowerCase(locale);
                                    if (lowerCase.equals(social.P().toLowerCase(locale)) || social.m.containsKey(lowerCase) || social.n.containsKey(T4.D0(lowerCase))) {
                                        oV.a("Username @" + replaceFirst + " is already taken", false);
                                        return;
                                    }
                                    Iterator iterator = social.f.values().iterator();
                                    block2: {
                                        while (iterator.hasNext()) {
                                            R4 next = (R4) iterator.next();
                                            if (!next.c()) {
                                                String str6 = next.b;
                                                if (str6 != null && str6.toLowerCase(Locale.ROOT).equals(lowerCase)) {
                                                    break block2;
                                                }
                                            }
                                        }
                                        new Thread(new q(social, lowerCase, oV, replaceFirst, 11), "metulas-check-user").start();
                                        return;
                                    }
                                    str7 = "Username @" + replaceFirst + " is already taken";
                                } else {
                                    str7 = "Only letters, numbers, . _ - allowed";
                                }
                            } else {
                                str7 = "Username must be 20 characters or fewer";
                            }
                            oV.a(str7, false);
                            return;
                        }
                        sounds.g("ui_select_neg_m.ogg");
                        str3 = "Username @" + replaceAll + " is already taken";
                    }
                } else {
                    sounds.g("ui_select_neg_m.ogg");
                    str3 = "Maximum of 4 accounts on this headset";
                }
                this.b.U6(str3);
                return;
            }
            case 1: {
                this.b.Y0.g("sv_select.ogg");
                this.b.u = 1;
                this.b.p5(D4.c);
                return;
            }
            case 2: {
                this.b.getClass();
                this.b.P5(new O3(this.b, 7));
                return;
            }
            case 3: {
                this.b.getClass();
                this.b.P5(new O3(this.b, 7));
                return;
            }
            case 4: {
                int n3 = 2;
                if (this.b.h9 == 2) {
                    n3 = 0;
                }
                this.b.h9 = n3;
                this.b.Y0.g("sv_select.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 5: {
                boolean flag = this.b.j9;
                this.b.j9 = !flag;
                this.b.r6(this.b.N3, flag ? this.b.i9 : 1.65f);
                this.b.R4(this.b.N3);
                return;
            }
            case 6: {
                int n4 = 1;
                if (this.b.h9 == 1) {
                    n4 = 0;
                }
                this.b.h9 = n4;
                this.b.R4(this.b.N3);
                return;
            }
            case 7: {
                int n5 = this.b.F;
                if (n5 <= 0) {
                    return;
                }
                this.b.F = n5 - 1;
                this.b.H2 = 0.0f;
                this.b.Y0.g("sfx_scroll.ogg");
                this.b.R4(this.b.N3);
                return;
            }
            case 8: {
                Activity activity = this.b.X0;
                try {
                    Intent addFlags = new Intent(activity, MainActivity.class).addFlags(0x30030000);
                    String str8 = this.b.U2;
                    if (str8 != null) {
                        addFlags.putExtra("metulas_in_game", str8);
                    }
                    activity.startActivity(addFlags);
                    activity.overridePendingTransition(0, 0);
                    return;
                } catch (Exception ex) {
                    Log.w("Metulas", "start: ".concat(String.valueOf(ex)));
                    return;
                }
            }
            case 9: {
                this.b.E7 = null;
                this.b.v5("people_chat", null);
                return;
            }
            case 10: {
                this.b.y7("chat");
                return;
            }
            case 11: {
                this.b.E7 = null;
                this.b.R4(this.b.N3);
                return;
            }
            case 12: {
                this.b.k7 = false;
                this.b.R4(this.b.N3);
                return;
            }
            case 13: {
                this.b.l7 ^= true;
                this.b.k7 = false;
                this.b.m7 = false;
                this.b.E7 = null;
                this.b.R4(this.b.N3);
                return;
            }
            case 14: {
                int n6 = J4.X6(this.b.N3);
                int[] ints = J4.L9;
                int n7;
                int n8;
                if (n6 == 0) {
                    n7 = ints[0];
                    n8 = ints[1];
                } else {
                    if (n6 != 2) {
                        return;
                    }
                    n7 = ints[2];
                    n8 = ints[0];
                }
                this.b.K7(n7, n8);
                return;
            }
            case 15: {
                this.b.m7 = false;
                this.b.R4(this.b.N3);
                return;
            }
            case 16: {
                this.b.l7 = false;
                this.b.R4(this.b.N3);
                return;
            }
            case 17: {
                this.b.l7 = false;
                this.b.e7 = true;
                this.b.R4(this.b.N3);
                return;
            }
            case 18: {
                this.b.l7 = true;
                this.b.R4(this.b.N3);
                return;
            }
            case 19: {
                this.b.k7 ^= true;
                this.b.E7 = null;
                this.b.m7 = false;
                this.b.R4(this.b.N3);
                return;
            }
            case 20: {
                int n9 = J4.X6(this.b.N3);
                int[] ints2 = J4.L9;
                int n10;
                int n11;
                if (n9 == 0) {
                    n10 = ints2[0];
                    n11 = ints2[2];
                } else {
                    if (n9 != 1) {
                        return;
                    }
                    n10 = ints2[1];
                    n11 = ints2[0];
                }
                this.b.K7(n10, n11);
                return;
            }
            case 21: {
                L2 oL2 = this.b.h5;
                Activity activity2 = this.b.X0;
                oL2.getClass();
                try {
                    activity2.unregisterReceiver(oL2.m);
                } catch (Throwable ignored) {
                }
                MediaPlayer mediaPlayer = oL2.j;
                if (mediaPlayer == null) {
                    return;
                }
                mediaPlayer.release();
                oL2.j = null;
                return;
            }
            case 22: {
                M1 oM1 = this.b.X3;
                if (oM1 != null) {
                    U1 oU1 = oM1.a;
                    oU1.f(new F1(oM1, 1));
                    oU1.d();
                }
                this.b.X3 = null;
                return;
            }
            case 23: {
                v5 ov5 = this.b.d0;
                if (ov5 == null) {
                    return;
                }
                ov5.e = true;
                if (v5.P == ov5) {
                    v5.P = null;
                }
                ov5.h = false;
                J4.b6(ov5.c.d.d);
                ov5.a.runOnUiThread(new m5(ov5, 2));
                return;
            }
            case 24: {
                SpeechRecognizer speechRecognizer = this.b.Z6;
                if (speechRecognizer != null) {
                    speechRecognizer.destroy();
                }
                this.b.Z6 = null;
                return;
            }
            case 25: {
                TextToSpeech textToSpeech = this.b.G5;
                if (textToSpeech != null) {
                    textToSpeech.stop();
                    this.b.G5.shutdown();
                }
                this.b.G5 = null;
                return;
            }
            case 26: {
                J4.b6(this.b.r7);
                return;
            }
            case 27: {
                J4.b6(this.b.k9);
                return;
            }
            case 28: {
                this.b.F0(true);
                return;
            }
            default: {
                if (this.b.l4 != null) {
                    this.b.l4.a();
                }
                this.b.l4 = null;
                return;
            }
        }
    }
}
