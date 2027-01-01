package o;

import android.os.Parcel;
import android.view.Surface;

// Binder message that hands over a surface. Suggested name: SurfaceCall.
public final class Q5 implements T5 {
    public final Surface a;
    public final int b;
    public final int c;
    public final String d;

    // Constructor: stores the values.
    public Q5(Surface surface, int width, int height, String name) {
        this.a = surface;
        this.b = width;
        this.c = height;
        this.d = name;
    }

    // Writes surface, width, height, density 240 and name.
    public final void a(Parcel parcel) {
        this.a.writeToParcel(parcel, 0);
        parcel.writeInt(this.b);
        parcel.writeInt(this.c);
        parcel.writeInt(240);
        parcel.writeString(this.d);
    }
}
