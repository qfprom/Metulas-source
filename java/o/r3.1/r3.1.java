package o;

import android.content.ComponentName;
import android.content.Intent;
import android.speech.SpeechRecognizer;

/**
 * 30 lambdas on J4 without further values. a = case, b = J4.
 * J4.R4(panel) draws a panel again, J4.N3 = panel of the page, J4.v5(name, title) opens the keyboard,
 * J4.p5(page) opens a page, J4.Z7(page) opens or closes a page, D4 = list of pages.
 */
public final class r3 implements Runnable {
    public final int a;
    public final J4 b;

    public r3(J4 app, int which) {
        this.a = which;
        this.b = app;
    }

    // Runs the chosen case.
    @Override
    public final void run() {
        J4 app = this.b;
        switch (this.a) {
            case 0:
                app.a8();
                return;
            case 1:
                app.P7();
                app.Q = 0;
                return;
            case 2:
                app.Q = 0;
                if (app.D3) {
                    app.E0();
                } else {
                    app.v5("search", null);
                }
                return;
            case 3:
                app.Q = 0;
                app.Z7(D4.b);
                return;
            case 4:
                // Closes all open panels that are not in J4.V.
                for (int panel = 0; panel < 3; panel++) {
                    if (app.M3[panel].b && !app.V[panel]) {
                        app.u0(panel);
                        app.F0(false);
                        app.g8();
                    }
                }
                app.Q = 0;
                app.Y0.g("ui_disappear2");
                return;
            case 5:
                app.O = 0;
                app.Z7(D4.c);
                return;
            case 6:
                app.Y0.g("v57_dock_click");
                app.Z7(D4.c);
                app.R4(1);
                return;
            case 7:
                app.F0(false);
                app.p5(D4.c);
                app.W1 = -1;
                app.R4(app.N3);
                return;
            case 8:
                app.a8();
                return;
            case 9:
                app.N6("full_view", !app.a1.getBoolean("full_view", false));
                return;
            case 10:
                app.N6("hand_tracking", !app.a1.getBoolean("hand_tracking", true));
                return;
            case 11:
                app.p5(D4.c);
                app.W1 = 1;
                app.X1 = 0;
                app.l2 = 0.0f;
                app.R4(app.N3);
                return;
            case 12:
                app.H4();
                return;
            case 13:
                app.G4();
                return;
            case 14:
                this.toggleVoice();
                return;
            case 15:
                app.c8();
                return;
            case 16:
                J4.x(app);
                return;
            case 17: {
                // Switches J4.j9: panel width factor 1.7 or the earlier value i9.
                boolean wasOn = app.j9;
                app.j9 = !wasOn;
                app.r6(app.N3, wasOn ? app.i9 : 1.7f);
                app.R4(app.N3);
                return;
            }
            case 18: {
                // When J4.i4 is empty: copy of R4 with many values set back. UNSURE: meaning of the array.
                if (app.i4 != null) {
                    return;
                }
                float[] values = (float[]) app.R4.clone();
                int[] reset = {0, 1, 3, 4, 6, 7, 9, 11, 12, 22, 25, 26, 28, 34, 35, 44, 45, 46, 51, 52};
                for (int index : reset) {
                    if (index < values.length) {
                        values[index] = 0.0f;
                    }
                }
                values[2] = 1.0f;
                if (values.length > 42) {
                    values[42] = (float) ((int) values[42] & 0xfffdffff);
                }
                app.k6 = 0.0;
                app.l6 = -1.0;
                app.i4 = values;
                app.R4 = values;
                app.c0.g();
                app.d5.c = null;
                return;
            }
            case 19:
                app.v5("url", null);
                return;
            case 20:
                app.y7("browser");
                return;
            case 21:
                app.O8 = 0;
                app.S8 = null;
                app.L3.setLength(0);
                app.L3.append(app.Q8);
                app.v5("file_search", null);
                return;
            case 22:
                app.Q8 = "";
                app.h2 = 0.0f;
                app.R4(app.N3);
                return;
            case 23:
                app.y5("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION");
                return;
            case 24:
                app.O8 = 0;
                app.R4(app.N3);
                return;
            case 25:
                app.b3.postDelayed(new H3(app, 29), 320L);
                return;
            case 26:
                app.B = -1;
                app.Y0.g("sfx_back.ogg");
                app.R4(app.N3);
                return;
            case 27:
                J4.D(app);
                return;
            case 28:
                app.U3.c();
                app.b9.clear();
                app.Y0.g("sv_select.ogg");
                app.R4(app.N3);
                return;
            default:
                app.O8 = 0;
                app.L3.setLength(0);
                app.v5("file_mkdir", null);
        }
    }

    // Case 14: starts or stops voice input. Uses the recogniser of the headset, else the one of the system.
    // W6 = listening, Z6 = recogniser, a4 = message. (Not a separate method in the original.)
    private void toggleVoice() {
        J4 app = this.b;
        try {
            if (app.W6 && app.Z6 != null) {
                app.Z6.stopListening();
                app.W6 = false;
                app.R4(app.N3);
                return;
            }
            if (app.Z6 != null) {
                try {
                    app.Z6.destroy();
                } catch (Throwable ignored) {
                }
            }
            SpeechRecognizer recognizer = null;
            String[] services = {
                "com.oculus.systemintelligence/.asr.service.RecognitionService",
                "com.oculus.systemintelligence/.android.speech.OnDeviceRecognitionService"
            };
            for (int index = 0; index < 2 && recognizer == null; index++) {
                try {
                    ComponentName component = ComponentName.unflattenFromString(services[index]);
                    if (component != null && app.X0.getPackageManager().getServiceInfo(component, 0) != null) {
                        recognizer = SpeechRecognizer.createSpeechRecognizer(app.X0, component);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(app.X0);
            }
            app.Z6 = recognizer;
            recognizer.setRecognitionListener(new x4(app));
            Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
            intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
            intent.putExtra("android.speech.extra.PARTIAL_RESULTS", true);
            intent.putExtra("calling_package", app.X0.getPackageName());
            intent.putExtra("android.speech.extra.MAX_RESULTS", 3);
            app.W6 = true;
            app.Z6.startListening(intent);
            app.R4(app.N3);
        } catch (Throwable error) {
            app.W6 = false;
            app.a4 = "Voice recognition couldn't start";
            app.R4(app.N3);
        }
    }
}
