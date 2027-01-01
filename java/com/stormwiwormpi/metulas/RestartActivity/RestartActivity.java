package com.stormwiwormpi.metulas;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.Process;

/** Restarts Metulas. */
public class RestartActivity extends Activity {
    // No values.
    public RestartActivity() {
    }

    // Ends the process given as "pid", opens MainActivity as a new task and ends itself.
    @Override
    public final void onCreate(Bundle state) {
        super.onCreate(state);
        int pid = getIntent().getIntExtra("pid", 0);
        if (pid > 0) {
            Process.killProcess(pid);
        }
        startActivity(Intent.makeRestartActivityTask(new ComponentName(this, MainActivity.class)));
        finish();
        Runtime.getRuntime().exit(0);
    }
}
