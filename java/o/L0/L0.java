package o;

import java.io.File;

/**
 * Actions of the home panel tools. Suggested name: PanelAction. a=action, b=panel, c=text value.
 * Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class L0 implements Runnable {
    public final int a;
    public final T0 b;
    public final String c;

    // Stores the captured values.
    public L0(T0 panel, String value, int action) {
        this.a = action;
        this.b = panel;
        this.c = value;
    }

    // 0: one key of the calculator; 1: opens a folder; 2: types a text; other: types a text with tabs as four spaces. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                T0 panel;
                L1: {
                    panel = this.b;
                    panel.a.Y0.g("sv_select.ogg");
                    String key = this.c;
                    if (key.equals("C")) {
                        panel.q0 = "";
                        panel.p0 = "";
                    } else {
                        String result = "Error";
                        if (key.equals("=")) {
                            String value = T0.q(panel.p0);
                            if (value != null) {
                                result = value;
                            }
                            panel.q0 = result;
                        } else {
                            if (!panel.q0.isEmpty()) {
                                if ("\u00f7\u00d7\u2212+%".contains(key) && !panel.q0.equals("Error")) {
                                    panel.p0 = panel.q0.replace('-', '\u2212');
                                } else if (!key.equals("\u232b")) {
                                    panel.p0 = "";
                                }
                                panel.q0 = "";
                            }
                            String newInput;
                            if (key.equals("\u232b")) {
                                if (panel.p0.isEmpty()) {
                                    break L1;
                                }
                                String input = panel.p0;
                                newInput = input.substring(0, input.length() - 1);
                            } else if (key.equals("( )")) {
                                char[] chars = panel.p0.toCharArray();
                                int n = chars.length;
                                int k = 0;
                                int open = 0;
                                char last;
                                while (true) {
                                    last = '(';
                                    if (k >= n) {
                                        break;
                                    }
                                    char c = chars[k];
                                    int delta = c == '(' ? 1 : c == ')' ? -1 : 0;
                                    open += delta;
                                    k++;
                                }
                                if (!panel.p0.isEmpty()) {
                                    String input2 = panel.p0;
                                    last = input2.charAt(input2.length() - 1);
                                }
                                String input3 = panel.p0;
                                String bracket = open > 0 && (Character.isDigit(last) || last == ')' || last == '%') ? ")" : "(";
                                newInput = a.h(input3, bracket);
                            } else {
                                if (panel.p0.length() >= 60) {
                                    break L1;
                                }
                                newInput = a.h(panel.p0, key);
                            }
                            panel.p0 = newInput;
                        }
                    }
                }
                panel.i();
                return;
            }
            case 1: {
                T0 panel2 = this.b;
                panel2.getClass();
                String value2 = this.c;
                if (!(new File(value2.substring(15))).isDirectory()) {
                    return;
                }
                panel2.w0 = value2.substring(15);
                return;
            }
            case 2:
                this.b.b(this.c);
                return;
            default: {
                T0 panel3 = this.b;
                panel3.getClass();
                panel3.b(this.c.replace("\t", "    "));
                return;
            }
        }
    }
}
