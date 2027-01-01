package o;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioTrack;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.util.Base64;
import android.view.Surface;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

// Web page for sharing the PC screen: a small HTTPS and WebSocket server on the headset, with a 4-digit code. Suggested name: PcShareServer.
public final class K5 {
    public static final int[] y; // ports that are tried in order
    public volatile boolean a; // the picture is shown
    public volatile boolean b; // a PC is connected
    public volatile boolean c; // the page was opened on the PC
    public volatile int d; // picture width
    public volatile int e; // picture height
    public volatile int f; // pictures shown since the decoder or its surface was set
    public volatile float g; // pictures per second
    public volatile String h; // PC name
    public volatile String i; // error text
    public final Context j; // context
    public final SharedPreferences k; // settings
    public final n1 l; // video player
    public final w0 m; // called when the state changes
    public volatile q3 n; // called when a new share starts (o.q3 case 11, set by o.J4.Y0)
    public final SecureRandom o; // random source
    public volatile boolean p; // server is running
    public volatile boolean q; // paused
    public volatile ServerSocket r; // server socket
    public volatile int s; // port in use, 0 = not open yet
    public volatile J5 t; // active session
    public SSLSocketFactory u; // TLS socket factory
    public int v; // wrong code count
    public long w; // locked until this time after 5 wrong codes
    public long x; // last key frame request

    // Ports that are tried in order.
    static {
        K5.y = new int[]{8443, 8444, 47813};
    }

    // Stores the context, settings, player and change callback.
    public K5(Context context, SharedPreferences sharedPreferences, n1 on1, w0 ow0) {
        this.h = "";
        this.o = new SecureRandom();
        this.j = context.getApplicationContext();
        this.k = sharedPreferences;
        this.l = on1;
        this.m = ow0;
    }

    // Writes an HTTP answer with the security headers. Suggested name: writeResponse.
    public static void a(OutputStream out, String status, String contentType, byte[] body) throws java.io.IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        StringBuilder sb = a.j("HTTP/1.1 ", status, "\r\nContent-Type: ", contentType, "\r\nContent-Length: ");
        sb.append(body.length);
        sb.append("\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nContent-Security-Policy: default-src 'self' 'unsafe-inline' blob: data:; connect-src 'self' wss:; frame-ancestors 'none'\r\n\r\n");
        byteArrayOutputStream.write(sb.toString().getBytes(StandardCharsets.US_ASCII));
        byteArrayOutputStream.write(body);
        out.write(byteArrayOutputStream.toByteArray());
        out.flush();
    }

    // Builds one ASN.1 DER element: the tag and the joined parts. Suggested name: der.
    public static byte[] d(int tag, byte[][] parts) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int count = parts.length;
        for (int i = 0; i < count; i++) {
            byte[] bytes = parts[i];
            byteArrayOutputStream.write(bytes, 0, bytes.length);
        }
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
        byteArrayOutputStream2.write(tag);
        if (byteArray.length >= 128) {
            int n;
            if (byteArray.length >= 256) {
                byteArrayOutputStream2.write(130);
                n = byteArray.length >> 8;
            } else {
                n = 129;
            }
            byteArrayOutputStream2.write(n);
        }
        byteArrayOutputStream2.write(byteArray.length);
        byteArrayOutputStream2.write(byteArray, 0, byteArray.length);
        return byteArrayOutputStream2.toByteArray();
    }

    // Reads one HTTP line, at most about 4000 characters. Suggested name: readLine.
    public static String e(DataInputStream dataInputStream) throws java.io.IOException {
        StringBuilder sb = new StringBuilder();
        while (true) {
            int unsignedByte = dataInputStream.readUnsignedByte();
            if (unsignedByte == 10) {
                return sb.toString();
            }
            if (sb.length() > 4000) {
                throw new IOException("too long");
            }
            if (unsignedByte != 13) {
                sb.append((char) unsignedByte);
            }
        }
    }

    // Reads an HTTP GET request with at most 80 header lines. Suggested name: readRequest.
    public static f f(DataInputStream dataInputStream) throws Exception {
        f of = new f();
        of.a = "";
        of.b = "";
        of.c = "";
        String[] split = K5.e(dataInputStream).split(" ");
        if (split.length < 2 || !split[0].equals("GET")) {
            throw new EOFException();
        }
        of.a = split[1];
        for (int i = 0; i < 80; i++) {
            String str = K5.e(dataInputStream);
            if (str.isEmpty()) {
                return of;
            }
            int indexOf = str.indexOf(58);
            if (indexOf >= 0) {
                String trim = str.substring(indexOf + 1).trim();
                String lowerCase = str.substring(0, indexOf).toLowerCase(Locale.ROOT);
                lowerCase.getClass();
                switch (lowerCase) {
                    case "sec-websocket-key": {
                        of.d = trim;
                        break;
                    }
                    case "origin": {
                        of.c = trim;
                        break;
                    }
                    case "host": {
                        if (trim.matches("[A-Za-z0-9.\\-:\\[\\]]{1,80}")) {
                            of.b = trim;
                        }
                        break;
                    }
                }
            }
        }
        return of;
    }

    // Starts a daemon thread. Suggested name: startThread.
    public static void l(Runnable runnable, String str) {
        Thread thread = new Thread(runnable, str);
        thread.setDaemon(true);
        thread.start();
    }

    // Makes the TLS socket factory. The headset makes its own EC key and certificate once and keeps
    // them in the settings webshare_key and webshare_cert. Suggested name: createTlsFactory.
    public final SSLSocketFactory b() throws Exception {
        String str = this.k.getString("webshare_key", "");
        String str2 = this.k.getString("webshare_cert", "");
        CertificateFactory instance = CertificateFactory.getInstance("X.509");
        PrivateKey generatePrivate;
        Certificate generateCertificate;
        if (!str.isEmpty() && !str2.isEmpty()) {
            generatePrivate = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(Base64.decode(str, 2)));
            generateCertificate = instance.generateCertificate(new ByteArrayInputStream(Base64.decode(str2, 2)));
        } else {
            KeyPairGenerator instance2 = KeyPairGenerator.getInstance("EC");
            instance2.initialize(new ECGenParameterSpec("secp256r1"), this.o);
            KeyPair generateKeyPair = instance2.generateKeyPair();
            byte[] bytes = K5.d(48, new byte[][]{K5.d(6, new byte[][]{new byte[]{42, -122, 72, -50, 61, 4, 3, 2}})});
            byte[] bytes2 = K5.d(48, new byte[][]{K5.d(49, new byte[][]{K5.d(48, new byte[][]{K5.d(6, new byte[][]{new byte[]{85, 4, 3}}), K5.d(12, new byte[][]{"Metulas headset".getBytes(StandardCharsets.UTF_8)})})})});
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyMMddHHmmss'Z'", Locale.ROOT);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            long currentTimeMillis = System.currentTimeMillis();
            String str3 = simpleDateFormat.format(new Date(currentTimeMillis - 172800000L));
            Charset charset = StandardCharsets.US_ASCII;
            byte[] bytes3 = K5.d(48, new byte[][]{K5.d(23, new byte[][]{str3.getBytes(charset)}), K5.d(23, new byte[][]{simpleDateFormat.format(new Date(currentTimeMillis + 315360000000L)).getBytes(charset)})});
            byte[] bytes4 = K5.d(48, new byte[][]{K5.d(6, new byte[][]{new byte[]{85, 29, 17}}), K5.d(4, new byte[][]{K5.d(48, new byte[][]{K5.d(130, new byte[][]{"metulas.local".getBytes(charset)})})})});
            byte[] bytes5 = K5.d(48, new byte[][]{K5.d(160, new byte[][]{K5.d(2, new byte[][]{new byte[]{2}})}), K5.d(2, new byte[][]{new BigInteger(120, this.o).add(BigInteger.ONE).toByteArray()}), bytes, bytes2, bytes3, bytes2, generateKeyPair.getPublic().getEncoded(), K5.d(163, new byte[][]{K5.d(48, new byte[][]{bytes4})})});
            Signature instance3 = Signature.getInstance("SHA256withECDSA");
            instance3.initSign(generateKeyPair.getPrivate());
            instance3.update(bytes5);
            byte[] bytes6 = K5.d(48, new byte[][]{bytes5, bytes, K5.d(3, new byte[][]{new byte[]{0}, instance3.sign()})});
            PrivateKey privateKey = generateKeyPair.getPrivate();
            Certificate generateCertificate2 = instance.generateCertificate(new ByteArrayInputStream(bytes6));
            this.k.edit().putString("webshare_key", Base64.encodeToString(privateKey.getEncoded(), 2)).putString("webshare_cert", Base64.encodeToString(bytes6, 2)).apply();
            generatePrivate = privateKey;
            generateCertificate = generateCertificate2;
        }
        KeyStore instance4 = KeyStore.getInstance(KeyStore.getDefaultType());
        instance4.load(null, null);
        instance4.setKeyEntry("metulas", generatePrivate, new char[0], new Certificate[]{generateCertificate});
        KeyManagerFactory instance5 = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        instance5.init(instance4, new char[0]);
        SSLContext instance6 = SSLContext.getInstance("TLS");
        instance6.init(instance5.getKeyManagers(), null, null);
        return instance6.getSocketFactory();
    }

    // Gives the 4-digit code, and makes it once. Suggested name: getCode.
    public final synchronized String c() {
        String str = this.k.getString("webshare_code", "");
        if (str.length() == 4) {
            return str;
        }
        str = String.format(Locale.ROOT, "%04d", new Object[]{this.o.nextInt(10000)});
        this.k.edit().putString("webshare_code", str).apply();
        return str;
    }

    // Serves one connection: sends plain HTTP to HTTPS, serves pc/share.html, then checks the origin and
    // the code and runs the WebSocket session. 5 wrong codes lock for 30 seconds. Suggested name: serveClient.
    public final void g(Socket socket) throws Throwable {
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(12000);
        byte[] bytes = new byte[1];
        ParcelFileDescriptor fromSocket = ParcelFileDescriptor.fromSocket(socket);
        int n = 0;
        block1: {
            Throwable ex2;
            block2: {
                while (n < 40) {
                    try {
                        try {
                            if (Os.recvfrom(fromSocket.getFileDescriptor(), bytes, 0, 1, OsConstants.MSG_PEEK, null) > 0) {
                                break;
                            }
                            break block1;
                        } catch (ErrnoException ex) {
                            if (ex.errno != OsConstants.EAGAIN) {
                                if (fromSocket == null) {
                                    return;
                                }
                                break block1;
                            }
                            Thread.sleep(50L);
                            n++;
                        }
                    } catch (Throwable caught) {
                        ex2 = caught;
                        break block2;
                    }
                }
                if (fromSocket != null) {
                    fromSocket.close();
                }
                if (bytes[0] != 22) {
                    String str = K5.f(new DataInputStream(new BufferedInputStream(socket.getInputStream()))).b;
                    if (str.isEmpty()) {
                        return;
                    }
                    socket.getOutputStream().write(a.i("HTTP/1.1 302 Found\r\nLocation: https://", str, "/\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                    return;
                }
                SSLSocket socket2 = (SSLSocket) this.u.createSocket(socket, null, socket.getPort(), true);
                socket2.setUseClientMode(false);
                socket2.startHandshake();
                DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(socket2.getInputStream(), 65536));
                OutputStream outputStream = socket2.getOutputStream();
                f of;
                while (true) {
                    if (!this.p) {
                        return;
                    }
                    try {
                        of = K5.f(dataInputStream);
                    } catch (EOFException ignored) {
                        return;
                    } catch (SocketTimeoutException ignored) {
                        return;
                    }
                    if ((String) of.d != null && of.a.startsWith("/ws")) {
                        break;
                    }
                    if (of.a.equals("/") || of.a.startsWith("/?")) {
                        if (!this.c) {
                            this.c = true;
                            this.m.run();
                        }
                        K5.a(outputStream, "200 OK", "text/html; charset=utf-8", z5.K(this.j, "pc/share.html"));
                    } else {
                        K5.a(outputStream, "404 Not Found", "text/plain", new byte[0]);
                    }
                }
                MessageDigest instance = MessageDigest.getInstance("SHA-1");
                String str2 = a.h((String) of.d, "258EAFA5-E914-47DA-95CA-C5AB0DC85B11");
                Charset charset = StandardCharsets.US_ASCII;
                String encodeToString = Base64.encodeToString(instance.digest(str2.getBytes(charset)), 2);
                if (!of.c.equals("https://".concat(of.b))) {
                    K5.a(outputStream, "403 Forbidden", "text/plain", new byte[0]);
                    return;
                }
                outputStream.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + encodeToString + "\r\n\r\n").getBytes(charset));
                outputStream.flush();
                J5 session = new J5(this, socket, dataInputStream, outputStream);
                String replaceAll = of.a.replaceAll("^.*[?&]code=([0-9]{0,8}).*$", "$1");
                String str3;
                block3: {
                    J5 session2;
                    synchronized (this) {
                        block4: {
                            long elapsedRealtime = SystemClock.elapsedRealtime();
                            String str4;
                            if (elapsedRealtime >= this.w) {
                                if (MessageDigest.isEqual(replaceAll.getBytes(charset), this.c().getBytes(charset))) {
                                    this.v = 0;
                                    session2 = this.t;
                                    this.t = session;
                                    str3 = null;
                                    break block4;
                                }
                                str4 = "code";
                                int n2 = this.v + 1;
                                this.v = n2;
                                if (n2 >= 5) {
                                    this.v = 0;
                                    this.w = elapsedRealtime + 30000L;
                                }
                            } else {
                                str4 = "wait";
                            }
                            str3 = str4;
                            session2 = null;
                        }
                        if (session2 == null) {
                            break block3;
                        }
                    }
                    session2.g("{\"t\":\"taken\"}");
                    session2.k = true;
                    Socket socket3 = session2.a;
                    if (socket3 != null) {
                        try {
                            socket3.close();
                        } catch (Exception ignored) {
                        }
                    }
                }
                if (str3 != null) {
                    session.g("{\"t\":\"no\",\"why\":\"" + str3 + "\"}");
                    Thread.sleep(300L);
                    return;
                }
                socket.setSoTimeout(20000);
                block5: {
                    block6: {
                        try {
                            session.e();
                            break block6;
                        } catch (EOFException ignored) {
                        } catch (SocketException ignored) {
                        } catch (SocketTimeoutException ignored) {
                        } catch (SSLException ignored) {
                        } catch (Throwable ex3) {
                            session.b();
                            synchronized (this) {
                                if (this.t == session) {
                                    this.t = null;
                                    this.b = false;
                                    this.a = false;
                                    this.e = 0;
                                    this.d = 0;
                                }
                            }
                            this.m.run();
                            throw ex3;
                        }
                        session.b();
                        synchronized (this) {
                            if (this.t != session) {
                                break block5;
                            }
                            this.t = null;
                            this.b = false;
                            this.a = false;
                            this.e = 0;
                            this.d = 0;
                            break block5;
                        }
                    }
                    session.b();
                    synchronized (this) {
                        if (this.t == session) {
                            this.t = null;
                            this.b = false;
                            this.a = false;
                            this.e = 0;
                            this.d = 0;
                        }
                    }
                }
                this.m.run();
                return;
            }
            if (fromSocket != null) {
                try {
                    fromSocket.close();
                } catch (Throwable ex4) {
                    ex2.addSuppressed(ex4);
                }
            }
            throw ex2;
        }
        fromSocket.close();
    }

    // Pauses or resumes picture and sound. Suggested name: setPaused.
    public final void h(boolean flag) {
        if (this.q != flag) {
            this.q = flag;
            J5 session = this.t;
            if (session != null) {
                session.g("{\"t\":\"pause\",\"on\":" + flag + "}");
                AudioTrack audioTrack = session.m;
                if (audioTrack != null) {
                    if (!flag) {
                        try {
                            audioTrack.play();
                        } catch (Exception ignored) {
                        }
                    } else {
                        try {
                            audioTrack.pause();
                            audioTrack.flush();
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        }
    }

    // Tells whether a picture is visible; otherwise asks for a key frame, at most every 700 ms. Suggested name: hasPicture.
    public final boolean i() {
        J5 session = this.t;
        if (session == null) {
            return false;
        }
        if (d2.f()) {
            if (this.f > 0) {
                Surface surface = session.f;
                if (surface != null && surface == d2.r) {
                    return true;
                }
            }
        } else if (this.l.c("live:pc") && this.l.i()) {
            return true;
        }
        long uptimeMillis = SystemClock.uptimeMillis();
        if (this.q || uptimeMillis - this.x <= 700L) {
            return false;
        }
        this.x = uptimeMillis;
        session.g("{\"t\":\"key\"}");
        return false;
    }

    // Starts the server thread. Suggested name: start.
    public final synchronized void j() {
        if (this.p) {
            return;
        }
        this.p = true;
        K5.l(new D(this, 17), "webshare");
    }

    // Stops the server and the active session. Suggested name: stop.
    public final synchronized void k() {
        if (!this.p) {
            return;
        }
        this.p = false;
        J5 session = this.t;
        if (session != null) {
            session.g("{\"t\":\"bye\"}");
            session.k = true;
            Socket socket = session.a;
            if (socket != null) {
                try {
                    socket.close();
                } catch (Exception ignored) {
                }
            }
        }
        ServerSocket serverSocket = this.r;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (Exception ignored) {
            }
        }
        this.r = null;
        this.c = false;
    }
}
