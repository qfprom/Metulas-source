// FRAGMENT
// Replaces a value with $ in a settings row by the live text, for example $time, $ip or $version.
// Suggested name: resolveRowValue
public final String m8(String value) {
    if (value == null || !value.startsWith("$")) {
        return value;
    }
    Date date = this.j3();
    switch (value) {
        case "$version":
            return (this.C4() ? "System Version 57.0 \u00b7 Build " : "System Version 44.0 \u00b7 Build ").concat("44041400838600000");
        case "$runtime":
            return Build.VERSION.INCREMENTAL;
        case "$ip":
            return this.l4();
        case "$os":
            return Build.DISPLAY;
        case "$tz":
            TimeZone timeZone = this.l3();
            return timeZone.getDisplayName(timeZone.inDaylightTime(date), 1, Locale.getDefault()) + " (" + timeZone.getID() + ")";
        case "$date":
            return this.G3("EEEE, MMMM d, yyyy", Locale.getDefault());
        case "$lang":
            return Locale.getDefault().getDisplayName();
        case "$lbat":
            if (this.W3.a >= 0) {
                return a.e(this.W3.a, "% battery");
            }
            return "Battery unavailable";
        case "$rbat":
            if (this.W3.b >= 0) {
                return a.e(this.W3.b, "% battery");
            }
            return "Battery unavailable";
        case "$time":
            return this.G3(this.m4() ? "H:mm" : "h:mm a", Locale.getDefault());
        case "$wifi":
            if (!this.q8()) {
                return "Not connected";
            }
            return this.r8();
        case "$region":
            if (!Locale.getDefault().getDisplayCountry().isEmpty()) {
                return Locale.getDefault().getDisplayCountry();
            }
            return "United States";
        case "$gmode":
            return this.F9;
        case "$model":
            String model = Build.MODEL;
            if (model != null) {
                return model.replace('_', ' ');
            }
            return "Quest";
        case "$account":
            return "@".concat(this.W5());
        default:
            return "";
    }
}
