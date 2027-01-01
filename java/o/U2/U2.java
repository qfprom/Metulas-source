package o;

import android.os.Environment;
import java.io.File;
import java.util.Locale;

// Collected lambdas of the menu o.J4: dock buttons, keyboard keys, accounts.
public final class U2 implements Runnable {
    public final int a; // synthetic: which lambda
    public final J4 b;  // synthetic

    public U2(J4 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        switch (this.a) {
            case 0: // redraw panel 1 and the panels of the three windows
                shell.R4(1);
                for (int n = 0; n < 3; n++) {
                    shell.R4(J4.L9[n]);
                }
                return;
            case 1: // dock: window D4.a
                shell.Y0.g("v57_dock_click");
                shell.Z7(D4.a);
                return;
            case 2: // dock: window D4.j
                shell.Y0.g("v57_dock_click");
                shell.Z7(D4.j);
                return;
            case 3: // dock: window D4.c (settings), opened at the first page
                shell.Y0.g("v57_dock_click");
                shell.w = false;
                if (shell.E3(D4.c) >= 0) {
                    shell.Z7(D4.c);
                } else {
                    shell.u = 0;
                    shell.l2 = 0.0f;
                    shell.p5(D4.c);
                }
                return;
            case 4: // dock: window D4.g, opened with z5()
                shell.Y0.g("v57_dock_click");
                if (shell.E3(D4.g) >= 0) {
                    shell.Z7(D4.g);
                } else {
                    shell.z5();
                }
                return;
            case 5: // keyboard: delete
                shell.E4("\b");
                return;
            case 6:
                shell.T6();
                return;
            case 7: // keyboard: letters to layout 1 and back to 0
                shell.Y0.g("kb_layout.ogg");
                shell.L6(shell.F8 == 0 ? 1 : 0);
                return;
            case 8: // keyboard: layout 3
                shell.Y0.g("kb_layout.ogg");
                shell.L6(3);
                return;
            case 9: // keyboard: layout 1
                shell.Y0.g("kb_layout.ogg");
                shell.L6(1);
                return;
            case 10: // keyboard: layout 0
                shell.Y0.g("kb_layout.ogg");
                shell.L6(0);
                return;
            case 11: // keyboard: close
                shell.Y0.g("kb_layout.ogg");
                shell.E0();
                return;
            case 12: // keyboard: space
                shell.E4(" ");
                return;
            case 13: // keyboard: enter
                shell.E4("\n");
                return;
            case 14: // dock: window D4.b
                shell.Y0.g("v57_dock_click");
                shell.Z7(D4.b);
                return;
            case 15: // dock: search in window D4.a
                shell.Y0.g("v57_dock_click");
                shell.p5(D4.a);
                shell.H3 = true;
                shell.v5("search", null);
                shell.R4(shell.N3);
                return;
            case 16: { // after an update: puts back game folders that were renamed to "<package>._metulas_bak"
                shell.getClass();
                String[] roots = {"Android/obb", "Android/data"};
                for (int n = 0; n < 2; n++) {
                    try {
                        File[] folders = new File(Environment.getExternalStorageDirectory(), roots[n]).listFiles();
                        if (folders == null) {
                            continue;
                        }
                        for (File folder : folders) {
                            String name = folder.getName();
                            if (!folder.isDirectory() || !name.endsWith("._metulas_bak")) {
                                continue;
                            }
                            String app = name.substring(0, name.length() - 13);
                            try {
                                shell.X0.getPackageManager().getPackageInfo(app, 0); // only when it is installed
                                J4.t6(app);
                            } catch (Throwable ignored) {
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            case 17:
                shell.v5("login_user", null);
                return;
            case 18:
                shell.v5("login_pass", null);
                return;
            case 19: // login form: cancel
                shell.M7 = false;
                shell.P7 = "";
                shell.Q7 = "";
                shell.S7 = false;
                shell.E0();
                shell.Y0.g("sfx_back.ogg");
                shell.R4(shell.N3);
                return;
            case 20: { // login form: log in on thread "metulas-vault-login"
                if (shell.S7) {
                    return;
                }
                T4 account = shell.d1;
                if (account == null) {
                    return;
                }
                shell.E0();
                shell.S7 = true;
                shell.R7 = false;
                shell.Q7 = "Decrypting and restoring account\u2026";
                shell.R4(shell.N3);
                String typed = shell.O7;
                String entered = shell.P7;
                p3 result = new p3(shell, 16);
                String user = typed == null ? "" : typed.trim().replaceFirst("^@", "");
                if (user.length() < 3) {
                    result.d("Enter your username", false);
                    return;
                }
                if (entered == null || entered.isEmpty()) {
                    result.d("Enter your password", false);
                    return;
                }
                String lower = user.toLowerCase(Locale.ROOT);
                String id = T4.D0(lower);
                new Thread(new a2(account, id, result, user, lower, entered, 1), "metulas-vault-login").start();
                return;
            }
            case 21:
                shell.v5("acct_pass", null);
                return;
            case 22: // backup form: cancel
                shell.T7 = false;
                shell.U7 = "";
                shell.V7 = "";
                shell.X7 = false;
                shell.E0();
                shell.Y0.g("sfx_back.ogg");
                shell.R4(shell.N3);
                return;
            case 23: { // backup form: make the encrypted backup
                if (shell.X7) {
                    return;
                }
                T4 account = shell.d1;
                if (account == null) {
                    return;
                }
                shell.E0();
                shell.X7 = true;
                shell.W7 = false;
                shell.V7 = "Encrypting backup\u2026";
                shell.R4(shell.N3);
                account.q0(shell.U7, new p3(shell, 11));
                return;
            }
            case 24: // search field: keyboard open or closed
                if (shell.D3) { // field D3
                    shell.E0();
                } else {
                    shell.v5("search", null);
                }
                shell.R4(shell.N3);
                return;
            case 25:
                shell.y7("store");
                return;
            case 26:
                J4.Y(shell);
                return;
            case 27:
                shell.o9 = 3;
                shell.h2 = 0.0f;
                shell.R4(shell.N3);
                return;
            case 28:
                shell.p5(D4.f);
                return;
            default:
                J4.S(shell);
                return;
        }
    }
}
