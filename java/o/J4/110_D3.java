// FRAGMENT
// Finds an installed app by package name, or null.
// Suggested name: findApp
public final s D3(String packageName) {
    Iterator it2 = this.Z0.l.iterator();
    while (true) {
        if (!it2.hasNext()) {
            return null;
        }
        s it = (s) it2.next();
        if (it.a.equals(packageName)) {
            return it;
        }
    }
}
