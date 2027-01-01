// FRAGMENT
// Reads battery percent and charging state from the battery broadcast. Suggested name: onBatteryChanged
public final void c6(Intent battery) {
    if (battery != null) {
        int level = battery.getIntExtra("level", -1);
        int scale = battery.getIntExtra("scale", 100);
        int status = battery.getIntExtra("status", -1);
        int percent = level >= 0 ? Math.round((float) level * 100.0f / (float) scale) : -1;
        this.b4 = percent;
        boolean charging = status == 2 || status == 5;
        this.c4 = charging;
        this.R4(1);
        this.R4(this.N3);
    }
}
