// FRAGMENT
// Applies a new avatar configuration and stores the old one for undo (at most 40). Suggested name: setAvatarConfig. D8: undo list, E8: redo list.
public final void Z5(int[] config) {
    int[] current = this.O0();
    if (!Arrays.equals(current, config)) {
        ArrayList undo = this.D8;
        undo.add(current);
        if (undo.size() > 40) {
            undo.remove(0);
        }
        this.E8.clear();
        this.i0(config);
        this.Y0.g("sfx_release_main.ogg");
        this.R4(4);
        this.R4(5);
    }
}
