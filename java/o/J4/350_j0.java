// FRAGMENT
// Chooses the normal font z1, the bold font A1 and the text scale x6 from the menu version and the settings.
// Suggested name: applyFonts
public final void j0() {
    SharedPreferences prefs = this.a1;
    boolean boldText = prefs.getBoolean("bold_text", false);
    if (this.x4()) {
        // LEFT OUT: Steam
    } else if (this.u4()) {
        // LEFT OUT: Rift
    } else if ((this.C4() || this.B4()) && this.B1 != null) {
        // v57 and v50 use the fonts B1 (regular), C1 (medium) and D1 (bold).
        Typeface regular = this.B1;
        Typeface medium = this.C1 != null ? this.C1 : regular;
        Typeface bold = this.D1 != null ? this.D1 : medium;
        this.A1 = boldText ? bold : medium;
        this.z1 = boldText ? medium : regular;
    } else {
        Typeface medium = Typeface.create("sans-serif-medium", 0);
        this.A1 = medium;
        this.z1 = boldText ? medium : Typeface.create("sans-serif", 0);
    }
    float[] scales = new float[]{0.9f, 1.0f, 1.08f, 1.16f, 1.24f};
    float scale = scales[a.b(prefs, "text_size", 1, 4, 0)];
    this.x6 = scale * (this.C4() ? 0.9f : 1.0f);
}
