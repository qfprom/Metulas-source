package o;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;

// Reads one page of the game list (SideQuest or itch) and merges it. Suggested name: LoadListPage.
public final class D5 implements Runnable {
    public final I5 a;
    public final String[] b;
    public final int c;
    public final String d;
    public final ArrayList e;
    public final List f;

    // Constructor: stores the values.
    public D5(I5 store, String[] urls, int index, String source, ArrayList pages, List list) {
        this.a = store;
        this.b = urls;
        this.c = index;
        this.d = source;
        this.e = pages;
        this.f = list;
    }

    // Downloads the JSON array, parses the games, stores the page under a lock and loads the pictures.
    public final void run() {
        I5 i5 = this.a;
        String[] texts = this.b;
        int n = this.c;
        String text = this.d;
        ArrayList arrayList = this.e;
        List list = this.f;
        i5.getClass();
        String text2 = I5.o(texts[n]);
        if (text2 == null || !text2.startsWith("[")) {
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        try {
            JSONArray jSONArray = new JSONArray(text2);
            for (int i = 0; i < jSONArray.length(); i++) {
                H5 h5 = I5.z(jSONArray.optJSONObject(i), text);
                if (h5 != null) {
                    arrayList2.add(h5);
                }
            }
        } catch (Throwable caught) {
        }
        synchronized (arrayList) {
            arrayList.set(n, arrayList2);
            i5.m = i5.v(arrayList, list);
        }
        int size = arrayList2.size();
        int n2 = 0;
        while (n2 < size) {
            Object object = arrayList2.get(n2);
            n2++;
            H5 h52 = (H5) object;
            i5.A((H5) i5.i.getOrDefault(h52.a, h52));
        }
        i5.c.run();
    }
}
