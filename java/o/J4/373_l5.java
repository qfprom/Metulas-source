// FRAGMENT
// Activity resumed. Restores the menu after a game, resets the start state, wakes the menu thread, browser, party and battery watcher.
// Suggested name: onResume
public final void l5() {
    int i = 0;
    if (this.X0 instanceof MainActivity) {
        v5 web = this.d0;
        if (web != null) {
            if (web.j()) {
                web.f(null);
            }
            web.a.runOnUiThread(new m5(web, 0));
        }
    }
    long now = SystemClock.uptimeMillis();
    if (this.e5 && now - this.H4 < 120L && this.Z3 == null) {
        return;
    }
    this.H4 = now;
    Activity activity = this.X0;
    if (NotifListener.a == null && NotifListener.a(activity)) {
        try {
            NotificationListenerService.requestRebind(new ComponentName(activity, NotifListener.class));
        } catch (Throwable error) {
            // ignored
        }
    }
    int[] delays = new int[]{1200, 6000};
    for (int k = 0; k < 2; k++) {
        this.b3.postDelayed(new c3(this, 14), (long) delays[k]);
    }
    if (WindowLink.f()) {
        Handler handler = this.b3;
        m3 ringTask = this.J4;
        handler.removeCallbacks(ringTask);
        handler.postDelayed(ringTask, (long) 3000);
    } else {
        (new Thread(new Z1(2), "metulas-ring")).start();
    }
    String gamePackage = this.Z3;
    if (gamePackage == null) {
        Intent intent = this.X0.getIntent();
        if (intent != null) {
            gamePackage = intent.getStringExtra("metulas_in_game");
            if (gamePackage != null && !gamePackage.isEmpty()) {
                this.Z3 = gamePackage;
                intent.removeExtra("metulas_in_game");
            }
        }
    }
    boolean fromGame = gamePackage != null || (new File(this.X0.getFilesDir(), "in_game")).exists();
    boolean wasLaunching = this.j3 && this.k3 != null;
    if (!fromGame) {
        AppCloserService.a(null, false);
    }
    if (!this.b5 && !this.f5) {
        this.Q4();
    }
    this.Y3 = true;
    this.e5 = true;
    this.j3 = false;
    this.j6 = false;
    this.i6 = false;
    boolean inGame;
    if (!fromGame && wasLaunching && this.G1) {
        inGame = fromGame;
        this.e8(900L, 280L);
    } else {
        inGame = fromGame;
        if (inGame) {
            this.e6 = 0L;
        } else {
            boolean justReturned = SystemClock.uptimeMillis() - this.Y2 < 3000L || SystemClock.uptimeMillis() - this.f3 < 3000L;
            if (this.G1) {
                this.e6 = 0L;
                this.i6 = false;
                this.P1 = 1.0f;
                if (!justReturned) {
                    if (!this.I1) {
                        this.I1 = true;
                        this.N1 = 1.0f;
                    }
                    this.J1 = true;
                }
                this.I4 = true;
                if (this.R4 != null && this.R4.length >= 36) {
                    float[] frameValues = (float[]) this.R4.clone();
                    frameValues[0] = 1.0f;
                    frameValues[34] = 0.0f;
                    this.R4 = frameValues;
                }
            }
        }
    }
    if (System.currentTimeMillis() - J4.ba > 2500L) {
        J4.aa = 0L;
    }
    if (inGame && this.R4 != null && this.R4.length >= 36) {
        float[] frameValues2 = (float[]) this.R4.clone();
        frameValues2[0] = 1.0f;
        this.y6 = null;
        z5.b += 1;
        if (z5.a != 0) {
            z5.a = 0;
            MainActivity.nativeStill(null, 0, 0, null, 0, 0);
        }
        frameValues2[1] = !this.L1 || z5.M(this.X0) ? 1.0f : 2.0f;
        frameValues2[3] = 1.0f;
        frameValues2[4] = 1.0f;
        frameValues2[6] = 1.0f;
        frameValues2[34] = 0.0f;
        this.R4 = frameValues2;
    }
    Object lock = this.L4;
    synchronized (lock) {
        this.M4 = Math.max(this.M4, 0.001f);
        this.L4.notifyAll();
    }
    if (inGame) {
        this.b3.postDelayed(new f3(this, 3), 1800L);
    } else {
        this.Z0.q(30000L);
    }
    PartyService.i = true;
    T4 social = this.d1;
    if (social != null && (social.q != null || this.d1.s != null || (this.d1.M || this.d1.N))) {
        PartyService.b(this.X0);
    }
    v0 battery = this.W3;
    if (battery != null) {
        if (battery.j) {
            battery.j = false;
            battery.c();
        }
        this.W3.c();
    }
    f0 browser = this.f9;
    if (browser != null && !inGame) {
        browser.a.f(new I(browser, 6));
        browser.a.i();
        if (browser.m) {
            browser.D();
        }
        if (this.z4) {
            this.C4 = true;
            this.D4 = 14;
            this.f9.D();
        }
    }
    if (this.l4 != null && !inGame) {
        ((U1) this.l4.d).i();
    }
    T4 social2 = this.d1;
    if (social2 != null) {
        if (!inGame) {
            String envName = this.w3(this.u3());
            if (envName == null) {
                envName = "";
            }
            if (!envName.equals(social2.d0)) {
                social2.d0 = envName;
                social2.U();
            }
            this.d1.r0("In Home");
        }
        this.M7();
    }
    this.R4(1);
    if (inGame) {
        while (true) {
            if (i >= 3) {
                return;
            }
            if (this.M3[i].b) {
                this.R4(J4.L9[i]);
            }
            i += 1;
        }
    } else {
        int[] panelIds = J4.L9;
        while (true) {
            if (i >= 3) {
                return;
            }
            this.R4(panelIds[i]);
            i += 1;
        }
    }
}
