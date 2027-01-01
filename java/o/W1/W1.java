package o;

import android.media.projection.MediaProjectionManager;
import com.stormwiwormpi.metulas.CaptureService;
import com.stormwiwormpi.metulas.OverlayActivity;

/** Lambdas of OverlayActivity, chosen by a. Suggested name: OverlayTask. */
public final class W1 implements Runnable {
    public final int a;
    public final OverlayActivity b;

    // Keeps the activity and the case number.
    public W1(OverlayActivity activity, int which) {
        this.a = which;
        this.b = activity;
    }

    // 0 close, 1 and 2 menu calls, 3 release the menu, 4 ask for the microphone, other: screen capture.
    @Override
    public final void run() {
        OverlayActivity activity = this.b;
        switch (this.a) {
            case 0:
                if (!activity.isFinishing()) {
                    activity.finish();
                }
                activity.overridePendingTransition(0, 0);
                return;
            case 1:
                activity.a.w7();
                return;
            case 2:
                activity.a.k5();
                return;
            case 3: {
                J4 menu = activity.a;
                if (menu.W2 == activity) {
                    menu.W2 = null;
                    if (menu.j3) {
                        menu.e5 = false;
                    }
                }
                return;
            }
            case 4:
                if (activity.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                    activity.requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 413);
                }
                return;
            default:
                if (activity.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                    activity.requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 412);
                } else {
                    activity.startActivityForResult(CaptureService.a(
                        (MediaProjectionManager) activity.getSystemService("media_projection")), 411);
                }
        }
    }
}
