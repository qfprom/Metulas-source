// FRAGMENT
// Opens the real Oculus Store app, or sends the systemux://store intent. Suggested name: openRealStore
public static void S(J4 self) {
    self.Y0.g("sv_select.ogg");
    t shell = self.Z0;
    if (!shell.l("com.oculus.store") || !shell.n("com.oculus.store")) {
        Intent storeIntent = new Intent("android.intent.action.VIEW", Uri.parse("systemux://store"));
        storeIntent.setPackage("com.oculus.vrshell");
        storeIntent.addFlags(0x10000000);
        self.u7(storeIntent, "com.oculus.store", "Real Store isn't available on this device.");
    } else {
        self.U2 = null;
        self.i5("com.oculus.store");
        self.s8("com.oculus.store", false);
    }
}
