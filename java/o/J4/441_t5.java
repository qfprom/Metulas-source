// FRAGMENT
// Selects a settings category and its first sub page, and resets the scroll position.
// Suggested name: selectSettingsCategory
public final void t5(int category) {
    if (D3 && s2.equals("settings")) {
        L3.setLength(0);
        D3 = false;
    }
    W1 = category;
    X1 = 0;
    l2 = 0.0f;
    if (h5()) {
        H2 = 0.0f;
    }
    Y0.g("sv_select.ogg");
    R4(N3);
}
