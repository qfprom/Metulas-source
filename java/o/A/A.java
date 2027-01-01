package o;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattServer;

// Decompiled from o/A. Names are the obfuscated ones.
// Helper for a new API (Bluetooth GATT).
public abstract class A {

    // Sends a GATT notification without confirmation.
    public static int a(BluetoothGattServer bluetoothGattServer, BluetoothDevice bluetoothDevice, BluetoothGattCharacteristic bluetoothGattCharacteristic, byte[] bytes) {
        return bluetoothGattServer.notifyCharacteristicChanged(bluetoothDevice, bluetoothGattCharacteristic, false, bytes);
    }
}
