package o;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaCodec;
import android.os.SystemClock;
import android.util.Base64;
import android.view.Surface;
import com.stormwiwormpi.metulas.ApkProvider;
import com.stormwiwormpi.metulas.WindowServer;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Lambdas with two values from many classes, merged by the build tool and chosen by a. Each case is its own
 * method here; in the original they all stand in run, except a(). Suggested name: PairTask.
 */
public final class W3 implements Runnable {
    public final int a;
    public final Object b;
    public final Object c;

    // Keeps the two values and the case number.
    public W3(Object first, Object second, int which) {
        this.a = which;
        this.b = first;
        this.c = second;
    }

    // Case 9, used by W4. The first text (the title) is not kept.
    public W3(String title, String cleanName, Runnable done) {
        this.a = 9;
        this.b = cleanName;
        this.c = done;
    }

    // Case 19: sends one WebSocket text frame to the phone (J5.c). Two bytes of length are enough here.
    // Suggested name: sendText.
    private final void a() {
        J5 link = (J5) this.b;
        byte[] text = (byte[]) this.c;
        synchronized (link.c) {
            try {
                ByteArrayOutputStream frame = new ByteArrayOutputStream();
                frame.write(129);
                if (text.length < 126) {
                    frame.write(text.length);
                } else {
                    frame.write(126);
                    frame.write(text.length >> 8);
                    frame.write(text.length);
                }
                frame.write(text);
                link.c.write(frame.toByteArray());
                link.c.flush();
            } catch (Exception e) {
                // The link is closed elsewhere.
            }
        }
    }

    // Runs the chosen case.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                J4.n((J4) this.b, (B4) this.c);
                return;
            case 1: {
                J4 menu = (J4) this.b;
                menu.Y0.g("sv_select.ogg");
                menu.g0 = 1;
                menu.s5(((Y4) this.c).d);
                return;
            }
            case 2: {
                // Menu version row: a = version number, c = its name.
                J4 menu = (J4) this.b;
                z4 version = (z4) this.c;
                if (menu.a1.getInt("menu_ver", 0) != version.a) {
                    menu.s6(version.a);
                } else {
                    menu.Y0.g("sv_select.ogg");
                    menu.U6("Already using ".concat((String) version.c));
                }
                menu.R4(menu.N3);
                return;
            }
            case 3:
                J4.o((J4) this.b, (z4) this.c);
                return;
            case 4:
                spokenText(((x4) this.b).a, (String) this.c);
                return;
            case 5:
                publishAvatar((T4) this.b, (P1) this.c);
                return;
            case 6:
                answerFriend((T4) this.b, (Socket) this.c);
                return;
            case 7:
                sendLine((String) this.b, (String) this.c);
                return;
            case 8:
                fetchAvatar((T4) this.b, (R4) this.c);
                return;
            case 9:
                findSteamId((String) this.b, (Runnable) this.c);
                return;
            case 10:
                loadStoreDetails((X4) this.b, (C3) this.c);
                return;
            case 11:
                loadStorePicture((a5) this.b, (Runnable) this.c);
                return;
            case 12:
                shareFiles(((e5) this.b).b, (ArrayList) this.c);
                return;
            case 13:
                ((e5) this.b).b.f7((File) this.c);
                return;
            case 14: {
                File file = ((V0) this.c).g;
                J4 menu = ((e5) this.b).b;
                if (file.getName().toLowerCase(Locale.ROOT).endsWith(".apk")) {
                    menu.j4(file);
                } else {
                    menu.f7(file.getParentFile());
                }
                return;
            }
            case 15: {
                // Surface for the page of the SteamVR menu.
                v5 page = (v5) this.b;
                Surface surface = (Surface) this.c;
                if (page.y != null) {
                    return;
                }
                if (page.q != null) {
                    page.s(surface);
                } else {
                    page.n(surface);
                }
                return;
            }
            case 16: {
                // Script for the page of the SteamVR menu.
                v5 page = (v5) this.b;
                if (page.s != null) {
                    page.s.evaluateJavascript((String) this.c, null);
                }
                return;
            }
            case 17: {
                Socket socket = (Socket) this.c;
                try {
                    ((K5) this.b).g(socket);
                } catch (Throwable t) {
                    // closed below
                }
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (Exception e) {
                        // already closed
                    }
                }
                return;
            }
            case 18:
                showVideo((J5) this.b, (MediaCodec) this.c);
                return;
            case 19:
                a();
                return;
            default:
                listenForBell((ServerSocket) this.b, (WindowServer) this.c);
        }
    }

    // Case 4: uses the text from voice input. J4.X6 says for what it was asked.
    private static void spokenText(J4 menu, String text) {
        String target = menu.X6;
        if (text == null || text.isEmpty()) {
            return;
        }
        V4 sound = menu.Y0;
        sound.g("sv_select.ogg");
        if ("command".equals(target)) {
            if (menu.x3(text)) {
                sound.f(0.8f, "ui_success_01.ogg", false);
            } else {
                sound.f(0.6f, "ui_select_neg_m.ogg", false);
                menu.U6("Didn't recognize \"" + text
                    + "\" \u2014 try \"open browser\", \"take photo\", \"volume up\"");
            }
        } else if ("browser".equals(target) && menu.f9 != null) {
            menu.f9.h(text);
            menu.U6("Searching: ".concat(text));
        } else if ("chat".equals(target) && menu.z7 != null) {
            menu.I6(menu.z7, text);
        } else if ("keyboard".equals(target)) {
            if (menu.s2.equals("web") && menu.f9 != null) {
                menu.f9.B(text);
            } else {
                menu.L3.append(text);
            }
            menu.R4(menu.N3);
        } else if ("store".equals(target)) {
            menu.p5(D4.o);
            menu.z9 = null;
            menu.y9 = text.trim();
            if (menu.o9 == 6) {
                menu.V3.F(text.trim());
            } else {
                menu.V3.E(text.trim());
            }
            menu.h2 = 0.0f;
            o.a.k("Store search: ", menu.y9, menu);
        } else if (!menu.x3(text)) {
            menu.p5(D4.a);
            menu.H3 = true;
            menu.L3.setLength(0);
            menu.L3.append(text);
            menu.h2 = 0.0f;
            menu.U6("Voice search: ".concat(text));
        }
        menu.R4(menu.N3);
    }

    // Case 5: publishes the own profile picture as a 128 x 128 JPEG, or an empty value without a picture.
    private static void publishAvatar(T4 friends, P1 broker) {
        try {
            File file = new File(friends.a.getFilesDir(), "profile.png");
            if (file.isFile() && file.length() > 0L) {
                Bitmap picture = BitmapFactory.decodeFile(file.getPath());
                if (picture != null) {
                    Bitmap small = Bitmap.createScaledBitmap(picture, 128, 128, true);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    small.compress(Bitmap.CompressFormat.JPEG, 76, out);
                    byte[] data = out.toByteArray();
                    if (data.length > 0 && data.length < 32000) {
                        broker.e("metulas/v5/pfp/" + friends.d, data, true);
                    }
                    if (small != picture) {
                        small.recycle();
                    }
                    picture.recycle();
                    return;
                }
            }
            broker.e("metulas/v5/pfp/" + friends.d, new byte[0], true);
        } catch (Throwable t) {
            // not published
        }
    }

    // Case 6: answers one connection on port 41441: the own picture, or a message for T4.C.
    private static void answerFriend(T4 friends, Socket socket) {
        try {
            socket.setSoTimeout(5000);
            String address = socket.getInetAddress() != null ? socket.getInetAddress().getHostAddress() : "";
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            String line = in.readLine();
            if (line != null) {
                if ("AVATAR_REQ".equals(line.split("\\|", -1)[0])) {
                    File file = new File(friends.a.getFilesDir(), "profile.png");
                    if (file.isFile() && file.length() < 400000L) {
                        out.println("AVATAR_OK|" + Base64.encodeToString(T4.W(file), 2));
                    } else {
                        out.println("AVATAR_NONE");
                    }
                } else {
                    friends.C(line, address);
                }
            }
        } catch (Throwable t) {
            // closed below
        }
        try {
            socket.close();
        } catch (Throwable t) {
            // already closed
        }
    }

    // Case 7: sends one line to port 41441 of an address.
    private static void sendLine(String address, String line) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(address, 41441), 2500);
            new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
                .println(line);
        } catch (Throwable t) {
            // not sent
        }
    }

    // Case 8: fetches the picture of a friend, saves it as files/friends/<id>.png and shows it.
    private static void fetchAvatar(T4 friends, R4 friend) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(friend.c, 41441), 2500);
            socket.setSoTimeout(3000);
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out.println("AVATAR_REQ|" + friends.d);
            String line = in.readLine();
            if (line == null || !line.startsWith("AVATAR_OK|")) {
                return;
            }
            byte[] data = Base64.decode(line.substring(10), 0);
            Bitmap picture = BitmapFactory.decodeByteArray(data, 0, data.length);
            if (picture == null) {
                return;
            }
            File folder = new File(friends.a.getFilesDir(), "friends");
            folder.mkdirs();
            try (FileOutputStream file = new FileOutputStream(new File(folder, friend.a + ".png"))) {
                file.write(data);
            }
            friends.j.put(friend.a, picture);
            friends.c.g();
        } catch (Throwable t) {
            // no picture
        }
    }

    // Case 9: finds the Steam number of a name for W4. Without an answer, D case 13 handles the "id:" mark.
    private static void findSteamId(String name, Runnable done) {
        try {
            Integer id = W4.c(name);
            if (id != null) {
                synchronized (W4.d) {
                    W4.d.put(name, id);
                }
                done.run();
            }
        } finally {
            if (W4.d.containsKey(name)) {
                W4.e.remove("id:".concat(name));
            } else {
                W4.c.execute(new D("id:".concat(name), 13));
            }
        }
    }

    // Case 10: finds a game by name (whole name, part before ":", first two words) and loads its details in
    // steps; the screen is refreshed after each step.
    private static void loadStoreDetails(X4 game, C3 refresh) {
        try {
            String name = game.a.replace("\u2122", "").replace("\u00ae", "").replace("\u00a9", "")
                .replaceAll("\\s*\\([^)]*\\)", "")
                .replaceAll("(?i)\\s*[-\u2013:]\\s*(quest|vr edition|nomad|standalone|demo|trial).*$", "")
                .trim();
            if (name.isEmpty()) {
                name = game.a.trim();
            }
            int id = b5.i(name, game);
            if (id <= 0 && name.contains(":")) {
                id = b5.i(name.substring(0, name.indexOf(58)).trim(), game);
            }
            if (id <= 0) {
                String[] words = name.split("\\s+");
                if (words.length >= 2) {
                    id = b5.i(words[0] + " " + words[1], game);
                }
            }
            game.c = id;
            refresh.run();
            if (id > 0) {
                b5.c(game);
                b5.b(game);
                refresh.run();
                b5.d(game);
                refresh.run();
                b5.e(game, refresh);
            }
        } catch (Throwable t) {
            // what is loaded stays
        }
        game.b = false;
        refresh.run();
    }

    // Case 11: loads a small picture (268 x 151) for the shop page.
    private static void loadStorePicture(a5 item, Runnable done) {
        try {
            byte[] data = b5.g(8000, item.d + "?imw=268&imh=151&ima=fit&impolicy=Letterbox");
            if (data == null || data.length <= 64) {
                return;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap picture = BitmapFactory.decodeByteArray(data, 0, data.length, options);
            if (picture == null) {
                return;
            }
            item.f = picture;
            if (done != null) {
                done.run();
            }
        } catch (Throwable t) {
            // no picture
        }
    }

    // Case 12: shares files; one file goes through J4.S6, more through the Android share window.
    private static void shareFiles(J4 menu, ArrayList files) {
        if (files.isEmpty()) {
            return;
        }
        int count = files.size();
        for (int n = 0; n < count; n++) {
            File file = (File) files.get(n);
            if (files.size() == 1) {
                menu.S6(file);
            }
        }
        if (files.size() <= 1) {
            return;
        }
        try {
            ArrayList addresses = new ArrayList();
            int total = files.size();
            for (int n = 0; n < total; n++) {
                addresses.add(ApkProvider.a((File) files.get(n)));
            }
            Intent intent = new Intent("android.intent.action.SEND_MULTIPLE").setType("*/*")
                .putParcelableArrayListExtra("android.intent.extra.STREAM", addresses).addFlags(1);
            J4.H5(20000L);
            menu.X0.startActivity(Intent.createChooser(intent, "Share " + files.size() + " files")
                .addFlags(0x10000000));
        } catch (Throwable t) {
            menu.U6("Sharing isn't available on this device.");
        }
    }

    // Case 18: shows decoded pictures of the phone link and measures pictures per second (K5.g).
    private static void showVideo(J5 link, MediaCodec codec) {
        try {
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            while (!link.k) {
                int index = codec.dequeueOutputBuffer(info, 50000L);
                if (index < 0) {
                    if (link.e != codec) {
                        return;
                    }
                    continue;
                }
                codec.releaseOutputBuffer(index, true);
                link.s.f = link.s.f + 1;
                link.q = link.q + 1;
                long now = SystemClock.uptimeMillis();
                long passed = now - link.p;
                if (passed >= 1000L) {
                    link.s.g = (float) link.q * 1000.0f / (float) passed;
                    link.q = 0;
                    link.p = now;
                }
                if (link.s.f % 30 == 1) {
                    link.s.m.run();
                }
            }
        } catch (IllegalStateException e) {
            // The codec was stopped.
        }
    }

    // Other cases: every connection, at most one in 300 ms, makes WindowServer look for the app again when
    // its link is gone. Never ends.
    private static void listenForBell(ServerSocket bell, WindowServer server) {
        long last = 0L;
        while (true) {
            try (Socket ring = bell.accept()) {
                long now = SystemClock.uptimeMillis();
                if (now - last < 300L) {
                    continue;
                }
                last = now;
                if (server.b == null || !server.b.isBinderAlive()) {
                    server.a = WindowServer.F.getPackageManager()
                        .getPackageUid("com.stormwiwormpi.metulas", 0);
                    server.h();
                }
            } catch (Throwable t) {
                WindowServer.j("bell", t);
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException e) {
                    // goes on
                }
            }
        }
    }
}
