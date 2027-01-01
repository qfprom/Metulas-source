// FRAGMENT
// Tells whether an app can be started inside Metulas: -1 not relevant, 0 or 1 is the answer of V1.a.
// Suggested name: insideLaunchState. UNSURE: meaning of V1.a.
public final int i4(s app) {
    if (app == null) {
        return -1;
    }
    String packageName = app.a;
    if (packageName == null || app.h || (app.g || !app.e)) {
        return -1;
    }
    Activity activity = this.X0;
    if (!packageName.equals(activity.getPackageName()) && !PhoneVr.c(activity)) {
        return (V1.a(activity, app.a) ? 1 : 0);
    }
    return -1;
}
