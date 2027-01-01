package o;

import java.util.function.BiConsumer;

// Passes two values from a callback to the main thread. Suggested name: PostToMainConsumer.
public final class V2 implements BiConsumer {
    public final J4 a;

    // Stores the values.
    public V2(J4 shell) {
        this.a = shell;
    }

    // Implements the interface or base class.
    public final void accept(Object first, Object second) {
        this.a.getClass();
        this.a.P5(new b2(5, (String) first, this.a));
    }
}
