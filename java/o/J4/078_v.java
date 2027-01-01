// FRAGMENT
// Selects or deselects a file for its context menu. Suggested name: toggleFileMenu
public static void v(J4 self, File file, RectF rect) {
    self.O8 = 0;
    File selected = file.equals(self.S8) ? null : file;
    self.S8 = selected;
    self.W8 = new RectF(rect);
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
