package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.stormwiwormpi.metulas.PartyService;
import java.io.File;

/**
 * Click actions and small jobs of the main menu. Suggested name: MenuActionB. a=action number, b=menu.
 */
public final class q3 implements Runnable {
    public final int a;
    public final J4 b;

    // Stores the captured values.
    public q3(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Runs action a. 0-3, 9-24: pages and the keyboard; 5: loads the pictures and sound flags of all homes; 8, 28: microphone; 25: second page of the v57
    // dock; 26: volume mute; default: resets the view. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.y7("search");
                return;
            case 1:
                this.b.p5(D4.i);
                return;
            case 2: {
                J4 menu = this.b;
                menu.p5(D4.n);
                menu.a7 = 0;
                menu.R4(menu.N3);
                return;
            }
            case 3:
                this.b.p5(D4.l);
                return;
            case 4:
                J4.c(this.b);
                return;
            case 5: {
                J4 menu9 = this.b;
                menu9.getClass();
                int i = 0;
                int i2 = 0;
                try {
                    while (true) {
                        boolean flag = true;
                        if (i2 >= menu9.s3()) {
                            break;
                        }
                        File file = menu9.S7(i2);
                        Bitmap[] bmpArr = menu9.Z4;
                        bmpArr[i2] = file.exists() ? BitmapFactory.decodeFile(file.getPath()) : null;
                        menu9.a5[i2] = false;
                        String[] strArr = J4.ca;
                        if (i2 >= 12) {
                            boolean[] flagArr = menu9.c5;
                            if ((new File(menu9.e0(i2))).length() <= 0L) {
                                flag = false;
                            }
                            flagArr[i2] = flag;
                        } else {
                            boolean[] flagArr2 = menu9.c5;
                            flagArr2[i2] = z5.t(menu9.X0, "env/" + strArr[i2] + "/ambient.ogg");
                        }
                        i2++;
                    }
                    menu9.b5 = true;
                } catch (Throwable th) {
                    menu9.f5 = false;
                    throw th;
                }
                menu9.f5 = false;
                int[] iArr = J4.L9;
                while (i < 3) {
                    menu9.R4(iArr[i]);
                    i++;
                }
                return;
            }
            case 6: {
                J4 menu4 = this.b;
                menu4.X = 0;
                menu4.Y0.g("sv_select.ogg");
                menu4.R4(menu4.N3);
                return;
            }
            case 7: {
                J4 menu7 = this.b;
                menu7.Y0.g("sv_select.ogg");
                menu7.v5("people_chat", null);
                menu7.R4(menu7.N3);
                return;
            }
            case 8: {
                J4 menu3 = this.b;
                boolean flag2 = !menu3.f7;
                menu3.f7 = flag2;
                menu3.M6(flag2);
                T4 oT4 = menu3.d1;
                if (oT4 != null) {
                    oT4.N = menu3.f7;
                    PartyService.g(oT4.a);
                }
                menu3.Y0.g("sv_select.ogg");
                menu3.R4(menu3.N3);
                return;
            }
            case 9: {
                J4 menu5 = this.b;
                menu5.Y0.g("ui_disappear2");
                menu5.o3();
                return;
            }
            case 10: {
                J4 menu6 = this.b;
                menu6.b8 = true;
                menu6.Y0.g("sv_select.ogg");
                menu6.p5(D4.f);
                return;
            }
            case 11: {
                J4 menu2 = this.b;
                menu2.getClass();
                menu2.P5(new H3(menu2, 2));
                return;
            }
            case 12: {
                J4 menu8 = this.b;
                menu8.b8 = false;
                menu8.Y0.g("sv_select.ogg");
                menu8.p5(D4.f);
                return;
            }
            case 13:
                this.b.v5("settings", null);
                return;
            case 14: {
                J4 menu18 = this.b;
                if (menu18.D3) {
                    menu18.E0();
                    return;
                }
                menu18.v5("url", null);
                return;
            }
            case 15: {
                J4 menu13 = this.b;
                menu13.getClass();
                menu13.P5(new x3(menu13, 7));
                return;
            }
            case 16: {
                J4 menu21 = this.b;
                menu21.T = -1;
                menu21.Z7(D4.k);
                return;
            }
            case 17: {
                J4 menu15 = this.b;
                menu15.T = -1;
                menu15.Z7(D4.a);
                return;
            }
            case 18:
                this.b.Z7(D4.n);
                return;
            case 19: {
                D4 oD4 = D4.c;
                J4 menu10 = this.b;
                if (menu10.E3(oD4) >= 0 && menu10.O != 6) {
                    menu10.Z7(oD4);
                    return;
                }
                menu10.O = 0;
                menu10.p5(oD4);
                return;
            }
            case 20: {
                J4 menu17 = this.b;
                menu17.O = 6;
                menu17.l2 = 0.0f;
                menu17.p5(D4.c);
                menu17.R4(1);
                menu17.R4(menu17.N3);
                return;
            }
            case 21: {
                J4 menu16 = this.b;
                menu16.V3.f();
                menu16.Z7(D4.o);
                return;
            }
            case 22: {
                D4 oD42 = D4.l;
                J4 menu12 = this.b;
                if (menu12.E3(oD42) >= 0) {
                    menu12.Z7(oD42);
                    return;
                }
                menu12.U = true;
                menu12.p5(oD42);
                return;
            }
            case 23:
                this.b.Z7(D4.g);
                return;
            case 24:
                J4.V(this.b);
                return;
            case 25: {
                J4 menu22 = this.b;
                menu22.Y0.g("v57_dock_click");
                menu22.Q = menu22.Q == 0 ? 1 : 0;
                menu22.R4(1);
                return;
            }
            case 26: {
                J4 menu14 = this.b;
                menu14.Q6(menu14.o8() < 0.02f ? 0.7f : 0.0f);
                menu14.Y0.g("sv_select.ogg");
                menu14.R4(1);
                return;
            }
            case 27: {
                J4 menu11 = this.b;
                if (!menu11.g7) {
                    return;
                }
                if (menu11.E3(D4.n) < 0) {
                    return;
                }
                menu11.R4(menu11.N3);
                return;
            }
            case 28: {
                J4 menu20 = this.b;
                boolean flag3 = menu20.f7 ^ true;
                menu20.f7 = flag3;
                T4 oT42 = menu20.d1;
                if (oT42 != null) {
                    oT42.N = flag3;
                    PartyService.g(oT42.a);
                }
                menu20.Y0.g("sv_select.ogg");
                menu20.R4(1);
                return;
            }
            default: {
                J4 menu19 = this.b;
                menu19.f6();
                menu19.U6("Reset View");
                return;
            }
        }
    }
}
