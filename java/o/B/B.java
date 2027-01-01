package o;

import android.bluetooth.BluetoothGattServer;

/**
 * Jobs of the Bluetooth keyboard and mouse server (class H). Suggested name: BtHidTask. a=job number, b=server.
 */
public final class B implements Runnable {
    public final int a;
    public final H b;

    // Stores the captured values.
    public B(H server, int job) {
        this.a = job;
        this.b = server;
    }

    // Job 0: start step g(). Other: stop advertising, clear the queue and close the GATT server. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.g();
                return;
            default: {
                H server = this.b;
                server.l = true;
                if (server.n) {
                    server.n = false;
                    try {
                        server.j.stopAdvertising(server.o);
                    } catch (Throwable ignored) {
                    }
                }
                server.q.clear();
                server.k = null;
                BluetoothGattServer gatt = server.i;
                server.i = null;
                if (gatt == null) {
                    return;
                }
                try {
                    gatt.clearServices();
                } catch (Throwable ignored) {
                }
                try {
                    gatt.close();
                    return;
                } catch (Throwable ignored) {
                    return;
                }
            }
        }
    }
}
