package o;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;

// Reads the battery level of a Bluetooth LE device. Suggested name: BatteryGattCallback.
public final class u0 extends BluetoothGattCallback {
    public final String a;
    public final v0 b;

    // Constructor: stores the values.
    public u0(v0 owner, String address) {
        super();
        this.a = address;
        this.b = owner;
    }

    // Stores the level (0 to 100) and disconnects.
    public final void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (status == 0 && characteristic != null && v0.o.equals(characteristic.getUuid())) {
            Integer intValue = characteristic.getIntValue(17, 0);
            if (intValue != null && intValue.intValue() >= 0 && intValue.intValue() <= 100) {
                v0 thev0 = this.b;
                thev0.k.put(this.a, intValue);
                thev0.c();
            }
        }
        try {
            gatt.disconnect();
            gatt.close();
        } catch (Throwable caught) {
        }
    }

    // Connected: looks for services. Otherwise closes.
    public final void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
        if (newState != 2 || status != 0) {
            if (newState != 0 && status == 0) {
                return;
            }
            try {
                gatt.close();
                return;
            } catch (Throwable caught) {
                return;
            }
        }
        try {
            try {
                gatt.discoverServices();
            } catch (Throwable caught) {
                gatt.close();
            }
        } catch (Throwable caught) {
        }
    }

    // Reads the battery characteristic, or disconnects if there is none.
    public final void onServicesDiscovered(BluetoothGatt gatt, int status) {
        boolean readCharacteristicValue;
        L9: {
            if (status == 0) {
                BluetoothGattService service = gatt.getService(v0.n);
                if (service != null) {
                    BluetoothGattCharacteristic characteristic = service.getCharacteristic(v0.o);
                    if (characteristic != null) {
                        try {
                            readCharacteristicValue = gatt.readCharacteristic(characteristic);
                            break L9;
                        } catch (Throwable caught) {
                        }
                    }
                }
            }
            readCharacteristicValue = false;
        }
        if (readCharacteristicValue) {
            return;
        }
        try {
            gatt.disconnect();
            gatt.close();
        } catch (Throwable caught) {
        }
    }
}
