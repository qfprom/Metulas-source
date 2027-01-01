package o;

import android.widget.TextView;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Slider of the phone controls o.J2: uses the value, shows its text and sets the opacity of both sides.
// The smali folder is o/y2.1; the class is o.y2.
public final class y2 implements Consumer {
    public final J2 a;       // synthetic
    public final Consumer b; // synthetic
    public final TextView c; // synthetic
    public final Supplier d; // synthetic: text of the value

    public y2(J2 a, Consumer b, TextView c, Supplier d) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Takes the new value. (accept)
    public final void accept(Object value) {
        J2 controls = this.a;
        controls.getClass();
        this.b.accept((Float) value);
        this.c.setText((CharSequence) this.d.get());
        controls.k.setAlpha(controls.B);
        controls.l.setAlpha(controls.B);
    }
}
