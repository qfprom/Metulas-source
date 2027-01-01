// FRAGMENT
// True if this system app (s.g) has no own panel in the menu and therefore starts as an Android app. Suggested name: isForeignSystemApp.
public static boolean V3(s app) {
    if (!app.g) {
        return false;
    }
    int icon = J4.N7(app);
    if (icon == 0 || icon == 1 || icon == 2 || icon == 3 || icon == 7 || icon == 8) {
        return false;
    }
    if (icon == 6 && ("com.oculus.camera".equals(app.a) || "com.oculus.socialplatform".equals(app.a))) {
        return false;
    }
    return icon != 5 || !"com.oculus.settings".equals(app.a);
}
