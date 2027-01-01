package o;

import android.view.View;
import java.util.function.IntConsumer;

// Click listener that selects one option of a set. Suggested name: OptionClickListener.
public final class D2 implements View.OnClickListener {
    public final E2 a;
    public final int b;
    public final IntConsumer c;

    // Stores the values.
    public D2(E2 oE2, int n, IntConsumer intConsumer) {
        this.a = oE2;
        this.b = n;
        this.c = intConsumer;
    }

    // Implements the interface or base class.
    public final void onClick(View view) {
        this.a.getClass();
        view.performHapticFeedback(3);
        if (this.a.d == this.b) {
            return;
        }
        this.c.accept(this.b);
    }
}
