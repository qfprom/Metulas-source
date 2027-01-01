// FRAGMENT
// Uninstalls an app through the package installer, with the Android delete page as fallback. Suggested name: uninstallApp.
public final void h8(s app) {
    this.Z0.r(app.a, app.b, app.e, app.f, app.c);
    J4.H5(90000L);
    this.f4 = System.currentTimeMillis() + 90000L;
    try {
        PackageInstaller installer = this.X0.getPackageManager().getPackageInstaller();
        PendingIntent status = PendingIntent.getBroadcast(this.X0, (app.a.hashCode() & 0x7fff) + 40000, new Intent("com.stormwiwormpi.metulas.INSTALL_STATUS").setPackage(this.X0.getPackageName()).putExtra("is_uninstall", true), (Build.VERSION.SDK_INT < 31 ? 0 : 0x02000000) | 0x8000000);
        String packageName = app.a;
        installer.uninstall(packageName, status.getIntentSender());
    } catch (Throwable ignored) {
        if (this.Z0.t(new Intent("android.intent.action.DELETE", Uri.parse("package:" + app.a)))) {
            return;
        }
        this.U6("Uninstall isn't available for " + app.b + ".");
    }
}
