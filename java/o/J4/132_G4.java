// FRAGMENT
// Starts the Air Link / Link client of the headset.
// Suggested name: openAirLink
public final void G4() {
    u7(new Intent("android.intent.action.MAIN").setComponent(new ComponentName("com.oculus.xrstreamingclient", "com.oculus.xrstreamingclient.MainActivity")).addCategory("com.oculus.intent.category.VR"), "com.oculus.xrstreamingclient", "Air Link couldn't be opened.");
}
