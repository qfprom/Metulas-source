package o;

import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

// Finds the wireless debugging service of this device; each one found is resolved with o.c6. (AdbFinder)
public final class d6 implements NsdManager.DiscoveryListener {
    public final NsdManager a; // synthetic
    public final Object b;     // synthetic: lock
    public final int[] c;      // synthetic: takes the port

    public d6(NsdManager a, Object b, int[] c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    // Nothing to do. (onDiscoveryStarted)
    public final void onDiscoveryStarted(String type) {
    }

    // Nothing to do. (onDiscoveryStopped)
    public final void onDiscoveryStopped(String type) {
    }

    // Asks for address and port. (onServiceFound)
    public final void onServiceFound(NsdServiceInfo service) {
        this.a.resolveService(service, new c6(this.b, this.c));
    }

    // Nothing to do. (onServiceLost)
    public final void onServiceLost(NsdServiceInfo service) {
    }

    // Nothing to do. (onStartDiscoveryFailed)
    public final void onStartDiscoveryFailed(String type, int error) {
    }

    // Nothing to do. (onStopDiscoveryFailed)
    public final void onStopDiscoveryFailed(String type, int error) {
    }
}
