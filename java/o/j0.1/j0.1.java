package o;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;

// Answers of the system for the Bluetooth keyboard and mouse o.k0. The smali folder is o/j0.1; the class is o.j0.
public final class j0 extends BluetoothHidDevice.Callback {
    public final k0 a; // synthetic

    public j0(k0 a) {
        this.a = a;
    }

    // Registered: state 5, then connects the given device, the last PC ("bt_pc"), or the first paired computer.
    // Not registered: state 0 when the state was above 2. (onAppStatusChanged)
    public final void onAppStatusChanged(BluetoothDevice device, boolean registered) {
        if (this.a.m != null) {
            return;
        }
        if (!registered) {
            if (this.a.a > 2) {
                this.a.h(0);
            }
            return;
        }
        this.a.h(5);
        BluetoothHidDevice hid = this.a.g;
        if (hid == null) {
            return;
        }
        String last = this.a.d.getString("bt_pc", "");
        for (BluetoothDevice paired : this.a.f.getBondedDevices()) {
            BluetoothClass kind = paired.getBluetoothClass();
            if (paired.getAddress().equals(last)) {
                device = paired;
                break;
            }
            if (device == null && kind != null && kind.getMajorDeviceClass() == 256) { // 256: computer
                device = paired;
            }
        }
        if (device != null) {
            hid.connect(device);
        }
    }

    // Connected: keeps device and name, state 6. Disconnected: state 5. (onConnectionStateChanged)
    public final void onConnectionStateChanged(BluetoothDevice device, int state) {
        if (state == 2) {
            this.a.h = device; // field h
            String name = device.getName();
            this.a.b = name == null ? "your PC" : name;
            this.a.d.edit().putString("bt_pc", device.getAddress()).apply();
            this.a.k = 0;
            this.a.h(6); // method h
            return;
        }
        if (state == 0 && device.equals(this.a.h)) {
            this.a.h = null;
            this.a.h(5);
        }
    }

    // Answers with an empty report: number 1 has 8 bytes, number 2 has 6, others 2. (onGetReport)
    public final void onGetReport(BluetoothDevice device, byte type, byte id, int size) {
        BluetoothHidDevice hid = this.a.g;
        if (hid == null) {
            return;
        }
        int length = id == 1 ? 8 : id == 2 ? 6 : 2;
        hid.replyReport(device, type, id, new byte[length]);
    }

    // Accepts every report without use (error 0: success). (onSetReport)
    public final void onSetReport(BluetoothDevice device, byte type, byte id, byte[] data) {
        BluetoothHidDevice hid = this.a.g;
        if (hid != null) {
            hid.reportError(device, (byte) 0);
        }
    }
}
