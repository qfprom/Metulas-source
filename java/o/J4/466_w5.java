// FRAGMENT
// Opens the system page for notification access; tries four intents, then falls back to q5(). Suggested name: openNotificationAccess
public final void w5() {
    J4.H5(90000L);
    String listener = new ComponentName(this.X0, NotifListener.class).flattenToString();
    t shell = this.Z0;
    if (!shell.t(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS").setComponent(new ComponentName("com.android.settings", "com.android.settings.Settings$NotificationAccessSettingsActivity")).putExtra(":settings:fragment_args_key", listener)) && !shell.t(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS").setPackage("com.android.settings").putExtra(":settings:fragment_args_key", listener)) && !shell.t(new Intent("android.settings.NOTIFICATION_LISTENER_DETAIL_SETTINGS").putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME", listener)) && !shell.t(new Intent().setComponent(new ComponentName("com.android.settings", "com.android.settings.SubSettings")).putExtra(":settings:show_fragment", "com.android.settings.notification.NotificationAccessSettings").putExtra(":settings:fragment_args_key", listener))) {
        this.q5();
    }
}
