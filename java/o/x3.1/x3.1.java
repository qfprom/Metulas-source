package o;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.Iterator;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

// Simple click actions and background jobs of the menu, part 3 (see c3).
public final /* synthetic */ class x3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;

    // Stores menu and action.
    public /* synthetic */ x3(J4 menu, int action) {
        this.a = action;
        this.b = menu;
    }

    // Runs the action. 3 (update check), 16 (Meta button) and 24 (crash check) run on their own threads.
    @Override
    public final void run() {
        J4 menu = this.b;
        switch (this.a) {
            case 0: // files: filter list on or off
                menu.P8 = !menu.P8;
                menu.O8 = 0;
                menu.S8 = null;
                menu.R4(menu.N3);
                return;
            case 1:
                menu.O8 = menu.O8 == 2 ? 0 : 2;
                menu.S8 = null;
                menu.R4(menu.N3);
                return;
            case 2:
                menu.O8 = menu.O8 == 1 ? 0 : 1;
                menu.S8 = null;
                menu.R4(menu.N3);
                return;
            case 3:
                checkForUpdate(menu);
                return;
            case 4:
                menu.h9 = 0;
                menu.R4(menu.N3);
                return;
            case 5:
                menu.h9 = 1;
                menu.R4(menu.N3);
                return;
            case 6:
                menu.S8 = null;
                menu.R4(menu.N3);
                return;
            case 7:
                menu.R4(menu.N3);
                menu.R4(1);
                return;
            case 8:
                menu.s5("https://www.meta.com/legal/quest/code-of-conduct/");
                return;
            case 9:
                menu.Y0.g("sv_select.ogg");
                menu.p5(D4.f);
                return;
            case 10:
                menu.Y0.g("sv_select.ogg");
                menu.p5(D4.n);
                return;
            case 11:
                menu.Y0.g("sv_select.ogg");
                menu.f6();
                return;
            case 12:
                menu.M = (menu.M + 1) % 2;
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 13:
                menu.T = -1;
                menu.Y0.g("sfx_back.ogg");
                menu.R4(menu.N3);
                return;
            case 14: // to the store
                menu.T = -1;
                menu.V3.f();
                menu.p5(D4.o);
                return;
            case 15:
                menu.H3 = true;
                menu.v5("search", null);
                menu.R4(menu.N3);
                return;
            case 16:
                watchMetaButton(menu);
                return;
            case 17:
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 18: // store: one step back
                if (!menu.y9.isEmpty()) {
                    menu.y9 = "";
                    menu.V3.E("");
                    menu.V3.F("");
                } else if (menu.o9 == 4) {
                    menu.o9 = 0;
                }
                menu.h2 = 0.0f;
                menu.Y0.g("sv_select.ogg");
                menu.R4(menu.N3);
                return;
            case 19: { // save the frozen picture F4 as a photo (m0), or else make a new one
                menu.Y0.g("sv_select.ogg");
                Bitmap picture = menu.F4;
                if (picture != null && !picture.isRecycled() && menu.c1 != null) {
                    int width = picture.getWidth();
                    int height = picture.getHeight();
                    ByteBuffer pixels = ByteBuffer.allocate(width * height * 4);
                    picture.copyPixelsToBuffer(pixels);
                    o0 recorder = menu.c1;
                    new Thread(new m0(recorder, width, height, pixels.array(), recorder.a.getPackageName()), "v44-photo").start();
                    menu.U6("Photo saved");
                } else {
                    menu.P7();
                }
                return;
            }
            case 20:
                menu.Y0.g("sv_select.ogg");
                menu.b8();
                menu.R4(menu.N3);
                return;
            case 21: // people: close the party page
                menu.g7 = false;
                menu.h7 = false;
                menu.R4(menu.N3);
                return;
            case 22:
                menu.i7 = false;
                menu.R4(menu.N3);
                return;
            case 23:
                menu.i7 = false;
                menu.g7 = false;
                menu.e7 = true;
                menu.R4(menu.N3);
                return;
            case 24:
                checkLastGame(menu);
                return;
            case 25: { // party: microphone on or off
                boolean muted = !menu.f7;
                menu.f7 = muted;
                menu.d7 = muted ? 1 : 0;
                if (menu.d1 != null) {
                    menu.d1.t = muted ? 1 : 0;
                }
                menu.M6(menu.f7);
                menu.Y0.g("sv_select.ogg");
                menu.R4(1);
                menu.R4(menu.N3);
                return;
            }
            case 26: // party: invite list on or off
                menu.i7 = !menu.i7;
                menu.h7 = false;
                menu.R4(menu.N3);
                return;
            case 27:
                menu.g7 = false;
                menu.i7 = false;
                menu.a7 = 2;
                menu.R4(menu.N3);
                return;
            case 28: // party: settings on or off
                menu.h7 = !menu.h7;
                menu.R4(menu.N3);
                return;
            default:
                if (menu.f1 != null) {
                    menu.n7 = true;
                    menu.o7 = 0.0f;
                    menu.i7 = false;
                    menu.h7 = false;
                    menu.Y0.g("sv_select.ogg");
                    menu.R4(menu.N3);
                } else {
                    menu.U6("Invite a friend to your party first");
                }
                return;
        }
    }

    // The three methods below are parts of run() in the original; they are split off only to be readable.

    // Case 3: asks GitHub for the newest version and passes tag, file address, text (at most 170 characters),
    // date and size on to S3; on an error O3 job 21.
    private static void checkForUpdate(J4 menu) {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL("https://api.github.com/repos/stormwiwormPI/Metulas/releases/latest").openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(9000);
            connection.setReadTimeout(9000);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "Metulas-Updater");
            int code = connection.getResponseCode();
            if (code != 200) {
                throw new IOException("GitHub HTTP " + code);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] block = new byte[8192];
                int count;
                while ((count = in.read(block)) > 0) {
                    bytes.write(block, 0, count);
                }
            }
            JSONObject release = new JSONObject(bytes.toString("UTF-8"));
            String tag = release.optString("tag_name", "").trim();
            String notes = release.optString("body", "").replaceAll("[#*`]", "").replaceAll("\\s+", " ").trim();
            if (notes.length() > 170) {
                notes = notes.substring(0, 167) + "\u2026";
            }
            String address = "";
            String date = "";
            long size = 0L;
            JSONArray assets = release.optJSONArray("assets");
            if (assets != null) {
                for (int n = 0; n < assets.length(); n++) {
                    JSONObject asset = assets.optJSONObject(n);
                    String name = asset == null ? "" : asset.optString("name", "").toLowerCase(Locale.ROOT);
                    if (!name.endsWith(".apk")) {
                        continue;
                    }
                    address = asset.optString("browser_download_url", "");
                    size = asset.optLong("size", 0L);
                    String updated = asset.optString("updated_at", "");
                    if (updated.length() >= 10) {
                        date = updated.substring(0, 10);
                    }
                    try {
                        menu.M6 = Instant.parse(updated).toEpochMilli();
                    } catch (Throwable ignored) {
                    }
                    break;
                }
            }
            menu.P5(new S3(menu, tag, address, notes, date, size));
        } catch (Throwable e) {
            menu.P5(new O3(menu, 21));
        }
    }

    // Case 16: follows the log of the headset to see the Meta button. J4.Z4 = short press (released within
    // 450 ms), J4.U3 = the system menu is about to open. J4.T4 = keep running, j3 = the log is ignored,
    // J4.p8 = process id to follow. Without log access it looks again every 5 seconds.
    private static void watchMetaButton(J4 menu) {
        long pressed = 0L;
        boolean reported = false;
        while (menu.T4) {
            if (menu.X0.checkSelfPermission("android.permission.READ_LOGS") != 0) {
                if (!reported) {
                    Log.w("Metulas", "Meta button: no log access, using the focus check");
                    reported = true;
                }
                try {
                    Thread.sleep(5000L);
                } catch (InterruptedException e) {
                    return;
                }
                continue;
            }
            int process = J4.p8();
            long time = System.currentTimeMillis();
            java.lang.Process log = null;
            try {
                String since = String.format(Locale.US, "%d.%03d", new Object[]{Long.valueOf(time / 1000L), Long.valueOf(time % 1000L)});
                if (process > 0) {
                    log = new ProcessBuilder(new String[]{"logcat", "-v", "brief", "--pid=" + process, "-T", since})
                            .redirectErrorStream(true).start();
                    Thread check = new Thread(new h(menu, log, process, 9), "metulas-metalog-pid");
                    check.setDaemon(true);
                    check.start();
                } else {
                    log = new ProcessBuilder(new String[]{"logcat", "-v", "brief", "-T", since,
                            "-s", "SystemButtonHandler:V", "NavigatorController:V", "*:S"}).redirectErrorStream(true).start();
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(log.getInputStream()));
                Log.w("Metulas", "Meta button: following the headset's log");
                while (menu.T4) {
                    String line = reader.readLine();
                    if (line == null) {
                        break;
                    }
                    if (!menu.a1.getBoolean("meta_remap", true) || !menu.e5 || menu.j3) {
                        continue;
                    }
                    if (line.contains("handleKeyEvent: 125 true")) {
                        pressed = SystemClock.uptimeMillis();
                    } else if (line.contains("handleKeyEvent: 125 false")) {
                        if (SystemClock.uptimeMillis() - pressed < 450L) {
                            menu.Z4();
                        }
                    } else if (line.contains("SHORT_PRESS_PENDING -> NONE") || line.contains("InvokeNavigator showReason")) {
                        menu.U3();
                    }
                }
            } catch (Exception e) {
                Log.w("Metulas", "Meta button log: " + String.valueOf(e));
            } finally {
                if (log != null) {
                    log.destroy();
                }
            }
            try {
                Thread.sleep(1500L);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // Case 24: looks how the last game inside this app ended (process "<package>:game"). Reports the game to
    // b2 job 9 if it crashed within 100 s, ended itself within 15 s, or ended within 300 s after a log line
    // that says the account does not own it. Exit reasons: 1 = ended itself, 4 and 5 = crash.
    private static void checkLastGame(J4 menu) {
        Context context = menu.X0;
        SharedPreferences settings = context.getSharedPreferences("v40shell", 0);
        long start = settings.getLong("inside_at", 0L);
        String game = settings.getString("inside_now", null);
        String problem = null;
        if (start != 0L && game != null && Build.VERSION.SDK_INT >= 30 && f1.m(context) == 0) {
            // g is the class o/g: wrappers around ApplicationExitInfo.
            Iterator infos = g.h((ActivityManager) context.getSystemService("activity")).iterator();
            while (infos.hasNext()) {
                android.app.ApplicationExitInfo info = g.c(infos.next());
                if (!g.f(info).equals(context.getPackageName() + ":game") || g.b(info) < start) {
                    continue;
                }
                settings.edit().remove("inside_at").apply();
                int reason = g.a(info);
                long runtime = g.b(info) - start;
                boolean endedItself = reason == 1;
                boolean crashed = reason == 4 || reason == 5;
                if ((endedItself || crashed) && runtime < 300000L) {
                    int process = g.j(info);
                    long end = g.b(info);
                    try {
                        long lastRefusal = 0L;
                        java.lang.Process log = new ProcessBuilder(new String[]{"logcat", "-d", "-v", "epoch", "--pid=" + process})
                                .redirectErrorStream(true).start();
                        try (BufferedReader reader = new BufferedReader(new InputStreamReader(log.getInputStream()))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                String lower = line.toLowerCase(Locale.ROOT);
                                if (lower.contains("not entitled") || lower.contains("entitlement check failed")
                                        || lower.contains("does not have app in library")) {
                                    try {
                                        lastRefusal = (long) (Double.parseDouble(line.trim().split("\\s+")[0]) * 1000.0);
                                    } catch (NumberFormatException ignored) {
                                    }
                                }
                            }
                        }
                        if (lastRefusal != 0L && end - lastRefusal < 20000L) {
                            f1.l(context, game, "asks");
                            problem = game;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (problem == null && ((crashed && runtime < 100000L) || (endedItself && runtime < 15000L))) {
                    problem = game;
                }
                break;
            }
        }
        if (problem != null) {
            menu.P5(new b2(9, problem, menu));
        }
    }
}
