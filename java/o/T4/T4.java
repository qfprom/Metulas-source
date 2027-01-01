package o;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.net.wifi.WifiManager;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.util.Base64;
import com.stormwiwormpi.metulas.NotifListener;
import com.stormwiwormpi.metulas.PartyService;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONObject;

// Decompiled from o/T4. Names are the obfuscated ones.
// People and calls: friends, messages, party/Messenger calls, screen sharing, account vault. Suggested name:
// SocialManager.
// Checked exceptions are not declared: the smali has no throws information.
public final class T4 {
    public static final byte[] K0; // "MTPUNCH1": first UDP hole punching packet
    public static final byte[] L0; // "MTPUNCH2": answer to MTPUNCH1
    public static final byte[] M0; // "MTPUNCH3": answer to MTPUNCH2
    public static final byte[] N0; // "MTKEEP01": UDP keep alive
    public static final byte[] O0; // "MTHD": marker for 24 kHz PCM voice over UDP
    public static final byte[] P0; // "MTSC": marker for a part of a screen picture over UDP
    public static final byte[] Q0; // "MTSA": ready for screen parts over UDP
    public static final byte[] R0; // "MTHU": marker for 16 kHz mu-law voice over the broker
    public static final String[][] S0; // STUN servers (host, port)
    public static final String[] T0; // preference names of the avatar settings, in the order of the avCfg text
    public volatile long A; // time of the last voice from the other side
    public WifiManager.MulticastLock A0; // multicast lock
    public final Object B; // lock for the shared screen pictures
    public ServerSocket B0; // TCP server, port 41441
    public volatile boolean C; // own screen is being shared
    public DatagramSocket C0; // UDP socket of the call, port 41442
    public volatile Bitmap D; // last received screen picture
    public final P1 D0; // MQTT client
    public volatile Bitmap E; // own screen picture (UNSURE: only cleared in this class)
    public R4[] E0; // sorted people, kept for 1 s
    public volatile long F; // time of the last received screen picture
    public long F0; // time of E0
    public volatile String G; // MQTT topic prefix for the screen
    public final CopyOnWriteArrayList G0; // uids in the party
    public volatile String H; // uid of the last game invite
    public final CopyOnWriteArrayList H0; // names in the party
    public volatile String I; // name of the last game invite
    public volatile String I0; // call id of the active call
    public volatile String J; // package of the last game invite
    public volatile String J0; // call id of the incoming call
    public volatile String K; // title of the last game invite
    public volatile boolean L; // manager is running
    public volatile boolean M; // call is connected
    public volatile boolean N; // microphone muted
    public volatile boolean O; // the other side uses 24 kHz voice
    public volatile String P; // uid of the call partner
    public volatile String Q; // MQTT topic prefix for the voice
    public volatile int R; // call session number, raised to stop old threads
    public volatile long S; // time of the last UDP voice or screen packet
    public volatile long T; // time of the last packet on the punched UDP path
    public volatile String U; // own public IP from STUN
    public volatile int V; // own public port from STUN
    public volatile long W; // time of the last P2P_ADDR message
    public volatile String X; // uid that Y and Z belong to
    public volatile String Y; // public IP of the other side
    public volatile int Z; // public port of the other side
    public final Context a; // app context
    public volatile InetAddress a0; // address of the punched UDP path
    public final SharedPreferences b; // preferences "v40shell"
    public volatile boolean b0; // punched UDP path works
    public final e2 c; // listener: MQTT input and events for the UI
    public volatile String c0; // own status text, for example "In Home"
    public volatile String d; // own uid (16 hex digits)
    public volatile String d0; // own "home" value in the presence message
    public volatile String e; // account suffix for file and preference names: "" or "_<account>"
    public volatile long e0; // time of the last sign of life in the call
    public final ConcurrentHashMap f; // uid -> R4 (person)
    public volatile boolean f0; // CALL_HB was received
    public final ConcurrentHashMap g; // uid -> list of Q4 (messages)
    public volatile boolean g0; // the other side accepts screen parts over UDP
    public final ConcurrentHashMap h; // uid -> number of unread messages
    public volatile long h0; // time of the last CALL_HB with "1"
    public final Set i; // uids of muted chats
    public volatile boolean i0; // CALL_HB had the UDP field
    public final ConcurrentHashMap j; // uid -> profile picture
    public int j0; // number of the sent screen picture
    public final Set k; // blocked uids
    public volatile long k0; // time of the last screen picture over the broker
    public final ConcurrentHashMap l; // blocked uid -> name
    public volatile long l0; // time of the last screen redraw
    public final ConcurrentHashMap m; // lower case user name -> uid
    public int m0; // number of the screen picture being received
    public final ConcurrentHashMap n; // vault id -> vault JSON
    public int n0; // its part count
    public final Object o; // lock, notified when a vault arrives
    public int o0; // received parts
    public volatile byte[] p; // vault key in memory (32 bytes)
    public int p0; // received bytes
    public volatile String q; // display name of the active call
    public byte[][] q0; // received parts
    public volatile String r; // uid of the active call
    public final Object r0; // lock for the AudioTrack
    public volatile R4 s; // caller of an incoming call
    public volatile AudioTrack s0; // AudioTrack of the call
    public volatile int t; // microphone mode of the UI (0, 1, 2 = muted)
    public volatile int t0; // its sample rate
    public volatile boolean u; // active call is a Messenger call
    public volatile float u0; // UNSURE: 1.0f, voice volume (not used in this class)
    public volatile boolean v; // incoming call is a Messenger call
    public final ArrayBlockingQueue v0; // received voice, PCM, at most 32 blocks
    public volatile boolean w; // call was answered
    public volatile byte[] w0; // next screen picture to decode
    public volatile float x; // own voice level
    public final AtomicBoolean x0; // a decode task is running
    public volatile float y; // voice level of the other side
    public final ExecutorService y0; // decode thread
    public volatile long z; // time of the last own voice
    public final Set z0; // ids of handled messages

    // Packet markers, STUN servers and avatar preference names.
    static {
        Charset charset = StandardCharsets.US_ASCII;
        K0 = "MTPUNCH1".getBytes(charset);
        L0 = "MTPUNCH2".getBytes(charset);
        M0 = "MTPUNCH3".getBytes(charset);
        N0 = "MTKEEP01".getBytes(charset);
        O0 = "MTHD".getBytes(charset);
        P0 = "MTSC".getBytes(charset);
        Q0 = "MTSA".getBytes(charset);
        R0 = "MTHU".getBytes(charset);
        S0 = new String[][]{new String[]{"stun.l.google.com", "19302"}, new String[]{"stun1.l.google.com", "19302"}, new String[]{"stun.cloudflare.com", "3478"}};
        T0 = new String[]{"av_skin_tone", "av_hair_color", "av_outfit_color", "av_face_shape", "av_brow_shape", "av_eye_shape", "av_eye_color", "av_nose_shape", "av_mouth_shape", "av_lash_style", "av_face_mark", "av_face_lines", "av_stubble"};
    }

    // Loads the saved data, creates the uid, starts LAN discovery (UDP 41440), the TCP server (41441), the MQTT
    // client and the presence loop.
    public T4(Context context, SharedPreferences prefs, e2 listener) {
        this.e = "";
        this.f = new ConcurrentHashMap();
        this.g = new ConcurrentHashMap();
        this.h = new ConcurrentHashMap();
        this.i = Collections.newSetFromMap(new ConcurrentHashMap());
        this.j = new ConcurrentHashMap();
        this.k = Collections.newSetFromMap(new ConcurrentHashMap());
        this.l = new ConcurrentHashMap();
        this.m = new ConcurrentHashMap();
        this.n = new ConcurrentHashMap();
        this.o = new Object();
        this.p = null;
        this.q = null;
        this.r = null;
        this.s = null;
        this.t = 0;
        this.u = false;
        this.v = false;
        this.w = false;
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0L;
        this.A = 0L;
        this.B = new Object();
        this.C = false;
        this.D = null;
        this.E = null;
        this.F = 0L;
        this.G = null;
        this.H = null;
        this.I = null;
        this.J = null;
        this.K = null;
        this.L = true;
        this.M = false;
        this.N = false;
        this.O = false;
        this.P = null;
        this.Q = null;
        this.R = 0;
        this.S = 0L;
        this.T = 0L;
        this.U = null;
        this.V = 0;
        this.W = 0L;
        this.X = null;
        this.Y = null;
        this.Z = 0;
        this.a0 = null;
        this.b0 = false;
        this.c0 = "In Home";
        this.d0 = "";
        this.e0 = 0L;
        this.f0 = false;
        this.g0 = false;
        this.h0 = 0L;
        this.i0 = false;
        this.j0 = 0;
        this.k0 = 0L;
        this.l0 = 0L;
        this.m0 = -1;
        this.n0 = 0;
        this.o0 = 0;
        this.p0 = 0;
        this.q0 = null;
        this.r0 = new Object();
        this.s0 = null;
        this.t0 = 24000;
        this.u0 = 1.0f;
        this.v0 = new ArrayBlockingQueue(32);
        this.w0 = null;
        this.x0 = new AtomicBoolean(false);
        this.y0 = Executors.newSingleThreadExecutor(new M4());
        this.z0 = Collections.newSetFromMap(new ConcurrentHashMap());
        this.E0 = new R4[0];
        this.F0 = 0L;
        this.G0 = new CopyOnWriteArrayList();
        this.H0 = new CopyOnWriteArrayList();
        this.I0 = null;
        this.J0 = null;
        Context appContext = context.getApplicationContext();
        this.a = appContext;
        this.b = prefs;
        this.c = listener;
        String deviceUid = prefs.getString("social_uid", "");
        if (deviceUid.isEmpty()) {
            deviceUid = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            prefs.edit().putString("social_uid", deviceUid).apply();
        }
        String account = prefs.getString("active_account_id", "admin");
        if (account != null && !"admin".equals(account) && !account.isEmpty()) {
            String accountUid = prefs.getString("social_uid_".concat(account), "");
            if (accountUid.isEmpty()) {
                accountUid = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
                prefs.edit().putString("social_uid_".concat(account), accountUid).apply();
            }
            this.d = accountUid;
            this.e = "_".concat(account);
        } else {
            this.d = deviceUid;
            this.e = "";
        }
        this.M();
        // A0 stays null when there is no wifi service
        try {
            WifiManager wifi = (WifiManager) appContext.getApplicationContext().getSystemService("wifi");
            if (wifi != null) {
                this.A0 = wifi.createMulticastLock("metulas_social");
                this.A0.setReferenceCounted(false);
                this.A0.acquire();
            }
        } catch (Throwable ignored) {
        }
        new Thread(new O4(this, 1), "metulas-disc-rx").start();
        new Thread(new O4(this, 2), "metulas-disc-tx").start();
        new Thread(new O4(this, 3), "metulas-tcp-srv").start();
        long suffix = System.currentTimeMillis() % 10000L;
        this.D0 = new P1("metulas_" + this.d + "_" + suffix, new e2(this));
        new Thread(new O4(this, 4), "metulas-global-hb").start();
    }

    // Doubles the sample rate of 16-bit mono PCM (24 to 48 kHz) with averaged samples in between. Suggested name:
    // upsample2x.
    public static byte[] B0(int length, byte[] pcm) {
        int n = length / 2;
        int samples = 0;
        if (n <= 0) {
            return new byte[0];
        }
        byte[] bytes = new byte[(n * 4)];
        short previous = (short)((pcm[0] & 255) | (pcm[1] << 8));
        while (samples < n) {
            int i = samples * 2;
            int high = pcm[i] & 255;
            int from = pcm[(i + 1)] << 8;
            short current = (short)(from | high);
            short middle = (short)((previous + current) >> 1);
            int low = samples * 4;
            bytes[low] = (byte)(middle & 255);
            bytes[(low + 1)] = (byte)((middle >> 8) & 255);
            bytes[(low + 2)] = (byte)(current & 255);
            bytes[(low + 3)] = (byte)((current >> 8) & 255);
            samples++;
            previous = current;
        }
        return bytes;
    }

    // Vault id: first 12 bytes of SHA-256("metulas_vault_id:" + lower case user name) as hex. Suggested name:
    // vaultId.
    public static String D0(String userName) {
        try {
            String clean = userName == null ? "" : userName.trim().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(("metulas_vault_id:" + clean).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(24);
            for (int i = 0; i < 12; i++) {
                hex.append(String.format(Locale.US, "%02x", new Object[]{Integer.valueOf(hash[i] & 255)}));
            }
            return hex.toString();
        } catch (Throwable failed) {
            return Integer.toHexString((userName == null ? "" : userName).hashCode());
        }
    }

    // Call id for two people: both uids in sorted order, joined with "_". Suggested name: callId.
    public static String E0(String uidA, String uidB) {
        if (uidA == null || uidB == null) {
            return null;
        }
        if (uidA.compareTo(uidB) > 0) {
            return a.n(uidB, "_", uidA);
        }
        return a.n(uidA, "_", uidB);
    }

    // True if the packet starts with the marker. Suggested name: startsWith.
    public static boolean F(int length, byte[] packet, byte[] marker) {
        if (length < marker.length) {
            return false;
        }
        int n = 0;
        while (n < marker.length) {
            if (packet[n] == marker[n]) {
                n++;
            } else {
                return false;
            }
        }
        return true;
    }

    // True if the packet is exactly the marker. Suggested name: isMarker.
    public static boolean O(int length, byte[] packet, byte[] marker) {
        if (length != marker.length) {
            return false;
        }
        int n = 0;
        while (n < marker.length) {
            if (packet[n] == marker[n]) {
                n++;
            } else {
                return false;
            }
        }
        return true;
    }

    // Reads the public address from a STUN binding answer: XOR-MAPPED-ADDRESS (32) first, MAPPED-ADDRESS (1) as
    // fallback. Returns {ip, port} or null. Suggested name: parseStunResponse.
    public static String[] Q(int length, byte[] packet) {
        int n = length;
        int size = 20;
        if (n < 20 || n >= 256) {
            return null;
        }
        int plain4 = 0;
        if (packet[0] != 1 || packet[1] != 1 || packet[4] != 33 || packet[5] != 18 || packet[6] != -92 || packet[7] != 66) {
            return null;
        }
        int valueOffset = Math.min(n, ((((packet[2] & 255) << 8) | (packet[3] & 255)) + 20));
        String fallbackIp = null;
        while (true) {
            int offset = size + 4;
            if (offset > valueOffset) {
                break;
            }
            int attributeLength = ((packet[size] & 255) << 8) | (packet[(size + 1)] & 255);
            int end = ((packet[(size + 2)] & 255) << 8) | (packet[(size + 3)] & 255);
            if ((offset + end) > valueOffset) {
                break;
            }
            if (attributeLength == 32 && end >= 8 && (packet[(size + 5)] & 255) == 1) {
                int attributeType = (((packet[(size + 6)] & 255) << 8) | (packet[(size + 7)] & 255)) ^ 8466;
                int port = (packet[(size + 8)] & 255) ^ 33;
                int ip1 = (packet[(size + 9)] & 255) ^ 18;
                int ip2 = (packet[(size + 10)] & 255) ^ 164;
                int ip3 = (packet[(size + 11)] & 255) ^ 66;
                if (attributeType <= 0 || attributeType > 65535 || (((port | ip1) | ip2) | ip3) == 0) {
                    size = offset + ((end + 3) & -4);
                    continue;
                }
                return new String[]{(port + "." + ip1 + "." + ip2 + "." + ip3), String.valueOf(attributeType)};
            }
            if (attributeLength == 1 && end >= 8 && (packet[(size + 5)] & 255) == 1) {
                int raw4 = ((packet[(size + 6)] & 255) << 8) | (packet[(size + 7)] & 255);
                int ip4 = packet[(size + 8)];
                int plainPort = ip4 & 255;
                int raw1 = packet[(size + 9)];
                int plain1 = raw1 & 255;
                int raw2 = packet[(size + 10)];
                int plain2 = raw2 & 255;
                int raw3 = packet[(size + 11)];
                int plain3 = raw3 & 255;
                if (raw4 > 0 && raw4 <= 65535 && ((raw3 | ((ip4 | raw1) | raw2)) & 255) != 0) {
                    fallbackIp = (plainPort + "." + plain1 + "." + plain2 + "." + plain3);
                    plain4 = raw4;
                }
            }
            size = offset + ((end + 3) & -4);
            continue;
        }
        if (fallbackIp == null) {
            return null;
        }
        return new String[]{fallbackIp, String.valueOf(plain4)};
    }

    // Packs one 16-bit sample to G.711 mu-law. Suggested name: muLawEncode.
    public static byte R(int sample) {
        int n = (sample >> 8) & 128;
        if (n != 0) {
            sample = -sample;
        }
        if (sample > 32635) {
            sample = 32635;
        }
        int sign = sample + 132;
        int mask = 7;
        int biased = 16384;
        while ((sign & biased) == 0 && mask > 0) {
            mask = mask - 1;
            biased = biased >> 1;
        }
        return (byte)~(((sign >> (mask + 3)) & 15) | (n | (mask << 4)));
    }

    // Reads a whole file. Suggested name: readFile.
    public static byte[] W(File file) throws java.io.IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                }
                return out.toByteArray();
            }
        }
    }

    // Changes 16-bit mono PCM from 16 kHz to 24 kHz, linear. Suggested name: resample16To24.
    public static byte[] Z(int length, byte[] pcm) {
        int n = length / 2;
        int samples = (n * 3) / 2;
        byte[] bytes = new byte[(samples * 2)];
        int outSamples = 0;
        while (outSamples < samples) {
            float position = (float)outSamples * 0.6666667f;
            int i = (int)position;
            int index = n - 1;
            int last = Math.min(index, i) * 2;
            int offsetA = Math.min(index, (i + 1)) * 2;
            short sampleA = (short)((pcm[last] & 255) | (pcm[(last + 1)] << 8));
            int high = pcm[offsetA] & 255;
            int offsetB = pcm[(offsetA + 1)] << 8;
            short mixed = (short)Math.round((((float)((short)(offsetB | high) - sampleA) * (position - (float)i)) + (float)sampleA));
            int low = outSamples * 2;
            bytes[low] = (byte)(mixed & 255);
            bytes[(low + 1)] = (byte)((mixed >> 8) & 255);
            outSamples++;
        }
        return bytes;
    }

    // Removes "|" and line breaks so that a text can be a message field. Suggested name: cleanField.
    public static String b0(String text) {
        if (text != null) {
            return text.replace("|", "").replace("\n", " ").trim();
        }
        return "";
    }

    // Writes an avCfg text (scale in percent, then 13 numbers) to the avatar preferences. Suggested name:
    // applyAvatarConfig.
    public static void e(SharedPreferences.Editor editor, String config) {
        try {
            SharedPreferences.Editor editor2;
            int n;
            if (config != null && !config.isEmpty()) {
                String[] strings = config.split(",");
                if (strings.length >= 1) {
                    editor2 = editor.putFloat("av_scale", Math.max(0.84f, Math.min(1.18f, ((float)Integer.parseInt(strings[0].trim()) / 100.0f))));
                    n = 0;
                    while (true) {
                        String[] strings2 = T4.T0;
                        if (n < strings2.length) {
                            int n2 = n + 1;
                            if (n2 < strings.length) {
                                editor2 = editor2.putInt(strings2[n], Math.max(0, Math.min(40, Integer.parseInt(strings[n2].trim()))));
                                n = n2;
                                continue;
                            }
                        }
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Avatar preferences as text: scale in percent, then 13 numbers, split by commas. Suggested name:
    // avatarConfig.
    public static String g(SharedPreferences prefs) {
        StringBuilder stringBuilder = new StringBuilder().append(Math.round((prefs.getFloat("av_scale", 1.0f) * 100.0f)));
        String[] strings = T4.T0;
        int n2 = strings.length;
        int n = 0;
        while (n < n2) {
            String text = strings[n];
            StringBuilder stringBuilder2 = stringBuilder.append(',');
            stringBuilder = stringBuilder2.append(prefs.getInt(text, 0));
            n++;
        }
        return stringBuilder.toString();
    }

    // Vault key from name, password and salt: PBKDF2-HMAC-SHA256, 120000 rounds, 256 bits. Suggested name:
    // deriveVaultKey.
    public static byte[] m(String userName, String password, byte[] salt) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(a.i("metulas_kdf_v1:", userName, ":").getBytes(StandardCharsets.UTF_8));
        digest.update(salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), digest.digest(), 120000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    // Changes 16-bit mono PCM from 24 kHz to 16 kHz, linear. Suggested name: resample24To16.
    public static byte[] o(int length, byte[] pcm) {
        int n = length / 2;
        int samples = (n * 2) / 3;
        byte[] bytes = new byte[(samples * 2)];
        int outSamples = 0;
        while (outSamples < samples) {
            float position = (float)outSamples * 1.5f;
            int i = (int)position;
            int index = n - 1;
            int last = Math.min(index, i) * 2;
            int offsetA = Math.min(index, (i + 1)) * 2;
            short sampleA = (short)((pcm[last] & 255) | (pcm[(last + 1)] << 8));
            int high = pcm[offsetA] & 255;
            int offsetB = pcm[(offsetA + 1)] << 8;
            short mixed = (short)Math.round((((float)((short)(offsetB | high) - sampleA) * (position - (float)i)) + (float)sampleA));
            int low = outSamples * 2;
            bytes[low] = (byte)(mixed & 255);
            bytes[(low + 1)] = (byte)((mixed >> 8) & 255);
            outSamples++;
        }
        return bytes;
    }

    // Sends a discovery text to UDP port 41440: to one address if given, to the multicast group and as a
    // broadcast. Not encrypted. Suggested name: sendDiscovery.
    public static void o0(String message, String ip) {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            if (ip != null && !ip.isEmpty()) {
                try {
                    socket.send(new DatagramPacket(data, data.length, InetAddress.getByName(ip), 41440));
                } catch (Throwable ignored) {
                }
            }
            try {
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("239.255.41.44"), 41440));
            } catch (Throwable ignored) {
            }
            try {
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("255.255.255.255"), 41440));
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    // Unpacks one G.711 mu-law byte. Suggested name: muLawDecode.
    public static short y0(byte packed) {
        int bits = ~packed;
        int sample = ((((bits & 15) << 3) + 132) << (((bits & 255) >> 4) & 7)) - 132;
        if ((bits & 128) != 0) {
            sample = -sample;
        }
        return (short)sample;
    }

    // Unread messages of one person. Suggested name: unreadCount.
    public final int A(String uid) {
        if (uid == null) {
            return 0;
        }
        Integer integer = (Integer)this.h.get(uid);
        if (integer != null) {
            return Math.max(0, integer.intValue());
        }
        return 0;
    }

    // Updates the voice level of the other side (RMS, fast up, slow down). Suggested name: updateRemoteLevel.
    public final void A0(int length, byte[] pcm) {
        double sum;
        int samples;
        float rest;
        float factor;
        int n = length / 2;
        if (n > 0) {
            sum = 0.0;
            samples = 0;
            while (samples < n) {
                int i = samples * 2;
                int high = pcm[i] & 255;
                int from = pcm[(i + 1)] << 8;
                double value = (double)(short)(from | high) / 32768.0;
                sum = sum + (value * value);
                samples++;
            }
            float rms = (float)Math.sqrt((sum / (double)n));
            if (rms > this.y) {
                rest = this.y * 0.45f;
                factor = 0.55f;
            } else {
                rest = this.y * 0.78f;
                factor = 0.22f;
            }
            float level = (rms * factor) + rest;
            this.y = level;
            if (this.y > 0.022f) {
                this.A = System.currentTimeMillis();
            }
        }
    }

    // Handles a LAN discovery text (WHOIS, HELLO, IAM) from UDP port 41440. Suggested name: onDiscovery.
    public final void B(String message, String senderIp) {
        String[] parts = message.split("\\|", -1);
        if (parts.length < 3) {
            return;
        }
        String type = parts[0];
        if ("WHOIS".equals(type)) { // WHOIS|uid|name
            String askerUid = parts[1];
            String wanted = parts[2].toLowerCase(Locale.ROOT);
            String myName = this.P();
            if (!this.d.equals(askerUid) && !myName.isEmpty() && myName.toLowerCase(Locale.ROOT).equals(wanted)) {
                int avatar = this.b.getInt("avatar", 0);
                T4.o0(a.j("IAM|", this.d, "|", T4.b0(myName), "|").append(avatar).append("|").append(T4.b0(this.c0)).toString(), senderIp);
            }
            return;
        }
        // HELLO|uid|name|avatar|status and IAM|uid|name|avatar|status
        if (!"HELLO".equals(type) && !"IAM".equals(type)) {
            return;
        }
        if (parts.length < 5) {
            return;
        }
        String uid = parts[1];
        String name = parts[2];
        if (uid.isEmpty() || this.d.equals(uid) || name.isEmpty()) {
            return;
        }
        String lowerName = name.toLowerCase(Locale.ROOT);
        this.m.put(lowerName, uid);
        R4 person = (R4) this.f.get(uid);
        boolean isNew = person == null;
        if (person == null) {
            person = new R4();
            person.a = uid;
            this.f.put(uid, person);
        }
        boolean changed = isNew || !name.equals(person.b) || !senderIp.equals(person.c);
        person.b = name;
        person.c = senderIp;
        try {
            person.f = Integer.parseInt(parts[3]);
        } catch (Throwable ignored) {
        }
        person.d = parts[4].isEmpty() ? "Online" : parts[4];
        person.g = System.currentTimeMillis();
        if (senderIp != null && !senderIp.isEmpty()) {
            person.h = person.g;
        }
        if (uid.equals(this.P)) {
            senderIp.getClass(); // left over from removed code
        }
        // A friend request made by name only is sent now that the uid is known.
        R4 pending = (R4) this.f.remove("pending:" + lowerName);
        if (pending != null && pending.k && !person.i && !this.H(uid)) {
            person.k = true;
            this.e0();
            String myUid = this.d;
            String myName = T4.b0(this.P());
            String request = a.j("FREQ|", myUid, "|", myName, "|").append(this.b.getInt("avatar", 0)).toString();
            if (senderIp != null && !senderIp.isEmpty()) {
                new Thread(new W3(senderIp, request, 7), "metulas-tcp-tx").start();
            }
            changed = true;
        }
        if (changed) {
            if (!this.j.containsKey(uid)) {
                this.Y(person);
            }
            this.c.g();
        }
    }

    // Handles a signal text from TCP port 41441 or from the MQTT inbox: friend requests, messages, calls, game
    // invites. Any error is ignored. Suggested name: onSignal.
    public final void C(String message, String senderIp) {
        if (message.isEmpty()) {
            return;
        }
        try {
            String[] parts = message.split("\\|", -1);
            int count = parts.length;
            if (count < 3) {
                return;
            }
            String type = parts[0];
            String messageId = parts[count - 1];
            if (messageId.startsWith("mid_")) { // the same message arrives over several ways: handle it once
                if (!this.z0.add(messageId)) {
                    return;
                }
                if (this.z0.size() > 300) {
                    this.z0.clear();
                }
                count--;
            }
            if (count < 3) {
                return;
            }
            String uid = parts[1];
            String name = parts[2];
            if (uid.isEmpty() || this.d.equals(uid)) {
                return;
            }
            if (!name.isEmpty()) {
                this.m.put(name.toLowerCase(Locale.ROOT), uid);
            }
            if (this.H(uid)) { // blocked
                return;
            }
            R4 person = (R4) this.f.get(uid);
            if (person == null) {
                person = new R4();
                person.a = uid;
                this.f.put(uid, person);
            }
            person.b = name;
            person.g = System.currentTimeMillis();
            if (senderIp != null && !senderIp.isEmpty()) {
                person.c = senderIp;
                person.h = person.g;
            }
            this.f.remove("pending:" + name.toLowerCase(Locale.ROOT));

            if ("FREQ".equals(type)) { // FREQ|uid|name|avatar
                if (person.i) {
                    return;
                }
                if (person.k) { // both asked: accept at once
                    this.b(person);
                    return;
                }
                person.j = true;
                this.e0();
                this.Y(person);
                this.c.d(person);
                return;
            }
            if ("FACC".equals(type)) { // FACC|uid|name|avatar
                person.i = true;
                person.j = false;
                person.k = false;
                this.e0();
                this.Y(person);
                this.c.g();
                return;
            }
            if ("MSG".equals(type) && count >= 4) { // MSG|uid|name|base64 text|message id
                String text = new String(Base64.decode(parts[3], 0), StandardCharsets.UTF_8);
                String id = count >= 5 && !parts[4].isEmpty() ? parts[4] : "rx_" + System.currentTimeMillis();
                this.d(uid, id, false, text);
                this.h.merge(uid, Integer.valueOf(1), new K4());
                this.c.e(person, text);
                return;
            }
            if ("REACT".equals(type) && count >= 5) { // REACT|uid|name|message id|base64 reaction
                String id = parts[3];
                String reaction = new String(Base64.decode(parts[4], 0), StandardCharsets.UTF_8);
                List chat = (List) this.g.get(uid);
                if (chat == null) {
                    return;
                }
                synchronized (chat) {
                    Iterator entries = chat.iterator();
                    while (entries.hasNext()) {
                        Q4 entry = (Q4) entries.next();
                        if (id.equals(entry.a)) {
                            entry.e = reaction;
                            break;
                        }
                    }
                }
                this.c0();
                this.c.g();
                return;
            }
            if ("UNSEND".equals(type) && count >= 4) { // UNSEND|uid|name|message id
                String id = parts[3];
                List chat = (List) this.g.get(uid);
                if (chat == null) {
                    return;
                }
                synchronized (chat) {
                    Iterator entries = chat.iterator();
                    while (entries.hasNext()) {
                        Q4 entry = (Q4) entries.next();
                        if (id.equals(entry.a)) {
                            entry.f = true;
                            entry.e = "";
                            break;
                        }
                    }
                }
                this.c0();
                this.c.g();
                return;
            }
            if ("CALL_INVITE".equals(type)) { // CALL_INVITE|uid|name|msgr or party|hd24|call id
                this.s = person;
                this.v = count >= 4 && "msgr".equals(parts[3]);
                this.O = count >= 5 && "hd24".equals(parts[4]);
                this.J0 = count >= 6 && !parts[5].trim().isEmpty() ? parts[5].trim() : null;
                this.P = person.a;
                PartyService.b(this.a);
                this.c.c(person);
                return;
            }
            if ("CALL_ACCEPT".equals(type)) { // CALL_ACCEPT|uid|name|hd24|call id
                NotifListener.i(this.a);
                if (this.I0 == null && count >= 5 && !parts[4].trim().isEmpty()) {
                    this.I0 = parts[4].trim();
                }
                this.c(person.a, person.b);
                this.w = true;
                if (count >= 4 && "hd24".equals(parts[3])) {
                    this.O = true;
                }
                this.u0(person.a, person.c, this.I0 != null ? this.I0 : T4.E0(this.d, person.a));
                e2 listener = this.c;
                NotifListener.i((Context) listener.a);
                w4 bridge = PartyService.h;
                if (bridge != null) {
                    bridge.a.P5(new u4(bridge, person, 0));
                }
                PartyService.g((Context) listener.a);
                return;
            }
            if ("GAME_INVITE".equals(type) && count >= 5) { // GAME_INVITE|uid|name|package|base64 title
                String packageName = parts[3].trim();
                String title = new String(Base64.decode(parts[4], 0), StandardCharsets.UTF_8);
                if (packageName.isEmpty()) {
                    return;
                }
                this.H = person.a;
                this.I = person.b;
                this.J = packageName;
                this.K = title.isEmpty() ? packageName : title;
                System.currentTimeMillis(); // result not used
                this.c.b(person, packageName, this.K);
                return;
            }
            if ("GAME_INVITE_REPLY".equals(type) && count >= 5) { // GAME_INVITE_REPLY|uid|name|answer|base64 title
                String answer = parts[3].trim();
                String title = new String(Base64.decode(parts[4], 0), StandardCharsets.UTF_8);
                w4 bridge = PartyService.h;
                if (bridge != null) {
                    bridge.a.P5(new v4(bridge, answer, person, title, 1));
                }
                return;
            }
            if ("P2P_ADDR".equals(type) && count >= 5) { // P2P_ADDR|uid|name|public ip|public port
                R4 caller = this.s;
                if (!uid.equals(this.P) && (caller == null || !uid.equals(caller.a))) {
                    return;
                }
                String ip = parts[3].trim();
                int port;
                try {
                    port = Integer.parseInt(parts[4].trim());
                } catch (Throwable invalid) {
                    port = 0;
                }
                if (ip.isEmpty() || port <= 0 || port > 65535) {
                    return;
                }
                this.X = uid;
                this.Y = ip;
                this.Z = port;
                if (this.M && uid.equals(this.P)) {
                    this.k0(false);
                    this.K(ip, port, this.R);
                }
                return;
            }
            if ("CALL_HB".equals(type)) { // CALL_HB|uid|name|1 when UDP arrives, else 0
                if (!uid.equals(this.P)) {
                    return;
                }
                this.e0 = System.currentTimeMillis();
                this.f0 = true;
                if (count < 4) {
                    return;
                }
                this.i0 = true;
                if ("1".equals(parts[3].trim())) {
                    this.h0 = this.e0;
                }
                return;
            }
            if (!"CALL_END".equals(type)) { // CALL_END|uid|name
                return;
            }
            int index = this.G0.indexOf(uid);
            if (index >= 0) {
                this.G0.remove(index);
                if (index < this.H0.size()) {
                    this.H0.remove(index);
                }
            }
            this.X();
            if (!this.G0.isEmpty() && this.M) { // others are still in the party
                PartyService.g(this.a);
                this.c.g();
                return;
            }
            String voiceTopic = this.Q;
            String screenTopic = this.G;
            // the smali reads this.u and this.v here without any effect
            this.M = false;
            this.R = this.R + 1;
            this.P = null;
            this.Q = null;
            this.G = null;
            this.I0 = null;
            this.J0 = null;
            this.G0.clear();
            this.H0.clear();
            this.C = false;
            this.D = null;
            this.F = 0L;
            this.x = 0.0f;
            this.y = 0.0f;
            this.O = false;
            this.f0 = false;
            this.g0 = false;
            this.h0 = 0L;
            this.i0 = false;
            this.v0.clear();
            this.w0 = null;
            this.J = null;
            this.K = null;
            this.a0(null, false);
            this.q = null;
            this.r = null;
            this.s = null;
            this.u = false;
            this.v = false;
            this.w = false;
            if (voiceTopic != null && this.D0 != null) {
                this.D0.g(voiceTopic.concat("+"));
            }
            if (screenTopic != null && this.D0 != null) {
                this.D0.g(screenTopic.concat("+"));
            }
            DatagramSocket socket = this.C0;
            if (socket != null) {
                try {
                    socket.close();
                } catch (Throwable ignored) {
                }
                this.C0 = null;
            }
            synchronized (this.r0) {
                AudioTrack track = this.s0;
                this.s0 = null;
                if (track != null) {
                    try {
                        track.pause();
                        track.flush();
                        track.stop();
                        track.release();
                    } catch (Throwable ignored) {
                    }
                }
            }
            PartyService.e(this.a, false);
            this.b.edit().putBoolean("mic_muted", false).apply();
            try {
                AudioManager audio = (AudioManager) this.a.getSystemService("audio");
                if (audio != null) {
                    audio.setMicrophoneMute(false);
                    audio.setMode(0);
                }
            } catch (Throwable ignored) {
            }
            e2 listener = this.c;
            NotifListener.i((Context) listener.a);
            w4 bridge = PartyService.h;
            if (bridge != null) {
                bridge.a.P5(new t4(bridge, 1));
            }
            PartyService.g((Context) listener.a);
        } catch (Throwable ignored) {
        }
    }

    // Checks a new user name. Returns the error text or null. Suggested name: validateUsername.
    public final String C0(String input) {
        if (input == null) {
            return "Enter a username";
        }
        String text = input.trim().replaceFirst("^@", "");
        if (text.length() < 3) {
            return "Username must be at least 3 characters";
        }
        if (text.length() > 20) {
            return "Username must be 20 characters or fewer";
        }
        if (!text.matches("[A-Za-z0-9._-]+")) {
            return "Only letters, numbers, . _ - allowed";
        }
        Locale locale = Locale.ROOT;
        String name = text.toLowerCase(locale);
        String lowerName = (String)this.m.get(name);
        if (lowerName != null && !this.d.equals(lowerName)) {
            return "Username is already taken";
        }
        String ownerUid = T4.D0(name);
        ConcurrentHashMap vaults = this.n;
        if (vaults.containsKey(ownerUid) && !name.equals(this.P().toLowerCase(locale))) {
            return a.i("Username @", text, " is protected \u2014 tap Log In");
        }
        Iterator iterator = this.f.values().iterator();
        while (iterator.hasNext()) {
            R4 person = (R4)iterator.next();
            if (!this.d.equals(person.a) && !person.c()) {
                String vaultId = person.b;
                if (vaultId != null && vaultId.toLowerCase(Locale.ROOT).equals(name)) {
                    return "Username is already taken";
                }
            }
        }
        return null;
    }

    // Collects the parts of a screen picture (MTSC packets) and decodes the picture when all are there. Suggested
    // name: onScreenPart.
    public final void D(int length, byte[] packet) {
        if (length <= 12) {
            return;
        }
        int frame = ((packet[4] & 255) << 24) | ((packet[5] & 255) << 16) | ((packet[6] & 255) << 8) | (packet[7] & 255);
        int part = ((packet[8] & 255) << 8) | (packet[9] & 255);
        int partCount = ((packet[10] & 255) << 8) | (packet[11] & 255);
        if (partCount <= 0 || partCount > 250 || part >= partCount) {
            return;
        }
        int current = this.m0;
        if (frame != current) {
            if (frame < current && current - frame < 1000) { // late part of an older picture
                return;
            }
            this.m0 = frame;
            this.n0 = partCount;
            this.o0 = 0;
            this.p0 = 0;
            this.q0 = new byte[partCount][];
        }
        byte[][] parts = this.q0;
        if (parts == null || part >= parts.length || parts[part] != null) {
            return;
        }
        parts[part] = Arrays.copyOfRange(packet, 12, length);
        this.p0 = (length - 12) + this.p0;
        this.o0 = this.o0 + 1;
        if (this.o0 != this.n0) {
            return;
        }
        byte[] picture = new byte[this.p0];
        int offset = 0;
        for (byte[] data : parts) {
            System.arraycopy(data, 0, picture, offset, data.length);
            offset = offset + data.length;
        }
        this.q0 = null;
        this.f(picture);
    }

    // True if the account has a vault key (password is set). Suggested name: hasVault.
    public final boolean E() {
        if (this.p != null) {
            return true;
        }
        String suffix = this.e;
        if (this.b.getString(("vault_wk" + suffix), "").isEmpty() || this.b.getString(("vault_salt" + suffix), "").isEmpty()) {
            return false;
        }
        return true;
    }

    // Invites one more person to the party or call; the invite is repeated by N4. Suggested name: inviteToCall.
    public final void G(R4 newMember) {
        String uidA;
        String uidB;
        String kind;
        if (!this.I() && !newMember.c() && !this.d.equals(newMember.a)) {
            if (this.I0 == null || this.I0.isEmpty()) {
                if (this.r != null) {
                    uidA = this.d;
                    uidB = this.r;
                } else {
                    uidA = this.d;
                    uidB = newMember.a;
                }
                String newCallId = T4.E0(uidA, uidB);
                this.I0 = newCallId;
            }
            if (!this.M) {
                this.u0(newMember.a, newMember.c, this.I0);
            }
            this.c(newMember.a, newMember.b);
            String callId = this.I0;
            String myUid = this.d;
            String myName = T4.b0(this.P());
            if (this.u) {
                kind = "msgr";
            } else {
                kind = "party";
            }
            String message = a.j("CALL_INVITE|", myUid, "|", myName, "|").append(kind).append("|hd24|").append(callId).toString();
            String uidForId = this.d;
            long time = System.nanoTime();
            StringBuilder stringBuilder = new StringBuilder("mid_");
            String messageId = stringBuilder.append(uidForId).append("_").append(time).toString();
            this.n0(newMember, message, messageId);
            PartyService.g(this.a);
            this.c.g();
            new Thread(new N4(this, callId, newMember, message, messageId, 0), "metulas-extra-invite").start();
        }
    }

    // True if the uid is blocked. Suggested name: isBlocked.
    public final boolean H(String uid) {
        if (uid == null || !this.k.contains(uid)) {
            return false;
        }
        return true;
    }

    // True in guest mode or without a user name: no network features. Suggested name: isGuest.
    public final boolean I() {
        if (this.b.getBoolean("guest_mode", false) || this.P().isEmpty()) {
            return true;
        }
        return false;
    }

    // True if the chat is muted. Suggested name: isMuted.
    public final boolean J(String uid) {
        if (uid == null || !this.i.contains(uid)) {
            return false;
        }
        return true;
    }

    // Starts UDP hole punching to a public address. Suggested name: startPunch.
    public final void K(String ip, int port, int session) {
        if (ip != null && !ip.isEmpty() && port > 0 && port <= 65535) {
            new Thread(new n0(this, ip, port, session, 2), "metulas-p2p-punch").start();
        }
    }

    // Vault key: from memory, or unwrapped with the Android Keystore key. Suggested name: loadVaultKey.
    public final byte[] L() {
        if (this.p != null) {
            return this.p;
        }
        String suffix = this.e;
        String wrappedKey = this.b.getString("vault_wk" + suffix, "");
        String iv = this.b.getString("vault_wiv" + suffix, "");
        if (wrappedKey.isEmpty() || iv.isEmpty()) {
            return null;
        }
        try {
            KeyStore store = KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            SecretKey deviceKey = (SecretKey) store.getKey("metulas_vk_" + (this.d == null ? "0" : this.d), null);
            if (deviceKey == null) {
                return null;
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, deviceKey, new GCMParameterSpec(128, Base64.decode(iv, 0)));
            byte[] key = cipher.doFinal(Base64.decode(wrappedKey, 0));
            if (key != null && key.length == 32) {
                this.p = key;
                return key;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // Loads friends, blocked people, muted chats and messages from the app files. Suggested name: load.
    public final void M() {
        String suffix = this.e;
        try {
            File file = new File(this.a.getFilesDir(), "social_friends" + suffix + ".json");
            if (file.isFile()) {
                JSONArray list = new JSONArray(new String(T4.W(file), StandardCharsets.UTF_8));
                for (int i = 0; i < list.length(); i++) {
                    JSONObject item = list.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    R4 person = new R4();
                    person.a = item.optString("uid");
                    person.b = item.optString("username");
                    person.c = item.optString("ip");
                    person.f = item.optInt("av", 0);
                    person.i = item.optBoolean("friend", false);
                    person.j = item.optBoolean("inReq", false);
                    person.k = item.optBoolean("outReq", false);
                    if (person.a.isEmpty() || person.c()) {
                        continue;
                    }
                    R4 known = (R4) this.f.get(person.a);
                    if (known != null) {
                        known.i = person.i;
                        known.j = person.j;
                        known.k = person.k;
                    } else {
                        this.f.put(person.a, person);
                    }
                    if (person.b != null && !person.b.isEmpty()) {
                        this.m.put(person.b.toLowerCase(Locale.ROOT), person.a);
                    }
                    File picture = new File(new File(this.a.getFilesDir(), "friends"), person.a + ".png");
                    if (picture.isFile()) {
                        Bitmap bitmap = BitmapFactory.decodeFile(picture.getPath());
                        if (bitmap != null) {
                            this.j.put(person.a, bitmap);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            File file = new File(this.a.getFilesDir(), "social_blocked" + suffix + ".json");
            if (file.isFile()) {
                JSONArray list = new JSONArray(new String(T4.W(file), StandardCharsets.UTF_8));
                for (int i = 0; i < list.length(); i++) {
                    JSONObject item = list.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String uid = item.optString("uid");
                    String name = item.optString("name");
                    if (!uid.isEmpty()) {
                        this.k.add(uid);
                        if (!name.isEmpty()) {
                            this.l.put(uid, name);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Set muted = this.b.getStringSet("social_muted_threads" + suffix, Collections.EMPTY_SET);
            if (muted != null) {
                this.i.addAll(muted);
            }
        } catch (Throwable ignored) {
        }
        try {
            File file = new File(this.a.getFilesDir(), "social_chats" + suffix + ".json");
            if (file.isFile()) {
                JSONObject chats = new JSONObject(new String(T4.W(file), StandardCharsets.UTF_8));
                Iterator keys = chats.keys();
                while (keys.hasNext()) {
                    String uid = (String) keys.next();
                    JSONArray list = chats.optJSONArray(uid);
                    if (list == null) {
                        continue;
                    }
                    List chat = Collections.synchronizedList(new ArrayList());
                    for (int i = 0; i < list.length(); i++) {
                        JSONObject item = list.optJSONObject(i);
                        if (item != null) {
                            chat.add(new Q4(item.optString("id", ""), item.optBoolean("me"), item.optString("t"), item.optLong("ts"), item.optString("rx", ""), item.optBoolean("un", false)));
                        }
                    }
                    this.g.put(uid, chat);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Marks a chat as read. Suggested name: markRead.
    public final void N(String uid) {
        if (uid != null) {
            Integer integer = (Integer)this.h.remove(uid);
            if (integer != null && integer.intValue() > 0) {
                this.c.g();
            }
        }
    }

    // Own user name. Suggested name: myName.
    public final String P() {
        return this.b.getString("profile_name", "").trim();
    }

    // Packs the whole account (profile, friends with IP, last 40 messages per chat, picture), encrypts it with
    // AES-256-GCM and publishes it retained on the public brokers. Suggested name: uploadVault.
    public final void S(String userName, byte[] key, byte[] salt) throws Exception {
        String name = userName.trim().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
        String suffix = this.e;
        JSONObject data = new JSONObject()
                .put("uid", this.d)
                .put("u", this.P())
                .put("dn", this.b.getString("display_name", "").trim())
                .put("bio", this.b.getString("profile_bio", "").trim())
                .put("avId", this.b.getInt("av_id", 0))
                .put("avCfg", T4.g(this.b))
                .put("col", this.b.getInt("avatar", -1))
                .put("mir", this.b.getBoolean("show_home_mirror", false))
                .put("env", this.b.getInt("env", 1))
                .put("theme", this.b.getInt("theme", 0))
                .put("hist", this.b.getString(suffix.isEmpty() ? "history" : "history".concat(suffix), ""))
                .put("pin", this.b.getString(suffix.isEmpty() ? "pinned" : "pinned".concat(suffix), ""));
        JSONArray friends = new JSONArray();
        Iterator people = this.f.values().iterator();
        while (people.hasNext()) {
            R4 person = (R4) people.next();
            if (!person.i && !person.j && !person.k) {
                continue;
            }
            friends.put(new JSONObject()
                    .put("uid", person.a)
                    .put("u", person.b)
                    .put("ip", person.c == null ? "" : person.c)
                    .put("av", person.f)
                    .put("f", person.i)
                    .put("in", person.j)
                    .put("out", person.k));
        }
        data = data.put("friends", friends);
        JSONArray blocked = new JSONArray();
        Iterator blockedUids = this.k.iterator();
        while (blockedUids.hasNext()) {
            String uid = (String) blockedUids.next();
            blocked.put(new JSONObject().put("uid", uid).put("name", this.l.getOrDefault(uid, uid)));
        }
        data = data.put("blocked", blocked).put("muted", new JSONArray(this.i));
        JSONObject chats = new JSONObject();
        Iterator threads = this.g.entrySet().iterator();
        while (threads.hasNext()) {
            Map.Entry thread = (Map.Entry) threads.next();
            JSONArray list = new JSONArray();
            ArrayList messages = new ArrayList((Collection) thread.getValue());
            for (int i = Math.max(0, messages.size() - 40); i < messages.size(); i++) { // last 40 messages
                Q4 message = (Q4) messages.get(i);
                JSONObject item = new JSONObject().put("id", message.a).put("me", message.b).put("t", message.c).put("ts", message.d);
                if (message.e != null && !message.e.isEmpty()) {
                    item = item.put("rx", message.e);
                }
                if (message.f) {
                    item = item.put("un", true);
                }
                list.put(item);
            }
            chats = chats.put((String) thread.getKey(), list);
        }
        data = data.put("chats", chats);
        File pictureFile = new File(this.a.getFilesDir(), "profile.png");
        if (pictureFile.isFile() && pictureFile.length() > 0L && !this.b.getBoolean("use_default_pfp", false)) {
            Bitmap picture = BitmapFactory.decodeFile(pictureFile.getPath());
            if (picture != null) {
                Bitmap small = Bitmap.createScaledBitmap(picture, 128, 128, true);
                ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
                small.compress(Bitmap.CompressFormat.JPEG, 74, jpeg);
                if (small != picture) {
                    small.recycle();
                }
                picture.recycle();
                byte[] bytes = jpeg.toByteArray();
                if (bytes.length > 0 && bytes.length < 28000) {
                    data = data.put("pfp", Base64.encodeToString(bytes, 2));
                }
            }
        }
        byte[] plain = data.toString().getBytes(StandardCharsets.UTF_8);
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(1, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        cipher.updateAAD(("metulas-v7:" + name).getBytes(StandardCharsets.UTF_8));
        byte[] encrypted = cipher.doFinal(plain);
        String vault = new JSONObject()
                .put("v", 1)
                .put("s", Base64.encodeToString(salt, 2))
                .put("iv", Base64.encodeToString(iv, 2))
                .put("ct", Base64.encodeToString(encrypted, 2))
                .put("ts", System.currentTimeMillis())
                .toString();
        String vaultId = T4.D0(name);
        this.n.put(vaultId, vault);
        P1 client = this.D0;
        for (int i = 0; i < 20; i++) { // wait up to 3 s for a broker
            if (client != null && client.c()) {
                break;
            }
            try {
                Thread.sleep(150L);
            } catch (InterruptedException stop) {
                break;
            }
            client = this.D0;
        }
        if (client != null && client.c()) {
            client.d("metulas/v7/vault/" + vaultId, vault, true);
        }
    }

    // Publishes the own profile picture over MQTT. Suggested name: publishPicture.
    public final void T() {
        if (!this.b.getBoolean("guest_mode", false)) {
            P1 p1Obj = this.D0;
            if (p1Obj != null && p1Obj.c() && !this.P().isEmpty()) {
                new Thread(new W3(this, p1Obj, 5), "metulas-pfp-pub").start();
            }
        }
    }

    // Publishes the own presence (uid, name, status, home, colour) retained over MQTT. Suggested name:
    // publishPresence.
    public final void U() {
        try {
            if (!this.b.getBoolean("guest_mode", false)) {
                P1 p1Obj = this.D0;
                String text = this.P();
                if (p1Obj != null && p1Obj.c() && !text.isEmpty()) {
                    JSONObject jSONObject = new JSONObject().put("uid", this.d).put("u", text).put("st", this.c0).put("home", this.d0).put("av", this.b.getInt("avatar", -1)).put("v", 5).put("ts", System.currentTimeMillis());
                    String text2 = this.d;
                    StringBuilder stringBuilder = new StringBuilder("metulas/v5/users/");
                    p1Obj.d(stringBuilder.append(text2).toString(), jSONObject.toString(), true);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Sends one JPEG of the shared screen: in parts over UDP, or whole over MQTT. Suggested name: sendScreen.
    public final void V(byte[] jpeg) {
        if (!this.C || !this.M || jpeg == null || jpeg.length == 0) {
            return;
        }
        if (this.g0 && this.n()) {
            int partCount = (jpeg.length + 1279) / 1280;
            if (partCount > 0 && partCount <= 250) {
                int frame = this.j0 + 1;
                this.j0 = frame;
                byte[] packet = new byte[1292];
                System.arraycopy(T4.P0, 0, packet, 0, 4);
                packet[4] = (byte) (frame >> 24);
                packet[5] = (byte) (frame >> 16);
                packet[6] = (byte) (frame >> 8);
                packet[7] = (byte) frame;
                packet[10] = (byte) (partCount >> 8);
                packet[11] = (byte) partCount;
                boolean useBroker = false;
                for (int part = 0; part < partCount; part++) {
                    int offset = part * 1280;
                    int size = Math.min(1280, jpeg.length - offset);
                    packet[8] = (byte) (part >> 8);
                    packet[9] = (byte) part;
                    System.arraycopy(jpeg, offset, packet, 12, size);
                    if (!this.g0(size + 12, packet)) {
                        if (part > 0) {
                            return;
                        }
                        useBroker = true; // the first part failed
                        break;
                    }
                    if ((part & 5) == 5 && part + 1 < partCount) {
                        LockSupport.parkNanos(120000L);
                    }
                }
                if (!useBroker) {
                    return;
                }
            }
        }
        // over the public broker: at most one picture per 55 ms, at most 58000 bytes
        long now = System.currentTimeMillis();
        if (jpeg.length > 58000 || now - this.k0 < 55L) {
            return;
        }
        this.k0 = now;
        String topic = this.G;
        P1 client = this.D0;
        if (topic != null && client != null && client.c()) {
            client.e(topic + this.d, jpeg, false);
        }
    }

    // Builds the call name from the party members. Suggested name: updateCallName.
    public final void X() {
        String text;
        if (this.H0.isEmpty()) {
            if (this.q != null && "Open Party".equals(this.q) || this.r == null) {
                return;
            }
            R4 person = (R4)this.f.get(this.r);
            if (person == null) {
                return;
            }
            this.q = person.b;
            return;
        }
        if (this.H0.size() == 1) {
            this.q = (String)this.H0.get(0);
        } else {
            if (this.H0.size() == 2) {
                text = a.n(((String)this.H0.get(0)), ", ", ((String)this.H0.get(1)));
            } else {
                String text2 = (String)this.H0.get(0);
                String text3 = (String)this.H0.get(1);
                int n = this.H0.size() - 2;
                StringBuilder stringBuilder = new StringBuilder();
                text = stringBuilder.append(text2).append(", ").append(text3).append(" +").append(n).toString();
            }
            this.q = text;
        }
        if (!this.G0.isEmpty()) {
            this.r = (String)this.G0.get(0);
        }
    }

    // Loads the profile picture of a person over the LAN. Suggested name: fetchPicture.
    public final void Y(R4 person) {
        String text = person.c;
        if (text != null && !text.isEmpty()) {
            new Thread(new W3(this, person, 8), "metulas-av").start();
        }
    }

    // Accepts an incoming call. Suggested name: acceptCall.
    public final void a(R4 caller) {
        String callId;
        if (!this.I() && caller != null) {
            boolean flag = this.v;
            if (this.J0 != null && !this.J0.isEmpty()) {
                callId = this.J0;
            } else {
                callId = T4.E0(this.d, caller.a);
            }
            this.s = null;
            this.v = false;
            this.J0 = null;
            this.u = flag;
            this.w = true;
            this.G0.clear();
            this.H0.clear();
            this.I0 = callId;
            this.q = caller.b;
            this.r = caller.a;
            this.c(caller.a, caller.b);
            this.P = caller.a;
            this.t = 0;
            this.N = false;
            PartyService.b(this.a);
            this.l0(caller, a.j("CALL_ACCEPT|", this.d, "|", T4.b0(this.P()), "|hd24|").append(callId).toString());
            this.u0(caller.a, caller.c, callId);
            PartyService.g(this.a);
        }
    }

    // Resets the peer-to-peer state; keeps the address if it belongs to the same uid. Suggested name: resetP2p.
    public final void a0(String uid, boolean keepKnownAddress) {
        this.U = null;
        this.V = 0;
        this.W = 0L;
        this.b0 = false;
        this.S = 0L;
        this.T = 0L;
        if (!keepKnownAddress || uid == null || !uid.equals(this.X)) {
            this.X = null;
            this.Y = null;
            this.Z = 0;
            this.a0 = null;
            return;
        }
    }

    // Accepts a friend request. Suggested name: acceptFriend.
    public final void b(R4 person) {
        person.j = false;
        person.k = false;
        person.i = true;
        this.e0();
        String myUid = this.d;
        String myName = T4.b0(this.P());
        int avatar = this.b.getInt("avatar", 0);
        this.m0(person, a.j("FACC|", myUid, "|", myName, "|").append(avatar).toString());
        this.Y(person);
        this.c.g();
    }

    // Adds a person to the party list. Suggested name: addPartyMember.
    public final void c(String uid, String name) {
        if (uid != null && !uid.isEmpty() && !uid.equals(this.d)) {
            if (!this.G0.contains(uid)) {
                this.G0.add(uid);
                CopyOnWriteArrayList copyOnWriteArrayList = this.H0;
                if (name != null && !name.isEmpty()) {
                    uid = name;
                }
                copyOnWriteArrayList.add(uid);
            }
            this.X();
        }
    }

    // Saves the last 60 messages of each chat as plain JSON, then uploads the vault. Suggested name: saveChats.
    public final synchronized void c0() {
        String suffix = this.e;
        try {
            JSONObject chats = new JSONObject();
            Iterator threads = this.g.entrySet().iterator();
            while (threads.hasNext()) {
                Map.Entry thread = (Map.Entry) threads.next();
                JSONArray list = new JSONArray();
                ArrayList messages = new ArrayList((Collection) thread.getValue());
                for (int i = Math.max(0, messages.size() - 60); i < messages.size(); i++) { // last 60 messages
                    Q4 message = (Q4) messages.get(i);
                    JSONObject item = new JSONObject().put("id", message.a).put("me", message.b).put("t", message.c).put("ts", message.d);
                    if (message.e != null && !message.e.isEmpty()) {
                        item = item.put("rx", message.e);
                    }
                    if (message.f) {
                        item = item.put("un", true);
                    }
                    list.put(item);
                }
                chats = chats.put((String) thread.getKey(), list);
            }
            try (FileOutputStream out = new FileOutputStream(new File(this.a.getFilesDir(), "social_chats" + suffix + ".json"))) {
                out.write(chats.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
        this.w0();
    }

    // Adds a message to a chat and saves. Suggested name: addMessage.
    public final void d(String uid, String id, boolean mine, String text) {
        ConcurrentHashMap concurrentHashMap = this.g;
        List list = (List)concurrentHashMap.get(uid);
        if (list == null) {
            list = Collections.synchronizedList(new ArrayList());
            concurrentHashMap.put(uid, list);
        }
        list.add(new Q4(id, mine, text, System.currentTimeMillis(), "", false));
        this.c0();
    }

    // Same as c0, without the vault upload. Suggested name: saveChatsLocal.
    public final synchronized void d0() {
        String suffix = this.e;
        try {
            JSONObject chats = new JSONObject();
            Iterator threads = this.g.entrySet().iterator();
            while (threads.hasNext()) {
                Map.Entry thread = (Map.Entry) threads.next();
                JSONArray list = new JSONArray();
                ArrayList messages = new ArrayList((Collection) thread.getValue());
                for (int i = Math.max(0, messages.size() - 60); i < messages.size(); i++) { // last 60 messages
                    Q4 message = (Q4) messages.get(i);
                    JSONObject item = new JSONObject().put("id", message.a).put("me", message.b).put("t", message.c).put("ts", message.d);
                    if (message.e != null && !message.e.isEmpty()) {
                        item = item.put("rx", message.e);
                    }
                    if (message.f) {
                        item = item.put("un", true);
                    }
                    list.put(item);
                }
                chats = chats.put((String) thread.getKey(), list);
            }
            try (FileOutputStream out = new FileOutputStream(new File(this.a.getFilesDir(), "social_chats" + suffix + ".json"))) {
                out.write(chats.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    // Saves friends and blocked people as plain JSON, then uploads the vault. Suggested name: saveFriends.
    public final synchronized void e0() {
        String suffix = this.e;
        try {
            JSONArray list = new JSONArray();
            Iterator people = this.f.values().iterator();
            while (people.hasNext()) {
                R4 person = (R4) people.next();
                if (!person.i && !person.j && !person.k) {
                    continue;
                }
                list.put(new JSONObject()
                        .put("uid", person.a)
                        .put("username", person.b)
                        .put("ip", person.c == null ? "" : person.c)
                        .put("av", person.f)
                        .put("friend", person.i)
                        .put("inReq", person.j)
                        .put("outReq", person.k));
            }
            try (FileOutputStream out = new FileOutputStream(new File(this.a.getFilesDir(), "social_friends" + suffix + ".json"))) {
                out.write(list.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
        try {
            JSONArray list = new JSONArray();
            Iterator blocked = this.k.iterator();
            while (blocked.hasNext()) {
                String uid = (String) blocked.next();
                list.put(new JSONObject().put("uid", uid).put("name", this.l.getOrDefault(uid, uid)));
            }
            try (FileOutputStream out = new FileOutputStream(new File(this.a.getFilesDir(), "social_blocked" + suffix + ".json"))) {
                out.write(list.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
        this.w0();
    }

    // Hands a screen picture to the decode thread; only the newest one is kept. Suggested name:
    // queueScreenPicture.
    public final void f(byte[] jpeg) {
        this.w0 = jpeg;
        if (this.x0.compareAndSet(false, true)) {
            this.y0.execute(new O4(this, 0));
            return;
        }
    }

    // Saves only the friends, without the vault upload. Suggested name: saveFriendsLocal.
    public final synchronized void f0() {
        String suffix = this.e;
        try {
            JSONArray list = new JSONArray();
            Iterator people = this.f.values().iterator();
            while (people.hasNext()) {
                R4 person = (R4) people.next();
                if (!person.i && !person.j && !person.k) {
                    continue;
                }
                list.put(new JSONObject()
                        .put("uid", person.a)
                        .put("username", person.b)
                        .put("ip", person.c == null ? "" : person.c)
                        .put("av", person.f)
                        .put("friend", person.i)
                        .put("inReq", person.j)
                        .put("outReq", person.k));
            }
            try (FileOutputStream out = new FileOutputStream(new File(this.a.getFilesDir(), "social_friends" + suffix + ".json"))) {
                out.write(list.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    // Sends a UDP packet to the call partner: LAN address first, then the punched path. False if there is none.
    // Suggested name: sendUdp.
    public final boolean g0(int length, byte[] data) {
        try {
            R4 person;
            DatagramPacket datagramPacket;
            DatagramSocket datagramSocket = this.C0;
            if (datagramSocket == null || datagramSocket.isClosed()) {
                return false;
            }
            long now = System.currentTimeMillis();
            if (this.P != null) {
                person = (R4)this.f.get(this.P);
            } else {
                person = null;
            }
            if (person != null && person.a() && (now - this.S) < 8000L) {
                datagramPacket = new DatagramPacket(data, length, InetAddress.getByName(person.c), 41442);
                datagramSocket.send(datagramPacket);
                return true;
            }
            InetAddress inetAddress = this.a0;
            int port = this.Z;
            if (!this.b0 || inetAddress == null || port <= 0 || (now - this.T) >= 8000L) {
                return false;
            }
            datagramPacket = new DatagramPacket(data, length, inetAddress, port);
            datagramSocket.send(datagramPacket);
            return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    // Blocks a person. Suggested name: block.
    public final void h(R4 person) {
        if (person != null) {
            String text = person.a;
            if (text != null) {
                this.k.add(text);
                String text2 = person.b;
                if (text2 != null) {
                    this.l.put(person.a, text2);
                }
                person.i = false;
                person.j = false;
                person.k = false;
                if (!person.a.equals(this.r)) {
                    String text3 = person.b;
                    if (text3 != null && text3.equals(this.q)) {
                        this.p();
                    }
                } else {
                    this.p();
                }
                if (this.s != null && person.a.equals(this.s.a)) {
                    this.s = null;
                    NotifListener.i(this.a);
                }
                this.e0();
                this.c.g();
            }
        }
    }

    // Sends a friend request. Suggested name: requestFriend.
    public final void h0(R4 person) {
        if (!this.H(person.a)) {
            person.k = true;
            this.e0();
            String myUid = this.d;
            String myName = T4.b0(this.P());
            int avatar = this.b.getInt("avatar", 0);
            this.m0(person, a.j("FREQ|", myUid, "|", myName, "|").append(avatar).toString());
            this.c.g();
            return;
        }
    }

    // Announces this device on the LAN (HELLO). Suggested name: sendHello.
    public final void i() {
        if (this.b.getBoolean("guest_mode", false)) {
            return;
        }
        String text = this.P();
        if (!text.isEmpty()) {
            this.m.put(text.toLowerCase(Locale.ROOT), this.d);
            String text2 = this.d;
            String text3 = T4.b0(text);
            int n = this.b.getInt("avatar", 0);
            String text4 = T4.b0(this.c0);
            T4.o0(a.j("HELLO|", text2, "|", text3, "|").append(n).append("|").append(text4).toString(), null);
            return;
        }
    }

    // Answers a game invite. Suggested name: replyGameInvite.
    public final void i0(R4 person, String answer, String title) {
        if (title == null) {
            title = "";
        }
        String text4 = Base64.encodeToString(title.getBytes(StandardCharsets.UTF_8), 2);
        String text = this.d;
        String text2 = T4.b0(this.P());
        String text3 = T4.b0(answer);
        this.l0(person, a.j("GAME_INVITE_REPLY|", text, "|", text2, "|").append(text3).append("|").append(text4).toString());
    }

    // Creates the AudioTrack of a call: 24, 16 or 48 kHz, mono, 16-bit. Suggested name: createVoiceTrack.
    public final AudioTrack j() {
        int[] rates = new int[]{24000, 16000, 48000};
        for (int i = 0; i < 3; i++) {
            int rate = rates[i];
            try {
                int minimum = AudioTrack.getMinBufferSize(rate, 4, 2); // 4 = mono, 2 = 16-bit PCM
                if (minimum <= 0) {
                    continue;
                }
                int size = Math.max(4800, minimum * 3);
                AudioTrack track = null;
                try {
                    track = new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(1).build())
                            .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(2).setChannelMask(4).build())
                            .setBufferSizeInBytes(size)
                            .setTransferMode(1)
                            .setPerformanceMode(0)
                            .build();
                } catch (Throwable ignored) {
                }
                if (track == null || track.getState() != 1) {
                    if (track != null) {
                        try {
                            track.release();
                        } catch (Throwable ignored) {
                        }
                    }
                    track = new AudioTrack(3, rate, 4, 2, size, 1);
                }
                if (track.getState() == 1) {
                    this.t0 = rate;
                    track.play();
                    return track;
                }
                track.release();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    // Sends a chat message. The text is only Base64, not encrypted. Suggested name: sendMessage.
    public final void j0(R4 person, String input) {
        if (!this.I() && input != null && !input.trim().isEmpty()) {
            String text3 = input.trim();
            String text = this.d;
            long time = System.currentTimeMillis();
            long time2 = System.nanoTime() & 65535L;
            StringBuilder stringBuilder = new StringBuilder();
            String text2 = stringBuilder.append(text).append("_").append(time).append("_").append(time2).toString();
            this.d(person.a, text2, true, text3);
            String text4 = this.d;
            String text5 = T4.b0(this.P());
            String text6 = Base64.encodeToString(text3.getBytes(StandardCharsets.UTF_8), 2);
            this.m0(person, a.j("MSG|", text4, "|", text5, "|").append(text6).append("|").append(text2).toString());
            this.c.g();
        }
    }

    // Declines a friend request. Suggested name: declineFriend.
    public final void k(R4 person) {
        person.j = false;
        this.e0();
        this.c.g();
    }

    // Sends the own public address to the call partner, at most every 1.5 s unless forced. Suggested name:
    // sendPublicAddress.
    public final void k0(boolean force) {
        String publicIp = this.U;
        int publicPort = this.V;
        String peerUid = this.P;
        if (this.M && publicIp != null && !publicIp.isEmpty() && publicPort > 0 && peerUid != null) {
            long now = System.currentTimeMillis();
            if (force || (now - this.W) >= 1500L) {
                this.W = now;
                R4 person = (R4)this.f.get(peerUid);
                if (person != null) {
                    this.l0(person, a.j("P2P_ADDR|", this.d, "|", T4.b0(this.P()), "|").append(publicIp).append("|").append(publicPort).toString());
                }
            }
        }
    }

    // Declines an incoming call. Suggested name: declineCall.
    public final void l() {
        R4 caller = this.s;
        this.s = null;
        this.v = false;
        NotifListener.i(this.a);
        if (caller != null) {
            String text = this.d;
            String text2 = T4.b0(this.P());
            StringBuilder stringBuilder = new StringBuilder("CALL_END|");
            this.l0(caller, stringBuilder.append(text).append("|").append(text2).toString());
        }
        PartyService.g(this.a);
        this.c.g();
    }

    // Sends a signal once, with a new message id. Suggested name: sendSignal.
    public final void l0(R4 person, String message) {
        String text = this.d;
        long time = System.nanoTime();
        StringBuilder stringBuilder = new StringBuilder("mid_");
        this.n0(person, message, stringBuilder.append(text).append("_").append(time).toString());
    }

    // Sends a signal and starts a thread that repeats it. Suggested name: sendSignalWithRetry.
    public final void m0(R4 person, String message) {
        String text = this.d;
        long time = System.nanoTime();
        StringBuilder stringBuilder = new StringBuilder("mid_");
        String text2 = stringBuilder.append(text).append("_").append(time).toString();
        this.n0(person, message, text2);
        new Thread(new q(this, person, message, text2, 10), "metulas-sig-retry").start();
    }

    // True if there is a live UDP path. Suggested name: hasUdpPath.
    public final boolean n() {
        R4 person;
        long now = System.currentTimeMillis();
        if (this.P != null) {
            person = (R4)this.f.get(this.P);
        } else {
            person = null;
        }
        if ((person == null || !person.a() || (now - this.S) >= 8000L) && (!this.b0 || this.a0 == null || this.Z <= 0 || (now - this.T) >= 8000L)) {
            return false;
        }
        return true;
    }

    // Sends a signal text over TCP 41441 (LAN) and to the MQTT inbox of the person. Not encrypted. Suggested name:
    // deliver.
    public final void n0(R4 person, String message, String messageId) {
        if (person != null) {
            String text2 = a.n(message, "|", messageId);
            if (person.a()) {
                String text = person.c;
                if (text != null && !text.isEmpty()) {
                    new Thread(new W3(text, text2, 7), "metulas-tcp-tx").start();
                }
            }
            P1 p1Obj = this.D0;
            if (p1Obj != null) {
                String text3 = person.a;
                if (text3 != null && !text3.isEmpty() && !person.c()) {
                    String full = person.a;
                    StringBuilder stringBuilder = new StringBuilder("metulas/v5/inbox/");
                    p1Obj.d(stringBuilder.append(full).toString(), text2, false);
                }
            }
        }
    }

    // Ends the call, resets everything and tells all members. Suggested name: endCall.
    public final void p() {
        R4 peer = this.P != null ? (R4) this.f.get(this.P) : null;
        String voiceTopic = this.Q;
        String screenTopic = this.G;
        // the smali reads this.u and this.v here without any effect
        this.M = false;
        this.R = this.R + 1;
        this.P = null;
        this.Q = null;
        this.G = null;
        this.C = false;
        synchronized (this.B) {
            this.D = null;
            this.E = null;
        }
        this.F = 0L;
        this.x = 0.0f;
        this.y = 0.0f;
        this.O = false;
        this.J = null;
        this.K = null;
        this.a0(null, false);
        ArrayList members = new ArrayList();
        Iterator uids = this.G0.iterator();
        while (uids.hasNext()) {
            R4 person = (R4) this.f.get((String) uids.next());
            if (person != null && !members.contains(person)) {
                members.add(person);
            }
        }
        if (peer != null && !members.contains(peer)) {
            members.add(peer);
        }
        this.G0.clear();
        this.H0.clear();
        this.I0 = null;
        this.J0 = null;
        this.q = null;
        this.r = null;
        this.s = null;
        this.u = false;
        this.v = false;
        this.w = false;
        this.t = 0;
        this.N = false;
        NotifListener.i(this.a);
        if (voiceTopic != null && this.D0 != null) {
            this.D0.g(voiceTopic.concat("+"));
        }
        if (screenTopic != null && this.D0 != null) {
            if (this.D0.c()) {
                this.D0.e(a.h(screenTopic, this.d), new byte[0], false); // empty picture = sharing stopped
            }
            this.D0.g(screenTopic.concat("+"));
        }
        DatagramSocket socket = this.C0;
        if (socket != null) {
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
            this.C0 = null;
        }
        synchronized (this.r0) {
            AudioTrack track = this.s0;
            this.s0 = null;
            if (track != null) {
                try {
                    track.pause();
                    track.flush();
                    track.stop();
                    track.release();
                } catch (Throwable ignored) {
                }
            }
        }
        this.v0.clear();
        this.w0 = null;
        PartyService.e(this.a, false);
        this.b.edit().putBoolean("mic_muted", false).apply();
        try {
            AudioManager audio = (AudioManager) this.a.getSystemService("audio");
            if (audio != null) {
                audio.setMicrophoneMute(false);
                audio.setMode(0);
            }
        } catch (Throwable ignored) {
        }
        if (!members.isEmpty()) {
            String message = "CALL_END|" + this.d + "|" + T4.b0(this.P());
            String messageId = "mid_" + this.d + "_" + System.nanoTime();
            int count = members.size();
            for (int i = 0; i < count; i++) {
                this.n0((R4) members.get(i), message, messageId);
            }
            new Thread(new q(this, members, message, messageId, 8), "metulas-end-retry").start();
        }
        PartyService.g(this.a);
        this.c.g();
    }

    // Asks the LAN for a user name (WHOIS). Suggested name: findOnLan.
    public final void p0(String name) {
        if (name != null && !name.isEmpty()) {
            String text = this.d;
            String text2 = T4.b0(name);
            StringBuilder stringBuilder = new StringBuilder("WHOIS|");
            T4.o0(stringBuilder.append(text).append("|").append(text2).toString(), null);
        }
    }

    // Finds a person by uid or name; a "pending:" entry only if there is nothing better. Suggested name:
    // findPerson.
    public final R4 q(String input) {
        R4 pending = null;
        if (input == null) {
            return null;
        }
        String text = input.trim().replaceFirst("^@", "");
        ConcurrentHashMap people = this.f;
        R4 direct = (R4)people.get(text);
        if (direct != null) {
            return direct;
        }
        Iterator iterator = people.values().iterator();
        while (iterator.hasNext()) {
            R4 candidate = (R4)iterator.next();
            String key = candidate.b;
            if (key != null && text.equalsIgnoreCase(key)) {
                if (candidate.c()) {
                    pending = candidate;
                } else {
                    return candidate;
                }
            }
        }
        return pending;
    }

    // Sets the account password (creates the vault). Suggested name: setPassword.
    public final void q0(String password, S4 callback) {
        String text = this.P();
        if (text.isEmpty()) {
            callback.a("Set a username first", false);
            return;
        }
        if (password != null && password.length() >= 4) {
            new Thread(new o(this, text.toLowerCase(Locale.ROOT), password, text, callback, 2), "metulas-vault-set").start();
            return;
        }
        S4 s4Obj = callback;
        s4Obj.a("Password must be at least 4 characters", false);
    }

    // Blocked people as {uid, name}, sorted by name. Suggested name: blockedList.
    public final ArrayList r() {
        String text2;
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.k.iterator();
        while (iterator.hasNext()) {
            String text = (String)iterator.next();
            text2 = (String)this.l.get(text);
            if (text2 == null || text2.isEmpty()) {
                text2 = text;
            }
            arrayList.add(new String[]{text, text2});
        }
        Collections.sort(arrayList, new n(15));
        return arrayList;
    }

    // Changes the own status text and publishes it. Suggested name: setStatus.
    public final void r0(String status) {
        if (status == null || status.isEmpty()) {
            status = "In Home";
        }
        if (!status.equals(this.c0)) {
            this.c0 = status;
            this.U();
        }
    }

    // Copy of the messages of a chat. Suggested name: messages.
    public final List s(String uid) {
        List list = (List)this.g.get(uid);
        if (list != null) {
            return new ArrayList(list);
        }
        return Collections.EMPTY_LIST;
    }

    // Turns guest mode on or off. Suggested name: setGuestMode.
    public final void s0(boolean guest) {
        SharedPreferences.Editor editor;
        if (guest) {
            if (this.M || this.q != null || this.s != null) {
                this.p();
            }
            this.p = null;
            editor = this.b.edit().putBoolean("guest_mode", true).putString("profile_name", "");
        } else {
            editor = this.b.edit().putBoolean("guest_mode", false);
        }
        editor.apply();
        this.c.g();
    }

    // Friends, sorted by P4. Suggested name: friends.
    public final ArrayList t() {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.f.values().iterator();
        while (iterator.hasNext()) {
            R4 person = (R4)iterator.next();
            if (person.i && !person.c() && !this.d.equals(person.a) && !this.H(person.a)) {
                arrayList.add(person);
            }
        }
        Collections.sort(arrayList, new P4(System.currentTimeMillis()));
        return arrayList;
    }

    // Starts or stops screen sharing. Suggested name: setScreenSharing.
    public final void t0(boolean sharing) {
        if (this.C == sharing) {
            return;
        }
        this.C = sharing;
        if (!sharing) {
            synchronized (this.B) {
                this.E = null;
            }
            String topic = this.G;
            P1 client = this.D0;
            if (topic != null && client != null && client.c()) {
                client.e(a.h(topic, this.d), new byte[0], false); // empty picture = sharing stopped
            }
        }
        this.c.g();
    }

    // Own voice level for the UI, 0 to 1. Suggested name: localLevel.
    public final float u() {
        float fade;
        if (!this.M || this.N || this.t == 2) {
            return 0.0f;
        }
        long age = System.currentTimeMillis() - this.z;
        if (age > 260L) {
            return 0.0f;
        }
        float level = this.x;
        if (level < 0.032f) {
            return 0.0f;
        }
        if (age < 120L) {
            fade = 1.0f;
        } else {
            fade = Math.max(0.0f, (1.0f - ((float)(age - 120L) / 140.0f)));
        }
        return Math.min(1.0f, ((level - 0.032f) / 0.14f)) * fade;
    }

    // Starts or refreshes a call: topics, threads, sockets. Suggested name: startCall.
    public final void u0(String peerUid, String peerIp, String callId) {
        if ((peerUid == null || peerUid.isEmpty()) && (peerIp == null || peerIp.isEmpty()) && (callId == null || callId.isEmpty())) {
            return;
        }
        if (callId == null || callId.isEmpty()) {
            callId = T4.E0(this.d, peerUid);
        }
        String voiceTopic = callId != null ? a.i("metulas/v5/voice/", callId, "/") : null;
        if (this.M && voiceTopic != null && voiceTopic.equals(this.Q)) { // already in this call: refresh only
            if (this.Q != null && this.D0 != null) {
                this.D0.f(this.Q + "+");
            }
            if (this.G != null && this.D0 != null) {
                this.D0.f(this.G + "+");
            }
            this.k0(true);
            if (!this.b0 && this.Y != null && this.Z > 0) {
                this.K(this.Y, this.Z, this.R);
            }
            try {
                AudioManager audio = (AudioManager) this.a.getSystemService("audio");
                if (audio != null) {
                    audio.setMicrophoneMute(this.N);
                }
            } catch (Throwable ignored) {
            }
            return;
        }
        int session = this.R + 1;
        this.R = session;
        this.a0(peerUid, true);
        this.M = true;
        this.P = peerUid;
        this.e0 = System.currentTimeMillis();
        this.f0 = false;
        this.g0 = false;
        this.h0 = 0L;
        this.i0 = false;
        this.m0 = -1;
        this.q0 = null;
        this.v0.clear();
        this.w0 = null;
        this.x = 0.0f;
        this.y = 0.0f;
        String screenTopic = callId != null ? a.i("metulas/v5/screen/", callId, "/") : null;
        this.Q = voiceTopic;
        this.G = screenTopic;
        if (voiceTopic != null && this.D0 != null) {
            this.D0.f(voiceTopic.concat("+"));
        }
        if (screenTopic != null && this.D0 != null) {
            this.D0.f(screenTopic.concat("+"));
        }
        PartyService.b(this.a);
        PartyService.g(this.a);
        try {
            AudioManager audio = (AudioManager) this.a.getSystemService("audio");
            if (audio != null) {
                audio.setMode(0);
                audio.setMicrophoneMute(this.N);
            }
        } catch (Throwable ignored) {
        }
        new Thread(new L4(this, session, peerUid, 0), "metulas-call-hb").start();
        synchronized (this.r0) {
            this.s0 = this.j();
        }
        new Thread(new C(this, session, 6), "metulas-voice-play").start();
        new Thread(new L4(this, session, peerUid, 1), "metulas-voice-rx").start();
        new Thread(new g0(this, session, peerUid, voiceTopic, 2), "metulas-voice-tx").start();
    }

    // Known people who are not friends, online ones first. Suggested name: suggestions.
    public final ArrayList v() {
        ArrayList result = new ArrayList();
        R4[] sorted;
        synchronized (this) {
            long uptime = SystemClock.uptimeMillis();
            long now = System.currentTimeMillis();
            if (this.F0 != 0L && uptime - this.F0 < 1000L) {
                sorted = this.E0;
            } else {
                ArrayList rows = new ArrayList();
                Iterator people = this.f.values().iterator();
                while (people.hasNext()) {
                    R4 person = (R4) people.next();
                    String name = person.b;
                    if (name == null || name.isEmpty()) {
                        continue;
                    }
                    // "0" = seen in the last 75 s, so online people come first
                    boolean online = person.g > 0L && now - person.g < 75000L;
                    rows.add(new Object[]{person, (online ? "0" : "1") + name.toLowerCase(Locale.ROOT)});
                }
                Collections.sort(rows, new n(14));
                int count = rows.size();
                sorted = new R4[count];
                for (int i = 0; i < count; i++) {
                    sorted[i] = (R4) ((Object[]) rows.get(i))[0];
                }
                this.E0 = sorted;
                this.F0 = uptime;
            }
        }
        for (R4 person : sorted) {
            if (!person.i && !person.j && !person.c() && !this.d.equals(person.a) && !this.H(person.a) && person.b != null && !person.b.isEmpty()) {
                result.add(person);
            }
        }
        return result;
    }

    // Wraps the vault key with an Android Keystore key and saves it. Suggested name: storeVaultKey.
    public final void v0(byte[] key, byte[] salt) {
        try {
            String keyOwner;
            String suffix = this.e;
            if (this.d == null) {
                keyOwner = "0";
            } else {
                keyOwner = this.d;
            }
            String alias = ("metulas_vk_" + keyOwner);
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (!keyStore.containsAlias(alias)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
                keyGenerator.init(new KeyGenParameterSpec.Builder(alias, 3).setBlockModes(new String[]{"GCM"}).setEncryptionPaddings(new String[]{"NoPadding"}).setKeySize(256).build());
                keyGenerator.generateKey();
            }
            SecretKey secretKey = (SecretKey)keyStore.getKey(alias, null);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(1, secretKey);
            byte[] wrapped = cipher.getIV();
            byte[] bytes = cipher.doFinal(key);
            SharedPreferences.Editor editor = this.b.edit();
            String text4 = ("vault_wk" + suffix);
            editor.putString(text4, Base64.encodeToString(bytes, 2)).putString(("vault_wiv" + suffix), Base64.encodeToString(wrapped, 2)).putString(("vault_salt" + suffix), Base64.encodeToString(salt, 2)).apply();
        } catch (Throwable ignored) {
        }
    }

    // Sent friend requests, sorted by name. Suggested name: outgoingRequests.
    public final ArrayList w() {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.f.values().iterator();
        while (iterator.hasNext()) {
            R4 person = (R4)iterator.next();
            if (person.k && !person.i && !this.d.equals(person.a) && !this.H(person.a)) {
                arrayList.add(person);
            }
        }
        Collections.sort(arrayList, new n(16));
        return arrayList;
    }

    // Uploads the vault in the background when a key is there. Suggested name: syncVault.
    public final void w0() {
        String name = this.P();
        if (name.isEmpty()) {
            return;
        }
        byte[] key = this.L();
        if (key == null) {
            return;
        }
        SharedPreferences sharedPreferences = this.b;
        String suffix = this.e;
        StringBuilder stringBuilder = new StringBuilder("vault_salt");
        String salt = sharedPreferences.getString(stringBuilder.append(suffix).toString(), "");
        if (!salt.isEmpty()) {
            new Thread(new q(this, salt, name, key, 9), "metulas-vault-sync").start();
            return;
        }
    }

    // Voice level of the other side for the UI, 0 to 1. Suggested name: remoteLevel.
    public final float x() {
        float fade;
        if (!this.M || !this.w) {
            return 0.0f;
        }
        long age = System.currentTimeMillis() - this.A;
        if (age > 280L) {
            return 0.0f;
        }
        float level = this.y;
        if (level < 0.028f) {
            return 0.0f;
        }
        if (age < 140L) {
            fade = 1.0f;
        } else {
            fade = Math.max(0.0f, (1.0f - ((float)(age - 140L) / 140.0f)));
        }
        return Math.min(1.0f, ((level - 0.028f) / 0.14f)) * fade;
    }

    // Mutes or unmutes a chat. Suggested name: toggleMute.
    public final void x0(String uid) {
        if (uid != null && !uid.isEmpty()) {
            if (!this.i.remove(uid)) {
                this.i.add(uid);
            }
            this.b.edit().putStringSet(a.m("social_muted_threads", this.e), new HashSet(this.i)).apply();
            this.c.g();
        }
    }

    // Received friend requests. Suggested name: incomingRequests.
    public final ArrayList y() {
        ArrayList arrayList = new ArrayList();
        Iterator iterator = this.f.values().iterator();
        while (iterator.hasNext()) {
            R4 person = (R4)iterator.next();
            if (person.j && !person.i && !this.d.equals(person.a) && !this.H(person.a)) {
                arrayList.add(person);
            }
        }
        return arrayList;
    }

    // Unread messages of all chats that are not muted. Suggested name: totalUnread.
    public final int z() {
        Iterator iterator = this.h.entrySet().iterator();
        int n = 0;
        while (iterator.hasNext()) {
            Map.Entry entry = (Map.Entry)iterator.next();
            Object object = entry.getKey();
            Set set = this.i;
            if (!set.contains(object) && entry.getValue() != null && ((Integer)entry.getValue()).intValue() > 0) {
                n = ((Integer)entry.getValue()).intValue() + n;
            }
        }
        return n;
    }

    // Unblocks a person. Suggested name: unblock.
    public final void z0(String uid) {
        if (uid != null) {
            this.k.remove(uid);
            this.l.remove(uid);
            this.e0();
            this.c.g();
            return;
        }
    }
}
