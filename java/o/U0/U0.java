package o;

import java.io.IOException;

/** Thrown by Y0.h when a download was cancelled. Suggested name: DownloadCancelledException. */
public final class U0 extends IOException {
    // Sets the fixed message "Cancelled".
    public U0() {
        super("Cancelled");
    }
}
