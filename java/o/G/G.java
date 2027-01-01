package o;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattServerCallback;
import android.bluetooth.BluetoothGattService;
import java.util.Arrays;

// Bluetooth LE HID server callback (keyboard and mouse for other devices). Suggested name: HidGattCallback. Owner: H.
public final class G extends BluetoothGattServerCallback {
    public final H a;

    // Constructor: stores the owner.
    public G(H owner) {
        super();
        this.a = owner;
    }

    // Answers a read; the three report characteristics come from H.g.
    public final void onCharacteristicReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        int n = 1;
        H theH;
        while (true) {
            theH = this.a;
            if (n > 3) {
                break;
            }
            L8: {
                if (characteristic != theH.f[n]) {
                    if (!H.w.equals(characteristic.getUuid())) {
                        break L8;
                    }
                    BluetoothGattCharacteristic[] bluetoothGattCharacteristics = theH.f;
                    if (bluetoothGattCharacteristics[n] == null || characteristic.getInstanceId() != bluetoothGattCharacteristics[n].getInstanceId()) {
                        break L8;
                    }
                }
                value = theH.g[n];
            }
            n++;
        }
        if (value == null || offset >= value.length) {
            value = new byte[0];
        } else if (offset != 0) {
            value = Arrays.copyOfRange(value, offset, value.length);
        }
        H.a(theH, device, requestId, offset, value);
    }

    // Confirms a write if an answer is needed.
    public final void onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        if (!responseNeeded) {
            return;
        }
        H.a(this.a, device, requestId, offset, value);
    }

    // Passes the connection change to the handler thread.
    public final void onConnectionStateChange(BluetoothDevice device, int status, int newState) {
        this.a.b.post(new h(this, newState, device, 1));
    }

    // Answers a descriptor read; the notification descriptor gives 1 for the subscribed device.
    public final void onDescriptorReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattDescriptor descriptor) {
        boolean equalsValue = H.x.equals(descriptor.getUuid());
        H theH = this.a;
        byte[] bytes = equalsValue ? new byte[]{(byte) (device.equals(theH.k) ? 1 : 0), 0} : descriptor.getValue();
        if (bytes == null || offset >= bytes.length) {
            bytes = new byte[0];
        } else if (offset != 0) {
            bytes = Arrays.copyOfRange(bytes, offset, bytes.length);
        }
        H.a(theH, device, requestId, offset, bytes);
    }

    // Confirms the write; switching notifications on makes the device the active one.
    public final void onDescriptorWriteRequest(BluetoothDevice device, int requestId, BluetoothGattDescriptor descriptor, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        H theH = this.a;
        if (responseNeeded) {
            H.a(theH, device, requestId, offset, value);
        }
        if (!H.x.equals(descriptor.getUuid()) || !H.w.equals(descriptor.getCharacteristic().getUuid()) || value == null || value.length <= 0 || value[0] != 1) {
            return;
        }
        theH.b.post(new F(this, device, 0));
    }

    // Goes on with the next report on the handler thread.
    public final void onNotificationSent(BluetoothDevice device, int status) {
        this.a.b.post(new D(this, 1));
    }

    // Passes the added service to the handler thread.
    public final void onServiceAdded(int status, BluetoothGattService service) {
        this.a.b.post(new C(this, status, 1));
    }
}
