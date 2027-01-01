// FRAGMENT
// Loads the Oculus Sans fonts of the Rift menu once: E0 regular, F0 medium, G0 bold. Suggested name: loadRiftFonts.
// Used by the Rift pages; kept because it is small and only sets these three fields.
public final void O4() {
    Activity activity = this.X0;
    if (this.E0 != null) {
        return;
    }
    try {
        this.E0 = z5.A(activity, "rift2/fonts/OculusSans-Regular.ttf");
        this.F0 = z5.A(activity, "rift2/fonts/OculusSans-Medium.ttf");
        this.G0 = z5.A(activity, "rift2/fonts/OculusSans-Bold.ttf");
    } catch (Throwable ignored) {
    }
}
