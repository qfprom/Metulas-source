package o;

import android.app.ActivityManager;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;
import android.widget.TextView;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.UUID;

/**
 * 15 lambdas with two objects and a number. a = case, b = number, c and d = objects.
 * NAME COLLISION: field a hides class a, so o.a.k cannot compile as written. o.a.k(x, y, app) = app.U6(x + y),
 * a short message on the screen. J4.R4(panel) draws a panel again; J4.N3 = panel of the page.
 */
public final class h implements Runnable {
    public final int a;
    public final int b;
    public final Object c;
    public final Object d;

    // Case 14.
    public h(int generation, String packageName, J4 app) {
        this.a = 14;
        this.b = generation;
        this.c = packageName;
        this.d = app;
    }

    public h(Object first, int number, Object second, int which) {
        this.a = which;
        this.c = first;
        this.b = number;
        this.d = second;
    }

    public h(Object first, Object second, int number, int which) {
        this.a = which;
        this.c = first;
        this.d = second;
        this.b = number;
    }

    // Runs the chosen case; see the comment at each case.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                // t: brings task b to the front without animation.
                t apps = (t) this.c;
                try {
                    ((ActivityManager) this.d).moveTaskToFront(this.b, 2);
                    apps.f.overridePendingTransition(0, 0);
                } catch (Throwable ignored) {
                }
                return;
            }
            case 1: {
                // H: connection of a PC changed; b = 2 connected, others = disconnected.
                G callback = (G) this.c;
                H server = callback.a;
                if (server.l) {
                    return;
                }
                BluetoothDevice device = (BluetoothDevice) this.d;
                String paired = device.getBondState() == 12 ? ", paired" : "";
                Log.i("BtRemote", "low energy line " + this.b + paired);
                if (this.b == 2) {
                    if (device.getAddress().equals(server.e) && device.getBondState() == 12) {
                        server.b.postDelayed(new F(callback, device, 1), 1500L);
                    }
                } else if (device.equals(server.k)) {
                    server.k = null;
                    server.q.clear();
                    if (!server.l) {
                        b result = server.c;
                        if (!result.c()) {
                            ((k0) result.b).h(5);
                        }
                        server.c();
                    }
                } else if (server.k == null) {
                    server.n = false;
                    try {
                        server.j.stopAdvertising(server.o);
                    } catch (Throwable ignored) {
                    }
                    server.c();
                }
                return;
            }
            case 2: {
                // H: puts a report in the queue (at most 400). A new pointer report replaces the last one when the
                // buttons are the same and neither has wheel movement.
                H server = (H) this.c;
                if (server.k == null) {
                    return;
                }
                ArrayDeque queue = server.q;
                byte[] last = (byte[]) queue.peekLast();
                byte[] data = (byte[]) this.d;
                if (this.b == 2 && last != null && last[0] == 2 && last[1] == data[0] && last[6] == 0
                        && data[5] == 0) {
                    queue.pollLast();
                }
                byte[] report = new byte[data.length + 1];
                report[0] = (byte) this.b;
                System.arraycopy(data, 0, report, 1, data.length);
                if (queue.size() < 400) {
                    queue.add(report);
                }
                server.g();
                return;
            }
            case 3: {
                // T0 (desktop): window button; b = 0 close, 1 switch S0.c, others set S0.d.
                // UNSURE: S0.c is probably maximised and S0.d minimised.
                T0 desktop = (T0) this.c;
                J4 app = desktop.a;
                S0 window = (S0) this.d;
                if (this.b == 0) {
                    desktop.I.remove(window);
                    if (window.a.equals("term") && desktop.x0 != null) {
                        desktop.x0.destroyForcibly();
                    }
                    if (app.D3) {
                        app.E0();
                    }
                    app.Y0.g("ui_disappear2");
                } else {
                    app.Y0.g("sv_select.ogg");
                    if (this.b == 1) {
                        window.c = !window.c;
                        desktop.C(window);
                    } else {
                        window.d = true;
                        if (app.D3) {
                            app.E0();
                        }
                    }
                }
                desktop.F();
                desktop.i();
                return;
            }
            case 4: {
                // d2: copies the surface at 1/b of its size, then runs d (X1 case 2).
                Surface surface = (Surface) this.c;
                Runnable next = (Runnable) this.d;
                if (surface == null || !surface.isValid()) {
                    next.run();
                    return;
                }
                v5.c(null, surface, Math.max(2, d2.s / this.b), Math.max(2, d2.t / this.b), new X1(next, 2));
                return;
            }
            case 5: {
                // J2 (phone menu): background of button b; blue when MainActivity.z is b.
                J2 menu = (J2) this.c;
                int color = menu.a.z == this.b ? 0xff0a78f0 : 0xff23272e;
                ((TextView) this.d).setBackground(menu.b(12.0f, color, 0));
                return;
            }
            case 6: {
                // J4: choice b in the menu of a friend E4 (a = id, b = name).
                J4 app = (J4) this.c;
                app.C7 = null;
                E4 friend = (E4) this.d;
                T4 client = app.d1;
                R4 user = client == null ? null : client.q(friend.a);
                if (this.b == 0) {
                    app.D7 = friend.a;
                } else if (this.b == 1) {
                    app.v7(friend.b);
                } else if (this.b == 2) {
                    app.a7 = 1;
                    app.z7 = friend.a;
                    if (client != null) {
                        client.N(friend.a);
                    }
                    app.R4(1);
                } else if (this.b == 3) {
                    if (user != null) {
                        user.i = false;
                        user.k = false;
                        client.e0();
                        client.c.g();
                    } else {
                        SharedPreferences preferences = app.a1;
                        LinkedHashSet friends = new LinkedHashSet(
                                preferences.getStringSet("people_friends", Collections.EMPTY_SET));
                        friends.remove(friend.b);
                        preferences.edit().putStringSet("people_friends", friends).apply();
                        o.a.k("Removed @", friend.b, app);
                        app.R4(app.N3);
                    }
                    o.a.k("Removed @", friend.b, app);
                } else if (this.b == 4) {
                    if (user != null) {
                        client.h(user);
                    }
                    o.a.k("Blocked @", friend.b, app);
                }
                app.R4(app.N3);
                return;
            }
            case 7: {
                // J4: saves picture d as the PNG thumbnail of environment b.
                File file = ((J4) this.c).S7(this.b);
                file.getParentFile().mkdirs();
                try (FileOutputStream out = new FileOutputStream(file)) {
                    ((Bitmap) this.d).compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (Exception ignored) {
                }
                return;
            }
            case 8: {
                // J4: chooses environment b; d = table, column 0 is the name.
                J4 app = (J4) this.c;
                app.N = this.b;
                app.a1.edit().putInt("env_mode", 0).apply();
                app.Y0.g("sv_select.ogg");
                o.a.k("Loaded ", ((String[][]) this.d)[this.b][0], app);
                app.R4(app.N3);
                app.R4(1);
                return;
            }
            case 9: {
                // J4: every 30 seconds; stops process d when J4.p8() is no longer b.
                J4 app = (J4) this.c;
                java.lang.Process process = (java.lang.Process) this.d;
                try {
                    while (app.T4 && process.isAlive()) {
                        Thread.sleep(30000L);
                        if (J4.p8() != this.b) {
                            process.destroy();
                        }
                    }
                } catch (InterruptedException ignored) {
                }
                return;
            }
            case 10: {
                // J4: chooses skybox b; d = names.
                J4 app = (J4) this.c;
                app.a1.edit().putInt("skybox_idx", this.b).apply();
                app.Y0.g("sv_select.ogg");
                o.a.k("Skybox: ", ((String[]) this.d)[this.b], app);
                app.R4(app.N3);
                return;
            }
            case 11:
                this.sendStunRequests();
                return;
            case 12:
                // Picture of the page window of v5, at 1/b of its size, to X1 d.
                // LEFT OUT: Steam
                return;
            case 13:
                this.sendMotion();
                return;
            default:
                this.fetchStill();
        }
    }

    // Case 11, T4: asks the STUN servers in T4.S0 {host, port} for the own public address: binding request with
    // a random id, two rounds with 1200 ms between, until T4.U is known or call b is over.
    // (Not a separate method in the original.)
    private void sendStunRequests() {
        T4 client = (T4) this.c;
        DatagramSocket socket = (DatagramSocket) this.d;
        byte[] packet = new byte[20];
        packet[0] = 0;
        packet[1] = 1;
        packet[2] = 0;
        packet[3] = 0;
        packet[4] = 0x21;
        packet[5] = 0x12;
        packet[6] = (byte) 0xa4;
        packet[7] = 0x42;
        UUID id = UUID.randomUUID();
        long high = id.getMostSignificantBits();
        long low = id.getLeastSignificantBits();
        for (int index = 0; index < 8; index++) {
            packet[index + 8] = (byte) (high >>> (56 - index * 8));
        }
        for (int index = 0; index < 4; index++) {
            packet[index + 16] = (byte) (low >>> (56 - index * 8));
        }
        for (int round = 0; round < 2; round++) {
            if (!client.L || !client.M || client.R != this.b || client.U != null) {
                return;
            }
            for (String[] server : T4.S0) {
                if (!client.L || !client.M || client.R != this.b) {
                    return;
                }
                try {
                    socket.send(new DatagramPacket(packet, 20, InetAddress.getByName(server[0]),
                            Integer.parseInt(server[1])));
                } catch (Throwable ignored) {
                }
            }
            if (round == 0) {
                try {
                    Thread.sleep(1200L);
                } catch (InterruptedException ignored) {
                    return;
                }
            }
        }
    }

    // Case 13, z5: sends the head motion and the calibration file motion_a.cal (9 floats, 36 bytes) to WindowLink
    // as message 11. c = Context, d = package name, b = generation. (Not a separate method in the original.)
    private void sendMotion() {
        Context context = (Context) this.c;
        float[] values = new float[22];
        float[] motion = z5.N(context, z5.z(values), 100);
        if (this.b != z5.b) {
            return;
        }
        float[] calibration = null;
        if (motion != null) {
            File file = new File(context.getFilesDir(), "motion_a.cal");
            if (file.length() == 36L) {
                try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
                    float[] read = new float[9];
                    for (int index = 0; index < 9; index++) {
                        read[index] = in.readFloat();
                    }
                    calibration = read;
                } catch (IOException ignored) {
                }
            }
        }
        WindowLink.c(11, new O5((String) this.d, calibration, motion, values), false);
    }

    // Case 14, z5: gets a still picture of app c from WindowLink and gives it to the native code.
    // z5.a = 0 none, 1 working, 2 ready; z5.b = current generation. (Not a separate method in the original.)
    private void fetchStill() {
        int generation = this.b;
        String packageName = (String) this.c;
        J4 app = (J4) this.d;
        try {
            for (int attempt = 0; attempt < 15 && !WindowLink.f(); attempt++) {
                if (attempt == 0) {
                    WindowLink.g();
                }
                SystemClock.sleep(100L);
            }
            if (!WindowLink.f() || generation != z5.b) {
                return;
            }
            long start = SystemClock.uptimeMillis();
            U5 picture = WindowLink.d(packageName);
            S5 around = picture == null ? null : WindowLink.a();
            WindowLink.c(11, new O5(null, null, null, null), false);
            if (picture == null) {
                Log.i("MetulasStill", "no picture of " + packageName);
                return;
            }
            long fetched = SystemClock.uptimeMillis();
            try (U5 openPicture = picture; S5 openAround = around) {
                float[] pose = z5.F(app.X0, true);
                if (pose == null || generation != z5.b) {
                    return;
                }
                MainActivity.nativeAroundFrom(around == null ? null : around.a);
                MainActivity.nativeStill(picture.c, picture.a, picture.b, pose, 65, 65);
                z5.c(picture, around, pose);
            }
            z5.a = 2;
            app.R4(2);
            Log.i("MetulasStill", picture.a + " x " + picture.b + " of " + packageName + ", fetched in "
                    + (fetched - start) + " ms, ready after " + (SystemClock.uptimeMillis() - start) + " ms");
        } finally {
            if (generation == z5.b && z5.a == 1) {
                z5.a = 0;
                app.R4(2);
            }
        }
    }
}
