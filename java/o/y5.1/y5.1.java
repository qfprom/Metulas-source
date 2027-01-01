package o;

import android.graphics.RectF;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

// Selection with the thumbstick: moves from one click area to the next, scrolls lists and moves sliders.
// Sits between the input and J4.O5. Suggested name: StickNavigation.
// J4.e5() is true only with the SteamVR page; those parts are left out.
public final class y5 {
    public int A;                 // number of the last question to the Steam page
    public final J4 a;
    public volatile float[] b;    // left x, left y, right x, right y, buttons, active hand (above 0.5 = right)
    public boolean c;             // something is selected
    public int d;                 // panel of the selection, -1 = none
    public String e;              // id of the selected area
    public float f;               // point inside the selected area
    public float g;
    public RectF h;               // rectangle of the selected area
    public int i;                 // held direction: 0 none, 1 up, 2 down, 3 left, 4 right
    public long j;                // time of the next repeat
    public long k;                // time of the last step
    public long l;                // since when the selected area is missing, 0 = it is there
    public long m;                // time of the last click
    public long n;                // automatic scrolling ends here
    public float o;               // automatic scroll speed
    public int p;                 // direction to go on with after scrolling
    public String q;              // content of the panel before scrolling, see f
    public boolean r;             // button was down
    public boolean s;             // keyboard was open
    public boolean t;             // the last step came from the stick that does not point
    public int u;                 // place the pointer had: panel, x, y, times
    public float v;
    public float w;
    public long x;
    public long y;
    public String z;              // what the centre panel showed

    // Starts without a selection.
    public y5(J4 menu) {
        this.b = new float[6];
        this.d = -1;
        this.q = "";
        this.z = "";
        this.a = menu;
    }

    // Finds the best area in a direction from another one. Cost: 0.25 * sideways distance of the centres
    // + gap + sideways gap * 2.5 (7 for left/right in the same panel) + 400 for another panel.
    // Suggested name: findInDirection.
    public static x5 a(ArrayList areas, x5 from, int direction) {
        x5 best = null;
        float bestCost = Float.MAX_VALUE;
        int count = areas.size();
        for (int n = 0; n < count; n++) {
            x5 area = (x5) areas.get(n);
            boolean samePanel = area.b == from.b;
            if (samePanel && area.a.c.equals(from.a.c)) {
                continue;
            }
            float gap;
            float sideGap;
            float offset;
            if (direction == 3 || direction == 4) {
                gap = direction == 4 ? area.c - from.e : from.c - area.e;
                float distance = direction == 4 ? area.a() - from.a() : from.a() - area.a();
                if (distance < 2.0f || gap < Math.min(area.e - area.c, from.e - from.c) * -0.5f) {
                    continue;
                }
                sideGap = Math.max(0.0f, Math.max(area.d - from.f, from.d - area.f));
                offset = Math.abs(area.b() - from.b());
            } else {
                gap = direction == 2 ? area.d - from.f : from.d - area.f;
                float distance = direction == 2 ? area.b() - from.b() : from.b() - area.b();
                if (distance < 2.0f || gap < Math.min(area.f - area.d, from.f - from.d) * -0.5f) {
                    continue;
                }
                sideGap = Math.max(0.0f, Math.max(area.c - from.e, from.c - area.e));
                offset = Math.abs(area.a() - from.a());
                if (!samePanel && sideGap > 700.0f) {
                    continue;
                }
            }
            // The class o/a, not this method: a.a(p, q, r, s) = p * q + r + s.
            float cost = a.a(offset, 0.25f,
                    sideGap * (direction >= 3 && samePanel ? 7.0f : 2.5f) + Math.max(0.0f, gap),
                    samePanel ? 0.0f : 400.0f);
            if (cost < bestCost) {
                best = area;
                bestCost = cost;
            }
        }
        return best;
    }

    // First selection: top left area of the centre panel (2), below 96 first; else keyboard (3), else others.
    // Suggested name: findFirst.
    public static x5 d(ArrayList areas) {
        x5 best = null;
        float bestCost = Float.MAX_VALUE;
        int count = areas.size();
        for (int n = 0; n < count; n++) {
            x5 area = (x5) areas.get(n);
            float cost = area.b == 2 ? 0.0f : area.b == 3 ? 10000.0f : 100000.0f;
            if (area.b == 2) {
                RectF rect = area.a.b;
                cost += rect.left * 0.4f + ((float) (rect.top < 96.0f ? 3000 : 0) + rect.top);
            } else {
                cost += Math.abs(area.a()) + Math.abs(area.b());
            }
            if (cost < bestCost) {
                best = area;
                bestCost = cost;
            }
        }
        return best;
    }

    // Area nearest to a point of a panel; other panels cost 100000 more. Suggested name: findNearest.
    public static x5 g(ArrayList areas, int panel, float x, float y) {
        x5 best = null;
        float bestCost = Float.MAX_VALUE;
        int count = areas.size();
        for (int n = 0; n < count; n++) {
            x5 area = (x5) areas.get(n);
            float cost = (area.b == panel ? 0.0f : 100000.0f)
                    + (float) Math.hypot((double) (area.a.b.centerX() - x), (double) (area.a.b.centerY() - y));
            if (cost < bestCost) {
                best = area;
                bestCost = cost;
            }
        }
        return best;
    }

    // Selects an area; scrolls for 240 ms if it sticks out of its list by more than 6. Suggested name: select.
    public final void b(x5 area, long now) {
        if (area == null) {
            return;
        }
        if (this.d >= 0) {
            this.a.R4(this.d);
        }
        this.c = true;
        this.d = area.b;
        this.e = area.a.c;
        this.h = new RectF(area.a.b);
        this.f = area.g;
        this.g = area.h;
        this.l = 0L;
        this.a.R4(this.d);
        F4 list = this.a.C3(area.g, area.h, area.b, true);
        if (list == null || area.a.g != null) {
            return;
        }
        if (area.a.b.bottom > list.b.bottom + 6.0f) {
            this.o = -0.6f;
            this.n = now + 240L;
        } else if (area.a.b.top < list.b.top - 6.0f) {
            this.o = 0.6f;
            this.n = now + 240L;
        }
    }

    // Selects an area after a step; scrolls on for 200 ms if it is less than 0.75 as high as the last one
    // (partly hidden). Suggested name: selectAfterStep.
    public final void c(x5 from, x5 to, int direction, long now) {
        b(to, now);
        if (direction <= 2 && to.b == from.b && this.n == 0L
                && to.a.b.height() < from.a.b.height() * 0.75f
                && this.a.C3(to.g, to.h, to.b, true) != null) {
            this.o = direction == 2 ? -0.6f : 0.6f;
            this.n = now + 200L;
        }
    }

    // Finds a visible point of an area that no other area covers, or null. Suggested name: findFreePoint.
    public final float[] e(int panel, F4 area, float width, float height) {
        float[] places = {0.5f, 0.5f, 0.2f, 0.5f, 0.8f, 0.5f, 0.5f, 0.2f, 0.5f, 0.8f};
        for (int n = 0; n < 10; n += 2) {
            float x = area.b.width() * places[n] + area.b.left;
            float y = area.b.height() * places[n + 1] + area.b.top;
            if (x < 0.0f || y < 0.0f || x >= width || y >= height) {
                continue;
            }
            if (this.a.C3(x, y, panel, false) == area) {
                return new float[]{x, y};
            }
        }
        return null;
    }

    // Text that changes when the areas of a panel change or move. Suggested name: panelSignature.
    public final String f(int panel) {
        StringBuilder text = new StringBuilder();
        Iterator areas = this.a.i1[panel].iterator();
        while (areas.hasNext()) {
            F4 area = (F4) areas.next();
            if (area.b != null) {
                text.append(area.c);
                text.append((int) area.b.top);
                text.append(' ');
            }
        }
        return text.toString();
    }

    // Main method: gets the pointer (panel, place, button, scrolling) and passes on either it or the selection
    // to J4.O5. Suggested name: handleInput.
    public final int h(int panel, float px, float py, boolean pressed, float scroll) {
        float[] sticks = this.b;
        long now = SystemClock.uptimeMillis();
        if (!i()) {
            l();
            this.i = 0;
            this.r = false;
            return this.a.O5(panel, px, py, pressed, scroll);
        }
        int hand = sticks[5] > 0.5f ? 1 : 0;
        int buttons = (int) sticks[4];
        boolean click = (buttons & 1) != 0 || ((buttons & 2) != 0 && !this.a.e5());
        // x and y come from the hand that does not point; if its stick rests, from the pointing hand.
        int other = (1 - hand) * 2;
        float x = sticks[other];
        float y = sticks[other + 1];
        float ownX = sticks[hand * 2];
        float ownY = sticks[hand * 2 + 1];
        boolean own = false;
        if (Math.max(Math.abs(x), Math.abs(y)) < 0.3f) {
            own = true;
            if (!this.c && Math.abs(ownY) >= Math.abs(ownX) && (panel >= 0 || !d2.g())) {
                x = 0.0f; // up and down scroll as usual while the pointer is used
                y = 0.0f;
            } else {
                x = ownX;
                y = ownY;
            }
            if (this.c && this.t && Math.abs(ownY) > Math.abs(ownX)) {
                x = 0.0f;
                y = 0.0f;
            }
        }
        if (pressed) {
            l();
            x = 0.0f;
            y = 0.0f;
        }
        // The selection ends when the pointer moves by 170 or stays on another panel for 600 ms.
        if (!this.c) {
            this.u = panel;
            this.v = px;
            this.w = py;
            this.y = now;
            this.x = now;
        } else if (panel >= 0) {
            long since = now - Math.max(this.k, this.y);
            if (since < 250L || this.u < 0) {
                this.u = panel;
                this.v = px;
                this.w = py;
                this.x = now;
            } else if (panel == this.u) {
                float part = Math.min(1.0f, (float) (now - this.x) / 900.0f);
                float moved = (float) Math.hypot((double) (px - this.v), (double) (py - this.w));
                this.v = a.o(px, this.v, part, this.v); // class o/a: (p - q) * r + s
                this.w = a.o(py, this.w, part, this.w);
                this.x = now;
                if (moved >= 170.0f) {
                    l();
                }
            } else if (since >= 600L) {
                l();
            }
        }
        int direction;
        if (Math.max(Math.abs(x), Math.abs(y)) < (this.i != 0 ? 0.35f : 0.6f)) {
            direction = 0;
        } else if (Math.abs(y) > Math.abs(x)) {
            direction = y > 0.0f ? 1 : 2;
        } else {
            direction = x < 0.0f ? 3 : 4;
        }
        if (direction != 0 && (direction != this.i || now >= this.j)) {
            F4 selected = this.c && this.d != 64 ? this.a.f5(this.d, this.e) : null;
            boolean slider = selected != null && selected.g != null && direction >= 3;
            this.t = !own;
            this.j = (long) (direction != this.i ? 360 : slider ? 45 : 130) + now;
            if (slider) {
                float step = direction == 4 ? 0.02f : -0.02f;
                float value = Math.max(0.0f, Math.min(1.0f, (selected.h >= 0.0f ? selected.h : 0.5f) + step));
                selected.h = value;
                selected.g.b(value);
                this.a.R4(selected.a);
            } else {
                k(direction, panel, px, py, now);
            }
        }
        this.i = direction;
        if (!this.c) {
            return this.a.O5(panel, px, py, pressed || click, click ? 0.0f : scroll);
        }
        if (this.d == 64) {
            // LEFT OUT: Steam (64 = selection inside the page; it stays only while J4.e5() is true)
            if (!this.a.e5()) {
                l();
            }
        } else if (this.a.e5()) {
            // LEFT OUT: Steam (d == 2: m(now), else l())
        } else {
            I4 window = this.a.M3[0];
            String content = window.b ? String.valueOf(window.a) + " " + window.j + " " + window.m : "";
            boolean keyboard = this.a.D3;
            boolean changedByClick = !content.equals(this.z) && now - this.m < 1500L;
            boolean keyboardOpened = keyboard && !this.s;
            this.z = content;
            this.s = keyboard;
            if (keyboardOpened) { // go to the middle of the keyboard
                this.e = null;
                this.d = 3;
                this.f = this.a.g5(3) / 2.0f;
                this.g = this.a.d5(3) / 2.0f;
                this.l = 0L;
            } else if (changedByClick && this.d != 3) { // new page: start at its top left
                this.e = null;
                this.d = 2;
                this.f = 0.0f;
                this.g = 110.0f;
                this.l = 0L;
            }
            int pending = this.p;
            if (pending != 0 && this.n != 0L && now > this.n + 60L) {
                this.n = 0L;
                if (f(this.d).equals(this.q)) {
                    k(pending, -1, 0.0f, 0.0f, now); // the list did not move: it is at its end
                } else {
                    this.p = 0;
                    ArrayList areas = j();
                    x5 from = null;
                    int count = areas.size();
                    for (int n = 0; n < count; n++) {
                        x5 area = (x5) areas.get(n);
                        if (area.b == this.d && area.a.c.equals(this.e)) {
                            from = area;
                        }
                    }
                    x5 to = from != null ? a(areas, from, pending) : g(areas, this.d, this.f, this.g);
                    if (to != null && to.b == this.d) {
                        if (from != null) {
                            c(from, to, pending, now);
                        } else {
                            b(to, now);
                        }
                    }
                }
            }
            m(now);
        }
        if (!this.c) {
            return this.a.O5(panel, px, py, pressed, scroll);
        }
        if (click && !this.r) {
            this.m = now;
        }
        this.r = click;
        float selectedScroll;
        if (now < this.n) {
            selectedScroll = this.o;
        } else if (this.t && !click && Math.abs(ownY) > 0.15f && Math.abs(ownY) > Math.abs(ownX)) {
            selectedScroll = ownY;
        } else {
            selectedScroll = 0.0f;
        }
        return this.a.O5(this.d, this.f, this.g, click, selectedScroll);
    }

    // True while the menu is open and may be used this way; not in the avatar editor (D4.p).
    // Suggested name: isUsable.
    public final boolean i() {
        J4 menu = this.a;
        if (!menu.I1 || menu.N1 <= 0.6f || !menu.G1 || menu.z4 || menu.i5.b() || menu.x5) {
            return false;
        }
        I4 window = menu.M3[0];
        return !window.b || window.a != D4.p;
    }

    // Lists all usable areas of the visible panels with their place in one common plane: panel 2 in the middle,
    // 4 and 5 beside it with a gap of 90, 3 (keyboard) and 1 (dock) below and 7 above it with a gap of 60.
    // Panels 1 and 3 count with 0.9 of their size. Suggested name: collectAreas.
    public final ArrayList j() {
        ArrayList out = new ArrayList();
        J4 menu = this.a;
        float centreWidth = menu.g5(2);
        float centreHeight = menu.d5(2);
        int[] panels = new int[8];
        int count = 0;
        if (menu.h5.a() || menu.w4()) { // setup or welcome page: only centre and keyboard
            panels[0] = 2;
            count = 1;
            if (menu.D3 && !menu.h5.a()) {
                panels[1] = 3;
                count = 2;
            }
        } else {
            for (int n = 0; n < 3; n++) {
                if (menu.M3[n].b && menu.M3[n].d > 0.6f) {
                    panels[count++] = J4.L9[n];
                }
            }
            if (!menu.D7()) { // D7 is true only for Steam
                panels[count++] = 1;
                if (menu.D3 && menu.Q1 > 0.6f) {
                    panels[count++] = 3;
                }
            }
            if (menu.i1[7] != null && !menu.i1[7].isEmpty() && (menu.e1 != null || menu.A7 != null)) {
                panels[count++] = 7;
            }
        }
        for (int panel : Arrays.copyOf(panels, count)) {
            float width = menu.g5(panel);
            float height = menu.d5(panel);
            float scale = panel == 1 || panel == 3 ? 0.9f : 1.0f;
            float left = -width / 2.0f * scale;
            float top = -height / 2.0f;
            if (panel == 4) {
                left = -centreWidth / 2.0f - 90.0f - width;
            } else if (panel == 5) {
                left = centreWidth / 2.0f + 90.0f;
            } else if (panel == 3) {
                top = centreHeight / 2.0f + 60.0f;
            } else if (panel == 1) {
                top = centreHeight / 2.0f + 60.0f + (menu.D3 ? menu.d5(3) : 0.0f);
            } else if (panel == 7) {
                top = -centreHeight / 2.0f - 60.0f - height;
            }
            Iterator areas = menu.i1[panel].iterator();
            while (areas.hasNext()) {
                F4 area = (F4) areas.next();
                if (area.j || area.k || area.n || area.l || area.m || area.i != null || area.c == null || area.b == null
                        || (area.e == null && area.g == null && area.f == null)) {
                    continue;
                }
                RectF rect = area.b;
                if (rect.height() * rect.width() > width * height * 0.6f
                        || rect.right <= 0.0f || rect.left >= width || rect.bottom <= 0.0f || rect.top >= height) {
                    continue;
                }
                float[] point = e(panel, area, width, height);
                if (point == null) {
                    continue;
                }
                x5 item = new x5();
                item.a = area;
                item.b = panel;
                item.g = point[0];
                item.h = point[1];
                item.c = rect.left * scale + left;
                item.e = rect.right * scale + left;
                item.d = rect.top * scale + top;
                item.f = rect.bottom * scale + top;
                out.add(item);
            }
        }
        return out;
    }

    // One step in a direction. The first step only selects the area under the pointer or the first one.
    // At the end of a list it scrolls for 220 ms and goes on later (p). Suggested name: step.
    public final void k(int direction, int panel, float px, float py, long now) {
        this.k = now;
        J4 menu = this.a;
        if (menu.e5()) {
            // LEFT OUT: Steam (sends the areas of panel 2 to the page with __room.nav(...), the answer comes through w5)
            return;
        }
        ArrayList areas = j();
        if (areas.isEmpty()) {
            return;
        }
        int count = areas.size();
        if (!this.c) {
            F4 pointed = panel >= 0 && panel < menu.i1.length ? menu.C3(px, py, panel, false) : null;
            x5 first = null;
            if (pointed != null) {
                for (int n = 0; n < count; n++) {
                    x5 area = (x5) areas.get(n);
                    if (area.a == pointed) {
                        first = area;
                    }
                }
            }
            b(first != null ? first : d(areas), now);
            return;
        }
        x5 from = null;
        for (int n = 0; n < count; n++) {
            x5 area = (x5) areas.get(n);
            if (area.b == this.d && area.a.c.equals(this.e)) {
                from = area;
            }
        }
        if (from == null) {
            b(g(areas, this.d, this.f, this.g), now);
            return;
        }
        x5 to = a(areas, from, direction);
        F4 list = direction <= 2 ? menu.C3(from.g, from.h, from.b, true) : null;
        boolean leavesList = list != null
                && (to == null || to.b != from.b || menu.C3(to.g, to.h, to.b, true) != list);
        if (leavesList && this.p != direction) {
            this.q = f(from.b);
            this.p = direction;
            this.o = direction == 2 ? -1.0f : 1.0f;
            this.n = 220L + now;
            return;
        }
        if (to != null) {
            c(from, to, direction, now);
            this.p = 0;
        }
    }

    // Ends the selection. Suggested name: clearSelection.
    public final void l() {
        if (!this.c) {
            return;
        }
        this.c = false;
        this.a.R4(this.d);
        this.d = -1;
        this.e = null;
        this.h = null;
        this.n = 0L;
        // LEFT OUT: Steam (if J4.d0 is there: script "window.__room&&__room.navEnd&&__room.navEnd()")
    }

    // Keeps the selection on its area when the page changes. If the area is gone for 220 ms it takes the nearest
    // one, after 1500 ms without any area it ends the selection. Suggested name: refreshSelection.
    public final void m(long now) {
        F4 area = this.e == null ? null : this.a.f5(this.d, this.e);
        if (area != null && area.b != null) {
            this.l = 0L;
            if (this.h == null || !this.h.equals(area.b)) {
                this.h = new RectF(area.b);
                float[] point = e(this.d, area, this.a.g5(this.d), this.a.d5(this.d));
                if (point != null) {
                    this.f = point[0];
                    this.g = point[1];
                }
                this.a.R4(this.d);
            }
            return;
        }
        if (this.l == 0L) {
            this.l = now;
            return;
        }
        if (now - this.l < 220L || this.r) {
            return;
        }
        ArrayList areas = j();
        x5 next = null;
        if (!areas.isEmpty()) {
            next = this.e == null && this.d == 2 && this.g == 110.0f ? d(areas) : g(areas, this.d, this.f, this.g);
        }
        if (next != null) {
            b(next, now);
        } else if (now - this.l > 1500L) {
            l();
        }
    }
}
