// FRAGMENT
// Opens a settings target by name; names not known here go to c1(). Suggested name: openSettingsTarget
public final void l7(String target) {
    Activity activity = this.X0;
    if ("wifi_panel".equals(target)) {
        if (!this.B5("android.settings.panel.action.WIFI")) {
            this.B5("android.settings.WIFI_SETTINGS");
        }
        return;
    }
    if ("metulas_updates".equals(target)) {
        this.S0 = 2;
        this.W = 2;
        this.B0();
        this.d0.e("window.__selectTab", new Object[]{Integer.valueOf(104)});
        this.R4(2);
        return;
    }
    if ("quest_power".equals(target)) {
        this.h5.c(false, true);
        return;
    }
    if ("files_access".equals(target)) {
        J4.H5(60000L);
        try {
            StringBuilder uri = new StringBuilder("package:");
            uri.append(activity.getPackageName());
            Intent intent = new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse(uri.toString()));
            activity.startActivity(intent.addFlags(0x10000000));
        } catch (Throwable ignored) {
            this.U6("Allow file access for Metulas in the headset's app settings.");
        }
        return;
    }
    if ("quest_restart".equals(target)) {
        this.h5.c(true, true);
        return;
    }
    if ("quest_sleep".equals(target)) {
        AppCloserService service = AppCloserService.a;
        if (service != null) {
            try {
                if (service.performGlobalAction(8)) {
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        this.U6("Press the headset's power button once to let it sleep.");
        return;
    }
    this.c1(target);
}
