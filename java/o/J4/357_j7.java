// FRAGMENT
// Launches an app by package name and stores when it was last used.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: launchPackage
public final void j7(String packageName) {
    s objs = packageName == null ? null : D3(packageName);
    if (objs == null) {
        U6("That app isn't installed any more.");
    } else {
        this.a1.edit().putLong(a.m("used_at_", packageName), System.currentTimeMillis()).apply();
        F4(objs, packageName.equals(r7()));
    }
}
