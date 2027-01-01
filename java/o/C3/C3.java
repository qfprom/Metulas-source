package o;

import android.graphics.BitmapFactory;
import java.io.ByteArrayInputStream;
import java.util.Locale;

// Click handlers that only need the shell, merged by R8. Suggested name: ShellClick.
// Callers: V2, W2, X2, F2 and G2 are the Home 1.0, Rift and Steam screens.
public final class C3 implements Runnable {
    public final int a;
    public final J4 b;

    // Constructor: stores the values.
    public C3(J4 shell, int kind) {
        this.a = kind;
        this.b = shell;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: { // close the party menu (J4.h2)
                J4 j4 = this.b;
                j4.h7 = false;
                j4.R4(j4.N3);
                break;
            }
            case 1:
                // LEFT OUT: Home 1.0 (store, J4.V2)
                break;
            case 2:
                // LEFT OUT: Home 1.0 (store, J4.V2)
                break;
            case 3: // store page back
                // LEFT OUT: Home 1.0 and Rift (store, J4.V2 and J4.W2)
                break;
            case 4:
                // LEFT OUT: Home 1.0 (store, J4.V2)
                break;
            case 5: // store page back or close
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 6:
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 7:
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 8: // redraw later on the main thread
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 9: { // load 32 avatar pictures avatars/thumb_NN.png
                J4 j410 = this.b;
                j410.getClass();
                int i = 0;
                Throwable e3;
                L57: {
                    for (; i < 32; i++) {
                        String formatValue;
                        try {
                            formatValue = String.format(Locale.US, "avatars/thumb_%02d.png", new Object[]{Integer.valueOf(i)});
                        } catch (Throwable caught) {
                            e3 = caught;
                            break L57;
                        }
                        try {
                            ByteArrayInputStream byteArrayInputStream = z5.H(j410.X0, formatValue);
                            try {
                                j410.w8[i] = BitmapFactory.decodeStream(byteArrayInputStream);
                            } catch (Throwable e) {
                                try {
                                    byteArrayInputStream.close();
                                } catch (Throwable e2) {
                                    e.addSuppressed(e2);
                                }
                                throw Rethrow.of(e);
                            }
                            byteArrayInputStream.close();
                        } catch (Throwable caught) {
                        }
                        if ((i & 3) == 3) {
                            try {
                                j410.P5(new M3(j410, 10));
                            } catch (Throwable caught) {
                                e3 = caught;
                                break L57;
                            }
                        }
                    }
                    try {
                        j410.y8 = true;
                        j410.P5(new M3(j410, 10));
                    } catch (Throwable caught) {
                        e3 = caught;
                        break L57;
                    }
                    j410.x8 = false;
                    return;
                }
                j410.x8 = false;
                throw Rethrow.of(e3);
            }
            case 10:
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 11:
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 12:
                // LEFT OUT: Steam (store, J4.X2)
                break;
            case 13: // exit Metulas (v57 settings J4.d7, also Rift and Steam)
                this.b.c1("exit");
                break;
            case 14:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 15:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 16:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 17:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 18:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 19:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 20:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 21:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 22:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 23:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 24:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 25: // open the Guardian setup of Meta (also v17, J4.H2)
                this.b.T3();
                break;
            case 26:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 27:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            case 28:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
            default:
                // LEFT OUT: Rift (settings, J4.F2)
                break;
        }
    }
}
