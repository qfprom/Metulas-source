package o;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.media.ThumbnailUtils;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.util.Size;
import android.view.View;
import com.stormwiwormpi.metulas.PartyService;
import com.stormwiwormpi.metulas.ReturnService;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.net.BindException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

// Decompiled from o/D. Names are the obfuscated ones.
// Runnable for 19 jobs, chosen by a. Jobs 6 and 7 are the MQTT connection, job 8 the bridge to games, job 9
// the microphone guard.
public final class D implements Runnable {
    public final int a;
    public final Object b;

    // Keeps the values for run().
    public D(Object object, int n) {
        this.a = n;
        this.b = object;
    }

    // Serves one game connection: checks the hello, answers the challenge, then handles menu, pointer and picture
    // frames. Suggested name: serveBridge.
    private final void a() {
        Socket socket = (Socket) this.b;
        byte[] hello;
        int helloLength;
        try {
            // Frame: 1 byte type, 4 bytes length (little endian), payload.
            socket.setSoTimeout(5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            byte[] header = new byte[5];
            in.readFully(header);
            helloLength = ByteBuffer.wrap(header, 1, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
            if ((header[0] != 1 && header[0] != 20) || helloLength < 0 || helloLength > 4096) {
                throw new IOException("hello");
            }
            hello = new byte[helloLength];
            in.readFully(hello);
            socket.setSoTimeout(0);
            String name = helloLength > 8 ? new String(hello, 8, helloLength - 8, StandardCharsets.UTF_8).trim() : "";
            if (name.indexOf(58) > 0) { // 58 = ':'
                name = name.substring(0, name.indexOf(58));
            }
            if (header[0] == 20) {
                if (helloLength > 8) {
                    d2.w(socket, name, ByteBuffer.wrap(hello, 0, 8).order(ByteOrder.LITTLE_ENDIAN).getLong());
                }
                return;
            }
            if (!d2.v(socket, name)) {
                return;
            }
        } catch (Throwable failed) {
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
            return;
        }
        d2.c = true;
        d2.n = 0L;
        d2.w.set(0);
        d2.e = false;
        d2.d = null;
        d2.h();
        d2.g = true;
        boolean[] running = new boolean[]{true};
        int[] sentValue = new int[]{-1};
        Thread sender = new Thread(new a2(running, socket, new int[8], sentValue, new int[]{-1}, new int[8][], 0), "metulas-bridge-tx");
        sender.setDaemon(true);
        sender.start();
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            byte[] header = new byte[5];
            boolean helloHandled = false;
            while (d2.b && !socket.isClosed()) {
                int type;
                int length;
                byte[] data;
                if (!helloHandled) {
                    // The first round handles the hello that was read above.
                    type = 1;
                    helloHandled = true;
                    length = helloLength;
                    data = hello;
                } else {
                    in.readFully(header);
                    type = header[0] & 255;
                    length = ByteBuffer.wrap(header, 1, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
                    if (length < 0 || length > 8388608) {
                        break;
                    }
                    data = length > 0 ? new byte[length] : new byte[0];
                    if (length > 0) {
                        in.readFully(data);
                    }
                }
                J4 shell = J4.Z9;
                if (type == 1) { // hello: 8 byte challenge, then the package name
                    long challenge = 0L;
                    int offset = 0;
                    if (length >= 8) {
                        challenge = ByteBuffer.wrap(data, 0, 8).order(ByteOrder.LITTLE_ENDIAN).getLong();
                        offset = 8;
                    }
                    byte[] answer = new byte[8];
                    ByteBuffer answerBuffer = ByteBuffer.wrap(answer).order(ByteOrder.LITTLE_ENDIAN);
                    long mixed = challenge ^ 0x5a3f91c7b2e48d19L; // fixed handshake value
                    mixed = (mixed ^ (mixed >>> 33)) * -49064778989728563L;
                    mixed = (mixed ^ (mixed >>> 33)) * -4265267296055464877L;
                    answerBuffer.putLong(0, mixed ^ (mixed >>> 33));
                    d2.r(9, answer);
                    String game = new String(data, offset, Math.max(0, length - offset), StandardCharsets.UTF_8).trim();
                    int colon = game.indexOf(58);
                    if (colon > 0) {
                        game = game.substring(0, colon);
                    }
                    d2.d = game;
                    d2.u(game);
                    Log.w("Metulas", "OverlayBridgeServer: game with the menu connected -> " + game);
                    if (shell != null) {
                        shell.P5(new b2(0, game, shell));
                        int value = shell.Q0();
                        d2.p(shell.X0, value);
                        sentValue[0] = value;
                        d2.q(shell.X0);
                    }
                } else if (type == 2 && length >= 1) { // menu state: 0 closed, 2 go to Home, else open
                    int menuState = data[0] & 255;
                    if (menuState == 2) {
                        d2.e = false;
                        String game = d2.d;
                        Log.w("Metulas", "OverlayBridgeServer: v1 pause -> Home (" + game + ")");
                        if (shell != null) {
                            if (game != null && !game.isEmpty() && shell.X0 != null) {
                                ReturnService.e(shell.X0, game);
                            }
                            shell.P5(new b2(1, game, shell));
                        }
                    } else {
                        boolean open = menuState != 0;
                        d2.e = open;
                        Log.w("Metulas", "OverlayBridgeServer: in-game 3D menu -> " + (open ? "OPEN" : "CLOSED"));
                        if (shell != null) {
                            String game = d2.d;
                            CountDownLatch latch = new CountDownLatch(1);
                            shell.P5(new x0(shell, open, game, latch, 3));
                            try {
                                latch.await(200L, TimeUnit.MILLISECONDS);
                            } catch (InterruptedException ignored) {
                            }
                            d2.t(shell, d2.e);
                            if (open) {
                                d2.g = true;
                            }
                        }
                    }
                } else if (type == 3 && length >= 21) { // pointer input on a menu panel
                    ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                    int panel = buffer.getInt(0);
                    float x = buffer.getFloat(4);
                    float y = buffer.getFloat(8);
                    boolean pressed = data[12] != 0;
                    float scroll = buffer.getFloat(13);
                    if (shell != null && d2.e) {
                        int result = shell.o6(panel, x, y, pressed, scroll);
                        if (result != 0) {
                            byte[] reply = new byte[8];
                            ByteBuffer replyBuffer = ByteBuffer.wrap(reply).order(ByteOrder.LITTLE_ENDIAN);
                            replyBuffer.putInt(0, result);
                            SharedPreferences prefs = shell.a1;
                            float haptics = 1.0f;
                            if (prefs != null) {
                                haptics = prefs.getFloat("haptics", 1.0f);
                            }
                            replyBuffer.putFloat(4, haptics);
                            d2.r(14, reply);
                        }
                    }
                } else if (type == 18 && length >= 18) { // six values for shell.o6.b
                    ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                    if (shell != null) {
                        // UNSURE: meaning of the six values; order is exact
                        shell.o6.b = new float[]{
                            buffer.getFloat(0), buffer.getFloat(4), buffer.getFloat(8), buffer.getFloat(12),
                            (float) data[16], (float) data[17]
                        };
                    }
                } else if (type == 30) { // data for the web room (v5)
                    v5 room = shell == null ? null : shell.d0;
                    if (room != null) {
                        room.i(ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN));
                    }
                } else if (type == 4) {
                    if (shell != null && d2.e) {
                        shell.P5(new z0(shell, 3));
                    }
                } else if (type == 5) { // goodbye
                    break;
                } else if (type == 7 && length >= 8) {
                    ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                    int first = buffer.getInt(0);
                    int second = buffer.getInt(4);
                    if (shell != null) {
                        shell.P5(new c2(shell, first, second, 0));
                        d2.g = true;
                    }
                } else if (type == 20 && length >= 5) { // picture from the game, RGBA
                    int flags = data[0];
                    int width = (data[1] & 255) | ((data[2] & 255) << 8);
                    int height = (data[3] & 255) | ((data[4] & 255) << 8);
                    int size = width * height * 4;
                    if (shell != null && width > 0 && height > 0 && length >= size + 5) {
                        byte[] pixels = new byte[size];
                        System.arraycopy(data, 5, pixels, 0, size);
                        if ((flags & 8) != 0) { // card picture of the running game
                            String game = d2.d;
                            try {
                                Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                                bitmap.copyPixelsFromBuffer(ByteBuffer.wrap(pixels, 0, size));
                                shell.F4 = bitmap;
                                shell.G4 = game;
                                shell.P5(new z0(shell, 17));
                            } catch (Throwable ignored) {
                            }
                        }
                        if ((flags & 4) != 0) { // screenshot
                            o0 capture = shell.c1;
                            if (capture != null) {
                                String game = d2.d;
                                if (game == null || game.isEmpty()) {
                                    game = capture.a.getPackageName();
                                }
                                new Thread(new m0(capture, width, height, pixels, game), "v44-photo").start();
                            }
                        }
                        if ((flags & 1) != 0) {
                            shell.m5(pixels, width, height);
                        }
                        if ((flags & 2) != 0) {
                            shell.o5(pixels, width, height);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        // The smali has this block twice: once after a normal end, once after an error. Both are equal.
        running[0] = false;
        sender.interrupt();
        boolean current;
        synchronized (d2.k) {
            current = d2.f == socket;
            if (current) {
                d2.f = null;
            }
        }
        if (current) {
            d2.c = false;
            d2.e = false;
            d2.d = null;
            d2.u(null);
            d2.h();
            J4 shell = J4.Z9;
            if (shell != null && shell.d0 != null) {
                shell.d0.g(null, false);
            }
            if (shell != null) {
                shell.P5(new z0(shell, 6));
            }
        }
        synchronized (d2.k) {
            d2.k.notifyAll();
        }
        try {
            socket.close();
        } catch (Throwable ignored) {
        }
        Log.w("Metulas", "OverlayBridgeServer: game with the menu disconnected");
    }

    // Runs job a.
    public final void run() {
        D dObj = this;
        int n = 8;
        long time = 1500L;
        int n29 = 0;
        int n20 = 1;
        switch (dObj.a) {
            case 0: { // close the browser keyboard helper after a while (UNSURE)
                H hObj2 = ((E)dObj.b).a;
                if (!hObj2.l && hObj2.k == null) {
                    b bObj = hObj2.c;
                    if (!bObj.c()) {
                        ((k0)bObj.b).h(5);
                    }
                }
                return;
            }
            case 1: { // restart a helper of k0
                H hObj = ((G)dObj.b).a;
                hObj.r = false;
                hObj.g();
                return;
            }
            case 2: { // ask for the permissions k0.r, request code 7741
                k0 k0Obj = (k0)dObj.b;
                k0Obj.getClass();
                J4.H5(25000L);
                String[] strings = k0.r;
                Activity activity = k0Obj.c;
                activity.requestPermissions(strings, 7741);
                return;
            }
            case 3: { // close an HTTP connection
                try {
                    ((HttpURLConnection) this.b).disconnect();
                } catch (Throwable ignored) {
                }
                return;
            }
            case 4: { // run n1.a
                ((n1)dObj.b).a();
                return;
            }
            case 5: { // scan screenshots and videos
                N1 gallery = (N1) this.b;
                ArrayList found = new ArrayList();
                File[] folders = N1.a();
                for (int i = 0; i < 4; i++) {
                    File[] files = folders[i].listFiles();
                    if (files == null) {
                        continue;
                    }
                    for (File file : files) {
                        String name = file.getName().toLowerCase();
                        boolean picture = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
                        boolean video = name.endsWith(".mp4");
                        if (picture || video) {
                            E1 item = new E1();
                            item.a = file;
                            item.b = video;
                            item.c = file.lastModified();
                            found.add(item);
                        }
                    }
                }
                Collections.sort(found, new n(5));
                // keep thumbnails and lengths that were loaded before
                for (int i = 0; i < found.size(); i++) {
                    E1 item = (E1) found.get(i);
                    Iterator old = gallery.b.iterator();
                    while (old.hasNext()) {
                        E1 before = (E1) old.next();
                        if (before.a.equals(item.a)) {
                            item.e = before.e;
                            item.d = before.d;
                            break;
                        }
                    }
                }
                gallery.b = found;
                gallery.c = false;
                gallery.a.run();
                for (int i = 0; i < found.size(); i++) {
                    E1 item = (E1) found.get(i);
                    if (item.e != null) {
                        continue;
                    }
                    try {
                        if (item.b) {
                            item.e = ThumbnailUtils.createVideoThumbnail(item.a, new Size(360, 360), null);
                            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                            retriever.setDataSource(item.a.getPath());
                            String duration = retriever.extractMetadata(9); // 9 = METADATA_KEY_DURATION
                            item.d = duration == null ? 0L : Long.parseLong(duration);
                            retriever.release();
                        } else {
                            item.e = ThumbnailUtils.createImageThumbnail(item.a, new Size(360, 360), null);
                        }
                    } catch (Exception ignored) {
                    }
                    gallery.a.run();
                }
                return;
            }
            case 6: { // MQTT: one broker connection, with reconnect
                O1 link = (O1) this.b;
                Process.setThreadPriority(4);
                try {
                    Thread.sleep((long) link.c * 400L + 250L);
                } catch (InterruptedException ignored) {
                }
                int failures = 0;
                while (link.i.e) {
                    try {
                        // Plain TCP, no TLS.
                        Socket socket = new Socket();
                        socket.setTcpNoDelay(true);
                        socket.setKeepAlive(true);
                        socket.connect(new InetSocketAddress(link.a, link.b), 7000);
                        socket.setSoTimeout(60000);
                        link.e = socket;
                        link.f = socket.getOutputStream();
                        DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream(), 65536));
                        // MQTT 3.1.1 CONNECT: clean session, keep alive 40 s, no user name, no password
                        String clientId = link.i.a + "_" + link.c + "_" + Integer.toHexString(new Random().nextInt(0xfffff));
                        byte[] id = clientId.getBytes(StandardCharsets.UTF_8);
                        ByteArrayOutputStream connect = new ByteArrayOutputStream(id.length + 16);
                        connect.write(16);
                        P1.h(connect, id.length + 12);
                        connect.write(new byte[]{0, 4, 77, 81, 84, 84, 4, 2, 0, 40}, 0, 10);
                        connect.write((id.length >> 8) & 255);
                        connect.write(id.length & 255);
                        connect.write(id, 0, id.length);
                        link.a(connect.toByteArray());
                        int type = in.readUnsignedByte();
                        int length = 0;
                        int factor = 1;
                        int part;
                        do {
                            part = in.readUnsignedByte();
                            length = (part & 127) * factor + length;
                            factor = factor * 128;
                        } while ((part & 128) != 0);
                        byte[] answer = new byte[length];
                        in.readFully(answer);
                        if ((type & 240) != 32 || length < 2 || answer[1] != 0) {
                            throw new IOException("connack refused");
                        }
                        link.d = true;
                        // From here on the failure count restarts at 0 (an error below counts as the first failure).
                        failures = 0;
                        Iterator topics = link.i.c.iterator();
                        while (topics.hasNext()) {
                            link.b((String) topics.next());
                        }
                        e2 listener = link.i.b;
                        if (listener != null) {
                            try {
                                listener.a();
                            } catch (Throwable ignored) {
                            }
                        }
                        P1.a(link.i, link); // send the waiting inbox messages
                        while (link.i.e && link.d) {
                            int packet = in.readUnsignedByte();
                            int size = 0;
                            int multiplier = 1;
                            int digit;
                            do {
                                digit = in.readUnsignedByte();
                                size = size + (digit & 127) * multiplier;
                                multiplier = multiplier * 128;
                            } while ((digit & 128) != 0);
                            byte[] data = size > 0 ? new byte[size] : new byte[0];
                            if (size > 0) {
                                in.readFully(data);
                            }
                            if (((packet >> 4) & 15) != 3 || size < 2) { // 3 = PUBLISH
                                continue;
                            }
                            int topicLength = ((data[0] & 255) << 8) | (data[1] & 255);
                            int offset = topicLength + 2;
                            if (offset > size) {
                                continue;
                            }
                            String topic = new String(data, 2, topicLength, StandardCharsets.UTF_8);
                            offset = offset + (((packet >> 1) & 3) > 0 ? 2 : 0); // packet id when QoS > 0
                            if (offset > size) {
                                continue;
                            }
                            int payloadLength = size - offset;
                            byte[] payload = new byte[payloadLength];
                            System.arraycopy(data, offset, payload, 0, payloadLength);
                            boolean retained = (packet & 1) != 0;
                            // P1.b: true when the same message already came in through another broker
                            if (link.i.b != null && !P1.b(link.i, topic, payload, retained)) {
                                try {
                                    link.i.b.f(topic, payload, retained);
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                        link.d = false;
                        Socket old = link.e;
                        link.e = null;
                        link.f = null;
                        if (old != null) {
                            try {
                                old.close();
                            } catch (Throwable ignored) {
                            }
                        }
                        failures = 0;
                    } catch (Throwable error) {
                        failures++;
                        link.d = false;
                        Socket old = link.e;
                        link.e = null;
                        link.f = null;
                        if (old != null) {
                            try {
                                old.close();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    if (link.i.e) {
                        try {
                            Thread.sleep(Math.min(15000L, (long) failures * 1500L + 1500L));
                        } catch (InterruptedException stop) {
                            return;
                        }
                    }
                }
                return;
            }
            case 7: { // MQTT: PINGREQ every 20 s
                P1 client = (P1) this.b;
                while (client.e) {
                    try {
                        Thread.sleep(20000L);
                    } catch (InterruptedException stop) {
                        return;
                    }
                    Iterator links = client.d.iterator();
                    while (links.hasNext()) {
                        O1 link = (O1) links.next();
                        if (!link.d) {
                            continue;
                        }
                        try {
                            link.a(new byte[]{-64, 0}); // 0xC0 0x00 = PINGREQ
                        } catch (Throwable failed) {
                            link.d = false;
                            Socket old = link.e;
                            link.e = null;
                            link.f = null;
                            if (old != null) {
                                try {
                                    old.close();
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    }
                }
                return;
            }
            case 8: { // bridge to a game (OverlayBridgeServer)
                dObj.a();
                return;
            }
            case 9: { // microphone guard
                PartyService service = (PartyService) this.b;
                AudioManager audio = (AudioManager) service.getSystemService("audio");
                while (PartyService.j == service) {
                    try {
                        if (PartyService.k) {
                            if (audio != null && !audio.isMicrophoneMute()) {
                                audio.setMicrophoneMute(true);
                            }
                            synchronized (PartyService.l) {
                                PartyService.l.wait(1200L);
                            }
                        } else {
                            synchronized (PartyService.l) {
                                PartyService.l.wait(60000L);
                            }
                        }
                    } catch (InterruptedException stop) {
                        return;
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            case 10: { // hide a view
                ((View)dObj.b).setVisibility(8);
                return;
            }
            case 11: { // release a player
                ((V4)dObj.b).b.release();
                return;
            }
            case 12: { // stop a thread
                e eObj = (e)dObj.b;
                eObj.d = false;
                eObj.b.interrupt();
                return;
            }
            case 13: { // forget a name after 4 s
                try {
                    Thread.sleep(4000L);
                } catch (InterruptedException ignored) {
                }
                W4.e.remove((String) this.b);
                return;
            }
            case 14: { // reset a value
                ((l5)dObj.b).i = 0.0;
                return;
            }
            case 15: { // call Y0.j
                Y0.j(((V0)dObj.b));
                return;
            }
            case 16: { // restart the web room if it is needed
                t5 t5Obj = (t5)dObj.b;
                v5 room = t5Obj.a;
                if (room.s == null && !room.e) {
                    v5 room2 = t5Obj.a;
                    if (room2.r != null) {
                        room2.l();
                    }
                }
                return;
            }
            case 17: { // web share server
                K5 share = (K5) this.b;
                int portIndex = 0;
                while (share.p) {
                    try {
                        try (ServerSocket server = new ServerSocket()) {
                            server.setReuseAddress(true);
                            int[] ports = K5.y;
                            server.bind(new InetSocketAddress(ports[portIndex]));
                            if (share.u == null) {
                                share.u = share.b();
                            }
                            share.s = ports[portIndex];
                            share.i = null;
                            share.r = server;
                            share.m.run();
                            while (share.p) {
                                K5.l(new W3(share, server.accept(), 17), "webshare-page");
                            }
                        }
                    } catch (BindException busy) {
                        portIndex = (portIndex + 1) % 3;
                        if (portIndex == 0) {
                            SystemClock.sleep(1500L);
                        }
                    } catch (Exception error) {
                        if (share.p) {
                            share.i = a.m("The page couldn\'t be started: ", error.getMessage());
                            share.m.run();
                            SystemClock.sleep(2500L);
                        }
                    }
                }
                return;
            }
            default: { // 18 call J5.a when the bridge is free
                J5 j5Obj = (J5)dObj.b;
                j5Obj.getClass();
                if (!d2.f()) {
                    j5Obj.a();
                }
                return;
            }
        }
    }
}
