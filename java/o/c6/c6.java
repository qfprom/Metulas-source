package o;

import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import java.net.InetAddress;
import java.net.NetworkInterface;

// Takes the port of a service that this device itself offers on the network (wireless debugging).
// Suggested name: LocalPortResolver.
public final class c6 implements NsdManager.ResolveListener {
    public final /* synthetic */ Object a;   // lock the caller waits on
    public final /* synthetic */ int[] b;    // b[0] gets the port

    // Stores lock and result.
    public c6(Object lock, int[] port) {
        this.a = lock;
        this.b = port;
    }

    // Does nothing.
    @Override
    public final void onResolveFailed(NsdServiceInfo info, int error) {
    }

    // Accepts only an address of this device; stores the port and wakes the caller.
    @Override
    public final void onServiceResolved(NsdServiceInfo info) {
        InetAddress host = info.getHost();
        if (host == null) {
            return;
        }
        try {
            if (!host.isLoopbackAddress() && NetworkInterface.getByInetAddress(host) == null) {
                return;
            }
        } catch (Exception e) {
            return;
        }
        synchronized (this.a) {
            this.b[0] = info.getPort();
            this.a.notifyAll();
        }
    }
}
