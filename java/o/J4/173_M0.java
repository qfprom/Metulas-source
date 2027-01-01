// FRAGMENT
// Counts the apps that belong to one library category.
// Suggested name: countAppsInCategory
public final int M0(int category) {
    Iterator iterator = this.Z0.l.iterator();
    int n1 = 0;
    while (iterator.hasNext()) {
        if (U4((s) iterator.next(), category)) {
            n1++;
        }
    }
    return n1;
}
