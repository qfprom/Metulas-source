package o;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import org.json.JSONArray;

/** Search in the stores, on its own thread. a = case (0 SideQuest, 1 itch.io), b = I5, c = search text. */
public final class C5 implements Runnable {
    public final int a;
    public final I5 b;
    public final String c;

    public C5(I5 store, String query, int which) {
        this.a = which;
        this.b = store;
        this.c = query;
    }

    // Runs the search.
    @Override
    public final void run() {
        if (this.a == 0) {
            this.searchSideQuest();
        } else {
            this.searchItch();
        }
    }

    // Case 0: at most 45 SideQuest apps, most downloads first. Results count only while c is still the text in
    // I5.A. Keeps picture and details of known items. (Not a separate method in the original.)
    private void searchSideQuest() {
        I5 store = this.b;
        try {
            String encoded = URLEncoder.encode(this.c, "UTF-8").replace("+", "%20");
            String text = I5.o("https://api.sidequestvr.com/v2/apps?limit=45&sortOn=downloads&descending=true&search="
                    + encoded);
            ArrayList results = new ArrayList();
            if (text != null && text.startsWith("[")) {
                JSONArray array = new JSONArray(text);
                HashSet seen = new HashSet();
                for (int index = 0; index < array.length() && results.size() < 45; index++) {
                    H5 item = I5.z(array.optJSONObject(index), null);
                    if (item == null || !seen.add(item.a)) {
                        continue;
                    }
                    H5 known = (H5) store.i.get(item.a);
                    if (known != null) {
                        if (known.E != null) {
                            item.E = known.E;
                        }
                        if (known.x) {
                            item.l = known.l;
                            item.c = known.c;
                            item.f = known.f;
                            item.x = true;
                        }
                    }
                    store.i.put(item.a, item);
                    results.add(item);
                    store.A(item);
                }
            }
            if (this.c.equals(store.A)) {
                store.o = results;
                store.y = false;
                store.c.run();
            }
        } catch (Throwable error) {
            if (this.c.equals(store.A)) {
                store.y = false;
                store.c.run();
            }
        }
    }

    // Case 1: itch.io, two result pages until 24 games are found. Results count only while c is still the text in
    // I5.B. (Not a separate method in the original.)
    private void searchItch() {
        I5 store = this.b;
        try {
            String encoded = URLEncoder.encode(this.c, "UTF-8");
            String[] addresses = {
                "https://itch.io/search?q=" + encoded + "&classification=game",
                "https://itch.io/games/platform-android?q=" + encoded
            };
            LinkedHashMap found = new LinkedHashMap();
            for (int index = 0; index < 2; index++) {
                String page = I5.o(addresses[index]);
                if (page != null && !page.isEmpty()) {
                    I5.y(page, found);
                }
                if (found.size() >= 24) {
                    break;
                }
            }
            ArrayList results = new ArrayList(found.values());
            for (Object entry : results) {
                H5 item = (H5) entry;
                H5 known = (H5) store.i.get(item.a);
                if (known != null && known.E != null) {
                    item.E = known.E;
                }
                store.i.put(item.a, item);
                store.A(item);
            }
            if (this.c.equals(store.B)) {
                store.p = results;
                store.z = false;
                store.c.run();
            }
        } catch (Throwable error) {
            if (this.c.equals(store.B)) {
                store.z = false;
                store.c.run();
            }
        }
    }
}
