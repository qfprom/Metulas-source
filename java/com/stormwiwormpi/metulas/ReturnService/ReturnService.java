package com.stormwiwormpi.metulas;

import android.app.AppOpsManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

// Runs while another app is in front: brings this app back when the other app closes or when the Meta/Menu
// button is pressed there. Threads: M2 job 0 = watches the app, 1 = reads the log.
// Small files in the files folder pass states between processes: in_game, stop_watch, app_closed,
// main_closing (process id), shim_active (package with the menu inside the game).
public class ReturnService extends Service {
    public static final /* synthetic */ int l = 0;
    public volatile String a;      // watched package
    public volatile boolean b;     // react to the Meta button
    public volatile boolean c;     // the app is a VR app
    public volatile boolean d;     // watching an app that was resumed
    public volatile long e;        // start time
    public volatile int f;         // number of the watch, changes with every new app
    public volatile long g;
    public volatile boolean h;     // log thread runs
    public Thread i;
    public Thread j;
    public volatile boolean k;     // already returning

    // Sets the start values.
    public ReturnService() {
        this.b = true;
        this.c = true;
        this.d = false;
        this.e = 0L;
        this.f = 0;
        this.g = 0L;
        this.h = false;
    }

    // True if the user allowed usage access. Suggested name: hasUsageAccess.
    public static boolean b(Context context) {
        try {
            AppOpsManager manager = (AppOpsManager) context.getSystemService("appops");
            int mode = manager.unsafeCheckOpNoThrow("android:get_usage_stats", android.os.Process.myUid(), context.getPackageName());
            if (mode == 3) {
                return context.checkSelfPermission("android.permission.PACKAGE_USAGE_STATS") == 0;
            }
            return mode == 0;
        } catch (Exception e) {
            return false;
        }
    }

    // True if a window is the system menu (not a question, a keyboard or the Guardian). Suggested name: isSystemMenu.
    public static boolean d(String pkg, String window) {
        if (pkg == null) {
            return false;
        }
        if (window == null) {
            window = "";
        }
        if (window.contains("Guardian") || window.contains("Dialog") || window.contains("Permission")
                || window.contains("Keyboard") || window.contains("IME") || window.contains("Avatar")
                || window.contains("PackageInstaller") || window.contains("Integrity") || window.contains("Restore")
                || window.contains("Unofficial") || window.contains("Prompt") || window.contains("Alert")) {
            return false;
        }
        if (pkg.equals("com.oculus.panelapp.library") || pkg.equals("com.oculus.panelapp.anytimeui")
                || pkg.equals("com.oculus.panelapp.kiosk") || pkg.equals("com.oculus.panelapp.settings")
                || pkg.equals("com.oculus.panelapp.bar") || pkg.equals("com.oculus.panelapp.displaybar")
                || pkg.equals("com.oculus.panelapp.bloom") || pkg.equals("com.oculus.panelapp.universalmenu")
                || pkg.equals("com.oculus.panelapp.navigator") || pkg.equals("com.oculus.panelapp.quicksettings")
                || pkg.equals("com.oculus.panelapp.dock") || pkg.startsWith("com.oculus.panelapp.")
                || pkg.startsWith("com.meta.horizon.panelapp.") || pkg.startsWith("com.meta.panelapp.")
                || pkg.equals("com.oculus.systemux") || pkg.equals("com.meta.systemux")) {
            return true;
        }
        return pkg.equals("com.oculus.vrshell") && !window.endsWith("HomeActivity");
    }

    // Writes the package of the running app to "in_game". Suggested name: writeInGame.
    public static void e(Context context, String pkg) {
        try (FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), "in_game"))) {
            out.write(pkg.getBytes());
        } catch (Exception ignored) {
        }
    }

    // Ends the watch: writes "1" to "stop_watch" and stops the service. Suggested name: stopWatching.
    public static void f(Context context) {
        try {
            try (FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), "stop_watch"))) {
                out.write(49);
            }
            context.stopService(new Intent(context, ReturnService.class));
        } catch (Exception ignored) {
        }
    }

    // True once after an app closed. Suggested name: takeAppClosed.
    public static boolean g(Context context) {
        File file = new File(context.getFilesDir(), "app_closed");
        return file.exists() && file.delete();
    }

    // Reads and deletes "in_game"; null if it is missing or empty. Suggested name: takeInGame.
    public static String h(Context context) {
        File file = new File(context.getFilesDir(), "in_game");
        if (!file.exists()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
            String line = reader.readLine();
            return line == null || line.trim().isEmpty() ? null : line.trim();
        } catch (Exception e) {
            return null;
        } finally {
            file.delete();
        }
    }

    // Opens this app again. If the old process is still closing ("main_closing" holds its id) it waits up to
    // 3 seconds for its end and opens then; otherwise it opens after 350 ms and looks for 2.5 seconds more.
    // Suggested name: reopenMetulas.
    public final void a() throws InterruptedException {
        File closing = new File(getFilesDir(), "main_closing");
        long start = System.currentTimeMillis();
        long opened = 0L;
        while (System.currentTimeMillis() - start < 6000L) {
            long now = System.currentTimeMillis();
            int process = -1;
            if (closing.exists()) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(closing)))) {
                    process = Integer.parseInt(reader.readLine().trim());
                } catch (Exception e) {
                    process = -1;
                }
            }
            if (process > 0) {
                while (new File(a.f("/proc/", process)).exists() // class o/a, not the field a
                        && System.currentTimeMillis() - now < 3000L) {
                    Thread.sleep(16L);
                }
                closing.delete();
                Log.w("Metulas", "return: old Metulas closed after " + (System.currentTimeMillis() - start) + " ms");
                try {
                    new File(getFilesDir(), "app_closed").createNewFile();
                } catch (Exception ignored) {
                }
                try {
                    startActivity(new Intent(this, MainActivity.class).addFlags(0x30030000));
                } catch (Exception ignored) {
                }
                return;
            }
            if (opened == 0L && now - start > 350L) {
                try {
                    new File(getFilesDir(), "app_closed").createNewFile();
                } catch (Exception ignored) {
                }
                try {
                    startActivity(new Intent(this, MainActivity.class).addFlags(0x30030000));
                } catch (Exception ignored) {
                }
                opened = now;
            }
            if (opened != 0L && now - opened > 2500L) {
                return;
            }
            Thread.sleep(20L);
        }
    }

    // True if "shim_active" names this package: the game has the menu inside itself. Suggested name: hasMenuInside.
    public final boolean c(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return false;
        }
        File file = new File(getFilesDir(), "shim_active");
        if (!file.isFile()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
            String line = reader.readLine();
            return line != null && pkg.equals(line.trim());
        } catch (Exception e) {
            return false;
        }
    }

    // The Meta/Menu button was pressed in an app: opens this app over it, unless the game shows its own menu
    // (also assumed in the first 15 seconds if V1.a says the game is prepared). Suggested name: onMenuButton.
    public final void i(String pkg, String reason) {
        if (pkg == null || this.k) {
            return;
        }
        if (c(pkg) || (V1.a(this, pkg) && System.currentTimeMillis() - this.e < 15000L)) {
            Log.w("Metulas", "return: Meta/Menu (" + reason + ") in " + pkg + " handled by in-game 3D shim");
            return;
        }
        Log.w("Metulas", "return: Meta/Menu (" + reason + ") in " + pkg + ", opening Metulas (passthrough)");
        e(this, pkg);
        try {
            Intent intent = new Intent(this, MainActivity.class).addFlags(0x30030000);
            intent.putExtra("metulas_in_game", pkg);
            startActivity(intent);
        } catch (Exception ignored) {
        }
    }

    // No binding.
    @Override
    public final IBinder onBind(Intent intent) {
        return null;
    }

    // Ends the log thread.
    @Override
    public final void onDestroy() {
        this.h = false;
        super.onDestroy();
    }

    // BRING_FRONT opens this app at once. Otherwise starts the watch of "pkg" with the flags meta, vr and resume.
    // Notification 44 in the channel metulas_return, icon 0x7F020000.
    @Override
    public final int onStartCommand(Intent intent, int flags, int startId) {
        try {
            NotificationManager manager = (NotificationManager) getSystemService("notification");
            if (manager != null) {
                manager.createNotificationChannel(new NotificationChannel("metulas_return", "Return to Metulas", 1));
            }
            Notification notification = new Notification.Builder(this, "metulas_return").setSmallIcon(0x7F020000)
                    .setContentTitle("Metulas").setContentText("Metulas opens again when your app closes")
                    .setOngoing(true).build();
            if (Build.VERSION.SDK_INT >= 30) {
                startForeground(44, notification, 1);
            } else {
                startForeground(44, notification);
            }
        } catch (Throwable e) {
            stopSelf();
            return 2;
        }
        if (intent != null && "com.stormwiwormpi.metulas.BRING_FRONT".equals(intent.getAction())) {
            String game = intent.getStringExtra("pkg");
            if (game != null && !game.isEmpty()) {
                e(this, game);
            }
            try {
                Intent open = new Intent(this, MainActivity.class).addFlags(0x30030000);
                if (game != null) {
                    open.putExtra("metulas_in_game", game);
                }
                startActivity(open);
            } catch (Exception ignored) {
            }
            if (this.a == null) {
                stopForeground(true);
                stopSelf();
            }
            return 2;
        }
        String pkg = intent == null ? null : intent.getStringExtra("pkg");
        if (pkg == null) {
            stopForeground(true);
            stopSelf();
            return 2;
        }
        new File(getFilesDir(), "stop_watch").delete();
        this.a = pkg;
        this.b = intent.getBooleanExtra("meta", true);
        this.c = intent.getBooleanExtra("vr", true);
        this.d = intent.getBooleanExtra("resume", false);
        this.e = System.currentTimeMillis();
        this.f = this.f + 1;
        Log.w("Metulas", "return: watching " + pkg + (this.d ? " (resumed)" : "") + (b(this) ? "" : " (no usage access)"));
        if (this.i == null || !this.i.isAlive()) {
            this.i = new Thread(new M2(this, 0), "metulas-return");
            this.i.start();
        }
        if (!this.h && (this.j == null || !this.j.isAlive())) {
            this.h = true;
            this.j = new Thread(new M2(this, 1), "metulas-return-log");
            this.j.setDaemon(true);
            this.j.start();
        }
        return 2;
    }
}
