// FRAGMENT
// Adds the current web page to "browser_bookmarks", or removes it if it is already there.
// Suggested name: toggleBookmark (lambda body)
public static void t(J4 self, f0 browser) {
    c0 tab = browser.y();
    if (tab != null && !f0.k(tab.b)) {
        ArrayList bookmarks = f0.m(browser.e, "browser_bookmarks");
        if (!bookmarks.removeIf(new W(tab, 2))) {
            bookmarks.add(0, new String[]{tab.c, tab.b});
        }
        f0.t(browser.e, "browser_bookmarks", bookmarks);
        browser.c.run();
    }
    self.R4(self.N3);
}
