// FRAGMENT
// Starts an app. Built-in entries open their window; 2D apps can open in an own window; VR apps are checked first and then started with a fade.
// resume is true if a running app is continued.
// Suggested name: launchApp
public final void F4(s app, boolean resume) {
    if (app == null) {
        return;
    }
    if (resume && d2.g()) {
        String packageName = app.a;
        if (packageName != null && packageName.equals(d2.d)) {
            d2.b();
            return;
        }
    }
    long now = SystemClock.uptimeMillis();
    if (this.j6 || this.j3 && app.a.equals(this.k3) && now - this.a3 < 650L) {
        return;
    }
    boolean wasRunning = resume && (app.a.equals(this.U2) || app.a.equals(this.V2));
    this.U2 = null;
    this.h3 = null;
    if (app.h) {
        this.j6(app);
        return;
    }
    int builtIn = J4.N7(app);
    if (builtIn == 0) {
        this.V3.f();
        this.p5(D4.o);
        return;
    }
    if (builtIn == 5) {
        this.p5(D4.c);
        return;
    }
    if (builtIn == 1) {
        this.s5(null);
        return;
    }
    if (builtIn == 3 || builtIn == 4) {
        this.L8 = builtIn == 4 ? 1 : this.L8;
        this.p5(D4.i);
        return;
    }
    if (builtIn == 2) {
        this.p5(D4.k);
        return;
    }
    if (builtIn == 8) {
        this.p5(D4.n);
        return;
    }
    if (builtIn == 6) {
        this.p5(D4.e);
        return;
    }
    if (!app.e && !resume && (!this.K8 && app.d != null) && (WindowLink.f() && this.a1.getBoolean("app_windows", true))) {
        if (this.l4 != null) {
            this.l4.a();
            this.l4 = null;
        }
        int windowWidth = this.C4() ? 1624 : 1536;
        int windowHeight = this.C4() ? 1040 : 960;
        this.Y0.g("sv_select.ogg");
        f appWindow = new f();
        String label = app.b;
        appWindow.a = label;
        appWindow.b = app.a;
        appWindow.c = a.i("Opening ", label, "\u2026");
        appWindow.d = new U1(this.X0, windowWidth, windowHeight - 76, new O3(this, 0), app.d.flattenToString(), new o3(this, app, 13));
        this.l4 = appWindow;
        this.p5(D4.q);
        this.T1 = windowWidth;
        this.U1 = windowHeight;
        this.r6(this.N3, 1.0f);
        this.m4 = this.N3;
        this.i5(app.a);
        T4 social = this.d1;
        if (social != null) {
            social.r0(app.b);
        }
        this.R4(this.N3);
        return;
    }
    if (app.e && PhoneVr.c(this.X0) && !resume) {
        String vrPackage = app.a;
        String problem;
        try {
            ApplicationInfo info = this.X0.getPackageManager().getApplicationInfo(vrPackage, 0);
            ArrayList apkPaths = new ArrayList();
            apkPaths.add(info.sourceDir);
            String[] splits = info.splitSourceDirs;
            if (splits != null) {
                Collections.addAll(apkPaths, splits);
            }
            int apkCount = apkPaths.size();
            boolean has32Bit = false;
            boolean has64Bit = false;
            boolean hasOpenXr = false;
            boolean hasVrApi = false;
            int i = 0;
            while (i < apkCount) {
                Object apkPath = apkPaths.get(i);
                i += 1;
                try (ZipFile zip = new ZipFile((String) apkPath)) {
                    Enumeration entries = zip.entries();
                    while (entries.hasMoreElements()) {
                        String entryName = ((ZipEntry) entries.nextElement()).getName();
                        if (entryName.startsWith("lib/") && entryName.endsWith(".so")) {
                            if (entryName.startsWith("lib/armeabi")) {
                                has32Bit = true;
                            }
                            if (entryName.startsWith("lib/arm64-v8a/")) {
                                if (entryName.contains("openxr")) {
                                    hasOpenXr = true;
                                }
                                if (entryName.endsWith("/libvrapi.so")) {
                                    hasVrApi = true;
                                }
                                has64Bit = true;
                            }
                        }
                    }
                }
            }
            problem = !has32Bit || has64Bit ? !hasVrApi || hasOpenXr ? null : " uses Meta\'s old VR system from before 2022. That can\'t run on a phone yet." : " is a 32-bit game. Those can\'t run on a phone yet.";
        } catch (Throwable error) {
            problem = null;
        }
        if (problem != null) {
            this.Y0.g("ui_select_neg_m.ogg");
            this.U6(app.b + problem);
            return;
        }
    }
    if (app.e && !resume && this.i4(app) >= 0) {
        boolean confirmed = app.a.equals(this.Q0);
        this.Q0 = null;
        if (f1.w(this.X0, app.a) == null) {
            Activity activity = this.X0;
            String checkedPackage = app.a;
            if (!f1.x(activity, checkedPackage).equals(activity.getSharedPreferences("inside", 0).getString("look:" + checkedPackage, null))) {
                (new Thread(new o3(this, app, 11), "metulas-look")).start();
                return;
            }
        }
        String insideState = f1.w(this.X0, app.a);
        if (insideState == null && f1.c(this.X0, app.a) && !f1.i(this.X0)) {
            this.n0(app, 4);
            return;
        }
        if (!confirmed && insideState != null && !insideState.equals("owner")) {
            String mutedPackage = app.a;
            if (!f1.d(this.X0).getBoolean("mute:" + mutedPackage, false)) {
                this.n0(app, 1);
                return;
            }
        }
    }
    boolean freshStart = !resume && this.d6.remove(app.a);
    this.c3.incrementAndGet();
    this.a3 = now;
    this.j6 = true;
    J4.H5(app.e ? 5000L : 60000L);
    this.j3 = true;
    this.k3 = app.a;
    if (app.e && this.C4()) {
        this.Y0.f(0.9f, "v57_app_launch", true);
    }
    D3 starter = new D3(this, resume, app, wasRunning, freshStart, 0);
    if (resume) {
        this.i6 = false;
        this.e6 = 0L;
        this.I1 = false;
        starter.run();
        return;
    }
    this.i6 = true;
    this.h6 = SystemClock.uptimeMillis();
    this.k6 = 0.0;
    this.l6 = -1.0;
    this.R4(0);
    if (this.R4 != null && this.R4.length > 34) {
        float[] frameValues = (float[]) this.R4.clone();
        frameValues[0] = 0.0f;
        frameValues[2] = 1.0f;
        frameValues[3] = 0.0f;
        frameValues[4] = 0.0f;
        frameValues[34] = 0.0f;
        this.R4 = frameValues;
    }
    this.b3.postDelayed(starter, 240L);
}
