// FRAGMENT
// Opens a file of the file browser: folder, apk, picture or video, or the unknown-file page.
// Suggested name: openFile. Class, not J4 field: o.J4.
public final void u5(File file, List siblings, int index) {
    this.S8 = null;
    this.O8 = 0;
    if (file == null) {
        return;
    }
    String name = file.getName().toLowerCase(Locale.ROOT);
    boolean directory = file.isDirectory();
    V4 audio = this.Y0;
    if (directory) {
        this.L8 = 4;
        this.R8 = file;
        this.h2 = 0.0f;
        audio.g("sv_select.ogg");
        this.R4(this.N3);
        return;
    }
    if (name.endsWith(".apk")) {
        audio.g("sv_select.ogg");
        this.j4(file);
        return;
    }
    if (!J4.r4(name) && !J4.D4(name)) {
        this.V8 = file;
        audio.g("sv_select.ogg");
        this.R4(this.N3);
        return;
    }
    if (siblings == null || index < 0 || index >= siblings.size()) {
        E1 single = new E1();
        single.a = file;
        single.b = J4.D4(name);
        single.c = file.lastModified();
        this.X8 = new ArrayList(Collections.singletonList(single));
        this.P3 = 0;
    } else {
        this.X8 = siblings;
        this.P3 = index;
    }
    audio.g("sv_select.ogg");
    this.R4(this.N3);
}
