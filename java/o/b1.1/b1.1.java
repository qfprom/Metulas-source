package o;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

// Decompiled from o/b1.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Runnable with a context: clean up games, start and run the motion sensor calibration.
public final class b1 implements Runnable {
    public final int a;
    public final Context b;

    // Keeps the values for run().
    public b1(Context context, int n) {
        this.a = n;
        this.b = context;
    }

    // 0: remove the lib folders of games that do not need them; 1: start job 2 in a thread; 2: measure for up to
    // 180 s and save motion_a.cal.
    public final void run() {
        int n7;
        switch (this.a) {
            case 0: {
                Context context3 = this.b;
                File[] files = new File(context3.getFilesDir(), "games").listFiles();
                if (files != null) {
                    int n8 = files.length;
                    n7 = 0;
                    while (n7 < n8) {
                        File file = files[n7];
                        if (f1.w(context3, file.getName()) != null || f1.v(context3, file.getName()) == 0L) {
                            f1.e(new File(file, "lib"));
                        }
                        n7++;
                    }
                }
                return;
            }
            case 1: {
                Context context2 = this.b;
                z5.F(context2, false);
                if (z5.d == 0) {
                    z5.d = 1;
                    Thread thread = new Thread(new b1(context2, 2), "metulas-motion");
                    thread.setPriority(1);
                    thread.start();
                }
                return;
            }
            default: { // 2
                Context context = this.b;
                double[] samples = new double[2560];
                boolean found = false;
                try {
                    for (int seconds = 0; seconds < 180 && !found; seconds++) {
                        if (z5.a != 0 || !z5.M(context)) {
                            break;
                        }
                        int count = MainActivity.nativeHeadPoses(samples);
                        float[] result = count <= 0 ? null : WindowLink.e(Arrays.copyOf(samples, count * 5));
                        if (result != null && result.length == 9) {
                            found = true;
                            Log.i("MetulasStill", String.format(Locale.US, "motion sensor: turn %.3f %.3f %.3f %.3f, at rest %.4f %.4f %.4f, %.1f %% off, %.0f ms later, after %d s", new Object[]{Float.valueOf(result[0]), Float.valueOf(result[1]), Float.valueOf(result[2]), Float.valueOf(result[3]), Float.valueOf(result[4]), Float.valueOf(result[5]), Float.valueOf(result[6]), Float.valueOf(result[7] * 100.0f), Float.valueOf(result[8] * 1000.0f), Integer.valueOf(seconds)}));
                            try (DataOutputStream out = new DataOutputStream(new FileOutputStream(new File(context.getFilesDir(), "motion_a.cal")))) {
                                for (float value : result) {
                                    out.writeFloat(value);
                                }
                            } catch (IOException failed) {
                                Log.w("MetulasStill", "can\'t keep it: " + String.valueOf(failed));
                            }
                        } else {
                            SystemClock.sleep(1000L);
                        }
                    }
                } finally {
                    MainActivity.nativeHeadPoses(null);
                    WindowLink.e(null);
                    z5.d = found ? 2 : 0;
                }
                return;
            }
        }
    }
}
