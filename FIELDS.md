# Fields of o/J4 (Shell)

Suggested names for the 617 fields. "UNSURE" marks a meaning that is only derived from a few uses. "no use found" means that no method reads the field.

## Values that other parts need

- Look: `r` 0 v44, 1 v57, 2 v17, 3 v1, 4 Home 1.0, 5 Rift Core 2.0, 6 SteamVR, 7 v50. Tests: `C4()` = 1, `A4()` = 2, `z4()` = 3, `q4()` = 4, `u4()` = 5, `x4()` = 6, `B4()` = 7, `v4()` = 4 or 5, `h5()` = 1 or 7.
- Light mode: pref `theme` = 1. High contrast: pref `high_contrast`.
- Panels (width x height): 0 loading 1024x1024, 1 dock 1440x420, 2 main window 1920x1280, 3 keyboard 1280x624, 4 and 5 side windows 1920x1280, 6 toast 960x176, 7 call bar 680x188. Window slots 0, 1, 2 = panels 2, 4, 5.
- Page (enum `D4`): a library, b quick, c settings, d app page, e share, f profile, g resume, h welcome, i files, j notifications, k explore, l browser, m guardian, n people, o store, p avatar, q plugin, r connections, s PC.
- Window slot (`I4`): a page, b open, c flag, d animation, e scrollY, f scrollMax, g sideScrollY, h sideScrollMax, i open time, j settings category, k settings sub page, l dropdown, m open media, n width, o height, p current item, q dropdown id, r dropdown rect. `u0(slot)` loads a slot into the fields, `g8()` writes them back.
- Hit region (`F4`): a panel, b rect, c id, d second key text, e click, f long press, g slider callback, h slider value (-1 = none), i drag callback, j grab region, k grab bar, o key repeat.
- Helpers: `z6` fill round rect, `C5` stroke round rect, `f8` draw text, `M1` draw icon, `i6` add hit region, `a4(id)` hovered, `Z3(panel, id)` hover amount, `T5(panel, id)` press scale, `w0` button, `X4` text width, `O7` shorten at start, `C6(color, f)` multiply alpha, `K4(t, a, b)` mix colours, `D6` scale rect, `h3` ease out, `R4(panel)` mark dirty, `U6` toast, `Z7`/`p5` open page, `E3(page)` slot of a page, `v3` background mode, `w3` environment name.
- Name collisions: some fields have the name of a class or method (`R4`, `J4`, `T4`, `u0`, ...). In Java `this.R4` is the field and `this.R4(1)` the method.


## Theme colours (ARGB, all set by k0 = applyThemeColors)

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| a | int | colWindow | background of the main window |
| b | int | colWindow2 | second window background (equal to a in v44 and in light v57 and v50) |
| c | int | colRaised | raised surface, search field |
| d | int | colSidebar | side bar, darker background |
| e | int | colControl | normal fill of buttons, cards and controls |
| f | int | colText | primary text and icons |
| g | int | colTextSecondary | secondary text |
| h | int | colTextMuted | muted text, placeholder |
| i | int | colAccent | accent (blue), active control |
| j | int | colAccentBright | bright accent, cursor, hover of accent |
| k | int | colBorder | border and divider line |
| l | int | colHoverOverlay | overlay drawn over a hovered control |
| m | int | colCard | card or pill |
| n | int | colTooltip | tooltip, dark panel |
| o | int | colControl2 | secondary control |
| p | int | colWindowBar | window bar and dock |
| q | int | colToggleOff | switch in the off position, slider track |

## Menu version and per-version page state

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| r | int | menuVersion | active look, pref "menu_ver", 0..7: 0 v44, 1 v57, 2 v17, 3 v1, 4 Home 1.0, 5 Rift Core 2.0, 6 SteamVR, 7 v50 |
| s | boolean | phoneMode | runs on a phone instead of a headset (MainActivity.setPhoneMode) |
| t | int | v17LibraryTab | v17 library (Y1): selected filter, start value 1 |
| u | int | v17SettingsTab | v17 and v1 settings (H2): selected tab |
| v | int | v17BrowserTab | UNSURE: v17 browser (r1): selected item of its list |
| w | boolean | v17SettingsFlag | UNSURE: v17 and v1 settings (H2): flag checked next to an open choice popup |
| x | int | v1DockTab | UNSURE: v1 dock (y1): selected item |
| y | int | v1LibraryTab | v1 library (X1): selected item of the list |
| z | int | v1BrowserTab | UNSURE: v1 browser (q1): selected item of its list |
| A | int | v1DockMode | UNSURE: v1 dock (y1): <= 0 area starts at y 96, otherwise at y 4 |
| B | int | v1OpenItem | UNSURE: v1 files page (I1, a2): open item, -1 = none |
| C | int | home1SocialTab | Home 1.0 social page (K1): 0 friends ("h1soc:fr"), 1 requests ("h1soc:rq") |
| D | int | home1LibraryFilter | Home 1.0 library (T1): filter |
| E | int | home1LibrarySort | UNSURE: Home 1.0 library (T1): second choice, start value 1 |
| F | int | home1LibraryPage | Home 1.0 library (T1): page number, 16 apps per page |
| G | int | home1StoreFilter | Home 1.0 store (V2): filter |
| H | int | home1StorePage | Home 1.0 store (V2): page number, 6 items per page |
| I | int | home1StoreItem | Home 1.0 store (V2): shown item, "n of m" |
| J | int | home1StoreTab | Home 1.0 store (V2): tab of the item, 0 or 1 |
| K | int | home1SettingsItem | Home 1.0 settings (E2): open part, -1 = none |
| L | int | riftLibraryFilter | Rift library (W1): filter 0..4; V also sets it to 0 |
| M | int | riftLibrarySort | Rift library (W1): 0 "Recent", otherwise "A-Z" |
| N | int | riftSettingsCycle | UNSURE: Rift settings (F2): value that I4 cycles 0, 1, 2 |
| O | int | riftSettingsCategory | Rift settings (F2): category 0..8 |
| P | int | riftExploreOffset | Rift explore (L1): offset in the carousels |
| Q | int | riftDockMode | UNSURE: Rift dock (x1): 0 = normal |
| R | int | riftStoreTab | Rift store (W2): tab |
| S | int | riftPeopleTab | Rift people page (l2): tab 0..3 |
| T | int | riftLibraryItem | Rift library (W1): selected item, -1 = none |
| U | boolean | riftUniversalMenu | Rift only: universal menu shown (Z0) |
| V | boolean[] | windowFlags | UNSURE: one flag per window slot, used by a2 and y2 |
| W | int | steamSettingsTab | SteamVR settings (G2): tab 0..3 |
| X | int | steamPeopleTab | SteamVR people page (m2): tab 0..3 |
| Y | HashMap | - | no use found outside the constructor |
| Z | long | - | no use found outside the constructor |

## Left-out themes (Rift, SteamVR) and their state

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| a0 | float | steamAnim | UNSURE: animation value used by a2, n5 and q |
| b0 | float | - | no use found outside the constructor |
| c0 | n1 | startupVideo | startup video player |
| d0 | v5 | steamWebView | SteamVR only: game/web bridge v5; B7 returns it |
| e0 | long | steamWaitStart | uptime at which A7 started to wait |
| f0 | boolean | steamWaitActive | flag in A7 |
| g0 | int | steamDashTab | SteamVR only: dashboard tab |
| h0 | int | steamPage | SteamVR only: page or category in X2 |
| i0 | int | steamSelection | SteamVR only: selected item in X2 |
| j0 | ArrayList | steamList | SteamVR only: items in X2 |
| k0 | String | steamPendingPackage | UNSURE: package kept by p5 and cleared by n5 |
| l0 | int | steamSubTab | SteamVR only: sub tab in X2 |
| m0 | boolean | steamPerfOverlay | pref "st_perf_overlay" |
| n0 | boolean | steamMotionSmoothing | pref "st_motion_smooth" |
| o0 | boolean | steamFadeGrid | pref "st_fade_grid" (default true) |
| p0 | boolean | steamSupersample | pref "st_supersample" (default true) |
| q0 | boolean | steamCustomResolution | pref "st_custom_res" |
| r0 | int | steamOverlayQuality | pref "st_overlay_qual" |
| s0 | boolean | steamLegacyReprojection | pref "st_legacy_reproj" |
| t0 | int | steamEnvIndex | pref "steam_env_idx" (default 11) |
| u0 | boolean | steamLogosChecked | r3 has read the Steam logos once |
| v0 | HashMap | steamIcons | icon cache of O2 (SteamVR) |
| w0 | Typeface | steamFontRegular | SteamVR: steam/fonts/MotivaSans-Regular.ttf |
| x0 | Typeface | steamFontMedium | SteamVR: steam/fonts/MotivaSans-Medium.ttf |
| y0 | Typeface | steamFontBold | SteamVR: steam/fonts/MotivaSans-Bold.ttf |
| z0 | Bitmap[] | steamBitmaps | 8 bitmaps loaded by q3 |
| A0 | boolean | steamBitmapsLoading | q3 has started |
| B0 | HashMap | bitmapCacheP3 | image cache of P3 |
| C0 | HashMap | bitmapCacheO3 | image cache of O3 |
| D0 | Paint | steamBitmapPaint | paint of O2 |
| E0 | Typeface | riftFontRegular | Rift: rift2/fonts/OculusSans-Regular.ttf |
| F0 | Typeface | riftFontMedium | Rift: rift2/fonts/OculusSans-Medium.ttf |
| G0 | Typeface | riftFontBold | Rift: rift2/fonts/OculusSans-Bold.ttf |
| H0 | Bitmap | profileAvatarRender | UNSURE: bitmap shown on the profile page r2 |
| I0 | long | lastQ6Time | time limit of 280 ms in Q6 |
| J0 | int | steamOverlayState | UNSURE: SteamVR dashboard state, 101 = browser overlay, 1 = start value |
| K0 | boolean | g7Started | g7 ran once |
| L0 | boolean | lastMenuOpenSent | last I1 that g7 reported |
| M0 | boolean | lastKeyboardOpenSent | last D3 that g7 reported |
| N0 | double | g7NextTime | next time (in F1 seconds) for the check in g7 |

## Avatars, launch image

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| O0 | ConcurrentHashMap | avatarBitmaps | avatar bitmaps per user id (concurrent) |
| P0 | ConcurrentHashMap | avatarIdToUser | number of an "/avatars/...png" path to user id |
| Q0 | String | lastLaunchedPackage | UNSURE: package of h4 and F4, cleared when used |
| R0 | int | launchResult | UNSURE: value from n0 that h4 receives |
| S0 | int | l7State | UNSURE: set to 2 by l7 |
| T0 | D4 | pendingPage | page that p5 opens after a delay (i5.run reads it) |
| U0 | double | pendingPageTime | F1 when T0 was set |
| V0 | boolean | f7Busy | f7 is running |
| W0 | boolean | z5Pending | z5 asks g7 for an update |

## Main objects

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| X0 | Activity | activity | host activity |
| Y0 | V4 | sounds | sound player; g(name) plays, f(volume, name, flag) plays with volume |
| Z0 | t | apps | installed apps and media session |
| a1 | SharedPreferences | prefs | SharedPreferences "v40shell" |
| b1 | AudioManager | audioManager | system audio |
| c1 | o0 | capture | screenshot, recording, casting |
| d1 | T4 | social | friends, party and chat client |
| e1 | R4 | partyInvite | current invitation (copy of d1.s) |
| f1 | String | partyHost | host of the party (copy of d1.r) |

## Surfaces (index = panel 0..7)

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| g1 | Bitmap[] | surfaceBitmaps | one bitmap per panel, size I9 x J9 |
| h1 | Canvas[] | surfaceCanvases | canvas of each bitmap |
| i1 | List[] | hitLists | hit regions (F4) per panel, filled while drawing |
| j1 | HashMap | iconCache | drawables of b4, key "v57:" or "v40:" + name |
| k1 | int | dirtyMask | bit per panel that must be drawn again (R4 sets it); 255 at start |
| l1 | int[][] | lastPixels | last uploaded pixels per panel |
| m1 | int[] | tempPixels | pixel buffer for the comparison |
| n1 | Object | uploadLock | lock for o1, p1, q1, U4, V4, W4 |
| o1 | int | uploadMask | bit per panel with new pixels for the renderer |
| p1 | int[] | uploadTop | first changed row per panel |
| q1 | int[] | uploadBottom | last changed row per panel |
| r1 | float | - | no use found |
| s1 | float | - | no use found |
| t1 | float | hapticCounter | r6 adds 1 for each vibration |
| u1 | float | hapticHand | hand or panel of the vibration |
| v1 | float | hapticStrength | strength of the vibration |
| w1 | Paint | fillPaint | shared fill paint |
| x1 | Paint | bitmapPaint | shared bitmap paint |
| y1 | TextPaint | textPaint | shared text paint |
| z1 | Typeface | fontRegular | regular font of the active look (j0 sets it) |
| A1 | Typeface | fontMedium | medium font of the active look |
| B1 | Typeface | v57FontRegular | OptimisticText-Regular |
| C1 | Typeface | v57FontMedium | OptimisticText-Medium |
| D1 | Typeface | v57FontBold | OptimisticText-Bold |
| E1 | float | drawOffsetY | vertical offset that i6 adds to each hit region |

## Menu state

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| F1 | double | time | shell clock in seconds |
| G1 | boolean | running | world is ready, home runs |
| H1 | boolean | - | no use found |
| I1 | boolean | menuOpen | menu is visible (over home, game or passthrough) |
| J1 | boolean | menuRecenter | menu must be placed in front of the user again |
| K1 | boolean | windowOpen | window of the current slot is open (copy of I4.b) |
| L1 | boolean | passthroughAvailable | passthrough works; v3 needs it |
| M1 | boolean | skipBoot | start without the boot screen |
| N1 | float | menuAnim | opening of the menu 0..1 |
| O1 | float | windowAnim | opening of the current window 0..1 (copy of I4.d) |
| P1 | float | worldFade | UNSURE: brightness of home, l5 sets 1 |
| Q1 | float | keyboardAnim | opening of the keyboard 0..1; input works from 0.6 |
| R1 | D4 | page | page of the current slot (copy of I4.a) |
| S1 | z4 | currentItem | folder or app entry z4 of the app page (copy of I4.p) |
| T1 | int | windowWidth | width of the current window (copy of I4.n), 1536 |
| U1 | int | windowHeight | height of the current window (copy of I4.o), 960 |
| V1 | long | lastScrollTick | uptime of the last scroll sound or vibration |
| W1 | int | settingsCategory | open settings category, -1 = list (copy of I4.j) |
| X1 | int | settingsSub | open settings sub page (copy of I4.k) |
| Y1 | int | libraryFilter | index in W9, pref "lib_filter_def" |
| Z1 | int | librarySort | index in X9, pref "lib_sort_def" |
| a2 | int | openDropdown | number of the open dropdown, 0 = none (copy of I4.l) |
| b2 | int | hoverPanel | panel under the pointer, -1 = none |
| c2 | int | - | no use found |
| d2 | int | choiceDefault | default index of the choice popup |
| e2 | String | choicePref | pref name of the open choice popup, null = closed |
| f2 | String[] | choiceOptions | texts of the choice popup |
| g2 | RectF | choiceRect | place of the choice popup |
| h2 | float | scrollY | scroll position (copy of I4.e) |
| i2 | float | scrollMax | largest scroll position (copy of I4.f) |
| j2 | float | libraryDetailScroll | UNSURE: scroll value used by the library T1 |
| k2 | float | scrollTarget | target of a smooth scroll, -1 = none |
| l2 | float | sideScrollY | scroll position of the side list (copy of I4.g) |
| m2 | float | sideScrollMax | largest side scroll (copy of I4.h) |
| n2 | float | dragLastY | last pointer y while scrolling by drag |
| o2 | float | dragStartScroll | scroll value at the start of the drag |
| p2 | float | brightnessDim | dimming of the picture, 1 - p2 is the brightness slider |
| q2 | float | toastAnim | toast visibility 0..1 |
| r2 | boolean | - | no use found |
| s2 | String | inputTarget | field that gets the typed text: "search", "url", "web", "wifi_pass", "setup_pass", "login_pass", "acct_pass", "file_rename", ... |
| t2 | String | toastText | current toast, null = none |
| u2 | String | dropdownId | id of the open menu (copy of I4.q) |
| v2 | String | lastLaunched | package that was launched last |

## Pointer and animation

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| w2 | String | hoverId | id of the hit region under the pointer |
| x2 | String | prevHoverId | region that the pointer left |
| y2 | String | pressId | region of the press animation |
| z2 | int | prevHoverPanel | panel of x2 |
| A2 | int | pressPanel | panel of y2 |
| B2 | int | grabbedPanel | panel that is moved, -1 = none |
| C2 | float | hoverAnim | fade-in of w2, 0..1 |
| D2 | float | prevHoverAnim | fade-out of x2, 1..0 |
| E2 | float | pressAnim | press scale animation, 0..1 |
| F2 | float | tooltipAnim | fade-in of the tooltip (d8) |
| G2 | float | dockAnim | UNSURE: animation of the v57 dock (A1) |
| H2 | float | pageAnim | page change animation, 1 = finished |
| I2 | double | lastHoverSound | F1 of the last hover sound (at least 0.3 s apart) |
| J2 | float[] | windowGrabAnim | UNSURE: animation per window grab bar |
| K2 | float | dockGrabX | pointer x on the dock grab bar, -1 = none |
| L2 | float | keyboardGrabX | pointer x on the keyboard grab bar, -1 = none |
| M2 | float[] | windowGrabX | pointer x on each window grab bar |
| N2 | RectF | keyboardRect | visible board on panel 3, used for pointer tests |
| O2 | RectF | keyboardGrabRect | grab bar region on panel 3 |
| P2 | HashMap | toggleTarget | switch state per id (Y7) |
| Q2 | HashMap | toggleAnim | switch animation per id (Y7) |
| R2 | HashMap | dockHoverAnim | hover animation per dock id |
| S2 | HashMap | keyPressAnim | press animation per key id (1 to 0), v57 keyboard |
| T2 | HashMap | keyHoverAnim | hover animation per key id, v57 keyboard |

## Launch flow

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| U2 | String | runningPackage | package that is open behind the menu |
| V2 | String | launchingPackage | package that is being started |
| W2 | OverlayActivity | overlayActivity | menu over a running game |
| X2 | boolean | hasFocus | UNSURE: activity has the window focus |
| Y2 | long | lastHomeTime | uptime of the last return to home |
| Z2 | long | lastReturnTime | uptime used by a1 (250 ms limit) |
| a3 | long | lastLaunchTime | uptime of the last launch (650 ms limit) |
| b3 | Handler | handler | main thread handler |
| c3 | AtomicInteger | launchCounter | number of the launch, cancels old delayed work |
| d3 | AtomicBoolean | focusCheck | one focus check at a time |
| e3 | long | lastSystemReturn | uptime, 450 ms limit in Z4 |
| f3 | long | lastHomeButton | uptime of the home button (1200 ms limit) |
| g3 | long | lastU3Time | uptime of the last quick return in U3 |
| h3 | String | relaunchPackage | package to start again after a quick return |
| i3 | long | relaunchTime | uptime of h3 (1500 ms limit) |
| j3 | boolean | gameInFront | a launched app is in front |
| k3 | String | gamePackage | package of that app |
| l3 | double | toastStart | F1 at which the toast started |
| m3 | double | toastEnd | F1 at which the toast ends |

## Press and drag

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| n3 | F4 | pressedHit | hit region that was pressed |
| o3 | F4 | hoveredScrollHit | UNSURE: region of kind F4.j (grab) under the pointer |
| p3 | double | pressTime | F1 of the press; 0.45 s = long press |
| q3 | double | nextRepeat | F1 of the next key repeat, first after 0.36 s |
| r3 | boolean | sliderDrag | UNSURE: slider is being dragged |
| s3 | boolean | scrollDrag | UNSURE: list is being dragged |
| t3 | boolean | longPressDone | long press has run, skip the click |
| u3 | boolean | browserDragging | browser pointer moved more than 28 px |
| v3 | float | browserX | pointer x in the page |
| w3 | float | browserY | pointer y in the page |
| x3 | float | browserDownX | x of the last press in the page |
| y3 | float | browserDownY | y of the last press in the page |
| z3 | float | browserMenuX | x of the browser context menu (n1) |
| A3 | float | browserMenuY | y of the browser context menu (n1) |
| B3 | double | browserDownTime | F1 of the last press in the page |
| C3 | String | browserMenuUrl | text or link of the browser context menu, null = closed |
| D3 | boolean | keyboardOpen | keyboard is shown |
| E3 | boolean | triggerDown | trigger is held |
| F3 | boolean | dragStarted | pointer moved far enough to be a drag (26 or 48 px) |
| G3 | boolean | shift | next letter is a capital |
| H3 | boolean | windowFlag | copy of I4.c |
| I3 | boolean | grabbing | a grab bar is held |
| J3 | boolean | - | no use found |
| K3 | RectF | dropdownRect | place of the open menu (copy of I4.r) |
| L3 | StringBuilder | typedText | text of the current input field |
| M3 | I4[] | slots | the three windows (main, left, right) |
| N3 | int | currentPanel | panel that is drawn now = L9[O3] |
| O3 | int | currentSlot | slot loaded by u0 |
| P3 | int | openMedia | index of the open photo or video, -1 = none (copy of I4.m) |
| Q3 | int | captureMode | 0 none, otherwise countdown of a photo or video |
| R3 | int | captureResult | UNSURE: set to -1 by P7 |
| S3 | double | pageOpenTime | F1 at which the page opened (copy of I4.i) |
| T3 | double | captureStart | F1 at which the countdown of 3 s started |
| U3 | N1 | gallery | photos and videos |
| V3 | I5 | store | store data |
| W3 | v0 | controllers | controller battery and state |
| X3 | M1 | videoPlayer | player of the gallery |
| Y3 | boolean | resumed | activity is in front |
| Z3 | String | inGamePackage | menu was opened over this package (extra "metulas_in_game") |

## System state, install of originals

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| a4 | String | busyText | text of a running install, null = none |
| b4 | int | batteryLevel | headset battery in percent, -1 = unknown |
| c4 | boolean | batteryCharging | headset is charging |
| d4 | q4 | batteryReceiver | ACTION_BATTERY_CHANGED |
| e4 | long | installWatchUntil | wall time + 120000 ms set by k4; an install that ends before it brings the shell back to the front |
| f4 | long | systemWindowUntil | wall time until which a system window may take the focus; the receivers and focusChanged check it |
| g4 | q4 | packageReceiver | package added, removed, replaced |
| h4 | q4 | installReceiver | INSTALL_STATUS |
| i4 | float[] | versionSwitch | render values while the look changes, null = no change |
| j4 | Thread | shellThread | thread "metulas-shell" |
| k4 | float[][] | panelPositions | position x, y, z of the three spatial panels |
| l4 | f | androidApp | Android app shown in a window (f) |
| m4 | int | androidAppPanel | panel of that app |
| n4 | boolean | androidAppTouch | a touch is sent to that app |
| o4 | float | androidAppX | pointer x in the app |
| p4 | float | androidAppY | pointer y in the app |
| q4 | File | originalApk | APK of an original that must be installed |
| r4 | String | originalPackage | package of that original |
| s4 | String | originalName | name of that original |
| t4 | File[] | originalFiles | APK files waiting for the install (b0 uses them) |
| u4 | boolean | uploadReady | Y5 has new pixels |
| v4 | float | stickScroll | scroll speed of the stick, -p5 * 1500 |
| w4 | float | stickSideScroll | side scroll speed of the stick, -p5 * 1400 |
| x4 | int[] | surfaceVersions | version number per panel |
| y4 | Paint | greyPaint | paint with a colour filter for not installed apps |

## Browser surface, render thread

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| z4 | boolean | browserFullscreen | browser video is full screen |
| A4 | SurfaceTexture | browserTexture | SurfaceTexture of the page |
| B4 | Surface | browserSurface | Surface of A4 |
| C4 | boolean | browserRedraw | page must be drawn again |
| D4 | int | browserFrames | number of extra frames to draw (14 after resume) |
| E4 | AtomicBoolean | browserFrameReady | UNSURE: new browser frame flag |
| F4 | Bitmap | launchImage | image shown while an app starts |
| G4 | String | launchImagePackage | package of F4 |
| H4 | long | lastResume | uptime of the last resume (120 ms limit) |
| I4 | boolean | forceRender | renderer must send new values |
| J4 | m3 | ringRunnable | delayed check for the headset window link |
| K4 | float | refreshRate | display rate in Hz |
| L4 | Object | threadLock | lock of the shell thread |
| M4 | float | pendingTime | seconds the shell thread must still simulate |
| N4 | float[][] | pointerQueue | 64 pointer samples with 5 values |
| O4 | int | pointerQueueCount | number of samples in N4 |
| P4 | ArrayList | threadTasks | tasks for the shell thread |
| Q4 | AtomicInteger | uploadResult | bits that o6 takes |
| R4 | float[] | renderParams | 51 values for the native renderer: [13] environment number u3(), [47] to [50] = n3(null), i3(null), k3(null), m3(); start values in 001__init_ |
| S4 | float[] | solidRects | 144 values: solid areas for the renderer |
| T4 | boolean | threadRunning | shell thread runs |
| U4 | int | uploadMask2 | second upload mask (menu over a game) |
| V4 | int[] | uploadTop2 | first changed row for U4 |
| W4 | int[] | uploadBottom2 | last changed row for U4 |
| X4 | boolean | firstUpload | X5 runs once |

## Environments and ambient

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| Y4 | String[][] | customEnvs | imported environments {folder, name}, index from 12 |
| Z4 | Bitmap[] | envThumbs | thumbnail per environment |
| a5 | boolean[] | envThumbsLoading | thumbnail was requested |
| b5 | boolean | envInfoLoaded | environment data is loaded |
| c5 | boolean[] | envHasSound | environment has ambient.ogg |
| d5 | e | ambient | ambient sound player |
| e5 | boolean | resumedOnce | l5 (resume) has run |
| f5 | boolean | envInfoLoading | Q4 has started |
| g5 | P2 | setup | setup wizard (P2) |
| h5 | L2 | powerMenu | power menu, boot and shutdown (L2) |
| i5 | s1 | guardian | guardian setup (s1) |
| j5 | boolean | openedByOverlay | Q5 opened the menu itself |
| k5 | int | setupPage | page of a two-page setup text (0 or 1) |
| l5 | long | lastSystemButton | uptime, 450 ms limit in Y4 |
| m5 | C4 | hitDrag | C4 callback that gets down, move and up |
| n5 | int | hitDragPanel | panel of m5 |
| o5 | float | hitDragOffsetX | offset from panel to C4 coordinates, x |
| p5 | float | hitDragOffsetY | offset from panel to C4 coordinates, y |
| q5 | float | hitDragX | last x sent to m5 |
| r5 | float | hitDragY | last y sent to m5 |
| s5 | float | pointerX | last pointer x |
| t5 | float | pointerY | last pointer y |
| u5 | T0 | webShare | web share server (T0) |
| v5 | double | - | no use found |
| w5 | boolean | steamPadHidden | UNSURE: SteamVR keyboard state (F0, I5) |
| x5 | boolean | directTouch | finger touches the panels (MainActivity.setDirectTouch) |
| y5 | String | - | no use found |
| z5 | RectF | callRect1 | first solid area of the call bar on panel 7 (6 px larger than its box) |
| A5 | RectF | callRect2 | second solid area of the call bar on panel 7 |
| B5 | RectF | dockRect | area of the dock on panel 1 |
| C5 | RectF | dockRect2 | second area of panel 1 |
| D5 | RectF | dockRect3 | third area of panel 1 |
| E5 | LinkedHashSet | minimized | pages that are minimised to the dock |
| F5 | String | lastToast | toast that fades out |
| G5 | TextToSpeech | tts | text to speech |
| H5 | boolean | ttsReady | G5 is ready |
| I5 | String | lastSpoken | last text read aloud |
| J5 | long | lastSpokenTime | uptime of I5 (1200 ms limit) |

## Date and time dialog, easter egg

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| K5 | boolean | dateDialog | "date is wrong" dialog of the setup is open |
| L5 | boolean | dateDialogDone | UNSURE: set to false when A0 opens the dialog |
| M5 | float | - | no use found |
| N5 | double | dateDialogTime | seconds of the loading dots |
| O5 | double | dateDialogLimit | end time, -1 = none |
| P5 | int | dateDialogPage | 0 date, 1 time picker |
| Q5 | boolean | datePickYear | year list instead of month |
| R5 | boolean | datePickPm | PM is selected |
| S5 | int | dateYear | 2026 |
| T5 | int | dateMonth | 0..11 |
| U5 | int | dateDay | 1..31 |
| V5 | int | dateHour | 12 |
| W5 | int | dateMinute | 0 |
| X5 | int | dateYearBase | first year of the year list, 2020 |
| Y5 | boolean | glitchScene | 1 in 100 easter egg runs (W4) |
| Z5 | boolean | glitchPassthrough | W4 started it in passthrough |
| a6 | double | glitchTime | seconds of the easter egg |
| b6 | Random | random | random numbers |
| c6 | long | lastGlitchRoll | uptime of the last 1 in 100 draw (3000 ms limit) |

## Fades

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| d6 | HashSet | knownMissing | UNSURE: packages for which a question was already shown |
| e6 | long | fadeStart | uptime of the return fade |
| f6 | long | fadeHoldEnd | time at which the fade begins |
| g6 | long | fadeLength | length of the fade in ms, 280 |
| h6 | long | launchStart | uptime of a launch, reset after 1800 ms |
| i6 | boolean | launching | loading dots on panel 0 while an app starts |
| j6 | boolean | launchLocked | launch has started, ignore other launches |
| k6 | double | launchTime | seconds of the loading dots |
| l6 | double | launchLastDraw | last k6 that was drawn (0.025 s apart) |
| m6 | boolean | brightnessHintShown | J6 showed the permission hint |
| n6 | int | drawingPanel | panel that g6 draws now, -1 = none |

## Pictures and text

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| o6 | y5 | accessibility | helper object y5 (direct press, pointer state) |
| p6 | Bitmap | profilePhoto | own profile.png |
| q6 | Bitmap | defaultPhoto | default profile picture (M3) |
| r6 | HashMap | imageCache | images per file name (L3) |
| s6 | Paint | iconPaint | paint of l1 |
| t6 | Matrix | iconMatrix | matrix of l1 |
| u6 | WeakHashMap | iconShaders | shader per bitmap (l1) |
| v6 | int | openAppTab | UNSURE: value from n0, used by N1 |
| w6 | s | menuApp | app whose menu is open |
| x6 | float | textScale | text size factor of X4 and f8 |
| y6 | String | lastStill | last still picture, l5 clears it |

## Wi-Fi and updates

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| z6 | List | wifiNetworks | networks nearby |
| A6 | String | wifiSsid | network that needs a password |
| B6 | HashSet | wifiExpanded | UNSURE: open entries of the Wi-Fi page |
| C6 | boolean | updateChecking | update check runs |
| D6 | boolean | updateDownloading | update is downloaded |
| E6 | boolean | updateChecked | check is done |
| F6 | String | updateVersion | version on the server |
| G6 | String | updateResult | result of the check |
| H6 | String | updateChangelog | change list |
| I6 | String | updateDate | date text |
| J6 | String | updateStatus | status line |
| K6 | long | updateSize | bytes |
| L6 | float | updateProgress | 0..1 |
| M6 | long | updateTime | publish time in ms |
| N6 | boolean | updateAuto | d0 started the check automatically |
| O6 | Bitmap | envPreview | preview bitmap (x0) |
| P6 | long | envPreviewTime | lastModified of O6 |
| Q6 | boolean | envImportOpen | import list of the environment page is open |
| R6 | ArrayList | envImportFiles | files for the import |
| S6 | String | envImporting | file name while an import runs, null = none |
| T6 | String | envImportError | error text of the import |
| U6 | int | envMenu | environment whose menu is open, -1 = none |

## Explore, voice

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| V6 | int | exploreOffset | rotates the suggested apps |
| W6 | boolean | listening | speech recognition runs |
| X6 | String | voiceTarget | where the text goes ("store", "search", ...) |
| Y6 | String | voicePending | X6 that waits for the microphone permission |
| Z6 | SpeechRecognizer | speechRecognizer | system speech recogniser |

## People and party

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| a7 | int | peopleTab | tab of the people page |
| b7 | int | peopleSubTab | UNSURE: second tab value of the people page |
| c7 | int | peopleFilter | UNSURE: third tab value of the people page |
| d7 | int | micState | copy of d1.t, 1 = muted |
| e7 | boolean | friendPicker | selection of friends is open |
| f7 | boolean | micMuted | d7 == 1 |
| g7 | boolean | chatOpen | chat with z7 is open |
| h7 | boolean | partyMenuOpen | UNSURE: menu of the party page |
| i7 | boolean | partyAddOpen | "pty:add" panel is open |
| j7 | boolean | inCall | copy of d1.u |
| k7 | boolean | chatInfoOpen | "chat:info" panel is open |
| l7 | boolean | chatNewOpen | "chat:new" panel is open |
| m7 | boolean | chatEmojiOpen | UNSURE: reaction or emoji row of the chat |
| n7 | boolean | chatScrollEnd | chat must scroll to the end |
| o7 | float | chatScroll | scroll position of the chat |
| p7 | float | chatScrollMax | largest chat scroll |
| q7 | double | - | no use found outside the constructor |
| r7 | ExecutorService | castExecutor | one thread for the pictures of a shared screen |
| s7 | AtomicBoolean | castBusy | a picture is being packed |
| t7 | byte[] | castPixels | raw picture bytes |
| u7 | int[] | castInts | picture as int pixels |
| v7 | Bitmap | castBitmap | bitmap for the JPEG |
| w7 | ByteArrayOutputStream | castStream | JPEG bytes |
| x7 | long | castLastTime | uptime of the last picture (24 or 55 ms apart) |
| y7 | long | castLastSend | uptime of the last sent picture (33 ms apart) |
| z7 | String | chatFriend | user id of the open chat |
| A7 | String | partyId | copy of d1.q |
| B7 | String | peopleSearch | search text of the people page |
| C7 | String | friendMenu | user id whose menu is open |
| D7 | String | friendProfile | user id of the open friend page |
| E7 | String | selectedFriend | user id of the opened row |
| F7 | HashMap | chatMessages | messages per user id (e2 reads the lists) |
| G7 | HashMap | avatarCache | avatar bitmaps per user id |
| H7 | boolean | quickRepliesOpen | row with the quick replies ma is open |
| I7 | HashSet | selectedFriends | user ids picked in e7 |
| J7 | int | i2Selection | UNSURE: selected index in I2, -1 = none |
| K7 | String | renameTarget | UNSURE: text target that E4 clears |
| L7 | String | dialogText | UNSURE: text that E4 stores |

## Accounts

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| M7 | boolean | loginOpen | login form |
| N7 | boolean | registerOpen | UNSURE: form in B and D2 |
| O7 | String | loginName | user name without @ |
| P7 | String | loginPassword | typed password, only in memory |
| Q7 | String | loginStatus | status line |
| R7 | boolean | loginError | status is an error (colour 0xFFFF5B5B) |
| S7 | boolean | loginBusy | request runs |
| T7 | boolean | restoreOpen | second form (restore or password) |
| U7 | String | restorePassword | typed password, only in memory |
| V7 | String | restoreStatus | status line |
| W7 | boolean | restoreError | status is an error |
| X7 | boolean | restoreBusy | request runs |
| Y7 | ArrayList | accounts | local accounts (A4) |
| Z7 | boolean | accountsLoaded | p3 has read them |
| a8 | String | activeAccountId | "admin" = first account, pref "active_account_id" |
| b8 | boolean | accountListOpen | account list is open |
| c8 | boolean | profileMoreOpen | "prof:more" menu |
| d8 | boolean | accountPickerOpen | account panel of the profile page |
| e8 | boolean | accountAddOpen | UNSURE: form to add an account |
| f8 | boolean | accountEditOpen | UNSURE: second form of D2 |
| g8 | int | accountMenu | index of the account with an open menu, -1 = none |
| h8 | String | accountNewName | typed name |
| i8 | int | accountNewAvatar | chosen colour or avatar, 3 |
| j8 | boolean | photoPickerOpen | picker for the profile photo |
| k8 | List | photoFiles | files of the picker |
| l8 | HashMap | photoThumbs | thumbnail per path |

## Avatar editor

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| m8 | float | avatarRotation | rotation of the avatar |
| n8 | boolean | avatarExitDialog | question before closing |
| o8 | boolean | avatarSavedDialog | UNSURE: second dialog |
| p8 | int | avatarMode | 0 = first list (oa), else style list (pa) |
| q8 | int | avatarCategory | index in oa or pa |
| r8 | int | avatarSubTab | 0 shape, 1 colour |
| s8 | float | avatarScroll | scroll position |
| t8 | float | avatarScrollMax | largest scroll |
| u8 | float | avatarSideScroll | scroll of the categories |
| v8 | float | avatarSideScrollMax | largest scroll of the categories |
| w8 | Bitmap[] | avatarPresetThumbs | 32 preset pictures |
| x8 | boolean | avatarPresetsLoading | M4 has started |
| y8 | boolean | avatarPresetsLoaded | pictures are ready |
| z8 | int[] | avatarSaved | 15 avatar values at the start, [4] = scale in percent |
| A8 | D4 | avatarReturnPage | page before the editor |
| B8 | boolean | avatarReturnOpen | window was open before |
| C8 | boolean | avatarReturnMenu | menu was open before |
| D8 | ArrayList | avatarUndo | undo list |
| E8 | ArrayList | avatarRedo | redo list |

## Keyboard

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| F8 | int | keyboardPage | 0 letters, 1 symbols, 2 more symbols, 3 emoji |
| G8 | boolean | capsLock | shift stays on |
| H8 | double | lastShiftTime | F1 of the last shift; again within 0.45 s = caps lock |
| I8 | StringBuilder | mirrorText | copy of the typed text for a web page or PC |
| J8 | LinkedHashSet | learnedWords | words that the user typed |
| K8 | boolean | launchAsImmersive | UNSURE: F4 opens the app in a window only when this is false |

## Files

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| L8 | int | filesTab | index in Pa |
| M8 | int | filesSort | index in Ra: 0 newest, 1 oldest, 2 largest, 3 smallest, 4 name |
| N8 | int | filesFilter | index in Sa, 0 = all |
| O8 | int | filesMenu | open menu of the files page |
| P8 | boolean | filesListView | list instead of tiles |
| Q8 | String | filesSearch | search text |
| R8 | File | filesFolder | open folder |
| S8 | File | filesSelected | selected file |
| T8 | File | filesRename | file that is renamed |
| U8 | File | filesDelete | file of the delete question |
| V8 | File | filesPreview | UNSURE: file of the second dialog (G1) |
| W8 | RectF | filesMenuRect | place of the menu |
| X8 | List | filesMedia | media list |
| Y8 | Bitmap | mediaBitmap | large picture of the open item |
| Z8 | File | mediaFile | file of Y8 |

## App pages, browser view

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| a9 | HashMap | appBanners | image per app (z0) |
| b9 | HashMap | webImages | image per address (Z2) |
| c9 | HashSet | webImagesRequested | addresses already requested |
| d9 | HashMap | appInfoA | UNSURE: app data per package (j5) |
| e9 | HashMap | appInfoB | UNSURE: app data per package (j5) |
| f9 | f0 | browser | browser engine |
| g9 | int | browserPanel | panel of the browser |
| h9 | int | browserLayout | window layout of the browser: 0 normal, 1 and 2 use o1 |
| i9 | float | browserZoom | width factor, 1.0 |
| j9 | boolean | theaterView | theatre view of the browser |
| k9 | ExecutorService | suggestExecutor | one thread for address suggestions |
| l9 | String | suggestQuery | last asked text |
| m9 | List | suggestions | suggestions for l9 |
| n9 | ConcurrentHashMap | suggestCache | suggestions per text |

## Store

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| o9 | int | storeCategory | tab of the store, 6 = itch.io |
| p9 | int | storeDetailTab | tab of the item page |
| q9 | int | storeShot | index of the screenshot |
| r9 | boolean | storeTextOpen | long description is open |
| s9 | int | storeFilterOpen | open filter list, -1 = none |
| t9 | int | storeFilter1 | 0 = all |
| u9 | int | storeFilter2 | 0 = all |
| v9 | int | storeFilter3 | 0 = all |
| w9 | int | storeFilter4 | 0 = all |
| x9 | int | storeFilter5 | 0 = all |
| y9 | String | storeQuery | search text |
| z9 | H5 | storeItem | open item |
| A9 | HashMap | storeRatings | UNSURE: values per item (G7) |
| B9 | Bitmap | storeVideoBitmap | 1280 x 720 video picture |
| C9 | Canvas | storeVideoCanvas | canvas of B9 |
| D9 | int[] | storeVideoPixels | 0xE1000 = 921600 pixels |
| E9 | String | storeVideoUrl | video in B9 |
| F9 | String | guardianMode | "Stationary" or "Roomscale" |
| G9 | boolean | guardianBusy | UNSURE: request of d6 runs |
| H9 | double | - | no use found outside the constructor |

## Static

| Field | Type | Suggested name | Meaning |
|---|---|---|---|
| I9 | static int[] | PANEL_W | width of panel 0..7 |
| J9 | static int[] | PANEL_H | height of panel 0..7 |
| K9 | static float[] | PANEL_METRES | width of panel 0..7 in metres |
| L9 | static int[] | WINDOW_PANELS | panels of the three windows |
| M9 | static z4[] | MENU_VERSIONS | menu versions: number, long name, short name, description |
| N9 | static int[] | MENU_VERSION_ORDER | order on the version page |
| O9 | static float[] | REFRESH_RATES | refresh rates in Hz, index 0 = default 90 |
| P9 | static Object[][] | DESKTOP_SHORTCUTS | {id, name, icon number, page} |
| Q9 | static int[] | AUTO_SLEEP_SECONDS | choices of the auto sleep time |
| R9 | static int[][] | APP_GRADIENTS | two colours per app tile without picture, v44 |
| S9 | static int[][] | APP_GRADIENTS_V57 | the same for v57 |
| T9 | static String[] | DOCK_ICONS | icon names of folders and pages |
| U9 | static int[][] | AVATAR_GRADIENTS | two colours per profile colour |
| V9 | static String[] | ENV_NAMES | names of the 12 built-in environments |
| W9 | static String[] | LIBRARY_FILTERS | library filters (Y1) |
| X9 | static String[] | LIBRARY_SORTS | library sorts (Z1) |
| Y9 | static z4[] | DOCK_FOLDERS | {id, name, icon number, package names} |
| Z9 | static J4 | instance | current shell |
| aa | static long | ignoreFocusUntilMs | wall time until which a permission window may take the focus |
| ba | static long | permissionShownMs | wall time at which the permission window opened |
| ca | static String[] | ENV_IDS | folder names of V9 in assets/env |
| da | static Pattern | VRSHELL_PID | finds the process number of com.oculus.vrshell in a log line |
| ea | static String[] | TIMEZONE_IDS | time zones, "" = system |
| fa | static String[] | TIMEZONE_NAMES | names of ea |
| ga | static String[] | MONTHS | month names |
| ha | static String[] | WEEKDAYS | weekday letters, Sunday first |
| ia | static String[][] | RIFT_APPS | Rift only: built-in apps |
| ja | static String[][] | SETTINGS_V44 | settings categories {title, subtitle, icon, id} |
| ka | static String[][] | SETTINGS_V57 | settings categories {title, subtitle, icon, category, sub page} |
| la | static G4[][] | SETTINGS_PAGES | sub pages per category; line codes H header, I info, T switch, C choice, S slider, A action, D text, X own drawing |
| ma | static String[] | QUICK_REPLIES | chat quick replies |
| na | static String[] | REACTIONS | chat reactions |
| oa | static String[] | AVATAR_CATEGORIES | categories of the avatar |
| pa | static String[] | AVATAR_STYLE_CATEGORIES | categories of clothes and presets |
| qa | static int[] | AVATAR_IDS_A | avatar ids, first group |
| ra | static int[] | AVATAR_IDS_B | avatar ids, second group |
| sa | static int[] | SKIN_COLORS | skin colours, 0 = original |
| ta | static int[] | HAIR_COLORS | hair colours |
| ua | static int[] | OUTFIT_COLORS | outfit colours |
| va | static int[] | EYE_COLORS | eye colours |
| wa | static String[] | BODY_NAMES | body types |
| xa | static float[] | BODY_SCALES | scale of each body type |
| ya | static String[] | FACE_NAMES | face shapes |
| za | static String[] | BROW_NAMES | eyebrows |
| Aa | static String[] | EYE_NAMES | eye shapes |
| Ba | static String[] | LASH_NAMES | eyelashes |
| Ca | static String[] | NOSE_NAMES | noses |
| Da | static String[] | MOUTH_NAMES | mouths |
| Ea | static String[] | MARK_NAMES | face marks |
| Fa | static String[] | LINE_NAMES | face lines |
| Ga | static String[] | FACIAL_HAIR_NAMES | facial hair |
| Ha | static String[][] | KEYS_LETTERS | v44/v50 letters; "main TAB second"; codes start with a section sign |
| Ia | static String[][] | KEYS_URL | v44/v50 letters for an address |
| Ja | static String[][] | KEYS_SYMBOLS | v44/v50 symbols |
| Ka | static String[][] | KEYS_SYMBOLS2 | second symbols, also v57 |
| La | static String[][] | KEYS_EMOJI | emoji, also v57 |
| Ma | static String[] | SUGGEST_WORDS | 369 words for the suggestions |
| Na | static String[][] | KEYS_V57_LETTERS | v57 letters |
| Oa | static String[][] | KEYS_V57_SYMBOLS | v57 symbols |
| Pa | static String[] | FILES_TABS | tabs of the files page |
| Qa | static String[] | FILES_TAB_ICONS | icons of Pa |
| Ra | static String[] | FILES_SORTS | sorts (M8) |
| Sa | static String[] | FILES_FILTERS | filters (N8) |
