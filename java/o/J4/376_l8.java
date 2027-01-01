// FRAGMENT
// Returns the rounded battery icon name (v57 dock), with separate icons while charging.
// Suggested name: getRoundedBatteryIcon. Class, not J4 field: o.a.
public final String l8() {
    int percent = this.b4 >= 0 ? this.b4 : 100;
    if (!this.c4) {
        return a.g("battery_rounded_", Math.max(0, Math.min(100, (percent + 5) / 10 * 10)), "_filled_16");
    }
    if (percent >= 90) {
        return "battery_charging_rounded_100_filled_16";
    }
    if (percent >= 70) {
        return "battery_charging_rounded_80_filled_16";
    }
    if (percent >= 50) {
        return "battery_charging_rounded_60_filled_16";
    }
    if (percent >= 30) {
        return "battery_charging_rounded_40_filled_16";
    }
    if (percent < 15) {
        return "battery_charging_rounded_10_filled_16";
    }
    return "battery_charging_rounded_20_filled_16";
}
