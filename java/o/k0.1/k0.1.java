package o;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothManager;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

/**
 * Bluetooth keyboard, mouse and media keys for a PC. Uses the HID device profile, or class H (Bluetooth LE) when
 * that profile is missing. Suggested name: BluetoothRemote.
 * States in a: 0 off, 1 permission missing, 2 not possible, 3 Bluetooth is off, 4 starting,
 * 5 waiting for a PC (set by h case 1 and the callbacks), 6 connected.
 */
public final class k0 {
    public static final String[] r = {
        "android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_ADVERTISE"
    };
    /** HID report descriptor, 138 bytes. Reports: 1 keyboard, 2 pointer (absolute), 3 media keys. */
    public static final byte[] s;

    static {
        byte[] descriptor = new byte[138];
        for (int index = 0; index < 138; index++) {
            descriptor[index] = (byte) Integer.parseInt("05010906a1018501050719e029e71500250175019508810295017508810195067508150025650507190029658100c005010902a10185020901a1000509190129031500250195037501810295017505810305010930093116000026ff7f75109502810209381581257f750895018106c0c0050c0901a1018503150026ff0319002aff03751095018100c0".substring(index * 2, index * 2 + 2), 16);
        }
        s = descriptor;
    }

    public volatile int a;
    public volatile String b;                    // name of the connected PC
    public final Activity c;
    public final SharedPreferences d;
    public final w0 e;                           // run() after a state change
    public BluetoothAdapter f;
    public volatile BluetoothHidDevice g;
    public volatile BluetoothDevice h;           // connected PC (HID profile)
    public HandlerThread i;                      // "metulas-bt"
    public Handler j;
    public int k;                                // pressed mouse buttons, bit mask
    public int l;
    public volatile H m;                         // Bluetooth LE server, null when the HID profile is used
    public float n;                              // pointer x, 0..1
    public float o;                              // pointer y, 0..1
    public final i0 p;                           // service listener
    public final j0 q;                           // HID callback

    // Constructor: only stores its arguments; f starts Bluetooth.
    public k0(Activity activity, SharedPreferences preferences, w0 onChanged) {
        this.a = 0;
        this.b = "";
        this.p = new i0(this);
        this.q = new j0(this);
        this.c = activity;
        this.d = preferences;
        this.e = onChanged;
    }

    // Moves the pointer and presses or releases a mouse button. Suggested name: mouseButton.
    public final void a(float x, float y, int button, boolean down) {
        this.n = x;
        this.o = y;
        this.k = down ? this.k | 1 << button : this.k & ~(1 << button);
        this.c(0);
    }

    // Types a Windows virtual key code with HID modifiers; media keys go out as report 3.
    // Suggested name: typeKey.
    public final void b(int modifiers, int virtualKey) {
        int media;
        switch (virtualKey) {
            case 0xad: media = 0xe2; break;  // mute
            case 0xae: media = 0xea; break;  // volume down
            case 0xaf: media = 0xe9; break;  // volume up
            case 0xb0: media = 0xb5; break;  // next
            case 0xb1: media = 0xb6; break;  // previous
            case 0xb3: media = 0xcd; break;  // play or pause
            default: media = 0; break;       // also 0xb2 (stop)
        }
        if (media != 0) {
            this.e(3, new byte[] {(byte) media, 0});
            this.e(3, new byte[2]);
            return;
        }
        if (virtualKey == 0x5b) {
            modifiers |= 8;
        }
        int usage = 0;
        if (virtualKey >= 0x41 && virtualKey <= 0x5a) {
            usage = virtualKey - 0x3d;       // A..Z
        } else if (virtualKey >= 0x31 && virtualKey <= 0x39) {
            usage = virtualKey - 0x13;       // 1..9
        } else if (virtualKey >= 0x70 && virtualKey <= 0x7b) {
            usage = virtualKey - 0x36;       // F1..F12
        } else {
            switch (virtualKey) {
                case 0x08: usage = 0x2a; break;  // backspace
                case 0x09: usage = 0x2b; break;  // tab
                case 0x0d: usage = 0x28; break;  // enter
                case 0x1b: usage = 0x29; break;  // escape
                case 0x30: usage = 0x27; break;  // 0
                case 0x20: usage = 0x2c; break;  // space
                case 0x21: usage = 0x4b; break;  // page up
                case 0x22: usage = 0x4e; break;  // page down
                case 0x23: usage = 0x4d; break;  // end
                case 0x24: usage = 0x4a; break;  // home
                case 0x25: usage = 0x50; break;  // left
                case 0x26: usage = 0x52; break;  // up
                case 0x27: usage = 0x4f; break;  // right
                case 0x28: usage = 0x51; break;  // down
                case 0x2c: usage = 0x46; break;  // print screen
                case 0x2d: usage = 0x49; break;  // insert
                case 0x2e: usage = 0x4c; break;  // delete
                default: break;
            }
        }
        this.d(modifiers, usage);
    }

    // Sends the pointer report: buttons, x and y as 0..32767 (low byte first), wheel. Suggested name: sendPointer.
    public final void c(int wheel) {
        int buttons = this.k;
        int x = Math.round(Math.max(0.0f, Math.min(1.0f, this.n)) * 32767.0f);
        int y = Math.round(Math.max(0.0f, Math.min(1.0f, this.o)) * 32767.0f);
        this.e(2, new byte[] {(byte) buttons, (byte) x, (byte) (x >> 8), (byte) y, (byte) (y >> 8), (byte) wheel});
    }

    // Sends modifier down, key down, all up. Suggested name: tapKey.
    public final void d(int modifiers, int usage) {
        if (modifiers == 0 && usage == 0) {
            return;
        }
        if (modifiers != 0) {
            this.e(1, new byte[] {(byte) modifiers, 0, 0, 0, 0, 0, 0, 0});
        }
        this.e(1, new byte[] {(byte) modifiers, 0, (byte) usage, 0, 0, 0, 0, 0});
        this.e(1, new byte[8]);
    }

    // Sends a report on the Bluetooth thread: H first (h case 2), else the HID profile (g0 case 0).
    // Suggested name: sendReport.
    public final void e(int reportId, byte[] data) {
        H server = this.m;
        if (server != null) {
            this.j.post(new h(server, reportId, data, 2));
            return;
        }
        BluetoothHidDevice hid = this.g;
        BluetoothDevice device = this.h;
        if (hid == null || device == null) {
            return;
        }
        this.j.post(new g0(hid, device, reportId, data, 0));
    }

    // Starts Bluetooth. askPermission shows the permission dialog when needed (D case 2).
    // Suggested name: start.
    public final synchronized void f(boolean askPermission) {
        if (this.a >= 4) {
            return;
        }
        int sdk = Build.VERSION.SDK_INT;
        BluetoothManager manager = (BluetoothManager) this.c.getSystemService("bluetooth");
        this.f = manager == null ? null : manager.getAdapter();
        if (this.f == null) {
            this.h(2);
            return;
        }
        if (sdk >= 31) {
            for (int index = 0; index < 2; index++) {
                if (this.c.checkSelfPermission(r[index]) != 0) {
                    this.h(1);
                    if (askPermission) {
                        this.c.runOnUiThread(new D(this, 2));
                    }
                    return;
                }
            }
        }
        if (!this.f.isEnabled()) {
            this.h(3);
            return;
        }
        if (this.i == null) {
            this.i = new HandlerThread("metulas-bt");
            this.i.start();
            this.j = new Handler(this.i.getLooper());
        }
        this.h(4);
        if (this.d.getBoolean("bt_le", false)
                || this.c.getPackageManager().hasSystemFeature("android.hardware.vr.headtracking")) {
            this.g(manager);
            return;
        }
        boolean opened = false;
        try {
            opened = this.f.getProfileProxy(this.c.getApplicationContext(), this.p, 19);
        } catch (Throwable error) {
            Log.w("BtRemote", "no keyboard profile: " + String.valueOf(error));
        }
        if (!opened) {
            this.g(manager);
            return;
        }
        // O case 2 runs after 4 seconds, in case the profile never answers.
        this.j.postDelayed(new O(this, manager, 2), 4000L);
    }

    // Makes the Bluetooth LE server H and starts it (i case 2). Suggested name: startLowEnergy.
    public final void g(BluetoothManager manager) {
        H[] holder = new H[1];
        H server = new H(this.c, this.j, s, this.d.getString("bt_pc", ""), new b(this, holder));
        holder[0] = server;
        this.m = server;
        this.j.post(new i(this, server, manager, 2));
    }

    // Sets the state, writes it to the log and reports it. Suggested name: setState.
    public final void h(int state) {
        if (this.a != state) {
            this.a = state;
            Log.i("BtRemote", "state " + state + " " + this.b);
            this.e.run();
        }
    }

    // Stops everything; state 2 stays. Suggested name: stop.
    public final synchronized void i() {
        BluetoothHidDevice hid = this.g;
        this.g = null;
        this.h = null;
        H server = this.m;
        this.m = null;
        if (server != null && this.j != null) {
            this.j.post(new B(server, 1));
        }
        if (hid != null) {
            try {
                hid.unregisterApp();
            } catch (Throwable ignored) {
            }
            try {
                this.f.closeProfileProxy(19, hid);
            } catch (Throwable ignored) {
            }
        }
        if (this.a != 2) {
            this.h(0);
        }
    }
}
