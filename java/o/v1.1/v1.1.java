package o;

import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import com.stormwiwormpi.metulas.CaptureService;
import com.stormwiwormpi.metulas.MainActivity;

// Collected lambdas of MainActivity: questions for rights, messages and the buttons of the phone controls.
// The smali folder is o/v1.1; the class is o.v1.
public final class v1 implements Runnable {
    public final int a;          // synthetic: which lambda
    public final MainActivity b; // synthetic

    public v1(MainActivity b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        MainActivity activity = this.b;
        switch (this.a) {
            case 0:
                activity.g(); // method g
                return;
            case 1:
                activity.a.U6("Hand tracking needs camera access. You can allow it in the phone's app settings.");
                return;
            case 2:
                MainActivity.b(activity);
                return;
            case 3:
                activity.a.U6("System image picker isn't available on this headset.");
                return;
            case 4: // right for Bluetooth, request 404
                if (activity.checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != 0) {
                    J4.H5(25000L);
                    activity.requestPermissions(new String[] {"android.permission.BLUETOOTH_CONNECT"}, 404);
                }
                return;
            case 5:
                activity.a.U6("Hand tracking on. Pinch to click, make a fist to grab.");
                return;
            case 6:
                activity.a.U6("Touch Mode \u2014 tap menus directly & drag to look");
                return;
            case 7:
                activity.a.U6("On-screen controller on");
                return;
            case 8:
                activity.a.U6(activity.o ? "Standing Height (1.55m)" : "Seated Height (1.18m)");
                return;
            case 9: // microphone for a party, request 403
                if (activity.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                    J4.H5(30000L);
                    activity.requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 403);
                }
                return;
            case 10:
                activity.a.U6(activity.p ? "Left-Handed Controller" : "Right-Handed Controller");
                return;
            case 11:
                activity.a.U6(activity.q ? "Hand Tracking: Front Selfie Camera" : "Hand Tracking: Rear Camera (VR Box)");
                return;
            case 12:
                activity.a.U6(activity.r ? "Screen Drag: Inverted (FPS)" : "Screen Drag: Natural 1:1");
                return;
            case 13:
                activity.a.U6(activity.n ? "Right Stick: Aim Controller \u2014 pull TRIGGER to click!"
                        : "Right Stick: Look Around & Scroll");
                return;
            case 14:
                activity.a.U6("Viewer mode. Look to aim, volume up to click. Touch the top edge to bring the buttons back.");
                return;
            case 15:
                activity.a.U6(activity.k ? "VR Box Gaze Dwell-Click ON" : "Gaze Click OFF \u2014 tap screen or press Vol+");
                return;
            case 16:
                activity.a.U6(activity.j ? "Gyroscope ON" : "Gyroscope OFF \u2014 use drag or LOOK stick");
                return;
            case 17: // screen capture: microphone first (request 402), then the question of the system (request 401)
                activity.getClass();
                J4.H5(30000L);
                if (activity.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                    activity.requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 402);
                } else {
                    MediaProjectionManager manager = (MediaProjectionManager) activity.getSystemService("media_projection");
                    activity.startActivityForResult(CaptureService.a(manager), 401);
                }
                return;
            case 18: // picture picker, request 407
                activity.getClass();
                try {
                    J4.H5(60000L);
                    Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
                    intent.addCategory("android.intent.category.OPENABLE");
                    intent.setType("image/*");
                    activity.startActivityForResult(intent, 407);
                } catch (Throwable ignored) {
                    if (activity.a != null) {
                        activity.a.P5(new v1(activity, 3));
                    }
                }
                return;
            case 19:
                activity.a.w7();
                return;
            case 20:
                activity.a.k5();
                return;
            case 21:
                activity.w(); // method w
                return;
            case 22:
                activity.r(); // method r
                return;
            case 23:
                activity.t(); // method t
                return;
            case 24: { // switch field i, also in the hand tracking when that is on
                activity.i = !activity.i;
                m2 hands = activity.M;
                if (hands != null) {
                    boolean on = activity.i && activity.f;
                    A1 listener = new A1(activity);
                    hands.o = on;
                    hands.c = listener;
                }
                activity.m(); // method m
                return;
            }
            case 25: // camera picture behind the menu, request 408
                if (activity.h) { // field h
                    activity.i(false);
                } else if (activity.checkSelfPermission("android.permission.CAMERA") != 0) {
                    activity.requestPermissions(new String[] {"android.permission.CAMERA"}, 408);
                } else {
                    activity.i(true);
                }
                return;
            case 26:
                activity.x(); // method x
                return;
            case 27:
                activity.menuButton();
                return;
            case 28: // hand tracking: off, on, on with g; request 405
                if (!activity.f) {
                    activity.g = true; // field g
                    if (activity.checkSelfPermission("android.permission.CAMERA") != 0) {
                        activity.requestPermissions(new String[] {"android.permission.CAMERA"}, 405);
                    } else {
                        activity.h(true, true); // method h
                    }
                } else if (activity.g) {
                    activity.h(true, false);
                } else {
                    activity.h(false, true);
                }
                activity.m();
                return;
            default:
                activity.backButton();
                return;
        }
    }
}
