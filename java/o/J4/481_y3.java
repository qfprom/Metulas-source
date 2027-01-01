// FRAGMENT
// Leaves the avatar editor: asks first when there are changes, or restores the old avatar.
// Suggested name: closeAvatarEditor.
public final void y3(boolean save) {
    if (!save || Arrays.equals(this.O0(), this.z8)) {
        this.i0(this.z8);
        this.F3(false);
        return;
    }
    this.n8 = true;
    this.R4(4);
}
