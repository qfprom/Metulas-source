package o;

// Collected lambdas of the browser's long-press menu.
public final class T3 implements Runnable {
    public final int a;    // synthetic: which lambda
    public final J4 b;     // synthetic
    public final f0 c;     // synthetic
    public final String d; // synthetic: address

    public T3(J4 b, f0 c, String d, int a) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        f0 web = this.c;
        String address = this.d;
        switch (this.a) {
            case 0: { // download the image on thread "metulas-img-dl", with the page as referer
                shell.C3 = null;
                shell.U6("Downloading image\u2026");
                X1 result = new X1(shell, 3);
                web.getClass();
                if (address == null || address.isEmpty()) {
                    result.accept("No image found");
                } else {
                    c0 tab = web.y();
                    String page = tab != null ? tab.b : null;
                    new Thread(new q(web, address, result, page, 1), "metulas-img-dl").start();
                }
                shell.R4(shell.N3);
                return;
            }
            case 1: { // open in a new tab; private when the tab in front is private (c0.h)
                shell.C3 = null;
                boolean same = web.y() != null && web.y().h;
                web.n(address, same);
                shell.R4(shell.N3);
                return;
            }
            default:
                J4.O(shell, web, address);
                return;
        }
    }
}
