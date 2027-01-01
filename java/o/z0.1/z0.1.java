package o;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.NotifListener;
import com.stormwiwormpi.metulas.RestartActivity;
import java.util.ArrayList;
import java.util.Random;

// Collected lambdas of the menu o.J4. The smali folder is o/z0.1; the class is o.z0.
public final class z0 implements Runnable {
    public final int a; // synthetic: which lambda
    public final J4 b;  // synthetic

    public z0(J4 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        switch (this.a) {
            case 0:
                shell.g0 = 0;
                if (shell.D7()) { // D7: theme 6 (Steam) is shown
                    // LEFT OUT: Steam (shell.d0.e("window.__selectTab", 101))
                    return;
                }
                shell.s5(null);
                return;
            case 1: // W3.c(), then draws the windows
                if (shell.W3 != null) {
                    shell.W3.c();
                }
                redrawWindows(shell);
                return;
            case 2: { // opens the waiting entry Y6 once
                String waiting = shell.Y6; // field Y6
                shell.Y6 = null;
                if (waiting != null) {
                    shell.y7(waiting);
                }
                return;
            }
            case 3:
                shell.s0();
                return;
            case 4:
                shell.Y4();
                return;
            case 5: // menu in a game was closed
                shell.n5(d2.d, false);
                return;
            case 6: // ends the recording
                if (shell.c1 != null && shell.c1.s) { // field c1
                    shell.c1.g();
                    shell.R4(1);
                    redrawWindows(shell);
                }
                return;
            case 7:
                if (!shell.y5("android.settings.USAGE_ACCESS_SETTINGS")) {
                    shell.U6("Usage access isn't available on this headset.");
                }
                return;
            case 8:
                shell.w5();
                return;
            case 9:
                shell.q5();
                return;
            case 10: // leaves the party
                shell.e1 = null;
                NotifListener.i(shell.X0);
                shell.Y0.f(0.9f, "oculus_parties_hangup.ogg", false);
                if (shell.d1 != null) {
                    shell.d1.l();
                }
                shell.R4(1);
                shell.R4(shell.N3);
                return;
            case 11:
                if (shell.e5 && shell.i6) { // fields e5 and i6
                    shell.e8(0L, 260L); // method e8
                }
                return;
            case 12: { // avatar: undo
                ArrayList undo = shell.D8;
                if (undo.isEmpty()) {
                    return;
                }
                shell.E8.add(shell.O0());
                shell.i0((int[]) undo.remove(undo.size() - 1));
                shell.Y0.g("sfx_back.ogg");
                shell.R4(4);
                shell.R4(5);
                return;
            }
            case 13: { // avatar: redo
                ArrayList redo = shell.E8;
                if (redo.isEmpty()) {
                    return;
                }
                shell.D8.add(shell.O0());
                shell.i0((int[]) redo.remove(redo.size() - 1));
                shell.Y0.g("sfx_release_main.ogg");
                shell.R4(4);
                shell.R4(5);
                return;
            }
            case 14: { // avatar: random values, in the order of O0
                shell.getClass();
                Random random = new Random();
                int[] avatar = shell.O0();
                avatar[0] = random.nextInt(32);              // av_id
                avatar[1] = random.nextInt(J4.sa.length);    // av_skin_tone
                avatar[2] = random.nextInt(J4.ta.length);    // av_hair_color
                avatar[3] = random.nextInt(J4.ua.length);    // av_outfit_color
                avatar[4] = Math.round(J4.xa[random.nextInt(J4.xa.length)] * 100.0f); // av_scale
                avatar[5] = random.nextInt(J4.ya.length);    // av_face_shape
                avatar[6] = random.nextInt(J4.za.length);    // av_brow_shape
                avatar[7] = random.nextInt(J4.Aa.length);    // av_eye_shape
                avatar[8] = random.nextInt(J4.va.length);    // av_eye_color
                avatar[9] = random.nextInt(J4.Ca.length);    // av_nose_shape
                avatar[10] = random.nextInt(J4.Da.length);
                avatar[11] = random.nextInt(J4.Ba.length);
                avatar[12] = random.nextInt(3) == 0 ? random.nextInt(J4.Ea.length) : 0;
                avatar[13] = 0;
                avatar[14] = 0;
                shell.Z5(avatar);
                return;
            }
            case 15:
                shell.getClass();
                redrawWindows(shell);
                return;
            case 16:
                J4.m(shell);
                return;
            case 17:
                shell.getClass();
                redrawWindows(shell);
                return;
            case 18:
                shell.b3.postDelayed(new z0(shell, 27), 320L);
                return;
            case 19:
                shell.o8 = true;
                shell.Y0.g("sv_select.ogg");
                shell.R4(4);
                return;
            case 20: // starts J4.J4 again in 3 seconds
                shell.b3.removeCallbacks(shell.J4);
                shell.b3.postDelayed(shell.J4, 3000L);
                return;
            case 21:
                shell.y3(true);
                return;
            case 22:
                J4.P(shell);
                return;
            case 23:
                shell.o8 = false;
                shell.Y0.g("sv_select.ogg");
                shell.R4(4);
                return;
            case 24:
                shell.y3(false);
                return;
            case 25:
                if (!shell.G1) {
                    return;
                }
                if (shell.I1 && shell.N1 > 0.5f && shell.U2 != null) {
                    shell.h3 = shell.U2;
                    shell.i3 = SystemClock.uptimeMillis(); // field i3
                }
                shell.Y4();
                return;
            case 26:
                shell.b8();
                return;
            case 27:
                restart(shell);
                return;
            case 28: // dock: library window D4.c
                shell.u = 0;
                shell.w = false;
                if (shell.E3(D4.c) >= 0) {
                    shell.l2 = 0.0f;
                    shell.R4(J4.L9[shell.E3(D4.c)]);
                } else {
                    shell.p5(D4.c);
                }
                shell.Y0.g("v57_dock_click");
                shell.R4(1);
                return;
            default: // dock: window D4.f
                shell.Y0.g("v57_dock_click");
                shell.Z7(D4.f);
                return;
        }
    }

    // Not a method in the app (stands in cases 1, 6, 15 and 17): draws the three windows again.
    private static void redrawWindows(J4 shell) {
        for (int n = 0; n < 3; n++) {
            shell.R4(J4.L9[n]);
        }
    }

    // Not a method in the app: case 27. Saves the settings and starts the app again: with RestartActivity when the app
    // may not draw over others, otherwise (or on an error) with an alarm after 450 ms and the end of this process.
    private static void restart(J4 shell) {
        shell.a1.edit().commit();
        Activity activity = shell.X0;
        activity.getSharedPreferences("phone_hud", 0).edit().commit();
        if (!Settings.canDrawOverlays(activity)) {
            try {
                activity.startActivity(new Intent(activity, RestartActivity.class)
                        .putExtra("pid", Process.myPid()).addFlags(0x10010000 /* 268500992 */));
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            Intent intent = Intent.makeRestartActivityTask(new ComponentName(activity, MainActivity.class));
            intent.addFlags(268468224);
            PendingIntent later = PendingIntent.getActivity(activity, 9001, intent, 335544320);
            AlarmManager alarm = (AlarmManager) activity.getSystemService("alarm");
            if (alarm != null) {
                alarm.set(3, SystemClock.elapsedRealtime() + 450L, later);
            } else {
                activity.startActivity(intent);
            }
        } catch (Throwable ignored) {
        }
        try {
            activity.finishAndRemoveTask();
        } catch (Throwable ignored) {
        }
        Process.killProcess(Process.myPid());
        System.exit(0);
    }
}
