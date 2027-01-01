// FRAGMENT
// Opens the Android page with the details of this app. Suggested name: openOwnAppInfo.
public final void q5() {
    J4.H5(90000L);
    Uri packageUri = Uri.parse("package:" + this.X0.getPackageName());
    Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", packageUri).setPackage("com.android.settings");
    t apps = this.Z0;
    boolean opened = apps.t(intent);
    if (!opened && !apps.t(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", packageUri).setClassName("com.android.settings", "com.android.settings.applications.InstalledAppDetails")) && !apps.t(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", packageUri))) {
        this.U6("App info isn't available on this headset.");
    }
}
