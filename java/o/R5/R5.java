package o;

import android.os.Parcel;
import android.view.KeyEvent;
import com.stormwiwormpi.metulas.WindowLink;

// Writes order 4 for WindowServer: display id, then the key event.
public final class R5 implements T5 {
    public final int a;      // synthetic: display id
    public final KeyEvent b; // synthetic

    public R5(int a, KeyEvent b) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Writes the values. (write)
    public final void a(Parcel data) {
        Object unused = WindowLink.a; // read only, loads the class
        data.writeInt(this.a);
        this.b.writeToParcel(data, 0);
    }
}
