// FRAGMENT
// Opens a page (enum D4) in a window: picks the slot, sets its size, plays the sound and redraws.
// Window width: v57 1624 (1352 for D4.b, 540 for D4.r), v44/v50 1536, v17 1536 too, v1 1480. Height: v57 1040, v1 860, all others 960.
// Suggested name: openPage
public final void p5(D4 page) {
    if (page == D4.g) {
        z5();
    } else if (!w4() || page == D4.h) {
        if (x4() && I1) {
            // LEFT OUT: Steam (opens a route of the Steam web page for page a, b, d, i, j or k and returns)
        }
        E5.remove(page);
        g8();
        if (D7() && I1) {
            // LEFT OUT: Steam (D7 is only true there; sends window.__selectTab with tab 101 to 105 to the 3D room d0)
        }
        int slot = E3(page);
        if (slot < 0) {
            I4 mainWindow = M3[0];
            boolean settingsOpen = mainWindow.b && mainWindow.a == D4.g && page != D4.p && page != D4.h;
            boolean sameWindow;
            if (!z4() && !q4() && !x4()) {
                if (settingsOpen) {
                    slot = L5();
                    m6(slot);
                    I4 newWindow = new I4();
                    M3[slot] = newWindow;
                    newWindow.a = page;
                    newWindow.b = true;
                    newWindow.i = F1;
                    newWindow.d = 0.0f;
                    newWindow.j = -1;
                    newWindow.m = -1;
                    int newWidth;
                    if (C4()) {
                        newWidth = page == D4.b ? 1352 : page == D4.r ? 540 : 1624;
                    } else {
                        newWidth = 1536;
                    }
                    newWindow.n = newWidth;
                    newWindow.o = C4() ? 1040 : 960;
                    sameWindow = false;
                } else {
                    if (M3[0].b) {
                        c5(L5());
                    }
                    I4 firstWindow = M3[0];
                    firstWindow.a = page;
                    firstWindow.b = true;
                    firstWindow.i = F1;
                    firstWindow.d = 0.0f;
                    firstWindow.j = -1;
                    firstWindow.m = -1;
                    int firstWidth;
                    if (C4()) {
                        firstWidth = page == D4.b ? 1352 : page == D4.r ? 540 : 1624;
                    } else {
                        firstWidth = 1536;
                    }
                    firstWindow.n = firstWidth;
                    firstWindow.o = C4() ? 1040 : 960;
                    sameWindow = false;
                    slot = 0;
                }
            } else {
                for (int sideIndex = 1; sideIndex < 3; sideIndex++) {
                    I4 sideWindow = M3[sideIndex];
                    if (sideWindow.b && sideWindow.a != D4.s) {
                        m6(sideIndex);
                        M3[sideIndex] = new I4();
                        R4(L9[sideIndex]);
                    }
                }
                if (!x4()) {
                    I4 oldWindow = M3[0];
                    if (oldWindow.b && oldWindow.a == D4.l && page != D4.l && f9 != null) {
                        z4 = false;
                        f9.p();
                        f9 = null;
                    }
                }
                I4 window = M3[0];
                sameWindow = window.b && (x4() || q4());
                window.a = page;
                window.b = true;
                window.i = F1;
                if (!sameWindow) {
                    window.d = 0.0f;
                }
                window.j = -1;
                window.m = -1;
                window.n = x4() ? 1660 : 1480;
                window.o = 860;
                if (x4()) {
                    // LEFT OUT: Steam (resets a0)
                } else if (sameWindow) {
                    H2 = 0.0f;
                }
                slot = 0;
            }
            if (C4()) {
                Y0.f(0.9f, page == D4.b ? "qam_appear.ogg" : "ui_appear2", true);
            } else if (u4()) {
                // LEFT OUT: Rift
            } else if (x4() && !sameWindow) {
                // LEFT OUT: Steam
            }
        }
        u0(slot);
        if (page == D4.b) {
            v0 connections = W3;
            if (connections != null) {
                connections.c();
                V4();
            }
        }
        for (int windowIndex = 0; windowIndex < 3; windowIndex++) {
            I4 anyWindow = M3[windowIndex];
            if (anyWindow.b || anyWindow.d > 0.01f) {
                R4(L9[windowIndex]);
            }
        }
        R4(1);
    }
}
