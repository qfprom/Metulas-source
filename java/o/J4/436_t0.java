// FRAGMENT
// Name of the battery icon for the headset charge b4 (c4: charging). Suggested name: batteryIcon.
public final String t0() {
    int percent = this.b4;
    if (this.c4) {
        return "battery_charge_filled_24";
    }
    if (percent >= 90 || percent < 0) {
        return "battery_full_filled_24";
    }
    if (percent >= 70) {
        return "battery_eightypercent_filled_24";
    }
    if (percent >= 50) {
        return "battery_sixtypercent_filled_24";
    }
    if (percent >= 30) {
        return "battery_fortypercent_filled_24";
    }
    if (percent < 15) {
        return "battery_tenpercent_filled_24";
    }
    return "battery_twentypercent_filled_24";
}
