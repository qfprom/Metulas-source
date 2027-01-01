package o;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** One connection to an MQTT server for P1. Suggested name: BrokerLink. */
public final class O1 {
    public final String a;             // host
    public final int b;
    public final int c;
    public volatile boolean d;
    public volatile Socket e;
    public volatile OutputStream f;
    public final Object g;             // lock for sending
    public int h;                      // last packet number
    public final P1 i;

    // Keeps the address; nothing is connected yet.
    public O1(P1 owner, String host, int first, int second) {
        this.i = owner;
        this.d = false;
        this.g = new Object();
        this.h = 1;
        this.a = host;
        this.b = first;
        this.c = second;
    }

    // Sends bytes if connected. Suggested name: send.
    public final void a(byte[] data) throws IOException {
        synchronized (this.g) {
            if (this.f != null) {
                this.f.write(data);
                this.f.flush();
            }
        }
    }

    // Sends an MQTT SUBSCRIBE (130) for one topic with quality 0. Suggested name: subscribe.
    public final void b(String topic) {
        try {
            byte[] name;
            int number;
            synchronized (this) {
                name = topic.getBytes(StandardCharsets.UTF_8);
                this.h = this.h % 65530 + 1;
                number = this.h;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(name.length + 9);
            out.write(130);
            P1.h(out, name.length + 5);
            out.write((number >> 8) & 255);
            out.write(number & 255);
            out.write((name.length >> 8) & 255);
            out.write(name.length & 255);
            out.write(name, 0, name.length);
            out.write(0);
            a(out.toByteArray());
        } catch (Throwable t) {
            // not sent
        }
    }
}
