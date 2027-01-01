package o;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.RectF;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;
import android.view.Surface;
import com.stormwiwormpi.metulas.MainActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

// OverlayBridgeServer: sends the menu to the library inside a running game over a local socket.
// Message: type (1 byte), size (4 bytes, little endian), data. Types sent here: 9 answer at the start, 10 state,
// 11 and 16 panel picture, 12 menu closed, 13 controller model, 15 hand poses, 32 ticket, 34 picture with a number.
// The smali folder is o/d2.1; the class is o.d2.
public final class d2 {
    public static final Object a = new Object();      // lock for start and stop
    public static volatile boolean b = false;         // server runs
    public static volatile boolean c = false;         // a game is connected
    public static volatile String d = null;           // package of that game
    public static volatile boolean e = false;         // menu is shown in the game
    public static volatile Socket f = null;           // socket of that game
    public static volatile boolean g = false;
    public static final Object h = new Object();      // lock for writing
    public static Thread i;                           // "metulas-xr-bridge"
    // Controller models: shape, left picture, right picture (null: same as left)
    public static final String[][] j = {
        {"controllers/controllers.bin", "controllers/controller_l.png", "controllers/controller_r.png"},
        {"controllers/controllers_q1.bin", "controllers/controller_q1.png", null},
        {"controllers/controllers_q3.bin", "controllers/controller_q3_l.png", "controllers/controller_q3_r.png"},
        {"controllers/controllers_qpro.bin", "controllers/controller_qpro_l.png", "controllers/controller_qpro_r.png"},
        {"controllers/controllers_cv1.bin", "controllers/controller_cv1_l.png", "controllers/controller_cv1_r.png"},
        {"controllers/controllers_go.bin", "controllers/controller_go.png", null},
        {"controllers/controllers_steam.bin", "controllers/controller_steam_l.png", "controllers/controller_steam_r.png"},
        {"controllers/controllers_frame.bin", "controllers/controller_frame_l.png", "controllers/controller_frame_r.png"},
    };
    public static final Object k = new Object();      // lock for choosing the connection
    public static final ConcurrentHashMap l = new ConcurrentHashMap(); // package to its waiting socket
    public static final SecureRandom m = new SecureRandom();
    public static volatile long n;                    // ticket for the Steam surface
    public static long o;                             // hides the package name "o": o.a.b below is the class o.a
    public static volatile long p;                    // ticket for the live picture surface
    public static volatile long q;
    public static volatile Surface r;                 // surface from the game for live pictures
    public static volatile int s;                     // size of the live picture
    public static volatile int t;
    public static volatile int u = -1;                // panel of the live picture, -1 none
    public static volatile RectF v;                   // its place on the panel
    public static final AtomicInteger w = new AtomicInteger();
    public static volatile long x;

    // Makes a ticket for the surface of the Steam menu and sends it with its size (message 32). Used only for that
    // menu, kept because WindowLink.call checks n. (sendSteamTicket)
    public static void a(J4 shell) {
        String game = d;
        if (game == null || game.isEmpty()) {
            return;
        }
        long ticket;
        do {
            ticket = m.nextLong();
        } while (ticket == 0L);
        n = ticket;
        try {
            shell.X0.grantUriPermission(game, Uri.parse("content://com.stormwiwormpi.metulas.windows/steam"), 1);
        } catch (Throwable error) {
            Log.w("Metulas", "steam: ".concat(String.valueOf(error)));
        }
        r(32, ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN).putLong(ticket).putInt(v5.N).putInt(v5.O).array());
    }

    // Menu in the game was closed: posts z0 case 5 and sends the state. (onMenuClosed)
    public static void b() {
        e = false;
        J4 shell = J4.Z9;
        if (shell != null) {
            shell.P5(new z0(shell, 5));
            t(shell, false);
        }
    }

    // Loads a picture from the assets as RGBA bytes in the given size; null on any error. (loadPixels)
    public static byte[] c(Context context, String name, int width, int height) {
        try {
            byte[] file = z5.K(context, name);
            Bitmap loaded = BitmapFactory.decodeByteArray(file, 0, file.length);
            if (loaded == null) {
                return null;
            }
            Bitmap scaled = loaded.getWidth() == width && loaded.getHeight() == height
                    && loaded.getConfig() == Bitmap.Config.ARGB_8888
                    ? loaded : Bitmap.createScaledBitmap(loaded, width, height, true);
            if (scaled != loaded) {
                loaded.recycle();
            }
            Bitmap plain = scaled.getConfig() == Bitmap.Config.ARGB_8888
                    ? scaled : scaled.copy(Bitmap.Config.ARGB_8888, false);
            if (plain != scaled) {
                scaled.recycle();
            }
            byte[] pixels = new byte[width * height * 4];
            plain.copyPixelsToBuffer(ByteBuffer.wrap(pixels));
            plain.recycle();
            return pixels;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Opens a file masked as "M4X1": key from the name (FNV-1a), the number after the mark and a fixed value, then a
    // splitmix64 stream. Files without the mark come back unchanged. (unmask)
    public static byte[] d(String name, byte[] file) {
        if (file.length < 8 || file[0] != 77 || file[1] != 52 || file[2] != 88 || file[3] != 49) {
            return file;
        }
        int salt = ByteBuffer.wrap(file, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
        long hash = -3750763034362895579L;
        for (byte letter : name.getBytes(StandardCharsets.UTF_8)) {
            hash = (hash ^ ((long) letter & 255L)) * 1099511628211L;
        }
        long fixed = -0x5ab00ac5a0e2c90fL; // fixed 64-bit key of the asset files
        long state = (((long) salt & 4294967295L) * -7046029254386353131L) ^ hash ^ fixed;
        int size = file.length - 8;
        byte[] out = new byte[size];
        int at = 0;
        while (at < size) {
            state += -7046029254386353131L;
            long mixed = ((state >>> 30) ^ state) * -4658895280553007687L;
            mixed = (mixed ^ (mixed >>> 27)) * -7723592293110705685L;
            mixed ^= mixed >>> 31;
            int count = Math.min(8, size - at);
            for (int n = 0; n < count; n++) {
                out[at + n] = (byte) (((int) (mixed >>> (n * 8)) & 255) ^ (file[at + 8 + n] & 255));
            }
            at += count;
        }
        return out;
    }

    // Starts the server thread once (o.Z1 case 0). (start)
    public static void e() {
        synchronized (a) {
            if (b && i != null && i.isAlive()) {
                return;
            }
            u(null);
            b = true;
            i = new Thread(new Z1(0), "metulas-xr-bridge");
            i.setDaemon(true);
            i.start();
        }
    }

    // Menu is shown in a known game. (isOverGame)
    public static boolean f() {
        return c && e && d != null;
    }

    // Menu is shown in a game. (isShown)
    public static boolean g() {
        return c && e;
    }

    // Forgets the live picture. (clearLive)
    public static void h() {
        p = 0L;
        r = null;
        t = 0;
        s = 0;
        v = null;
        u = -1;
    }

    // Live picture as a message of 36 bytes: ticket, size, panel, place. (liveMessage)
    public static byte[] i() {
        RectF place = v;
        int panel = place == null ? -1 : u;
        ByteBuffer out = ByteBuffer.allocate(36).order(ByteOrder.LITTLE_ENDIAN);
        out.putLong(p).putInt(s).putInt(t).putInt(panel);
        if (place != null) {
            out.putFloat(place.left).putFloat(place.top).putFloat(place.right).putFloat(place.bottom);
        }
        return out.array();
    }

    // Runs an action after the menu is gone from the game, after 1.5 s at the latest. (runAfterClose)
    public static void j(J4 shell, I3 action) {
        if (!e) {
            action.run();
            return;
        }
        O once = new O(new AtomicBoolean(), action, 19);
        shell.X0.getWindow().getDecorView().postDelayed(once, 1500L);
        l(2, once, shell);
    }

    // Sends a picture with a number (message 34). (sendPicture)
    public static void k(int number, Bitmap picture) {
        if (picture == null) {
            return;
        }
        ByteBuffer out = ByteBuffer.allocate(picture.getByteCount() + 12).order(ByteOrder.LITTLE_ENDIAN);
        out.putInt(number).putInt(picture.getWidth()).putInt(picture.getHeight());
        picture.copyPixelsToBuffer(out);
        r(34, out.array());
    }

    // Waits for the live picture to end a number of frames, then runs the action (o.h case 4). (afterFrames)
    public static void l(int frames, Runnable action, J4 shell) {
        v5 steam = shell.B7();
        Surface live = u >= 0 ? r : null;
        h wait = new h(live, action, frames, 4); // class o.h
        if (steam == null) {
            wait.run();
            return;
        }
        // LEFT OUT: Steam (runs new h(steam, new X1(wait, 1), frames, 12) on the UI thread of steam.a)
    }

    // Sends the changed rows of panels 1 to 6. sent holds the last sent pixels, heights the last used height of each
    // panel, buffer is used again, rows takes the changed rows; all sends everything. Returns the buffer. (sendPanels)
    public static byte[] m(J4 shell, int[][] sent, int[] heights, byte[] buffer, int[] rows, boolean all) {
        int changed;
        synchronized (shell.n1) {
            changed = shell.U4;
            for (int n = 0; n < 8; n++) {
                if (((1 << n) & changed) != 0) {
                    rows[n * 2] = shell.V4[n];
                    rows[n * 2 + 1] = shell.W4[n];
                }
            }
            shell.U4 = 0;
        }
        if (!all && changed == 0) {
            return buffer;
        }
        float[] state = shell.R4; // field R4
        int[] order = {1, 2, 3, 4, 5, 6};
        for (int panel : order) {
            if (!all && ((1 << panel) & changed) == 0) {
                continue;
            }
            if (!all && state != null) { // panels that cannot be seen are not sent
                int alpha = panel == 3 ? 7 : panel == 4 ? 11 : panel == 5 ? 12 : panel == 6 ? 25 : -1;
                if (alpha >= 0 && state.length > alpha && state[alpha] <= 0.01f) {
                    continue;
                }
            }
            int[] pixels = shell.l1[panel];
            if (pixels == null) {
                continue;
            }
            int width = J4.I9[panel];
            int height = J4.J9[panel];
            int used = height;
            if (panel == 2 || panel == 4 || panel == 5) {
                float wanted = shell.Y6(panel == 2 ? 0 : panel == 4 ? 1 : 2);
                used = Math.min(height, Math.max(64, (int) Math.ceil(wanted)));
            }
            int[] old = sent[panel];
            boolean full = all || old == null || old.length < width * height || heights[panel] != used;
            if (old == null || old.length < width * height) {
                old = new int[width * height];
                sent[panel] = old;
                full = true;
            }
            int top;
            int bottom;
            if (full) {
                top = 0;
                bottom = height - 1;
            } else {
                int limit = Math.min(height, Math.max(used, heights[panel]));
                top = Math.max(0, Math.min(limit - 1, rows[panel * 2]));
                bottom = Math.max(top, Math.min(limit - 1, rows[panel * 2 + 1]));
            }
            int need = (bottom - top + 1) * width * 4 + 9;
            if (buffer.length < need) {
                buffer = new byte[need];
            }
            long packed;
            synchronized (pixels) {
                packed = MainActivity.nativePack(pixels, old, width, top, bottom, full, buffer);
            }
            heights[panel] = used;
            if (packed < 0L) {
                continue; // nothing changed
            }
            buffer[0] = (byte) panel;
            n(buffer, 1, width);
            n(buffer, 3, height);
            n(buffer, 5, (int) (packed >> 48));
            n(buffer, 7, (int) (packed >> 32) & 65535);
            int type = (packed & 2147483648L) != 0L ? 11 : 16;
            s(buffer, type, (int) (packed & 2147483647L) * 4 + 9);
        }
        return buffer;
    }

    // Writes a number of 2 bytes, little endian. (putShort)
    public static void n(byte[] out, int at, int value) {
        out[at] = (byte) (value & 255);
        out[at + 1] = (byte) ((value >>> 8) & 255);
    }

    // Tells the game that the menu closes (message 12). (sendClose)
    public static void o() {
        e = false;
        r(12, new byte[0]);
    }

    // Sends one controller model with its two pictures (message 13). Pictures are 256 x 256, for model 7 768 x 512.
    // (sendControllerModel)
    public static void p(Context context, int model) {
        if (context == null) {
            return;
        }
        if (model < 0 || model >= 8) {
            model = 0;
        }
        try {
            String shapeName = j[model][0];
            byte[] file = z5.K(context, shapeName);
            if (file == null) {
                return;
            }
            byte[] shape = d(shapeName, file);
            if (shape.length < 16) {
                return;
            }
            int width = model == 7 ? 768 : 256;
            int height = model == 7 ? 512 : 256;
            byte[] left = c(context, j[model][1], width, height);
            byte[] right = j[model][2] != null ? c(context, j[model][2], width, height) : left;
            if (left == null || right == null) {
                return;
            }
            int size = shape.length + 9 + left.length + right.length;
            byte[] out = new byte[size];
            ByteBuffer bytes = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
            bytes.put(0, (byte) model);
            bytes.putInt(1, shape.length);
            System.arraycopy(shape, 0, out, 5, shape.length);
            bytes.putShort(shape.length + 5, (short) width);
            bytes.putShort(shape.length + 7, (short) height);
            System.arraycopy(left, 0, out, shape.length + 9, left.length);
            System.arraycopy(right, 0, out, shape.length + 9 + left.length, right.length);
            r(13, out);
            Log.w("Metulas", "OverlayBridgeServer: streamed 3D controller model #" + model + " (" + size + " bytes)");
        } catch (Throwable error) {
            Log.w("Metulas", "sendControllerModel(" + model + ") failed", error);
        }
    }

    // Sends the hand poses (message 15). (sendHandPoses)
    public static void q(Context context) {
        if (context == null) {
            return;
        }
        try {
            byte[] file = z5.K(context, "controllers/hand_poses.bin");
            if (file == null) {
                return;
            }
            byte[] poses = d("controllers/hand_poses.bin", file);
            if (poses.length <= 16) {
                return;
            }
            r(15, poses);
            Log.w("Metulas", "OverlayBridgeServer: streamed hand_poses.bin (" + poses.length + " bytes)");
        } catch (Throwable error) {
            Log.w("Metulas", "sendHandPoses failed", error);
        }
    }

    // Sends one message. (send)
    public static void r(int type, byte[] data) {
        s(data, type, data != null ? data.length : 0);
    }

    // Writes one message to the game; closes the socket on an error. (write)
    public static void s(byte[] data, int type, int size) {
        synchronized (h) {
            Socket socket = f;
            if (socket == null || socket.isClosed()) {
                return;
            }
            try {
                OutputStream out = socket.getOutputStream();
                out.write(new byte[] {(byte) type, (byte) (size & 255), (byte) ((size >>> 8) & 255),
                    (byte) ((size >>> 16) & 255), (byte) ((size >>> 24) & 255)});
                if (size > 0) {
                    out.write(data, 0, size);
                }
                out.flush();
            } catch (IOException ignored) {
                try {
                    socket.close();
                } catch (Throwable alsoIgnored) {
                }
            }
        }
    }

    // Sends the state of the menu (message 10, 604 bytes): open, visibility of the panels, their sizes, pointer
    // rectangles and the picture settings of the game. (sendState)
    public static void t(J4 shell, boolean open) {
        float[] state = shell.R4; // field R4
        float v3 = state != null && state.length > 3 ? state[3] : open ? 1.0f : 0.0f;
        float v4 = state != null && state.length > 4 ? state[4] : open ? 1.0f : 0.0f;
        float v7 = state != null && state.length > 7 ? state[7] : 0.0f;
        float v11 = state != null && state.length > 11 ? state[11] : 0.0f;
        float v12 = state != null && state.length > 12 ? state[12] : 0.0f;
        float v25 = state != null && state.length > 25 ? state[25] : 0.0f;
        int q0 = shell.Q0();
        int fullView = shell.a1 != null && shell.a1.getBoolean("full_view", false) ? 1 : 0;
        float[] rects = shell.S4;
        byte[] message = new byte[604];
        ByteBuffer out = ByteBuffer.wrap(message).order(ByteOrder.LITTLE_ENDIAN);
        out.put(0, (byte) (open ? 1 : 0));
        out.put(1, (byte) q0);
        out.putFloat(2, v3);
        out.putFloat(6, v4);
        out.putFloat(10, v11);
        out.putFloat(14, v12);
        out.putFloat(18, v7);
        out.putFloat(22, v25);
        out.putFloat(26, shell.Z6(0));
        out.putFloat(30, shell.Y6(0));
        out.putFloat(34, shell.Z6(1));
        out.putFloat(38, shell.Y6(1));
        out.putFloat(42, shell.Z6(2));
        out.putFloat(46, shell.Y6(2));
        out.putFloat(50, shell.a1 != null ? shell.a1.getFloat("haptics", 1.0f) : 1.0f);
        int theme = shell.B4() ? 7 : shell.B4() ? 0 : shell.r; // B4 (theme 7, v50) is asked twice in the app
        out.put(54, (byte) (((theme & 7) << 1) | fullView));
        out.put(55, (byte) shell.R0());
        if (rects != null && rects.length >= 128) {
            for (int n = 0; n < 128; n++) {
                out.putFloat(n * 4 + 56, rects[n]);
            }
        }
        String game = d;
        out.putFloat(568, shell.n3(game));
        out.putFloat(572, shell.i3(game));
        out.putFloat(576, shell.k3(game)); // method k3
        int night = shell.a1.getBoolean("night", false) ? 1 : 0;
        int bits = night | ((shell.a1.getInt("color_filter", 0) & 7) << 1) | ((1 & shell.a1.getInt("cap_eye", 0)) << 4)
                | ((Math.round(shell.m3()) & 255) << 8);
        out.putInt(580, bits);
        SharedPreferences prefs = shell.a1;
        int own = game != null && !game.isEmpty() ? prefs.getInt("vcfg_" + game + "_hz", 0) : 0;
        float rate;
        if (own >= 60) {
            rate = own;
        } else {
            rate = new float[] {90.0f, 72.0f, 80.0f, 90.0f, 120.0f}[o.a.b(prefs, "refresh_rate", 0, 4, 0)];
        }
        out.putFloat(584, rate);
        out.putInt(588, Math.round(shell.r1));
        out.putFloat(592, shell.a1.getBoolean("adjust_height", false) ? 0.4f : 0.0f);
        boolean canWrite = false;
        try {
            canWrite = Settings.System.canWrite(shell.X0);
        } catch (Throwable ignored) {
        }
        float light;
        if (canWrite) {
            light = 1.0f; // the system brightness is used
        } else {
            light = Math.max(0.0f, Math.min(1.0f, shell.a1.getFloat("brightness", 1.0f))) * 0.7f + 0.3f;
        }
        out.putFloat(596, light);
        r(10, message);
    }

    // Writes the package of the connected game to files/shim_active, or deletes that file. (setShimActive)
    public static void u(String game) {
        try {
            J4 shell = J4.Z9;
            if (shell == null || shell.X0 == null) {
                return;
            }
            File file = new File(shell.X0.getFilesDir(), "shim_active");
            if (game != null && !game.isEmpty()) {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    out.write(game.getBytes(StandardCharsets.UTF_8));
                }
            } else {
                file.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    // Waits until this game may use the connection, then takes it and closes the old one. The game that the menu
    // expects (J4.k3) keeps it. False when the server or the socket ended. (takeConnection)
    public static boolean v(Socket socket, String game) throws InterruptedException {
        synchronized (k) {
            while (b && !socket.isClosed()) {
                Socket now = f;
                String expected = J4.Z9 == null ? null : J4.Z9.k3; // field k3
                boolean free = now == null || now.isClosed() || game.equals(d)
                        || (!game.isEmpty() && game.equals(expected))
                        || expected == null || !expected.equals(d);
                if (!free) {
                    k.wait(400L);
                    continue;
                }
                f = socket;
                if (now != null && now != socket) {
                    try {
                        now.close();
                    } catch (Throwable ignored) {
                    }
                }
                return true;
            }
            return false;
        }
    }

    // Waiting socket of a game: answers its number (message 9, number mixed with a fixed value), then holds the socket
    // open in l until the game closes it. (holdConnection)
    public static void w(Socket socket, String game, long number) throws IOException {
        try {
            byte[] answer = new byte[13];
            long fixed = 0x5a3f91c7b2e48d19L; // fixed 64-bit value of the handshake
            long mixed = number ^ fixed;
            mixed = (mixed ^ (mixed >>> 33)) * -49064778989728563L;
            mixed = (mixed ^ (mixed >>> 33)) * -4265267296055464877L;
            mixed ^= mixed >>> 33;
            ByteBuffer.wrap(answer).order(ByteOrder.LITTLE_ENDIAN).put((byte) 9).putInt(8).putLong(mixed);
            socket.getOutputStream().write(answer);
            l.put(game, socket);
            while (socket.getInputStream().read() >= 0) {
                // only waits for the end
            }
        } finally {
            l.remove(game, socket);
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
        }
    }
}
