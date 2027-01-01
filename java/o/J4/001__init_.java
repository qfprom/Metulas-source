// FRAGMENT
// Creates the shell: defaults, sounds, restore of open pages, store, media, bitmaps, receivers, fonts, colours and the shell thread.
// Suggested name: Shell(Activity activity, Shell previous). "previous" hands over its pixel arrays l1.
public J4(Activity activity, J4 previous) {
    super();
    this.r = 0;
    this.s = false;
    this.t = 1;
    this.u = 0;
    this.v = 0;
    this.w = false;
    this.x = 0;
    this.y = 0;
    this.z = 0;
    this.A = 0;
    this.B = -1;
    this.C = 0;
    this.D = 0;
    this.E = 1;
    this.F = 0;
    this.G = 0;
    this.H = 0;
    this.I = 0;
    this.J = 0;
    this.K = -1;
    this.L = 0;
    this.M = 0;
    this.N = 0;
    this.O = 0;
    this.P = 0;
    this.Q = 0;
    this.R = 0;
    this.S = 0;
    this.T = -1;
    this.U = true;
    this.V = new boolean[3];
    this.W = 0;
    this.X = 0;
    this.Y = new HashMap();
    this.Z = 0L;
    this.a0 = 1.0f;
    this.b0 = 0.0f;
    this.c0 = new n1();
    this.e0 = 0L;
    new Paint(3);
    this.g0 = 0;
    this.h0 = 0;
    this.i0 = 0;
    this.j0 = new ArrayList();
    this.k0 = null;
    this.l0 = 0;
    this.m0 = false;
    this.n0 = false;
    this.o0 = true;
    this.p0 = true;
    this.q0 = false;
    this.r0 = 0;
    this.s0 = false;
    this.t0 = 11;
    this.u0 = false;
    this.v0 = new HashMap();
    this.z0 = new Bitmap[8];
    this.A0 = false;
    this.B0 = new HashMap();
    this.C0 = new HashMap();
    this.D0 = new Paint(3);
    this.I0 = 0L;
    this.J0 = 1;
    this.L0 = true;
    this.O0 = new ConcurrentHashMap();
    this.P0 = new ConcurrentHashMap();
    this.S0 = 1;
    this.g1 = new Bitmap[8];
    this.h1 = new Canvas[8];
    this.i1 = new List[8];
    this.j1 = new HashMap();
    this.k1 = 255;
    this.l1 = new int[8][];
    this.n1 = new Object();
    this.p1 = new int[8];
    this.q1 = new int[8];
    this.u1 = 2.0f;
    this.v1 = 1.0f;
    this.w1 = new Paint(1);
    this.x1 = new Paint(3);
    this.y1 = new TextPaint(1);
    this.z1 = Typeface.create("sans-serif", 0);
    this.A1 = Typeface.create("sans-serif-medium", 0);
    this.E1 = 0.0f;
    this.K1 = true;
    this.R1 = D4.a;
    this.T1 = 1536;
    this.U1 = 960;
    this.W1 = -1;
    this.b2 = -1;
    this.c2 = -1;
    this.k2 = -1.0f;
    this.s2 = "search";
    this.z2 = -1;
    this.A2 = -1;
    this.B2 = -1;
    this.C2 = 0.0f;
    this.D2 = 0.0f;
    this.E2 = 0.0f;
    this.F2 = 0.0f;
    this.G2 = 0.0f;
    this.H2 = 1.0f;
    this.I2 = -10.0;
    this.J2 = new float[3];
    this.K2 = -1.0f;
    this.L2 = -1.0f;
    this.M2 = new float[] {-1.0f, -1.0f, -1.0f};
    this.N2 = new RectF(0.0f, 0.0f, (float) J4.I9[3], (float) J4.J9[3]);
    this.O2 = new RectF();
    this.P2 = new HashMap();
    this.Q2 = new HashMap();
    this.R2 = new HashMap();
    this.S2 = new HashMap();
    this.T2 = new HashMap();
    this.X2 = true;
    this.b3 = new Handler(Looper.getMainLooper());
    this.c3 = new AtomicInteger();
    this.d3 = new AtomicBoolean(false);
    this.f3 = -10000L;
    this.g3 = -10000L;
    this.L3 = new StringBuilder();
    this.M3 = new I4[] {new I4(), new I4(), new I4()};
    this.N3 = 2;
    this.O3 = 0;
    this.P3 = -1;
    this.R3 = -1;
    this.b4 = -1;
    this.d4 = new q4(this, 0);
    this.e4 = 0L;
    this.f4 = 0L;
    this.g4 = new q4(this, 1);
    this.h4 = new q4(this, 2);
    this.k4 = new float[][] {{0.0f, 0.0f, -1.2f}, {-0.9f, 0.0f, -1.0f}, {0.9f, 0.0f, -1.0f}};
    this.m4 = 2;
    this.n4 = false;
    this.q4 = null;
    this.r4 = null;
    this.s4 = null;
    this.t4 = null;
    this.u4 = true;
    this.v4 = 0.0f;
    this.w4 = 0.0f;
    this.x4 = new int[8];
    this.y4 = null;
    this.z4 = false;
    this.C4 = false;
    this.D4 = 0;
    this.E4 = new AtomicBoolean();
    this.H4 = 0L;
    this.I4 = false;
    this.J4 = new m3(this, 28);
    this.K4 = 90.0f;
    this.L4 = new Object();
    int[] queueSize = new int[2];
    queueSize[1] = 5;
    queueSize[0] = 64;
    this.N4 = (float[][]) Array.newInstance(Float.TYPE, queueSize);
    this.P4 = new ArrayList();
    this.Q4 = new AtomicInteger();
    this.S4 = new float[144];
    this.T4 = true;
    this.V4 = new int[8];
    this.W4 = new int[8];
    this.X4 = true;
    this.Y4 = new String[0][];
    this.Z4 = new Bitmap[256];
    this.a5 = new boolean[256];
    this.c5 = new boolean[256];
    this.g5 = new P2(this);
    this.h5 = new L2(this);
    this.i5 = new s1(this);
    this.k5 = 0;
    this.l5 = -10000L;
    this.x5 = false;
    this.y5 = "";
    this.z5 = new RectF();
    this.A5 = new RectF();
    this.B5 = new RectF();
    this.C5 = new RectF();
    this.D5 = new RectF();
    this.E5 = new LinkedHashSet();
    this.H5 = false;
    this.I5 = "";
    this.J5 = 0L;
    this.K5 = false;
    this.L5 = false;
    this.M5 = 1.0f;
    this.N5 = 0.0;
    this.O5 = -1.0;
    this.P5 = 0;
    this.Q5 = false;
    this.R5 = false;
    this.S5 = 2026;
    this.T5 = 0;
    this.U5 = 1;
    this.V5 = 12;
    this.W5 = 0;
    this.X5 = 2020;
    this.Y5 = false;
    this.Z5 = false;
    this.a6 = 0.0;
    this.b6 = new Random();
    this.c6 = 0L;
    this.d6 = new HashSet();
    this.e6 = 0L;
    this.f6 = 0L;
    this.g6 = 280L;
    this.h6 = 0L;
    this.i6 = false;
    this.j6 = false;
    this.k6 = 0.0;
    this.l6 = -1.0;
    this.m6 = false;
    this.n6 = -1;
    this.o6 = new y5(this);
    this.r6 = new HashMap();
    this.s6 = new Paint(3);
    this.t6 = new Matrix();
    this.u6 = new WeakHashMap();
    this.w6 = null;
    this.x6 = 1.0f;
    List list1 = Collections.EMPTY_LIST;
    this.z6 = list1;
    this.B6 = new HashSet();
    this.C6 = false;
    this.D6 = false;
    this.E6 = false;
    this.F6 = "";
    this.G6 = "";
    this.H6 = "";
    this.I6 = "";
    this.J6 = "";
    this.K6 = 0L;
    this.L6 = 0.0f;
    this.M6 = 0L;
    this.N6 = false;
    this.U6 = -1;
    this.Y6 = null;
    this.a7 = 0;
    this.b7 = 0;
    this.c7 = 0;
    this.d7 = 0;
    this.e7 = false;
    this.f7 = false;
    this.g7 = false;
    this.h7 = false;
    this.i7 = false;
    this.j7 = false;
    this.k7 = false;
    this.l7 = false;
    this.m7 = false;
    this.n7 = false;
    this.o7 = 0.0f;
    this.p7 = 0.0f;
    this.q7 = 0.0;
    this.r7 = Executors.newFixedThreadPool(1);
    this.s7 = new AtomicBoolean(false);
    this.w7 = new ByteArrayOutputStream(32768);
    this.x7 = 0L;
    this.y7 = 0L;
    this.z7 = null;
    this.A7 = null;
    this.B7 = "";
    this.C7 = null;
    this.D7 = null;
    this.E7 = null;
    this.F7 = new HashMap();
    this.G7 = new HashMap();
    this.H7 = false;
    this.I7 = new HashSet();
    this.J7 = -1;
    this.L7 = "";
    this.M7 = false;
    this.N7 = false;
    this.O7 = "";
    this.P7 = "";
    this.Q7 = "";
    this.R7 = false;
    this.S7 = false;
    this.T7 = false;
    this.U7 = "";
    this.V7 = "";
    this.W7 = false;
    this.X7 = false;
    this.Y7 = new ArrayList();
    this.Z7 = false;
    this.a8 = "admin";
    this.b8 = false;
    this.c8 = false;
    this.d8 = false;
    this.e8 = false;
    this.f8 = false;
    this.g8 = -1;
    this.h8 = "";
    this.i8 = 3;
    this.k8 = list1;
    this.l8 = new HashMap();
    this.m8 = 0.0f;
    this.n8 = false;
    this.o8 = false;
    this.p8 = 0;
    this.q8 = 0;
    this.r8 = 0;
    this.s8 = 0.0f;
    this.t8 = 0.0f;
    this.u8 = 0.0f;
    this.v8 = 0.0f;
    this.w8 = new Bitmap[32];
    this.x8 = false;
    this.y8 = false;
    this.z8 = new int[] {0, 0, 0, 0, 100, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    this.A8 = D4.a;
    this.B8 = true;
    this.C8 = true;
    this.D8 = new ArrayList();
    this.E8 = new ArrayList();
    this.H8 = -10.0;
    this.I8 = new StringBuilder();
    this.J8 = new LinkedHashSet();
    this.L8 = 1;
    this.M8 = 0;
    this.N8 = 0;
    this.O8 = 0;
    this.P8 = true;
    this.Q8 = "";
    this.a9 = new HashMap();
    this.b9 = new HashMap();
    this.c9 = new HashSet();
    this.d9 = new HashMap();
    this.e9 = new HashMap();
    this.g9 = 2;
    this.i9 = 1.0f;
    this.k9 = Executors.newFixedThreadPool(1);
    this.l9 = "";
    this.m9 = list1;
    this.n9 = new ConcurrentHashMap();
    this.o9 = 0;
    this.p9 = 0;
    this.q9 = 0;
    this.r9 = false;
    this.s9 = -1;
    this.y9 = "";
    this.z9 = null;
    this.A9 = new HashMap();
    this.E9 = "";
    this.F9 = "Stationary";
    this.H9 = -100.0;
    new WeakHashMap();
    J4.z7("process started at " + Process.getStartUptimeMillis() + ", shell");
    this.X0 = activity;
    SharedPreferences prefs = activity.getSharedPreferences("v40shell", 0);
    this.a1 = prefs;
    this.b1 = (AudioManager) activity.getSystemService("audio");
    if (prefs.getInt("setup_for", 0) < 13) {
        SharedPreferences.Editor setupEdit = prefs.edit().putInt("setup_for", 13);
        if (prefs.getBoolean("welcomed", false)) {
            setupEdit.putBoolean("welcomed", false).putBoolean("setup_again", false).putInt("setup_was", prefs.getInt("menu_ver", 0)).putInt("setup_ver", -1).putInt("setup_page", 0).putInt("setup_step", 0);
        }
        setupEdit.commit();
    }
    this.r = Math.max(0, Math.min(7, P2.w(prefs) ? 0 : prefs.getInt("menu_ver", 0)));
    this.P4();
    V4 soundPlayer = new V4(activity, this.r);
    this.Y0 = soundPlayer;
    J4.z7("sounds");
    soundPlayer.m = prefs.getBoolean("sounds", true);
    soundPlayer.n = prefs.getBoolean("hover_sounds", true);
    boolean returning = prefs.getLong("return_until", 0L) > System.currentTimeMillis() || ReturnService.g(activity);
    this.M1 = P2.w(prefs) || prefs.getInt("setup_ver", -1) < 0 && !prefs.getBoolean("boot", true) || returning;
    if (returning) {
        String[] pages = prefs.getString("restore_pages", "").split(",");
        for (int slot = 0; slot < 3 && slot < pages.length; slot++) {
            try {
                if (pages[slot].equals("-") || pages[slot].isEmpty()) {
                    if (slot == 0) {
                        this.M3[0].b = false;
                    }
                } else {
                    this.M3[slot].a = o.D4.valueOf(pages[slot]);
                    I4 restored = this.M3[slot];
                    restored.b = true;
                    restored.d = 1.0f;
                }
            } catch (Exception ex) {
            }
        }
        I4 mainSlot = this.M3[0];
        D4 mainPage = mainSlot.a;
        if (mainPage == D4.l || mainPage == D4.g) {
            mainSlot.a = D4.a;
        }
        for (int slotCheck = 0; slotCheck < 3; slotCheck++) {
            I4 checked = this.M3[slotCheck];
            D4 checkedPage = checked.a;
            if (checkedPage == D4.s || slotCheck > 0 && (checkedPage == D4.l || checkedPage == D4.g)) {
                checked.b = false;
            }
        }
    }
    this.a1.edit().remove("return_until").apply();
    if (!this.a1.contains("ctrl_model")) {
        String device = Build.DEVICE;
        if (device == null) {
            device = "";
        }
        String model = Build.MODEL;
        String deviceAndModel = a.n(device, " ", model == null ? "" : model).toLowerCase(Locale.ROOT);
        int controllerModel = deviceAndModel.contains("eureka") || deviceAndModel.contains("panther") || deviceAndModel.contains("quest 3") ? 2 : deviceAndModel.contains("seacliff") || deviceAndModel.contains("quest pro") ? 3 : deviceAndModel.contains("monterey") || deviceAndModel.equals("quest") ? 1 : 0;
        this.a1.edit().putInt("ctrl_model", controllerModel).apply();
    }
    J4.z7("prefs");
    N1 galleryData = new N1(new O3(this, 23));
    this.U3 = galleryData;
    try {
        galleryData.c();
    } catch (Throwable ex) {
    }
    this.V3 = new I5(activity, this.a1, new a4(this, 18));
    new Thread(new Q3(activity, 1), "metulas-originals").start();
    this.c1 = new o0(activity, new p3(this, 21));
    v0 controllerData = new v0(activity, new z0(this, 15));
    this.W3 = controllerData;
    try {
        controllerData.g();
    } catch (Throwable ex) {
    }
    try {
        NotifListener.e.addAll(activity.getSharedPreferences("v40shell", 0).getStringSet("notif_hidden", Collections.EMPTY_SET));
    } catch (Throwable ex) {
    }
    WindowLink.d = new z0(this, 20);
    NotifListener.c = new U2(this, 0);
    f0.x = new V2(this);
    this.d1 = PartyService.c(activity, this.a1);
    try {
        d2.e();
    } catch (Throwable ex) {
    }
    new Thread(new U2(this, 16), "metulas-obb-heal").start();
    PartyService.i = true;
    if (previous == null) {
        try {
            this.M6(false);
        } catch (Throwable ex) {
        }
    }
    PartyService.h = new w4(this);
    this.M7();
    this.M3[0].b = true;
    J4.z7("media, capture, controllers");
    t appData = new t(activity, new x3(this, 7));
    this.Z0 = appData;
    appData.p();
    for (int panel = 0; panel < 8; panel++) {
        this.g1[panel] = Bitmap.createBitmap(J4.I9[panel], J4.J9[panel], Bitmap.Config.ARGB_8888);
        this.h1[panel] = new Canvas(this.g1[panel]);
        this.i1[panel] = new ArrayList();
        int[] lastPixelsOfPanel = previous == null ? new int[J4.I9[panel] * J4.J9[panel]] : previous.l1[panel];
        this.l1[panel] = lastPixelsOfPanel;
        if (previous == null) {
            Arrays.fill(lastPixelsOfPanel, 1);
        }
    }
    J4.z7("bitmaps");
    try {
        this.c6(Build.VERSION.SDK_INT < 33 ? activity.registerReceiver(this.d4, new IntentFilter("android.intent.action.BATTERY_CHANGED")) : activity.registerReceiver(this.d4, new IntentFilter("android.intent.action.BATTERY_CHANGED"), 2));
    } catch (Throwable ex) {
    }
    L2 power = this.h5;
    power.getClass();
    IntentFilter shutdownFilter = new IntentFilter("android.intent.action.ACTION_SHUTDOWN");
    shutdownFilter.addAction("android.intent.action.REBOOT");
    try {
        t0 shutdownReceiver = power.m;
        if (Build.VERSION.SDK_INT < 33) {
            activity.registerReceiver(shutdownReceiver, shutdownFilter);
        } else {
            activity.registerReceiver(shutdownReceiver, shutdownFilter, 2);
        }
    } catch (Throwable ex) {
    }
    IntentFilter packageFilter = new IntentFilter();
    packageFilter.addAction("android.intent.action.PACKAGE_ADDED");
    packageFilter.addAction("android.intent.action.PACKAGE_REMOVED");
    packageFilter.addAction("android.intent.action.PACKAGE_REPLACED");
    packageFilter.addDataScheme("package");
    try {
        if (Build.VERSION.SDK_INT < 33) {
            activity.registerReceiver(this.g4, packageFilter);
            activity.registerReceiver(this.h4, new IntentFilter("com.stormwiwormpi.metulas.INSTALL_STATUS"));
        } else {
            activity.registerReceiver(this.g4, packageFilter, 2);
            activity.registerReceiver(this.h4, new IntentFilter("com.stormwiwormpi.metulas.INSTALL_STATUS"), 2);
        }
    } catch (Throwable ex) {
    }
    this.d5 = new e(activity);
    J4.z7("ambient");
    this.B1 = z5.A(activity, "fonts_v57/OptimisticText-Regular.ttf");
    this.C1 = z5.A(activity, "fonts_v57/OptimisticText-Medium.ttf");
    this.D1 = z5.A(activity, "fonts_v57/OptimisticText-Bold.ttf");
    SharedPreferences prefsAgain = this.a1;
    this.r = Math.max(0, Math.min(7, P2.w(prefsAgain) ? 0 : prefsAgain.getInt("menu_ver", 0)));
    V4 soundPlayerAgain = this.Y0;
    int version = this.r;
    soundPlayerAgain.getClass();
    int clampedVersion = Math.max(0, Math.min(7, version));
    soundPlayerAgain.o = clampedVersion;
    soundPlayerAgain.c(clampedVersion);
    this.j0();
    this.k0();
    this.Z1 = a.b(this.a1, "lib_sort_def", 0, 1, 0);
    this.Y1 = a.b(this.a1, "lib_filter_def", 0, 4, 0);
    NotifListener.d = new H3(this, 3);
    this.N4();
    this.Q4();
    new Thread(new m3(this, 2), "metulas-profile").start();
    float[] params = new float[51];
    params[21] = 1.0f;
    params[18] = 36.0f;
    params[13] = (float) this.u3();
    params[14] = -1.0f;
    params[15] = 1.0f;
    params[16] = 1.0f;
    params[47] = this.n3(null);
    params[48] = this.i3(null);
    params[49] = this.k3(null);
    params[50] = this.m3();
    this.R4 = params;
    Thread shellThread = new Thread(new M3(this, 2), "metulas-shell");
    this.j4 = shellThread;
    shellThread.start();
    J4.Z9 = this;
    Thread metaLogThread = new Thread(new x3(this, 16), "metulas-metalog");
    metaLogThread.setDaemon(true);
    metaLogThread.start();
    J4.z7("shell done");
}
