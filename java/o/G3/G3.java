package o;

import java.util.function.Consumer;

// Gets the result of a script in the browser and passes a non-empty text on to the menu thread as j4.
public final /* synthetic */ class G3 implements Consumer {
    public final /* synthetic */ J4 a;
    public final /* synthetic */ f0 b;
    public final /* synthetic */ float c;
    public final /* synthetic */ float d;

    // Stores menu, browser and position.
    public /* synthetic */ G3(J4 menu, f0 browser, float x, float y) {
        this.a = menu;
        this.b = browser;
        this.c = x;
        this.d = y;
    }

    // Posts j4 if the text is not empty.
    @Override
    public final void accept(Object value) {
        String text = (String) value;
        if (text == null || text.isEmpty()) {
            return;
        }
        this.a.P5(new j4(this.a, this.b, text, this.c, this.d));
    }
}
