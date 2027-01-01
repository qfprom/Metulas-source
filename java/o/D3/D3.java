package o;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Intent;
import com.stormwiwormpi.metulas.HostActivity;
import com.stormwiwormpi.metulas.OverlayActivity;
import com.stormwiwormpi.metulas.PartyService;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

// Opens an app. Suggested name: LaunchAppTask.
public final class D3 implements Runnable {
    public final int a;
    public final J4 b;
    public final boolean c; // resume a running app
    public final s d; // app
    public final boolean e; // look for a running process
    public final boolean f; // passed to t.m

    // Constructor: stores the values.
    public D3(J4 shell, boolean resume, s app, boolean wasRunning, boolean allowInside, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = resume;
        this.d = app;
        this.e = wasRunning;
        this.f = allowInside;
    }

    // 0: hands over to case 1 on the main thread. 1: brings a running app to the front or starts it, and shows an error if that fails.
    public final void run() {
        switch (this.a) {
            case 0: { // post case 1
                J4 j4 = this.b;
                j4.getClass();
                j4.P5(new D3(j4, this.c, this.d, this.e, this.f, 1));
                break;
            }
            default: { // start the app
                boolean flag;
                J4 j42;
                boolean flag4;
                s thes;
                L112: {
                    j42 = this.b;
                    flag = this.c;
                    thes = this.d;
                    boolean flag2 = this.e;
                    boolean flag3 = this.f;
                    j42.j6 = false;
                    if (!flag) {
                        flag4 = j42.Z0.m(thes, flag3);
                    } else {
                        t thet = j42.Z0;
                        thet.getClass();
                        if (thes != null && !thes.h) {
                            Activity activity = thet.f;
                            if (f1.j(activity, thes)) {
                                if ((f1.m(activity) != 0 || f1.q(activity)) && thet.t((f1.q(activity) ? new Intent("com.stormwiwormpi.metulas.GAME").setClassName("com.stormwiwormpi.metulas.games32", HostActivity.class.getName()).addCategory("com.oculus.intent.category.VR") : new Intent("com.stormwiwormpi.metulas.GAME").setClass(activity, HostActivity.class).addCategory("com.oculus.intent.category.VR")).addFlags(0x30030000))) {
                                    flag4 = true;
                                    break L112;
                                }
                                if (!thet.m(thes, false)) {
                                    flag4 = false;
                                    break L112;
                                }
                                flag4 = true;
                                break L112;
                            }
                            L55: {
                                try {
                                    ActivityManager activity2 = (ActivityManager) activity.getSystemService("activity");
                                    if (activity2 == null) {
                                        break L55;
                                    }
                                    List runningTasks = activity2.getRunningTasks(30);
                                    if (runningTasks == null) {
                                        break L55;
                                    }
                                    Iterator iterator = runningTasks.iterator();
                                    ActivityManager.RunningTaskInfo runningTaskInfo;
                                    String text2;
                                    do {
                                        do {
                                            if (!iterator.hasNext()) {
                                                break L55;
                                            }
                                            runningTaskInfo = (ActivityManager.RunningTaskInfo) iterator.next();
                                        } while (runningTaskInfo.numActivities <= 0);
                                        ComponentName componentName = runningTaskInfo.topActivity;
                                        String text = componentName == null ? null : componentName.getPackageName();
                                        ComponentName componentName2 = runningTaskInfo.baseActivity;
                                        text2 = componentName2 == null ? null : componentName2.getPackageName();
                                        if (thes.a.equals(text)) {
                                            break;
                                        }
                                    } while (!thes.a.equals(text2));
                                    activity.runOnUiThread(new h(thet, activity2, runningTaskInfo.id, 0));
                                } catch (Throwable caught) {
                                    break L55;
                                }
                                flag4 = true;
                                break L112;
                            }
                            L95: {
                                if (flag2) {
                                    String text3 = thes.a;
                                    if (text3 != null && !text3.isEmpty()) {
                                        L86: {
                                            try {
                                                ActivityManager activity3 = (ActivityManager) activity.getSystemService("activity");
                                                if (activity3 == null) {
                                                    break L95;
                                                }
                                                List runningAppProcesses = activity3.getRunningAppProcesses();
                                                if (runningAppProcesses == null) {
                                                    break L95;
                                                }
                                                Iterator iterator2 = runningAppProcesses.iterator();
                                                while (iterator2.hasNext()) {
                                                    ActivityManager.RunningAppProcessInfo runningAppProcessInfo = (ActivityManager.RunningAppProcessInfo) iterator2.next();
                                                    if (text3.equals(runningAppProcessInfo.processName)) {
                                                        break L86;
                                                    }
                                                    String[] texts = runningAppProcessInfo.pkgList;
                                                    if (texts != null) {
                                                        int count = texts.length;
                                                        for (int i = 0; i < count; i++) {
                                                            if (text3.equals(texts[i])) {
                                                                break L86;
                                                            }
                                                        }
                                                    }
                                                }
                                            } catch (Throwable caught) {
                                                break L95;
                                            }
                                            break L95;
                                        }
                                        boolean[] array = new boolean[]{false};
                                        CountDownLatch countDownLatch = new CountDownLatch(1);
                                        activity.runOnUiThread(new i(thet, array, countDownLatch, 0));
                                        try {
                                            countDownLatch.await(150L, TimeUnit.MILLISECONDS);
                                        } catch (InterruptedException caught) {
                                        }
                                        if (array[0]) {
                                            flag4 = true;
                                            break L112;
                                        }
                                    }
                                }
                            }
                            if (!thes.h) {
                                Intent intent2;
                                L109: {
                                    Intent intent = (Intent) thet.i.get(thes.a);
                                    if (intent == null) {
                                        if (thes.d == null) {
                                            intent2 = activity.getPackageManager().getLaunchIntentForPackage(thes.a);
                                            if (intent2 != null) {
                                                break L109;
                                            }
                                            flag4 = false;
                                            break L112;
                                        }
                                        intent2 = new Intent("android.intent.action.MAIN").setComponent(thes.d);
                                        intent2.addCategory(thes.e ? "com.oculus.intent.category.VR" : "android.intent.category.LAUNCHER");
                                    } else {
                                        intent2 = new Intent(intent);
                                    }
                                }
                                intent2.setFlags(0x30010000);
                                flag4 = thet.t(intent2);
                                break L112;
                            }
                        }
                        flag4 = false;
                    }
                }
                if (!flag4) {
                    j42.i6 = false;
                    j42.e8(0L, 220L);
                    j42.j3 = false;
                    J4.aa = 0L;
                    j42.Y0.g("ui_select_neg_m.ogg");
                    j42.U6(thes.b + " couldn't be opened.");
                    return;
                }
                T4 t4 = j42.d1;
                if (t4 != null) {
                    t4.r0(thes.b);
                }
                PartyService.b(j42.X0);
                j42.i5(thes.a);
                j42.s8(thes.a, flag);
                OverlayActivity overlayActivity = j42.W2;
                if (overlayActivity != null) {
                    overlayActivity.a();
                }
                j42.b3.postDelayed(new z0(j42, 11), 900L);
                break;
            }
        }
    }
}
