package com.stormwiwormpi.metulas;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;

/** Entry that only starts MainActivity and closes itself. */
public class HostActivity extends Activity {
    // Starts MainActivity in a new task (0x10000000) and removes this task.
    @Override
    public final void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            this.startActivity(new Intent()
                    .setClassName("com.stormwiwormpi.metulas", "com.stormwiwormpi.metulas.MainActivity")
                    .addFlags(0x10000000));
        } catch (ActivityNotFoundException ignored) {
        }
        this.finishAndRemoveTask();
    }
}
