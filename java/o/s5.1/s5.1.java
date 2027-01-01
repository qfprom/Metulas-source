package o;

import android.graphics.Bitmap;
import android.webkit.ConsoleMessage;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

/** WebChromeClient of the SteamVR menu page (v5). */
public final class s5 extends WebChromeClient {
    public final v5 a;

    public s5(v5 page) {
        this.a = page;
    }

    // Empty 2x2 picture in place of the grey video symbol.
    @Override
    public final Bitmap getDefaultVideoPoster() {
        return Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
    }

    // Writes the first 60 page errors to the log (tag "SteamUi").
    @Override
    public final boolean onConsoleMessage(ConsoleMessage message) {
        // LEFT OUT: Steam
        return false;
    }

    // Leaves the page without a question.
    @Override
    public final boolean onJsBeforeUnload(WebView view, String url, String message, JsResult result) {
        result.confirm();
        return true;
    }
}
