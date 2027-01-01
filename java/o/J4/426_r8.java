// FRAGMENT
// Gives the name of the Wi-Fi network, or "Connected" or "Not connected".
// Suggested name: wifiName.
public final String r8() {
    try {
        WifiManager wifi = (WifiManager) this.X0.getApplicationContext().getSystemService("wifi");
        if (wifi != null && wifi.getConnectionInfo() != null) {
            String ssid = wifi.getConnectionInfo().getSSID();
            if (ssid != null && !ssid.isEmpty() && !ssid.equals("<unknown ssid>")) {
                String name = ssid.replaceAll("^\"|\"$", "");
                return name;
            }
        }
    } catch (Throwable ex) {
    }
    return this.q8() ? "Connected" : "Not connected";
}
