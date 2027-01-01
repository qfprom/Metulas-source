package o;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattServer;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.AdvertiseData;
import android.bluetooth.le.AdvertiseSettings;
import android.bluetooth.le.BluetoothLeAdvertiser;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.ParcelUuid;
import android.os.SystemClock;
import android.util.Log;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

/** Bluetooth LE keyboard and mouse (HID over GATT) for k0. Suggested name: LowEnergyHidServer. */
public final class H {
    public static final UUID t = e(0x1812);      // HID service
    public static final UUID u = e(0x180a);      // device information service
    public static final UUID v = e(0x180f);      // battery service
    public static final UUID w = e(0x2a4d);      // report
    public static final UUID x = e(0x2902);      // client configuration
    public static final UUID y = e(0x2908);      // report reference

    public final Context a;
    public final Handler b;
    public final b c;                            // callback to k0
    public final byte[] d;                       // HID report descriptor
    public final String e;                       // address of the last PC ("bt_pc")
    public final BluetoothGattCharacteristic[] f;  // report characteristics, index = report id 1..3
    public final byte[][] g;                     // last value of each report
    public final ArrayDeque h;                   // services still to add
    public BluetoothGattServer i;
    public BluetoothLeAdvertiser j;
    public BluetoothDevice k;                    // connected PC
    public boolean l;                            // closed
    public boolean m;                            // put the device name in the scan response
    public boolean n;                            // advertising
    public final E o;                            // advertise callback
    public final G p;                            // GATT server callback
    public final ArrayDeque q;                   // reports to send, first byte = report id
    public boolean r;                            // a notification is on its way
    public long s;                               // time of the last notification

    // Constructor: empty reports of 8, 6 and 2 bytes; h starts the server.
    public H(Context context, Handler handler, byte[] descriptor, String lastPc, b callback) {
        this.f = new BluetoothGattCharacteristic[4];
        this.g = new byte[][] {null, new byte[8], new byte[6], new byte[2]};
        this.h = new ArrayDeque();
        this.m = true;
        this.o = new E(this);
        this.p = new G(this);
        this.q = new ArrayDeque();
        this.a = context.getApplicationContext();
        this.b = handler;
        this.d = descriptor;
        this.e = lastPc;
        this.c = callback;
    }

    // Answers a GATT request with status 0. Suggested name: reply.
    public static void a(H server, BluetoothDevice device, int requestId, int offset, byte[] value) {
        if (server.i != null) {
            try {
                server.i.sendResponse(device, requestId, 0, offset, value);
            } catch (Throwable error) {
                Log.w("BtRemote", "reply ".concat(String.valueOf(error)));
            }
        }
    }

    // A PC connected: stops advertising, stores its address in "bt_pc" and sets state 6 in k0.
    // Suggested name: onPcConnected.
    public static void b(H server, BluetoothDevice device) {
        if (server.l || device.equals(server.k)) {
            return;
        }
        server.k = device;
        server.r = false;
        server.q.clear();
        if (server.n) {
            server.n = false;
            try {
                server.j.stopAdvertising(server.o);
            } catch (Throwable ignored) {
            }
        }
        b callback = server.c;
        if (callback.c()) {
            return;
        }
        String name;
        try {
            name = device.getName();
        } catch (Throwable ignored) {
            name = null;
        }
        k0 remote = (k0) callback.b;
        remote.b = name == null ? "your PC" : name;
        remote.d.edit().putString("bt_pc", device.getAddress()).apply();
        remote.k = 0;
        remote.h(6);
    }

    // Makes a characteristic with a value. Suggested name: characteristic.
    public static BluetoothGattCharacteristic d(int id, byte[] value, int properties, int permissions) {
        BluetoothGattCharacteristic characteristic = new BluetoothGattCharacteristic(e(id), properties, permissions);
        characteristic.setValue(value);
        return characteristic;
    }

    // 16-bit Bluetooth number to a full UUID. Suggested name: uuid.
    public static UUID e(int id) {
        return UUID.fromString(String.format(Locale.ROOT, "%08x-0000-1000-8000-00805f9b34fb", id));
    }

    // Starts advertising the HID service, unless closed, advertising or connected. Suggested name: advertise.
    public final void c() {
        if (this.l || this.n || this.k != null) {
            return;
        }
        this.n = true;
        AdvertiseSettings settings = new AdvertiseSettings.Builder()
                .setAdvertiseMode(2).setConnectable(true).setTimeout(0).setTxPowerLevel(3).build();
        AdvertiseData data = new AdvertiseData.Builder().addServiceUuid(new ParcelUuid(t)).build();
        AdvertiseData response = new AdvertiseData.Builder().setIncludeDeviceName(this.m).build();
        try {
            this.j.startAdvertising(settings, data, response, this.o);
        } catch (Throwable error) {
            this.n = false;
            this.c.a("advertise ".concat(String.valueOf(error)));
        }
    }

    // Adds the next service, or starts advertising when all are added. Suggested name: addNextService.
    public final void f() {
        if (this.l) {
            return;
        }
        BluetoothGattService service = (BluetoothGattService) this.h.poll();
        if (service == null) {
            this.c();
            return;
        }
        if (!this.i.addService(service)) {
            this.c.a("service ".concat(String.valueOf(service.getUuid())));
        }
    }

    // Sends the next report. Waits up to 250 ms for the last one; tries again after 12 ms (failed) or 260 ms.
    // Suggested name: sendNext.
    public final void g() {
        if (this.i == null || this.k == null || this.q.isEmpty()) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (this.r && now - this.s < 250L) {
            return;
        }
        byte[] report = (byte[]) this.q.poll();
        byte[] value = Arrays.copyOfRange(report, 1, report.length);
        int id = report[0];
        this.g[id] = value;
        this.r = true;
        this.s = now;
        boolean sent = false;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                // A.a = BluetoothGattServer.notifyCharacteristicChanged(device, characteristic, false, value)
                sent = A.a(this.i, this.k, this.f[id], value) == 0;
            } else {
                this.f[id].setValue(value);
                sent = this.i.notifyCharacteristicChanged(this.k, this.f[id], false);
            }
        } catch (Throwable error) {
            Log.w("BtRemote", "send ".concat(String.valueOf(error)));
        }
        if (!sent) {
            this.r = false;
            this.b.postDelayed(new B(this, 0), 12L);
        } else if (!this.q.isEmpty()) {
            this.b.postDelayed(new B(this, 0), 260L);
        }
    }

    // Opens the GATT server and queues the services: device information, battery, HID. Suggested name: start.
    public final void h(BluetoothManager manager) {
        this.j = manager.getAdapter().getBluetoothLeAdvertiser();
        if (this.j == null) {
            this.c.a("no advertising");
            return;
        }
        this.i = manager.openGattServer(this.a, this.p);
        if (this.i == null) {
            this.c.a("no server");
            return;
        }

        BluetoothGattService information = new BluetoothGattService(u, 0);
        information.addCharacteristic(d(0x2a29, "Metulas".getBytes(), 2, 1));
        information.addCharacteristic(d(0x2a50, new byte[] {1, -1, -1, 1, 0, 0, 1}, 2, 1));
        this.h.add(information);

        BluetoothGattService battery = new BluetoothGattService(v, 0);
        BluetoothGattCharacteristic level = d(0x2a19, new byte[] {100}, 0x12, 1);
        level.addDescriptor(new BluetoothGattDescriptor(x, 0x11));
        battery.addCharacteristic(level);
        this.h.add(battery);

        BluetoothGattService hid = new BluetoothGattService(t, 0);
        hid.addCharacteristic(d(0x2a4e, new byte[] {1}, 6, 0x22));
        hid.addCharacteristic(d(0x2a4a, new byte[] {0x11, 1, 0, 2}, 2, 2));
        hid.addCharacteristic(d(0x2a4b, this.d, 2, 2));
        hid.addCharacteristic(d(0x2a4c, new byte[] {0}, 4, 0x20));
        for (int id = 1; id <= 3; id++) {
            BluetoothGattCharacteristic report = d(0x2a4d, this.g[id], 0x12, 2);
            this.f[id] = report;
            report.addDescriptor(new BluetoothGattDescriptor(x, 0x22));
            BluetoothGattDescriptor reference = new BluetoothGattDescriptor(y, 2);
            reference.setValue(new byte[] {(byte) id, 1});
            report.addDescriptor(reference);
            hid.addCharacteristic(report);
        }
        this.h.add(hid);
        this.f();
    }
}
