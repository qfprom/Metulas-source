// FRAGMENT
// Time text for a time stamp: "Today", "Yesterday" or "MMM d", then the clock time in 12 or 24 hours.
// Suggested name: formatWhen
public final String H3(long millis) {
    if (millis <= 0L) {
        return "";
    }
    Calendar now = Calendar.getInstance();
    Calendar when = Calendar.getInstance();
    when.setTimeInMillis(millis);
    String clock = new SimpleDateFormat(m4() ? "H:mm" : "h:mm a", Locale.getDefault()).format(new Date(millis));
    if (now.get(1) == when.get(1) && now.get(6) == when.get(6)) {
        return a.m("Today \u00b7 ", clock);
    }
    now.add(6, -1);
    if (now.get(1) != when.get(1) || now.get(6) != when.get(6)) {
        return a.n(new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(millis)), " \u00b7 ", clock);
    }
    return a.m("Yesterday \u00b7 ", clock);
}
