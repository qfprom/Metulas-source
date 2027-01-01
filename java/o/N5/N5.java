package o;

import android.os.Parcel;

/** Two whole numbers and two decimal numbers for a Parcel. Suggested name: TouchMessage. */
public final class N5 implements T5 {
    public final int a;
    public final int b;
    public final float c;
    public final float d;

    // The second whole number comes last.
    public N5(int first, float x, float y, int second) {
        this.a = first;
        this.b = second;
        this.c = x;
        this.d = y;
    }

    // Writes a, b, c, d. Suggested name: write.
    @Override
    public final void a(Parcel parcel) {
        parcel.writeInt(this.a);
        parcel.writeInt(this.b);
        parcel.writeFloat(this.c);
        parcel.writeFloat(this.d);
    }
}
