package o;

import android.os.Parcel;

// Binder message: text and three float arrays. Suggested name: NamedFloatsCall.
public final class O5 implements T5 {
    public final String a;
    public final float[] b;
    public final float[] c;
    public final float[] d;

    // Constructor: stores the values.
    public O5(String name, float[] first, float[] second, float[] third) {
        this.a = name;
        this.b = first;
        this.c = second;
        this.d = third;
    }

    // Writes the values to the parcel.
    public final void a(Parcel parcel) {
        parcel.writeString(this.a);
        parcel.writeFloatArray(this.b);
        parcel.writeFloatArray(this.c);
        parcel.writeFloatArray(this.d);
    }
}
