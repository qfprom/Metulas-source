package o;

import java.io.IOException;
import java.net.HttpURLConnection;

/** Opens a download. Suggested name: DownloadSource. */
public interface W0 {
    // Connection that starts at the given byte. Suggested name: open.
    HttpURLConnection b(long from) throws IOException;
}
