package o;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import org.json.JSONArray;

// Collected lambdas of the store o.I5.
public final class Z3 implements Runnable {
    public final int a; // synthetic: which lambda
    public final I5 b;  // synthetic

    public Z3(I5 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        I5 store = this.b;
        switch (this.a) {
            case 0: // end of the three thread pools
                J4.b6(store.f);
                J4.b6(store.g);
                J4.b6(store.h);
                return;
            case 1: { // loads the catalogue from SideQuest, each list on its own thread, then saves catalog.json
                String[] urls = {
                    "https://api.sidequestvr.com/v2/apps?limit=32&has_apk=true&sortOn=hot_sort_rating&descending=true",
                    "https://api.sidequestvr.com/v2/apps?limit=32&has_apk=true&sortOn=downloads&descending=true",
                    "https://api.sidequestvr.com/v2/apps?limit=16&has_apk=true&sortOn=downloads&descending=true&search=launcher",
                    "https://api.sidequestvr.com/v2/apps?limit=16&has_apk=true&sortOn=downloads&descending=true&search=tool",
                    "https://api.sidequestvr.com/v2/apps?limit=16&has_apk=true&sortOn=downloads&descending=true&search=video",
                    "https://api.sidequestvr.com/v2/apps?limit=16&has_apk=true&sortOn=downloads&descending=true&search=music",
                    "https://api.sidequestvr.com/v2/apps?limit=32&has_apk=true&sortOn=downloads&descending=true&search=custom+home",
                    "https://api.sidequestvr.com/v2/apps?limit=24&has_apk=true&sortOn=downloads&descending=true&search=home+environment",
                };
                List old = store.m;
                ArrayList results = new ArrayList();
                for (int n = 0; n < 8; n++) {
                    results.add(null);
                }
                Thread[] threads = new Thread[8];
                for (int n = 0; n < 8; n++) {
                    String category;
                    if (n == 2 || n == 3) {
                        category = "Apps";
                    } else if (n == 4 || n == 5) {
                        category = "Entertainment";
                    } else if (n == 6 || n == 7) {
                        category = "Homes";
                    } else {
                        category = "Games";
                    }
                    Thread thread = new Thread(new D5(store, urls, n, category, results, old), o.a.f("metulas-sq-", n));
                    threads[n] = thread;
                    thread.start();
                }
                for (int n = 0; n < 8; n++) {
                    try {
                        threads[n].join();
                    } catch (InterruptedException ignored) {
                    }
                }
                synchronized (results) {
                    List all = store.v(results, Collections.EMPTY_LIST); // method v
                    if (!all.isEmpty()) {
                        store.m = all;
                    }
                }
                if (!store.m.isEmpty()) {
                    synchronized (store) {
                        try {
                            JSONArray list = new JSONArray();
                            for (Object item : store.m) {
                                list.put(I5.G((H5) item));
                            }
                            try (FileOutputStream out = new FileOutputStream(new File(store.d, "catalog.json"))) {
                                out.write(list.toString().getBytes(StandardCharsets.UTF_8));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    store.D();
                }
                store.q = false;
                store.c.run();
                return;
            }
            default: { // loads the itch.io lists one after the other and shows each result at once
                store.getClass();
                LinkedHashMap found = new LinkedHashMap();
                String[] urls = {
                    "https://itch.io/games/platform-android/tag-oculus-quest.xml",
                    "https://itch.io/games/platform-android/tag-virtual-reality.xml",
                    "https://itch.io/games/platform-web/tag-vr.xml",
                };
                for (int n = 0; n < 3; n++) {
                    String text = I5.o(urls[n]);
                    if (text == null || text.isEmpty()) {
                        continue;
                    }
                    int before = found.size();
                    try {
                        I5.x(text, found);
                    } catch (Throwable ignored) {
                    }
                    if (found.size() == before) {
                        continue;
                    }
                    store.n = new ArrayList(found.values());
                    for (Object item : store.n) {
                        H5 app = (H5) item;
                        store.i.put(app.a, app);
                        store.A(app);
                    }
                    store.c.run();
                }
                store.r = false;
                store.x = 1;
                store.v = true; // field v
                store.c.run();
                return;
            }
        }
    }
}
