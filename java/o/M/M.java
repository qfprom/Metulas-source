package o;

import android.webkit.ValueCallback;
import org.json.JSONArray;

// Gets an image address from page JavaScript. Suggested name: ImageUrlResult.
public final class M implements ValueCallback {
    public final G3 a;
    public final String b;

    // Constructor: stores the values.
    public M(G3 consumer, String fallbackUrl) {
        this.a = consumer;
        this.b = fallbackUrl;
    }

    // Removes the JSON quotes; gives the result, otherwise the fallback, otherwise null, to the consumer.
    public final void onReceiveValue(Object result) {
        String text = (String) result;
        String text2;
        if (text == null || text.length() < 2 || !text.startsWith("\"") || !text.endsWith("\"")) {
            text2 = null;
        } else {
            try {
                text2 = new JSONArray("[" + text + "]").optString(0, "");
            } catch (Throwable caught) {
                text2 = text.substring(1, text.length() - 1);
            }
        }
        G3 g3 = this.a;
        if (text2 == null || text2.isEmpty()) {
            String text3 = this.b;
            if (text3 == null || text3.isEmpty()) {
                g3.accept(null);
                return;
            }
            g3.accept(text3);
            return;
        }
        g3.accept(text2);
    }
}
