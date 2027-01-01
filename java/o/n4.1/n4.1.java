package o;

import android.os.Parcel;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/** Lambda around one text: a download address (b) or a text for a Parcel (a). Suggested name: TextSource. */
public final class n4 implements W0, T5 {
    public final String a;

    // Keeps the text.
    public n4(String text) {
        this.a = text;
    }

    // Writes the text. Suggested name: write.
    @Override
    public void a(Parcel parcel) {
        parcel.writeString(this.a);
    }

    // Prepares the download, continuing at the given byte when it is above 0. Suggested name: open.
    @Override
    public HttpURLConnection b(long from) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(this.a).openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("User-Agent", "Metulas-Updater");
        connection.setRequestProperty("Accept-Encoding", "identity");
        if (from > 0L) {
            connection.setRequestProperty("Range", "bytes=" + from + "-");
        }
        return connection;
    }
}
