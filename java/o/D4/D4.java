package o;

/** Pages of the menu. In the original an enum whose fields have the short names a to s. Suggested name: Page. */
public final class D4 {
    public static final D4 a = new D4("LIBRARY", 0);
    public static final D4 b = new D4("QUICK", 1);
    public static final D4 c = new D4("SETTINGS", 2);
    public static final D4 d = new D4("APP_PAGE", 3);
    public static final D4 e = new D4("SHARE", 4);
    public static final D4 f = new D4("PROFILE", 5);
    public static final D4 g = new D4("RESUME", 6);
    public static final D4 h = new D4("WELCOME", 7);
    public static final D4 i = new D4("FILES", 8);
    public static final D4 j = new D4("NOTIFS", 9);
    public static final D4 k = new D4("EXPLORE", 10);
    public static final D4 l = new D4("BROWSER", 11);
    public static final D4 m = new D4("GUARDIAN", 12);
    public static final D4 n = new D4("PEOPLE", 13);
    public static final D4 o = new D4("STORE", 14);
    public static final D4 p = new D4("AVATAR", 15);
    public static final D4 q = new D4("PLUGIN", 16);
    public static final D4 r = new D4("CONNECTIONS", 17);
    public static final D4 s = new D4("PC", 18);
    public static final D4[] t = {a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p, q, r, s};

    // Name and number, which java.lang.Enum keeps in the original; written out so that both names stay visible.
    private final String name;
    private final int ordinal;

    // Hands name and number to Enum in the original.
    private D4(String name, int ordinal) {
        this.name = name;
        this.ordinal = ordinal;
    }

    // Inherited from Enum in the original.
    public String name() {
        return this.name;
    }

    // Inherited from Enum in the original.
    public int ordinal() {
        return this.ordinal;
    }

    // Inherited from Enum in the original.
    @Override
    public String toString() {
        return this.name;
    }

    // Copy of the list of all pages.
    public static D4[] values() {
        return (D4[]) t.clone();
    }

    // Inherited from Enum in the original (Enum.valueOf).
    public static D4 valueOf(String name) {
        for (D4 page : t) {
            if (page.name.equals(name)) {
                return page;
            }
        }
        throw new IllegalArgumentException("No enum constant o.D4." + name);
    }
}
