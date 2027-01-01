package o;

import android.bluetooth.le.AdvertiseCallback;
import android.bluetooth.le.AdvertiseSettings;

// Result of starting Bluetooth LE advertising, passed on to the handler of o.H. (AdvertiseResult)
public final class E extends AdvertiseCallback {
    public final H a; // synthetic: outer object

    public E(H a) {
        this.a = a;
    }

    // Could not start: posts o.C case 0 with the error number. (onStartFailure)
    public final void onStartFailure(int error) {
        this.a.b.post(new C(this, error, 0));
    }

    // Started: posts o.D case 0. (onStartSuccess)
    public final void onStartSuccess(AdvertiseSettings settings) {
        this.a.b.post(new D(this, 0));
    }
}
