// FRAGMENT
// All fields of o/J4, the shell of the home menu. Suggested name: Shell. Extends java.lang.Object.
// Values are set in 000__clinit_.java and 001__init_.java. Comment: suggested name: meaning.
// Names collide on purpose: inside J4 the fields J4, D4, T4, P2, N1, M1, H5, I5, V4, R4, L2, a, e, f, s, t and others
// hide the classes o.J4, o.D4, o.T4 and so on. Use "o.J4.R4(..)" style names or rename the fields when this is compiled.

// Theme colours (ARGB, all set by k0 = applyThemeColors)
public int a; // colWindow: background of the main window
public int b; // colWindow2: second window background (equal to a in v44 and in light v57 and v50)
public int c; // colRaised: raised surface, search field
public int d; // colSidebar: side bar, darker background
public int e; // colControl: normal fill of buttons, cards and controls
public int f; // colText: primary text and icons
public int g; // colTextSecondary: secondary text
public int h; // colTextMuted: muted text, placeholder
public int i; // colAccent: accent (blue), active control
public int j; // colAccentBright: bright accent, cursor, hover of accent
public int k; // colBorder: border and divider line
public int l; // colHoverOverlay: overlay drawn over a hovered control
public int m; // colCard: card or pill
public int n; // colTooltip: tooltip, dark panel
public int o; // colControl2: secondary control
public int p; // colWindowBar: window bar and dock
public int q; // colToggleOff: switch in the off position, slider track

// Menu version and per-version page state
public volatile int r; // menuVersion: active look, pref "menu_ver", 0..7: 0 v44, 1 v57, 2 v17, 3 v1, 4 Home 1.0, 5 Rift Core 2.0, 6 SteamVR, 7 v50
public volatile boolean s; // phoneMode: runs on a phone instead of a headset (MainActivity.setPhoneMode)
public int t; // v17LibraryTab: v17 library (Y1): selected filter, start value 1
public int u; // v17SettingsTab: v17 and v1 settings (H2): selected tab
public int v; // v17BrowserTab: UNSURE: v17 browser (r1): selected item of its list
public boolean w; // v17SettingsFlag: UNSURE: v17 and v1 settings (H2): flag checked next to an open choice popup
public int x; // v1DockTab: UNSURE: v1 dock (y1): selected item
public int y; // v1LibraryTab: v1 library (X1): selected item of the list
public int z; // v1BrowserTab: UNSURE: v1 browser (q1): selected item of its list
public int A; // v1DockMode: UNSURE: v1 dock (y1): <= 0 area starts at y 96, otherwise at y 4
public int B; // v1OpenItem: UNSURE: v1 files page (I1, a2): open item, -1 = none
public int C; // home1SocialTab: Home 1.0 social page (K1): 0 friends ("h1soc:fr"), 1 requests ("h1soc:rq")
public int D; // home1LibraryFilter: Home 1.0 library (T1): filter
public int E; // home1LibrarySort: UNSURE: Home 1.0 library (T1): second choice, start value 1
public int F; // home1LibraryPage: Home 1.0 library (T1): page number, 16 apps per page
public int G; // home1StoreFilter: Home 1.0 store (V2): filter
public int H; // home1StorePage: Home 1.0 store (V2): page number, 6 items per page
public int I; // home1StoreItem: Home 1.0 store (V2): shown item, "n of m"
public int J; // home1StoreTab: Home 1.0 store (V2): tab of the item, 0 or 1
public int K; // home1SettingsItem: Home 1.0 settings (E2): open part, -1 = none
public int L; // riftLibraryFilter: Rift library (W1): filter 0..4; V also sets it to 0
public int M; // riftLibrarySort: Rift library (W1): 0 "Recent", otherwise "A-Z"
public int N; // riftSettingsCycle: UNSURE: Rift settings (F2): value that I4 cycles 0, 1, 2
public int O; // riftSettingsCategory: Rift settings (F2): category 0..8
public int P; // riftExploreOffset: Rift explore (L1): offset in the carousels
public int Q; // riftDockMode: UNSURE: Rift dock (x1): 0 = normal
public int R; // riftStoreTab: Rift store (W2): tab
public int S; // riftPeopleTab: Rift people page (l2): tab 0..3
public int T; // riftLibraryItem: Rift library (W1): selected item, -1 = none
public boolean U; // riftUniversalMenu: Rift only: universal menu shown (Z0)
public final boolean[] V; // windowFlags: UNSURE: one flag per window slot, used by a2 and y2
public int W; // steamSettingsTab: SteamVR settings (G2): tab 0..3
public int X; // steamPeopleTab: SteamVR people page (m2): tab 0..3
public final HashMap Y; // no use found outside the constructor
public volatile long Z; // no use found outside the constructor

// Left-out themes (Rift, SteamVR) and their state
public float a0; // steamAnim: UNSURE: animation value used by a2, n5 and q
public float b0; // no use found outside the constructor
public final n1 c0; // startupVideo: startup video player
public v5 d0; // steamWebView: SteamVR only: game/web bridge v5; B7 returns it
public long e0; // steamWaitStart: uptime at which A7 started to wait
public boolean f0; // steamWaitActive: flag in A7
public int g0; // steamDashTab: SteamVR only: dashboard tab
public int h0; // steamPage: SteamVR only: page or category in X2
public int i0; // steamSelection: SteamVR only: selected item in X2
public final ArrayList j0; // steamList: SteamVR only: items in X2
public String k0; // steamPendingPackage: UNSURE: package kept by p5 and cleared by n5
public int l0; // steamSubTab: SteamVR only: sub tab in X2
public boolean m0; // steamPerfOverlay: pref "st_perf_overlay"
public boolean n0; // steamMotionSmoothing: pref "st_motion_smooth"
public boolean o0; // steamFadeGrid: pref "st_fade_grid" (default true)
public boolean p0; // steamSupersample: pref "st_supersample" (default true)
public boolean q0; // steamCustomResolution: pref "st_custom_res"
public int r0; // steamOverlayQuality: pref "st_overlay_qual"
public boolean s0; // steamLegacyReprojection: pref "st_legacy_reproj"
public int t0; // steamEnvIndex: pref "steam_env_idx" (default 11)
public boolean u0; // steamLogosChecked: r3 has read the Steam logos once
public final HashMap v0; // steamIcons: icon cache of O2 (SteamVR)
public Typeface w0; // steamFontRegular: SteamVR: steam/fonts/MotivaSans-Regular.ttf
public Typeface x0; // steamFontMedium: SteamVR: steam/fonts/MotivaSans-Medium.ttf
public Typeface y0; // steamFontBold: SteamVR: steam/fonts/MotivaSans-Bold.ttf
public final Bitmap[] z0; // steamBitmaps: 8 bitmaps loaded by q3
public boolean A0; // steamBitmapsLoading: q3 has started
public final HashMap B0; // bitmapCacheP3: image cache of P3
public final HashMap C0; // bitmapCacheO3: image cache of O3
public final Paint D0; // steamBitmapPaint: paint of O2
public Typeface E0; // riftFontRegular: Rift: rift2/fonts/OculusSans-Regular.ttf
public Typeface F0; // riftFontMedium: Rift: rift2/fonts/OculusSans-Medium.ttf
public Typeface G0; // riftFontBold: Rift: rift2/fonts/OculusSans-Bold.ttf
public volatile Bitmap H0; // profileAvatarRender: UNSURE: bitmap shown on the profile page r2
public long I0; // lastQ6Time: time limit of 280 ms in Q6
public int J0; // steamOverlayState: UNSURE: SteamVR dashboard state, 101 = browser overlay, 1 = start value
public boolean K0; // g7Started: g7 ran once
public boolean L0; // lastMenuOpenSent: last I1 that g7 reported
public boolean M0; // lastKeyboardOpenSent: last D3 that g7 reported
public double N0; // g7NextTime: next time (in F1 seconds) for the check in g7

// Avatars, launch image
public final ConcurrentHashMap O0; // avatarBitmaps: avatar bitmaps per user id (concurrent)
public final ConcurrentHashMap P0; // avatarIdToUser: number of an "/avatars/...png" path to user id
public volatile String Q0; // lastLaunchedPackage: UNSURE: package of h4 and F4, cleared when used
public int R0; // launchResult: UNSURE: value from n0 that h4 receives
public int S0; // l7State: UNSURE: set to 2 by l7
public D4 T0; // pendingPage: page that p5 opens after a delay (i5.run reads it)
public double U0; // pendingPageTime: F1 when T0 was set
public boolean V0; // f7Busy: f7 is running
public volatile boolean W0; // z5Pending: z5 asks g7 for an update

// Main objects
public final Activity X0; // activity: host activity
public final V4 Y0; // sounds: sound player; g(name) plays, f(volume, name, flag) plays with volume
public final t Z0; // apps: installed apps and media session
public final SharedPreferences a1; // prefs: SharedPreferences "v40shell"
public final AudioManager b1; // audioManager: system audio
public final o0 c1; // capture: screenshot, recording, casting
public final T4 d1; // social: friends, party and chat client
public volatile R4 e1; // partyInvite: current invitation (copy of d1.s)
public String f1; // partyHost: host of the party (copy of d1.r)

// Surfaces (index = panel 0..7)
public final Bitmap[] g1; // surfaceBitmaps: one bitmap per panel, size I9 x J9
public final Canvas[] h1; // surfaceCanvases: canvas of each bitmap
public final List[] i1; // hitLists: hit regions (F4) per panel, filled while drawing
public final HashMap j1; // iconCache: drawables of b4, key "v57:" or "v40:" + name
public int k1; // dirtyMask: bit per panel that must be drawn again (R4 sets it); 255 at start
public final int[][] l1; // lastPixels: last uploaded pixels per panel
public int[] m1; // tempPixels: pixel buffer for the comparison
public final Object n1; // uploadLock: lock for o1, p1, q1, U4, V4, W4
public int o1; // uploadMask: bit per panel with new pixels for the renderer
public final int[] p1; // uploadTop: first changed row per panel
public final int[] q1; // uploadBottom: last changed row per panel
public float r1; // no use found
public float s1; // no use found
public float t1; // hapticCounter: r6 adds 1 for each vibration
public float u1; // hapticHand: hand or panel of the vibration
public float v1; // hapticStrength: strength of the vibration
public final Paint w1; // fillPaint: shared fill paint
public final Paint x1; // bitmapPaint: shared bitmap paint
public final TextPaint y1; // textPaint: shared text paint
public Typeface z1; // fontRegular: regular font of the active look (j0 sets it)
public Typeface A1; // fontMedium: medium font of the active look
public final Typeface B1; // v57FontRegular: OptimisticText-Regular
public final Typeface C1; // v57FontMedium: OptimisticText-Medium
public final Typeface D1; // v57FontBold: OptimisticText-Bold
public float E1; // drawOffsetY: vertical offset that i6 adds to each hit region

// Menu state
public double F1; // time: shell clock in seconds
public boolean G1; // running: world is ready, home runs
public boolean H1; // no use found
public boolean I1; // menuOpen: menu is visible (over home, game or passthrough)
public boolean J1; // menuRecenter: menu must be placed in front of the user again
public boolean K1; // windowOpen: window of the current slot is open (copy of I4.b)
public boolean L1; // passthroughAvailable: passthrough works; v3 needs it
public final boolean M1; // skipBoot: start without the boot screen
public float N1; // menuAnim: opening of the menu 0..1
public float O1; // windowAnim: opening of the current window 0..1 (copy of I4.d)
public float P1; // worldFade: UNSURE: brightness of home, l5 sets 1
public float Q1; // keyboardAnim: opening of the keyboard 0..1; input works from 0.6
public D4 R1; // page: page of the current slot (copy of I4.a)
public z4 S1; // currentItem: folder or app entry z4 of the app page (copy of I4.p)
public int T1; // windowWidth: width of the current window (copy of I4.n), 1536
public int U1; // windowHeight: height of the current window (copy of I4.o), 960
public long V1; // lastScrollTick: uptime of the last scroll sound or vibration
public int W1; // settingsCategory: open settings category, -1 = list (copy of I4.j)
public int X1; // settingsSub: open settings sub page (copy of I4.k)
public int Y1; // libraryFilter: index in W9, pref "lib_filter_def"
public int Z1; // librarySort: index in X9, pref "lib_sort_def"
public int a2; // openDropdown: number of the open dropdown, 0 = none (copy of I4.l)
public int b2; // hoverPanel: panel under the pointer, -1 = none
public int c2; // no use found
public int d2; // choiceDefault: default index of the choice popup
public String e2; // choicePref: pref name of the open choice popup, null = closed
public String[] f2; // choiceOptions: texts of the choice popup
public RectF g2; // choiceRect: place of the choice popup
public float h2; // scrollY: scroll position (copy of I4.e)
public float i2; // scrollMax: largest scroll position (copy of I4.f)
public float j2; // libraryDetailScroll: UNSURE: scroll value used by the library T1
public float k2; // scrollTarget: target of a smooth scroll, -1 = none
public float l2; // sideScrollY: scroll position of the side list (copy of I4.g)
public float m2; // sideScrollMax: largest side scroll (copy of I4.h)
public float n2; // dragLastY: last pointer y while scrolling by drag
public float o2; // dragStartScroll: scroll value at the start of the drag
public float p2; // brightnessDim: dimming of the picture, 1 - p2 is the brightness slider
public float q2; // toastAnim: toast visibility 0..1
public boolean r2; // no use found
public String s2; // inputTarget: field that gets the typed text: "search", "url", "web", "wifi_pass", "setup_pass", "login_pass", "acct_pass", "file_rename", ...
public String t2; // toastText: current toast, null = none
public String u2; // dropdownId: id of the open menu (copy of I4.q)
public String v2; // lastLaunched: package that was launched last

// Pointer and animation
public String w2; // hoverId: id of the hit region under the pointer
public String x2; // prevHoverId: region that the pointer left
public String y2; // pressId: region of the press animation
public int z2; // prevHoverPanel: panel of x2
public int A2; // pressPanel: panel of y2
public int B2; // grabbedPanel: panel that is moved, -1 = none
public float C2; // hoverAnim: fade-in of w2, 0..1
public float D2; // prevHoverAnim: fade-out of x2, 1..0
public float E2; // pressAnim: press scale animation, 0..1
public float F2; // tooltipAnim: fade-in of the tooltip (d8)
public float G2; // dockAnim: UNSURE: animation of the v57 dock (A1)
public float H2; // pageAnim: page change animation, 1 = finished
public double I2; // lastHoverSound: F1 of the last hover sound (at least 0.3 s apart)
public final float[] J2; // windowGrabAnim: UNSURE: animation per window grab bar
public float K2; // dockGrabX: pointer x on the dock grab bar, -1 = none
public float L2; // keyboardGrabX: pointer x on the keyboard grab bar, -1 = none
public final float[] M2; // windowGrabX: pointer x on each window grab bar
public RectF N2; // keyboardRect: visible board on panel 3, used for pointer tests
public RectF O2; // keyboardGrabRect: grab bar region on panel 3
public final HashMap P2; // toggleTarget: switch state per id (Y7)
public final HashMap Q2; // toggleAnim: switch animation per id (Y7)
public final HashMap R2; // dockHoverAnim: hover animation per dock id
public final HashMap S2; // keyPressAnim: press animation per key id (1 to 0), v57 keyboard
public final HashMap T2; // keyHoverAnim: hover animation per key id, v57 keyboard

// Launch flow
public String U2; // runningPackage: package that is open behind the menu
public volatile String V2; // launchingPackage: package that is being started
public volatile OverlayActivity W2; // overlayActivity: menu over a running game
public volatile boolean X2; // hasFocus: UNSURE: activity has the window focus
public volatile long Y2; // lastHomeTime: uptime of the last return to home
public volatile long Z2; // lastReturnTime: uptime used by a1 (250 ms limit)
public volatile long a3; // lastLaunchTime: uptime of the last launch (650 ms limit)
public final Handler b3; // handler: main thread handler
public final AtomicInteger c3; // launchCounter: number of the launch, cancels old delayed work
public final AtomicBoolean d3; // focusCheck: one focus check at a time
public volatile long e3; // lastSystemReturn: uptime, 450 ms limit in Z4
public volatile long f3; // lastHomeButton: uptime of the home button (1200 ms limit)
public volatile long g3; // lastU3Time: uptime of the last quick return in U3
public volatile String h3; // relaunchPackage: package to start again after a quick return
public volatile long i3; // relaunchTime: uptime of h3 (1500 ms limit)
public volatile boolean j3; // gameInFront: a launched app is in front
public volatile String k3; // gamePackage: package of that app
public double l3; // toastStart: F1 at which the toast started
public double m3; // toastEnd: F1 at which the toast ends

// Press and drag
public F4 n3; // pressedHit: hit region that was pressed
public F4 o3; // hoveredScrollHit: UNSURE: region of kind F4.j (grab) under the pointer
public double p3; // pressTime: F1 of the press; 0.45 s = long press
public double q3; // nextRepeat: F1 of the next key repeat, first after 0.36 s
public boolean r3; // sliderDrag: UNSURE: slider is being dragged
public boolean s3; // scrollDrag: UNSURE: list is being dragged
public boolean t3; // longPressDone: long press has run, skip the click
public boolean u3; // browserDragging: browser pointer moved more than 28 px
public float v3; // browserX: pointer x in the page
public float w3; // browserY: pointer y in the page
public float x3; // browserDownX: x of the last press in the page
public float y3; // browserDownY: y of the last press in the page
public float z3; // browserMenuX: x of the browser context menu (n1)
public float A3; // browserMenuY: y of the browser context menu (n1)
public double B3; // browserDownTime: F1 of the last press in the page
public String C3; // browserMenuUrl: text or link of the browser context menu, null = closed
public boolean D3; // keyboardOpen: keyboard is shown
public boolean E3; // triggerDown: trigger is held
public boolean F3; // dragStarted: pointer moved far enough to be a drag (26 or 48 px)
public boolean G3; // shift: next letter is a capital
public boolean H3; // windowFlag: copy of I4.c
public boolean I3; // grabbing: a grab bar is held
public boolean J3; // no use found
public RectF K3; // dropdownRect: place of the open menu (copy of I4.r)
public final StringBuilder L3; // typedText: text of the current input field
public final I4[] M3; // slots: the three windows (main, left, right)
public int N3; // currentPanel: panel that is drawn now = L9[O3]
public int O3; // currentSlot: slot loaded by u0
public int P3; // openMedia: index of the open photo or video, -1 = none (copy of I4.m)
public int Q3; // captureMode: 0 none, otherwise countdown of a photo or video
public int R3; // captureResult: UNSURE: set to -1 by P7
public double S3; // pageOpenTime: F1 at which the page opened (copy of I4.i)
public double T3; // captureStart: F1 at which the countdown of 3 s started
public final N1 U3; // gallery: photos and videos
public final I5 V3; // store: store data
public final v0 W3; // controllers: controller battery and state
public M1 X3; // videoPlayer: player of the gallery
public volatile boolean Y3; // resumed: activity is in front
public volatile String Z3; // inGamePackage: menu was opened over this package (extra "metulas_in_game")

// System state, install of originals
public volatile String a4; // busyText: text of a running install, null = none
public volatile int b4; // batteryLevel: headset battery in percent, -1 = unknown
public volatile boolean c4; // batteryCharging: headset is charging
public final q4 d4; // batteryReceiver: ACTION_BATTERY_CHANGED
public volatile long e4; // installWatchUntil: wall time + 120000 ms set by k4; an install that ends before it brings the shell back to the front
public volatile long f4; // systemWindowUntil: wall time until which a system window may take the focus; the receivers and focusChanged check it
public final q4 g4; // packageReceiver: package added, removed, replaced
public final q4 h4; // installReceiver: INSTALL_STATUS
public volatile float[] i4; // versionSwitch: render values while the look changes, null = no change
public final Thread j4; // shellThread: thread "metulas-shell"
public final float[][] k4; // panelPositions: position x, y, z of the three spatial panels
public volatile f l4; // androidApp: Android app shown in a window (f)
public int m4; // androidAppPanel: panel of that app
public boolean n4; // androidAppTouch: a touch is sent to that app
public float o4; // androidAppX: pointer x in the app
public float p4; // androidAppY: pointer y in the app
public volatile File q4; // originalApk: APK of an original that must be installed
public volatile String r4; // originalPackage: package of that original
public volatile String s4; // originalName: name of that original
public volatile File[] t4; // originalFiles: APK files waiting for the install (b0 uses them)
public volatile boolean u4; // uploadReady: Y5 has new pixels
public float v4; // stickScroll: scroll speed of the stick, -p5 * 1500
public float w4; // stickSideScroll: side scroll speed of the stick, -p5 * 1400
public final int[] x4; // surfaceVersions: version number per panel
public Paint y4; // greyPaint: paint with a colour filter for not installed apps

// Browser surface, render thread
public volatile boolean z4; // browserFullscreen: browser video is full screen
public SurfaceTexture A4; // browserTexture: SurfaceTexture of the page
public Surface B4; // browserSurface: Surface of A4
public volatile boolean C4; // browserRedraw: page must be drawn again
public volatile int D4; // browserFrames: number of extra frames to draw (14 after resume)
public final AtomicBoolean E4; // browserFrameReady: UNSURE: new browser frame flag
public volatile Bitmap F4; // launchImage: image shown while an app starts
public volatile String G4; // launchImagePackage: package of F4
public volatile long H4; // lastResume: uptime of the last resume (120 ms limit)
public volatile boolean I4; // forceRender: renderer must send new values
public final m3 J4; // ringRunnable: delayed check for the headset window link
public volatile float K4; // refreshRate: display rate in Hz
public final Object L4; // threadLock: lock of the shell thread
public float M4; // pendingTime: seconds the shell thread must still simulate
public final float[][] N4; // pointerQueue: 64 pointer samples with 5 values
public int O4; // pointerQueueCount: number of samples in N4
public final ArrayList P4; // threadTasks: tasks for the shell thread
public final AtomicInteger Q4; // uploadResult: bits that o6 takes
public volatile float[] R4; // renderParams: 51 values for the native renderer: [13] environment number u3(), [47] to [50] = n3(null), i3(null), k3(null), m3(); start values in 001__init_
public volatile float[] S4; // solidRects: 144 values: solid areas for the renderer
public volatile boolean T4; // threadRunning: shell thread runs
public int U4; // uploadMask2: second upload mask (menu over a game)
public final int[] V4; // uploadTop2: first changed row for U4
public final int[] W4; // uploadBottom2: last changed row for U4
public boolean X4; // firstUpload: X5 runs once

// Environments and ambient
public volatile String[][] Y4; // customEnvs: imported environments {folder, name}, index from 12
public final Bitmap[] Z4; // envThumbs: thumbnail per environment
public final boolean[] a5; // envThumbsLoading: thumbnail was requested
public volatile boolean b5; // envInfoLoaded: environment data is loaded
public final boolean[] c5; // envHasSound: environment has ambient.ogg
public final e d5; // ambient: ambient sound player
public volatile boolean e5; // resumedOnce: l5 (resume) has run
public volatile boolean f5; // envInfoLoading: Q4 has started
public final P2 g5; // setup: setup wizard (P2)
public final L2 h5; // powerMenu: power menu, boot and shutdown (L2)
public final s1 i5; // guardian: guardian setup (s1)
public boolean j5; // openedByOverlay: Q5 opened the menu itself
public int k5; // setupPage: page of a two-page setup text (0 or 1)
public long l5; // lastSystemButton: uptime, 450 ms limit in Y4
public C4 m5; // hitDrag: C4 callback that gets down, move and up
public int n5; // hitDragPanel: panel of m5
public float o5; // hitDragOffsetX: offset from panel to C4 coordinates, x
public float p5; // hitDragOffsetY: offset from panel to C4 coordinates, y
public float q5; // hitDragX: last x sent to m5
public float r5; // hitDragY: last y sent to m5
public float s5; // pointerX: last pointer x
public float t5; // pointerY: last pointer y
public T0 u5; // webShare: web share server (T0)
public double v5; // no use found
public boolean w5; // steamPadHidden: UNSURE: SteamVR keyboard state (F0, I5)
public volatile boolean x5; // directTouch: finger touches the panels (MainActivity.setDirectTouch)
public volatile String y5; // no use found
public RectF z5; // callRect1: first solid area of the call bar on panel 7 (6 px larger than its box)
public RectF A5; // callRect2: second solid area of the call bar on panel 7
public RectF B5; // dockRect: area of the dock on panel 1
public RectF C5; // dockRect2: second area of panel 1
public RectF D5; // dockRect3: third area of panel 1
public final LinkedHashSet E5; // minimized: pages that are minimised to the dock
public String F5; // lastToast: toast that fades out
public TextToSpeech G5; // tts: text to speech
public volatile boolean H5; // ttsReady: G5 is ready
public volatile String I5; // lastSpoken: last text read aloud
public volatile long J5; // lastSpokenTime: uptime of I5 (1200 ms limit)

// Date and time dialog, easter egg
public volatile boolean K5; // dateDialog: "date is wrong" dialog of the setup is open
public volatile boolean L5; // dateDialogDone: UNSURE: set to false when A0 opens the dialog
public float M5; // no use found
public double N5; // dateDialogTime: seconds of the loading dots
public double O5; // dateDialogLimit: end time, -1 = none
public int P5; // dateDialogPage: 0 date, 1 time picker
public boolean Q5; // datePickYear: year list instead of month
public boolean R5; // datePickPm: PM is selected
public int S5; // dateYear: 2026
public int T5; // dateMonth: 0..11
public int U5; // dateDay: 1..31
public int V5; // dateHour: 12
public int W5; // dateMinute: 0
public int X5; // dateYearBase: first year of the year list, 2020
public boolean Y5; // glitchScene: 1 in 100 easter egg runs (W4)
public boolean Z5; // glitchPassthrough: W4 started it in passthrough
public double a6; // glitchTime: seconds of the easter egg
public final Random b6; // random: random numbers
public long c6; // lastGlitchRoll: uptime of the last 1 in 100 draw (3000 ms limit)

// Fades
public final HashSet d6; // knownMissing: UNSURE: packages for which a question was already shown
public volatile long e6; // fadeStart: uptime of the return fade
public volatile long f6; // fadeHoldEnd: time at which the fade begins
public volatile long g6; // fadeLength: length of the fade in ms, 280
public volatile long h6; // launchStart: uptime of a launch, reset after 1800 ms
public volatile boolean i6; // launching: loading dots on panel 0 while an app starts
public volatile boolean j6; // launchLocked: launch has started, ignore other launches
public double k6; // launchTime: seconds of the loading dots
public double l6; // launchLastDraw: last k6 that was drawn (0.025 s apart)
public boolean m6; // brightnessHintShown: J6 showed the permission hint
public int n6; // drawingPanel: panel that g6 draws now, -1 = none

// Pictures and text
public final y5 o6; // accessibility: helper object y5 (direct press, pointer state)
public volatile Bitmap p6; // profilePhoto: own profile.png
public volatile Bitmap q6; // defaultPhoto: default profile picture (M3)
public final HashMap r6; // imageCache: images per file name (L3)
public final Paint s6; // iconPaint: paint of l1
public final Matrix t6; // iconMatrix: matrix of l1
public final WeakHashMap u6; // iconShaders: shader per bitmap (l1)
public int v6; // openAppTab: UNSURE: value from n0, used by N1
public s w6; // menuApp: app whose menu is open
public float x6; // textScale: text size factor of X4 and f8
public String y6; // lastStill: last still picture, l5 clears it

// Wi-Fi and updates
public volatile List z6; // wifiNetworks: networks nearby
public String A6; // wifiSsid: network that needs a password
public final HashSet B6; // wifiExpanded: UNSURE: open entries of the Wi-Fi page
public volatile boolean C6; // updateChecking: update check runs
public volatile boolean D6; // updateDownloading: update is downloaded
public volatile boolean E6; // updateChecked: check is done
public volatile String F6; // updateVersion: version on the server
public volatile String G6; // updateResult: result of the check
public volatile String H6; // updateChangelog: change list
public volatile String I6; // updateDate: date text
public volatile String J6; // updateStatus: status line
public volatile long K6; // updateSize: bytes
public volatile float L6; // updateProgress: 0..1
public volatile long M6; // updateTime: publish time in ms
public boolean N6; // updateAuto: d0 started the check automatically
public Bitmap O6; // envPreview: preview bitmap (x0)
public long P6; // envPreviewTime: lastModified of O6
public boolean Q6; // envImportOpen: import list of the environment page is open
public volatile ArrayList R6; // envImportFiles: files for the import
public volatile String S6; // envImporting: file name while an import runs, null = none
public volatile String T6; // envImportError: error text of the import
public int U6; // envMenu: environment whose menu is open, -1 = none

// Explore, voice
public int V6; // exploreOffset: rotates the suggested apps
public volatile boolean W6; // listening: speech recognition runs
public volatile String X6; // voiceTarget: where the text goes ("store", "search", ...)
public volatile String Y6; // voicePending: X6 that waits for the microphone permission
public SpeechRecognizer Z6; // speechRecognizer: system speech recogniser

// People and party
public int a7; // peopleTab: tab of the people page
public int b7; // peopleSubTab: UNSURE: second tab value of the people page
public int c7; // peopleFilter: UNSURE: third tab value of the people page
public int d7; // micState: copy of d1.t, 1 = muted
public boolean e7; // friendPicker: selection of friends is open
public boolean f7; // micMuted: d7 == 1
public boolean g7; // chatOpen: chat with z7 is open
public boolean h7; // partyMenuOpen: UNSURE: menu of the party page
public boolean i7; // partyAddOpen: "pty:add" panel is open
public boolean j7; // inCall: copy of d1.u
public boolean k7; // chatInfoOpen: "chat:info" panel is open
public boolean l7; // chatNewOpen: "chat:new" panel is open
public boolean m7; // chatEmojiOpen: UNSURE: reaction or emoji row of the chat
public boolean n7; // chatScrollEnd: chat must scroll to the end
public float o7; // chatScroll: scroll position of the chat
public float p7; // chatScrollMax: largest chat scroll
public double q7; // no use found outside the constructor
public final ExecutorService r7; // castExecutor: one thread for the pictures of a shared screen
public final AtomicBoolean s7; // castBusy: a picture is being packed
public byte[] t7; // castPixels: raw picture bytes
public int[] u7; // castInts: picture as int pixels
public Bitmap v7; // castBitmap: bitmap for the JPEG
public final ByteArrayOutputStream w7; // castStream: JPEG bytes
public volatile long x7; // castLastTime: uptime of the last picture (24 or 55 ms apart)
public volatile long y7; // castLastSend: uptime of the last sent picture (33 ms apart)
public String z7; // chatFriend: user id of the open chat
public String A7; // partyId: copy of d1.q
public String B7; // peopleSearch: search text of the people page
public String C7; // friendMenu: user id whose menu is open
public String D7; // friendProfile: user id of the open friend page
public String E7; // selectedFriend: user id of the opened row
public final HashMap F7; // chatMessages: messages per user id (e2 reads the lists)
public final HashMap G7; // avatarCache: avatar bitmaps per user id
public boolean H7; // quickRepliesOpen: row with the quick replies ma is open
public final HashSet I7; // selectedFriends: user ids picked in e7
public int J7; // i2Selection: UNSURE: selected index in I2, -1 = none
public String K7; // renameTarget: UNSURE: text target that E4 clears
public String L7; // dialogText: UNSURE: text that E4 stores

// Accounts
public boolean M7; // loginOpen: login form
public boolean N7; // registerOpen: UNSURE: form in B and D2
public String O7; // loginName: user name without @
public String P7; // loginPassword: typed password, only in memory
public String Q7; // loginStatus: status line
public boolean R7; // loginError: status is an error (colour 0xFFFF5B5B)
public boolean S7; // loginBusy: request runs
public boolean T7; // restoreOpen: second form (restore or password)
public String U7; // restorePassword: typed password, only in memory
public String V7; // restoreStatus: status line
public boolean W7; // restoreError: status is an error
public boolean X7; // restoreBusy: request runs
public final ArrayList Y7; // accounts: local accounts (A4)
public boolean Z7; // accountsLoaded: p3 has read them
public String a8; // activeAccountId: "admin" = first account, pref "active_account_id"
public boolean b8; // accountListOpen: account list is open
public boolean c8; // profileMoreOpen: "prof:more" menu
public boolean d8; // accountPickerOpen: account panel of the profile page
public boolean e8; // accountAddOpen: UNSURE: form to add an account
public boolean f8; // accountEditOpen: UNSURE: second form of D2
public int g8; // accountMenu: index of the account with an open menu, -1 = none
public String h8; // accountNewName: typed name
public int i8; // accountNewAvatar: chosen colour or avatar, 3
public boolean j8; // photoPickerOpen: picker for the profile photo
public volatile List k8; // photoFiles: files of the picker
public final HashMap l8; // photoThumbs: thumbnail per path

// Avatar editor
public float m8; // avatarRotation: rotation of the avatar
public boolean n8; // avatarExitDialog: question before closing
public boolean o8; // avatarSavedDialog: UNSURE: second dialog
public int p8; // avatarMode: 0 = first list (oa), else style list (pa)
public int q8; // avatarCategory: index in oa or pa
public int r8; // avatarSubTab: 0 shape, 1 colour
public float s8; // avatarScroll: scroll position
public float t8; // avatarScrollMax: largest scroll
public float u8; // avatarSideScroll: scroll of the categories
public float v8; // avatarSideScrollMax: largest scroll of the categories
public final Bitmap[] w8; // avatarPresetThumbs: 32 preset pictures
public volatile boolean x8; // avatarPresetsLoading: M4 has started
public volatile boolean y8; // avatarPresetsLoaded: pictures are ready
public int[] z8; // avatarSaved: 15 avatar values at the start, [4] = scale in percent
public D4 A8; // avatarReturnPage: page before the editor
public boolean B8; // avatarReturnOpen: window was open before
public boolean C8; // avatarReturnMenu: menu was open before
public final ArrayList D8; // avatarUndo: undo list
public final ArrayList E8; // avatarRedo: redo list

// Keyboard
public int F8; // keyboardPage: 0 letters, 1 symbols, 2 more symbols, 3 emoji
public boolean G8; // capsLock: shift stays on
public double H8; // lastShiftTime: F1 of the last shift; again within 0.45 s = caps lock
public final StringBuilder I8; // mirrorText: copy of the typed text for a web page or PC
public final LinkedHashSet J8; // learnedWords: words that the user typed
public boolean K8; // launchAsImmersive: UNSURE: F4 opens the app in a window only when this is false

// Files
public int L8; // filesTab: index in Pa
public int M8; // filesSort: index in Ra: 0 newest, 1 oldest, 2 largest, 3 smallest, 4 name
public int N8; // filesFilter: index in Sa, 0 = all
public int O8; // filesMenu: open menu of the files page
public boolean P8; // filesListView: list instead of tiles
public String Q8; // filesSearch: search text
public File R8; // filesFolder: open folder
public File S8; // filesSelected: selected file
public File T8; // filesRename: file that is renamed
public File U8; // filesDelete: file of the delete question
public File V8; // filesPreview: UNSURE: file of the second dialog (G1)
public RectF W8; // filesMenuRect: place of the menu
public List X8; // filesMedia: media list
public Bitmap Y8; // mediaBitmap: large picture of the open item
public File Z8; // mediaFile: file of Y8

// App pages, browser view
public final HashMap a9; // appBanners: image per app (z0)
public final HashMap b9; // webImages: image per address (Z2)
public final HashSet c9; // webImagesRequested: addresses already requested
public final HashMap d9; // appInfoA: UNSURE: app data per package (j5)
public final HashMap e9; // appInfoB: UNSURE: app data per package (j5)
public f0 f9; // browser: browser engine
public volatile int g9; // browserPanel: panel of the browser
public int h9; // browserLayout: window layout of the browser: 0 normal, 1 and 2 use o1
public float i9; // browserZoom: width factor, 1.0
public boolean j9; // theaterView: theatre view of the browser
public final ExecutorService k9; // suggestExecutor: one thread for address suggestions
public volatile String l9; // suggestQuery: last asked text
public volatile List m9; // suggestions: suggestions for l9
public final ConcurrentHashMap n9; // suggestCache: suggestions per text

// Store
public int o9; // storeCategory: tab of the store, 6 = itch.io
public int p9; // storeDetailTab: tab of the item page
public int q9; // storeShot: index of the screenshot
public boolean r9; // storeTextOpen: long description is open
public int s9; // storeFilterOpen: open filter list, -1 = none
public int t9; // storeFilter1: 0 = all
public int u9; // storeFilter2: 0 = all
public int v9; // storeFilter3: 0 = all
public int w9; // storeFilter4: 0 = all
public int x9; // storeFilter5: 0 = all
public String y9; // storeQuery: search text
public H5 z9; // storeItem: open item
public final HashMap A9; // storeRatings: UNSURE: values per item (G7)
public Bitmap B9; // storeVideoBitmap: 1280 x 720 video picture
public Canvas C9; // storeVideoCanvas: canvas of B9
public int[] D9; // storeVideoPixels: 0xE1000 = 921600 pixels
public String E9; // storeVideoUrl: video in B9
public volatile String F9; // guardianMode: "Stationary" or "Roomscale"
public volatile boolean G9; // guardianBusy: UNSURE: request of d6 runs
public double H9; // no use found outside the constructor

// Static
public static final int[] I9; // PANEL_W: width of panel 0..7
public static final int[] J9; // PANEL_H: height of panel 0..7
public static final float[] K9; // PANEL_METRES: width of panel 0..7 in metres
public static final int[] L9; // WINDOW_PANELS: panels of the three windows
public static final z4[] M9; // MENU_VERSIONS: menu versions: number, long name, short name, description
public static final int[] N9; // MENU_VERSION_ORDER: order on the version page
public static final float[] O9; // REFRESH_RATES: refresh rates in Hz, index 0 = default 90
public static final Object[][] P9; // DESKTOP_SHORTCUTS: {id, name, icon number, page}
public static final int[] Q9; // AUTO_SLEEP_SECONDS: choices of the auto sleep time
public static final int[][] R9; // APP_GRADIENTS: two colours per app tile without picture, v44
public static final int[][] S9; // APP_GRADIENTS_V57: the same for v57
public static final String[] T9; // DOCK_ICONS: icon names of folders and pages
public static final int[][] U9; // AVATAR_GRADIENTS: two colours per profile colour
public static final String[] V9; // ENV_NAMES: names of the 12 built-in environments
public static final String[] W9; // LIBRARY_FILTERS: library filters (Y1)
public static final String[] X9; // LIBRARY_SORTS: library sorts (Z1)
public static final z4[] Y9; // DOCK_FOLDERS: {id, name, icon number, package names}
public static volatile J4 Z9; // instance: current shell
public static volatile long aa; // ignoreFocusUntilMs: wall time until which a permission window may take the focus
public static volatile long ba; // permissionShownMs: wall time at which the permission window opened
public static final String[] ca; // ENV_IDS: folder names of V9 in assets/env
public static final Pattern da; // VRSHELL_PID: finds the process number of com.oculus.vrshell in a log line
public static final String[] ea; // TIMEZONE_IDS: time zones, "" = system
public static final String[] fa; // TIMEZONE_NAMES: names of ea
public static final String[] ga; // MONTHS: month names
public static final String[] ha; // WEEKDAYS: weekday letters, Sunday first
public static final String[][] ia; // RIFT_APPS: Rift only: built-in apps
public static final String[][] ja; // SETTINGS_V44: settings categories {title, subtitle, icon, id}
public static final String[][] ka; // SETTINGS_V57: settings categories {title, subtitle, icon, category, sub page}
public static final G4[][] la; // SETTINGS_PAGES: sub pages per category; line codes H header, I info, T switch, C choice, S slider, A action, D text, X own drawing
public static final String[] ma; // QUICK_REPLIES: chat quick replies
public static final String[] na; // REACTIONS: chat reactions
public static final String[] oa; // AVATAR_CATEGORIES: categories of the avatar
public static final String[] pa; // AVATAR_STYLE_CATEGORIES: categories of clothes and presets
public static final int[] qa; // AVATAR_IDS_A: avatar ids, first group
public static final int[] ra; // AVATAR_IDS_B: avatar ids, second group
public static final int[] sa; // SKIN_COLORS: skin colours, 0 = original
public static final int[] ta; // HAIR_COLORS: hair colours
public static final int[] ua; // OUTFIT_COLORS: outfit colours
public static final int[] va; // EYE_COLORS: eye colours
public static final String[] wa; // BODY_NAMES: body types
public static final float[] xa; // BODY_SCALES: scale of each body type
public static final String[] ya; // FACE_NAMES: face shapes
public static final String[] za; // BROW_NAMES: eyebrows
public static final String[] Aa; // EYE_NAMES: eye shapes
public static final String[] Ba; // LASH_NAMES: eyelashes
public static final String[] Ca; // NOSE_NAMES: noses
public static final String[] Da; // MOUTH_NAMES: mouths
public static final String[] Ea; // MARK_NAMES: face marks
public static final String[] Fa; // LINE_NAMES: face lines
public static final String[] Ga; // FACIAL_HAIR_NAMES: facial hair
public static final String[][] Ha; // KEYS_LETTERS: v44/v50 letters; "main TAB second"; codes start with a section sign
public static final String[][] Ia; // KEYS_URL: v44/v50 letters for an address
public static final String[][] Ja; // KEYS_SYMBOLS: v44/v50 symbols
public static final String[][] Ka; // KEYS_SYMBOLS2: second symbols, also v57
public static final String[][] La; // KEYS_EMOJI: emoji, also v57
public static final String[] Ma; // SUGGEST_WORDS: 369 words for the suggestions
public static final String[][] Na; // KEYS_V57_LETTERS: v57 letters
public static final String[][] Oa; // KEYS_V57_SYMBOLS: v57 symbols
public static final String[] Pa; // FILES_TABS: tabs of the files page
public static final String[] Qa; // FILES_TAB_ICONS: icons of Pa
public static final String[] Ra; // FILES_SORTS: sorts (M8)
public static final String[] Sa; // FILES_FILTERS: filters (N8)
