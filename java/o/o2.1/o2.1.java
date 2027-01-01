package o;

import android.view.View;

/** Click lambdas: a = 0 closes the phone settings (J2), other closes the pairing window (f6). Suggested name: CloseClick. */
public final class o2 implements View.OnClickListener {
    public final int a;
    public final Object b;

    // Keeps the owner and the case number.
    public o2(Object owner, int which) {
        this.a = which;
        this.b = owner;
    }

    // Closes the panel or window.
    @Override
    public final void onClick(View view) {
        switch (this.a) {
            case 0:
                ((J2) this.b).j(false);
                return;
            default:
                ((f6) this.b).d();
        }
    }
}
