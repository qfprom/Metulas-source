package o;

/** A friend. Suggested name: Friend. */
public final class R4 {
    public String a;            // id; "pending:..." for a request
    public String b;            // name
    public String c;            // address in the local network
    public String d;            // what the friend is doing
    public volatile String e;
    public int f;
    public long g;              // last seen
    public long h;              // last seen in the local network
    public boolean i;
    public boolean j;
    public boolean k;

    // Start values.
    public R4() {
        this.d = "In Home";
        this.e = "";
    }

    // Reachable in the local network: seen there in the last 20 seconds. Suggested name: isNearby.
    public final boolean a() {
        return this.c != null && !this.c.isEmpty() && this.h > 0L
            && System.currentTimeMillis() - this.h < 20000L;
    }

    // Online: seen in the last 75 seconds. Suggested name: isOnline.
    public final boolean b() {
        return this.g > 0L && System.currentTimeMillis() - this.g < 75000L;
    }

    // Only a request so far. Suggested name: isPending.
    public final boolean c() {
        return this.a != null && this.a.startsWith("pending:");
    }
}
