// FRAGMENT
// Opens the BROWSER page with a URL; creates the browser on first use. Suggested name: openBrowser
public final void s5(String url) {
    f0 browser = this.f9;
    if (browser == null) {
        this.f9 = new f0(this.X0, J4.I9[2], (int) ((float) J4.J9[2] - 160.0f - 160.0f), new m3(this, 27), new w4(this), url);
    } else if (url != null) {
        browser.n(url, false);
    }
    this.h9 = 0;
    this.p5(D4.l);
}
