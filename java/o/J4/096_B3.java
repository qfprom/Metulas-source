// FRAGMENT
// List of apps for the library: filter Y1, search text, and the recent order when Z1 is 0.
// Suggested name: getVisibleApps
public final ArrayList B3() {
    ArrayList apps = new ArrayList();
    String query = this.s2.equals("search") ? this.L3.toString().toLowerCase(Locale.ROOT) : "";
    Iterator it = this.Z0.l.iterator();
    while (it.hasNext()) {
        s app = (s) it.next();
        if (this.U4(app, this.Y1) && (query.isEmpty() || app.b.toLowerCase(Locale.ROOT).contains(query))) {
            apps.add(app);
        }
    }
    if (this.Z1 != 0) {
        return apps;
    }
    ArrayList recentIds = this.W3();
    HashMap recentIndex = new HashMap(recentIds.size() * 2 + 4);
    int i = 0;
    while (true) {
        if (i >= recentIds.size()) {
            Collections.sort(apps, new B3(recentIndex, 0));
            return apps;
        }
        recentIndex.put((String) recentIds.get(i), Integer.valueOf(i));
        i += 1;
    }
}
