// FRAGMENT
// Gets ready to start an app: saves the open pages for the return, and starts the closer and return services.
// Suggested name: prepareLaunch
public final void s8(String packageName, boolean resume) {
    g8();
    StringBuilder pages = new StringBuilder();
    I4[] windows = M3;
    int count = windows.length;
    for (int index = 0; index < count; index++) {
        I4 window = windows[index];
        pages.append(window.b ? window.a.name() : "-");
        pages.append(',');
    }
    a1.edit().putLong("return_until", System.currentTimeMillis() + 21600000L).putString("restore_pages", pages.toString()).apply();
    k3 = packageName;
    j3 = true;
    s app = D3(packageName);
    boolean metaRemap = a1.getBoolean("meta_remap", true);
    if (packageName != null && !packageName.equals(d2.d)) {
        try {
            new File(X0.getFilesDir(), "shim_active").delete();
        } catch (Throwable ignored) {
        }
    }
    AppCloserService.a(packageName, metaRemap);
    Activity activity = X0;
    boolean isVr = app == null || app.e;
    try {
        new File(activity.getFilesDir(), "stop_watch").delete();
        activity.startForegroundService(new Intent(activity, ReturnService.class).putExtra("pkg", packageName).putExtra("meta", metaRemap).putExtra("vr", isVr).putExtra("resume", resume));
    } catch (Exception ignored) {
    }
    if (app != null && app.e && !f1.j(X0, app)) {
        Activity context = X0;
        if (z5.M(context)) {
            new Thread(new h(context, z5.b, packageName, 13), "metulas-still").start();
        }
    }
}
