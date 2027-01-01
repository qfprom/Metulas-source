// FRAGMENT
// Turns a time stamp into short text: Now, 5m, 3h, Yesterday or "MMM d".
// Suggested name: formatTimeAgo
public static String I3(long timeMs) {
    if (timeMs <= 0L) {
        return "";
    }
    long ageMs = Math.max(0L, System.currentTimeMillis() - timeMs);
    if (ageMs < 60000L) {
        return "Now";
    }
    if (ageMs < 3600000L) {
        return ageMs / 60000L + "m";
    }
    if (ageMs < 86400000L) {
        return ageMs / 3600000L + "h";
    }
    if (ageMs < 172800000L) {
        return "Yesterday";
    }
    return (new SimpleDateFormat("MMM d", Locale.getDefault())).format(new Date(timeMs));
}
