package o;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/**
 * One browser that shares its screen to the headset through a WebSocket. Suggested name: WebShareClient. a=socket, b=input, c=output, d=decoder lock,
 * e=video decoder, f=surface of the decoder, g=MIME type, h/i=video width/height, j=waiting for a key frame, k=closed, l=owns the "live:pc" player,
 * m=audio output, n=audio rate, o=audio channels, p=start time, q=unused here, r=picture count, s=server.
 * Same name for a field and a method: a, b, c, d, e, f, g. Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class J5 {
    public final Socket a;
    public final DataInputStream b;
    public final OutputStream c;
    public final Object d;
    public MediaCodec e;
    public Surface f;
    public String g;
    public int h;
    public int i;
    public volatile boolean j;
    public volatile boolean k;
    public volatile boolean l;
    public volatile AudioTrack m;
    public int n;
    public int o;
    public long p;
    public int q;
    public int r;
    public final K5 s;

    // Stores the socket and its streams.
    public J5(K5 server, Socket socket, DataInputStream in, OutputStream out) {
        this.s = server;
        this.d = new Object();
        this.g = "video/avc";
        this.j = true;
        this.p = SystemClock.uptimeMillis();
        this.a = socket;
        this.b = in;
        this.c = out;
    }

    // Stops and releases the video decoder. Suggested name: releaseDecoder.
    public final void a() {
        Object lock = this.d;
        MediaCodec decoder;
        synchronized (lock) {
            decoder = this.e;
            this.e = null;
            this.j = true;
            if (decoder == null) {
                return;
            }
        }
        try {
            decoder.stop();
        } catch (Exception ignored) {
        }
        try {
            decoder.release();
            return;
        } catch (Exception ignored) {
            return;
        }
    }

    // Closes this client: decoder, live player and sound. Suggested name: close.
    public final void b() {
        this.k = true;
        this.a();
        if (this.l && this.s.l.c("live:pc")) {
            this.s.l.g();
        }
        AudioTrack track = this.m;
        this.m = null;
        if (track == null) {
            return;
        }
        try {
            track.pause();
            track.flush();
            track.release();
            return;
        } catch (Exception ignored) {
            return;
        }
    }

    // Takes the PC name from a message, at most 40 characters. Suggested name: readName.
    public final void c(JSONObject msg) {
        String name = msg.optString("name", "PC").replaceAll("\\p{Cntrl}", " ");
        K5 server = this.s;
        if (name.length() > 40) {
            name = name.substring(0, 40);
        }
        server.h = name;
    }

    // Makes sure that a decoder runs on the current surface; the surface is the PC window or the "live:pc" player. Returns false when no picture can be
    // shown. Suggested name: ensureDecoder.
    public final boolean d() {
        if (this.s.q) {
            return false;
        }
        if (this.h == 0) {
            return false;
        }
        Surface surface;
        L1: {
            L2: {
                if (d2.f()) {
                    int width = this.h;
                    int height = this.i;
                    synchronized (d2.class) {
                        J4 menu = J4.Z9;
                        String targetPackage = d2.d;
                        if (targetPackage != null && menu != null && width >= 16 && height >= 16) {
                            if (d2.p == 0L || width != d2.s || height != d2.t) {
                                d2.r = null;
                                d2.s = width;
                                d2.t = height;
                                long token;
                                do {
                                    token = d2.m.nextLong();
                                } while (token == 0L);
                                try {
                                    menu.X0.grantUriPermission(targetPackage, Uri.parse("content://com.stormwiwormpi.metulas.windows/steam"), 1);
                                } catch (Throwable ignored) {
                                }
                                d2.q = SystemClock.uptimeMillis();
                                d2.p = token;
                            }
                            surface = d2.r;
                            break L1;
                        }
                    }
                } else {
                    if (!this.s.l.c("live:pc")) {
                        if (this.s.l.l != null) {
                            break L2;
                        }
                        n1 player = this.s.l;
                        D onReady = new D(this, 18);
                        synchronized (player) {
                            player.c = player.c + 1;
                        }
                        player.e = false;
                        player.d = false;
                        player.s = 0L;
                        player.q = 0;
                        player.p = 0;
                        player.x = false;
                        player.K = false;
                        player.l = "live:pc";
                        player.f = true;
                        player.a.post(new O(player, onReady, 9));
                        this.l = true;
                    }
                    n1 player2 = this.s.l;
                    if (player2.K) {
                        surface = player2.t;
                        break L1;
                    }
                }
            }
            surface = null;
        }
        if (surface == null) {
            return false;
        }
        if (!surface.isValid()) {
            return false;
        }
        if (this.e != null) {
            if (surface == this.f) {
                return true;
            }
            this.s.f = 0;
            try {
                this.e.setOutputSurface(surface);
                this.f = surface;
                return true;
            } catch (Exception ignored) {
                this.a();
                return false;
            }
        }
        try {
            MediaCodec decoder = MediaCodec.createDecoderByType(this.g);
            MediaFormat format = MediaFormat.createVideoFormat(this.g, this.h, this.i);
            format.setInteger("priority", 0);
            format.setInteger("frame-rate", 60);
            format.setInteger("operating-rate", 60);
            format.setInteger("max-input-size", Math.max(1048576, this.h * this.i));
            if (Build.VERSION.SDK_INT >= 30) {
                format.setInteger("low-latency", 1);
            }
            format.setInteger("vendor.qti-ext-dec-low-latency.enable", 1);
            format.setInteger("vendor.qti-ext-dec-picture-order.enable", 1);
            decoder.configure(format, surface, null, 0);
            decoder.start();
            this.e = decoder;
            this.f = surface;
            this.j = true;
            this.s.f = 0;
            K5.l(new W3(this, decoder, 18), "webshare-show");
            return true;
        } catch (Exception exception) {
            this.s.i = "This headset can\'t show the browser\'s video.";
            Log.w("WebShare", "decoder", exception);
            return false;
        }
    }

    // Reads WebSocket frames until the browser closes. Text frames are JSON commands, binary frames start with 'v' (picture) or 'a' (sound). Suggested name:
    // readLoop.
    public final void e() throws Exception {
        this.g("{\"t\":\"ok\"}");
        this.f();
        this.s.b = true;
        this.s.m.run();
        byte[] buf = new byte[0];
        while (!this.k) {
            int b0 = this.b.readUnsignedByte();
            int b1 = this.b.readUnsignedByte();
            int opcode = b0 & 0xf;
            long len = (long) (b1 & 0x7f);
            if (len == 126L) {
                len = (long) this.b.readUnsignedShort();
            } else if (len == 127L) {
                len = this.b.readLong();
            }
            if ((b1 & 0x80) == 0 || (b0 & 0x80) == 0 || len < 0L || len > 24000000L) {
                throw new EOFException();
            }
            int mask = this.b.readInt();
            int size = (int) len;
            if (buf.length < size) {
                buf = new byte[size / 4 + size + 1024];
            }
            this.b.readFully(buf, 0, size);
            ByteBuffer view = ByteBuffer.wrap(buf);
            int pos = 0;
            while (true) {
                int next = pos + 4;
                if (next > size) {
                    break;
                }
                view.putInt(pos, view.getInt(pos) ^ mask);
                pos = next;
            }
            while (pos < size) {
                buf[pos] = (byte) ((byte) (mask >> 24 - (pos & 3) * 8) ^ buf[pos]);
                pos++;
            }
            if (opcode == 8) {
                return;
            }
            L1: {
                if (opcode == 1) {
                    JSONObject msg = new JSONObject(new String(buf, 0, size, StandardCharsets.UTF_8));
                    String type = msg.optString("t");
                    type.getClass();
                    K5 server;
                    switch (type) {
                        case "stop": {
                            this.s.a = false;
                            K5 server2 = this.s;
                            server2.e = 0;
                            server2.d = 0;
                            this.i = 0;
                            this.h = 0;
                            this.a();
                            if (this.l && this.s.l.c("live:pc")) {
                                this.s.l.g();
                            }
                            server = this.s;
                            break;
                        }
                        case "audio":
                            this.n = msg.optInt("rate");
                            this.o = msg.optInt("ch");
                            break L1;
                        case "hello":
                            this.c(msg);
                            server = this.s;
                            break;
                        case "video": {
                            String codec = msg.optString("codec");
                            String mime;
                            if (codec.startsWith("avc")) {
                                mime = "video/avc";
                            } else if (!codec.startsWith("hev") && !codec.startsWith("hvc")) {
                                mime = codec.startsWith("vp09") ? "video/x-vnd.on2.vp9" : codec.startsWith("av01") ? "video/av01" : "video/x-vnd.on2.vp8";
                            } else {
                                mime = "video/hevc";
                            }
                            int w = msg.optInt("w");
                            int h = msg.optInt("h");
                            if (w < 16 || h < 16 || w > 4096 || h > 4096) {
                                break L1;
                            }
                            if (!mime.equals(this.g) || w != this.h || h != this.i) {
                                this.a();
                                this.g = mime;
                                this.h = w;
                                this.i = h;
                            }
                            this.s.d = w;
                            this.s.e = h;
                            this.c(msg);
                            this.s.a = true;
                            server = this.s;
                            break;
                        }
                        case "sharing": {
                            this.c(msg);
                            this.s.a = true;
                            this.s.m.run();
                            q3 onSharing = this.s.n;
                            if (onSharing == null || msg.optBoolean("again")) {
                                break L1;
                            }
                            onSharing.run();
                            break L1;
                        }
                        default:
                            break L1;
                    }
                    server.m.run();
                } else if (opcode == 2 && size > 6) {
                    byte kind = buf[0];
                    if (kind == (byte) 118) {
                        int keyFlag = buf[1] != 0 ? 1 : 0;
                        int pictureNo = this.r + 1;
                        this.r = pictureNo;
                        if ((pictureNo & 1) == 0) {
                            this.g("{\"t\":\"ack\",\"n\":" + pictureNo + "}");
                        }
                        Object lock = this.d;
                        synchronized (lock) {
                            if (!this.d()) {
                                this.j = true;
                            } else if (this.j && keyFlag == 0) {
                                if (this.r % 20 == 1) {
                                    this.g("{\"t\":\"key\"}");
                                }
                            } else {
                                this.j = false;
                                try {
                                    int inputIndex = this.e.dequeueInputBuffer(60000L);
                                    if (inputIndex < 0) {
                                        this.j = true;
                                        this.g("{\"t\":\"key\"}");
                                    } else {
                                        ByteBuffer inputBuffer = this.e.getInputBuffer(inputIndex);
                                        inputBuffer.clear();
                                        int count = Math.min(size - 6, inputBuffer.capacity());
                                        inputBuffer.put(buf, 6, count);
                                        this.e.queueInputBuffer(inputIndex, 0, count, 1000L * ((long) ByteBuffer.wrap(buf, 2, 4).getInt() & 4294967295L), keyFlag);
                                    }
                                } catch (Exception exception) {
                                    Log.w("WebShare", "picture", exception);
                                    this.j = true;
                                    MediaCodec broken = this.e;
                                    this.e = null;
                                    if (broken != null) {
                                        try {
                                            broken.release();
                                        } catch (Exception ignored) {
                                        }
                                    }
                                    this.g("{\"t\":\"key\"}");
                                }
                            }
                        }
                    } else if (kind == (byte) 97 && !this.s.q) {
                        int rate = this.n;
                        if (rate >= 8000 && rate <= 192000) {
                            int channels = this.o;
                            if (channels >= 1 && channels <= 2) {
                                AudioTrack track = this.m;
                                if (track == null || track.getSampleRate() != this.n || track.getChannelCount() != this.o) {
                                    if (track != null) {
                                        track.release();
                                    }
                                    int channelMask = this.o == 2 ? 12 : 4;
                                    int minBufferSize = AudioTrack.getMinBufferSize(this.n, channelMask, 2);
                                    track = (new AudioTrack.Builder()).setAudioAttributes((new AudioAttributes.Builder()).setUsage(1).setContentType(3).build()).setAudioFormat((new AudioFormat.Builder()).setSampleRate(this.n).setChannelMask(channelMask).setEncoding(2).build()).setBufferSizeInBytes(Math.max(minBufferSize, this.n * this.o * 2 / 4)).setTransferMode(1).build();
                                    this.m = track;
                                    track.play();
                                }
                                track.write(buf, 2, ~(this.o * 2 - 1) & size - 2, 1);
                            }
                        }
                    }
                }
            }
        }
    }

    // Sends the sharpness, data rate, sound and pause settings to the browser. Suggested name: sendSettings.
    public final void f() {
        int level = a.b(this.s.k, "pclink_sharp", 1, 2, 0);
        int width = (new int[]{1280, 1920, 2560})[level];
        int rate = (new int[]{7, 16, 30})[level];
        this.g("{\"t\":\"set\",\"w\":" + width + ",\"rate\":" + rate + ",\"sound\":" + this.s.k.getBoolean("pclink_sound", true) + "}");
        this.g("{\"t\":\"pause\",\"on\":" + this.s.q + "}");
    }

    // Sends a text message; on a thread with a Looper it uses a worker thread. Suggested name: send.
    public final void g(String text) {
        W3 job = new W3(this, text.getBytes(StandardCharsets.UTF_8), 19);
        if (Looper.myLooper() != null) {
            K5.l(job, "webshare-tell");
            return;
        }
        job.run();
    }
}
