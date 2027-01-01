package com.stormwiwormpi.metulas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Decompiled from com/stormwiwormpi/metulas/BootReceiver. Names are the obfuscated ones.
// Opens the app after the device started, if "autostart" is on.
public class BootReceiver extends BroadcastReceiver {

    // Empty constructor.
    public BootReceiver() {
    }

    // Starts MainActivity when the preference "autostart" is set.
    public final void onReceive(Context context, Intent intent) {
        try {
            if (context.getSharedPreferences("v40shell", 0).getBoolean("autostart", false)) {
                context.startActivity(new Intent(context, MainActivity.class).addFlags(0x10000000));
            }
        } catch (Throwable ignored) {
        }
    }
}
