package o;

import com.stormwiwormpi.metulas.MainActivity;
import java.util.List;

// Two main activity tasks. Suggested name: MainActivityTask.
public final class C1 implements Runnable {
    public final int a;
    public final MainActivity b;
    public final String c;

    // Constructor: stores the values.
    public C1(MainActivity activity, String text, int kind) {
        this.a = kind;
        this.b = activity;
        this.c = text;
    }

    // 0: shows the lens setting as a toast. 1: runs a debug command such as "settings:2:1" or "video". Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: { // lens toast
                MainActivity mainActivity = this.b;
                float f = mainActivity.D;
                mainActivity.a.U6("VR Headset Optics: " + this.c + " (" + Math.round(f * 100.0f) + "% lens)");
                break;
            }
            default: { // debug command: name[:value][#...]
                String[] split;
                J4 j4;
                int n;
                D4 d4;
                L37: {
                    String text = this.c;
                    j4 = this.b.a;
                    j4.getClass();
                    split = text.split("#")[0].split(":", 2);
                    String text2 = split[0];
                    text2.getClass();
                    d4 = D4.i;
                    switch (text2.hashCode()) {
                        case 0xa4cdb991:
                            if (text2.equals("guardian")) {
                                n = 0;
                                break L37;
                            }
                            break;
                        case 0xbdd923b3:
                            if (text2.equals("launch")) {
                                n = 1;
                                break L37;
                            }
                            break;
                        case 0xc4e27444:
                            if (text2.equals("airlink")) {
                                n = 2;
                                break L37;
                            }
                            break;
                        case 0x05a5ddf8:
                            if (text2.equals("close")) {
                                n = 3;
                                break L37;
                            }
                            break;
                        case 0x05ceba77:
                            if (text2.equals("files")) {
                                n = 4;
                                break L37;
                            }
                            break;
                        case 0x066f25ed:
                            if (text2.equals("quick")) {
                                n = 5;
                                break L37;
                            }
                            break;
                        case 0x06b0147b:
                            if (text2.equals("video")) {
                                n = 6;
                                break L37;
                            }
                            break;
                        case 0x08ff2b28:
                            if (text2.equals("browser")) {
                                n = 7;
                                break L37;
                            }
                            break;
                        case 0x16e7264f:
                            if (text2.equals("guardian_setup")) {
                                n = 8;
                                break L37;
                            }
                            break;
                        case 0x1e0673e7:
                            if (text2.equals("keyboard")) {
                                n = 9;
                                break L37;
                            }
                            break;
                        case 0x5582bc23:
                            if (text2.equals("settings")) {
                                n = 10;
                                break L37;
                            }
                            break;
                    }
                    n = -1;
                }
                L70: {
                    D4 d42;
                    switch (n) {
                        case 0: // lens toast
                            d42 = D4.m;
                            break;
                        case 1: {
                            s thes = split.length <= 1 ? null : j4.D3(split[1]);
                            if (thes == null) {
                                break L70;
                            }
                            j4.F4(thes, false);
                            break L70;
                        }
                        case 2:
                            j4.G4();
                            break L70;
                        case 3:
                            j4.F0(true);
                            break L70;
                        case 4:
                            j4.L8 = 1;
                            j4.p5(d4);
                            break L70;
                        case 5:
                            d42 = D4.b;
                            break;
                        case 6: {
                            List list = j4.U3.b;
                            int i = 0;
                            L57: {
                                for (; i < list.size(); i++) {
                                    if (((E1) list.get(i)).b) {
                                        break L57;
                                    }
                                }
                                break L70;
                            }
                            j4.L8 = 1;
                            j4.p5(d4);
                            j4.X8 = list;
                            j4.P3 = i;
                            break L70;
                        }
                        case 7:
                            j4.s5(split.length <= 1 ? null : split[1]);
                            break L70;
                        case 8:
                            j4.H4();
                            break L70;
                        case 9:
                            j4.v5(split.length <= 1 ? "search" : split[1], null);
                            break L70;
                        case 10: {
                            String[] split2 = (split.length <= 1 ? "0:0" : split[1]).split(":");
                            j4.p5(D4.c);
                            j4.W1 = Integer.parseInt(split2[0]);
                            j4.X1 = split2.length <= 1 ? 0 : Integer.parseInt(split2[1]);
                            j4.l2 = 0.0f;
                            break L70;
                        }
                        default: // debug command: name[:value][#...]
                            break L70;
                    }
                    j4.p5(d42);
                }
                int[] ints = J4.L9;
                for (int i2 = 0; i2 < 3; i2++) {
                    j4.R4(ints[i2]);
                }
                j4.R4(1);
                j4.R4(3);
                break;
            }
        }
    }
}
