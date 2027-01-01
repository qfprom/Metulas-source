package o;

/**
 * Repeats a party message until it is answered. Suggested name: RepeatSend. a=kind, b=party client, c=expected id, d=target, e=topic, f=message.
 */
public final class N4 implements Runnable {
    public final int a;
    public final T4 b;
    public final String c;
    public final R4 d;
    public final String e;
    public final String f;

    // Stores the captured values.
    public N4(T4 party, String id, R4 target, String type, String message, int kind) {
        this.a = kind;
        this.b = party;
        this.c = id;
        this.d = target;
        this.e = type;
        this.f = message;
    }

    // Sends again every 3 s: kind 0 up to 6 times while the room is the same, other up to 15 times while the call rings. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                T4 party = this.b;
                String id = this.c;
                R4 target = this.d;
                String type = this.e;
                String message = this.f;
                for (int n = 0; n < 6; n++) {
                    if (!party.L) {
                        return;
                    }
                    if (!party.M) {
                        return;
                    }
                    if (!id.equals(party.I0)) {
                        return;
                    }
                    try {
                        Thread.sleep(3000L);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                    party.n0(target, type, message);
                }
                party.getClass();
                return;
            }
            default: {
                T4 party2 = this.b;
                String id2 = this.c;
                R4 target2 = this.d;
                String type2 = this.e;
                String message2 = this.f;
                for (int m = 0; m < 15; m++) {
                    if (!party2.L) {
                        return;
                    }
                    try {
                        Thread.sleep(3000L);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                    if (party2.w) {
                        return;
                    }
                    if (party2.r == null) {
                        return;
                    }
                    if (!party2.r.equals(id2)) {
                        return;
                    }
                    party2.n0(target2, type2, message2);
                }
                party2.getClass();
                return;
            }
        }
    }
}
