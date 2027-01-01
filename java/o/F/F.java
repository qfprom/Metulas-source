package o;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;

/** Starts the link to a Bluetooth device from the events in G. Suggested name: ConnectTask. */
public final class F implements Runnable {
    public final int a;
    public final G b;
    public final BluetoothDevice c;

    // Keeps the events, the device and the case number.
    public F(G events, BluetoothDevice device, int which) {
        this.a = which;
        this.b = events;
        this.c = device;
    }

    // 0 links at once; other only if nothing is linked (H.k) and Android shows the device as connected.
    @Override
    public final void run() {
        H link = this.b.a;
        switch (this.a) {
            case 0:
                H.b(link, this.c);
                return;
            default:
                if (link.k != null) {
                    return;
                }
                try {
                    if (((BluetoothManager) link.a.getSystemService("bluetooth"))
                            .getConnectionState(this.c, 7) == 2) {
                        H.b(link, this.c);
                    }
                } catch (Throwable t) {
                    // not linked
                }
        }
    }
}
