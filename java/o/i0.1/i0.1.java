package o;

import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothHidDeviceAppSdpSettings;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.os.Handler;
import android.util.Log;
import java.util.Objects;

// Bluetooth HID profile listener of k0. Suggested name: HidProfileListener.
public final class i0 implements BluetoothProfile.ServiceListener {
    public final k0 a;

    // Constructor: stores the owner.
    public i0(k0 owner) {
        this.a = owner;
    }

    // Registers Metulas as keyboard and mouse; if that fails it uses Bluetooth LE.
    public final void onServiceConnected(int profile, BluetoothProfile proxy) {
        this.a.g = (BluetoothHidDevice) proxy;
        boolean registerAppValue;
        try {
            BluetoothHidDevice bluetoothHidDevice = this.a.g;
            BluetoothHidDeviceAppSdpSettings bluetoothHidDeviceAppSdpSettings = new BluetoothHidDeviceAppSdpSettings("Metulas", "Keyboard and mouse", "Metulas", (byte) -64, k0.s);
            Handler handler = this.a.j;
            Objects.requireNonNull(handler);
            registerAppValue = bluetoothHidDevice.registerApp(bluetoothHidDeviceAppSdpSettings, null, null, new h0(handler), this.a.q);
        } catch (Throwable e) {
            Log.w("BtRemote", "register: ".concat(String.valueOf(e)));
            registerAppValue = false;
        }
        if (registerAppValue) {
            return;
        }
        k0 thek0 = this.a;
        Object bluetooth = thek0.c.getSystemService("bluetooth");
        thek0.i();
        thek0.d.edit().putBoolean("bt_le", true).apply();
        thek0.h(4);
        thek0.g((BluetoothManager) bluetooth);
    }

    // Forgets the profile; state 0 if nothing else is connected.
    public final void onServiceDisconnected(int profile) {
        this.a.g = null;
        this.a.h = null;
        if (this.a.m != null || this.a.a <= 2) {
            return;
        }
        this.a.h(0);
    }
}
