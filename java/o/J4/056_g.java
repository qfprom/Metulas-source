// FRAGMENT
// Click on a store entry: starts the installed app or opens the download. Suggested name: onStoreEntryClick
public static void g(J4 self, boolean installed, H5 entry) {
    V4 sounds = self.Y0;
    if (installed) {
        s app = self.D3(entry.c);
        if (app != null) {
            sounds.g("v57_app_launch");
            self.F4(app, false);
        }
    } else {
        sounds.g("sv_select.ogg");
        self.x7(entry);
    }
    self.R4(self.N3);
}
