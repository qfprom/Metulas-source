package o;

import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicInteger;

// Shared lambda class: 0 = fetch art for one app, 1 = browser call, 2 = save the encrypted account backup. Suggested name: MultiArgAction.
// The class name is o.o; the folder has the suffix .1 because Windows ignores the letter case.
public final class o implements Runnable {
    public final int a;
    public final Object b;
    public final Object c;
    public final Object d;
    public final Serializable e;
    public final Object f;

    // Stores the values.
    public o(Object obj, Object obj2, Object obj3, Serializable serializable, Object obj4, int n) {
        this.a = n;
        this.b = obj;
        this.c = obj2;
        this.d = obj3;
        this.e = serializable;
        this.f = obj4;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                t ot = (t) this.b;
                s app = (s) this.c;
                File file = (File) this.d;
                AtomicInteger atomicInteger = (AtomicInteger) this.e;
                AtomicInteger atomicInteger2 = (AtomicInteger) this.f;
                ot.getClass();
                try {
                    int n = t.g(app, file);
                    if (n == 0) {
                        r or = ot.a;
                        synchronized (or) {
                            String[] strs = t.n;
                            for (int i = 0; i < 3; i++) {
                                String str = strs[i];
                                ot.a.remove(app.a + str);
                            }
                        }
                        ot.h.run();
                    } else if (n == 1) {
                        try {
                            new FileOutputStream(new File(file, app.a + ".none")).close();
                        } catch (Exception ignored) {
                        }
                    } else {
                        atomicInteger.incrementAndGet();
                    }
                } catch (Throwable ignored) {
                    atomicInteger.incrementAndGet();
                }
                if (atomicInteger2.decrementAndGet() != 0) {
                    return;
                }
                ot.e = false;
                if (atomicInteger.get() <= 0 || ot.d.incrementAndGet() > 8) {
                    return;
                }
                new Handler(Looper.getMainLooper()).postDelayed(new m(ot, 1), (long) ot.d.get() * 15000L);
                return;
            }
            case 1: {
                ((f0) this.b).e((String) this.c, (String) this.d, (String) this.e, (String) this.f);
                return;
            }
            default: {
                T4 social = (T4) this.b;
                String str2 = (String) this.c;
                String str3 = (String) this.d;
                String str4 = (String) this.e;
                S4 oS4 = (S4) this.f;
                social.getClass();
                try {
                    byte[] bytes = new byte[16];
                    new SecureRandom().nextBytes(bytes);
                    byte[] bytes2 = T4.m(str2, str3, bytes);
                    social.p = bytes2;
                    social.v0(bytes2, bytes);
                    social.S(str4, bytes2, bytes);
                    if (oS4 == null) {
                        return;
                    }
                    oS4.a("Password saved \u2014 encrypted backup active", true);
                    return;
                } catch (Throwable ignored) {
                    if (oS4 == null) {
                        return;
                    }
                    oS4.a("Couldn't encrypt backup", false);
                    return;
                }
            }
        }
    }
}
