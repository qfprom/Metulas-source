package o;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.util.Arrays;
import javax.crypto.KeyAgreement;

// Small TLS 1.3 client (TLS_AES_128_GCM_SHA256, secp256r1) for wireless debugging (adb) on the own device. Suggested name: Tls13Client.
// The key pair is made on the device, no fixed keys.
public final class c {
    public final DataInputStream a; // input
    public final OutputStream b; // output
    public final ByteArrayOutputStream c; // handshake transcript
    public byte[] d; // server key
    public byte[] e; // server IV
    public byte[] f; // client key
    public byte[] g; // client IV
    public final byte[] h; // exporter secret
    public long i; // server sequence number
    public long j; // client sequence number
    public byte[] k; // handshake buffer
    public byte[] l; // data buffer

    // Does the whole handshake, with the client certificate if the server asks for it.
    public c(InputStream input, OutputStream output, b identity) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        this.c = byteArrayOutputStream;
        byte[] bytes = d.b;
        this.k = bytes;
        this.l = bytes;
        this.a = new DataInputStream(input);
        this.b = output;
        KeyPairGenerator instance = KeyPairGenerator.getInstance("EC");
        instance.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair generateKeyPair = instance.generateKeyPair();
        ECPoint eCPoint = ((ECPublicKey) generateKeyPair.getPublic()).getW();
        byte[] bytes2 = new byte[]{4};
        byte[] bytes3 = d.n(eCPoint.getAffineX(), 32);
        for (int i = 0; i < 16; i++) {
            byte b = bytes3[i];
            int n = 31 - i;
            bytes3[i] = bytes3[n];
            bytes3[n] = b;
        }
        byte[] bytes4 = d.n(eCPoint.getAffineY(), 32);
        for (int i2 = 0; i2 < 16; i2++) {
            byte b2 = bytes4[i2];
            int n2 = 31 - i2;
            bytes4[i2] = bytes4[n2];
            bytes4[n2] = b2;
        }
        byte[] bytes5 = d.f(new byte[][]{bytes2, bytes3, bytes4});
        byte[] bytes6 = new byte[32];
        byte[] bytes7 = new byte[32];
        SecureRandom secureRandom = d.a;
        secureRandom.nextBytes(bytes6);
        secureRandom.nextBytes(bytes7);
        byte[] bytes8 = d.m(2, new byte[][]{d.k("002b0003020304"), d.k("000a000400020017"), d.k("000d00080006080404030401"), d.k("0033"), d.m(2, new byte[][]{d.m(2, new byte[][]{d.k("0017"), d.m(2, new byte[][]{bytes5})})})});
        byte[] bytes9 = c.b(1, new byte[][]{d.k("0303"), bytes6, d.m(1, new byte[][]{bytes7}), d.k("00021301"), d.k("0100"), bytes8});
        byteArrayOutputStream.write(bytes9);
        byte[] bytes10 = d.f(new byte[][]{new byte[]{(byte) 22, 3, 3}, d.m(2, new byte[][]{bytes9})});
        OutputStream outputStream = this.b;
        outputStream.write(bytes10);
        outputStream.flush();
        byte[] bytes11 = this.c(2);
        if (Arrays.equals(Arrays.copyOfRange(bytes11, 6, 38), d.c(new byte[][]{"HelloRetryRequest".getBytes()}))) {
            throw new IOException("TLS: other curve wanted");
        }
        byte b3 = bytes11[38];
        int i3 = b3 + 44;
        int n3 = c.i(b3 + 42, bytes11) + i3;
        byte[] bytes12 = null;
        int n5;
        for (; i3 < n3; i3 += n5 + 4) {
            int n4 = c.i(i3, bytes11);
            n5 = c.i(i3 + 2, bytes11);
            if (n4 == 51) {
                bytes12 = Arrays.copyOfRange(bytes11, i3 + 8, i3 + 4 + n5);
            }
        }
        if (bytes12 == null || bytes12.length != 65) {
            throw new IOException("TLS: no key share");
        }
        AlgorithmParameters instance2 = AlgorithmParameters.getInstance("EC");
        instance2.init(new ECGenParameterSpec("secp256r1"));
        KeyAgreement instance3 = KeyAgreement.getInstance("ECDH");
        instance3.init(generateKeyPair.getPrivate());
        instance3.doPhase(KeyFactory.getInstance("EC").generatePublic(new ECPublicKeySpec(new ECPoint(new BigInteger(1, Arrays.copyOfRange(bytes12, 1, 33)), new BigInteger(1, Arrays.copyOfRange(bytes12, 33, 65))), (ECParameterSpec) instance2.getParameterSpec(ECParameterSpec.class))), true);
        byte[] bytes13 = d.c(new byte[0][]);
        byte[] bytes14 = d.b;
        byte[] bytes15 = d.l(d.b(d.l(bytes14, new byte[][]{new byte[32]}), "derived", bytes13, 32), new byte[][]{instance3.generateSecret()});
        byte[] bytes16 = d.c(new byte[][]{this.c.toByteArray()});
        byte[] bytes17 = d.b(bytes15, "c hs traffic", bytes16, 32);
        byte[] bytes18 = d.b(bytes15, "s hs traffic", bytes16, 32);
        this.d = d.b(bytes18, "key", bytes14, 16);
        this.e = d.b(bytes18, "iv", bytes14, 12);
        this.i = 0L;
        this.f = d.b(bytes17, "key", bytes14, 16);
        this.g = d.b(bytes17, "iv", bytes14, 12);
        this.j = 0L;
        boolean flag = false;
        byte[] bytes20;
        byte[] bytes19;
        do {
            bytes19 = d.c(new byte[][]{this.c.toByteArray()});
            bytes20 = this.c(0);
            if (bytes20[0] == 13) {
                bytes14 = Arrays.copyOfRange(bytes20, 5, (bytes20[4] & 0xff) + 5);
                flag = true;
            }
        } while (bytes20[0] != 20);
        byte[] copyOfRange = Arrays.copyOfRange(bytes20, 4, 36);
        byte[] bytes21 = d.b;
        if (!MessageDigest.isEqual(copyOfRange, d.l(d.b(bytes18, "finished", bytes21, 32), new byte[][]{bytes19}))) {
            throw new IOException("TLS: finished");
        }
        byte[] bytes22 = d.l(d.b(bytes15, "derived", bytes13, 32), new byte[][]{new byte[32]});
        byte[] bytes23 = d.c(new byte[][]{this.c.toByteArray()});
        byte[] bytes24 = d.b(bytes22, "c ap traffic", bytes23, 32);
        byte[] bytes25 = d.b(bytes22, "s ap traffic", bytes23, 32);
        this.h = d.b(bytes22, "exp master", bytes23, 32);
        byte[] bytes26 = d.f(new byte[][]{new byte[]{(byte) 20, 3, 3}, d.m(2, new byte[][]{new byte[]{1}})});
        OutputStream outputStream2 = this.b;
        outputStream2.write(bytes26);
        outputStream2.flush();
        if (flag) {
            byte[] bytes27 = c.b(11, new byte[][]{d.m(1, new byte[][]{bytes14}), d.m(3, new byte[][]{d.m(3, new byte[][]{(byte[]) identity.b}), new byte[2]})});
            this.c.write(bytes27);
            this.f(22, bytes27);
            Signature instance4 = Signature.getInstance("SHA256withRSA/PSS");
            instance4.setParameter(new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1));
            instance4.initSign((RSAPrivateCrtKey) identity.a);
            byte[] bytes28 = new byte[64];
            Arrays.fill(bytes28, (byte) 32);
            instance4.update(bytes28);
            instance4.update("TLS 1.3, client CertificateVerify\u0000".getBytes(StandardCharsets.US_ASCII));
            instance4.update(d.c(new byte[][]{this.c.toByteArray()}));
            byte[] bytes29 = c.b(15, new byte[][]{d.k("0804"), d.m(2, new byte[][]{instance4.sign()})});
            this.c.write(bytes29);
            this.f(22, bytes29);
        }
        byte[] bytes30 = c.b(20, new byte[][]{d.l(d.b(bytes17, "finished", bytes21, 32), new byte[][]{d.c(new byte[][]{this.c.toByteArray()})})});
        this.c.write(bytes30);
        this.f(22, bytes30);
        this.d = d.b(bytes25, "key", bytes21, 16);
        this.e = d.b(bytes25, "iv", bytes21, 12);
        this.i = 0L;
        this.f = d.b(bytes24, "key", bytes21, 16);
        this.g = d.b(bytes24, "iv", bytes21, 12);
        this.j = 0L;
    }

    // Handshake message: type, 3 byte length, parts. Suggested name: message.
    public static byte[] b(int type, byte[][] parts) {
        return d.f(new byte[][]{new byte[]{(byte) type}, d.m(3, parts)});
    }

    // Record nonce: IV xor sequence number. Suggested name: nonce.
    public static byte[] d(byte[] iv, long sequence) {
        byte[] clone = (byte[]) iv.clone();
        for (int i = 0; i < 8; i++) {
            int n = 11 - i;
            clone[n] = (byte) (clone[n] ^ (byte) (int) (sequence >> i * 8));
        }
        return clone;
    }

    // Reads a 16 bit number. Suggested name: u16.
    public static int i(int offset, byte[] bytes) {
        return bytes[offset + 1] & 0xff | (bytes[offset] & 0xff) << 8;
    }

    // Exported key material of 64 bytes for a label (adb pairing). Suggested name: exportKey.
    public final byte[] a(byte[] label) throws Exception {
        byte[] bytes = d.c(new byte[0][]);
        byte[] bytes2 = d.f(new byte[][]{new byte[]{0, 32}, d.m(1, new byte[][]{d.f(new byte[][]{"tls13 ".getBytes(StandardCharsets.US_ASCII), label})}), d.m(1, new byte[][]{bytes})});
        return d.b(d.i(32, this.h, bytes2), "exporter", bytes, 64);
    }

    // Reads the next handshake message; type 0 takes any. Suggested name: readMessage.
    public final byte[] c(int type) throws Exception, java.io.IOException {
        while (true) {
            byte[] bytes = this.k;
            if (bytes.length >= 4) {
                byte b = bytes[1];
                if (bytes.length >= (c.i(2, bytes) | (b & 0xff) << 16) + 4) {
                    break;
                }
            }
            this.e();
        }
        byte[] bytes2 = this.k;
        byte b2 = bytes2[1];
        int n = (c.i(2, bytes2) | (b2 & 0xff) << 16) + 4;
        byte[] copyOf = Arrays.copyOf(this.k, n);
        byte[] bytes3 = this.k;
        this.k = Arrays.copyOfRange(bytes3, n, bytes3.length);
        if (type != 0 && copyOf[0] != type) {
            throw new IOException(a.f("TLS: message ", copyOf[0]));
        }
        this.c.write(copyOf);
        return copyOf;
    }

    // Reads and decrypts one record into the handshake or data buffer. Suggested name: readRecord.
    public final void e() throws Exception {
        byte[] bytes = new byte[5];
        DataInputStream dataInputStream = this.a;
        dataInputStream.readFully(bytes);
        byte[] bytes2 = new byte[c.i(3, bytes)];
        dataInputStream.readFully(bytes2);
        byte b = bytes[0];
        if (b == 20) {
            return;
        }
        if (b == 23) {
            byte[] bytes3 = this.d;
            byte[] bytes4 = this.e;
            long time = this.i;
            this.i = 1L + time;
            byte[] bytes5 = d.j(false, bytes3, c.d(bytes4, time), bytes, bytes2);
            int i;
            for (i = bytes5.length - 1; i >= 0; i--) {
                if (bytes5[i] != 0) {
                    break;
                }
            }
            if (i < 0) {
                return;
            }
            b = bytes5[i];
            bytes2 = Arrays.copyOf(bytes5, i);
        }
        if (b == 21) {
            throw new EOFException(a.f("TLS alert ", bytes2.length <= 1 ? 0 : bytes2[1]));
        }
        if (b != 22) {
            if (b != 23) {
                return;
            }
            this.l = d.f(new byte[][]{this.l, bytes2});
            return;
        }
        this.k = d.f(new byte[][]{this.k, bytes2});
    }

    // Encrypts and sends one record. Suggested name: writeRecord.
    public final void f(int type, byte[] data) throws Exception {
        byte[] bytes = new byte[]{23, 3, 3, (byte) (data.length + 17 >> 8), (byte) (data.length + 17)};
        byte[] bytes2 = this.f;
        byte[] bytes3 = this.g;
        long time = this.j;
        this.j = 1L + time;
        byte[] bytes4 = d.f(new byte[][]{bytes, d.j(true, bytes2, c.d(bytes3, time), bytes, d.f(new byte[][]{data, new byte[]{(byte) type}}))});
        OutputStream outputStream = this.b;
        outputStream.write(bytes4);
        outputStream.flush();
    }

    // Sends data in parts of 16000 bytes. Suggested name: write.
    public final void g(byte[] data) throws Exception {
        int n = 0;
        while (n < data.length) {
            int n2 = n + 16000;
            this.f(23, Arrays.copyOfRange(data, n, Math.min(data.length, n2)));
            n = n2;
        }
    }

    // Reads exactly this many data bytes. Suggested name: read.
    public final byte[] h(int count) throws Exception {
        byte[] bytes;
        while (true) {
            bytes = this.l;
            if (bytes.length >= count) {
                break;
            }
            this.e();
            this.k = d.b;
        }
        byte[] copyOf = Arrays.copyOf(bytes, count);
        byte[] bytes2 = this.l;
        this.l = Arrays.copyOfRange(bytes2, count, bytes2.length);
        return copyOf;
    }
}
