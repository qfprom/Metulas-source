package o;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.graphics.Bitmap;
import android.media.AudioRecord;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AutomaticGainControl;
import android.media.audiofx.NoiseSuppressor;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.Serializable;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import org.json.JSONObject;

// Collected lambdas with one number and three objects. The smali folder is o/g0.1; the class is o.g0.
public final class g0 implements Runnable {
    public final int a;    // synthetic: which lambda
    public final int b;    // synthetic
    public final Object c; // synthetic
    public final Object d; // synthetic
    public final Object e; // synthetic

    public g0(Object c, int b, String d, Serializable e, int a) { // synthetic
        this.a = a;
        this.c = c;
        this.b = b;
        this.d = d;
        this.e = e;
    }

    public g0(Object c, Object d, int b, Object e, int a) { // synthetic
        this.a = a;
        this.c = c;
        this.d = d;
        this.b = b;
        this.e = e;
    }

    public g0(J4 c, String d, String e, int b) { // synthetic
        this.a = 1;
        this.c = c;
        this.d = d;
        this.e = e;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        switch (this.a) {
            case 0: // Bluetooth input: sends one report (number b, bytes e) to the device
                try {
                    ((BluetoothHidDevice) this.c).sendReport((BluetoothDevice) this.d, this.b, (byte[]) this.e);
                } catch (Throwable error) {
                    Log.w("BtRemote", "send ".concat(String.valueOf(error)));
                }
                return;
            case 1:
                addAccount((J4) this.c, (String) this.d, (String) this.e, this.b);
                return;
            case 2:
                sendVoice((T4) this.c, this.b, (String) this.d, (String) this.e);
                return;
            case 3: { // web picture: from the cache folder or the net, then into the memory cache
                String name = (String) this.c;
                String address = (String) this.d;
                Runnable done = (Runnable) this.e;
                try {
                    File file = new File(W4.h, name); // field h
                    byte[] bytes = W4.h(file); // method h
                    if (bytes == null) {
                        bytes = W4.e(address); // method e
                        if (bytes != null) {
                            W4.i(file, bytes);
                        }
                    }
                    Bitmap picture = bytes == null ? null : W4.b(this.b, bytes);
                    if (picture != null) {
                        synchronized (W4.g) {
                            W4.g.put(name, picture);
                        }
                        try {
                            done.run();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        W4.f.add(name); // do not try again
                    }
                } catch (Throwable ignored) {
                    W4.f.add(name);
                }
                W4.e.remove(name); // field e
                return;
            }
            default: { // stick selection in a web page: answer of the script that looks for the next target
                ArrayList targets = (ArrayList) this.e;
                y5 stick = (y5) this.c;
                if (this.b != stick.A) { // an older question
                    return;
                }
                J4 shell = stick.a;
                if (!shell.e5() || !stick.i()) { // method e5
                    return;
                }
                String answer = (String) this.d;
                if (answer == null) {
                    return;
                }
                try {
                    if (answer.equals("null")) {
                        return;
                    }
                    JSONObject json = new JSONObject(answer);
                    int own = json.optInt("own", -1);
                    if (own >= 0) { // a button of the browser itself
                        if (own < targets.size()) {
                            stick.b((x5) targets.get(own), SystemClock.uptimeMillis());
                        }
                        return;
                    }
                    if (stick.d >= 0) {
                        shell.R4(stick.d);
                    }
                    stick.c = true;
                    stick.d = 64;
                    stick.e = null;
                    stick.h = null;
                    stick.f = (float) json.getDouble("x");
                    stick.g = (float) json.getDouble("y");
                } catch (Exception error) {
                    Log.w("Metulas", "stick: ".concat(String.valueOf(error)));
                }
                return;
            }
        }
    }

    // Not a method in the app: case 1. Adds an account to this headset (four at most, no user name twice).
    private static void addAccount(J4 shell, String user, String name, int colour) {
        shell.p3(); // method p3
        ArrayList accounts = shell.Y7;
        if (accounts.size() >= 4) {
            return;
        }
        int count = accounts.size();
        for (int n = 0; n < count; n++) {
            String other = ((A4) accounts.get(n)).c;
            if (other != null && other.equalsIgnoreCase(user)) {
                shell.Y0.g("ui_select_neg_m.ogg");
                shell.U6("Username @" + user + " is already taken");
                return;
            }
        }
        A4 account = new A4();
        account.a = "u" + System.currentTimeMillis();
        account.b = name;
        account.c = user;
        account.d = "";
        account.e = colour;
        account.f = -1;
        account.g = false;
        account.h = "";
        accounts.add(account);
        shell.B6();
        shell.e8 = false;
        shell.h8 = "";
        shell.Y0.g("ui_success_01.ogg");
        shell.U6("Added " + account.b + " (@" + account.c + ") to this headset");
        shell.R4(shell.N3);
    }

    // Not a method in the app: case 2, the microphone thread of a party. Records 24 kHz mono (or 16 kHz, converted),
    // filters, measures the level, and sends blocks of up to 960 bytes: direct to the friend (port 41442), through the
    // relay a0 and Z, and when neither answers through the message connection D0 with topic + own id.
    // It runs while T4.L and T4.M are on and T4.R is this thread's number.
    private static void sendVoice(T4 party, int number, String friend, String topic) {
        AudioRecord recorder = null;
        AcousticEchoCanceler echo = null;
        NoiseSuppressor noise = null;
        AutomaticGainControl gain = null;
        try {
            while (party.L && party.M && party.R == number
                    && party.a.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                Thread.sleep(350L);
            }
            if (party.L && party.M && party.R == number) {
                for (int n = 0; n < 20 && party.C0 == null && party.L && party.M && party.R == number; n++) {
                    Thread.sleep(25L);
                }
                int rate = 24000;
                int size = AudioRecord.getMinBufferSize(24000, 16, 2);
                if (size <= 0) {
                    rate = 16000;
                    size = AudioRecord.getMinBufferSize(16000, 16, 2);
                }
                if (size > 0) {
                    size = Math.max(1920, size);
                    boolean plainMic = false; // false: source 7 (voice communication), true: source 1 (microphone)
                    try {
                        recorder = new AudioRecord(7, rate, 16, 2, size * 2);
                    } catch (Throwable ignored) {
                        recorder = null;
                    }
                    if (recorder == null || recorder.getState() != 1) {
                        if (recorder != null) {
                            try {
                                recorder.release();
                            } catch (Throwable ignored) {
                            }
                        }
                        recorder = new AudioRecord(1, rate, 16, 2, size * 2);
                        plainMic = true;
                    }
                    if (recorder.getState() == 1) {
                        int session = recorder.getAudioSessionId();
                        if (Build.VERSION.SDK_INT >= 30) {
                            try {
                                if (AcousticEchoCanceler.isAvailable()) {
                                    echo = AcousticEchoCanceler.create(session);
                                    if (echo != null) {
                                        echo.setEnabled(true);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            try {
                                if (NoiseSuppressor.isAvailable()) {
                                    noise = NoiseSuppressor.create(session);
                                    if (noise != null) {
                                        noise.setEnabled(true);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            try {
                                if (AutomaticGainControl.isAvailable()) {
                                    gain = AutomaticGainControl.create(session);
                                    if (gain != null) {
                                        gain.setEnabled(true);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                        recorder.startRecording();
                        int block = rate == 24000 ? 960 : 640;
                        byte[] raw = new byte[block];
                        byte[] sound = new byte[960];
                        byte[] packet = new byte[964];
                        System.arraycopy(T4.O0, 0, packet, 0, 4);
                        byte[] wide = new byte[964];
                        System.arraycopy(T4.R0, 0, wide, 0, 4);
                        byte[] narrow = new byte[480];
                        long lastKeep = 0L;  // last time a sign of life went to the relay
                        int silent = 0;      // blocks with only zeros; 999 after the first real sound
                        int filled = 0;      // bytes waiting in wide or narrow
                        int empty = 0;       // reads without data
                        float lastSample = 0.0f;
                        float filtered = 0.0f;
                        while (party.L && party.M && party.R == number) {
                            int read = recorder.read(raw, 0, block);
                            DatagramSocket socket = party.C0;
                            long now = System.currentTimeMillis();
                            if (read <= 0) {
                                empty++;
                                if (empty >= 10) { // the recorder is dead: start again with the plain microphone
                                    try {
                                        recorder.stop();
                                        recorder.release();
                                        AudioRecord next = new AudioRecord(1, rate, 16, 2, size * 2);
                                        if (next.getState() == 1) {
                                            next.startRecording();
                                            recorder = next;
                                            plainMic = true;
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    empty = 0;
                                }
                                Thread.sleep(15L);
                                continue;
                            }
                            int length;
                            if (rate == 24000) {
                                System.arraycopy(raw, 0, sound, 0, read);
                                length = read;
                            } else {
                                byte[] converted = T4.Z(read, raw);
                                length = Math.min(960, converted.length);
                                System.arraycopy(converted, 0, sound, 0, length);
                            }
                            empty = 0;
                            if (length <= 0 || party.N) { // N: microphone off
                                party.x = 0.0f;
                                InetAddress relay = party.a0;
                                int port = party.Z;
                                if (party.b0 && relay != null && port > 0 && socket != null && !socket.isClosed()
                                        && now - lastKeep > 3500L) {
                                    try {
                                        socket.send(new DatagramPacket(T4.N0, T4.N0.length, relay, port));
                                    } catch (Throwable ignored) {
                                    }
                                    lastKeep = now;
                                }
                                filled = 0;
                                continue;
                            }
                            if (!plainMic && silent < 45) {
                                boolean heard = false;
                                for (int n = 0; n + 1 < length; n += 8) {
                                    if (sound[n] != 0 || sound[n + 1] != 0) {
                                        heard = true;
                                        break;
                                    }
                                }
                                if (heard) {
                                    silent = 999;
                                } else {
                                    silent++;
                                    if (silent == 40) { // source 7 gives only zeros: take the plain microphone
                                        try {
                                            recorder.stop();
                                            recorder.release();
                                            AudioRecord next = new AudioRecord(1, rate, 16, 2, size * 2);
                                            if (next.getState() == 1) {
                                                next.startRecording();
                                                recorder = next;
                                                plainMic = true;
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                    }
                                }
                            }
                            // High-pass filter with gain 1.15, and the level.
                            int samples = length / 2;
                            double sum = 0.0;
                            for (int n = 0; n < samples; n++) {
                                float sample = (short) ((sound[n * 2] & 255) | (sound[n * 2 + 1] << 8));
                                filtered = (filtered + sample - lastSample) * 0.978f;
                                int value = Math.max(-32767, Math.min(32767, Math.round(1.15f * filtered)));
                                sound[n * 2] = (byte) (value & 255);
                                sound[n * 2 + 1] = (byte) ((value >> 8) & 255);
                                double part = value / 32768.0;
                                sum += part * part;
                                lastSample = sample;
                            }
                            float level = samples > 0 ? (float) Math.sqrt(sum / samples) : 0.0f;
                            if (level > party.x) {
                                party.x = level * 0.55f + party.x * 0.45f;
                            } else {
                                party.x = level * 0.22f + party.x * 0.78f;
                            }
                            if (party.x > 0.025f) {
                                party.z = now; // last time the user spoke
                            }
                            R4 contact = friend != null ? (R4) party.f.get(friend) : null;
                            String address = contact != null && contact.a() ? contact.c : null;
                            boolean direct = address != null && !address.isEmpty();
                            InetAddress relay = party.a0;
                            int port = party.Z;
                            boolean plain = party.O; // true: unpacked sound
                            if (socket != null && !socket.isClosed() && (direct || (relay != null && port > 0))) {
                                byte[] data;
                                int count;
                                if (plain) {
                                    System.arraycopy(sound, 0, packet, 4, length);
                                    data = packet;
                                    count = length + 4;
                                } else {
                                    data = T4.o(length, sound);
                                    count = data.length;
                                }
                                try {
                                    socket.send(direct
                                            ? new DatagramPacket(data, count, InetAddress.getByName(address), 41442)
                                            : new DatagramPacket(data, count, relay, port));
                                } catch (Throwable ignored) {
                                }
                            }
                            boolean directWorks = direct && now - party.S < 5000L;
                            boolean relayWorks = party.b0 && relay != null && port > 0 && now - party.T < 8000L;
                            boolean heardBack = !party.i0 || now - party.h0 < 9000L;
                            P1 messages = party.D0;
                            if (((directWorks || relayWorks) && heardBack) || topic == null || messages == null || !messages.c()) {
                                filled = 0;
                            } else if (plain) {
                                byte[] packed = T4.o(length, sound);
                                for (int n = 0; n + 1 < packed.length && filled < 960; n += 2) {
                                    wide[filled + 4] = T4.R((short) ((packed[n + 1] << 8) | (packed[n] & 255)));
                                    filled++;
                                }
                                if (filled >= 960) {
                                    byte[] out = new byte[filled + 4];
                                    System.arraycopy(wide, 0, out, 0, filled + 4);
                                    party.D0.e(topic + party.d, out, false);
                                    filled = 0;
                                }
                            } else { // every third sample: 8 kHz
                                for (int n = 0; n + 5 < length && filled < 480; n += 6) {
                                    narrow[filled] = T4.R((short) ((sound[n] & 255) | (sound[n + 1] << 8)));
                                    filled++;
                                }
                                if (filled >= 480) {
                                    byte[] out = new byte[filled];
                                    System.arraycopy(narrow, 0, out, 0, filled);
                                    party.D0.e(topic + party.d, out, false);
                                    filled = 0;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        // In smali this end stands at each exit; the calls are the same.
        party.x = 0.0f;
        if (echo != null) {
            try {
                echo.release();
            } catch (Throwable ignored) {
            }
        }
        if (noise != null) {
            try {
                noise.release();
            } catch (Throwable ignored) {
            }
        }
        if (gain != null) {
            try {
                gain.release();
            } catch (Throwable ignored) {
            }
        }
        if (recorder != null) {
            try {
                recorder.stop();
                recorder.release();
            } catch (Throwable ignored) {
            }
        }
    }
}
