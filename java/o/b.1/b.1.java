package o;

import android.util.Log;
import java.io.Serializable;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.interfaces.RSAPrivateCrtKey;
import java.util.Base64;
import java.util.HashMap;

/**
 * Three unrelated classes merged into one:
 * b()                   a = empty HashMap. UNSURE: its use is outside this class.
 * b(PrivateKey)         adb key: a = RSA key, b = self-signed certificate (bytes). Suggested name: AdbKey.
 * b(k0, H[])            callback of the Bluetooth LE server: a = holder of the server, b = k0.
 */
public final class b {
    public final Serializable a;
    public Object b;

    // Empty map.
    public b() {
        this.a = new HashMap();
    }

    // adb key: builds an X.509 v3 certificate, serial number 1, issuer and subject CN=Metulas, valid from
    // 2020-01-01 to 2049-01-01, signed with SHA256withRSA. d.k = hex to bytes, d.a = one DER element.
    public b(PrivateKey key) throws Exception {
        RSAPrivateCrtKey rsa = (RSAPrivateCrtKey) key;
        this.a = rsa;
        // sha256WithRSAEncryption
        byte[] algorithm = d.a(0x30, d.a(6, d.k("2a864886f70d01010b")), d.a(5));
        // commonName = Metulas
        byte[] name = d.a(0x30, d.a(0x31, d.a(0x30,
                d.a(6, d.k("550403")), d.a(0xc, "Metulas".getBytes(StandardCharsets.US_ASCII)))));
        // rsaEncryption
        byte[] keyAlgorithm = d.a(0x30, d.a(6, d.k("2a864886f70d010101")), d.a(5));
        byte[] publicKey = d.a(0x30, d.a(2, rsa.getModulus().toByteArray()),
                d.a(2, rsa.getPublicExponent().toByteArray()));
        byte[] keyInfo = d.a(0x30, keyAlgorithm, d.a(3, new byte[1], publicKey));
        byte[] version = d.a(0xa0, d.a(2, new byte[] {2}));
        byte[] serial = d.a(2, new byte[] {1});
        byte[] validity = d.a(0x30, d.a(0x17, "200101000000Z".getBytes()), d.a(0x17, "490101000000Z".getBytes()));
        byte[] body = d.a(0x30, version, serial, algorithm, name, validity, name, keyInfo);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(rsa);
        signature.update(body);
        this.b = d.a(0x30, body, algorithm, d.a(3, new byte[1], signature.sign()));
    }

    // Callback for the Bluetooth LE server of k0.
    public b(k0 remote, H[] holder) {
        this.a = holder;
        this.b = remote;
    }

    // Bluetooth LE failed: stops k0 and sets state 2, unless another server is in use. Suggested name: onFailed.
    public void a(String error) {
        Log.w("BtRemote", "low energy: " + error);
        if (this.c()) {
            return;
        }
        k0 remote = (k0) this.b;
        remote.i();
        remote.h(2);
    }

    // adb public key for RSA 2048: 524 bytes little endian in Base64, then " Metulas" and a zero byte.
    // d.n = number as 256 bytes little endian. Suggested name: adbPublicKey.
    public byte[] b() {
        RSAPrivateCrtKey rsa = (RSAPrivateCrtKey) this.a;
        BigInteger modulus = rsa.getModulus();
        BigInteger word = BigInteger.ONE.shiftLeft(32);
        ByteBuffer buffer = ByteBuffer.allocate(0x20c).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(64)
                .putInt(word.subtract(modulus.mod(word).modInverse(word)).intValue())
                .put(d.n(modulus, 256))
                .put(d.n(BigInteger.ONE.shiftLeft(4096).mod(modulus), 256))
                .putInt(rsa.getPublicExponent().intValue());
        return o.a.h(Base64.getEncoder().encodeToString(buffer.array()), " Metulas\u0000")
                .getBytes(StandardCharsets.US_ASCII);
    }

    // True when k0 no longer uses this server. Suggested name: isOutdated.
    public boolean c() {
        return ((k0) this.b).m != ((H[]) this.a)[0];
    }
}
