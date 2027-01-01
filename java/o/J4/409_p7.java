// FRAGMENT
// Turns the room view (passthrough) on or off: through MainActivity while s is set, else by the preference "env_mode" (2 or 0).
// Suggested name: setPassthrough
public final void p7(boolean on) {
    if (s) {
        Activity activity = X0;
        if (activity instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) activity;
            if (mainActivity.h != on) {
                mainActivity.runOnUiThread(new v1(mainActivity, 25));
            }
            v5 room = d0;
            if (room == null) {
                return;
            }
            room.c.j();
            return;
        }
    }
    if (!on || L1) {
        a1.edit().putInt("env_mode", on ? 2 : 0).apply();
        v5 room2 = d0;
        if (room2 != null) {
            room2.c.j();
        }
    } else {
        U6("Room View isn't available right now.");
    }
}
