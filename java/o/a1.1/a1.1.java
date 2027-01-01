package o;

import android.content.Intent;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Invocation handler in front of a system service for the windows of other apps. Suggested name: IntentSenderHook. a=package name of the host, b=real
 * service.
 */
public final class a1 implements InvocationHandler {
    public final String a;
    public final Object b;

    // Stores the captured values.
    public a1(String hostPackage, Object target) {
        this.a = hostPackage;
        this.b = target;
    }

    // For getIntentSender calls it replaces the guest package name and rewrites the intents, then calls the real service. Suggested name: invoke.
    public final Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Object target = this.b;
        d1 guest = f1.d;
        if (guest != null && args != null && method.getName().startsWith("getIntentSender")) {
            for (int n = 0; n < args.length; n++) {
                if (guest.c.equals(args[n])) {
                    args[n] = this.a;
                } else {
                    Object arg = args[n];
                    if (arg instanceof Intent[]) {
                        Intent[] intents = (Intent[]) ((Intent[]) arg).clone();
                        for (int k = 0; k < intents.length; k++) {
                            intents[k] = f1.p(intents[k]);
                        }
                        args[n] = intents;
                    }
                }
            }
        }
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }
}
