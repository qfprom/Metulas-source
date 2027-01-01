package o;

import android.os.Parcel;

// Binder message: int and three floats. Suggested name: PointerCall.
public final class P5 implements T5 {
    public final int a;
    public final float b;
    public final float c;
    public final float d;

    // Constructor: stores the values.
    public P5(int id, float x, float y, float z) {
        this.a = id;
        this.b = x;
        this.c = y;
        this.d = z;
    }

    // Writes the values to the parcel.
    public final void a(Parcel parcel) {
        parcel.writeInt(this.a);
        parcel.writeFloat(this.b);
        parcel.writeFloat(this.c);
        parcel.writeFloat(this.d);
    }
}
