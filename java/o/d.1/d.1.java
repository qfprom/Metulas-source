package o;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

// Client for the wireless debugging of this device: pairs with the code the user types and runs one
// shell command. Only connects to 127.0.0.1. Suggested name: LocalAdb.
// The points M and N and the curve numbers are public constants of SPAKE2 and Ed25519, not secrets.
public abstract class d {
    public static final SecureRandom a;
    public static final byte[] b;       // empty array
    public static final BigInteger c;   // field prime p = 2^255 - 19
    public static final BigInteger d;   // group order
    public static final BigInteger e;   // curve constant d
    public static final BigInteger f;   // square root of -1

    // Computes the curve constants.
    static {
        a = new SecureRandom();
        b = new byte[0];
        c = BigInteger.ONE.shiftLeft(255).subtract(BigInteger.valueOf(19L));
        d = BigInteger.ONE.shiftLeft(252).add(new BigInteger("27742317777372353535851937790883648493"));
        e = BigInteger.valueOf(-121665L).multiply(BigInteger.valueOf(121666L).modInverse(c)).mod(c);
        f = BigInteger.valueOf(2L).modPow(c.subtract(BigInteger.ONE).shiftRight(2), c);
    }

    // Writes one DER element: tag, length, joined parts. Suggested name: der.
    public static byte[] a(int tag, byte[]... parts) {
        byte[] data = f(parts);
        int length = data.length;
        byte[] head;
        if (length < 128) {
            head = new byte[]{(byte) tag, (byte) length};
        } else if (length < 256) {
            head = new byte[]{(byte) tag, -127, (byte) length};
        } else {
            head = new byte[]{(byte) tag, -126, (byte) (length >> 8), (byte) length};
        }
        return f(new byte[][]{head, data});
    }

    // HKDF-Expand-Label of TLS 1.3. Suggested name: expandLabel.
    public static byte[] b(byte[] secret, String label, byte[] context, int length) throws Exception {
        byte[] size = {(byte) 0, (byte) length};
        byte[] name = m(1, new byte[][]{"tls13 ".concat(label).getBytes(StandardCharsets.ISO_8859_1)});
        return i(length, secret, f(new byte[][]{size, name, m(1, new byte[][]{context})}));
    }

    // SHA-256 over all parts. Suggested name: sha256.
    public static byte[] c(byte[][] parts) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (byte[] part : parts) {
            digest.update(part);
        }
        return digest.digest();
    }

    // Adds two Ed25519 points in extended coordinates (X, Y, Z, T). Suggested name: pointAdd.
    public static BigInteger[] d(BigInteger[] p, BigInteger[] q) {
        BigInteger a1 = p[1].subtract(p[0]).multiply(q[1].subtract(q[0])).mod(c);
        BigInteger b1 = p[1].add(p[0]).multiply(q[1].add(q[0])).mod(c);
        BigInteger c1 = p[3].multiply(q[3]).mod(c).multiply(e).shiftLeft(1).mod(c);
        BigInteger d1 = p[2].multiply(q[2]).shiftLeft(1).mod(c);
        BigInteger e1 = b1.subtract(a1);
        BigInteger f1 = d1.subtract(c1);
        BigInteger g1 = d1.add(c1);
        BigInteger h1 = b1.add(a1);
        return new BigInteger[]{
                e1.multiply(f1).mod(c),
                g1.multiply(h1).mod(c),
                f1.multiply(g1).mod(c),
                e1.multiply(h1).mod(c)};
    }

    // Little-endian bytes to a positive number. Suggested name: fromLittleEndian.
    public static BigInteger e(byte[] data) {
        int length = data.length;
        byte[] reversed = new byte[length];
        for (int n = 0; n < length; n++) {
            reversed[n] = data[length - 1 - n];
        }
        return new BigInteger(1, reversed);
    }

    // Joins arrays. Suggested name: concat.
    public static byte[] f(byte[]... parts) {
        int length = 0;
        for (byte[] part : parts) {
            length += part.length;
        }
        byte[] out = new byte[length];
        int position = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, out, position, part.length);
            position += part.length;
        }
        return out;
    }

    // Unpacks a 32 byte Ed25519 point. Suggested name: decodePoint.
    public static BigInteger[] g(byte[] data) throws IOException {
        byte[] copy = (byte[]) data.clone();
        boolean odd = copy[31] < 0;
        copy[31] = (byte) (copy[31] & 127);
        BigInteger y = e(copy);
        BigInteger ySquare = y.multiply(y).mod(c);
        BigInteger xSquare = ySquare.subtract(BigInteger.ONE)
                .multiply(e.multiply(ySquare).add(BigInteger.ONE).modInverse(c)).mod(c);
        BigInteger x = xSquare.modPow(c.add(BigInteger.valueOf(3L)).shiftRight(3), c);
        if (x.multiply(x).subtract(xSquare).mod(c).signum() != 0) {
            x = x.multiply(f).mod(c);
        }
        if (x.multiply(x).subtract(xSquare).mod(c).signum() != 0) {
            throw new IOException("not a point");
        }
        if (x.testBit(0) != odd) {
            x = c.subtract(x);
        }
        return new BigInteger[]{x, y, BigInteger.ONE, x.multiply(y).mod(c)};
    }

    // Packs a point into 32 bytes. Suggested name: encodePoint.
    public static byte[] h(BigInteger[] point) {
        BigInteger inverse = point[2].modInverse(c);
        BigInteger x = point[0].multiply(inverse).mod(c);
        byte[] out = n(point[1].multiply(inverse).mod(c), 32);
        if (x.testBit(0)) {
            out[31] = (byte) (out[31] | -128);
        }
        return out;
    }

    // HKDF-Expand with SHA-256. Suggested name: hkdfExpand.
    public static byte[] i(int length, byte[] key, byte[] info) throws Exception {
        byte[] out = new byte[0];
        byte[] block = b;
        int counter = 1;
        while (out.length < length) {
            block = l(key, new byte[][]{block, info, new byte[]{(byte) counter}});
            out = f(new byte[][]{out, block});
            counter++;
        }
        return Arrays.copyOf(out, length);
    }

    // AES-GCM with a 128 bit tag, encrypts or decrypts. Suggested name: aesGcm.
    public static byte[] j(boolean encrypt, byte[] key, byte[] nonce, byte[] extra, byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(encrypt ? 1 : 2, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
        if (extra != null) {
            cipher.updateAAD(extra);
        }
        return cipher.doFinal(data);
    }

    // Hex text to bytes. Suggested name: fromHex.
    public static byte[] k(String hex) {
        int length = hex.length() / 2;
        byte[] out = new byte[length];
        for (int n = 0; n < length; n++) {
            out[n] = (byte) Integer.parseInt(hex.substring(n * 2, n * 2 + 2), 16);
        }
        return out;
    }

    // HMAC-SHA-256 over all parts; an empty key becomes 32 zero bytes. Suggested name: hmac.
    public static byte[] l(byte[] key, byte[]... parts) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.length == 0 ? new byte[32] : key, "HmacSHA256"));
        for (byte[] part : parts) {
            mac.update(part);
        }
        return mac.doFinal();
    }

    // Puts a big-endian length of some bytes in front of the joined parts. Suggested name: withLength.
    public static byte[] m(int lengthBytes, byte[]... parts) {
        byte[] data = f(parts);
        byte[] head = new byte[lengthBytes];
        for (int n = 0; n < lengthBytes; n++) {
            head[n] = (byte) (data.length >> ((lengthBytes - 1 - n) * 8));
        }
        return f(new byte[][]{head, data});
    }

    // Number to little-endian bytes of a fixed length. Suggested name: toLittleEndian.
    public static byte[] n(BigInteger value, int length) {
        byte[] data = value.toByteArray();
        byte[] out = new byte[length];
        for (int n = 0; n < Math.min(length, data.length); n++) {
            out[n] = data[data.length - 1 - n];
        }
        return out;
    }

    // Builds one ADB packet: 24 byte head (with byte sum and inverted command) and data. Suggested name: packet.
    public static byte[] o(String command, int arg0, int arg1, byte[] data) {
        int code = ByteBuffer.wrap(command.getBytes(StandardCharsets.US_ASCII)).order(ByteOrder.LITTLE_ENDIAN).getInt();
        int sum = 0;
        for (byte value : data) {
            sum += value & 255;
        }
        return ByteBuffer.allocate(data.length + 24).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(code).putInt(arg0).putInt(arg1).putInt(data.length).putInt(sum).putInt(~code)
                .put(data).array();
    }

    // Multiplies a point with a number (double and add). Suggested name: pointMultiply.
    public static BigInteger[] p(BigInteger factor, BigInteger[] point) {
        BigInteger[] out = {BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE, BigInteger.ZERO};
        for (int bit = factor.bitLength() - 1; bit >= 0; bit--) {
            out = d(out, out);
            if (factor.testBit(bit)) {
                out = d(out, point);
            }
        }
        return out;
    }

    // Reads one pairing packet of the wanted type. Suggested name: readPairingPacket.
    public static byte[] q(c tls, int type) throws Exception {
        byte[] head = tls.h(6);
        int length = ByteBuffer.wrap(head, 2, 4).getInt();
        if (head[1] != type || length < 0 || length > 20000) {
            throw new IOException(a.f("pairing answer ", head[1])); // class o/a, not the field a
        }
        return tls.h(length);
    }

    // Pairs with the local debugging service: TLS, SPAKE2 with the typed code, then the exchange of the
    // public key. Throws "wrong code" if the other side closes. Suggested name: pair.
    public static void r(int port, String code, b identity) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 3000);
            socket.setSoTimeout(8000);
            socket.setTcpNoDelay(true);
            c tls = new c(socket.getInputStream(), socket.getOutputStream(), identity);
            byte[] password = f(new byte[][]{code.trim().getBytes(StandardCharsets.US_ASCII),
                    tls.a("adb-label\u0000".getBytes(StandardCharsets.US_ASCII))});
            byte[] passwordHash = MessageDigest.getInstance("SHA-512").digest(password);
            byte[] random = new byte[64];
            a.nextBytes(random);
            BigInteger secret = e(random).mod(d).shiftLeft(3);
            BigInteger w = e(passwordHash).mod(d);
            for (int bit = 0; bit < 3; bit++) {
                if (w.testBit(bit)) {
                    w = w.add(d.shiftLeft(bit));
                }
            }
            BigInteger[] base = g(k("5866666666666666666666666666666666666666666666666666666666666666"));
            BigInteger[] pointM = g(k("5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e"));
            BigInteger[] pointN = g(k("10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778"));
            byte[] mine = h(d(p(secret, base), p(w, pointM)));
            tls.g(f(new byte[][]{{1, (byte) 0}, m(4, new byte[][]{mine})}));
            byte[] theirs = q(tls, 0);
            BigInteger[] theirPoint = g(theirs);
            BigInteger[] mask = p(w, pointN);
            BigInteger[] minusMask = {c.subtract(mask[0]), mask[1], mask[2], c.subtract(mask[3])};
            byte[] shared = h(p(secret, d(theirPoint, minusMask)));
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[][] transcript = {"adb pair client\u0000".getBytes(), "adb pair server\u0000".getBytes(),
                    mine, theirs, shared, passwordHash};
            for (int n = 0; n < 6; n++) {
                digest.update(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong((long) transcript[n].length).array());
                digest.update(transcript[n]);
            }
            byte[] key = i(16, l(b, new byte[][]{digest.digest()}),
                    "adb pairing_auth aes-128-gcm key".getBytes(StandardCharsets.US_ASCII));
            byte[] peerInfo = new byte[8192];
            byte[] publicKey = identity.b();
            System.arraycopy(publicKey, 0, peerInfo, 1, publicKey.length);
            tls.g(f(new byte[][]{{1, (byte) 1}, m(4, new byte[][]{j(true, key, new byte[12], null, peerInfo)})}));
            byte[] answer;
            try {
                answer = q(tls, 1);
            } catch (EOFException e) {
                throw new IOException("wrong code");
            }
            j(false, key, new byte[12], null, answer);
        }
    }

    // Connects to the local debugging service with TLS, runs one shell command and reads its output for at
    // most 2500 ms; the output is thrown away. Suggested name: runShell.
    public static void s(int port, String command, b identity) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 3000);
            socket.setSoTimeout(8000);
            socket.setTcpNoDelay(true);
            OutputStream out = socket.getOutputStream();
            DataInputStream in = new DataInputStream(socket.getInputStream());
            out.write(o("CNXN", 0x1000001, 0x40000, "host::features=cmd\u0000".getBytes()));
            out.flush();
            byte[] first = new byte[24];
            in.readFully(first);
            if (!new String(first, 0, 4, StandardCharsets.US_ASCII).equals("STLS")) {
                throw new IOException("expected STLS, got ".concat(new String(first, 0, 4, StandardCharsets.US_ASCII)));
            }
            out.write(o("STLS", 0x1000000, 0, b));
            out.flush();
            c tls = new c(in, out, identity);
            byte[] head = tls.h(24);
            tls.h(t(head));
            if (!new String(head, 0, 4, StandardCharsets.US_ASCII).equals("CNXN")) {
                throw new IOException("not allowed");
            }
            tls.g(o("OPEN", 1, 0, ("shell:" + command + "\u0000").getBytes(StandardCharsets.UTF_8)));
            long end = System.currentTimeMillis() + 2500L;
            socket.setSoTimeout(2500);
            try {
                while (System.currentTimeMillis() < end) {
                    head = tls.h(24);
                    byte[] data = tls.h(t(head));
                    int remoteId = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN).getInt(4);
                    if (new String(head, 0, 4, StandardCharsets.US_ASCII).equals("WRTE")) {
                        new String(data, StandardCharsets.UTF_8); // result not used in the original either
                        tls.g(o("OKAY", 1, remoteId, b));
                    } else if (new String(head, 0, 4, StandardCharsets.US_ASCII).equals("CLSE")) {
                        break;
                    }
                }
            } catch (SocketTimeoutException ignored) {
            }
        }
    }

    // Data length from an ADB head, at most 1 MiB. Suggested name: dataLength.
    public static int t(byte[] head) throws IOException {
        int length = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN).getInt(12);
        if (length < 0 || length > 0x100000) {
            throw new IOException("size");
        }
        return length;
    }
}
