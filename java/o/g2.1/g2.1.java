package o;

import android.hardware.camera2.CameraDevice;

// Camera callback of the hand tracking m2. Suggested name: CameraCallback.
public final class g2 extends CameraDevice.StateCallback {
    public final m2 a;

    // Constructor: stores the owner.
    public g2(m2 owner) {
        super();
        this.a = owner;
    }

    // Closes the lost camera.
    public final void onDisconnected(CameraDevice camera) {
        camera.close();
        m2.a(this.a, camera);
    }

    // Closes the camera after an error.
    public final void onError(CameraDevice camera, int error) {
        camera.close();
        m2.a(this.a, camera);
    }

    // Starts the capture, or closes the camera if it is no longer wanted.
    public final void onOpened(CameraDevice camera) {
        if (this.a.m) {
            m2 them2 = this.a;
            them2.f = camera;
            them2.e(camera);
            return;
        }
        camera.close();
    }
}
