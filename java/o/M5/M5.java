package o;

import android.os.Parcel;

/** Message content for WindowLink: one number. */
public final class M5 implements T5 {
    public final int a;

    public M5(int value) {
        this.a = value;
    }

    // Writes the number.
    @Override
    public final void a(Parcel parcel) {
        parcel.writeInt(this.a);
    }
}
