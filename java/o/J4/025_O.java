// FRAGMENT
// Sends a text to the browser controller f0 (h = open address or search), plays the select sound and redraws.
// Suggested name: openInBrowser
public static void O(J4 self, f0 store, String id) {
    self.getClass();
    store.h(id);
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
