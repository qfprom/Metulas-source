// FRAGMENT
// True if an app belongs to a library filter: 1 Oculus/Meta apps, 2 third-party, 3 flag h, 4 flag f, else everything except f without h.
// Field meanings of class s (g, f, h) come from the scan in o/t. Suggested name: matchesLibraryFilter
public final boolean U4(s app, int filter) {
    if (!V3(app) && o4(app)) {
        if (filter == 1) {
            if (app.h || app.f || !app.g && !app.a.startsWith("com.oculus.") && !app.a.startsWith("com.meta.")) {
                return false;
            }
        } else if (filter == 2) {
            if (app.h || app.g || app.f) {
                return false;
            }
        } else {
            if (filter == 3) {
                return app.h;
            }
            if (filter == 4) {
                if (app.h || !app.f) {
                    return false;
                }
            } else if (app.f && !app.h) {
                return false;
            }
        }
        return true;
    }
    return false;
}
