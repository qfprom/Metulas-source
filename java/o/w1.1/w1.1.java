package o;

import com.stormwiwormpi.metulas.MainActivity;

// Three main activity tasks with a flag. Suggested name: MainActivityFlagTask.
public final class w1 implements Runnable {
    public final int a;
    public final MainActivity b;
    public final boolean c;

    // Constructor: stores the values.
    public w1(MainActivity activity, boolean flag, int kind) {
        this.a = kind;
        this.b = activity;
        this.c = flag;
    }

    // a selects the task.
    public final void run() {
        switch (this.a) {
            case 0: { // passthrough is available
                J4 j4 = this.b.a;
                j4.L1 = this.c;
                j4.R4(j4.N3);
                break;
            }
            case 1: // save phone VR mode
                this.b.getApplicationContext().getSharedPreferences("v40shell", 0).edit().putBoolean("vr_phone", this.c).apply();
                break;
            default: // passthrough toast
                this.b.a.U6(this.c ? "Phone AR Passthrough ON \u2014 real world behind 3D menus!" : "AR Passthrough OFF");
                break;
        }
    }
}
