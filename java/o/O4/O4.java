package o;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;

/** Threads of the friends list (T4), chosen by a; T4.L = running. Suggested name: FriendsThread. */
public final class O4 implements Runnable {
    public final int a;
    public final T4 b;

    // Keeps the friends list and the case number.
    public O4(T4 friends, int which) {
        this.a = which;
        this.b = friends;
    }

    // Runs the chosen thread.
    @Override
    public final void run() {
        T4 friends = this.b;
        switch (this.a) {
            case 0:
                decodePictures(friends);
                return;
            case 1:
                listen(friends);
                return;
            case 2:
                // Says hello in the local network every 3 seconds.
                while (friends.L) {
                    friends.i();
                    try {
                        Thread.sleep(3000L);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                return;
            case 3:
                // Server on port 41441; W3 case 6 answers each connection.
                try {
                    ServerSocket server = new ServerSocket();
                    friends.B0 = server;
                    server.setReuseAddress(true);
                    friends.B0.bind(new InetSocketAddress(41441));
                    while (friends.L) {
                        new Thread(new W3(friends, friends.B0.accept(), 6), "metulas-tcp-c").start();
                    }
                } catch (Throwable t) {
                    // ended
                }
                return;
            default:
                while (friends.L) {
                    try {
                        Thread.sleep(25000L);
                    } catch (InterruptedException e) {
                        return;
                    }
                    friends.U();
                }
        }
    }

    // Case 0 (inline in the original): decodes the newest received picture (w0) into D until none is left;
    // the screen is refreshed at most every 25 ms.
    private static void decodePictures(T4 friends) {
        try {
            while (true) {
                byte[] data = friends.w0;
                friends.w0 = null;
                if (data == null) {
                    return;
                }
                try {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                    Bitmap picture = BitmapFactory.decodeByteArray(data, 0, data.length, options);
                    if (picture == null || picture.isRecycled() || picture.getWidth() <= 0
                            || picture.getHeight() <= 0) {
                        continue;
                    }
                    synchronized (friends.B) {
                        friends.D = picture;
                    }
                    long now = System.currentTimeMillis();
                    friends.F = now;
                    if (now - friends.l0 >= 25L) {
                        friends.l0 = now;
                        friends.c.g();
                    }
                } catch (Throwable t) {
                    // next picture
                }
            }
        } finally {
            friends.x0.set(false);
            if (friends.w0 != null) {
                friends.f(friends.w0);
            }
        }
    }

    // Case 1 (inline in the original): receives messages of other headsets in the local network.
    private static void listen(T4 friends) {
        MulticastSocket socket = null;
        try {
            socket = new MulticastSocket(41440);
            socket.setReuseAddress(true);
            try {
                socket.joinGroup(InetAddress.getByName("239.255.41.44"));
            } catch (Throwable t) {
                // direct messages still arrive
            }
            DatagramPacket packet = new DatagramPacket(new byte[1024], 1024);
            while (friends.L) {
                socket.receive(packet);
                String text = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                friends.B(text, packet.getAddress() != null ? packet.getAddress().getHostAddress() : "");
            }
        } catch (Throwable t) {
            // ended
        }
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Throwable t) {
            // already closed
        }
    }
}
