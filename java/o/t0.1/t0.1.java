package o;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Two broadcast receivers. Suggested name: StatusReceiver.
public final class t0 extends BroadcastReceiver {
    public final int a;
    public final Object b;

    // Constructor: stores the values.
    public t0(Object owner, int kind) {
        super();
        this.a = kind;
        this.b = owner;
    }

    // 0: Bluetooth battery level of a device. 1: passes the intent to the shell thread.
    public final void onReceive(Context context, Intent intent) {
        switch (this.a) {
            case 0: { // Bluetooth battery
                if (intent == null || !"android.bluetooth.device.action.BATTERY_LEVEL_CHANGED".equals(intent.getAction())) {
                    return;
                }
                BluetoothDevice parcelableExtra = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                int intExtra = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1);
                if (parcelableExtra == null || intExtra < 0 || intExtra > 100 || parcelableExtra.getAddress() == null) {
                    return;
                }
                v0 thev0 = (v0) this.b;
                thev0.k.put(parcelableExtra.getAddress(), Integer.valueOf(intExtra));
                thev0.c();
                break;
            }
            default: // pass on
                ((L2) this.b).a.P5(new O(this, intent, 22));
                break;
        }
    }
}
