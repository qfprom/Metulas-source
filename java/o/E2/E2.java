package o;

import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.IntConsumer;

// Row of choices with one selected entry (segmented control). Suggested name: SegmentedControl.
public final class E2 extends LinearLayout {
    public final TextView[] a;        // labels
    public final B2[] b;              // icons, entries are null without icons
    public final LinearLayout[] c;    // cells
    public int d;                     // selected index, -1 for none
    public final /* synthetic */ J2 e;

    // Builds the row: labels, optional icon names, height in dp, cells as wide as their text or all equal, click callback.
    public E2(J2 owner, String[] labels, String[] icons, float heightDp, boolean wrap, IntConsumer onSelect) {
        super(owner.a);
        this.e = owner;
        this.d = -1;
        setOrientation(0);
        setBackground(owner.b(0.5f * heightDp, wrap ? 0xB814171C : 0xFF23272E, wrap ? 0x2EFFFFFF : 0));
        setPadding(owner.d(3.0f), owner.d(3.0f), owner.d(3.0f), owner.d(3.0f));
        this.a = new TextView[labels.length];
        this.b = new B2[labels.length];
        this.c = new LinearLayout[labels.length];
        for (int n = 0; n < labels.length; n++) {
            this.c[n] = owner.g(true);
            this.c[n].setGravity(17);
            this.c[n].setPadding(owner.d(wrap ? 13.0f : 6.0f), 0, owner.d(wrap ? 14.0f : 6.0f), 0);
            if (icons != null) {
                this.b[n] = new B2(owner, owner.a, icons[n], 19.0f);
                this.c[n].addView(this.b[n], J2.i(owner.d(20.0f), owner.d(20.0f), 0, owner.d(7.0f), 0));
            }
            this.a[n] = owner.w(labels[n], wrap ? 13.5f : 13.0f, 0xFFF2F4F7, true);
            this.a[n].setSingleLine(true);
            this.c[n].addView(this.a[n]);
            this.c[n].setContentDescription(labels[n]);
            this.c[n].setOnClickListener(new D2(this, n, onSelect));
            int cellHeight = owner.d(heightDp - 6.0f);
            LinearLayout.LayoutParams params = wrap
                    ? new LinearLayout.LayoutParams(-2, cellHeight)
                    : new LinearLayout.LayoutParams(0, cellHeight, 1.0f);
            addView(this.c[n], params);
        }
    }

    // Marks one entry as selected and repaints labels and icons. Suggested name: setSelected.
    public final void a(int index) {
        if (this.d == index) {
            return;
        }
        this.d = index;
        for (int n = 0; n < this.a.length; n++) {
            boolean selected = n == index;
            this.c[n].setBackground(selected ? this.e.b(20.0f, 0xFF0A78F0, 0) : null);
            this.a[n].setTextColor(selected ? 0xFFFFFFFF : 0xFFC3CAD4);
            B2 icon = this.b[n];
            if (icon != null) {
                icon.e = selected ? 0xFFFFFFFF : 0xFFC3CAD4;
                icon.invalidate();
            }
        }
    }
}
