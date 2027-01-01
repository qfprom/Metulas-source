package o;

import android.util.Log;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.util.Arrays;

// Decompiled from o/L4. Names are the obfuscated ones.
// Runnable with the two call threads.
public final class L4 implements Runnable {
    public final int a;
    public final T4 b;
    public final int c;
    public final String d;

    // Keeps the values for run().
    public L4(T4 social, int n, String text, int n2) {
        this.a = n2;
        this.b = social;
        this.c = n;
        this.d = text;
    }

    // 0: heartbeat and timeout (CALL_HB every 2.5 s). 1: UDP receiver on port 41442: STUN, hole punching, screen
    // parts and voice.
    public final void run() {
        if (this.a == 0) {
            T4 social = this.b;
            int session = this.c;
            String peer = this.d;
            long lastSent = 0L;
            while (social.L && social.M && social.R == session) {
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException stop) {
                    return;
                }
                long now = System.currentTimeMillis();
                R4 person = (R4) social.f.get(peer);
                if (now - lastSent >= 2500L) {
                    String directUdp = now - social.S < 5000L ? "1" : "0";
                    if (person != null) {
                        social.l0(person, a.j("CALL_HB|", social.d, "|", T4.b0(social.P()), "|").append(directUdp).toString());
                    }
                    if (social.n()) {
                        social.g0(T4.Q0.length, T4.Q0);
                    }
                    lastSent = now;
                }
                if (!social.w) { // not answered yet: give up after 60 s
                    if (now - social.e0 > 60000L && social.s == null && social.r != null) {
                        social.p();
                        return;
                    }
                } else {
                    long lastSign = social.e0;
                    if (!social.f0 && person != null) {
                        lastSign = Math.max(lastSign, person.g);
                    }
                    long limit = social.f0 ? 18000L : 70000L;
                    if (now - lastSign > limit) {
                        Log.w("Metulas", "call: peer vanished, ending call");
                        social.p();
                        return;
                    }
                }
            }
            return;
        }
        T4 social = this.b;
        int session = this.c;
        String peer = this.d;
        DatagramSocket socket = null;
        try {
            try {
                socket = new DatagramSocket(null);
                socket.setReuseAddress(true);
                socket.bind(new InetSocketAddress(41442));
            } catch (Throwable busy) {
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (Throwable ignored) {
                    }
                }
                socket = new DatagramSocket();
            }
            socket.setSoTimeout(500);
            social.C0 = socket;
            new Thread(new h(social, session, socket, 11), "metulas-stun").start();
            if (social.Y != null && social.Z > 0 && peer != null && peer.equals(social.X)) {
                social.K(social.Y, social.Z, session);
            }
            byte[] data = new byte[1536];
            DatagramPacket packet = new DatagramPacket(data, 1536);
            while (social.L && social.M && social.R == session) {
                try {
                    socket.receive(packet);
                    int length = packet.getLength();
                    if (length <= 0) {
                        continue;
                    }
                    String[] mapped = T4.Q(length, data);
                    if (mapped != null) { // STUN answer: own public address
                        int port = Integer.parseInt(mapped[1]);
                        boolean changed = !mapped[0].equals(social.U) || port != social.V;
                        social.U = mapped[0];
                        social.V = port;
                        if (changed) {
                            social.k0(true);
                        }
                    } else if (T4.O(length, data, T4.K0)) { // MTPUNCH1, answer MTPUNCH2
                        InetAddress address = packet.getAddress();
                        int port = packet.getPort();
                        if (address != null && port > 0) {
                            social.a0 = address;
                            social.Y = address.getHostAddress();
                            social.Z = port;
                            social.T = System.currentTimeMillis();
                            try {
                                socket.send(new DatagramPacket(T4.L0, T4.L0.length, address, port));
                            } catch (Throwable ignored) {
                            }
                        }
                    } else if (T4.O(length, data, T4.L0)) { // MTPUNCH2, answer MTPUNCH3 and MTSA
                        InetAddress address = packet.getAddress();
                        int port = packet.getPort();
                        if (address != null && port > 0) {
                            social.a0 = address;
                            social.Y = address.getHostAddress();
                            social.Z = port;
                            social.T = System.currentTimeMillis();
                            social.b0 = true;
                            try {
                                socket.send(new DatagramPacket(T4.M0, T4.M0.length, address, port));
                            } catch (Throwable ignored) {
                            }
                            try {
                                socket.send(new DatagramPacket(T4.Q0, T4.Q0.length, address, port));
                            } catch (Throwable ignored) {
                            }
                        }
                    } else if (T4.O(length, data, T4.M0)) { // MTPUNCH3, answer MTSA
                        InetAddress address = packet.getAddress();
                        int port = packet.getPort();
                        if (address != null && port > 0) {
                            social.a0 = address;
                            social.Y = address.getHostAddress();
                            social.Z = port;
                            social.T = System.currentTimeMillis();
                            social.b0 = true;
                            try {
                                socket.send(new DatagramPacket(T4.Q0, T4.Q0.length, address, port));
                            } catch (Throwable ignored) {
                            }
                        }
                    } else if (T4.O(length, data, T4.N0)) { // MTKEEP01
                        social.T = System.currentTimeMillis();
                        social.e0 = social.T;
                    } else if (T4.F(length, data, T4.Q0)) { // MTSA: peer takes screen parts over UDP
                        social.g0 = true;
                        social.S = System.currentTimeMillis();
                        social.e0 = social.S;
                    } else if (T4.F(length, data, T4.P0)) { // MTSC: one part of a screen picture
                        social.g0 = true;
                        social.S = System.currentTimeMillis();
                        social.e0 = social.S;
                        social.D(length, data);
                    } else if (social.M) { // everything else is voice
                        long now = System.currentTimeMillis();
                        social.S = now;
                        social.e0 = now;
                        if (social.Y != null && packet.getAddress() != null && social.Y.equals(packet.getAddress().getHostAddress())) {
                            social.a0 = packet.getAddress();
                            social.Z = packet.getPort();
                            social.T = now;
                        }
                        byte[] pcm;
                        if (T4.F(length, data, T4.O0) && length > 4) { // MTHD: 24 kHz, 16-bit PCM
                            social.O = true;
                            pcm = Arrays.copyOfRange(data, 4, length);
                        } else { // no marker: 16 kHz PCM, raised to 24 kHz
                            pcm = T4.Z(length, data);
                        }
                        social.A0(pcm.length, pcm);
                        while (!social.v0.offer(pcm)) {
                            social.v0.poll();
                        }
                    }
                } catch (SocketTimeoutException ignored) {
                }
            }
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
            if (social.C0 == socket) {
                social.C0 = null;
            }
        } catch (Throwable error) {
            if (socket != null) {
                try {
                    socket.close();
                } catch (Throwable ignored) {
                }
            }
            if (social.C0 == socket) {
                social.C0 = null;
            }
        }
    }
}
