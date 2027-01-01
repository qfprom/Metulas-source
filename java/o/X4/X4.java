package o;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Steam Community data for one store title, filled by o.b5 and shown by J4.X2 and J4.M2. Suggested name: SteamTitleInfo.
// a = searched title, b = loading, c = Steam app id, d = Steam name, e = players in game, f = review summary,
// g = number of reviews, h = news, i = reviews, j = workshop items.
public final class X4 {
    public final String a;
    public volatile boolean b;
    public volatile int c;
    public volatile String d;
    public volatile int e;
    public volatile String f;
    public volatile int g;
    public final List h;
    public final List i;
    public final List j;

    // Stores the values.
    public X4(String str) {
        this.b = true;
        this.c = 0;
        this.d = "";
        this.e = -1;
        this.f = "";
        this.g = 0;
        this.h = Collections.synchronizedList(new ArrayList());
        this.i = Collections.synchronizedList(new ArrayList());
        this.j = Collections.synchronizedList(new ArrayList());
        this.a = str;
    }
}
