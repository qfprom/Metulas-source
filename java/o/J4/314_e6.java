// FRAGMENT
// Returns up to max recently used apps from the history. Suggested name: recentApps
public final ArrayList e6(int max) {
    ArrayList apps = new ArrayList();
    ArrayList history = this.W3();
    int count = history.size();
    int i = 0;
    while (i < count) {
        s app = this.D3((String) history.get(i));
        if (app != null && !apps.contains(app)) {
            apps.add(app);
        }
        if (apps.size() >= max) {
            break;
        }
        i++;
    }
    return apps;
}
