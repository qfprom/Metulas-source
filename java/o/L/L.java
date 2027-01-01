package o;

import android.webkit.DownloadListener;

/**
 * Download listener of the browser. Suggested name: BrowserDownloadListener. a=download manager.
 */
public final class L implements DownloadListener {
    public final f0 a;

    // Stores the download manager.
    public L(f0 downloads) {
        this.a = downloads;
    }

    // Hands the download over. Suggested name: onDownloadStart.
    public final void onDownloadStart(String url, String userAgent, String disposition, String mime, long length) {
        this.a.e(url, userAgent, disposition, mime);
    }
}
