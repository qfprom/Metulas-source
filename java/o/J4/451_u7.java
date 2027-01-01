// FRAGMENT
// Starts an Android activity on the main thread; the last text is shown if that fails.
// Suggested name: startActivitySafely
public final void u7(Intent intent, String packageName, String errorText) {
    U2 = null;
    intent.addFlags(0x10000000);
    X0.runOnUiThread(new q(this, intent, packageName, errorText, 5));
}
