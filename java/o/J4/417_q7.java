// FRAGMENT
// True when passthrough is or should be visible.
// Suggested name: isPassthroughOn
public final boolean q7() {
    if (this.s) {
        Activity activity = this.X0;
        if (activity instanceof MainActivity) {
            return ((MainActivity) activity).h;
        }
    }
    return v3() == 2;
}
