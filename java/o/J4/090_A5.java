// FRAGMENT
// Opens the web page of a store item, or its SideQuest page. Suggested name: openStoreListing.
public final void A5(H5 item) {
    if (item != null) {
        String web = item.m;
        this.s5(web == null || !web.startsWith("http") ? a.m("https://sidequestvr.com/app/", item.a) : item.m);
    }
}
