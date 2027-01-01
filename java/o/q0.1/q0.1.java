package o;

import android.media.projection.MediaProjection;
import com.stormwiwormpi.metulas.CaptureService;

/** Callback for the end of the screen capture. */
public final class q0 extends MediaProjection.Callback {
    public final CaptureService a;

    public q0(CaptureService service) {
        this.a = service;
    }

    // Forgets the capture permission; while CaptureService.y is set it also calls f().
    @Override
    public final void onStop() {
        CaptureService.A = false;
        this.a.a = null;
        CaptureService.B = 0;
        CaptureService.C = null;
        if (CaptureService.y) {
            this.a.f();
        }
    }
}
