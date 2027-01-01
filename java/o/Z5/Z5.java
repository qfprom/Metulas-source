package o;

import android.util.Log;

/**
 * Texts of the "connect to this headset" window. Suggested name: PairingTask. a=step, b=window, c=text or pairing code.
 */
public final class Z5 implements Runnable {
    public final int a;
    public final f6 b;
    public final String c;

    // Stores the captured values.
    public Z5(f6 window, String text, int step) {
        this.a = step;
        this.b = window;
        this.c = text;
    }

    // 0: shows a message; 1: waits up to 5 s for the port, pairs with the code and starts the service; other: shows a toast. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                f6 window = this.b;
                if (window.d == null) {
                    return;
                }
                window.g.setLength(0);
                window.i();
                window.e.setText(this.c);
                return;
            }
            case 1: {
                f6 window2 = this.b;
                String code = this.c;
                window2.getClass();
                int n = 0;
                String error;
                try {
                    while (n < 25) {
                        if (window2.i >= 0) {
                            break;
                        }
                        try {
                            Thread.sleep(200L);
                        } catch (InterruptedException ignored) {
                        }
                        n++;
                    }
                    if (window2.i < 0) {
                        error = "Open \"Pair device with pairing code\" first and leave it open.";
                    } else {
                        d.r(window2.i, code, window2.e());
                        window2.b.edit().putBoolean("adb_paired", true).apply();
                        error = !window2.j(8000) ? "Paired, but Android did not start it. Turn Wireless debugging off and on, then try again." : null;
                    }
                } catch (Exception exception) {
                    Log.w("Metulas", "pairing", exception);
                    error = "That code did not work. Tap \"Pair device with pairing code\" again for a new one.";
                }
                window2.h = false;
                if (error == null) {
                    window2.a();
                    return;
                }
                window2.a.runOnUiThread(new Z5(window2, error, 0));
                window2.g();
                return;
            }
            default:
                this.b.a.a.U6(this.c);
                return;
        }
    }
}
