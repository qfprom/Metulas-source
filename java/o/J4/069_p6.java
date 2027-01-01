// FRAGMENT
// Builds a new J4 for another menu version, shuts the old one down, copies the live state over and hands the new one to the callback.
// Suggested name: switchMenu
public static void p6(Activity activity, J4 menu, Consumer consumer) {
    long time = SystemClock.uptimeMillis();
    J4 action = new J4(activity, menu);
    menu.b3.removeCallbacksAndMessages(null);
    try {
        menu.X0.unregisterReceiver(menu.d4);
    } catch (Exception ignored) {
    }
    try {
        menu.X0.unregisterReceiver(menu.g4);
    } catch (Exception ignored) {
    }
    try {
        menu.X0.unregisterReceiver(menu.h4);
    } catch (Exception ignored) {
    }
    menu.T4 = false;
    synchronized (menu.L4) {
        menu.L4.notifyAll();
    }
    try {
        Thread thread = menu.j4;
        if (thread != null) {
            thread.join(600L);
        }
    } catch (InterruptedException ignored) {
    }
    s1 objs1 = menu.i5;
    Objects.requireNonNull(objs1);
    V4 objV4 = menu.Y0;
    Objects.requireNonNull(objV4);
    e obje = menu.d5;
    Objects.requireNonNull(obje);
    v0 objv0 = menu.W3;
    Objects.requireNonNull(objv0);
    I5 objI5 = menu.V3;
    Objects.requireNonNull(objI5);
    t objt = menu.Z0;
    Objects.requireNonNull(objt);
    Runnable[] items = new Runnable[] {new V3(menu, 21), new o1(objs1, 28), new D(objV4, 11), new D(obje, 12), new s0(objv0, 1), new Z3(objI5, 0), new m(objt, 2), new V3(menu, 29), new a4(menu, 0), new a4(menu, 1), new V3(menu, 22), new V3(menu, 23), new V3(menu, 24), new V3(menu, 25), new V3(menu, 26), new V3(menu, 27)};
    for (int i = 0; i < 16; i++) {
        Runnable action2 = items[i];
        try {
            action2.run();
        } catch (Throwable ex) {
            Log.w("Metulas", "old menu", ex);
        }
    }
    Thread thread2 = menu.j4;
    if (thread2 != null && !thread2.isAlive()) {
        Bitmap[] items2 = menu.g1;
        for (int j = 0; j < items2.length; j++) {
            Bitmap bitmap = items2[j];
            if (bitmap != null) {
                bitmap.recycle();
            }
        }
    }
    int n1 = 0;
    while (n1 < 8) {
        synchronized (action.l1[n1]) {
            Arrays.fill(action.l1[n1], 1);
            n1++;
        }
    }
    action.s1 = menu.s1;
    action.t1 = menu.t1;
    action.r1 = menu.r1;
    action.J1 = true;
    action.s = menu.s;
    action.L1 = menu.L1;
    action.K4 = menu.K4;
    action.x5 = menu.x5;
    action.X2 = menu.X2;
    action.v2 = menu.v2;
    action.I4 = true;
    action.R4 = menu.R4;
    for (int k = 0; k < 8; k++) {
        action.R4(k);
    }
    consumer.accept(action);
    if (menu.e5) {
        action.l5();
    }
    int n2 = menu.r;
    int n3 = action.r;
    long time2 = SystemClock.uptimeMillis();
    Log.i("Metulas", "menu " + n2 + " -> " + n3 + " in " + (time2 - time) + " ms");
}
