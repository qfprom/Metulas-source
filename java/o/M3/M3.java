package o;

import android.content.SharedPreferences;
import android.os.Process;
import android.util.Log;
import java.util.ArrayList;
import java.util.Calendar;

// Decompiled from o/M3. Names are the obfuscated ones.
// Runnable for menu clicks without a value. Job 2 is the shell thread.
public final class M3 implements Runnable {
    public final int a;
    public final J4 b;

    // Keeps the values for run().
    public M3(J4 shell, int n) {
        this.a = n;
        this.b = shell;
    }

    // Runs job a.
    public final void run() {
        int n2;
        int n4;
        switch (this.a) {
            case 0: {
                this.b.g5.c();
                return;
            }
            case 1: {
                J4 shell29 = this.b;
                shell29.j8 = false;
                shell29.R4(shell29.N3);
                return;
            }
            case 2: { // shell thread: tasks, pointer input, frame
                J4 shell = this.b;
                Process.setThreadPriority(-4);
                float[][] inputs = new float[shell.N4.length][5];
                ArrayList tasks = new ArrayList();
                while (shell.T4) {
                    float delta;
                    int inputCount;
                    synchronized (shell.L4) {
                        while (shell.T4 && shell.M4 <= 0.0f && shell.P4.isEmpty() && shell.O4 == 0) {
                            try {
                                shell.L4.wait(250L);
                            } catch (InterruptedException stop) {
                                return;
                            }
                        }
                        delta = shell.M4;
                        shell.M4 = 0.0f;
                        tasks.addAll(shell.P4);
                        shell.P4.clear();
                        inputCount = shell.O4;
                        for (int i = 0; i < inputCount; i++) {
                            System.arraycopy(shell.N4[i], 0, inputs[i], 0, 5);
                        }
                        shell.O4 = 0;
                    }
                    try {
                        int taskCount = tasks.size();
                        for (int i = 0; i < taskCount; i++) {
                            Runnable task = (Runnable) tasks.get(i);
                            try {
                                task.run();
                            } catch (Throwable error) {
                                Log.e("Metulas", "shell-post", error);
                            }
                        }
                        tasks.clear();
                        for (int i = 0; i < inputCount; i++) {
                            float[] input = inputs[i];
                            int result = shell.o6.h((int) input[0], input[1], input[2], input[3] > 0.5f, input[4]);
                            if (result != 0) {
                                shell.Q4.accumulateAndGet(result, new s3());
                            }
                        }
                        if (delta > 0.0f) {
                            shell.R4 = shell.J3(delta);
                            shell.S4 = shell.b7();
                        }
                    } catch (Throwable error) {
                        tasks.clear();
                        Log.e("Metulas", "shell", error);
                    }
                }
                return;
            }
            case 3: {
                J4 shell27 = this.b;
                shell27.z9 = null;
                shell27.r9 = false;
                shell27.h2 = 0.0f;
                shell27.Y0.g("sv_select.ogg");
                shell27.R4(shell27.N3);
                return;
            }
            case 4: {
                J4 shell26 = this.b;
                shell26.r9 = !shell26.r9;
                shell26.Y0.g("sv_select.ogg");
                shell26.R4(shell26.N3);
                return;
            }
            case 5: {
                J4 shell25 = this.b;
                shell25.r9 = false;
                shell25.R4(shell25.N3);
                return;
            }
            case 6: {
                J4 shell24 = this.b;
                shell24.Y0.g("sv_select.ogg");
                shell24.W = 0;
                shell24.p5(D4.c);
                return;
            }
            case 7: {
                J4 shell23 = this.b;
                shell23.Y0.g("sv_select.ogg");
                shell23.W = 1;
                shell23.p5(D4.c);
                return;
            }
            case 8: {
                J4 shell22 = this.b;
                shell22.P5 = 0;
                shell22.R4(shell22.N3);
                return;
            }
            case 9: {
                J4 shell21 = this.b;
                shell21.R5 = true;
                shell21.Y0.g("sv_select.ogg");
                shell21.R4(shell21.N3);
                return;
            }
            case 10: {
                J4 shell20 = this.b;
                shell20.R4(2);
                shell20.R4(5);
                return;
            }
            case 11: {
                J4 shell19 = this.b;
                int n8 = shell19.V5;
                if (n8 >= 12) {
                    shell19.V5 = n8 - 12;
                }
                shell19.Y0.g("sv_select.ogg");
                shell19.R4(shell19.N3);
                return;
            }
            case 12: {
                J4 shell18 = this.b;
                int n7 = shell18.V5;
                if (n7 < 12) {
                    shell18.V5 = n7 + 12;
                }
                shell18.Y0.g("sv_select.ogg");
                shell18.R4(shell18.N3);
                return;
            }
            case 13: {
                J4 shell17 = this.b;
                Calendar calendar2 = Calendar.getInstance(shell17.l3());
                calendar2.setTime(shell17.j3());
                calendar2.set(1, shell17.S5);
                calendar2.set(2, shell17.T5);
                calendar2.set(5, Math.max(1, Math.min(calendar2.getActualMaximum(5), shell17.U5)));
                long time2 = calendar2.getTimeInMillis() - System.currentTimeMillis();
                SharedPreferences.Editor editor2 = shell17.a1.edit().putBoolean("auto_time", false);
                editor2.putLong("manual_time_offset_ms", time2).apply();
                shell17.P5 = 0;
                shell17.Y0.g("sv_select.ogg");
                shell17.R4(1);
                shell17.R4(shell17.N3);
                shell17.A0();
                return;
            }
            case 14: {
                J4 shell16 = this.b;
                Calendar calendar = Calendar.getInstance(shell16.l3());
                calendar.setTime(shell16.j3());
                calendar.set(11, (((shell16.V5 % 24) + 24) % 24));
                calendar.set(12, (((shell16.W5 % 60) + 60) % 60));
                calendar.set(13, 0);
                long time = calendar.getTimeInMillis() - System.currentTimeMillis();
                SharedPreferences.Editor editor = shell16.a1.edit().putBoolean("auto_time", false);
                editor.putLong("manual_time_offset_ms", time).apply();
                shell16.P5 = 0;
                shell16.Y0.g("sv_select.ogg");
                shell16.R4(1);
                shell16.R4(shell16.N3);
                shell16.A0();
                return;
            }
            case 15: {
                J4 shell15 = this.b;
                shell15.P5 = 0;
                shell15.Y0.g("sfx_back.ogg");
                shell15.R4(shell15.N3);
                return;
            }
            case 16: {
                J4 shell14 = this.b;
                boolean flag = shell14.Q5;
                shell14.Q5 = !flag;
                if (!flag) {
                    shell14.X5 = Math.max(1970, Math.min((shell14.S5 - 3), 2020));
                }
                shell14.Y0.g("sv_select.ogg");
                shell14.R4(shell14.N3);
                return;
            }
            case 17: {
                J4 shell13 = this.b;
                shell13.Q5 = false;
                shell13.Y0.g("sv_select.ogg");
                shell13.R4(shell13.N3);
                return;
            }
            case 18: {
                J4 shell12 = this.b;
                shell12.X5 = Math.max(1970, (shell12.X5 - 4));
                shell12.Y0.g("sv_select.ogg");
                shell12.R4(shell12.N3);
                return;
            }
            case 19: {
                J4 shell11 = this.b;
                shell11.X5 = Math.min(2092, (shell11.X5 + 4));
                shell11.Y0.g("sv_select.ogg");
                shell11.R4(shell11.N3);
                return;
            }
            case 20: {
                J4 shell10 = this.b;
                int n6 = shell10.T5 - 1;
                shell10.T5 = n6;
                if (n6 < 0) {
                    shell10.T5 = 11;
                    shell10.S5 = Math.max(1970, (shell10.S5 - 1));
                }
                shell10.Y0.g("sv_select.ogg");
                shell10.R4(shell10.N3);
                return;
            }
            case 21: {
                J4 shell9 = this.b;
                int n5 = shell9.T5 + 1;
                shell9.T5 = n5;
                if (n5 > 11) {
                    shell9.T5 = 0;
                    shell9.S5 = Math.min(2099, (shell9.S5 + 1));
                }
                shell9.Y0.g("sv_select.ogg");
                shell9.R4(shell9.N3);
                return;
            }
            case 22: {
                J4 shell8 = this.b;
                shell8.R5 = false;
                shell8.Y0.g("sv_select.ogg");
                shell8.R4(shell8.N3);
                return;
            }
            case 23: {
                J4 shell7 = this.b;
                shell7.Z1 = (shell7.Z1 + 1) % 2;
                shell7.Y0.g("sv_select.ogg");
                shell7.R4(shell7.N3);
                return;
            }
            case 24: {
                J4 shell6 = this.b;
                shell6.O8 = 0;
                shell6.v5("file_search", shell6.Q8);
                return;
            }
            case 25: {
                J4 shell5 = this.b;
                shell5.P8 = !shell5.P8;
                shell5.O8 = 0;
                shell5.R4(shell5.N3);
                return;
            }
            case 26: {
                J4 shell4 = this.b;
                shell4.U3.c();
                shell4.b9.clear();
                shell4.O8 = 0;
                shell4.Y0.g("sv_select.ogg");
                shell4.R4(shell4.N3);
                return;
            }
            case 27: {
                J4 shell3 = this.b;
                int n3 = shell3.O8;
                n4 = 2;
                if (n3 == 2) {
                    n4 = 0;
                }
                shell3.O8 = n4;
                shell3.S8 = null;
                shell3.Y0.g("sv_select.ogg");
                shell3.R4(shell3.N3);
                return;
            }
            case 28: {
                J4 shell2 = this.b;
                int n = shell2.O8;
                n2 = 1;
                if (n == 1) {
                    n2 = 0;
                }
                shell2.O8 = n2;
                shell2.S8 = null;
                shell2.Y0.g("sv_select.ogg");
                shell2.R4(shell2.N3);
                return;
            }
            default: { // 29
                J4 shell = this.b;
                shell.u = 2;
                shell.l2 = 0.0f;
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
        }
    }
}
