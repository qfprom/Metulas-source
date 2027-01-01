// FRAGMENT
// Suggests a Wi-Fi network to Android (WPA2 if a password is given) and opens the Wi-Fi page. Suggested name: connectWifi.
public final void L0(String ssid, String password) {
    try {
        WifiManager wifiManager = (WifiManager) this.X0.getApplicationContext().getSystemService("wifi");
        if (wifiManager == null) {
            return;
        }
        WifiNetworkSuggestion.Builder builder = new WifiNetworkSuggestion.Builder().setSsid(ssid);
        if (password != null && !password.isEmpty()) {
            builder.setWpa2Passphrase(password);
        }
        wifiManager.addNetworkSuggestions(Collections.singletonList(builder.build()));
        this.U6("Connecting to " + ssid + "\u2026");
        if (this.B5("android.settings.panel.action.WIFI")) {
            return;
        }
        this.B5("android.settings.WIFI_SETTINGS");
    } catch (Throwable ignored) {
        if (this.B5("android.settings.panel.action.WIFI")) {
            return;
        }
        this.B5("android.settings.WIFI_SETTINGS");
    }
}
