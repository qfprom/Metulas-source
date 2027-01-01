// FRAGMENT
// Puts an app at the front of the recently used list (60 entries at most) and stores the time.
// Suggested name: rememberLaunch
public final void i5(String packageName) {
    String historyKey = c0("history");
    SharedPreferences prefs = a1;
    ArrayList history = new ArrayList(Arrays.asList(prefs.getString(historyKey, "").split(",")));
    history.remove("");
    history.remove(packageName);
    history.add(0, packageName);
    while (history.size() > 60) {
        history.remove(history.size() - 1);
    }
    prefs.edit().putString(historyKey, TextUtils.join(",", history)).putLong(c0("t_" + packageName), System.currentTimeMillis()).apply();
    v2 = packageName;
    R4(1);
}
