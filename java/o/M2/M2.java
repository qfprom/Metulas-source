package o;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import com.stormwiwormpi.metulas.ReturnService;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;

/**
 * Two threads of ReturnService that watch a running game: a = 0 reads the usage events of Android, other reads
 * the system log. They open the menu when the Meta button is pressed and bring Metulas back when the game ends.
 * Fields of ReturnService: a watched app, b menu wanted, c return wanted, d game runs inside Metulas, e start
 * time, f number of the start, g time of the last menu, h running, k HostActivity was seen.
 * Suggested name: GameWatcher.
 */
public final class M2 implements Runnable {
    public final int a;
    public final ReturnService b;

    // Keeps the service and the case number.
    public M2(ReturnService service, int which) {
        this.a = which;
        this.b = service;
    }

    // Runs the chosen thread.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                watchUsage(this.b);
                return;
            default:
                watchLog(this.b);
        }
    }

    // Other case (inline in the original): a short press (under 450 ms) of key 125 or 82 opens the menu.
    // Needs READ_LOGS; starts logcat again after one second when it ends.
    private static void watchLog(ReturnService service) {
        long pressed = 0L;
        while (service.h && service.a != null) {
            if (service.checkSelfPermission("android.permission.READ_LOGS") != 0) {
                return;
            }
            long now = System.currentTimeMillis();
            java.lang.Process logcat = null;
            try {
                logcat = new ProcessBuilder(new String[] {"logcat", "-v", "brief", "-T",
                    String.format(Locale.US, "%d.%03d",
                        new Object[] {Long.valueOf(now / 1000L), Long.valueOf(now % 1000L)}),
                    "-s", "SystemButtonHandler:V", "NavigatorController:V", "*:S"})
                    .redirectErrorStream(true).start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(logcat.getInputStream()));
                while (service.h && service.a != null) {
                    String line = reader.readLine();
                    if (line == null) {
                        break;
                    }
                    if (!service.b) {
                        continue;
                    }
                    if (line.contains("handleKeyEvent: 125 true") || line.contains("handleKeyEvent: 82 true")) {
                        pressed = SystemClock.uptimeMillis();
                    } else if (line.contains("handleKeyEvent: 125 false")
                            || line.contains("handleKeyEvent: 82 false")) {
                        long up = SystemClock.uptimeMillis();
                        if (up - pressed < 450L && up - service.g > 1500L && service.a != null
                                && System.currentTimeMillis() - service.e > (service.d ? 1100L : 500L)) {
                            service.g = up;
                            service.i(service.a, "log");
                        }
                    }
                }
            } catch (Exception e) {
                // starts again
            } finally {
                if (logcat != null) {
                    logcat.destroy();
                }
            }
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // True for the three Android apps that show permission and install windows (inline in the original).
    private static boolean isInstaller(String pkg) {
        return pkg.equals("com.android.permissioncontroller")
            || pkg.equals("com.google.android.permissioncontroller")
            || pkg.equals("com.android.packageinstaller");
    }

    // True if the game was in front longer than the first limit, or an inside game was started longer ago than
    // the second one (inline in the original).
    private static boolean settled(ReturnService service, boolean gameSeen, long gameSince, long now,
            long launched, long limit, long insideLimit) {
        return gameSeen && ((gameSince > 0L && now - gameSince > limit)
            || (service.d && now - launched > insideLimit));
    }

    // Case 0 (inline in the original): follows which app is in front, for 6 hours at most.
    private static void watchUsage(ReturnService service) {
        new File(service.getFilesDir(), "main_closing").delete();
        LinkedHashSet seen = new LinkedHashSet();   // events already used
        HashSet screens = new HashSet();            // system screens already logged
        UsageStatsManager usage = (UsageStatsManager) service.getSystemService("usagestats");
        PowerManager power = (PowerManager) service.getSystemService("power");
        String own = service.getPackageName();
        int number = -1;
        long started = System.currentTimeMillis();
        long from = started - 250L;
        String current = null;       // app in front
        boolean gameSeen = false;
        boolean paused = false;      // the app in front was paused
        boolean permOpen = false;    // a permission or install window is open
        long permGone = 0L;
        long permSince = 0L;
        long leftAt = 0L;            // the game was paused
        long gameSince = 0L;         // the game came to the front
        long overlayAt = 0L;         // the menu window was last opened
        long grace = 0L;             // the home screen counts only after this time
        try {
            while (service.a != null && System.currentTimeMillis() - started < 21600000L) {
                if (new File(service.getFilesDir(), "stop_watch").exists()) {
                    new File(service.getFilesDir(), "stop_watch").delete();
                    break;
                }
                long begin = System.currentTimeMillis();
                if (service.f != number) {
                    // Another game was started.
                    number = service.f;
                    service.k = false;
                    from = begin - 200L;
                    started = begin;
                    if (service.d) {
                        current = service.a;
                        gameSeen = true;
                        grace = begin + 2200L;
                    } else {
                        current = null;
                        gameSeen = false;
                        grace = begin + 1500L;
                    }
                    paused = false;
                    permOpen = false;
                    permGone = 0L;
                    leftAt = 0L;
                    gameSince = 0L;
                    overlayAt = 0L;
                }
                boolean readsLog = service.checkSelfPermission("android.permission.READ_LOGS") == 0;
                long wait = own.equals(current) && !paused ? 280L : readsLog ? 200L : 90L;
                Thread.sleep(wait);
                UsageEvents events = usage.queryEvents(from, System.currentTimeMillis() + 1000L);
                UsageEvents.Event event = new UsageEvents.Event();
                long launched = service.e;
                long now = System.currentTimeMillis();
                from = now - (wait + 450L);
                String reason = null;
                while (events != null && events.hasNextEvent()) {
                    events.getNextEvent(event);
                    int type = event.getEventType();
                    if (type != 1 && type != 2 && type != 23) {
                        continue;
                    }
                    String pkg = event.getPackageName();
                    String screen = event.getClassName() == null ? "" : event.getClassName();
                    if (type == 23 && !isInstaller(pkg)) {
                        continue;
                    }
                    if (!seen.add(event.getTimeStamp() + "|" + type + "|" + pkg + "|" + screen)) {
                        continue;
                    }
                    if (seen.size() > 500) {
                        seen.remove(seen.iterator().next());
                    }
                    boolean resumed = type == 1;
                    String watched = service.a;
                    if (watched == null) {
                        break;
                    }
                    boolean old = event.getTimeStamp() < launched - 120L;
                    if (pkg.equals(own) && screen.endsWith(".HostActivity")) {
                        // The window of a game that runs inside counts as the game.
                        if (old) {
                            continue;
                        }
                        service.k = true;
                        pkg = watched;
                    }
                    boolean installer = isInstaller(pkg);
                    if (installer && !resumed) {
                        permGone = now;
                    }
                    if (resumed) {
                        if (installer) {
                            permOpen = true;
                            permGone = 0L;
                            permSince = now;
                        } else if (pkg.equals(watched) || pkg.equals(own)) {
                            permOpen = false;
                        }
                    }
                    if (pkg.equals(watched)) {
                        if (resumed) {
                            if (!gameSeen) {
                                gameSince = now;
                            }
                            current = pkg;
                            overlayAt = 0L;
                            gameSeen = true;
                            paused = false;
                            leftAt = 0L;
                        } else if (pkg.equals(current) && !old) {
                            if (leftAt == 0L) {
                                leftAt = now;
                            }
                            paused = true;
                        }
                        continue;
                    }
                    if (pkg.equals(own)) {
                        if (screen.endsWith("OverlayActivity")) {
                            if (resumed) {
                                overlayAt = now;
                            } else {
                                current = watched;
                                paused = false;
                                leftAt = 0L;
                            }
                        } else if (resumed) {
                            if (!old && now - launched > (long) (service.d ? 1100 : 400)) {
                                current = pkg;
                                paused = false;
                                leftAt = 0L;
                            }
                        } else if (service.d && now - launched < 3500L) {
                            current = watched;
                            gameSeen = true;
                            paused = false;
                            leftAt = 0L;
                        } else if (pkg.equals(current)) {
                            paused = true;
                        }
                        continue;
                    }
                    if (!resumed) {
                        continue;
                    }
                    if (ReturnService.d(pkg, screen)) {
                        // The system menu opened.
                        if (old) {
                            continue;
                        }
                        long limit = service.d ? 900L : 2500L;
                        boolean ready = settled(service, gameSeen, gameSince, now, launched, limit, limit);
                        if (service.b && !permOpen && watched.equals(current) && !own.equals(current) && ready
                                && now - overlayAt > 1200L) {
                            reason = "menu";
                        }
                        continue;
                    }
                    if ((pkg.equals("com.oculus.vrshell") && screen.endsWith("HomeActivity"))
                            || pkg.equals("com.oculus.shellenv")) {
                        // The Meta home opened: the game or Metulas has ended.
                        if (old || now < grace) {
                            continue;
                        }
                        boolean ready = settled(service, gameSeen, gameSince, now, launched, 2500L, 1500L);
                        if (service.c && ready && watched.equals(current)) {
                            reason = "closed";
                        } else if (own.equals(current) && paused && now - launched > 2500L) {
                            reason = "metulas_quit";
                        }
                        continue;
                    }
                    if (!pkg.startsWith("com.oculus.") && !pkg.startsWith("com.meta.")
                            && !pkg.startsWith("com.android.") && !pkg.equals("android")
                            && !pkg.startsWith("com.facebook.") && !old) {
                        // Another app came to the front: watch that one.
                        service.a = pkg;
                        current = pkg;
                        gameSince = now;
                        gameSeen = true;
                        paused = false;
                        leftAt = 0L;
                        continue;
                    }
                    if (screens.add(pkg + "/" + screen)) {
                        Log.w("Metulas", "return: system screen " + pkg + "/" + screen);
                    }
                }
                if (permOpen && ((permGone > 0L && now - permGone > 900L) || now - permSince > 30000L)) {
                    permOpen = false;
                    permGone = 0L;
                }
                String watched = service.a;
                if (reason == null && service.b && !permOpen && watched != null && watched.equals(current)
                        && paused && leftAt > 0L && now - leftAt >= 180L && now - overlayAt > 1500L) {
                    // The game is paused and nothing else came to the front.
                    long limit = service.d ? 900L : 2500L;
                    boolean ready = settled(service, gameSeen, gameSince, now, launched, limit, limit);
                    boolean awake = power == null || power.isInteractive();
                    if (ready && awake && !service.c(watched)) {
                        reason = "menu";
                    }
                }
                if ("menu".equals(reason)) {
                    long up = SystemClock.uptimeMillis();
                    if (up - service.g > 1200L) {
                        service.g = up;
                        service.i(service.a, "usage");
                    }
                    current = own;
                    paused = false;
                    leftAt = 0L;
                    overlayAt = now;
                } else if ("closed".equals(reason)) {
                    Log.w("Metulas", "return: " + service.a + " closed, bringing Metulas back");
                    service.a();
                    break;
                } else if ("metulas_quit".equals(reason)) {
                    Log.w("Metulas", "return: Metulas was quit");
                    break;
                }
                if (!gameSeen && now - started > 45000L) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            // ends below
        }
        service.h = false;
        service.stopForeground(true);
        service.stopSelf();
    }
}
