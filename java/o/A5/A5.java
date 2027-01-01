package o;

import java.net.HttpURLConnection;

/**
 * Opens a download connection for a store item. Suggested name: StoreDownloadOpener. a=store client, b=use the page of the item to find the link, c=item,
 * d=direct link.
 * Same name for a field and a method: b.
 */
public final class A5 implements W0 {
    public final I5 a;
    public final boolean b;
    public final H5 c;
    public final String d;

    // Stores the captured values.
    public A5(I5 store, boolean resolveFirst, H5 item, String url) {
        this.a = store;
        this.b = resolveFirst;
        this.c = item;
        this.d = url;
    }

    // Returns an open HTTP connection from byte p1 on; resolves the link of the item first when b is set. Suggested name: open.
    public final HttpURLConnection b(long startOffset) throws java.io.IOException {
        I5 oI5 = this.a;
        String url;
        if (this.b) {
            oI5.getClass();
            url = I5.C(this.c);
        } else {
            oI5.getClass();
            url = this.d;
        }
        return I5.w(url, startOffset);
    }
}
