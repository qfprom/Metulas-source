// FRAGMENT
// IPv4 address of the active network, or "Not connected".
// Suggested name: getIpAddress
public final String l4() {
    try {
        ConnectivityManager connectivity = (ConnectivityManager) this.X0.getSystemService("connectivity");
        LinkProperties link = connectivity.getLinkProperties(connectivity.getActiveNetwork());
        if (link == null) {
            return "Not connected";
        }
        Iterator it = link.getLinkAddresses().iterator();
        while (true) {
            if (!it.hasNext()) {
                return "Not connected";
            }
            LinkAddress address = (LinkAddress) it.next();
            if (address.getAddress() instanceof Inet4Address) {
                return address.getAddress().getHostAddress();
            }
        }
    } catch (Exception error) {
        return "Not connected";
    }
}
