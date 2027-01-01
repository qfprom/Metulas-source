package o;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;

/** Lambdas of the wireless debugging setup (f6), chosen by a. Suggested name: PairingTask. */
public final class b6 implements Runnable {
    public final int a;
    public final f6 b;

    // Keeps the setup and the case number.
    public b6(f6 setup, int which) {
        this.a = which;
        this.b = setup;
    }

    // 0 delete a digit, 1 connect, 2 check the pairing, 3 open the Android settings, 4 wait for pairing (g),
    // 5 back to Metulas, other: text.
    @Override
    public final void run() {
        f6 setup = this.b;
        switch (this.a) {
            case 0:
                if (setup.g.length() > 0) {
                    setup.g.setLength(setup.g.length() + -1);
                }
                setup.i();
                return;
            case 1:
                WindowLink.g();
                for (int n = 0; n < 6 && !WindowLink.f(); n++) {
                    try {
                        Thread.sleep(200L);
                    } catch (InterruptedException e) {
                        // goes on
                    }
                }
                if (!WindowLink.f()
                        && Settings.Global.getInt(setup.a.getContentResolver(), "adb_wifi_enabled", 0) == 1) {
                    setup.j(4000);
                }
                return;
            case 2: {
                boolean works = setup.b.getBoolean("adb_paired", false) && setup.j(2500);
                setup.h = false;
                if (works) {
                    setup.a();
                } else {
                    setup.a.runOnUiThread(new b6(setup, 3));
                }
                return;
            }
            case 3: {
                MainActivity activity = setup.a;
                if (!Settings.canDrawOverlays(activity)) {
                    setup.l("Allow Metulas to show over other apps, then switch it on again");
                    try {
                        activity.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION",
                            Uri.parse("package:" + activity.getPackageName())).addFlags(0x10000000));
                    } catch (Exception e) {
                        // nothing opens
                    }
                    return;
                }
                boolean developer = Settings.Global.getInt(activity.getContentResolver(),
                    "development_settings_enabled", 0) == 1;
                Intent intent = new Intent(developer
                    ? "android.settings.APPLICATION_DEVELOPMENT_SETTINGS"
                    : "android.settings.DEVICE_INFO_SETTINGS").addFlags(0x10008000);
                if (developer) {
                    Bundle arguments = new Bundle();
                    arguments.putString(":settings:fragment_args_key", "toggle_adb_wireless");
                    intent.putExtra(":settings:fragment_args_key", "toggle_adb_wireless")
                        .putExtra(":settings:show_fragment_args", arguments);
                }
                try {
                    activity.startActivity(intent);
                } catch (Exception e) {
                    setup.l("Open Android's Developer options yourself");
                }
                if (developer) {
                    setup.h(true);
                    new Thread(new b6(setup, 4), "metulas-pairing").start();
                } else {
                    setup.l("Tap Build number 7 times, then switch it on again");
                    setup.h(false);
                }
                return;
            }
            case 4:
                setup.g();
                return;
            case 5:
                setup.d();
                setup.a.m();
                setup.a.startActivity(new Intent(setup.a, MainActivity.class).addFlags(0x10020000));
                return;
            default: {
                TextView text = setup.e;
                if (text != null) {
                    text.setText("Type the 6 digits Android shows:");
                }
            }
        }
    }
}
