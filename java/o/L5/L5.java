package o;

import android.os.IBinder;
import com.stormwiwormpi.metulas.WindowLink;
import com.stormwiwormpi.metulas.WindowServer;
import java.util.Iterator;

/** The other side of the window link has ended. Suggested name: LinkEnded. */
public final class L5 implements IBinder.DeathRecipient {
    public final int a;
    public final IBinder b;

    // Keeps the link and the case number.
    public L5(IBinder link, int which) {
        this.a = which;
        this.b = link;
    }

    // 0 in the app: forgets the server; other in the server: closes all windows (b) and cleans up (n).
    @Override
    public final void binderDied() {
        switch (this.a) {
            case 0:
                if (WindowLink.a == this.b) {
                    WindowLink.a = null;
                }
                if (WindowLink.d != null) {
                    WindowLink.d.run();
                }
                return;
            default: {
                WindowServer server = (WindowServer) this.b;
                Iterator windows = server.c.keySet().iterator();
                while (windows.hasNext()) {
                    server.b(((Integer) windows.next()).intValue());
                }
                server.y = 0L;
                server.n();
            }
        }
    }
}
