// FRAGMENT
// Asks once for the Bluetooth permission (Android 12 and later) when a controller battery level is unknown.
// Suggested name: askBluetoothPermission
public final void V4() {
    int n1 = Build.VERSION.SDK_INT;
    if (n1 >= 31 && !v0.a(this.X0)) {
        v0 objv0 = this.W3;
        if ((objv0 == null || objv0.a < 0 || this.W3.b < 0) && !this.a1.getBoolean("bt_bat_asked", false)) {
            this.a1.edit().putBoolean("bt_bat_asked", true).apply();
            Activity activity = this.X0;
            if (activity instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) activity;
                mainActivity.getClass();
                if (n1 >= 31) {
                    mainActivity.runOnUiThread(new v1(mainActivity, 4));
                }
            }
        }
    }
}
