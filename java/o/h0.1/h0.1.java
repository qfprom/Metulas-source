package o;

import android.os.Handler;
import java.util.concurrent.Executor;

// Executor that posts to a Handler. Suggested name: HandlerExecutor.
// The class name is o.h0; the folder has the suffix .1 because Windows ignores the letter case.
public final class h0 implements Executor {
    public final Handler a;

    // Stores the values.
    public h0(Handler handler) {
        this.a = handler;
    }

    // Implements the interface or base class.
    public final void execute(Runnable runnable) {
        this.a.post(runnable);
    }
}
