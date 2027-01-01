// FRAGMENT
// Changes the layout page of the keyboard (F8) and clears shift and caps lock.
// Suggested name: setKeyboardPage
public final void L6(int page) {
    this.F8 = page;
    this.G3 = false;
    this.G8 = false;
    this.Y0.g("kb_layout.ogg");
    this.R4(3);
}
