package o;

import java.io.ByteArrayOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * MQTT client that uses three public servers at the same time. Suggested name: MqttPool. j=servers, a=client id, b=listener, c=topics, d=connections,
 * e=running, f/g/h=ring of message hashes, times and position, i=messages waiting for a connection.
 * Same name for a field and a method: a, b, c, d, e, f, g, h. Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class P1 {
    public static final String[][] j;
    public final String a;
    public final e2 b;
    public final CopyOnWriteArraySet c;
    public final CopyOnWriteArrayList d;
    public volatile boolean e;
    public final long[] f;
    public final long[] g;
    public int h;
    public final ArrayDeque i;

    // Fills the server list.
    static {
        P1.j = new String[][]{new String[]{"test.mosquitto.org", "1883"}, new String[]{"broker.emqx.io", "1883"}, new String[]{"broker.hivemq.com", "1883"}};
    }

    // Starts one thread for each server and a ping thread.
    public P1(String clientId, e2 listener) {
        this.c = new CopyOnWriteArraySet();
        this.d = new CopyOnWriteArrayList();
        this.e = true;
        this.f = new long[768];
        this.g = new long[768];
        this.h = 0;
        this.i = new ArrayDeque();
        this.a = clientId;
        this.b = listener;
        for (int n = 0; n < 3; n++) {
            String[] server = P1.j[n];
            O1 conn = new O1(this, server[0], Integer.parseInt(server[1]), n);
            this.d.add(conn);
            (new Thread(new D(conn, 6), a.f("metulas-mqtt-", n))).start();
        }
        (new Thread(new D(this, 7), "metulas-mqtt-ping")).start();
    }

    // Sends the waiting messages that are not older than 45 s to a new connection. Suggested name: flushPending.
    public static void a(P1 self, O1 conn) {
        self.getClass();
        long now = System.currentTimeMillis();
        ArrayList list = new ArrayList();
        ArrayDeque queue = self.i;
        synchronized (queue) {
            while (!self.i.isEmpty()) {
                list.add((Object[]) self.i.pollFirst());
            }
        }
        int count = list.size();
        int n = 0;
        while (n < count) {
            Object item = list.get(n);
            n++;
            Object[] entry = (Object[]) item;
            if (now - ((Long) entry[1]).longValue() <= 45000L) {
                try {
                    conn.a((byte[]) entry[0]);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    // True when the same message was seen in the last 20 s (p3) or 4 s; the servers deliver each message three times. Suggested name: isDuplicate.
    public static boolean b(P1 self, String topic, byte[] payload, boolean longWindow) {
        self.getClass();
        long topicHash = 0x14650fb0739d0383L;
        for (int k = 0; k < topic.length(); k++) {
            topicHash = (topicHash ^ (long) topic.charAt(k)) * 1099511628211L;
        }
        long hash = topicHash ^ (long) payload.length * 0x9e3779b97f4a7c15L;
        int step = Math.max(1, payload.length / 96);
        int pos = 0;
        while (pos < payload.length) {
            hash = (hash ^ (long) (payload[pos] & 0xff)) * 1099511628211L;
            pos += step;
        }
        if (payload.length > 0) {
            hash = ((long) (payload[payload.length - 1] & 0xff) ^ hash) * 1099511628211L;
        }
        long now = System.currentTimeMillis();
        long window = longWindow ? 20000L : 4000L;
        long[] lock = self.f;
        synchronized (lock) {
            int n = 0;
            long[] hashes;
            while (true) {
                hashes = self.f;
                if (n >= hashes.length) {
                    break;
                }
                if (hashes[n] == hash && now - self.g[n] < window) {
                    return true;
                }
                n++;
            }
            int slot = self.h;
            hashes[slot] = hash;
            self.g[slot] = now;
            self.h = (slot + 1) % hashes.length;
            return false;
        }
    }

    // Writes an MQTT variable length number. Suggested name: writeVarInt.
    public static void h(ByteArrayOutputStream out, int value) {
        do {
            int digit = value % 128;
            value /= 128;
            if (value > 0) {
                digit |= 0x80;
            }
            out.write(digit);
        } while (value > 0);
    }

    // True when at least one server is connected. Suggested name: isConnected.
    public final boolean c() {
        Iterator conns = this.d.iterator();
        while (conns.hasNext()) {
            if (((O1) conns.next()).d) {
                return true;
            }
        }
        return false;
    }

    // Publishes a text as UTF-8. Suggested name: publish.
    public final void d(String topic, String text, boolean retain) {
        this.e(topic, text.getBytes(StandardCharsets.UTF_8), retain);
    }

    // Publishes bytes: /screen/ to one server, /voice/ to two, all others to every server. Messages for /inbox/ wait (at most 60) when no server is
    // connected. Suggested name: publish.
    public final void e(String topic, byte[] payload, boolean retain) {
        if (topic == null) {
            return;
        }
        if (payload == null) {
            return;
        }
        byte[] bytes = topic.getBytes(StandardCharsets.UTF_8);
        int maxServers = 2;
        int length = bytes.length + 2 + payload.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream(length + 5);
        out.write(retain ? 49 : 48);
        P1.h(out, length);
        out.write(bytes.length >> 8 & 0xff);
        out.write(bytes.length & 0xff);
        out.write(bytes, 0, bytes.length);
        out.write(payload, 0, payload.length);
        byte[] packet = out.toByteArray();
        if (topic.contains("/screen/")) {
            maxServers = 1;
        } else if (!topic.contains("/voice/")) {
            maxServers = 99;
        }
        Iterator conns = this.d.iterator();
        boolean sent = false;
        int sentCount = 0;
        while (conns.hasNext()) {
            O1 conn = (O1) conns.next();
            if (conn.d && sentCount < maxServers) {
                try {
                    conn.a(packet);
                    sentCount++;
                    sent = true;
                } catch (Throwable ignored) {
                    conn.d = false;
                    Socket socket = conn.e;
                    conn.e = null;
                    conn.f = null;
                    if (socket != null) {
                        try {
                            socket.close();
                        } catch (Throwable ignored2) {
                        }
                    }
                }
            }
        }
        if (sent) {
            return;
        }
        if (!topic.contains("/inbox/")) {
            return;
        }
        ArrayDeque queue = this.i;
        synchronized (queue) {
            while (this.i.size() >= 60) {
                this.i.pollFirst();
            }
            this.i.addLast(new Object[]{packet, Long.valueOf(System.currentTimeMillis())});
            return;
        }
    }

    // Subscribes to a topic on all servers. Suggested name: subscribe.
    public final void f(String topic) {
        if (topic == null) {
            return;
        }
        if (topic.isEmpty()) {
            return;
        }
        this.c.add(topic);
        Iterator conns = this.d.iterator();
        while (conns.hasNext()) {
            O1 conn = (O1) conns.next();
            if (conn.d) {
                conn.b(topic);
            }
        }
    }

    // Ends a subscription: sends an MQTT UNSUBSCRIBE packet (162) to each server. Suggested name: unsubscribe.
    public final void g(String topic) {
        if (topic == null) {
            return;
        }
        if (topic.isEmpty()) {
            return;
        }
        this.c.remove(topic);
        Iterator conns = this.d.iterator();
        while (conns.hasNext()) {
            O1 conn = (O1) conns.next();
            if (conn.d) {
                byte[] bytes;
                try {
                    bytes = topic.getBytes(StandardCharsets.UTF_8);
                } catch (Throwable ignored) {
                    continue;
                }
                int packetId;
                synchronized (conn) {
                    packetId = conn.h % 65530 + 1;
                    conn.h = packetId;
                }
                try {
                    int length = bytes.length;
                    ByteArrayOutputStream out = new ByteArrayOutputStream(length + 8);
                    out.write(162);
                    P1.h(out, length + 4);
                    out.write(packetId >> 8 & 0xff);
                    out.write(packetId & 0xff);
                    out.write(bytes.length >> 8 & 0xff);
                    out.write(bytes.length & 0xff);
                    out.write(bytes, 0, bytes.length);
                    conn.a(out.toByteArray());
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
