package o;

/**
 * Expression parser of the calculator. Suggested name: CalcParser. a=position, b=text.
 * Same name for a field and a method: a, b.
 */
public final class Q0 {
    public int a;
    public final String b;

    // Stores the text.
    public Q0(String text) {
        this.b = text;
    }

    // Product level: * and /, also a missing sign before a bracket or digit. Suggested name: term.
    public final double a() {
        double value = this.c();
        while (true) {
            String text = this.b;
            if (this.a >= text.length()) {
                break;
            }
            if (text.charAt(this.a) != '*' && text.charAt(this.a) != '/' && text.charAt(this.a) != '(' && !Character.isDigit(text.charAt(this.a))) {
                return value;
            }
            char op = text.charAt(this.a);
            if (op == '*' || op == '/') {
                this.a = this.a + 1;
            }
            double right = this.c();
            value = op == '/' ? value / right : value * right;
        }
        return value;
    }

    // Sum level: + and -. Suggested name: expression.
    public final double b() {
        double value = this.a();
        while (true) {
            String text = this.b;
            if (this.a >= text.length()) {
                break;
            }
            if (text.charAt(this.a) != '+' && text.charAt(this.a) != '-') {
                return value;
            }
            int at = this.a;
            this.a = at + 1;
            char op = text.charAt(at);
            double right = this.a();
            value = op == '+' ? value + right : value - right;
        }
        return value;
    }

    // Number level: minus sign, brackets, numbers and % at the end. Suggested name: factor.
    public final double c() {
        String text = this.b;
        if (this.a < text.length() && text.charAt(this.a) == '-') {
            this.a = this.a + 1;
            return -this.c();
        }
        double value;
        if (this.a < text.length() && text.charAt(this.a) == '(') {
            this.a = this.a + 1;
            value = this.b();
            if (this.a < text.length()) {
                if (text.charAt(this.a) != ')') {
                    throw new IllegalArgumentException();
                }
                this.a = this.a + 1;
            }
        } else {
            int start = this.a;
            while (this.a < text.length() && (Character.isDigit(text.charAt(this.a)) || text.charAt(this.a) == '.')) {
                this.a = this.a + 1;
            }
            value = Double.parseDouble(text.substring(start, this.a));
        }
        while (this.a < text.length()) {
            if (text.charAt(this.a) != '%') {
                return value;
            }
            this.a = this.a + 1;
            value /= 100.0;
        }
        return value;
    }
}
