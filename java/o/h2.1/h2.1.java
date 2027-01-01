package o;

import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CaptureRequest;

/**
 * State of the camera session. Suggested name: CameraSessionCallback. a=request, b=camera, c=camera user.
 */
public final class h2 extends CameraCaptureSession.StateCallback {
    public final CaptureRequest.Builder a;
    public final CameraDevice b;
    public final m2 c;

    // Stores the captured values.
    public h2(m2 owner, CaptureRequest.Builder request, CameraDevice camera) {
        super();
        this.a = request;
        this.b = camera;
        this.c = owner;
    }

    // Session failed: m2.a handles it. Suggested name: onConfigureFailed.
    public final void onConfigureFailed(CameraCaptureSession session) {
        m2.a(this.c, this.b);
    }

    // Starts the repeating request, or closes the session when it is not needed any more. Suggested name: onConfigured.
    public final void onConfigured(CameraCaptureSession session) {
        if (!this.c.m) {
            session.close();
            return;
        }
        m2 owner = this.c;
        owner.g = session;
        owner.g0 = 0;
        try {
            session.setRepeatingRequest(this.a.build(), null, this.c.e);
        } catch (Throwable ignored) {
        }
    }
}
