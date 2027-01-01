package o;

import com.stormwiwormpi.metulas.MainActivity;
import java.util.function.Consumer;

/**
 * Value changes of the phone settings. Suggested name: PhoneSettingChange. a=which setting, b=settings page.
 */
public final class t2 implements Consumer {
    public final int a;
    public final J2 b;

    // Stores the captured values.
    public t2(J2 page, int which) {
        this.a = which;
        this.b = page;
    }

    // 0-5: sliders (gyro 0.4-2.2, scale 0.35-1, scale 0.65-1.3, 52-76, 0-0.35, -0.15-0.15); other: switches. Each value goes to MainActivity and is applied.
    // Suggested name: accept.
    public final void accept(Object value) {
        switch (this.a) {
            case 0: {
                J2 page = this.b;
                page.getClass();
                float f = (float) Math.round(((Float) value).floatValue() * 18.0f) * 0.1f + 0.4f;
                page.a.H = f;
                MainActivity.nativeSetPhoneGyroSens(f);
                return;
            }
            case 1: {
                J2 oJ22 = this.b;
                oJ22.getClass();
                oJ22.B = ((Float) value).floatValue() * 0.65f + 0.35f;
                return;
            }
            case 2: {
                J2 oJ23 = this.b;
                oJ23.getClass();
                float f2 = ((Float) value).floatValue() * 0.65f + 0.65f;
                MainActivity mainActivity = oJ23.a;
                mainActivity.D = f2;
                mainActivity.k();
                return;
            }
            case 3: {
                J2 oJ24 = this.b;
                oJ24.getClass();
                float f3 = (float) Math.round(((Float) value).floatValue() * 24.0f) + 52.0f;
                MainActivity mainActivity2 = oJ24.a;
                mainActivity2.A = f3;
                mainActivity2.k();
                return;
            }
            case 4: {
                J2 oJ25 = this.b;
                oJ25.getClass();
                float f4 = ((Float) value).floatValue() * 0.35f;
                MainActivity mainActivity3 = oJ25.a;
                mainActivity3.B = f4;
                mainActivity3.C = f4 * 0.3f;
                mainActivity3.k();
                return;
            }
            case 5: {
                J2 oJ26 = this.b;
                oJ26.getClass();
                float f5 = (float) Math.round(((Float) value).floatValue() * 30.0f - 15.0f) * 0.01f;
                MainActivity mainActivity4 = oJ26.a;
                mainActivity4.E = f5;
                mainActivity4.k();
                return;
            }
            case 6: {
                J2 oJ27 = this.b;
                MainActivity mainActivity5 = oJ27.a;
                mainActivity5.t = ((Boolean) value).booleanValue();
                oJ27.a.p();
                return;
            }
            case 7: {
                J2 oJ28 = this.b;
                MainActivity mainActivity6 = oJ28.a;
                mainActivity6.v = ((Boolean) value).booleanValue();
                oJ28.a.p();
                return;
            }
            case 8: {
                J2 oJ29 = this.b;
                MainActivity mainActivity7 = oJ29.a;
                mainActivity7.y = ((Boolean) value).booleanValue();
                oJ29.a.p();
                return;
            }
            case 9: {
                J2 oJ210 = this.b;
                MainActivity mainActivity8 = oJ210.a;
                mainActivity8.s = ((Boolean) value).booleanValue();
                oJ210.a.p();
                return;
            }
            case 10: {
                J2 oJ211 = this.b;
                MainActivity mainActivity9 = oJ211.a;
                mainActivity9.u = ((Boolean) value).booleanValue();
                oJ211.a.p();
                return;
            }
            case 11: {
                J2 oJ212 = this.b;
                Boolean boolean_ = (Boolean) value;
                MainActivity mainActivity10 = oJ212.a;
                mainActivity10.x = boolean_.booleanValue();
                oJ212.a.p();
                if (boolean_.booleanValue()) {
                    return;
                }
                MainActivity mainActivity11 = oJ212.a;
                if (mainActivity11.I) {
                    return;
                }
                mainActivity11.backButton();
                return;
            }
            default: {
                J2 oJ213 = this.b;
                MainActivity mainActivity12 = oJ213.a;
                mainActivity12.w = ((Boolean) value).booleanValue();
                oJ213.a.p();
                return;
            }
        }
    }
}
