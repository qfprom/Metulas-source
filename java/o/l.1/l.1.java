package o;

import java.util.function.Supplier;

// Supplier of a new int[1] (used for thread-local values).
// The class name is o.l; the folder has the suffix .1 because Windows ignores the letter case.
public final class l implements Supplier {

    // Implements the interface or base class.
    public final Object get() {
        return new int[1];
    }
}
