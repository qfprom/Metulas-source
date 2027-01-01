// FRAGMENT
// Reinstalls or installs an app again: from a saved APK, else from the store, else it opens a store search. Suggested name: reinstallApp.
public final void j6(s app) {
    if (app != null) {
        File[] savedApks = V1.b(this.X0, app.a);
        if (savedApks == null) {
            this.V3.f();
            I5 store = this.V3;
            String packageName = app.a;
            store.getClass();
            H5 byPackage;
            if (packageName == null || packageName.isEmpty()) {
                byPackage = null;
            } else {
                Iterator iterator = store.i.values().iterator();
                while (true) {
                    if (!iterator.hasNext()) {
                        byPackage = null;
                        break;
                    }
                    H5 candidate = (H5) iterator.next();
                    if (packageName.equalsIgnoreCase(candidate.c)) {
                        byPackage = candidate;
                        break;
                    }
                }
            }
            H5 item;
            if (byPackage != null) {
                item = byPackage;
            } else {
                String storeId = app.c;
                item = storeId == null || storeId.isEmpty() ? byPackage : (H5) this.V3.i.get(app.c);
            }
            this.p5(D4.o);
            if (item == null) {
                this.z9 = null;
                String name = app.b;
                this.y9 = name;
                this.h2 = 0.0f;
                this.V3.E(name);
                this.U6("Searching Store to install " + app.b + "\u2026");
                this.R4(this.N3);
            } else {
                this.z9 = item;
                this.p9 = 0;
                this.r9 = false;
                this.V3.i(item);
                this.x7(item);
                this.R4(this.N3);
            }
        } else {
            this.r4 = app.a;
            this.s4 = app.b;
            this.k4(savedApks, app.b);
        }
    }
}
