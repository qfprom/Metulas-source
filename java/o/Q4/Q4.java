package o;

// Decompiled from o/Q4. Names are the obfuscated ones.
// One chat message.
public final class Q4 {
    public final String a; // id
    public final boolean b; // sent by this user
    public final String c; // text
    public final long d; // time
    public volatile String e; // reaction
    public volatile boolean f; // unsent

    // Creates a message; without an id it becomes "m_" + time.
    public Q4(String id, boolean mine, String text, long time, String reaction, boolean unsent) {
        if (id == null || id.isEmpty()) {
            id = ("m_" + time);
        }
        this.a = id;
        this.b = mine;
        this.c = text;
        this.d = time;
        if (reaction == null) {
            reaction = "";
        }
        this.e = reaction;
        this.f = unsent;
    }
}
