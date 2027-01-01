package o;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import org.json.JSONArray;

/**
 * Loads one more page of the store lists. Suggested name: StorePageTask. a=job (0 itch.io, other SideQuest), b=store client, c=page or skip value.
 * Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class B5 implements Runnable {
    public final int a;
    public final I5 b;
    public final int c;

    // Stores the captured values.
    public B5(I5 store, int page, int job) {
        this.a = job;
        this.b = store;
        this.c = page;
    }

    // Job 0 reads three itch.io feeds, the other job reads two SideQuest lists; new items go into the list and the callback runs. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                I5 store = this.b;
                int page = this.c;
                store.getClass();
                LinkedHashMap byId = new LinkedHashMap();
                Iterator oldItems = store.n.iterator();
                while (oldItems.hasNext()) {
                    H5 item = (H5) oldItems.next();
                    byId.put(item.a, item);
                }
                int oldCount = byId.size();
                String[] urls = new String[]{a.f("https://itch.io/games/platform-android/tag-oculus-quest.xml?page=", page), a.f("https://itch.io/games/platform-android/tag-virtual-reality.xml?page=", page), a.f("https://itch.io/games/platform-web/tag-vr.xml?page=", page)};
                for (int n = 0; n < 3; n++) {
                    String body = I5.o(urls[n]);
                    if (body != null && !body.isEmpty()) {
                        try {
                            I5.x(body, byId);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (byId.size() > oldCount) {
                    store.n = new ArrayList(byId.values());
                    Iterator allItems = store.n.iterator();
                    while (allItems.hasNext()) {
                        H5 item2 = (H5) allItems.next();
                        store.i.put(item2.a, item2);
                        if (item2.E == null) {
                            store.A(item2);
                        }
                    }
                } else {
                    store.v = false;
                }
                store.t = false;
                store.c.run();
                return;
            }
            default: {
                I5 store2 = this.b;
                int skip = this.c;
                store2.getClass();
                LinkedHashMap byId2 = new LinkedHashMap();
                Iterator oldItems2 = store2.m.iterator();
                while (oldItems2.hasNext()) {
                    H5 item3 = (H5) oldItems2.next();
                    byId2.put(item3.a, item3);
                }
                int oldCount2 = byId2.size();
                String[] urls2 = new String[]{a.g("https://api.sidequestvr.com/v2/apps?limit=36&skip=", skip, "&has_apk=true&sortOn=downloads&descending=true"), a.g("https://api.sidequestvr.com/v2/apps?limit=24&skip=", skip, "&has_apk=true&sortOn=hot_sort_rating&descending=true")};
                for (int m = 0; m < 2; m++) {
                    String body2 = I5.o(urls2[m]);
                    if (body2 != null && body2.startsWith("[")) {
                        try {
                            JSONArray array = new JSONArray(body2);
                            for (int k = 0; k < array.length(); k++) {
                                H5 parsed = I5.z(array.optJSONObject(k), "Games");
                                if (parsed != null && !byId2.containsKey(parsed.a)) {
                                    byId2.put(parsed.a, parsed);
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (byId2.size() > oldCount2) {
                    store2.m = new ArrayList(byId2.values());
                    Iterator allItems2 = store2.m.iterator();
                    while (allItems2.hasNext()) {
                        H5 item4 = (H5) allItems2.next();
                        store2.i.put(item4.a, item4);
                        if (item4.E == null) {
                            store2.A(item4);
                        }
                    }
                } else {
                    store2.u = false;
                }
                store2.s = false;
                store2.c.run();
                return;
            }
        }
    }
}
