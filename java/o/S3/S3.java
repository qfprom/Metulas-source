package o;

// Decompiled from o/S3. Names are the obfuscated ones.
// Result of the update check on GitHub.
public final class S3 implements Runnable {
    public final J4 a;
    public final String b;
    public final String c;
    public final String d;
    public final String e;
    public final long f;

    // Keeps the values for run().
    public S3(J4 shell, String text, String text2, String text3, String text4, long time) {
        this.a = shell;
        this.b = text;
        this.c = text2;
        this.d = text3;
        this.e = text4;
        this.f = time;
    }

    // Stores the result and builds the status text.
    public final void run() {
        String text7;
        String text5;
        String text6;
        J4 shell = this.a;
        String text = this.b;
        String text2 = this.c;
        String text3 = this.d;
        String text4 = this.e;
        long time = this.f;
        shell.C6 = false;
        shell.F6 = text;
        shell.G6 = text2;
        shell.H6 = text3;
        shell.I6 = text4;
        shell.K6 = time;
        if (text2.isEmpty()) {
            text7 = "No APK found on latest GitHub release";
        } else {
            if (!text.equalsIgnoreCase("v14") && J4.i8(text)) {
                text5 = "New version ";
                text6 = " is available!";
                text7 = a.i(text5, text, text6);
            } else {
                if (shell.j8()) {
                    text5 = "A newer build of ";
                    text6 = " is available.";
                    text7 = a.i(text5, text, text6);
                } else {
                    if (shell.k8()) {
                        text7 = "Your build is newer than the one on GitHub.";
                    } else {
                        text7 = "Metulas is up to date.";
                    }
                }
            }
        }
        shell.J6 = text7;
        if (shell.N6 && shell.j8()) {
            shell.U6("A Metulas update is ready. Open Updates to install it.");
        }
        shell.N6 = false;
        shell.R4(shell.N3);
    }
}
