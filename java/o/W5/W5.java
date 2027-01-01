package o;

import android.hardware.HardwareBuffer;
import java.util.function.Consumer;

// Decompiled from o/W5. Names are the obfuscated ones.
// Closes hardware buffers.
public final class W5 implements Consumer {

    // Closes the object if it is a HardwareBuffer.
    public final void accept(Object object) {
        if ((object instanceof HardwareBuffer)) {
            ((HardwareBuffer)object).close();
        }
    }
}
