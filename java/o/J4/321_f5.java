// FRAGMENT
// Finds the hit area with this id on a panel, or null.
// Suggested name: findHitById
public final F4 f5(int panelId, String hitId) {
    if (hitId == null || panelId < 0 || panelId >= 8) {
        return null;
    }
    Iterator it = this.i1[panelId].iterator();
    while (true) {
        if (!it.hasNext()) {
            return null;
        }
        F4 hit = (F4) it.next();
        if (hitId.equals(hit.c)) {
            return hit;
        }
    }
}
