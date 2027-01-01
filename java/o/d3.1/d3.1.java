package o;

// Slider callback: b = true sets the brightness (J4.J6), false the volume (J4.Q6); then repaints the dock.
public final /* synthetic */ class d3 implements H4 {
    public final /* synthetic */ J4 a;
    public final /* synthetic */ boolean b;

    // Stores menu and which value.
    public /* synthetic */ d3(J4 menu, boolean brightness) {
        this.a = menu;
        this.b = brightness;
    }

    // Takes the new slider value.
    @Override
    public final void b(float value) {
        if (this.b) {
            this.a.J6(value);
        } else {
            this.a.Q6(value);
        }
        this.a.R4(1);
    }
}
