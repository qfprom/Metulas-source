// FRAGMENT
// True when the active network is Wi-Fi.
// Suggested name: isWifiConnected.
public final boolean q8() {
    try {
        ConnectivityManager manager = (ConnectivityManager) this.X0.getSystemService("connectivity");
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(manager.getActiveNetwork());
        if (capabilities != null) {
            boolean wifi = capabilities.hasTransport(1);
            if (wifi) {
                return true;
            }
        }
    } catch (Exception ex) {
    }
    return false;
}
