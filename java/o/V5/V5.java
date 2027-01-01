package o;

import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import android.os.SystemClock;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

// Background threads of the window server (runs as the shell user, outside the app).
// 0 = watch the Meta button in the system log, other = scan the surroundings of a running game.
public final /* synthetic */ class V5 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ WindowServer b;

    // Stores server and thread number.
    public /* synthetic */ V5(WindowServer server, int action) {
        this.a = action;
        this.b = server;
    }

    // Case 0: on "handleKeyEvent: 125 true" it takes a picture (WindowServer.e) and the head pose (o).
    // Other: takes small pictures with head poses and keeps a larger one of every calm, known view.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                WindowServer server = this.b;
                java.lang.Process log = null;
                try {
                    long time = System.currentTimeMillis();
                    log = new ProcessBuilder(new String[]{"logcat", "-v", "brief", "-T",
                            String.format(Locale.US, "%d.%03d", new Object[]{Long.valueOf(time / 1000L), Long.valueOf(time % 1000L)}),
                            "-s", "SystemButtonHandler:V", "*:S"}).redirectErrorStream(true).start();
                    server.i = log;
                    BufferedReader reader = new BufferedReader(new InputStreamReader(log.getInputStream()));
                    while (server.h != null) {
                        String line = reader.readLine();
                        if (line == null) {
                            break;
                        }
                        if (!line.contains("handleKeyEvent: 125 true")
                                || SystemClock.uptimeMillis() - server.f < 700L) {
                            continue;
                        }
                        server.g = true;
                        try {
                            long start = System.nanoTime();
                            server.e = WindowServer.f();
                            server.f = SystemClock.uptimeMillis();
                            long shown = start + 6000000L;
                            u poses = server.j;
                            y scene = server.k;
                            float[] found = null;
                            if (poses != null && scene != null) {
                                float[] pose = poses.a(server.i() + shown);
                                if (pose != null) {
                                    synchronized (scene) {
                                        found = scene.d(pose);
                                    }
                                }
                            }
                            server.o = found;
                        } finally {
                            server.g = false;
                        }
                    }
                } catch (Throwable e) {
                    if (server.h != null) {
                        WindowServer.j("button", e);
                    }
                } finally {
                    if (log != null) {
                        log.destroy();
                    }
                }
                return;
            }
            default: {
                WindowServer server = this.b;
                android.os.Process.setThreadPriority(8);
                long lastActive = SystemClock.uptimeMillis();
                String previousGame = null;
                long lastCheck = 0L;
                boolean shown = false;
                long shownSince = 0L;
                int weakPictures = 0;
                long knownSince = 0L;
                try {
                    while (true) {
                        long now = SystemClock.uptimeMillis();
                        String game = server.r;
                        u poses = server.j;
                        y scene = server.k;
                        if (WindowServer.L) {
                            break;
                        }
                        if (now - (game != null ? lastActive : server.q) > 600000L) {
                            synchronized (server) {
                                if (game == server.r) {
                                    server.c();
                                    return;
                                }
                            }
                        }
                        if (game == null) {
                            lastActive = now;
                        }
                        if (game != previousGame) {
                            previousGame = game;
                            lastCheck = 0L;
                            shown = false;
                        }
                        if (game == null || scene == null || server.g || now - server.f < 3000L) {
                            Thread.sleep(150L);
                            lastCheck = 0L;
                            continue;
                        }
                        if (now - lastCheck > 500L) {
                            boolean visible = WindowServer.e(game);
                            if (visible && !shown) {
                                shownSince = now;
                            }
                            if (visible) {
                                lastActive = now;
                            }
                            lastCheck = now;
                            shown = visible;
                        }
                        if (!shown || now - shownSince < 1500L) {
                            Thread.sleep(shown ? 100L : 400L);
                            continue;
                        }
                        long start = System.nanoTime();
                        HardwareBuffer buffer = WindowServer.d(0.125f);
                        if (buffer == null) {
                            break;
                        }
                        int[] pixels;
                        int width;
                        int height;
                        try {
                            Bitmap picture = Bitmap.wrapHardwareBuffer(buffer, null).copy(Bitmap.Config.ARGB_8888, false);
                            width = picture.getWidth();
                            height = picture.getHeight();
                            pixels = new int[width * height];
                            picture.getPixels(pixels, 0, width, 0, 0, width, height);
                            picture.recycle();
                        } finally {
                            buffer.close();
                        }
                        float[] pose = poses.a(start + 4000000L + server.i());
                        x small = new x(scene.a, pixels, width, height);
                        if (pose == null) {
                            Thread.sleep(200L);
                            continue;
                        }
                        boolean known;
                        synchronized (scene) {
                            known = scene.c(small, pose, now);
                        }
                        weakPictures = small.e < 1.5f ? weakPictures + 1 : 0;
                        server.s = server.s + 1;
                        server.u = server.u + (System.nanoTime() - start) / 1000L;
                        if (known && knownSince == 0L) {
                            knownSince = now;
                        }
                        if (!known) {
                            knownSince = 0L;
                        }
                        if (known) {
                            float degreesPerSecond;
                            synchronized (poses) {
                                int count = poses.i;
                                degreesPerSecond = (float) (count == 0 ? 0.0 : Math.toDegrees((double) poses.j[(count - 1) & 255]));
                            }
                            if ((degreesPerSecond < 70.0f || now - knownSince > 900L)
                                    && !server.g && game.equals(server.r)) {
                                long second = System.nanoTime();
                                HardwareBuffer large = WindowServer.d(0.4f);
                                Thread.sleep(16L);
                                float[] largePose = poses.a(5000000L + second + server.i());
                                if (large != null) {
                                    if (largePose == null || server.g || !WindowServer.e(game)) {
                                        large.close();
                                    } else {
                                        synchronized (scene) {
                                            scene.b(new v(small, scene.d(largePose), now, large));
                                        }
                                    }
                                }
                                server.t = server.t + 1;
                                server.v = server.v + (System.nanoTime() - second) / 1000L;
                                knownSince = 0L;
                            }
                        }
                        Thread.sleep(weakPictures > 6 ? 1000L : Math.max(50L, 165L - (SystemClock.uptimeMillis() - now)));
                    }
                } catch (Throwable e) {
                    WindowServer.j("around", e);
                }
                server.c();
                return;
            }
        }
    }
}
