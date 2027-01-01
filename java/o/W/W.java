package o;

import java.util.function.Predicate;

/**
 * Filter for string arrays by element 1. Suggested name: UrlMatches. a=kind, b=text or page.
 */
public final class W implements Predicate {
    public final int a;
    public final Object b;

    // Stores the captured values.
    public W(Object value, int kind) {
        this.a = kind;
        this.b = value;
    }

    // True when element 1 is the text, or the URL of the page. Suggested name: test.
    public final boolean test(Object entry) {
        switch (this.a) {
            case 0:
                return ((String[]) entry)[1].equals((String) this.b);
            case 1:
                return ((String[]) entry)[1].equals((String) this.b);
            default:
                return ((String[]) entry)[1].equals(((c0) this.b).b);
        }
    }
}
