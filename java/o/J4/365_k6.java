// FRAGMENT
// "Just now", "5 minutes ago", "2 days ago" or "Installed" for the last use of an app.
// Suggested name: lastUsedText
public final String k6(String packageName) {
    String timeKey = c0("t_" + packageName);
    long lastUsed = a1.getLong(timeKey, 0L);
    if (lastUsed == 0L) {
        return "Installed";
    }
    long amount = (System.currentTimeMillis() - lastUsed) / 60000L;
    int comparedToOne = Long.compare(amount, 1L);
    if (comparedToOne < 0) {
        return "Just now";
    }
    StringBuilder result;
    String unit;
    if (amount >= 60L) {
        if (amount >= 1440L) {
            amount /= 1440L;
            unit = amount == 1L ? " day ago" : " days ago";
            result = new StringBuilder();
        } else {
            amount /= 60L;
            unit = amount == 1L ? " hour ago" : " hours ago";
            result = new StringBuilder();
        }
    } else {
        unit = comparedToOne == 0 ? " minute ago" : " minutes ago";
        result = new StringBuilder();
    }
    result.append(amount);
    result.append(unit);
    return result.toString();
}
